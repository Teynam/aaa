package dev.arthur.hivetweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.TwistingVinesBlock;
import net.minecraft.world.level.block.WeepingVinesBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

final class Events {
    private Events() {
    }

    static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();

        // No honeycomb harvesting from bee nests or beehives.
        if (state.getBlock() instanceof BeehiveBlock && stack.canPerformAction(ItemAbilities.SHEARS_HARVEST)) {
            event.setUseBlock(TriState.FALSE);
        }

        // Right-clicking a berried vine normally picks the berry before bone meal is tried.
        if (stack.is(Items.BONE_MEAL) && canExtendVine(level, pos, state)) {
            event.setUseBlock(TriState.FALSE);
        }
    }

    /** Bees never pick a target, so they do not chase anyone. */
    static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Bee && event.getNewAboutToBeSetTarget() != null) {
            event.setCanceled(true);
        }
    }

    /** Stops shears from capping the growth of weeping, twisting and cave vines. */
    static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() != ItemAbilities.SHEARS_TRIM) {
            return;
        }
        Block block = event.getState().getBlock();
        if (block instanceof WeepingVinesBlock || block instanceof TwistingVinesBlock
                || block instanceof CaveVinesBlock) {
            event.setCanceled(true);
        }
    }

    /** Bone meal on the berried tip of a glow berry vine adds one more segment below. */
    static void onBonemeal(BonemealEvent event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        if (!canExtendVine(level, pos, state)) {
            return;
        }
        if (!level.isClientSide) {
            int age = Math.min(state.getValue(BlockStateProperties.AGE_25) + 1, 25);
            // The old tip turns into a body segment by itself and keeps its berry.
            level.setBlockAndUpdate(pos.below(),
                    Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25, age));
            Player player = event.getPlayer(); // null for dispensers
            if (player == null || !player.hasInfiniteMaterials()) {
                event.getStack().shrink(1);
            }
        }
        event.setSuccessful(true);
    }

    private static boolean canExtendVine(Level level, BlockPos pos, BlockState state) {
        return state.is(Blocks.CAVE_VINES)
                && state.getValue(BlockStateProperties.BERRIES)
                && !level.isOutsideBuildHeight(pos.below())
                && level.isEmptyBlock(pos.below());
    }

    static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBlockEntity() instanceof BeehiveBlockEntity hive) || !hive.hasData(HiveTweaks.HAD_BEES)) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.is(event.getState().getBlock().asItem())) {
                stack.set(HiveTweaks.HAD_BEES_ITEM.get(), true);
            }
        }
    }
}
