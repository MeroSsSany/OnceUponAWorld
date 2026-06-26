package dev.merosssany.onceuponaworld.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.entity.core.CoreBlockEntity;
import dev.merosssany.onceuponaworld.models.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CoreRenderer implements BlockEntityRenderer<CoreBlockEntity> {
    public static final ResourceLocation ACTIVE = ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "textures/entity/core_aura.png");
    
    private final ModelPart part;
    private static final Vector3f direction = new Vector3f(0.5f, 1, 0.5f).normalize();
    
    public CoreRenderer(BlockEntityRendererProvider.Context context) {
        part = context.bakeLayer(ModelLayers.CORE_MODEL_LOCATION);
    }
    
    @Override
    public void render(
            CoreBlockEntity core,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        if (core.isActive()) {
            float rotations = (core.tick + partialTick) * 0.05f;
            float t = core.tick + partialTick;
            float yOffset = Mth.sin(t * 0.1F) * 0.15F;
            
            poseStack.pushPose();
            
            poseStack.translate(0.5F, 0.5F + yOffset, 0.5F);
            poseStack.mulPose(new Quaternionf().rotateAxis(rotations, direction));
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(core.getCore()));
            part.getChild("core").render(poseStack, consumer, 15728880, packedOverlay);
            
            poseStack.popPose();
            
            poseStack.pushPose();
            
            poseStack.translate(0.5f, 0.5f + yOffset, 0.5f);
            poseStack.mulPose(new Quaternionf().rotateAxis(-rotations * 2, direction));
            poseStack.scale(1.25f, 1.25f, 1.25f);
            
            VertexConsumer outer = buffer.getBuffer(RenderType.entityCutoutNoCull(ACTIVE));
            part.getChild("aura").render(poseStack, outer, 15728880, packedOverlay);
            
            poseStack.popPose();
        } else {
            poseStack.pushPose();
            
            poseStack.translate(0.5f, 3f / 16f, 0.5f);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(core.getCore()));
            int block = (packedLight >> 4) & 0xF;
            int sky = (packedLight >> 20) & 0xF;

            block = Math.max(0, block - 4);
            sky = Math.max(0, sky - 4);
            
            int darkerLight = (block << 4) | (sky << 20);
            
            part.getChild("core").render(
                    poseStack,
                    consumer,
                    darkerLight,
                    packedOverlay
            );
            
            poseStack.popPose();
        }
    }
    
    public static LayerDefinition createCoreLayer() {
        MeshDefinition definition = new MeshDefinition();
        
        definition.getRoot().addOrReplaceChild("core",
        CubeListBuilder.create().texOffs(0, 0).addBox(-3,-3, -3, 6, 6, 6), PartPose.ZERO);
        
        definition.getRoot().addOrReplaceChild("aura", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -4, 8, 8, 8), PartPose.ZERO);
        
        return LayerDefinition.create(definition, 32, 32);
    }
}
