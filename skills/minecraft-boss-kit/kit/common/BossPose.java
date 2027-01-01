package com.example.examplemod.boss;

import java.util.Map;

/**
 * How the body stands at every moment, as plain angles: for vanilla models (BossModel) and for GeckoLib ones (BossGeo). No client class in here.
 * An attack has three keys: wound up, in the hit, afterwards. The times between them come from the attack, so a longer warning is a slower wind-up by itself.
 *
 * Degrees, as in a vanilla model: a negative x lifts an arm to the front, a positive x bends the body forward, a positive y turns to its own right.
 * Parts: body, head, right_arm, left_arm, right_leg, left_leg. DOWN: how far the hips sink, in leg lengths. TIP: the whole figure falls forward.
 */
public final class BossPose {
    public static final int BODY = 0, HEAD = 3, RIGHT_ARM = 6, LEFT_ARM = 9, RIGHT_LEG = 12, LEFT_LEG = 15, DOWN = 18, TIP = 19, COUNT = 20;

    //                                      body            head           right arm        left arm         right leg    left leg     down  tip
    private static final float[] REST = {0, 0, 0,        0, 0, 0,       2, 0, 5,         -4, 0, -4,       0, 0, 0,     0, 0, 0,     0, 0};
    private static final float[] SIT = {26, 6, 3,        24, -8, 4,     -34, 0, 10,      -52, 14, -6,     -78, 12, 0,  70, -8, 0,   0.78f, 0};
    private static final float[] KNEEL = {30, -5, 6,     30, 10, 6,     -24, 0, 16,      8, 0, -14,       -48, 6, 0,   62, 0, 0,    0.44f, 0};
    private static final float[] FALLEN = {6, 0, 4,      8, 24, 0,      -20, 0, 40,      -120, 0, -30,    6, 0, 3,     -4, 0, -5,   0, 84};

    /** wound up, hit, afterwards */
    private static final Map<String, float[][]> KEYS = Map.of(
            "raise", new float[][]{
                    {-16, 9, 0,     -12, -6, 0,    -172, 0, 14,     -156, 0, -20,    -8, 0, 0,    12, 0, 0,    0, 0},
                    {42, -4, 0,     -26, 0, 0,     -64, 0, 6,       -50, 0, -10,     -26, 0, 0,   20, 0, 0,    0.10f, 0},
                    {48, -7, 2,     -30, 4, 0,     -50, 0, 10,      -34, 0, -14,     -32, 0, 0,   26, 0, 0,    0.16f, 0}},
            "sweep", new float[][]{
                    {-4, 44, 0,     6, -40, 0,     -82, 78, 0,      24, 0, -16,      10, 10, 0,   -14, 0, 0,   0.04f, 0},
                    {14, -34, 0,    -6, 26, 0,     -88, -18, 0,     30, 0, -30,      -18, 0, 0,   16, 0, 0,    0.06f, 0},
                    {18, -54, 0,    -8, 40, 0,     -76, -52, 0,     36, 0, -34,      -22, 0, 0,   20, 0, 0,    0.08f, 0}},
            "stomp", new float[][]{
                    {-14, 6, 8,     10, 0, 0,      -30, 0, 34,      -16, 0, -46,     -82, 0, 0,   6, 0, 0,     0, 0},
                    {20, -4, -5,    -8, 0, 0,      16, 0, 26,       12, 0, -34,      -14, 0, 0,   10, 0, 0,    0.05f, 0},
                    {24, -6, -4,    -6, 0, 0,      8, 0, 18,        6, 0, -22,       -18, 0, 0,   14, 0, 0,    0.06f, 0}},
            "charge", new float[][]{
                    {34, 12, 0,     -34, -8, 0,    38, 0, 16,       -74, 24, 0,      -36, 0, 0,   34, 0, 0,    0.14f, 0},
                    {46, -6, 0,     -40, 4, 0,     52, 0, 22,       -46, 30, 0,      0, 0, 0,     0, 0, 0,     0.05f, 0},
                    {22, 4, 6,      -4, -6, 4,     -16, 0, 14,      -30, 0, -12,     -24, 0, 0,   20, 0, 0,    0.10f, 0}},
            "leap", new float[][]{
                    {40, 6, 0,      -34, 0, 0,     56, 0, 18,       44, 0, -22,      -62, 0, 0,   46, 0, 0,    0.42f, 0},
                    {40, -5, 0,     -24, 0, 0,     -58, 0, 12,      -42, 0, -18,     -56, 0, 0,   50, 0, 0,    0.38f, 0},
                    {46, -8, 3,     -28, 6, 0,     -44, 0, 14,      -28, 0, -20,     -58, 0, 0,   54, 0, 0,    0.42f, 0}},
            "point", new float[][]{
                    {-10, -14, 0,   -26, 10, 0,    12, 0, 24,       -176, 0, -8,     8, 0, 0,     -10, 0, 0,   0, 0},
                    {16, 10, 0,     -4, -6, 0,     20, 0, 18,       -72, 12, 0,      -10, 0, 0,   12, 0, 0,    0.03f, 0},
                    {8, 6, 0,       2, -4, 0,      10, 0, 14,       -46, 8, 0,       -6, 0, 0,    8, 0, 0,     0.02f, 0}},
            "throw", new float[][]{
                    {-12, 34, 0,    2, -30, 0,     -196, 0, 18,     -64, -10, 0,     14, 0, 0,    -18, 0, 0,   0.02f, 0},
                    {26, -26, 0,    -18, 20, 0,    -78, -12, 0,     22, 0, -20,      -20, 0, 0,   18, 0, 0,    0.06f, 0},
                    {30, -36, 0,    -18, 28, 0,    -40, -20, 0,     30, 0, -24,      -22, 0, 0,   20, 0, 0,    0.07f, 0}},
            "roar", new float[][]{
                    {24, 0, 0,      22, 0, 0,      -34, 0, 6,       -28, 0, -10,     -10, 0, 0,   10, 0, 0,    0.08f, 0},
                    {-18, 5, 0,     -32, -6, 0,    22, 0, 56,       14, 0, -46,      -12, 6, 0,   14, -4, 0,   0.03f, 0},
                    {-13, 3, 0,     -24, 5, 0,     16, 0, 44,       10, 0, -36,      -12, 6, 0,   14, -4, 0,   0.03f, 0}});
    /** In the air, between crouch and landing. */
    private static final float[] AIR = {-6, 4, 0,        14, 0, 0,      -150, 0, 26,     -132, 0, -34,    -30, 0, 4,   34, 0, -4,   0, 0};

