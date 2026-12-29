package com.arthur.canebamboo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;

/** Shared helpers for sugar cane and bamboo columns. */
public final class Columns {
    /** Tallest sugar cane that world generation can place. */
    public static final int CANE_MAX = 4;
    public static final int BAMBOO_MAX = 7;

    private Columns() {}

    /** The only bamboo state this mod places: thick and without leaves. */
    public static BlockState bamboo() {
        return Blocks.BAMBOO.defaultBlockState()
                .setValue(BambooStalkBlock.AGE, 1)
                .setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE)
                .setValue(BambooStalkBlock.STAGE, 0);
    }

    /** Number of consecutive matching blocks next to pos (not counting pos), up to limit. */
    public static int count(BlockGetter level, BlockPos pos, Direction direction, Block block, int limit) {
        int found = 0;
        while (found < limit && level.getBlockState(pos.relative(direction, found + 1)).is(block)) {
            found++;
        }
        return found;
    }

    /** Where the next block of this column would go, or null if it cannot grow. */
    public static BlockPos growthSpot(LevelReader level, BlockPos pos, Block block, int max) {
        int above = count(level, pos, Direction.UP, block, max);
        int below = count(level, pos, Direction.DOWN, block, max);
        if (above + below + 1 >= max) {
            return null;
        }
        BlockPos spot = pos.above(above + 1);
        return !level.isOutsideBuildHeight(spot) && level.isEmptyBlock(spot) ? spot : null;
    }
}
