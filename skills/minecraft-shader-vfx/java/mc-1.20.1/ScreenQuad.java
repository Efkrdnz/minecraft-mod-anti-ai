package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.world.phys.Vec3;

/** 1.20.1. One quad with the shader that is set: the whole screen in clip space, or four world corners. */
final class ScreenQuad {
    private ScreenQuad() {
    }

    static void draw(VertexFormat format, Vec3[] corners, Vec3 camera) {
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, format);
        for (int i = 0; i < 4; i++) {
            float u = i == 1 || i == 2 ? 1 : 0;
            float v = i >= 2 ? 1 : 0;
            if (corners == null) {
                b.vertex(u * 2 - 1, v * 2 - 1, 0).endVertex();
            } else {
                Vec3 p = corners[i].subtract(camera);
                b.vertex(p.x, p.y, p.z).uv(u, v).endVertex();
            }
        }
        BufferUploader.drawWithShader(b.end());
    }
}
