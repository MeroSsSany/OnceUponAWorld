package dev.merosssany.onceuponaworld.registry;

import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.neoforged.bus.api.IEventBus;

public class MutationRegistry extends Registry<String, Mutation> {
    private final IEventBus bus;
    
    public MutationRegistry(IEventBus bus) {
        this.bus = bus;
    }
    
    public void register(Mutation mutation) {
        register(mutation.name, mutation);
        mutation.register(bus);
    }
}
