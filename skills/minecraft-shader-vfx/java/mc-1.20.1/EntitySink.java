package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Forge 1.20.1. NEW_ENTITY vertices at full light, for the vanilla render types of the fallback. */
public record EntitySink(PoseStack.Pose pose, VertexConsumer buffer) implements ZoneSheets.Out {
    @Override
    public void vertex(float x, float y, float z, float u, float v) {
        buffer.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0f, 1f, 0f).endVertex();
    }
}
