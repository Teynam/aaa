package com.arthur.canebamboo.mixin;

import com.arthur.canebamboo.Columns;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BambooStalkBlock.class)
public abstract class BambooStalkBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void canebamboo$noNaturalGrowth(BlockState state, ServerLevel level, BlockPos pos,
                                            RandomSource random, CallbackInfo ci) {
        ci.cancel();
    }

    /** Player placement: always a thick, leafless stalk, never a sapling, never above 7. */
    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
    private void canebamboo$uniformPlacement(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        if (cir.getReturnValue() == null) {
            return;
        }
        int below = Columns.count(context.getLevel(), context.getClickedPos(), Direction.DOWN,
                Blocks.BAMBOO, Columns.BAMBOO_MAX);
        cir.setReturnValue(below >= Columns.BAMBOO_MAX ? null : Columns.bamboo());
    }

    @Inject(method = "isValidBonemealTarget", at = @At("HEAD"), cancellable = true)
    private void canebamboo$canBonemeal(LevelReader level, BlockPos pos, BlockState state,
                                        CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Columns.growthSpot(level, pos, Blocks.BAMBOO, Columns.BAMBOO_MAX) != null);
    }

    @Inject(method = "isBonemealSuccess", at = @At("HEAD"), cancellable = true)
    private void canebamboo$alwaysSucceeds(Level level, RandomSource random, BlockPos pos, BlockState state,
                                           CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    @Inject(method = "performBonemeal", at = @At("HEAD"), cancellable = true)
    private void canebamboo$growOne(ServerLevel level, RandomSource random, BlockPos pos, BlockState state,
                                    CallbackInfo ci) {
        BlockPos spot = Columns.growthSpot(level, pos, Blocks.BAMBOO, Columns.BAMBOO_MAX);
        if (spot != null) {
            level.setBlockAndUpdate(spot, Columns.bamboo());
        }
        ci.cancel();
    }
}
