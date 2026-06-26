package dev.merosssany.onceuponaworld;

import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.events.ClientEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(UponAWorld.MODID)
public class UponAWorld {
    public static final String MODID = "once_upon_a_world";
    
    public UponAWorld(IEventBus bus) {
        ModBlocks.register(bus);
        bus.register(ClientEvents.class);
    }
}
