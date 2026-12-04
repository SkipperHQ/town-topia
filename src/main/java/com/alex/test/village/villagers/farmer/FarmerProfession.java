package com.alex.test.village.villagers.farmer;

import com.alex.test.village.brain.Activity;
import com.alex.test.village.brain.DepositActivity;
import com.alex.test.village.brain.WorkActivity;
import com.alex.test.village.brain.WorkReason;
import com.alex.test.village.brain.WorkTrouble;
import com.alex.test.village.villagers.core.Profession;
import com.alex.test.village.villagers.farmer.behavior.CauldronRefillWork;
import com.alex.test.village.villagers.farmer.behavior.FarmerActivity;
import com.alex.test.village.villagers.farmer.settings.FarmerSettings;

/** Wires the Farmer profession to its behavior implementation. */
public final class FarmerProfession {

    public static final Profession PROFESSION = Profession.FARMER;

    private FarmerProfession() {}

    public static WorkActivity createWorkActivity() {
        return new FarmerActivity();
    }

    /**
     * A wash missed last night comes first, before noon. Then field work; a
     * farmer with none refills a cauldron that needs water, or uses up a water
     * bucket it was left holding (its lowest-priority job).
     */
    public static WorkActivity createWorkActivity(Activity.Context ctx) {
        MorningWashWork wash = MorningWashWork.create(ctx);
        if (wash != null) return wash;
        if (!FarmerActivity.hasWork(ctx) && FarmerSettings.of(ctx.npc()).works()) {
            CauldronRefillWork refill = CauldronRefillWork.create(ctx);
            if (refill != null) return refill;
        }
        return new FarmerActivity();
    }

    public static boolean hasImmediateWork(Activity.Context ctx) {
        boolean work = findImmediateWork(ctx);
        sayWhy(ctx, work);
        return work;
    }

    private static boolean findImmediateWork(Activity.Context ctx) {
        if (FarmerActivity.hasWork(ctx)) return true;
        // A farmer with nothing ripe still goes for the wash it missed last night.
        if (MorningWashWork.isDue(ctx)) return true;
        return FarmerSettings.of(ctx.npc()).works() && FarmerCauldrons.hasRefillWork(ctx);
    }

    /**
     * Tells the villager screen why there is no work (round 6 of
     * docs/features/village-life/2026-12-04-villager-diary-and-work-reasons.plan.md).
     * Says only; never changes what the farmer does. Not while it is in its field work.
     */
    private static void sayWhy(Activity.Context ctx, boolean work) {
        if (ctx.npc() == null) return;
        WorkReason why = work ? WorkReason.NONE : whyNoWork(ctx);
        if (why == WorkReason.NONE) {
            // No reason of its own: the screen falls back to what the needs say.
            if (WorkTrouble.noted(ctx.npc()) != WorkReason.NONE) WorkTrouble.clear(ctx.npc());
            return;
        }
        if (ctx.brain() != null && ctx.brain().currentActivity() instanceof FarmerActivity) return;
        // Round E: "Needed: Carrot" when only one kind of seed is missing.
        WorkTrouble.note(ctx, why, "FARMER idle: " + why.name(),
                why == WorkReason.NEEDS_SEEDS ? ctx.mgr().farmers().whySeed() : null);
    }

    private static WorkReason whyNoWork(Activity.Context ctx) {
        if (!FarmerSettings.of(ctx.npc()).works()) return WorkReason.WORK_SWITCHED_OFF;
        // Pack full and no storage takes any of it (FarmerActivity.hasWork's first no).
        if (ctx.brain() != null && DepositActivity.countPotentiallyDepositable(ctx)
                >= FarmerBalance.carryItems(ctx.brain().farmerSkillLevel())
                && DepositActivity.countDepositable(ctx) == 0) {
            return WorkReason.STORAGE_FULL;
        }
        return ctx.mgr().farmers().whyNoWork(ctx.level(), ctx.mgr(), ctx.npc());
    }
}
