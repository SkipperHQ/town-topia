package com.alex.test.village.building;

import com.alex.test.network.StorageRoomPayloads;
import com.alex.test.village.VillageManager;
import com.alex.test.village.tokens.VillageItemOwnership;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The storage window's Overview tab (storage plan 12-21 round 1): what the village's storage rooms
 * hold of every item, what this room holds, how full they are, and the keep-at-most limits.
 * Counted fresh on every ask; the screen asks every 2 seconds, only while the tab shows.
 *
 * <p>Each item is counted twice over: what the village may use ({@link StorageBuilding#mayUse}, the way
 * villagers count it) and what it may not, such as a player's own items. That second count is shown
 * only: nothing here changes who owns an item. The village's chests outside its storage rooms (the
 * merchant stall's barrels, the tavern's guest chest) are counted on their own, so the storage totals
 * stay as they were. Discard bins are not storage, so they only show as a
 * total at the bottom.
 */
public final class StorageOverview {
    /** Most item kinds sent; a village past this shows the biggest piles. */
    public static final int MAX_KINDS = 1024;

    private StorageOverview() {}

    public static StorageRoomPayloads.OverviewStatus build(ServerLevel level, StorageBuilding room, UUID frameId) {
        VillageManager village = StorageRoomAccess.villageOf(level, room);
        List<StorageBuilding> rooms = new ArrayList<>();
        if (village != null) {
            for (Building building : village.getBuildings()) {
                if (building instanceof StorageBuilding each && each.isValid()) rooms.add(each);
            }
        }
        if (!rooms.contains(room)) rooms.add(room);

        OverviewTally<Item> tally = new OverviewTally<>();
        Set<Object> counted = new HashSet<>();
        int roomUsed = 0, roomSlots = 0, villageUsed = 0, villageSlots = 0, bins = 0, binItems = 0;
        for (StorageBuilding each : rooms) {
            boolean here = each == room;
            for (StorageInventory inventory : StorageBuilding.inventories(level, loaded(level, each.getFunctionalBlocks()))) {
                counted.add(inventory.key());
                for (int slot = 0; slot < inventory.size(); slot++) {
                    ItemStack stack = inventory.peek(slot);
                    villageSlots++;
                    if (here) roomSlots++;
                    if (stack.isEmpty()) continue;
                    villageUsed++;
                    if (here) roomUsed++;
                    tally.storage(stack.getItem(), stack.getCount(), each.mayUse(level, stack), here);
                }
            }
            for (StorageInventory bin : StorageBuilding.binInventories(level, loaded(level, each.getDiscardBlocks()))) {
                bins++;
                for (int slot = 0; slot < bin.size(); slot++) binItems += bin.peek(slot).getCount();
            }
        }

        Map<Item, Integer> limits = village == null ? Map.of()
                : StorageLimits.get(level.getServer()).limits(village.getVillageId());
        countOtherChests(level, village, counted, tally);
        // An item with a limit stays listed when none is left, so its limit can still be changed.
        for (Item item : limits.keySet()) tally.keep(item);

        List<StorageRoomPayloads.OverviewRow> rows = new ArrayList<>();
        for (Map.Entry<Item, int[]> entry : tally.top(MAX_KINDS)) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(entry.getKey());
            int[] count = entry.getValue();
            rows.add(new StorageRoomPayloads.OverviewRow(id, count[OverviewTally.VILLAGE], count[OverviewTally.ROOM],
                    limits.getOrDefault(entry.getKey(), -1), count[OverviewTally.PLAYER],
                    count[OverviewTally.PLAYER_ROOM], count[OverviewTally.OTHER], count[OverviewTally.OTHER_PLAYER]));
        }
        return new StorageRoomPayloads.OverviewStatus(frameId, roomUsed, roomSlots, villageUsed, villageSlots,
                rooms.size(), bins, binItems, rows);
    }

    /**
     * The village's chests and barrels outside its storage rooms: any its other buildings hold as their own
     * blocks (today only the merchant stall's barrels, the sell box), and the chest the tavern's guests
     * leave things in.
     * Loaded chunks only. A chest already counted as storage ({@code counted}) is not counted again.
     */
    private static void countOtherChests(ServerLevel level, @Nullable VillageManager village, Set<Object> counted,
                                         OverviewTally<Item> tally) {
        if (village == null) return;
        List<BlockPos> positions = new ArrayList<>();
        for (Building building : village.getBuildings()) {
            if (building instanceof StorageBuilding || !building.isValid()) continue;
            positions.addAll(loaded(level, building.getFunctionalBlocks()));
            if (building instanceof TavernBuilding tavern && roomLoaded(level, tavern)) {
                BlockPos guestChest = tavern.containerInside(level);
                if (guestChest != null) positions.add(guestChest);
            }
        }
        for (StorageInventory inventory : StorageBuilding.inventories(level, positions)) {
            if (!counted.add(inventory.key())) continue;
            for (int slot = 0; slot < inventory.size(); slot++) {
                ItemStack stack = inventory.peek(slot);
                if (stack.isEmpty()) continue;
                tally.other(stack.getItem(), stack.getCount(), VillageItemOwnership.mayUse(stack, village));
            }
        }
    }

    /** Every chunk under the building's room is loaded, so looking through the room loads none. */
    private static boolean roomLoaded(ServerLevel level, Building building) {
        for (int x = building.minX >> 4; x <= building.maxX >> 4; x++) {
            for (int z = building.minZ >> 4; z <= building.maxZ >> 4; z++) {
                if (!level.hasChunk(x, z)) return false;
            }
        }
        return true;
    }

    /** Server snapshots never load a chunk. */
    private static List<BlockPos> loaded(ServerLevel level, Iterable<BlockPos> positions) {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos pos : positions) if (level.isLoaded(pos)) result.add(pos);
        return result;
    }
}
