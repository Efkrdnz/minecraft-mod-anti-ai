package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.21.1, NeoForge and Fabric with Mojang names. One NEW_ENTITY vertex, no endVertex. Client only. */
final class VfxVertex {
    private VfxVertex() {
    }

    static void put(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z,
                    float u, float v, int argb, int light) {
        put(out, pose, x, y, z, u, v, argb, OverlayTexture.NO_OVERLAY, light);
    }

    /** For your own shader. {@code argb} is data then: r = time, g = seed, b and a are free. {@code uv1} = first | second << 16. */
    static void put(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z,
                    float u, float v, int argb, int uv1, int light) {
        out.addVertex(pose, x, y, z)
                .setColor(argb)
                .setUv(u, v)
                .setOverlay(uv1)
                .setLight(light)
                .setNormal(pose, 0, 1, 0);          // straight up: the same shade from every side
    }
}
