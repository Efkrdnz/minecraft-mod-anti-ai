package com.example.examplemod.vfx;

/**
 * Packs effect data into the vertex colour: r = progress, g = seed, b = palette, snow amount or
 * sprite size, a = 255. One draw call can then hold many entities at different stages.
 */
public final class FxColor {
    private FxColor() {}

    public static int pack(int seed, float progress, int extra) {
        int p = Math.min(255, Math.max(0, Math.round(progress * 255.0F)));
        return 0xFF000000 | p << 16 | (seed & 255) << 8 | (extra & 255);
    }

    /** Items: palette 0..3 and a seed 0..63 share one byte, b holds the sprite size in texels. */
    public static int packItem(int palette, int seed, float progress, int spriteSize) {
        return pack((palette & 3) << 6 | (seed & 63), progress, spriteSize);
    }

    /** Another seed for one limb or bone, so mirrored limbs do not break in the same places. */
    public static int reseed(int color, int salt) {
        int seed = (color >> 8 & 255) * 31 + salt * 53 & 255;
        return color & 0xFFFF00FF | seed << 8;
    }

    /** 0..1 progress held for {@code hold} ticks at a time. Never pass a partial tick into this. */
    public static float stepped(int ageTicks, int life, int hold) {
        int held = Math.max(0, ageTicks) / hold * hold;
        return Math.min(1.0F, held / (float) life);
    }
}
