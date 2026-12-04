package com.alex.test.village.villagers.rancher;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Which block a ranch animal counts as standing in. An animal pressed against
 * a fence has its centre inside the fence block itself, which is never a pen
 * tile, so it read as "got out" from either side. Such an animal is placed in
 * the block beside the post that it is really leaning from. Anywhere else
 * this is the animal's own block.
 */
public final class PenSide {

    private PenSide() {}

    public static BlockPos of(Animal animal) {
        BlockPos at = animal.blockPosition();
        Level level = animal.level();
        if (!level.isLoaded(at) || !fenceLike(level.getBlockState(at))) return at;
        double fx = animal.getX() - at.getX() - 0.5;
        double fz = animal.getZ() - at.getZ() - 0.5;
        int dx = Math.abs(fx) < 0.05 ? 0 : (fx < 0 ? -1 : 1);
        int dz = Math.abs(fz) < 0.05 ? 0 : (fz < 0 ? -1 : 1);
        boolean xFirst = Math.abs(fx) >= Math.abs(fz);
        BlockPos first = xFirst ? at.offset(dx, 0, 0) : at.offset(0, 0, dz);
        BlockPos second = xFirst ? at.offset(0, 0, dz) : at.offset(dx, 0, 0);
        for (BlockPos side : new BlockPos[] {first, second, at.offset(dx, 0, dz)}) {
            if (side.equals(at) || !level.isLoaded(side)) continue;
            if (!fenceLike(level.getBlockState(side))) return side;
        }
        return at;
    }

    private static boolean fenceLike(BlockState state) {
        return state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || state.is(BlockTags.FENCE_GATES)
                || state.getBlock() instanceof IronBarsBlock;
    }
}
