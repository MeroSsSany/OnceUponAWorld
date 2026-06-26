package dev.merosssany.onceuponaworld.blocks.entity.core;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class MagicCoreBlockEntity extends CoreBlockEntity{
    public MagicCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.MAGIC_CORE_BLOCK_ENTITY.get(), pos, blockState);
    }
    
    public ResourceLocation getCore() {
        return ResourceLocation.fromNamespaceAndPath(
                UponAWorld.MODID,
                "textures/entity/core/magic.png"
        );
    }
}
