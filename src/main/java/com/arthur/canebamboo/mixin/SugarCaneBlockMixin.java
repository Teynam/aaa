package com.arthur.canebamboo.mixin;

import com.arthur.canebamboo.Columns;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SugarCaneBlock.class)
public abstract class SugarCaneBlockMixin implements BonemealableBlock {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void canebamboo$noNaturalGrowth(BlockState state, ServerLevel level, BlockPos pos,
                                            RandomSource random, CallbackInfo ci) {
        ci.cancel();
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return Columns.growthSpot(level, pos, (Block) (Object) this, Columns.CANE_MAX) != null;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        Block cane = (Block) (Object) this;
        BlockPos spot = Columns.growthSpot(level, pos, cane, Columns.CANE_MAX);
        if (spot != null) {
            level.setBlockAndUpdate(spot, cane.defaultBlockState());
        }
    }
}
