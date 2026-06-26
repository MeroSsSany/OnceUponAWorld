package dev.merosssany.onceuponaworld.blocks.core;

import com.mojang.serialization.MapCodec;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.blocks.entity.core.ItemCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class ItemCoreBlock extends CoreBlock<ItemCoreBlockEntity> {
    public static final MapCodec<ItemCoreBlock> CODEC = simpleCodec(ItemCoreBlock::new);
    
    public ItemCoreBlock(Properties properties) {
        super(properties);
    }
    
    public static ItemCoreBlock create() {
        return new ItemCoreBlock(apply(Properties.of()));
    }
    
    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    
    @Override
    public BlockEntity create(BlockPos pos, BlockState state) {
        return new ItemCoreBlockEntity(pos, state);
    }
    
    @Override
    public BlockEntityType<ItemCoreBlockEntity> getType() {
        return ModBlocks.ITEM_CORE_BLOCK_ENTITY.get();
    }
}
