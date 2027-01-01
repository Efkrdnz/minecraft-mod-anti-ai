package com.example.examplemod.editor;

/**
 * Bends a drawn strip into a ring round the attacker, and the clock of the swing. The shape, the timing and the way it tears are those of the
 * layered slash in the skill minecraft-slash-vfx, but every picture is worked out once on the processor and kept as a texture:
 * no shader of its own, so it looks the same with a shader pack on. Plain Java, no Minecraft; the server uses the plane for its hit test.
 */
public final class SlashRing {
    public static final int STAGES = 12;
    /** How far along the swing the front is, and which share of the noise is gone, per stage. Fast in, slow out. */
    private static final float[] HEAD = {0.17f, 0.43f, 0.68f, 0.87f, 0.96f, 1, 1, 1, 1, 1, 1, 1};
    // less in the first ticks than in the skill: a drawing has to be seen before it tears
    private static final float[] ERODE = {0.08f, 0.09f, 0.11f, 0.15f, 0.22f, 0.32f, 0.43f, 0.54f, 0.66f, 0.77f, 0.86f, 0.93f};
    private static final float[] AIR_LEAD = {0.06f, 0.10f, 0.10f, 0.10f, 0.04f, 0, 0, 0, 0, 0, 0, 0};
    private static final float[] AIR_ERODE = {0, 0, 0, 0.04f, 0.10f, 0.20f, 0.34f, 0.48f, 0.62f, 0.74f, 0.85f, 0.93f};
    private static final int W = SlashDrawing.W, H = SlashDrawing.H, AIR = 10, TURN = -8, LIFT = 11;
    private static final float T = 1 / 16f;
    /** The ring is a shallow bowl, its outer edge up: flat, somebody who stands beside the attacker would see only a line. */
    private static final float BOWL = (float) Math.tan(Math.toRadians(24));

    private SlashRing() {
    }

    // ---------------------------------------------------------------- clock

    public static int stage(int age, int life) {
        return Math.max(0, Math.min(STAGES - 1, age * STAGES / Math.max(life, 1)));
    }

    /** 0 at the start of the swing, 1 at its end. Below 0 before it begins. */
    public static float head(int age, int life) {
        return age < 0 ? -1 : HEAD[stage(age, life)];
    }

    public static int tickAt(float along, int life) {
        for (int age = 0; age < life; age++) if (head(age, life) >= along) return age;
        return life - 1;
    }

    /** 0 to range - 1, the same for the same seed on every side. */
    public static int pick(int seed, int salt, int range) {
        int h = seed * 0x9E3779B9 ^ salt * 0x85EBCA6B;
        h = (h ^ h >>> 15) * 0x2C1B3C6D;
        h = (h ^ h >>> 12) * 0x297A2D39;
        return Math.floorMod(h ^ h >>> 15, range);
    }

    // ---------------------------------------------------------------- the plane of the swing

    /** x: the way the blade travels at the middle of the swing. y: away from the attacker. n: across. */
    public record Plane(float xx, float xy, float xz, float yx, float yy, float yz) {
        public float nx() {
            return xy * yz - xz * yy;
        }

        public float ny() {
            return xz * yx - xx * yz;
        }

        public float nz() {
            return xx * yy - xy * yx;
        }
    }

    /** Only 70 percent of the pitch is used, or a look down buries the ring in the floor. toLeft: from right to left, as a right arm swings. */
    public static Plane plane(int tilt, float yaw, float pitch, boolean toLeft) {
        double side = toLeft ? 1 : -1, ya = Math.toRadians(yaw), pi = Math.toRadians(Math.max(-60, Math.min(60, pitch * 0.7f)));
        double[] f = {-Math.sin(ya) * Math.cos(pi), -Math.sin(pi), Math.cos(ya) * Math.cos(pi)};
        double[] r = {-Math.cos(ya), 0, -Math.sin(ya)};
        double[] up = cross(r, f);
        double li = Math.toRadians(LIFT), ro = Math.toRadians(tilt * side), tu = Math.toRadians(TURN * side);
        double[] y = add(f, Math.cos(li), up, Math.sin(li));
        double[] x = add(r, Math.cos(ro), cross(r, y), Math.sin(ro));
        double[] yt = add(y, Math.cos(tu), x, Math.sin(tu)), xt = add(x, Math.cos(tu), y, -Math.sin(tu));
        double s = -side;
        return new Plane((float) (s * xt[0]), (float) (s * xt[1]), (float) (s * xt[2]), (float) yt[0], (float) yt[1], (float) yt[2]);
    }

