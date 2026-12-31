package com.arthur.canebamboo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;

/** Handles sugar cane bone meal before other mods can, so it never grows past the limit. */
@EventBusSubscriber(modid = CaneBamboo.MOD_ID)
public final class CaneBoneMealGuard {
    private CaneBoneMealGuard() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void onBonemeal(BonemealEvent event) {
        if (!event.getState().is(Blocks.SUGAR_CANE)) {
            return;
        }
        Level level = event.getLevel();
        BlockPos spot = Columns.growthSpot(level, event.getPos(), Blocks.SUGAR_CANE, Columns.CANE_MAX);
        if (spot != null && !level.isClientSide) {
            level.setBlockAndUpdate(spot, Blocks.SUGAR_CANE.defaultBlockState());
            event.getStack().shrink(1);
        }
        // Also cancels the event, so nothing else acts on this bone meal.
        event.setSuccessful(spot != null);
    }
}
