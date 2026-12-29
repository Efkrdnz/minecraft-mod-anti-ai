package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Sends the corners of QuadShapes and DecalPatches to a NEW_ENTITY buffer. */
public final class BufferSink implements QuadSink {
    private final PoseStack.Pose pose;
    private final VertexConsumer buffer;
    private final int argb;
    private final boolean fixedLight;
    private int light;

    /** @param light packed light for every quad, or -1 to take it from {@link #light(int)} */
    public BufferSink(PoseStack.Pose pose, VertexConsumer buffer, int argb, int light) {
        this.pose = pose;
        this.buffer = buffer;
        this.argb = argb;
        this.fixedLight = light != -1;
        this.light = fixedLight ? light : 0;
    }

    @Override
    public void light(int packedLight) {
        if (!fixedLight) light = packedLight;
    }

    @Override
    public void vertex(float x, float y, float z, float u, float v) {
        VfxVertex.put(buffer, pose, x, y, z, u, v, argb, light);
    }
}
