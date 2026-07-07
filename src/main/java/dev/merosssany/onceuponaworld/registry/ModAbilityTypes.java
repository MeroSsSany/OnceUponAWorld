package dev.merosssany.onceuponaworld.registry;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.ability.SkybornAbilities;
import dev.merosssany.onceuponaworld.mutations.Skyborn;
import dev.merosssany.osmiumlib.OsmiumRegistries;
import dev.merosssany.osmiumlib.util.IAbilityHolder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModAbilityTypes {
    private static final DeferredRegister<IAbilityHolder> ABILITY_HOLDERS = DeferredRegister.create(OsmiumRegistries.ABILITY_HOLDER_KEY, UponAWorld.MODID);
    
    public static final Supplier<IAbilityHolder> SKYBORN_ABILITIES = ABILITY_HOLDERS.register(
            "skyborn",
            () -> SkybornAbilities.create(UponAWorld.getRegistry().get(Skyborn.class))
    );
    
    public static void register(IEventBus bus) {
        ABILITY_HOLDERS.register(bus);
    }
}
