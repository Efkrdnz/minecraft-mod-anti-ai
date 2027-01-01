package com.example.examplemod.ability;

import net.minecraft.util.Mth;

/** Five shades from one colour, as a pixel artist would pick them: dark ones lean to blue, light ones to yellow or cyan. */
public final class AbilityColor {
    private AbilityColor() {
    }

    /** shades: five colours 0xRRGGBB, darkest first, or empty: then they are made from the one colour. */
    public static int[] ramp(int color, int[] shades) {
        return shades.length == 5 ? shades : ramp(color);
    }

    public static int[] ramp(int rgb) {
        float r = (rgb >> 16 & 255) / 255f, g = (rgb >> 8 & 255) / 255f, b = (rgb & 255) / 255f;
        float v = Math.max(r, Math.max(g, b)), least = Math.min(r, Math.min(g, b)), d = v - least, s = v == 0 ? 0 : d / v;
        float h = d == 0 ? 0 : v == r ? ((g - b) / d + 6) % 6 : v == g ? (b - r) / d + 2 : (r - g) / d + 4;
        h *= 60;
        if (s < 0.12f) {                                                 // white, grey, black
            return new int[]{grey(v * 0.16f, 0.03f), grey(v * 0.42f, 0.03f), grey(v * 0.8f, 0.03f), grey(v + 0.05f, 0), 0xFFFFFF};
        }
        float light = Math.abs(away(h, 60)) <= Math.abs(away(h, 180)) ? 60 : 180;
        return new int[]{
                hsv(to(h, 255, 26), s * 1.05f, 0.17f + 0.10f * v), hsv(to(h, 255, 12), s * 1.08f, v * 0.62f), rgb & 0xFFFFFF,
                hsv(to(h, light, 20), s * 0.62f, v * 1.12f + 0.05f), hsv(to(h, light, 34), s * 0.16f, 1)};
    }

    private static float away(float h, float goal) {
        return Mth.wrapDegrees(goal - h);
    }

    private static float to(float h, float goal, float by) {
        return h + Mth.clamp(away(h, goal), -by, by);
    }

    private static int grey(float v, float blue) {
        int k = Math.round(255 * Math.min(1, v));
        return k << 16 | k << 8 | Math.min(255, k + Math.round(255 * blue));
    }

    private static int hsv(float h, float s, float v) {
        h = ((h % 360) + 360) % 360 / 60;
        s = Math.min(1, s);
        v = Math.min(1, v);
        float c = v * s, x = c * (1 - Math.abs(h % 2 - 1)), m = v - c;
        float[] k = h < 1 ? new float[]{c, x, 0} : h < 2 ? new float[]{x, c, 0} : h < 3 ? new float[]{0, c, x} : h < 4 ? new float[]{0, x, c}
                : h < 5 ? new float[]{x, 0, c} : new float[]{c, 0, x};
        return Math.round((k[0] + m) * 255) << 16 | Math.round((k[1] + m) * 255) << 8 | Math.round((k[2] + m) * 255);
    }
}
