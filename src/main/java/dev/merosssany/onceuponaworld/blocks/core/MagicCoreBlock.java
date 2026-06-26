package dev.merosssany.onceuponaworld.blocks.core;

import com.mojang.serialization.MapCodec;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.blocks.entity.core.MagicCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class MagicCoreBlock extends CoreBlock<MagicCoreBlockEntity> {
    public static final MapCodec<MagicCoreBlock> CODEC = simpleCodec(MagicCoreBlock::new);
    
    public MagicCoreBlock(Properties properties) {
        super(properties);
    }
    
    public static MagicCoreBlock create() {
        return new MagicCoreBlock(apply(Properties.of()));
    }
    
    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    
    @Override
    public BlockEntity create(BlockPos pos, BlockState state) {
        return new MagicCoreBlockEntity(pos, state);
    }
    
    @Override
    public BlockEntityType<MagicCoreBlockEntity> getType() {
        return ModBlocks.MAGIC_CORE_BLOCK_ENTITY.get();
    }
}
