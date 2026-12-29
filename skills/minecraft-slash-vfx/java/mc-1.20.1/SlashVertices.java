package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.20.1: the calls must follow the order of the vertex format. */
final class SlashVertices {
    private SlashVertices() {
    }

    /** Data for attack_quad.vsh: age, seed, life, ramp row; planar texels; radii; light; the covered angle. */
    static void shaded(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                       int age, int seed, int life, int row, int outer, int inner, int span, int light) {
        out.vertex(pose.pose(), x, y, z)
                .color(age, seed, life, row)
                .uv(u, v)
                .overlayCoords(outer, inner)
                .uv2(light)
                .normal(span / 360f, 0, 0)                   // raw on purpose: not turned by the pose
                .endVertex();
    }

    static void sheet(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), 0, 1, 0).endVertex();
    }
}
