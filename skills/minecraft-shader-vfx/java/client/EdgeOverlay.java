package com.example.examplemod.vfx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Drawn edge overlay without a shader. Vanilla stretches one 256 x 256 picture over the window,
 * which makes wide texels on a wide screen. Here every texel stays one GUI pixel.
 *
 * Sheet, 256 x 128: four different 64 x 64 corners on top (top left, top right, bottom left,
 * bottom right), below them two 64 x 32 strips for top and bottom, then two 32 x 64 for the sides.
 */
public final class EdgeOverlay {
    private static final int W = 256;
    private static final int H = 128;

    /** strength 1..3 picks one of three drawn sheets. No alpha tween. */
    public static void draw(GuiGraphics g, ResourceLocation[] sheets, int strength) {
        if (strength <= 0) return;
        ResourceLocation t = sheets[Math.min(strength, sheets.length) - 1];
        int w = g.guiWidth();
        int h = g.guiHeight();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        for (int x = 64; x < w - 64; x += 64) {
            int n = Math.min(64, w - 64 - x);
            g.blit(t, x, 0, -90, 0, 64, n, 32, W, H);
            g.blit(t, x, h - 32, -90, 0, 96, n, 32, W, H);
        }
        for (int y = 64; y < h - 64; y += 64) {
            int n = Math.min(64, h - 64 - y);
            g.blit(t, 0, y, -90, 64, 64, 32, n, W, H);
            g.blit(t, w - 32, y, -90, 96, 64, 32, n, W, H);
        }
        g.blit(t, 0, 0, -90, 0, 0, 64, 64, W, H);
        g.blit(t, w - 64, 0, -90, 64, 0, 64, 64, W, H);
        g.blit(t, 0, h - 64, -90, 128, 0, 64, 64, W, H);
        g.blit(t, w - 64, h - 64, -90, 192, 0, 64, 64, W, H);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private EdgeOverlay() {}
}
