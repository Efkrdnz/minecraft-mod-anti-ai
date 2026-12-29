package com.example.examplemod.vfx;

/** Tick arithmetic with no Minecraft in it, so it can be unit tested. */
public final class VfxTiming {
    /** An instant effect older than this on arrival is dropped: the moment has passed. */
    public static final int STALE_TICKS = 40;
    /** The server may announce an effect this far ahead, never further. */
    public static final int MAX_DELAY = 40;
    public static final int DROP = Integer.MIN_VALUE;

    private VfxTiming() {
    }

    /**
     * The age an effect starts with on this client. Work it out ONCE, then count your own ticks:
     * the client's game time is corrected by the server now and then and can jump.
     *
     * @param life total ticks, or -1 for "until stopped"
     * @param seek true: join a long effect in the middle. false: a short hit always plays from its first frame
     * @return an age (negative = still waiting to begin), or {@link #DROP}
     */
    public static int startAge(long clientTime, long startTick, int life, boolean seek) {
        long late = clientTime - startTick;
        if (late < 0) return (int) Math.max(late, -MAX_DELAY);
        if (!seek) return late > STALE_TICKS ? DROP : 0;
        if (life >= 0 && late >= life) return DROP;
        return (int) Math.min(late, Integer.MAX_VALUE / 2);
    }

    /** Frame index for uneven holds, for example {1, 1, 2, 3}. Stays on the last frame. */
    public static int frame(int age, int[] holds) {
        int t = age;
        for (int i = 0; i < holds.length - 1; i++) {
            if (t < holds[i]) return i;
            t -= holds[i];
        }
        return holds.length - 1;
    }

    /** The same, looped. {@code offset} shifts the loop so that neighbours do not change together. */
    public static int frameLooped(int age, int offset, int[] holds) {
        int total = 0;
        for (int h : holds) total += h;
        return frame(Math.floorMod(age + offset, total), holds);
    }

    /** One stable random int per (seed, slot). The same on every client, so everyone sees the same shape. */
    public static int pick(int seed, int slot, int bound) {
        int h = seed * 0x9E3779B1 + slot * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0xC2B2AE3D;
        h ^= h >>> 13;
        h *= 0x27D4EB2F;
        h ^= h >>> 16;
        return Math.floorMod(h, bound);
    }
}
