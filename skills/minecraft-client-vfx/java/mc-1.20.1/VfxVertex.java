package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.20.1. One NEW_ENTITY vertex. The calls must keep this order. Client only. */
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
        out.vertex(pose.pose(), x, y, z)
                .color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24)
                .uv(u, v)
                .overlayCoords(uv1)
                .uv2(light)
                .normal(pose.normal(), 0, 1, 0)     // straight up: the same shade from every side
                .endVertex();
    }
}
