package dev.merosssany.onceuponaworld.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.NotNull;

public class TranslucentBufferSource implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final int alpha; // 0 to 255

    public TranslucentBufferSource(MultiBufferSource delegate, int alpha) {
        this.delegate = delegate;
        this.alpha = Math.max(0, Math.min(255, alpha));
    }

    @Override
    public @NotNull VertexConsumer getBuffer(@NotNull RenderType renderType) {
        VertexConsumer consumer = delegate.getBuffer(renderType);
        return new AlphaVertexConsumer(consumer, alpha);
    }

    private record AlphaVertexConsumer(VertexConsumer delegate, int alpha) implements VertexConsumer {
        @Override
        public @NotNull VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setColor(int red, int green, int blue, int ignoredAlpha) {
            delegate.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setColor(int argb) {
            int rgbOnly = argb & 0x00FFFFFF;
            int forcedArgb = (alpha << 24) | rgbOnly;
            delegate.setColor(forcedArgb);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }
}