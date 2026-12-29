package com.example.examplemod.vfx;

/**
 * Geometry for the zone effects. Plain Java, no Minecraft classes, so it is the same file on
 * Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1. Give it a Sink that writes to a VertexConsumer.
 *
 * All positions are in blocks from the effect's origin (feet of the player, middle of the zone).
 * u and v are blocks along the surface. r, g, b, a are DATA bytes 0..255, see each shader's header.
 */
public final class ZoneMeshes {
    private ZoneMeshes() {}

    @FunctionalInterface
    public interface Sink {
        void vertex(float x, float y, float z, float u, float v, int r, int g, int b, int a);
    }

    /**
     * What happens to the shell in one direction. perPatch: asked once per patch, return a step 0..15
     * (a domain that breaks). Otherwise asked per corner, return a strength 0..255 (a hit).
     */
    @FunctionalInterface
    public interface ShellEvent {
        int at(float dirX, float dirY, float dirZ, int patchId);
    }

    /** Hit on a dome: a dent at a direction that swells for 3 ticks and is gone after 10. */
    public static ShellEvent dent(float hitX, float hitY, float hitZ, int age, float radius) {
        return (x, y, z, id) -> {
            if (age < 0 || age >= 10) return 0;
            float dx = x - hitX, dy = (y - hitY) * 1.4f, dz = z - hitZ;
            float d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * radius;
            float reach = 0.8f + 0.55f * Math.min(age, 3);                 // blocks
            float fade = age < 4 ? 1f : 1f - (age - 3) / 7f;
            return Math.max(0, Math.round(255 * fade * (1f - d / (reach * 1.8f))));
        };
    }

    /** The end of a domain: patches crack and drop in random order, the first ones near the top. */
    public static ShellEvent collapse(int seed, int age) {
        return (x, y, z, id) -> Math.max(0, age - (int) (rand(id, seed + 9) * 9f + 7f * (1f - y)));
    }

    /** Top of the ground at a block column, relative to the origin; NaN = draw nothing there. */
    @FunctionalInterface
    public interface Ground {
        float top(int blockX, int blockZ);
    }

    private static final float TEXEL = 1f / 16f;

    // ------------------------------------------------------------------ random, same on every client
    public static float rand(int n, int seed) {
        int h = n * 0x9E3779B1 + seed * 0x85EBCA6B;
        h ^= h >>> 16; h *= 0x85EBCA6B;
        h ^= h >>> 13; h *= 0xC2B2AE35;
        h ^= h >>> 16;
        return (h >>> 8) / 16777216f;
    }

    private static int step(int v) { return Math.max(0, Math.min(15, v)); }
    private static int byteOf(int v) { return Math.max(0, Math.min(255, v)); }

    // ------------------------------------------------------------------ 1. shield plates
    // yaw (0 = in front of the player), middle height, distance, half width, half height (texels),
    // backward tilt, roll. Placed by hand: more plates left-front, a hole at the right back.
    private static final float[][] PLATES = {
        {  -8f, 0.78f, 1.02f, 9, 12,  -6f,   4f },
        { -47f, 1.22f, 1.10f, 7, 10,   9f,  -7f },
        { -62f, 0.42f, 0.98f, 8,  6, -12f,   3f },
        {  33f, 1.36f, 1.12f, 6,  7,  14f,  11f },
        {  41f, 0.55f, 0.96f, 7,  9,  -8f,  -5f },
        { -101f, 0.98f, 1.06f, 6, 11,   3f,   6f },
        {  88f, 0.93f, 1.04f, 8,  7,   5f,  -9f },
        { -143f, 0.60f, 1.00f, 9,  8,  -7f,  -4f },
        { -158f, 1.46f, 1.14f, 5,  6,  18f,   9f },
        { 171f, 1.02f, 1.08f, 5, 10,   2f,   5f },
        {   6f, 1.93f, 0.72f, 7,  5,  58f,  13f },
    };
    public static final int PLATE_COUNT = PLATES.length;

