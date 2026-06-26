package dev.merosssany.onceuponaworld.blocks.entity.core;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class ItemCoreBlockEntity extends CoreBlockEntity {
    public ItemCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.ITEM_CORE_BLOCK_ENTITY.get(), pos, blockState);
    }
    
    public ResourceLocation getCore() {
        return ResourceLocation.fromNamespaceAndPath(
                UponAWorld.MODID,
                "textures/entity/core/item.png"
        );
    }
}
