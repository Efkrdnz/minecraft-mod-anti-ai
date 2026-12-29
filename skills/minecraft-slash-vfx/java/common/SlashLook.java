package com.example.examplemod.vfx;

/**
 * What each swing looks like. A look is one or more cuts; a cut is one ring with its own size, tilt, delay and colours.
 * Both sides read it: the client draws it, the server takes the reach and the timing from it.
 *
 * <p>Numbers are texels (16 per block), degrees and ticks. turn: middle of the swing, positive to the right.
 * roll: right end up. lift: far edge up. toLeft: the blade travels from right to left.
 */
public enum SlashLook {
    //                          outer inner span turn roll lift  toLeft delay life ramp        air
    LEVEL   (12, Ramp.IRON, new Cut(42, 19, 250,  -8,  15,  11,  true,  0, 12, Ramp.IRON,  Ramp.WIND)),
    BACKHAND(10, Ramp.IRON, new Cut(40, 20, 236,  10,  26,  12, false,  0, 12, Ramp.IRON,  Ramp.WIND)),
    RISING  (12, Ramp.IRON, new Cut(44, 21, 214,   4,  52,  10, false,  0, 12, Ramp.IRON,  Ramp.WIND)),
    /** The same cut in gold. The air and the impact line stay pale. */
    CRIT    (18, Ramp.GOLD, new Cut(45, 18, 262,  -8,  15,  11,  true,  0, 12, Ramp.GOLD,  Ramp.WIND)),
    /** Two claws that cross in front. The second is late, smaller and steeper, so the pair is not a mirror image. */
    CLAW    (14, Ramp.CLAW, new Cut(42, 22, 196, -14,  33,  12,  true,  0, 11, Ramp.CLAW,  Ramp.SOOT),
                            new Cut(36, 19, 170,  20, -46,   7, false,  2, 11, Ramp.CLAW,  Ramp.SOOT)),
    /** One paw: three narrow marks, the middle one longest and first. */
    RAKE    ( 8, Ramp.CLAW, new Cut(49, 37, 136,   3,  37,  14,  true,  1, 10, Ramp.CLAW,  null),
                            new Cut(37, 25, 164,  -4,  36,  12,  true,  0, 11, Ramp.CLAW,  Ramp.SOOT),
                            new Cut(25, 15, 122,  -9,  34,  11,  true,  2,  9, Ramp.CLAW,  null));

    /** Rows of slash_ramps.png, slash_sparks.png and slash_line.png. */
    public enum Ramp { IRON, GOLD, CLAW, FROST, VOID, VENOM, WIND, SOOT }

    public record Cut(int outer, int inner, int span, int turn, int roll, int lift, boolean toLeft, int delay, int life,
                      Ramp ramp, Ramp air) {
        /** The ring of air is the same ring, a little bigger. Not smaller inside: near the eyes its lines turn into planks. */
        public int airOuter() {
            return outer + 10;
        }

        public int airInner() {
            return inner + 1;
        }

        public int airSpan() {
            return Math.min(300, span + 12);
        }

        /** File name of the baked sheet under textures/vfx/fallback/. Turn, tilt and direction come from the mesh. */
        public String sheet() {
            return ("slash_" + ramp + "_" + outer + "_" + inner + "_" + span).toLowerCase(java.util.Locale.ROOT);
        }

        /** Reach in blocks, for the hit test. */
        public float reach() {
            return outer / 16f;
        }
    }

    public final int sparks;
    public final Ramp sparkRamp;
    public final Cut[] cuts;

    SlashLook(int sparks, Ramp sparkRamp, Cut... cuts) {
        this.sparks = sparks;
        this.sparkRamp = sparkRamp;
        this.cuts = cuts;
    }

    /** Ticks until the last pixel is gone. Give the VfxKind at least this life. */
    public int life() {
        int max = 0;
        for (Cut c : cuts) max = Math.max(max, c.delay() + c.life());
        return max;
    }
}
