package dev.merosssany.onceuponaworld.events;

import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.models.ModelLayers;
import dev.merosssany.onceuponaworld.renderer.CoreRenderer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
            ModBlocks.CORE_BLOCK_ENTITY.get(),
            CoreRenderer::new
        );
    }
    
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
                ModelLayers.CORE_MODEL_LOCATION,
                CoreRenderer::createCoreLayer
        );
    }
}