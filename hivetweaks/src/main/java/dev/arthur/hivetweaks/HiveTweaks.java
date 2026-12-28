package dev.arthur.hivetweaks;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

@Mod(HiveTweaks.MODID)
public class HiveTweaks {
    public static final String MODID = "hivetweaks";

    /** Most bees a bee nest or beehive can hold (vanilla: 3). */
    public static final int MAX_BEES = 2;
    /** A hive must be empty for longer than this to get new bees. 24000 ticks = 1 day. */
    public static final long RESPAWN_DELAY = 2 * 24000L;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);

    /** Saved on the block: a bee has been inside at some point. */
    public static final Supplier<AttachmentType<Boolean>> HAD_BEES = ATTACHMENTS.register(
            "had_bees", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());
    /** Saved on the block: game time when it was first seen empty. */
    public static final Supplier<AttachmentType<Long>> EMPTY_SINCE = ATTACHMENTS.register(
            "empty_since", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());
    /** Carries HAD_BEES on the item, so picking the hive up does not forget it. */
    public static final Supplier<DataComponentType<Boolean>> HAD_BEES_ITEM = COMPONENTS.register(
            "had_bees", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    public HiveTweaks(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        COMPONENTS.register(modBus);

        NeoForge.EVENT_BUS.addListener(Events::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(Events::onToolModification);
        NeoForge.EVENT_BUS.addListener(Events::onBonemeal);
        NeoForge.EVENT_BUS.addListener(Events::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(Events::onChangeTarget);
    }
}