    /** Where a point lies on the swing: 0 start, 1 end, outside that not covered. Relative to the centre. */
    public static float along(Plane p, int span, float x, float y, float z) {
        double u = x * p.xx + y * p.xy + z * p.xz, v = x * p.yx + y * p.yy + z * p.yz;
        return (float) (Math.toDegrees(Math.atan2(u, v)) / span + 0.5);
    }

    /** The way the blade travels at that place. */
    public static float[] tangent(Plane p, int span, float along) {
        double a = Math.toRadians((along - 0.5f) * span);
        float c = (float) Math.cos(a), s = (float) -Math.sin(a);
        return new float[]{p.xx * c + p.yx * s, p.xy * c + p.yy * s, p.xz * c + p.yz * s};
    }

    // ---------------------------------------------------------------- the pictures

    /** All frames of one drawing: 4 x 3 pictures of the ring from above its plane, then the impact line and the sparks. 0xAARRGGBB. */
    public record Sheet(int width, int height, int cell, int[] pixels) {
    }

    private static final int LINE_W = 72, LINE_H = 8, SPARK_W = 8, SPARK_H = 4;

    public static Sheet bake(SlashDrawing d, boolean air) {
        return bake(d, air, false);
    }

    /** whole: nothing is torn yet, for looking at it. */
    public static Sheet bake(SlashDrawing d, boolean air, boolean whole) {
        int cell = 2 * (d.size + AIR + 2), width = 4 * cell, height = 3 * cell + 5 * LINE_H + SPARK_H;
        int[] out = new int[width * height];
        int[] tones = new int[5];
        for (int t = 1; t < 5; t++) tones[t] = 0xFF000000 | d.color(t);
        int[] wind = {0xFF5F5B66, 0xFF87828A, 0xFFAAA4A7};
        for (int i = 0; i < 3; i++) wind[i] = 0xFF000000 | SlashDrawing.mix(wind[i] & 0xFFFFFF, d.body, 0.12f);
        for (int py = 0; py < cell; py++) {
            for (int px = 0; px < cell; px++) {
                float x = px - cell / 2f + 0.5f, y = cell / 2f - py - 0.5f;
                double turn = Math.atan2(x, y) / (2 * Math.PI), length = Math.sqrt(x * x + y * y);
                float u = (float) (turn / (d.span / 360.0) + 0.5), v = across(length, d.size, d.inner(), u);
                boolean on = u >= 0 && u < 1 && v >= 0 && v < 1;
                float au = (float) (turn / (Math.min(300, d.span + 12) / 360.0) + 0.5), av = across(length, d.size + AIR, d.inner() + 1, au);
                boolean inAir = air && au >= 0 && au < 1 && av >= 0 && av < 1;
                if (!on && !inAir) continue;
                for (int stage = 0; stage < STAGES; stage++) {
                    int c = on ? stroke(d, tones, u, v, stage, whole) : 0;
                    if (c == 0 && inAir) c = streak(wind, au, av, stage);
                    if (c != 0) out[(stage / 4 * cell + py) * width + stage % 4 * cell + px] = c;
                }
            }
        }
        line(out, width, 3 * cell, tones);
        String[][] sparks = {{"........", "..123444", ".....23.", "........"}, {"........", "...12344", "........", "........"},
                {"........", "....2343", "........", "........"}, {"........", ".....23.", "........", "........"}};
        for (int f = 0; f < 4; f++) for (int y = 0; y < SPARK_H; y++) for (int x = 0; x < SPARK_W; x++) {
            char c = sparks[f][y].charAt(x);
            if (c != '.') out[(3 * cell + 5 * LINE_H + y) * width + f * SPARK_W + x] = tones[c - '0'];
        }
        return new Sheet(width, height, cell, out);
    }

