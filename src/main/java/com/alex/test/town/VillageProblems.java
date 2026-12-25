package com.alex.test.town;

import com.alex.test.entity.NpcEntity;
import com.alex.test.village.VillageManager;
import com.alex.test.village.VillagerModel;
import com.alex.test.village.building.Building;
import com.alex.test.village.building.StorageBuilding;
import com.alex.test.village.tokens.VillageItemOwnership;
import com.alex.test.village.villagers.core.Profession;
import com.alex.test.village.villagers.settings.ProfessionSettings;
import com.alex.test.village.villagers.tradesman.settings.TradesmanSettingsSchema;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What is wrong in a village that its people can put right: villagers with no bed and none to take, buildings that
 * stopped counting, a Tradesman free to sell the food the village needs, storage with less than a meal for each
 * villager, no storage room yet. The Overview's "Needs attention" and the mark on the Mayor's Book both ask here, so
 * they never disagree. Hungry villagers are not in it (left out on purpose, 12-21): the Overview lists them, the mark
 * does not.
 *
 * <p>Each problem has a key ("bed:" + villager, "stop:" + building, {@link #FOOD_KEEP}, {@link #FOOD_SHORT},
 * {@link #NO_STORAGE}), which is how a player's book remembers the ones already seen ({@link MayorBookData}).
 */
public final class VillageProblems {

    /** A problem must last this long (a minute) before the book marks it: a room being rebuilt does not blink. */
    private static final int LASTING_TICKS = 1200;

    /** Village -> problem -> game time it was first noticed. Not saved: after a restart the minute starts again. */
    private static final Map<UUID, Map<String, Long>> SINCE = new HashMap<>();

    private VillageProblems() {}

    /**
     * Villagers with no usable bed, only while no house has one free: beds are claimed on a villager's first night, so
     * a newcomer has none until then and will find one by itself. One whose bed is in land that is not loaded now is
     * left out, as nobody can tell. The same for everybody in the seconds after a world load when the houses are still
     * being put back.
     */
    public static List<VillagerModel> homeless(VillageManager village) {
        if (village.hasFreeBed() || village.isRestoringBuildings()) return List.of();
        List<VillagerModel> out = new ArrayList<>();
        for (VillagerModel model : village.getVillagers()) {
            var npc = model.puppet();
            if (npc != null && (!npc.isAlive() || npc.isRemoved())) continue;
            if (village.getAssignedBed(model.npcId) == null && !village.isBedOutOfSight(model.npcId)) out.add(model);
        }
        return out;
    }

    /** Buildings whose room is gone or that villagers cannot reach. */
    public static List<Building> stopped(VillageManager village) {
        List<Building> out = new ArrayList<>();
        for (Building building : village.getBuildings()) {
            // The same two questions as a building's status in the Mayor's list (TownStatsService).
            if (!building.isShapeValid() || !building.isAccessValid()) out.add(building);
        }
        return out;
    }

    /** Key: a Tradesman may sell food down to under 16 per villager. */
    public static final String FOOD_KEEP = "food:keep";
    /** Key: less than one meal (one food) per villager in storage. */
    public static final String FOOD_SHORT = "food:short";
    /** Key: no storage room at all yet. */
    public static final String NO_STORAGE = "storage:none";

    /**
     * The lowest "Food to keep per villager" of the village's Tradesmen that work and sell spare food, when it is under
     * {@link TradesmanSettingsSchema#SAFE_FOOD_PER_VILLAGER} (each villager carries up to 16); -1 when none is. Only
     * Tradesmen in loaded land are asked: an away one's settings are not at hand.
     */
    public static int lowFoodKeep(VillageManager village) {
        int lowest = -1;
        for (VillagerModel model : village.getVillagers()) {
            NpcEntity npc = model.puppet();
            if (npc == null || !npc.isAlive() || npc.isRemoved() || npc.getProfession() != Profession.TRADESMAN) continue;
            ProfessionSettings settings = ProfessionSettings.of(npc, TradesmanSettingsSchema.SCHEMA);
            if (!settings.getBool(TradesmanSettingsSchema.WORK_ENABLED)
                    || !settings.getBool(TradesmanSettingsSchema.SELL_FOOD_SURPLUS)) continue;
            int keep = settings.getInt(TradesmanSettingsSchema.FOOD_KEEP_PER_VILLAGER);
            if (keep < TradesmanSettingsSchema.SAFE_FOOD_PER_VILLAGER && (lowest < 0 || keep < lowest)) lowest = keep;
        }
        return lowest;
    }

    /**
     * The food in the village's storage rooms when it is less than one meal (one food) for each villager; -1 when there
     * is enough, or nobody can tell (no villagers, buildings still being put back, a storage chest in land that is not
     * loaded now, no working storage room: {@link #noStorage} or a stopped one says that instead).
     */
    public static int foodShort(VillageManager village) {
        int villagers = village.getVillagers().size();
        ServerLevel level = village.getLevel();
        if (villagers == 0 || level == null || village.isRestoringBuildings()) return -1;
        int food = 0;
        boolean anyRoom = false;
        for (Building building : village.getBuildings()) {
            if (!(building instanceof StorageBuilding storage) || !storage.isValid()) continue;
            anyRoom = true;
            for (BlockPos pos : storage.getFunctionalBlocks()) if (!level.isLoaded(pos)) return -1;
            for (var chest : StorageBuilding.inventories(level,
                    storage.findChestsWithResource(level, StorageBuilding.ResourceType.FOOD))) {
                for (int slot = 0; slot < chest.size(); slot++) {
                    ItemStack stack = chest.peek(slot);
                    if (VillageItemOwnership.isVillagerFood(stack) && storage.mayUse(level, stack)) food += stack.getCount();
                }
                if (food >= villagers) return -1;
            }
        }
        return !anyRoom || food >= villagers ? -1 : food;
    }

    /**
     * No storage room at all yet (a new village): villagers have nowhere to keep food or goods. Not while buildings are
     * still being put back after a world load. A storage room that stopped counting is a {@link #stopped} one instead.
     */
    public static boolean noStorage(VillageManager village) {
        if (village.getVillagers().isEmpty() || village.getLevel() == null || village.isRestoringBuildings()) return false;
        for (Building building : village.getBuildings()) if (building instanceof StorageBuilding) return false;
        return true;
    }

    /** The keys of everything wrong right now. */
    public static Set<String> now(VillageManager village) {
        Set<String> out = new HashSet<>();
        for (VillagerModel model : homeless(village)) out.add("bed:" + model.npcId);
        for (Building building : stopped(village)) out.add("stop:" + building.getItemFrameId());
        if (lowFoodKeep(village) >= 0) out.add(FOOD_KEEP);
        if (foodShort(village) >= 0) out.add(FOOD_SHORT);
        if (noStorage(village)) out.add(NO_STORAGE);
        return out;
    }

    /** The keys of what has been wrong for a minute or more. Asked every few seconds while somebody is there. */
    static Set<String> lasting(VillageManager village, long gameTime) {
        Set<String> now = now(village);
        Map<String, Long> since = SINCE.computeIfAbsent(village.getVillageId(), id -> new HashMap<>());
        since.keySet().retainAll(now);
        Set<String> out = new HashSet<>();
        for (String key : now) {
            long first = since.computeIfAbsent(key, k -> gameTime);
            if (gameTime - first >= LASTING_TICKS) out.add(key);
        }
        return out;
    }

    /** The server stopped: another world must not inherit this one's times. */
    static void clear() {
        SINCE.clear();
    }
}