    private BossPose() {
    }

    /**
     * @param walk        how far the legs have come and walkAmount how fast it goes, as a vanilla model gets them
     * @param clock       ticks the mob has lived, for breathing
     */
    public static float[] at(BossSettings s, int state, BossSettings.Attack a, float age, float walk, float walkAmount, float clock, float headYaw, float headPitch) {
        float[] calm = stand(walk, walkAmount, clock, headYaw, headPitch);
        switch (state) {
            case BossFight.WAIT -> {
                float[] out = SIT.clone();
                out[BODY] += breath(clock, 90) * 1.5f;
                return out;
            }
            case BossFight.INTRO -> {
                float half = s.introTicks / 2f;
                if (age < half) return mix(SIT, key("roar", 0), ease(age / half));
                return mix(strike("roar", age - half, half - 8), calm, ease((age - s.introTicks + 9) / 9));
            }
            case BossFight.PHASE -> {
                float at = s.phaseTicks * 0.4f;
                if (age < at) return shiver(mix(calm, KNEEL, ease(age / (at * 0.7f))), age, 1);
                return mix(strike("roar", age - at, s.phaseTicks), calm, ease((age - s.phaseTicks + 9) / 9));
            }
            case BossFight.STUN -> {
                float[] out = mix(calm, KNEEL, ease(age / 6));
                out[BODY + 2] += breath(age, 26) * 5;
                out[HEAD + 2] += breath(age - 5, 26) * 9;
                return mix(out, calm, ease((age - s.stunTicks + 9) / 9));
            }
            case BossFight.FALL -> {
                float down = s.deathTicks * 5 / 8f;
                if (age < down) return shiver(mix(calm, KNEEL, ease(age / 14)), age, 1.5f);
                float u = Math.min(1, (age - down) / 9);
                return mix(KNEEL, FALLEN, u * u);
            }
            case BossFight.ATTACK -> {
                return a == null ? calm : attack(s, a, age, calm, clock);
            }
            default -> {
                return calm;
            }
        }
    }

