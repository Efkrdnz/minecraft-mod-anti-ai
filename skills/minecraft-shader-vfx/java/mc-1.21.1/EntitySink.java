package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** NeoForge 1.21.1 and Fabric 1.21.1 (Mojang names). NEW_ENTITY vertices at full light, for the vanilla render types of the fallback. */
public record EntitySink(PoseStack.Pose pose, VertexConsumer buffer) implements ZoneSheets.Out {
    @Override
    public void vertex(float x, float y, float z, float u, float v) {
        buffer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0f, 1f, 0f);
    }
}
