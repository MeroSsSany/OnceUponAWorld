package dev.merosssany.onceuponaworld.attachment;

import dev.merosssany.onceuponaworld.UponAWorld;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, UponAWorld.MODID);
    
    public static final Supplier<AttachmentType<PlayerMutations>> PLAYER_MUTATION = ATTACHMENT.register(
            "player_mutations",
            () -> AttachmentType.builder(PlayerMutations::empty)
                    .serialize(PlayerMutations.CODEC)
                    .copyOnDeath()
                    .sync(ByteBufCodecs.fromCodec(PlayerMutations.CODEC))
                    .build()
    );
    
    public static void register(IEventBus bus) {
        ATTACHMENT.register(bus);
    }
}