    private static float[] attack(BossSettings s, BossSettings.Attack a, float age, float[] calm, float clock) {
        int warn = s.warn(a), fly = flight(s, a), wind = a.aim + warn - fly, travel = travel(s, a), end = wind + fly + travel + (a.count - 1) * a.every + s.recover(a);
        String pose = KEYS.containsKey(a.pose) ? a.pose : "raise";
        if (age < wind - 1) {
            float[] up = mix(calm, key(pose, 0), ease(age / (wind * 0.55f)));
            if (a.move == BossSettings.Move.LEAP) {
                int air = Math.min(16, warn - 2);
                float in = age - (wind - 1 - air);
                if (in > 0) return mix(mix(up, AIR, ease(in / 4)), key(pose, 1), ease((in - air + 4) / 4));
            }
            float late = Math.max(0, (age - wind * 0.55f) / (wind * 0.45f));             // held, and a little further: it does not freeze
            up[BODY] += (key(pose, 0)[BODY] > 0 ? 3 : -3) * late;
            return shiver(up, age, late);
        }
        float since = age - wind + 1;
        float[] out = a.move == BossSettings.Move.CHARGE && since < travel + 1 ? run(key(pose, 1), clock) : strike(pose, a.move == BossSettings.Move.CHARGE ? since - travel : since, 1000);
        if (since < 1 && a.move != BossSettings.Move.LEAP) out = mix(key(pose, 0), key(pose, 1), since * 0.7f);
        return mix(out, calm, ease((age - end + 10) / 10));
    }

    /** So many ticks a thrown block is in the air. It leaves the hand that much earlier than it hits. */
    static int flight(BossSettings s, BossSettings.Attack a) {
        return a.thrown.isEmpty() || a.shape == BossSettings.Shape.LINE ? 0 : Math.min(16, s.warn(a) - 4);
    }

    static int travel(BossSettings s, BossSettings.Attack a) {
        return a.move == BossSettings.Move.CHARGE && a.travel == 0 ? Math.max(2, Math.round(a.size / 0.85f)) : a.travel;
    }

    /** From the hit on: past it, then rest there. */
    private static float[] strike(String pose, float since, float until) {
        float[] out = mix(key(pose, 1), key(pose, 2), ease(since / 6));
        out[BODY] += Math.max(0, 1 - since / 3) * 5;                    // a little too far, then back
        return out;
    }

    private static float[] run(float[] base, float clock) {
        float[] out = base.clone();
        float step = (float) Math.sin(clock * 1.15f);
        out[RIGHT_LEG] = step * 48;
        out[LEFT_LEG] = -step * 44;
        out[BODY + 2] += step * 4;
        return out;
    }

    private static float[] stand(float walk, float amount, float clock, float headYaw, float headPitch) {
        float[] out = REST.clone();
        float step = (float) Math.cos(walk * 0.5f) * Math.min(1, amount * 1.4f);
        out[RIGHT_LEG] = step * 36;
        out[LEFT_LEG] = -step * 36;
        out[RIGHT_ARM] += -step * 24;
        out[LEFT_ARM] += step * 19;
        out[BODY] += Math.min(1, amount * 1.4f) * 7 + breath(clock, 84) * 1.2f;
        out[BODY + 2] += step * 2.5f;
        out[HEAD] = headPitch - out[BODY];
        out[HEAD + 1] = headYaw;
        out[RIGHT_ARM + 2] += breath(clock - 9, 84) * 1.6f;
        out[LEFT_ARM + 2] -= breath(clock - 13, 84) * 1.4f;
        return out;
    }

    private static float breath(float clock, float ticks) {
        return (float) Math.sin(clock * Math.PI * 2 / ticks);
    }

    /** Strain: one degree, in steps of two ticks. */
    private static float[] shiver(float[] pose, float age, float much) {
        int step = (int) (age / 2);
        float by = ((BossPaint.hash(step, 3, 11) & 255) / 127.5f - 1) * much;
        pose[RIGHT_ARM] += by * 1.6f;
        pose[LEFT_ARM] -= by * 1.3f;
        pose[HEAD + 2] += by;
        return pose;
    }

    private static float[] key(String pose, int which) {
        return KEYS.get(pose)[which];
    }

    private static float[] mix(float[] a, float[] b, float u) {
        float[] out = new float[COUNT];
        for (int i = 0; i < COUNT; i++) out[i] = a[i] + (b[i] - a[i]) * u;
        return out;
    }

    private static float ease(float u) {
        u = Math.max(0, Math.min(1, u));
        return u * u * (3 - 2 * u);
    }
}
