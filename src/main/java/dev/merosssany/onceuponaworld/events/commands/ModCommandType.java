package dev.merosssany.onceuponaworld.events.commands;

import dev.merosssany.onceuponaworld.UponAWorld;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ModCommandType {
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPE = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, UponAWorld.MODID);
    
    public static final DeferredHolder<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<MutationCommandType>> MUTATION = ARGUMENT_TYPE.register("mutation_command_type", () -> SingletonArgumentInfo.contextFree(MutationCommandType::new));
    
    public static void register(IEventBus bus) {
        ARGUMENT_TYPE.register(bus);
        bus.addListener(ModCommandType::registerTypeInfo);
    }
    
    private static void registerTypeInfo(RegisterEvent event) {
        event.register(Registries.COMMAND_ARGUMENT_TYPE, h -> {
            ArgumentTypeInfos.registerByClass(MutationCommandType.class, MUTATION.get());
        });
    }
}
