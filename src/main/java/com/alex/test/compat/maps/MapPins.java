package com.alex.test.compat.maps;

import com.alex.test.Config;
import com.alex.test.Tr;
import com.alex.test.entity.NpcEntity;
import com.alex.test.village.VillageManager;
import com.alex.test.village.VillagerModel;
import com.alex.test.village.raid.RaidManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Pins for a village's own people: one on the village when a raid starts, and a "Starving Villager" waypoint that
 * follows each starving villager until they have eaten.
 */
final class MapPins {

    private record Shown(String dimension, BlockPos pos) {}

    /** village -> raid stage seen last */
    private static final Map<UUID, RaidManager.Stage> raidStage = new HashMap<>();
    /** player -> starving villager -> where their waypoint was last sent */
    private static final Map<UUID, Map<UUID, Shown>> starving = new HashMap<>();

    private MapPins() {}

    /** Every second: a raid that has just started pins its village. */
    static void raids(MinecraftServer server) {
        for (VillageManager village : MapSync.villages(server)) {
            RaidManager raid = village.raids();
            if (raid == null) continue;
            RaidManager.Stage now = raid.stage();
            RaidManager.Stage before = raidStage.put(village.getVillageId(), now);
            // the first look after a start has nothing to compare with: raids already running get no pin
            if (before == RaidManager.Stage.IDLE && now != RaidManager.Stage.IDLE) raidStarted(server, village);
        }
    }

    private static void raidStarted(MinecraftServer server, VillageManager village) {
        if (!Config.mapVillages() || !Config.mapRaidPins() || village.getLevel() == null) return;
        var pin = new MapPayloads.Pin(MapPayloads.PIN_RAID, Tr.s("map.dynamicvillages.pin.raid", "Raid: %s", MapSync.name(village)),
                village.getLevel().dimension().location().toString(), village.getBellPos());
        for (ServerPlayer p : MapSync.members(server, village)) MapPayloads.send(p, pin);
    }

    /** Every 2 seconds: starving villagers' waypoints go up, follow them, and come down once they have eaten. */
    static void starving(MinecraftServer server) {
        Map<UUID, Map<UUID, Shown>> want = new HashMap<>();
        if (Config.mapVillages() && Config.mapStarvingPins()) {
            for (VillageManager village : MapSync.villages(server)) {
                Map<UUID, Shown> hungry = new HashMap<>();
                for (VillagerModel model : village.getVillagers()) {
                    try {
                        if (model.brain() == null) continue;
                        var needs = model.brain().needs();
                        if (!needs.hungerRules().isCritical(needs)) continue;
                        NpcEntity npc = model.puppet();
                        if (npc == null || !npc.isAlive()) continue;
                        hungry.put(model.npcId, new Shown(npc.level().dimension().location().toString(), npc.blockPosition()));
                    } catch (RuntimeException ignored) {
                        // a villager still loading
                    }
                }
                if (hungry.isEmpty()) continue;
                for (ServerPlayer p : MapSync.members(server, village)) {
                    if (MapPayloads.canReceive(p)) want.computeIfAbsent(p.getUUID(), k -> new HashMap<>()).putAll(hungry);
                }
            }
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Map<UUID, Shown> had = starving.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
            Map<UUID, Shown> now = want.getOrDefault(p.getUUID(), Map.of());
            for (var it = had.entrySet().iterator(); it.hasNext(); ) {
                var e = it.next();
                if (now.containsKey(e.getKey())) continue;
                MapPayloads.send(p, new MapPayloads.Followed(e.getKey(), true, e.getValue().dimension(), e.getValue().pos()));
                it.remove();
            }
            for (var e : now.entrySet()) {
                Shown before = had.get(e.getKey());
                Shown s = e.getValue();
                if (before != null && before.dimension().equals(s.dimension()) && before.pos().distSqr(s.pos()) < 9) continue;
                MapPayloads.send(p, new MapPayloads.Followed(e.getKey(), false, s.dimension(), s.pos()));
                had.put(e.getKey(), s);
            }
        }
    }

    static void forget(ServerPlayer player) {
        starving.remove(player.getUUID());
    }

    static void clear() {
        raidStage.clear();
        starving.clear();
    }
}
