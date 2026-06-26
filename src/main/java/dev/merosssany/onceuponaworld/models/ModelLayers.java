package dev.merosssany.onceuponaworld.models;

import dev.merosssany.onceuponaworld.UponAWorld;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public class ModelLayers {
    public static final ModelLayerLocation CORE_MODEL_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "magic_core"),
            "main"
    );
}