    /** 0 at the outer edge, 1 at the inner one. The ring opens as it goes: a spiral, never a circle. */
    private static float across(double length, int outer, int inner, float u) {
        float o = outer * (0.84f + 0.16f * u), i = inner * (1.06f - 0.10f * u);
        return (float) ((o - length) / (o - i));
    }

    private static int stroke(SlashDrawing d, int[] tones, float u, float v, int stage, boolean whole) {
        float x = u + 1 - HEAD[stage];                                   // the picture slides in and stops when its front reaches the end
        if (x >= 1) return 0;
        int tone = d.tones[(int) (v * H) * W + (int) (x * W)];
        if (tone == 0) return 0;
        if (whole) return tones[tone];
        float keep = 0.74f * NOISE[(int) (v * H) * W + (int) (u * W)] / 255 + 0.15f * x + 0.11f * (1 - v), gone = ERODE[stage];
        if (keep < gone) return 0;                                       // the holes stay on the ring while the stroke moves over them
        if (stage < 3 && x > 0.30f && v < 0.55f && tone > SlashDrawing.BODY) tone = SlashDrawing.HOT;        // the swing at full speed
        else if (tone != SlashDrawing.HOT && tone > 1 && keep < gone + 0.07f) tone--;                         // about to go
        return tones[tone];
    }

    private static int streak(int[] wind, float u, float v, int stage) {
        float head = Math.min(1, HEAD[stage] + AIR_LEAD[stage]);
        if (u > head) return 0;
        int life = WIND[(int) (v * H) * W + (int) (u * W)];
        if (life == 0) return 0;
        float keep = life / 255f - 0.18f * (1 - u);
        if (keep < AIR_ERODE[stage]) return 0;
        int tone = u > head - 0.22f && stage < 5 ? 2 : 1;
        return wind[keep < AIR_ERODE[stage] + 0.10f ? tone - 1 : tone];
    }

    /** A flat dash that shoots out along the swing. x 16 is the point of contact. Uneven on purpose. */
    private static void line(int[] out, int width, int top, int[] tones) {
        float[][] frames = {{9, 27, 1.1f}, {4, 50, 1.7f}, {6, 71, 1.4f}, {17, 71, 0.7f}, {38, 67, 0.4f}};
        int[][] holes = {{}, {5, 23, 31}, {5, 20, 27, 3, 44, 50}, {4, 35, 40, 3, 30, 54}, {4, 46, 52, 4, 58, 61}};
        for (int f = 0; f < 5; f++) {
            float a = frames[f][0], b = frames[f][1], half = frames[f][2], peak = a + (b - a) * 0.30f;
            for (int x = (int) a; x <= b; x++) {
                float k = x < peak ? (x - a + 1) / (peak - a + 1) : (b + 1 - x) / (b + 1 - peak), t = half * (float) Math.pow(k, 0.6);
                next:
                for (int y = 0; y < LINE_H; y++) {
                    float d = y + 0.5f - 4.4f;
                    if (!(-t <= d && d <= t * 0.8f || y == 4 && k > 0.04f)) continue;
                    for (int h = 0; h < holes[f].length; h += 3) if (y == holes[f][h] && x >= holes[f][h + 1] && x < holes[f][h + 2]) continue next;
                    boolean core = Math.abs(d) < t * 0.62f || y == 4;
                    out[(top + f * LINE_H + y) * width + x] = tones[f == 0 || core && f < 4 ? 4 : core ? 3 : 2];
                }
            }
        }
    }

    // ---------------------------------------------------------------- noise: long along the swing, so holes open as scratches

    private static final int[] NOISE = noise(), WIND = wind();

    private static int[] noise() {
        java.util.Random rng = new java.util.Random(11);
        float[] g = new float[W * H];
        int[] lengths = {5, 6, 7, 9, 11, 13};
        for (int y = 0; y < H; ) {
            int h = Math.min(rng.nextInt(3) == 0 ? 2 : 1, H - y), start = rng.nextInt(W);
            for (int x = 0; x < W; ) {
                int n = Math.min(lengths[rng.nextInt(6)], W - x);
                float v = rng.nextFloat();
                for (int i = 0; i < n; i++) for (int j = 0; j < h; j++) g[(y + j) * W + (start + x + i) % W] = v + 0.10f * (1 - Math.abs(2 * (i + 0.5f) / n - 1)) - 0.05f * j;
                x += n;
            }
            y += h;
        }
        float[] flat = g.clone();
        java.util.Arrays.sort(flat);
        int[] out = new int[W * H];
        for (int i = 0; i < out.length; i++) out[i] = 1 + (int) (254f * java.util.Arrays.binarySearch(flat, g[i]) / flat.length);
        return out;
    }

