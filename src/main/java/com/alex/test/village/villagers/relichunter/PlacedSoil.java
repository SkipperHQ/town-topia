package com.alex.test.village.villagers.relichunter;

import com.alex.test.Config;
import com.alex.test.LegacyModId;
import com.alex.test.village.VillageManager;
import com.alex.test.village.VillageManagerRegistry;
import com.alex.test.village.building.Building;
import com.alex.test.village.building.DigSiteBuilding;
import com.alex.test.village.villagers.miner.PlacedOre;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.List;

/**
 * Earth and stone a player put into a Dig Site's pit, one saved set per dimension, as
 * {@link PlacedOre} keeps ore. Each block a Relic Hunter brushes or cuts rolls the find table
 * (emeralds, diamonds, discs), so a pit filled with cheap or duplicated dirt and sand was a find farm.
 * Such a block is still brushed or cut away and gives its own block, but rolls no find (see
 * {@link #givesNoFinds}); {@code placedSoilGivesNoFinds} in the server config turns this off. The
 * Druid's refill is the village's own: it sets blocks without a place event and forgets any mark
 * where it grows earth back ({@link #noteRemoved}), so a refilled pit gives finds as before.
 *
 * <p>Only kept inside Dig Site pits (a pit column, from the dig limit up), so it never grows for
 * every block of dirt in the world. Whatever places it counts (a player, a mod's machine, an
 * enderman), never a TownTopia villager. A mark follows sand and gravel that fall and blocks a
 * piston moves ({@link #notePistonMoves}); a block a piston pushes into the pit counts as put there.
 * A player breaking it, a Relic Hunter digging it and a Druid growing earth there forget it. Earth
 * put there before this shipped, or before the Dig Site was set up, is not known. Registered in
 * {@code DynamicVillages}.
 */
public final class PlacedSoil extends SavedData {

    private static final String DATA_NAME = LegacyModId.SAVE_PREFIX + "_placed_soil";
    private static final String TAG_POSITIONS = "positions";
    /** On a falling block that left a marked spot: the mark goes where it lands. */
    private static final String FALLING_TAG = LegacyModId.SAVE_PREFIX + "_placed_soil";

    private static final SavedData.Factory<PlacedSoil> FACTORY =
            new SavedData.Factory<>(PlacedSoil::new, PlacedSoil::load, null);

    private final LongOpenHashSet positions = new LongOpenHashSet();

    public static PlacedSoil get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    private static PlacedSoil load(CompoundTag tag, HolderLookup.Provider registries) {
        PlacedSoil memory = new PlacedSoil();
        for (long pos : tag.getLongArray(TAG_POSITIONS)) memory.positions.add(pos);
        return memory;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray(TAG_POSITIONS, positions.toLongArray());
        return tag;
    }

    /** Whether somebody put the block at {@code pos} into a Dig Site (whatever the setting says). */
    public static boolean isPlaced(ServerLevel level, BlockPos pos) {
        return get(level).positions.contains(pos.asLong());
    }

    /**
     * Whether a Relic Hunter rolls no find for the block at {@code pos}: earth or stone a player put
     * into the pit, while {@code placedSoilGivesNoFinds} is on.
     */
    public static boolean givesNoFinds(ServerLevel level, BlockPos pos) {
        return Config.placedSoilGivesNoFinds() && isPlaced(level, pos);
    }

    /** The block here is gone, or is the village's own now (brushed away, grown back by a Druid). */
    public static void noteRemoved(ServerLevel level, BlockPos pos) {
        PlacedSoil memory = get(level);
        if (memory.positions.remove(pos.asLong())) memory.setDirty();
    }

    /** A block a Relic Hunter digs ({@link DigWorld#isSoil}, {@link DigWorld#isStone}) put inside a pit. */
    private static void notePlaced(ServerLevel level, BlockPos pos, BlockState state) {
        if (!diggable(level, pos, state) || !inPit(level, pos)) return;
        PlacedSoil memory = get(level);
        if (memory.positions.add(pos.asLong())) memory.setDirty();
    }

    private static boolean diggable(ServerLevel level, BlockPos pos, BlockState state) {
        return DigWorld.isSoil(state) || DigWorld.isStone(level, pos, state);
    }

    /** Whether {@code pos} is in a pit column of some village's Dig Site, at or above its dig limit. */
    static boolean inPit(ServerLevel level, BlockPos pos) {
        if (level.getServer() == null) return false;
        for (VillageManager village : VillageManagerRegistry.get(level.getServer()).all()) {
            if (village.getLevel() == null || !village.getLevel().dimension().equals(level.dimension())
                    || !village.contains(pos)) continue;
            for (Building building : village.getBuildings()) {
                if (building instanceof DigSiteBuilding site && site.isValid()
                        && site.isPitCell(pos.getX(), pos.getZ()) && pos.getY() >= site.digLimitY()) return true;
            }
        }
        return false;
    }

    /**
     * Blocks a piston moved ({@code PlacedOre.onPiston}): no mark stays where they stood or where they
     * land, and one that lands in a pit is marked, carried there by somebody's machine.
     */
    public static void notePistonMoves(ServerLevel level, List<PlacedOre.Move> moves) {
        PlacedSoil memory = get(level);
        boolean changed = false;
        for (PlacedOre.Move move : moves) {
            changed |= memory.positions.remove(move.from().asLong());
            changed |= memory.positions.remove(move.to().asLong());
        }
        for (PlacedOre.Move move : moves) {
            if (diggable(level, move.to(), move.state()) && inPit(level, move.to())) {
                changed |= memory.positions.add(move.to().asLong());
            }
        }
        if (changed) memory.setDirty();
    }

    /** Last, so a placement another mod cancels is never remembered. As {@link PlacedOre#onPlace}. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)
                || event.getEntity() instanceof com.alex.test.entity.NpcEntity) return;
        if (event instanceof BlockEvent.EntityMultiPlaceEvent multi) {
            for (BlockSnapshot snapshot : multi.getReplacedBlockSnapshots()) {
                notePlaced(level, snapshot.getPos(), level.getBlockState(snapshot.getPos()));
            }
            return;
        }
        notePlaced(level, event.getPos(), event.getPlacedBlock());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!event.isCanceled() && event.getLevel() instanceof ServerLevel level) noteRemoved(level, event.getPos());
    }

    /** Placed sand or gravel starts to fall: the mark leaves its spot and rides on the falling block. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFallStart(EntityJoinLevelEvent event) {
        if (event.isCanceled() || event.loadedFromDisk() || !(event.getEntity() instanceof FallingBlockEntity falling)
                || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos from = falling.getStartPos();
        PlacedSoil memory = get(level);
        if (!memory.positions.remove(from.asLong())) return;
        memory.setDirty();
        falling.addTag(FALLING_TAG);
    }

    /** A marked falling block landed as a block: marked again where it now is, if that is in a pit. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFallEnd(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof FallingBlockEntity falling) || !(event.getLevel() instanceof ServerLevel level)
                || falling.getRemovalReason() != Entity.RemovalReason.DISCARDED
                || !falling.getTags().contains(FALLING_TAG)) return;
        BlockPos at = falling.blockPosition();
        if (level.isLoaded(at) && level.getBlockState(at) == falling.getBlockState()) {
            notePlaced(level, at, falling.getBlockState());
        }
    }
}