    /**
     * @param bodyYaw  the player's body yaw, or a yaw that lags behind it, in degrees
     * @param age      ticks since the shield went up; plates arrive 0..6 ticks apart
     * @param closing  ticks since it began to close, or -1
     * @param hitPlate plate that was hit, or -1; hitAge = ticks since then
     * @param viewYaw  the camera's yaw when this is your own shield in first person, else NaN
     */
    public static void plates(Sink out, int seed, float bodyYaw, int age, int closing,
                              int hitPlate, int hitAge, float viewYaw) {
        for (int i = 0; i < PLATES.length; i++) {
            float[] p = PLATES[i];
            int late = (int) (rand(i, seed) * 7f);
            int open = closing < 0 ? step((age - late) * 3) : step(15 - (closing - late) * 3);
            if (open == 0) continue;
            float yaw = p[0] + bodyYaw + (rand(i, seed + 1) - 0.5f) * 10f;
            boolean mine = !Float.isNaN(viewYaw);
            // Straight ahead of your own eyes: leave a clear lane, then edges only.
            float off = mine ? Math.abs(wrap(yaw - viewYaw)) : 180f;
            if (mine && off < 22f && p[1] > 1.1f) continue;
            int hit = i == hitPlate && hitAge >= 0 && hitAge < 12 ? 1 + hitAge : 0;
            float dist = p[2] - (hit == 1 ? 2 * TEXEL : hit == 2 ? TEXEL : 0);   // pushed in, two frames
            int halfW = (int) p[3], halfH = (int) p[4];
            int b = halfW | (off < 60f ? 128 : 0);
            standing(out, yaw, dist, p[1], p[5], p[6], halfW * TEXEL, halfH * TEXEL,
                     -halfH * TEXEL, open | hit << 4, 16 + i * 7 + (seed & 127), b, halfH);
        }
    }

