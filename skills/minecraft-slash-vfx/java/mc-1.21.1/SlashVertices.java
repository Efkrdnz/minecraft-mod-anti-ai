package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.21.1: no endVertex, but every element of the format has to be set. */
final class SlashVertices {
    private SlashVertices() {
    }

    /** Data for attack_quad.vsh: age, seed, life, ramp row; planar texels; radii; light; the covered angle. */
    static void shaded(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                       int age, int seed, int life, int row, int outer, int inner, int span, int light) {
        out.addVertex(pose, x, y, z)
                .setColor(age, seed, life, row)
                .setUv(u, v)
                .setUv1(outer, inner)
                .setLight(light)
                .setNormal(span / 360f, 0, 0);               // raw on purpose: not turned by the pose
    }

    static void sheet(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0, 1, 0);
    }
}