    private static int[] wind() {
        java.util.Random rng = new java.util.Random(5);
        int[] g = new int[W * H];
        float[][] rows = {{0, 0.45f, 1}, {2, 0.75f, 0.80f}, {3, 0.40f, 0.70f}, {6, 0.60f, 0.62f}, {8, 0.35f, 0.50f}, {13, 0.35f, 0.45f}, {18, 0.40f, 0.42f}};
        for (float[] r : rows) {
            int start = rng.nextInt(W);
            for (int x = 0; x < W; ) {
                int n = 16 + rng.nextInt(29);
                float v = Math.max(0.05f, Math.min(1, r[2] - 0.16f + 0.24f * rng.nextFloat()));
                if (rng.nextFloat() < r[1]) for (int i = 0; i < Math.min(n, W - x); i++) {
                    g[(int) r[0] * W + (start + x + i) % W] = Math.max(1, (int) (255 * (v - (Math.min(i, n - 1 - i) < 4 ? 0.12f : 0))));
                }
                x += n + 3 + rng.nextInt(12);
            }
        }
        return g;
    }

    // ---------------------------------------------------------------- the mesh. Positions in blocks, u and v from 0 to 1 on the sheet

    public interface Out {
        void vertex(float x, float y, float z, float u, float v);
    }

    /** 14 quads. The u and v are places in the flat picture, not along the arc: so no pixel gets bent into a wedge. */
    public static void ring(Plane p, float cx, float cy, float cz, SlashDrawing d, Sheet s, int stage, Out out) {
        int pieces = 14, span = Math.min(300, d.span + 12);
        double half = Math.toRadians(span / 2.0 + 1.5), step = 2 * half / pieces;
        float far = (float) ((d.size + AIR + 1) / Math.cos(step / 2)), near = Math.max(0, d.inner() * 0.96f * (float) Math.cos(step / 2) - 1);
        far = Math.min(far, s.cell / 2f / (float) Math.max(Math.cos(step / 2), 0.9));
        float ox = stage % 4 * s.cell + s.cell / 2f, oy = stage / 4 * s.cell + s.cell / 2f;
        for (int i = 0; i < pieces; i++) {
            double a = -half + i * step, b = a + step;
            corner(p, cx, cy, cz, a, near, rise(p, d, near), ox, oy, s, out);
            corner(p, cx, cy, cz, a, far, rise(p, d, far), ox, oy, s, out);
            corner(p, cx, cy, cz, b, far, rise(p, d, far), ox, oy, s, out);
            corner(p, cx, cy, cz, b, near, rise(p, d, near), ox, oy, s, out);
        }
    }

    /** How far a point at this distance from the middle is off the plane, along n. Zero in the middle of the band. */
    private static float rise(Plane p, SlashDrawing d, float r) {
        return (r - (d.size + d.inner()) / 2f) * (p.ny() < 0 ? -BOWL : BOWL);
    }

    private static void corner(Plane p, float cx, float cy, float cz, double angle, float r, float n, float ox, float oy, Sheet s, Out out) {
        float edge = s.cell / 2f, u = (float) Math.sin(angle) * r, v = (float) Math.cos(angle) * r;
        float most = Math.max(Math.abs(u), Math.abs(v));
        if (most > edge) {                                               // never into the next frame
            u *= edge / most;
            v *= edge / most;
        }
        out.vertex(cx + (p.xx * u + p.yx * v + p.nx() * n) * T, cy + (p.xy * u + p.yy * v + p.ny() * n) * T, cz + (p.xz * u + p.yz * v + p.nz() * n) * T, (ox + u) / s.width, (oy - v) / s.height);
    }

