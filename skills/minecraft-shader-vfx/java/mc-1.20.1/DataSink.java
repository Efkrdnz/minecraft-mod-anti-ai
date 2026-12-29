package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Forge 1.20.1. Writes DefaultVertexFormat.POSITION_TEX_COLOR; the colour carries four data bytes. */
public record DataSink(PoseStack.Pose pose, VertexConsumer buffer) implements ZoneMeshes.Sink {
    @Override
    public void vertex(float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        buffer.vertex(pose.pose(), x, y, z).uv(u, v).color(r, g, b, a).endVertex();
    }
}
