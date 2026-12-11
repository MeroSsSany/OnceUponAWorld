package dev.merosssany.onceuponaworld;

import com.mojang.logging.LogUtils;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.events.ModClientEvents;
import dev.merosssany.onceuponaworld.events.commands.ModCommandType;
import dev.merosssany.onceuponaworld.mutations.*;
import dev.merosssany.onceuponaworld.registry.ModAbilityTypes;
import dev.merosssany.onceuponaworld.registry.ModSoundEvents;
import dev.merosssany.onceuponaworld.registry.MutationRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(UponAWorld.MODID)
public class UponAWorld {
    public static final String MODID = "once_upon_a_world";
    
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UponAWorld.MODID);
    
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            CREATIVE_MODE_TABS.register("once_upon_a_world_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.DEEPSLATE_KEY_HOLE.get()))
                    .title(Component.translatable("creativetab.once_upon_a_world"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.MAGIC_CORE_BLOCK_ITEM.get());
                        output.accept(ModBlocks.ITEM_CORE_BLOCK_ITEM.get());
                        output.accept(ModBlocks.ENTITY_CORE_BLOCK_ITEM.get());
                        output.accept(ModBlocks.BLOCK_CORE_BLOCK_ITEM.get());
                        output.accept(ModBlocks.DEEPSLATE_KEY_HOLE.get());
                    })
                    .build());
    public static final Logger LOGGER = LogUtils.getLogger();
    private static MutationRegistry registry;
    
    public static MutationRegistry getRegistry() {
        return registry;
    }
    
    public UponAWorld(IEventBus bus) {
        registry = new MutationRegistry(NeoForge.EVENT_BUS);
        registry.register(new Leviathan());
        registry.register(new Carrionborn());
        registry.register(new Umbral());
        registry.register(new Emberborn());
        registry.register(new Skyborn());
        registry.register(new Vampire());
        
        ModBlocks.register(bus);
        bus.register(ModClientEvents.class);
        ModAttachments.register(bus);
        ModCommandType.register(bus);
        ModSoundEvents.register(bus);
//        CREATIVE_MODE_TABS.register(bus);
        ModAbilityTypes.register(bus);
    }
}
