package com.arthur.canebamboo.mixin;

import com.arthur.canebamboo.Columns;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.BambooFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces bamboo generation: uniform stalks, 1 to 7 tall. */
@Mixin(BambooFeature.class)
public abstract class BambooFeatureMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void canebamboo$place(FeaturePlaceContext<ProbabilityFeatureConfiguration> context,
                                  CallbackInfoReturnable<Boolean> cir) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        // A later attempt can start on top of an earlier stalk, so count what is already there.
        int below = Columns.count(level, origin, Direction.DOWN, Blocks.BAMBOO, Columns.BAMBOO_MAX);
        if (below >= Columns.BAMBOO_MAX || !level.isEmptyBlock(origin)
                || !Columns.bamboo().canSurvive(level, origin)) {
            cir.setReturnValue(false);
            return;
        }

        int height = Math.min(1 + random.nextInt(Columns.BAMBOO_MAX), Columns.BAMBOO_MAX - below);

        // Same podzol patches as vanilla.
        if (random.nextFloat() < context.config().probability) {
            int radius = random.nextInt(4) + 1;
            BlockPos.MutableBlockPos ground = new BlockPos.MutableBlockPos();
            for (int x = origin.getX() - radius; x <= origin.getX() + radius; x++) {
                for (int z = origin.getZ() - radius; z <= origin.getZ() + radius; z++) {
                    int dx = x - origin.getX();
                    int dz = z - origin.getZ();
                    if (dx * dx + dz * dz <= radius * radius) {
                        ground.set(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
                        if (level.getBlockState(ground).is(BlockTags.DIRT)) {
                            level.setBlock(ground, Blocks.PODZOL.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        BlockPos.MutableBlockPos pos = origin.mutable();
        for (int i = 0; i < height && level.isEmptyBlock(pos); i++) {
            level.setBlock(pos, Columns.bamboo(), 2);
            pos.move(Direction.UP);
        }
        cir.setReturnValue(true);
    }
}