    /** Plate nearest to a yaw (from the wearer to the attacker), both in Minecraft's degrees. */
    public static int plateToward(float bodyYaw, float yaw) {
        int best = 0;
        float least = 999f;
        for (int i = 0; i < PLATES.length - 1; i++) {                // the last one lies above the head
            float d = Math.abs((((yaw - bodyYaw - PLATES[i][0]) % 360f) + 540f) % 360f - 180f);
            if (d < least) {
                least = d;
                best = i;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ 2. shell (dome, domain)
    /**
     * Upper half of a cube blown up to a sphere: no poles, near-square texels everywhere, and few
     * enough patches to stay faceted. Corners are dented so the outline is not a circle.
     *
     * @param patches patches along one cube edge; about one per 1 to 2 blocks of radius
     * @param dent    how far corners move in or out, as a part of the radius: 0.03 to 0.05
     * @param sink    blocks the shell goes below the origin
     */
    public static void shell(Sink out, int seed, float radius, int patches, float dent, float sink,
                             int progress, ShellEvent event, boolean perPatch) {
        int half = (patches + 1) / 2;
        for (int face = 0; face < 5; face++) {
            for (int i = 0; i < patches; i++) {
                for (int j = 0; j < (face == 4 ? patches : half); j++) {
                    float a0 = -1f + 2f * i / patches, a1 = -1f + 2f * (i + 1) / patches;
                    float b0 = face == 4 ? -1f + 2f * j / patches : (float) j / half;
                    float b1 = face == 4 ? -1f + 2f * (j + 1) / patches : (float) (j + 1) / half;
                    int id = face * 4096 + i * 64 + j;
                    float[] mid = direction(face, (a0 + a1) / 2, (b0 + b1) / 2);
                    int e = event == null || !perPatch ? -1 : step(event.at(mid[0], mid[1], mid[2], id));
                    corner(out, seed, face, a0, b0, radius, dent, sink, progress, e, event);
                    corner(out, seed, face, a1, b0, radius, dent, sink, progress, e, event);
                    corner(out, seed, face, a1, b1, radius, dent, sink, progress, e, event);
                    corner(out, seed, face, a0, b1, radius, dent, sink, progress, e, event);
                }
            }
        }
    }

    private static void corner(Sink out, int seed, int face, float a, float b, float radius,
                               float dent, float sink, int progress, int step, ShellEvent event) {
        float[] d = direction(face, a, b);
        // Same corner reached from two faces gives the same key, so no cracks open.
        int key = Math.round(d[0] * 500) * 73856093 ^ Math.round(d[1] * 500) * 19349663
                ^ Math.round(d[2] * 500) * 83492791;
        boolean base = face != 4 && b <= 0f;                            // the foot is exact, so no gap to the floor
        float r = base ? radius : radius * (1f + dent * (2f * rand(key, seed) - 1f));
        float quarter = (float) (Math.PI / 4) * radius;                 // arc length of half a face
        float u = face == 4 ? a * quarter + 256f : (2 * face + a) * quarter;
        float v = b * quarter;
        float y = d[1] * r;
        if (base) { y = -sink; v = -sink; }
        out.vertex(d[0] * r, y, d[2] * r, u, v,
                   byteOf(progress), seed & 255, byteOf(Math.round(255 * Math.max(0, d[1]))),
                   step >= 0 ? step : event == null ? 0 : byteOf(event.at(d[0], d[1], d[2], -1)));
    }

    /** a and b run -1..1 over a cube face with even angles. Faces 0..3 are the sides, 4 the top. */
    private static float[] direction(int face, float a, float b) {
        double x = Math.tan(a * Math.PI / 4), y = Math.tan(b * Math.PI / 4);
        double dx, dy, dz;
        if (face == 4) { dx = x; dy = 1; dz = y; }
        else {
            double yaw = face * Math.PI / 2;
            dx = Math.cos(yaw) - x * Math.sin(yaw);
            dz = Math.sin(yaw) + x * Math.cos(yaw);
            dy = y;
        }
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return new float[] { (float) (dx / len), (float) (dy / len), (float) (dz / len) };
    }

    // ------------------------------------------------------------------ 3. aura cards
    // yaw, distance, half width, height (texels), extra turn. The first four stand behind the body.
    private static final float[][] AURA = {
        { 167f, 0.30f, 15, 47,   9f },
        { -128f, 0.44f, 9, 34, -31f },
        { 109f, 0.52f, 8, 27,  38f },
        { -78f, 0.50f, 6, 21, -52f },
        {  37f, 0.52f, 7, 14,  18f },
        { -28f, 0.56f, 5, 10, -25f },
    };

    /** toCameraYaw: yaw from the wearer to the camera; NaN for your own aura in first person. */
    public static void aura(Sink out, int seed, float bodyYaw, float strength, float toCameraYaw) {
        boolean mine = Float.isNaN(toCameraYaw);
        for (int i = 0; i < AURA.length; i++) {
            float[] c = AURA[i];
            float yaw = (mine ? c[0] * 0.55f + bodyYaw : c[0] + toCameraYaw);
            float tall = mine ? Math.min(c[3] * 0.4f, 17) : c[3];               // own view: low flames only
            float dist = mine ? 0.95f + c[1] * 0.4f : c[1];               // ahead of your feet, below the gaze
            int power = step(Math.round(15 * strength) - (int) (3 * rand(i, seed)));
            if (power <= 0) continue;
            float w = c[2] * TEXEL, h = tall * TEXEL;
            card(out, yaw, dist, c[4], w, h, power, 40 + i * 31 + (seed & 31), (int) c[2], (int) tall);
        }
    }

    // ------------------------------------------------------------------ 4. summon curtain
    private static final float[][] CURTAIN = {
        { 12f, 0.86f, 10, 36, 8f, 1 }, { 82f, 0.74f, 8, 30, -16f, 2 }, { 149f, 0.92f, 14, 52, 5f, 0 },
        { -126f, 0.70f, 9, 39, 21f, 4 }, { -57f, 0.98f, 6, 23, -11f, 3 },
    };

    /** risen and torn count in ticks; every strip starts 0..4 ticks late. scale 1 fits a zombie. */
    public static void curtain(Sink out, int seed, float yaw0, float scale, int risenTicks, int tornTicks) {
        for (int i = 0; i < CURTAIN.length; i++) {
            float[] c = CURTAIN[i];
            int rise = step((risenTicks - (int) c[5]) * 2);
            int torn = step((tornTicks - (int) c[5]) * 2);
            if (rise <= 0 || torn >= 15) continue;
            int halfW = byteOf(Math.round(c[2] * scale)), tall = byteOf(Math.round(c[3] * scale));
            card(out, yaw0 + c[0], c[1] * scale, c[4], halfW * TEXEL, tall * TEXEL,
                 rise | torn << 4, 60 + i * 37 + (seed & 31), halfW, tall);
        }
    }

    // ------------------------------------------------------------------ 5. strips on a zone rim
    public static void wall(Sink out, int seed, float radius, float maxHeight, int open, Ground ground) {
        float turn = rand(0, seed) * 360f;
        float end = turn + 360f;
        for (int i = 1; turn < end; i++) {
            float len = 0.7f + 1.5f * rand(i, seed + 3);                 // blocks of rim per strip
            float deg = (float) Math.toDegrees(len / radius);
            if (rand(i, seed + 4) > 0.36f && turn + deg <= end) {
                int halfW = Math.round(len * 8f), tall = Math.round(16 * maxHeight * (0.45f + 0.55f * rand(i, seed + 5)));
                float yaw = turn + deg / 2;
                double rad = Math.toRadians(yaw);
                float x = (float) (-Math.sin(rad) * radius), z = (float) (Math.cos(rad) * radius);
                float y = ground == null ? 0 : ground.top((int) Math.floor(x), (int) Math.floor(z));
                if (!Float.isNaN(y)) {
                    standing(out, yaw, radius, y, 0, 0, halfW * TEXEL, 0, tall * TEXEL,
                             open, byteOf(i * 29 + seed & 255), byteOf(halfW), byteOf(tall));
                }
            }
            turn += deg * (1f + 0.25f * rand(i, seed + 6));              // uneven gaps
        }
    }

    /** zone_rim, byte a: a round edge, a lopsided patch of blocks, or every block within the radius. */
    public static final int ROUND = 0, PATCH = 1, DISC = 2;

    private static final int[][] HEAVY = {
        { 7, 3 }, { 3, 7 }, { -3, 7 }, { -7, 3 }, { -7, -3 }, { -3, -7 }, { 3, -7 }, { 7, -3 },
    };

    /**
     * Is a block in the marked zone? The same whole-number test as in zone_rim.fsh, so what is drawn is what
     * hurts. Safe on a server. dx, dz: blocks from the block at the origin. radius8: 1/8 blocks, up to 255.
     */
    public static boolean inZone(int dx, int dz, int radius8, int seed, int shape) {
        if (shape != PATCH) return (dx * dx + dz * dz) * 64 <= radius8 * radius8;
        int k = seed & 7;
        int[] none = { 0, 0 };
        return within(dx, -dz, none, 0, 34, radius8) || within(dx, -dz, HEAVY[k], 4, 30, radius8)
            || within(dx, -dz, HEAVY[k + ((k & 1) == 0 ? 3 : 5) & 7], 4, 18, radius8);
    }

    private static boolean within(int x, int v, int[] dir, int reach, int size, int radius8) {
        long px = x * 512L - (long) dir[0] * radius8 * reach, pv = v * 512L - (long) dir[1] * radius8 * reach;
        long r = (long) radius8 * size;
        return px * px + pv * pv <= r * r;
    }

    /** The same strips for an edge of blocks (zone_rim with the same radius8, seed and shape). */
    public static void wallOnBlocks(Sink out, int seed, int radius8, int shape, float maxHeight, int open, Ground ground) {
        int n = radius8 / 8 + 1;
        int[][] sides = { { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };          // yaw 0, 90, 180, 270
        for (int bx = -n; bx <= n; bx++) for (int bz = -n; bz <= n; bz++) {
            if (!inZone(bx, bz, radius8, seed, shape)) continue;
            for (int s = 0; s < 4; s++) {
                int nx = bx + sides[s][0], nz = bz + sides[s][1];
                int id = (bx * 131 + bz) * 4 + s;
                if (inZone(nx, nz, radius8, seed, shape) || rand(id, seed + 4) < 0.45f) continue;
                float y = ground == null ? 0 : ground.top(bx, bz);
                if (Float.isNaN(y)) continue;
                int halfW = 5 + (int) (rand(id, seed + 3) * 3.99f);
                int tall = Math.round(16 * maxHeight * (0.35f + 0.65f * rand(id, seed + 5)));
                float slide = (rand(id, seed + 6) - 0.5f) * (1f - halfW / 8f);
                int i = id;
                float sx = bx - sides[s][1] * slide, sz = bz + sides[s][0] * slide;
                standing((x, py, z, u, v, r, g, b, a) -> out.vertex(x + sx, py, z + sz, u, v, r, g, b, a),
                         s * 90f, 0.49f, y, 0, 0, halfW * TEXEL, 0, tall * TEXEL,
                         open, i * 29 + seed & 255, halfW, tall);
            }
        }
    }

    // ------------------------------------------------------------------ 6. flat things on the ground
    /** One quad per block column, each lifted onto its own ground. Same uv, so the drawing continues. */
    public static void ground(Sink out, float halfSize, float originX, float originZ, float lift,
                              int r, int g, int b, int a, Ground ground) {
        int x0 = (int) Math.floor(originX - halfSize), x1 = (int) Math.floor(originX + halfSize);
        int z0 = (int) Math.floor(originZ - halfSize), z1 = (int) Math.floor(originZ + halfSize);
        for (int bx = x0; bx <= x1; bx++) {
            for (int bz = z0; bz <= z1; bz++) {
                float y = ground == null ? 0f : ground.top(bx, bz);
                if (Float.isNaN(y)) continue;
                float ax = Math.max(bx - originX, -halfSize), cx = Math.min(bx + 1 - originX, halfSize);
                float az = Math.max(bz - originZ, -halfSize), cz = Math.min(bz + 1 - originZ, halfSize);
                if (cx <= ax || cz <= az) continue;
                y += lift;
                // v points north, so a drawn map is not mirrored when seen from above
                out.vertex(ax, y, az, ax, -az, r, g, b, a);
                out.vertex(ax, y, cz, ax, -cz, r, g, b, a);
                out.vertex(cx, y, cz, cx, -cz, r, g, b, a);
                out.vertex(cx, y, az, cx, -az, r, g, b, a);
            }
        }
    }

    // ------------------------------------------------------------------ 7. one quad
    /** Facing quad around a point: right and up are the camera's (or world up for a rift). */
    public static void facing(Sink out, float halfW, float halfH, float[] right, float[] up,
                              int r, int g, int b, int a) {
        for (int i = 0; i < 4; i++) {
            float s = (i == 0 || i == 3) ? -halfW : halfW, t = i < 2 ? -halfH : halfH;
            out.vertex(right[0] * s + up[0] * t, right[1] * s + up[1] * t, right[2] * s + up[2] * t,
                       s, t, r, g, b, a);
        }
    }

    // ------------------------------------------------------------------ helpers
    private static void card(Sink out, float yaw, float dist, float twist, float halfW, float tall,
                             int r, int g, int b, int a) {
        double rad = Math.toRadians(yaw), tw = Math.toRadians(yaw + twist);
        float ox = (float) (-Math.sin(rad) * dist), oz = (float) (Math.cos(rad) * dist);
        float rx = (float) -Math.cos(tw), rz = (float) -Math.sin(tw);
        out.vertex(ox - rx * halfW, 0, oz - rz * halfW, -halfW, 0, r, g, b, a);
        out.vertex(ox + rx * halfW, 0, oz + rz * halfW, halfW, 0, r, g, b, a);
        out.vertex(ox + rx * halfW, tall, oz + rz * halfW, halfW, tall, r, g, b, a);
        out.vertex(ox - rx * halfW, tall, oz - rz * halfW, -halfW, tall, r, g, b, a);
    }

    /** Upright quad at a yaw and distance, tilted and rolled around its own middle. */
    private static void standing(Sink out, float yaw, float dist, float y, float tilt, float roll,
                                 float halfW, float low, float high, int r, int g, int b, int a) {
        double rad = Math.toRadians(yaw), ti = Math.toRadians(tilt), ro = Math.toRadians(roll);
        float fx = (float) -Math.sin(rad), fz = (float) Math.cos(rad);      // Minecraft yaw: 0 = +z
        float rx = (float) -Math.cos(rad), rz = (float) -Math.sin(rad);
        for (int i = 0; i < 4; i++) {
            float s = (i == 0 || i == 3) ? -halfW : halfW, t = i < 2 ? low : high;
            float s2 = (float) (s * Math.cos(ro) - t * Math.sin(ro)), t2 = (float) (s * Math.sin(ro) + t * Math.cos(ro));
            float back = (float) (-t2 * Math.sin(ti)), rise = (float) (t2 * Math.cos(ti));
            out.vertex(fx * (dist + back) + rx * s2, y + rise, fz * (dist + back) + rz * s2, s, t, r, g, b, a);
        }
    }

    private static float wrap(float deg) {
        deg %= 360f;
        return deg >= 180f ? deg - 360f : deg < -180f ? deg + 360f : deg;
    }
}
