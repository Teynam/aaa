package dev.arthur.hivetweaks.mixin;

import net.minecraft.world.entity.animal.Bee;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bees can never become angry, so they never sting. */
@Mixin(Bee.class)
public abstract class BeeMixin {

    @Inject(method = "setRemainingPersistentAngerTime", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$neverAngry(int time, CallbackInfo ci) {
        if (time > 0) {
            ci.cancel();
        }
    }
}