    /** Each spark starts on the ring one tick before the front gets there, then leaves along the tangent and slows down. */
    public static void sparks(Plane p, float cx, float cy, float cz, SlashDrawing d, Sheet s, float time, int seed, int count, Out out) {
        for (int i = 0; i < count; i++) {
            float along = 0.06f + 0.90f * pick(seed, i * 7 + 1, 1000) / 1000f;
            int start = Math.max(0, tickAt(along, d.life) - 1), life = 5 + pick(seed, i * 7 + 2, 5);
            float t = time - start;
            if (t < 0 || t >= life) continue;
            float open = 0.84f + 0.16f * along, share = pick(seed, i * 7 + 3, 100) / 100f;
            float r = i % 3 == 2 ? d.inner() + (d.size * open - d.inner()) * share : d.size * open - 3 + 5 * share;
            float gone = (1.6f + 0.024f * pick(seed, i * 7 + 4, 100)) * (1 - (float) Math.pow(0.80, t)) / 0.20f;
            float away = 0.10f + 0.25f * pick(seed, i * 7 + 5, 100) / 100f, off = (pick(seed, i * 7 + 6, 100) - 50) / 160f;
            double a = Math.toRadians((along - 0.5f) * d.span);
            float sin = (float) Math.sin(a), cos = (float) Math.cos(a), dx = cos + sin * away, dy = -sin + cos * away;
            float u = sin * r + dx * gone, v = cos * r + dy * gone, w = rise(p, d, r) + off * gone;
            float[] way = {p.xx * dx + p.yx * dy + p.nx() * off, p.xy * dx + p.yy * dy + p.ny() * off, p.xz * dx + p.yz * dy + p.nz() * off};
            int frame = Math.min(3, (int) (t * 4 / life));
            float top = 3 * s.cell + 5 * LINE_H;
            strip(cx + (p.xx * u + p.yx * v + p.nx() * w) * T, cy + (p.xy * u + p.yy * v + p.ny() * w) * T, cz + (p.xz * u + p.yz * v + p.nz() * w) * T,
                    way, -4, 4, SPARK_H, frame * SPARK_W / (float) s.width, (frame + 1) * SPARK_W / (float) s.width, top / s.height, (top + SPARK_H) / s.height, out);
        }
    }

    /** The line on a target that was hit. Drawn 0.35 blocks nearer to the camera, or the target's own body hides it. Five ticks. */
    public static void impact(float cx, float cy, float cz, float[] way, int age, Sheet s, Out out) {
        if (age < 0 || age > 4) return;
        float near = 1 - 0.35f / Math.max(0.7f, (float) Math.sqrt(cx * cx + cy * cy + cz * cz)), top = 3 * s.cell + age * LINE_H;
        strip(cx * near, cy * near, cz * near, way, -16, 56, LINE_H, 0, LINE_W / (float) s.width, top / s.height, (top + LINE_H) / s.height, out);
    }

    /** A strip along a direction that turns its face to the camera at 0,0,0. from, to and height in texels. */
    private static void strip(float x, float y, float z, float[] way, int from, int to, int height, float u0, float u1, float v0, float v1, Out out) {
        double n = Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);
        double[] d = {way[0] / n, way[1] / n, way[2] / n}, s = cross(new double[]{x, y, z}, d);
        double l = Math.sqrt(s[0] * s[0] + s[1] * s[1] + s[2] * s[2]);
        if (l < 1e-4) return;                                            // seen end on: nothing to draw
        if (s[1] < 0) l = -l;                                            // the drawing's top stays on top
        float sx = (float) (s[0] / l * height * T / 2), sy = (float) (s[1] / l * height * T / 2), sz = (float) (s[2] / l * height * T / 2);
        float ax = x + (float) d[0] * from * T, ay = y + (float) d[1] * from * T, az = z + (float) d[2] * from * T;
        float bx = x + (float) d[0] * to * T, by = y + (float) d[1] * to * T, bz = z + (float) d[2] * to * T;
        out.vertex(ax + sx, ay + sy, az + sz, u0, v0);
        out.vertex(ax - sx, ay - sy, az - sz, u0, v1);
        out.vertex(bx - sx, by - sy, bz - sz, u1, v1);
        out.vertex(bx + sx, by + sy, bz + sz, u1, v0);
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] add(double[] a, double ka, double[] b, double kb) {
        return new double[]{a[0] * ka + b[0] * kb, a[1] * ka + b[1] * kb, a[2] * ka + b[2] * kb};
    }
}
