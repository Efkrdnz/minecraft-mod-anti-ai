package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.21.1: no endVertex, but every element of the format still has to be set. */
public final class AttackVertices {
    private AttackVertices() {
    }

    public static void shaded(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                              AttackFx fx) {
        out.addVertex(pose, x, y, z)
                .setColor(Math.max(fx.age, 0), fx.seed, fx.life, fx.row)
                .setUv(u, v)
                .setUv1(fx.width, fx.height)
                .setLight(fx.light)
                .setNormal(fx.knob, 0, 0);                   // raw on purpose: not turned by the pose
    }

    public static void sheet(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                             int light) {
        out.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0, 1, 0);
    }
}
