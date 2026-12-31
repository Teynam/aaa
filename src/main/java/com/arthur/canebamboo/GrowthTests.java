package com.arthur.canebamboo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CaneBamboo.MOD_ID)
@PrefixGameTestTemplate(false)
public class GrowthTests {
    @GameTest(template = "empty")
    public static void caneStopsAtFour(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.SAND);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos water = new BlockPos(2, 1, 2).relative(d);
            helper.setBlock(water.below(), Blocks.STONE);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (!water.relative(side).equals(new BlockPos(2, 1, 2))) {
                    helper.setBlock(water.relative(side), Blocks.STONE);
                }
            }
            helper.setBlock(water, Blocks.WATER);
        }
        // Stand-in for another mod that grows cane through the bone meal event, ignoring any limit.
        NeoForge.EVENT_BUS.addListener((BonemealEvent event) -> {
            if (event.getState().is(Blocks.SUGAR_CANE)) {
                BlockPos.MutableBlockPos top = event.getPos().mutable();
                while (event.getLevel().getBlockState(top).is(Blocks.SUGAR_CANE)) {
                    top.move(Direction.UP);
                }
                event.getLevel().setBlockAndUpdate(top, Blocks.SUGAR_CANE.defaultBlockState());
                event.setSuccessful(true);
            }
        });
        check(helper, Blocks.SUGAR_CANE, 4);
    }

    @GameTest(template = "empty")
    public static void bambooStopsAtSeven(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.SAND);
        check(helper, Blocks.BAMBOO, 7);
    }

    /** Uses bone meal 20 times on the top and on the bottom block, then measures the column. */
    private static void check(GameTestHelper helper, Block block, int expected) {
        BlockPos base = new BlockPos(2, 2, 2);
        helper.setBlock(base, block);
        ItemStack meal = new ItemStack(Items.BONE_MEAL, 64);
        for (int i = 0; i < 20; i++) {
            int height = Columns.count(helper.getLevel(), helper.absolutePos(base.below()), Direction.UP, block, 40);
            BlockPos target = i % 2 == 0 ? base : base.above(Math.max(0, height - 1));
            BoneMealItem.applyBonemeal(meal, helper.getLevel(), helper.absolutePos(target), null);
        }
        int height = Columns.count(helper.getLevel(), helper.absolutePos(base.below()), Direction.UP, block, 40);
        helper.assertTrue(height == expected, "height was " + height + ", expected " + expected);
        int used = 64 - meal.getCount();
        helper.assertTrue(used == expected - 1, "used " + used + " bone meal");
        helper.succeed();
    }
}
