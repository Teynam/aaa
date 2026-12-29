package com.arthur.canebamboo.mixin;

import com.arthur.canebamboo.Columns;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Saplings left over in existing worlds become normal stalks. */
@Mixin(BambooSaplingBlock.class)
public abstract class BambooSaplingBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void canebamboo$becomeStalk(BlockState state, ServerLevel level, BlockPos pos,
                                        RandomSource random, CallbackInfo ci) {
        level.setBlockAndUpdate(pos, Columns.bamboo());
        ci.cancel();
    }

    @Inject(method = "performBonemeal", at = @At("HEAD"), cancellable = true)
    private void canebamboo$bonemealStalk(ServerLevel level, RandomSource random, BlockPos pos, BlockState state,
                                          CallbackInfo ci) {
        level.setBlockAndUpdate(pos, Columns.bamboo());
        if (level.isEmptyBlock(pos.above())) {
            level.setBlockAndUpdate(pos.above(), Columns.bamboo());
        }
        ci.cancel();
    }
}
