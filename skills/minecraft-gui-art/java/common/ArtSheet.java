package com.example.examplemod.client.art;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** One PNG with frames of the same size, left to right, then down. export.py prints the constructor. */
public record ArtSheet(ResourceLocation texture, int w, int h, int cols, int rows, int frames) {
    /** A single picture. */
    public static ArtSheet of(ResourceLocation texture, int w, int h) {
        return new ArtSheet(texture, w, h, 1, 1, 1);
    }

    public void draw(GuiGraphics g, int x, int y, int frame) {
        int f = Math.max(0, Math.min(frames - 1, frame));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(texture, x, y, (float) (f % cols * w), (float) (f / cols * h), w, h, cols * w, rows * h);
        RenderSystem.disableBlend();
    }

    /** The frame for a value from 0 to 1. A little left never looks empty, a little missing never looks full. */
    public int at(float value) {
        int last = frames - 1;
        if (value <= 0) return 0;
        if (value >= 1) return last;
        return Math.max(1, Math.min(last - 1, Math.round(value * last)));
    }
}
