package com.example.examplemod.client.art;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * A full-screen picture that stays pixel art on every window. It has a whole-number scale of its own,
 * so it is always about 270 texels high, whatever GUI scale the player uses. Four quarters hang in the
 * four corners; the middle of the edges is cut, never stretched. It comes in and goes out by sliding.
 */
public final class ArtOverlay {
    private static final int H = 270;
    private static final int[] WIDTHS = {360, 480, 640};
    private final ResourceLocation[] masters = new ResourceLocation[3];
    private final int in, out, slideX, slideY, poses;
    /** From the config. off: draw nothing. still: appear and go without movement. */
    public static boolean off, still;
    private int age = -1;
    private int leaving = -1;

    /**
     * name: path without _480.png. in, out: ticks it takes to come and to go. slideX, slideY: how far the
     * quarters travel, in texels. poses: drawn pictures of the coming, one below the other in the file.
     */
    public ArtOverlay(java.util.function.Function<String, ResourceLocation> id, String name, int in, int out, int slideX, int slideY, int poses) {
        for (int i = 0; i < 3; i++) masters[i] = id.apply(name + "_" + WIDTHS[i] + ".png");
        this.in = in;
        this.out = out;
        this.slideX = slideX;
        this.slideY = slideY;
        this.poses = poses;
    }

    public void start() {
        if (age < 0 || leaving >= 0) age = 0;
        leaving = -1;
    }

    public void stop() {
        if (age >= 0 && leaving < 0) leaving = 0;
    }

    public void tick() {
        if (age >= 0) age++;
        if (leaving >= 0 && ++leaving > out) age = leaving = -1;
    }

    public void draw(GuiGraphics g, float partial) {
        if (age < 0 || off) return;
        double gui = Minecraft.getInstance().getWindow().getGuiScale();
        int pw = Minecraft.getInstance().getWindow().getWidth(), ph = Minecraft.getInstance().getWindow().getHeight();
        int k = Math.max(1, Math.round(ph / (float) H));
        while (ph > k * H || pw > k * WIDTHS[2]) k++;                 // the largest master has to reach every corner
        int w = -Math.floorDiv(-pw, k), h = -Math.floorDiv(-ph, k), m = 0;
        while (m < 2 && WIDTHS[m] < w) m++;
        int mw = WIDTHS[m], l = w / 2, t = h / 2, r = w - l, b = h - t;
        float far = leaving >= 0 ? Math.min(1, (leaving + partial) / out) : 1 - Math.min(1, (age + partial) / in);
        far = leaving >= 0 ? far * far : far * far * far;             // arrives hard, leaves slowly at first
        if (still || Minecraft.getInstance().options.screenEffectScale().get() == 0) far = 0;   // Distortion Effects: 0%
        int pose = H * Math.min(poses - 1, (int) ((1 - far) * poses)), all = H * poses;
        if (poses > 1 && far >= 1) return;
        int dx = Math.round(slideX * far), dy = Math.round(slideY * far);
        float s = (float) (k / gui);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.pose().pushPose();
        g.pose().scale(s, s, 1);
        g.blit(masters[m], -dx, -dy, 0f, (float) pose, l, t, mw, all);
        g.blit(masters[m], l + dx, -dy, (float) (mw - r), (float) pose, r, t, mw, all);
        g.blit(masters[m], -dx, t + dy, 0f, (float) (pose + H - b), l, b, mw, all);
        g.blit(masters[m], l + dx, t + dy, (float) (mw - r), (float) (pose + H - b), r, b, mw, all);
        g.pose().popPose();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
