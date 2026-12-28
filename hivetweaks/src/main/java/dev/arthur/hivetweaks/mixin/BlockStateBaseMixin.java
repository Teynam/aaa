package dev.arthur.hivetweaks.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Glowstone: as hard as stone, and drops only with a pickaxe. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$hardness(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (((BlockBehaviour.BlockStateBase) (Object) this).getBlock() == Blocks.GLOWSTONE) {
            cir.setReturnValue(1.5F);
        }
    }

    @Inject(method = "requiresCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$needsTool(CallbackInfoReturnable<Boolean> cir) {
        if (((BlockBehaviour.BlockStateBase) (Object) this).getBlock() == Blocks.GLOWSTONE) {
            cir.setReturnValue(true);
        }
    }
}
