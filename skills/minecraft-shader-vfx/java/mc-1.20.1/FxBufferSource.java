package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Dissolves everything an entity draws: body, armor, held items. For entities you do not own.
 * Call {@link #dissolve} where the entity would be drawn, and cancel the normal drawing.
 * Needs the access transformer lines from references/model-hookup.md.
 */
public record FxBufferSource(MultiBufferSource inner, Pass pass, int data) implements MultiBufferSource {
    public enum Pass { SHADER, HOLES, PAINT }

    /** Baked once with "bake_entity_sheets.py generic". Exact on 64x64 textures, coarser on others. */
    private static final ResourceLocation ANY_MOB = VfxIds.id("textures/vfx/dissolve_64.png");

    public static void dissolve(MultiBufferSource buffers, int seed, float progress, int palette, Consumer<MultiBufferSource> draw) {
        if (Fx.DISSOLVE.usableInWorld()) {
            draw.accept(new FxBufferSource(buffers, Pass.SHADER, FxColor.pack(seed, progress, palette)));
            return;
        }
        // Shader pack on: the ender dragon's two vanilla passes, so the entity is drawn twice.
        draw.accept(new FxBufferSource(buffers, Pass.HOLES, Math.min(255, (int) (progress * 255.0F)) << 24 | 0xFFFFFF));
        draw.accept(new FxBufferSource(buffers, Pass.PAINT, 0));
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        ResourceLocation texture = textureOf(type);
        // Holes first, everything else second, or a shadow or a glint would be drawn twice.
        if (texture == null) return pass == Pass.HOLES ? new Nothing() : inner.getBuffer(type);
        return switch (pass) {
            case SHADER -> new DataColor(inner.getBuffer(FxRenderTypes.model(Fx.DISSOLVE, texture)), data);
            case HOLES -> new DataColor(inner.getBuffer(RenderType.dragonExplosionAlpha(ANY_MOB)), data);
            case PAINT -> inner.getBuffer(RenderType.entityDecal(texture));     // keeps dyes
        };
    }

    /** Null for glint, text, shadows, glowing eyes and energy swirls. Those go through unchanged. */
    private static ResourceLocation textureOf(RenderType type) {
        if (type.format() != DefaultVertexFormat.NEW_ENTITY || type.mode() != VertexFormat.Mode.QUADS || type.isOutline()) return null;
        if (!(type instanceof RenderType.CompositeRenderType composite)) return null;
        String name = type.toString();
        if (name.contains("eyes") || name.contains("swirl") || name.contains("emissive")) return null;
        Optional<ResourceLocation> texture = composite.state().textureState.cutoutTexture();
        return texture.orElse(null);
    }

    /** Models write their own tint. The effect needs its data there, so dyes are lost meanwhile. */
    private record DataColor(VertexConsumer out, int data) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) { out.vertex(x, y, z); return this; }
        @Override public VertexConsumer color(int r, int g, int b, int a) { out.color(data >> 16 & 255, data >> 8 & 255, data & 255, data >>> 24); return this; }
        @Override public VertexConsumer uv(float u, float v) { out.uv(u, v); return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { out.overlayCoords(u, v); return this; }
        @Override public VertexConsumer uv2(int u, int v) { out.uv2(u, v); return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { out.normal(x, y, z); return this; }
        @Override public void endVertex() { out.endVertex(); }
        @Override public void defaultColor(int r, int g, int b, int a) { }
        @Override public void unsetDefaultColor() { }
    }

    private record Nothing() implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) { return this; }
        @Override public VertexConsumer color(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer uv(float u, float v) { return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
        @Override public VertexConsumer uv2(int u, int v) { return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { return this; }
        @Override public void endVertex() { }
        @Override public void defaultColor(int r, int g, int b, int a) { }
        @Override public void unsetDefaultColor() { }
    }
}
