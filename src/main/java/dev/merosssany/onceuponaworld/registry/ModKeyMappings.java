package dev.merosssany.onceuponaworld.registry;

import com.mojang.blaze3d.platform.InputConstants;
import dev.merosssany.onceuponaworld.UponAWorld;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = UponAWorld.MODID, value = Dist.CLIENT)
public class ModKeyMappings {
    
    // Define your key mapping holder
    public static final KeyMapping MUTATION_BOOST_KEY = new KeyMapping(
            "key.onceuponaworld.mutation_use_1",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_G,
            "key.categories.onceuponaworld"
    );
    
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(MUTATION_BOOST_KEY);
    }
}