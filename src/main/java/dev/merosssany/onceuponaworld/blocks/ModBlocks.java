package dev.merosssany.onceuponaworld.blocks;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.core.*;
import dev.merosssany.onceuponaworld.blocks.entity.core.*;
import dev.merosssany.onceuponaworld.blocks.entity.DeepslateKeyHoleEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UponAWorld.MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, UponAWorld.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, UponAWorld.MODID);
    
    // ==================== BLOCKS ====================
    public static final DeferredHolder<Block, MagicCoreBlock> MAGIC_CORE_BLOCK = BLOCKS.register("magic_core", MagicCoreBlock::create);
    public static final DeferredHolder<Block, ItemCoreBlock> ITEM_CORE_BLOCK = BLOCKS.register("item_core", ItemCoreBlock::create);
    public static final DeferredHolder<Block, EntityCoreBlock> ENTITY_CORE_BLOCK = BLOCKS.register("entity_core", EntityCoreBlock::create);
    public static final DeferredHolder<Block, BlockCoreBlock> BLOCK_CORE_BLOCK = BLOCKS.register("block_core", BlockCoreBlock::create);
    public static final DeferredHolder<Block, DeepslateKeyHole> DEEPSLATE_KEY_HOLE = BLOCKS.register("deepslate_keyhole", DeepslateKeyHole::create);
    
    // ==================== BLOCK ITEMS ====================
    // 2. Register matching BlockItems using the block references above
    public static final DeferredHolder<Item, BlockItem> MAGIC_CORE_BLOCK_ITEM = ITEMS.register("magic_core", () -> new BlockItem(MAGIC_CORE_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ITEM_CORE_BLOCK_ITEM = ITEMS.register("item_core", () -> new BlockItem(ITEM_CORE_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ENTITY_CORE_BLOCK_ITEM = ITEMS.register("entity_core", () -> new BlockItem(ENTITY_CORE_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> BLOCK_CORE_BLOCK_ITEM = ITEMS.register("block_core", () -> new BlockItem(BLOCK_CORE_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> DEEPSLATE_KEY_HOLE_ITEM = ITEMS.register("deepslate_keyhole", () -> new BlockItem(DEEPSLATE_KEY_HOLE.get(), new Item.Properties()));
    
    // ==================== BLOCK ENTITIES ====================
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MagicCoreBlockEntity>> MAGIC_CORE_BLOCK_ENTITY = BLOCK_ENTITY.register("magic_core", () -> BlockEntityType.Builder.of(MagicCoreBlockEntity::new, MAGIC_CORE_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemCoreBlockEntity>> ITEM_CORE_BLOCK_ENTITY = BLOCK_ENTITY.register("item_core", () -> BlockEntityType.Builder.of(ItemCoreBlockEntity::new, ITEM_CORE_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockCoreBlockEntity>> BLOCK_CORE_BLOCK_ENTITY = BLOCK_ENTITY.register("block_core", () -> BlockEntityType.Builder.of(BlockCoreBlockEntity::new, BLOCK_CORE_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EntityCoreBlockEntity>> ENTITY_CORE_BLOCK_ENTITY = BLOCK_ENTITY.register("entity_core", () -> BlockEntityType.Builder.of(EntityCoreBlockEntity::new, ENTITY_CORE_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeepslateKeyHoleEntity>> DEEPSLATE_KEY_HOLE_ENTITY = BLOCK_ENTITY.register("deepslate_keyhole", () -> BlockEntityType.Builder.of(DeepslateKeyHoleEntity::new, DEEPSLATE_KEY_HOLE.get()).build(null));
    
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITY.register(bus);
        ITEMS.register(bus);
    }
}