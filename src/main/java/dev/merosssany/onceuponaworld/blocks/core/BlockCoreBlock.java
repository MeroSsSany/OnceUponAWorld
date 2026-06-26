package dev.merosssany.onceuponaworld.blocks.core;

import com.mojang.serialization.MapCodec;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.blocks.entity.core.BlockCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BlockCoreBlock extends CoreBlock<BlockCoreBlockEntity> {
    public static final MapCodec<BlockCoreBlock> CODEC = simpleCodec(BlockCoreBlock::new);
    
    public BlockCoreBlock(Properties properties) {
        super(properties);
    }
    
    public static BlockCoreBlock create() {
        return new BlockCoreBlock(apply(Properties.of()));
    }
    
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    
    @Override
    public BlockEntity create(BlockPos pos, BlockState state) {
        return new BlockCoreBlockEntity(pos, state);
    }
    
    @Override
    public BlockEntityType<BlockCoreBlockEntity> getType() {
        return ModBlocks.BLOCK_CORE_BLOCK_ENTITY.get();
    }
}
