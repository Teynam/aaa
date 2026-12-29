package com.arthur.canebamboo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.BlockColumnFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops sugar cane from generating beside ice. */
@Mixin(BlockColumnFeature.class)
public abstract class BlockColumnFeatureMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void canebamboo$noCaneByIce(FeaturePlaceContext<BlockColumnConfiguration> context,
                                        CallbackInfoReturnable<Boolean> cir) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        boolean isCane = context.config().layers().stream()
                .anyMatch(layer -> layer.state().getState(context.random(), origin).is(Blocks.SUGAR_CANE));
        if (!isCane) {
            return;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = origin.below().relative(direction);
            // Water only freezes after plants are placed, so also check whether it is going to.
            boolean willFreeze = level.getFluidState(side).is(FluidTags.WATER)
                    && level.getHeight(Heightmap.Types.MOTION_BLOCKING, side.getX(), side.getZ()) - 1 == side.getY()
                    && level.getBiome(side).value().shouldFreeze(level, side, false);
            if (willFreeze || level.getBlockState(side).is(BlockTags.ICE)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
