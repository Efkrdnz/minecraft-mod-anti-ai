package com.example.examplemod.boss;

/**
 * Paints a warning into a small picture, one value per texel: 0 nothing, 1 dark, 2 middle, 3 light, 4 hot. No Minecraft class in here.
 * The border is exact and has no gaps, because it is a promise. Everything inside it is loose.
 *
 * How it is read: the border says WHERE from the first tick on. The filling walks from the start of the attack to its far end and arrives with the
 * hit: it says WHEN. In the last ticks the lines turn hot.
 */
public final class BossPaint {
    /** Ticks a finished mark needs to crumble. */
    public static final int CRUMBLE = 9;
    /** So many ticks before the hit the lines turn hot. */
    public static final int LAST = 5;

    private BossPaint() {
    }

    /**
     * @param out     width * height values, row by row
     * @param left    texel (block * 16) of the first column, and top of the first row
     * @param pattern drawn tile, side by side texels, values 0 to 3
     * @param age     ticks since the mark appeared, warn: ticks until the hit, travel: ticks the hit needs from the start to the far end, stay: ticks it burns on
     */
    public static void paint(byte[] out, int width, int height, int left, int top, BossZone zone, byte[] pattern, int side, int age, int warn, int travel, int stay, int seed) {
        double fill = Math.min(1, (age + 1) / (double) Math.max(1, warn)), front = travel <= 0 ? (age >= warn ? 2 : -1) : (age - warn + 1) / (double) travel;
        int end = warn + travel + stay, crumble = age - end;                 // 0 and more: it goes away
        boolean burning = stay > 0 && age >= warn && crumble < 0, last = age >= warn - LAST && age < warn;
        double heavy = (seed & 255) / 255.0 * Math.PI * 2;                  // the side where the border is thicker, and which stays longest
        for (int j = 0, i = 0; j < height; j++) {
            for (int k = 0; k < width; k++, i++) {
                int tx = left + k, tz = top + j;
                double px = (tx + 0.5) / 16, pz = (tz + 0.5) / 16, edge = zone.edge(px, pz);
                if (edge < 0) {
                    out[i] = 0;
                    continue;
                }
                int texels = (int) (edge * 16);
                int clump = hash(tx >> 2, tz >> 2, seed) & 255, fine = hash(tx >> 1, tz >> 1, seed + 7) & 255;
                double side01 = 0.5 + 0.5 * Math.cos(Math.atan2(pz - zone.z, px - zone.x) - heavy);
                if (crumble >= 0 && (clump * 0.6 + fine * 0.15 + side01 * 64) / 255 < (crumble + 1) / (double) CRUMBLE) {
                    out[i] = 0;
                    continue;
                }
                double way = zone.way(px, pz);
                int line = tile(pattern, side, tx, tz, seed);
                int thick = side01 > 0.62 && clump > 60 ? 5 : 4;            // dark, light, light, middle: it shows on snow and on dirt
                int v;
                if (texels < thick) {
                    v = texels == 0 ? 1 : texels < 3 ? (last ? 4 : 3) : 2;
                } else {
                    double ragged = way + (clump - 128) / 255.0 * Math.min(0.12, 1.2 / Math.max(1, zone.size));
                    boolean full = age >= warn || ragged <= fill;
                    boolean tip = full && age < warn && ragged > fill - 0.9 / Math.max(2, zone.size);
                    if (full) v = tip ? (line > 0 ? 3 : 2) : line == 0 ? 1 : last ? Math.min(4, line + 1) : line;
                    else v = line == 3 ? 1 : 0;                             // the ground shows through where it has not come yet
                }
                if (burning && v > 1 && texels >= thick && (hash(tx >> 2, tz >> 2, seed + age / 10) & 7) == 0) v++;     // it is alive
                if (front >= 0 && crumble < 0) {                            // the hit itself
                    double behind = (front - way) * (travel <= 0 ? 0 : travel);         // ticks since it passed here
                    int since = travel <= 0 ? age - warn : (int) Math.floor(behind);
                    if (since >= 0 && since < 2) v = line == 0 ? 3 : 4;
                    else if (since >= 2 && !burning && line == 0 && clump < 90 + since * 30) v = 0;
                }
                out[i] = (byte) Math.min(4, v);
            }
        }
    }

    /** The border of the arena: thin, dark, with gaps. It hurts nobody, so it must not look like a warning. */
    public static void rim(byte[] out, int width, int height, int left, int top, BossZone zone, int crumble, int seed) {
        for (int j = 0, i = 0; j < height; j++) {
            for (int k = 0; k < width; k++, i++) {
                int tx = left + k, tz = top + j;
                int texels = (int) Math.floor(zone.edge((tx + 0.5) / 16, (tz + 0.5) / 16) * 16);
                int clump = hash(tx >> 3, tz >> 3, seed) & 255, fine = hash(tx >> 1, tz >> 1, seed + 3) & 255;
                boolean gone = texels < 0 || clump < 70 || crumble >= 0 && (clump + fine) / 2 < (crumble + 1) * 255 / CRUMBLE;
                out[i] = (byte) (gone ? 0 : texels == 1 ? 2 : texels == 0 || texels == 2 && fine > 90 ? 1 : 0);
            }
        }
    }

    /** The tile, row by row moved aside and turned over, so that the eye finds no repeat. */
    private static int tile(byte[] pattern, int side, int tx, int tz, int seed) {
        int row = Math.floorDiv(tz + (seed >> 8 & 63), side), y = Math.floorMod(tz + (seed >> 8 & 63), side), h = hash(row, 17, seed);
        int x = Math.floorMod(((h & 1) == 0 ? tx : -tx) + (h >> 4 & 63), side);
        return pattern[((h & 2) == 0 ? y : side - 1 - y) * side + x];
    }

    static int hash(int a, int b, int seed) {
        int h = a * 374761393 + b * 668265263 + seed * 1442695041;
        h = (h ^ h >>> 13) * 1274126177;
        return h ^ h >>> 16;
    }
}
