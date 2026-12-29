package com.example.examplemod.vfx;

/** The clock of the cut. HEAD must hold the same numbers as shaders/include/slash_ring.glsl. */
public final class SlashTimeline {
    public static final int STAGES = 12;
    /** How far along the swing the leading edge is, per stage. Fast in, then it settles. */
    private static final float[] HEAD = {0.17f, 0.43f, 0.68f, 0.87f, 0.96f, 1, 1, 1, 1, 1, 1, 1};

    private SlashTimeline() {
    }

    public static int stage(int age, int life) {
        return Math.max(0, Math.min(STAGES - 1, age * STAGES / Math.max(life, 1)));
    }

    /** 0 at the start of the swing, 1 at its end. Below 0 before it begins. */
    public static float head(int age, int life) {
        return age < 0 ? -1 : HEAD[stage(age, life)];
    }

    /** The tick on which the edge passes this place. Damage, sparks and the impact line all ask here. */
    public static int tickAt(float along, int life) {
        for (int age = 0; age < life; age++) if (head(age, life) >= along) return age;
        return life - 1;
    }
}
