package dev.merosssany.onceuponaworld.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import dev.merosssany.onceuponaworld.blocks.core.CoreBlock;
import dev.merosssany.onceuponaworld.blocks.entity.core.CoreBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class CoreItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final CoreItemRenderer INSTANCE = new CoreItemRenderer();
    
    private final Map<Block, CoreBlockEntity> dummyCache = new HashMap<>();

    public CoreItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(
            @NotNull ItemStack stack, 
            @NotNull ItemDisplayContext displayContext, 
            @NotNull PoseStack poseStack, 
            @NotNull MultiBufferSource buffer, 
            int packedLight, 
            int packedOverlay
    ) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            BlockState defaultState = block.defaultBlockState();
            
            // Dynamically instantiate the right sub-block entity class on demand
            CoreBlockEntity dummyEntity = dummyCache.computeIfAbsent(block, b -> {
                if (b instanceof CoreBlock<?> bc) {
                    var be = bc.newBlockEntity(BlockPos.ZERO, defaultState);
                    if (be instanceof CoreBlockEntity coreBe) {
                        // Set default tick variables so it animates nicely in the inventory menu screen!
                        coreBe.tick = (int) (Minecraft.getInstance().level != null? Minecraft.getInstance().level.getGameTime() : 0);
                        return coreBe;
                    }
                }
                return null;
            });

            if (dummyEntity != null) {
                // Safely update the continuous animation tick cycle on the dummy instance
                if (Minecraft.getInstance().level != null) {
                    dummyEntity.tick = (int) Minecraft.getInstance().level.getGameTime();
                }
                
                // Route directly into your clean CoreRenderer code pipeline
                Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(
                        dummyEntity, 
                        poseStack, 
                        buffer, 
                        packedLight, 
                        packedOverlay
                );
            }
        }
    }
}