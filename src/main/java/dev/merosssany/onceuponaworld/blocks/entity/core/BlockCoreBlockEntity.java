package dev.merosssany.onceuponaworld.blocks.entity.core;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class BlockCoreBlockEntity extends CoreBlockEntity {
    public BlockCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.BLOCK_CORE_BLOCK_ENTITY.get(), pos, blockState);
    }
    
    public ResourceLocation getCore() {
        return ResourceLocation.fromNamespaceAndPath(
                UponAWorld.MODID,
                "textures/entity/core/block.png"
        );
    }
}
