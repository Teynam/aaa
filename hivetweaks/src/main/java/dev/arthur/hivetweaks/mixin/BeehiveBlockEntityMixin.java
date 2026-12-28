package dev.arthur.hivetweaks.mixin;

import dev.arthur.hivetweaks.HiveTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BeehiveBlockEntity.class)
public abstract class BeehiveBlockEntityMixin {

    @Inject(method = "isFull", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$isFull(CallbackInfoReturnable<Boolean> cir) {
        BeehiveBlockEntity hive = (BeehiveBlockEntity) (Object) this;
        cir.setReturnValue(hive.getOccupantCount() >= HiveTweaks.MAX_BEES);
    }

    /** A bee trying to move into a full hive stays outside. */
    @Inject(method = "addOccupant", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$addOccupant(Entity entity, CallbackInfo ci) {
        BeehiveBlockEntity hive = (BeehiveBlockEntity) (Object) this;
        if (hive.getOccupantCount() >= HiveTweaks.MAX_BEES) {
            ci.cancel();
        }
    }

    /** Also caps world generation and hives loaded from a save or an item. */
    @Inject(method = "storeBee", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$storeBee(BeehiveBlockEntity.Occupant occupant, CallbackInfo ci) {
        BeehiveBlockEntity hive = (BeehiveBlockEntity) (Object) this;
        if (hive.getOccupantCount() >= HiveTweaks.MAX_BEES) {
            ci.cancel();
        }
    }

    /** Runs before vanilla releases bees, so a bee leaving this tick is still counted. */
    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void hivetweaks$respawn(Level level, BlockPos pos, BlockState state,
                                           BeehiveBlockEntity hive, CallbackInfo ci) {
        if (!hive.hasData(HiveTweaks.HAD_BEES)) {
            if (!hive.isEmpty() || hive.components().has(HiveTweaks.HAD_BEES_ITEM.get())) {
                hive.setData(HiveTweaks.HAD_BEES, true);
            } else {
                return;
            }
        }

        if (!hive.isEmpty()) {
            if (hive.hasData(HiveTweaks.EMPTY_SINCE)) {
                hive.removeData(HiveTweaks.EMPTY_SINCE);
            }
            return;
        }

        long now = level.getGameTime();
        if (!hive.hasData(HiveTweaks.EMPTY_SINCE)) {
            hive.setData(HiveTweaks.EMPTY_SINCE, now);
        } else if (now - hive.getData(HiveTweaks.EMPTY_SINCE) > HiveTweaks.RESPAWN_DELAY) {
            for (int i = 0; i < HiveTweaks.MAX_BEES; i++) {
                hive.storeBee(BeehiveBlockEntity.Occupant.create(0));
            }
            hive.removeData(HiveTweaks.EMPTY_SINCE);
            hive.setChanged();
        }
    }
}
