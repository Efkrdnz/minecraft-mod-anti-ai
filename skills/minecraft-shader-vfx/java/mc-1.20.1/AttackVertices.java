package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.20.1: the calls must follow the order of the vertex format. */
public final class AttackVertices {
    private AttackVertices() {
    }

    public static void shaded(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                              AttackFx fx) {
        out.vertex(pose.pose(), x, y, z)
                .color(Math.max(fx.age, 0), fx.seed, fx.life, fx.row)
                .uv(u, v)
                .overlayCoords(fx.width, fx.height)
                .uv2(fx.light)
                .normal(fx.knob, 0, 0)                       // raw on purpose: not turned by the pose
                .endVertex();
    }

    public static void sheet(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                             int light) {
        out.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), 0, 1, 0).endVertex();
    }
}
