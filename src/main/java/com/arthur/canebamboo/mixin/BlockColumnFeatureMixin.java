package com.arthur.canebamboo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.BlockColumnFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops sugar cane generating beside ice, or beside water that is cold enough to freeze. */
@Mixin(BlockColumnFeature.class)
public abstract class BlockColumnFeatureMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void canebamboo$noCaneByIce(FeaturePlaceContext<BlockColumnConfiguration> context,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (context.config().layers().isEmpty()) {
            return;
        }
        BlockStateProvider provider = context.config().layers().get(0).state();
        BlockPos origin = context.origin();
        // Only simple providers, so that no random numbers are used up for other columns.
        if (!(provider instanceof SimpleStateProvider)
                || !provider.getState(context.random(), origin).is(Blocks.SUGAR_CANE)) {
            return;
        }
        WorldGenLevel level = context.level();
        // Water freezes after plants are placed, so the temperature has to be checked too.
        boolean icy = level.getBiome(origin).value().coldEnoughToSnow(origin.below());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            icy |= level.getBlockState(origin.below().relative(direction)).is(BlockTags.ICE);
        }
        if (icy) {
            cir.setReturnValue(false);
        }
    }
}
