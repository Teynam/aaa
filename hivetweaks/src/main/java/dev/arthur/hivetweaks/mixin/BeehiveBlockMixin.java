package dev.arthur.hivetweaks.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeehiveBlock.class)
public abstract class BeehiveBlockMixin {

    /** Mining a bee nest with shears drops it with its bees, and none come out angry. */
    @Inject(method = "playerDestroy", at = @At("HEAD"), cancellable = true)
    private void hivetweaks$shearsKeepBees(Level level, Player player, BlockPos pos, BlockState state,
                                           BlockEntity blockEntity, ItemStack tool, CallbackInfo ci) {
        if (state.is(Blocks.BEE_NEST) && tool.canPerformAction(ItemAbilities.SHEARS_DIG)) {
            player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
            player.causeFoodExhaustion(0.005F);
            Block.dropResources(state, level, pos, blockEntity, player, tool);
            ci.cancel();
        }
    }

    /** Taking honey always counts as smoked: the bees stay inside and calm. */
    @Redirect(method = "useItemOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/CampfireBlock;isSmokeyPos(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean hivetweaks$alwaysSmoked(Level level, BlockPos pos) {
        return true;
    }
}
