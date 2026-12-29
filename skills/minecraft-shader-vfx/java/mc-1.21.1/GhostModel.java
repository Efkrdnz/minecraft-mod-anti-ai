package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1.21 takes the colour as one ARGB int, so the ramp row goes in the alpha byte. */
final class GhostModel {
    private GhostModel() {
    }

    static void draw(PlayerModel<?> model, PoseStack stack, VertexConsumer out, int age, int life, int seed, int row) {
        int argb = row << 24 | age << 16 | seed << 8 | life;
        model.renderToBuffer(stack, out, 0xF000F0, OverlayTexture.NO_OVERLAY, argb);
    }

    /** Fallback under a shader pack: the plain skin with one flat tint and a stepped alpha. */
    static void tinted(PlayerModel<?> model, PoseStack stack, VertexConsumer out, int light, int rgb, int alpha) {
        model.renderToBuffer(stack, out, light, OverlayTexture.NO_OVERLAY, alpha << 24 | rgb);
    }
}
