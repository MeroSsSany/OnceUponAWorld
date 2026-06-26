package dev.merosssany.onceuponaworld.blocks;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.entity.CoreBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UponAWorld.MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, UponAWorld.MODID);

    public static final DeferredHolder<Block, CoreBlock> CORE_BLOCK = BLOCKS.register("magic_core", CoreBlock::create);
    
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoreBlockEntity>> CORE_BLOCK_ENTITY = BLOCK_ENTITY.register("magic_core", () -> BlockEntityType.Builder.of(CoreBlockEntity::new, CORE_BLOCK.get()).build(null));
    
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITY.register(bus);
    }
}
