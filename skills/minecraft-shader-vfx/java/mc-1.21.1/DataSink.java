package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** NeoForge 1.21.1 and Fabric 1.21.1 (Mojang names). Writes DefaultVertexFormat.POSITION_TEX_COLOR; the colour carries four data bytes. */
public record DataSink(PoseStack.Pose pose, VertexConsumer buffer) implements ZoneMeshes.Sink {
    @Override
    public void vertex(float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        buffer.addVertex(pose, x, y, z).setUv(u, v).setColor(r, g, b, a);
    }
}
