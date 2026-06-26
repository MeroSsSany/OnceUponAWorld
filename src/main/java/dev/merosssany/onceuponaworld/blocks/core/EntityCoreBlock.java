package dev.merosssany.onceuponaworld.blocks.core;

import com.mojang.serialization.MapCodec;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.blocks.entity.core.EntityCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class EntityCoreBlock extends CoreBlock<EntityCoreBlockEntity> {
    public static final MapCodec<EntityCoreBlock> CODEC = simpleCodec(EntityCoreBlock::new);
    
    public EntityCoreBlock(Properties properties) {
        super(properties);
    }
    
    public static EntityCoreBlock create() {
        return new EntityCoreBlock(apply(Properties.of()));
    }
    
    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    
    @Override
    public BlockEntity create(BlockPos pos, BlockState state) {
        return new EntityCoreBlockEntity(pos, state);
    }
    
    @Override
    public BlockEntityType<EntityCoreBlockEntity> getType() {
        return ModBlocks.ENTITY_CORE_BLOCK_ENTITY.get();
    }
}
