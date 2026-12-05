package com.alex.test.compat.waystones;

import com.alex.test.Config;
import com.alex.test.Tr;
import com.alex.test.village.VillageManager;
import com.alex.test.village.VillageManagerRegistry;
import com.alex.test.village.claims.ClaimLock;
import com.alex.test.village.claims.ClaimRank;
import com.alex.test.village.names.VillageNames;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.waystones.api.Waystone;
import net.blay09.mods.waystones.api.WaystonesAPI;
import net.blay09.mods.waystones.api.event.WaystoneTeleportEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayer;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Who may use the waystones on a village's land. "Using" one is right-clicking it (opening it, which also unlocks
 * it) and teleporting to it from elsewhere; every Waystones teleport block counts (waystones, sharestones, warp
 * plates). Breaking them is the land lock's {@code BUILD} as before.
 *
 * <p>With {@link Config#waystonesForEveryone()} (on by default) anyone the village has not marked Hostile may, whatever
 * its Use permission says, so travellers can reach a village without being let into its chests. Turned off, the
 * village's Use permission decides, for teleporting too. Only loaded with Waystones installed ({@link WaystonesCompat}).
 */
final class WaystonePermissions {

    private WaystonePermissions() {}

    static void init() {
        Balm.getEvents().onEvent(WaystoneTeleportEvent.Pre.class, WaystonePermissions::onTeleport);
    }

    /**
     * Whether the player may use a waystone on this village's land; null to leave it to the village's Use
     * permission (the setting off, village waystones off, or nobody owns the village).
     */
    @Nullable
    private static Boolean allowed(VillageManager village, UUID player) {
        if (!Config.villageWaystones() || !Config.waystonesForEveryone() || !village.claim().hasOwner()) return null;
        if (ClaimLock.hasBypass(player)) return true;
        return village.claim().rankOf(player) != ClaimRank.HOSTILE;
    }

    /** Right-clicking: only for a waystone block (either half); null for any other block. */
    @Nullable
    static Boolean mayUse(ServerPlayer player, ServerLevel level, BlockPos pos, VillageManager village) {
        if (WaystonesAPI.getWaystoneAt(level, pos).isEmpty() && WaystonesAPI.getWaystoneAt(level, pos.below()).isEmpty()) {
            return null;
        }
        return allowed(village, player.getUUID());
    }

    /** Teleporting to a waystone on a village's land: refused for players the village does not let use it. */
    private static void onTeleport(WaystoneTeleportEvent.Pre event) {
        try {
            if (!Config.villageWaystones()) return;
            if (!(event.getContext().getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer) return;
            Waystone target = event.getContext().getTargetWaystone();
            if (target == null) return;
            ServerLevel level = player.server.getLevel(target.getDimension());
            if (level == null) return;
            VillageManagerRegistry registry = VillageManagerRegistry.get(player.server);
            if (!registry.claimsEnabled()) return;
            VillageManager village = ClaimLock.ownedLandAt(registry, level, target.getPos());
            if (village == null) return;
            Boolean ok = allowed(village, player.getUUID());
            if (ok == null) {
                ok = ClaimLock.hasBypass(player.getUUID()) || village.claim().allows(player.getUUID(), ClaimLock.Act.USE);
            }
            if (!ok) {
                event.setCanceled(true);
                player.sendSystemMessage(Tr.c("chat.dynamicvillages.waystone.no_teleport",
                        "%s does not let you use its waystones.",
                        VillageNames.get(village, VillageNames.Form.SENTENCE_START)));
            }
        } catch (RuntimeException | LinkageError ignored) {
            // A Waystones version with a different event: teleporting is left to Waystones.
        }
    }
}
