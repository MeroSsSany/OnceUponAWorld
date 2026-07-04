package dev.merosssany.onceuponaworld.registry;

import dev.merosssany.onceuponaworld.UponAWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> FADED = ResourceKey.create(
        Registries.DAMAGE_TYPE, 
        ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "faded")
    );
    
    public static final ResourceKey<DamageType> DISSOLVED_IN_WATER = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "melt_water")
    );
    
    public static final ResourceKey<DamageType> DISSOLVED_IN_RAIN = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "melt_rain")
    );
    public static final ResourceKey<DamageType> CLAUSTROPHOBIA = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "claustrophobia")
    );
}