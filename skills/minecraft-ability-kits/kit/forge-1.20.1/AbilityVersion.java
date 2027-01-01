package com.example.examplemod.ability;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.util.function.Consumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Client. What Minecraft 1.20.1 writes in its own way. */
final class AbilityVersion {
    private AbilityVersion() {
    }

    static ResourceLocation id(String id) {
        return new ResourceLocation(id);
    }

    /** World quads with the shader that is set. */
    static void draw(PoseStack.Pose pose, Consumer<AbilityDraw.Sink> corners) {
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        corners.accept((x, y, z, u, v, red, green, blue, alpha) ->
                b.vertex(pose.pose(), (float) x, (float) y, (float) z).uv((float) u, (float) v).color(red, green, blue, alpha).endVertex());
        BufferUploader.drawWithShader(b.end());
    }

    /** One corner for a render type of the game. */
    static void entityVertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light, int rgb, int alpha) {
        out.vertex(pose.pose(), x, y, z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0, 1, 0).endVertex();
    }

    /** The whole screen, in clip space, with the shader that is set. */
    static void screenQuad() {
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.vertex(-1, -1, 0).endVertex();
        b.vertex(1, -1, 0).endVertex();
        b.vertex(1, 1, 0).endVertex();
        b.vertex(-1, 1, 0).endVertex();
        BufferUploader.drawWithShader(b.end());
    }

    /** The model as it stands now, five numbers for each corner. */
    static float[] shape(EntityModel<?> model, PoseStack stack) {
        Corners out = new Corners();
        model.renderToBuffer(stack, out, 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        return out.list.toFloatArray();
    }

    /** Takes down the corners that a model draws: x, y, z, u, v. */
    private static final class Corners implements VertexConsumer {
        final FloatArrayList list = new FloatArrayList();

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            list.add((float) x);
            list.add((float) y);
            list.add((float) z);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            list.add(u);
            list.add(v);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
