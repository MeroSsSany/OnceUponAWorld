package dev.merosssany.onceuponaworld.registry;

import dev.merosssany.onceuponaworld.UponAWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSoundEvents {
    private static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, UponAWorld.MODID);
    
    public static final DeferredHolder<SoundEvent, SoundEvent> HEARTBEAT = SOUND_EVENTS.register(
            "heartbeat",
            () -> SoundEvent.createFixedRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "heartbeat"),
                    8
            )
    );
    
    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
