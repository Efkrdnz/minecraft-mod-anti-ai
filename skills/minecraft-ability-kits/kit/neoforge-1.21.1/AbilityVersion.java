package com.example.examplemod.ability;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.util.function.Consumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Client. What Minecraft 1.21.1 writes in its own way. */
final class AbilityVersion {
    private AbilityVersion() {
    }

    static ResourceLocation id(String id) {
        return ResourceLocation.parse(id);
    }

    /** World quads with the shader that is set. */
    static void draw(PoseStack.Pose pose, Consumer<AbilityDraw.Sink> corners) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        corners.accept((x, y, z, u, v, red, green, blue, alpha) ->
                b.addVertex(pose, (float) x, (float) y, (float) z).setUv((float) u, (float) v).setColor(red, green, blue, alpha));
        MeshData mesh = b.build();                                       // null when there was nothing to draw
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }

    /** One corner for a render type of the game. */
    static void entityVertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light, int rgb, int alpha) {
        out.addVertex(pose, x, y, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    /** The whole screen, in clip space, with the shader that is set. */
    static void screenQuad() {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.addVertex(-1, -1, 0);
        b.addVertex(1, -1, 0);
        b.addVertex(1, 1, 0);
        b.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** The model as it stands now, five numbers for each corner. */
    static float[] shape(EntityModel<?> model, PoseStack stack) {
        Corners out = new Corners();
        model.renderToBuffer(stack, out, 0xF000F0, OverlayTexture.NO_OVERLAY, -1);
        return out.list.toFloatArray();
    }

    /** Takes down the corners that a model draws: x, y, z, u, v. */
    private static final class Corners implements VertexConsumer {
        final FloatArrayList list = new FloatArrayList();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            list.add(x);
            list.add(y);
            list.add(z);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            list.add(u);
            list.add(v);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }
}
