package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.20.1 takes the colour as four floats and cuts them down to bytes, so aim at the middle of the byte. */
final class GhostModel {
    private GhostModel() {
    }

    static void draw(PlayerModel<?> model, PoseStack stack, VertexConsumer out, int age, int life, int seed, int row) {
        model.renderToBuffer(stack, out, 0xF000F0, OverlayTexture.NO_OVERLAY,
                (age + 0.5f) / 255f, Math.min(seed + 0.5f, 255f) / 255f, (life + 0.5f) / 255f, (row + 0.5f) / 255f);
    }

    /** Fallback under a shader pack: the plain skin with one flat tint and a stepped alpha. */
    static void tinted(PlayerModel<?> model, PoseStack stack, VertexConsumer out, int light, int rgb, int alpha) {
        model.renderToBuffer(stack, out, light, OverlayTexture.NO_OVERLAY,
                (rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, alpha / 255f);
    }
}
