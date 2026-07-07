package dev.merosssany.onceuponaworld.events;

import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.models.ModelLayers;
import dev.merosssany.onceuponaworld.renderer.CoreItemRenderer;
import dev.merosssany.onceuponaworld.renderer.CoreRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;

public class ModClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
            ModBlocks.MAGIC_CORE_BLOCK_ENTITY.get(),
            CoreRenderer::new
        );
        
        event.registerBlockEntityRenderer(
                ModBlocks.BLOCK_CORE_BLOCK_ENTITY.get(),
                CoreRenderer::new
        );
        
        event.registerBlockEntityRenderer(
                ModBlocks.ENTITY_CORE_BLOCK_ENTITY.get(),
                CoreRenderer::new
        );
        
        event.registerBlockEntityRenderer(
                ModBlocks.ITEM_CORE_BLOCK_ENTITY.get(),
                CoreRenderer::new
        );
    }
    
    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        // Create an anonymous handler that supplies your CoreItemRenderer
        IClientItemExtensions customRendererExtension = new IClientItemExtensions() {
            @Override
            public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return CoreItemRenderer.INSTANCE;
            }
        };
        
        event.registerItem(customRendererExtension,
                ModBlocks.MAGIC_CORE_BLOCK_ITEM.get(),
                ModBlocks.ITEM_CORE_BLOCK_ITEM.get(),
                ModBlocks.ENTITY_CORE_BLOCK_ITEM.get(),
                ModBlocks.BLOCK_CORE_BLOCK_ITEM.get()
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