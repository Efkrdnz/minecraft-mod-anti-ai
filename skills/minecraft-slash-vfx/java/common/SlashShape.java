package com.example.examplemod.vfx;

/**
 * Geometry of the layered slash, in plain floats, so the same code runs in the game, on the server and in the preview
 * script. Positions are blocks; the caller passes the centre, relative to the camera when drawing.
 */
public final class SlashShape {
    private static final float T = 1 / 16f;

    public interface Out {
        void vertex(float x, float y, float z, float u, float v);
    }

    /** The plane of the swing. x: the way the blade travels at the middle of the swing. y: away from the attacker. n: across. */
    public record Plane(float xx, float xy, float xz, float yx, float yy, float yz) {
        public float nx() { return xy * yz - xz * yy; }
        public float ny() { return xz * yx - xx * yz; }
        public float nz() { return xx * yy - xy * yx; }
    }

    private SlashShape() {
    }

    /** @param yaw Minecraft angles: yaw 0 looks to +z, pitch 90 looks down. Only 70 percent of the pitch is used, */
    public static Plane plane(SlashLook.Cut cut, float yaw, float pitch) {      // or a downward look buries the ring
        double ya = Math.toRadians(yaw), pi = Math.toRadians(Math.max(-60, Math.min(60, pitch * 0.7f)));
        double[] f = {-Math.sin(ya) * Math.cos(pi), -Math.sin(pi), Math.cos(ya) * Math.cos(pi)};
        double[] r = {-Math.cos(ya), 0, -Math.sin(ya)};
        double[] up = cross(r, f);
        double li = Math.toRadians(cut.lift()), ro = Math.toRadians(cut.roll()), tu = Math.toRadians(cut.turn());
        double[] y = add(f, Math.cos(li), up, Math.sin(li));
        double[] x = add(r, Math.cos(ro), cross(r, y), Math.sin(ro));
        double[] yt = add(y, Math.cos(tu), x, Math.sin(tu)), xt = add(x, Math.cos(tu), y, -Math.sin(tu));
        double s = cut.toLeft() ? -1 : 1;
        return new Plane((float) (s * xt[0]), (float) (s * xt[1]), (float) (s * xt[2]), (float) yt[0], (float) yt[1], (float) yt[2]);
    }

    /**
     * An arc of quads that covers the ring from inner to outer. The UVs are texels in the plane, measured from the centre,
     * not 0 to 1 along the arc: the shader snaps them first and unrolls the ring itself, so no pixel gets bent.
     *
     * @param shift blocks along the plane's normal. The air sits 0.02 behind the cut, as the camera sees it
     */
    public static void ring(Plane p, float cx, float cy, float cz, int outer, int inner, int span, int pieces, float shift, Out out) {
        double half = Math.toRadians(span / 2.0 + 1.5), step = 2 * half / pieces;
        float far = (float) ((outer + 1) / Math.cos(step / 2)), near = Math.max(0, inner * 0.96f * (float) Math.cos(step / 2) - 1);
        for (int i = 0; i < pieces; i++) {
            double a = -half + i * step, b = a + step;
            corner(p, cx, cy, cz, a, near, shift, out);
            corner(p, cx, cy, cz, a, far, shift, out);
            corner(p, cx, cy, cz, b, far, shift, out);
            corner(p, cx, cy, cz, b, near, shift, out);
        }
    }

    private static void corner(Plane p, float cx, float cy, float cz, double angle, float r, float shift, Out out) {
        float u = (float) Math.sin(angle) * r, v = (float) Math.cos(angle) * r;
        out.vertex(cx + (p.xx * u + p.yx * v) * T + p.nx() * shift, cy + (p.xy * u + p.yy * v) * T + p.ny() * shift,
                cz + (p.xz * u + p.yz * v) * T + p.nz() * shift, u, v);
    }

    /** Which way to push something so that it ends up behind the plane, seen from the camera at 0,0,0. */
    public static float behind(Plane p, float cx, float cy, float cz, float blocks) {
        return p.nx() * cx + p.ny() * cy + p.nz() * cz > 0 ? blocks : -blocks;
    }

    /** Where a point lies on the swing: 0 start, 1 end, outside that not covered. Relative to the centre. For the hit test. */
    public static float along(Plane p, int span, float x, float y, float z) {
        double u = x * p.xx + y * p.xy + z * p.xz, v = x * p.yx + y * p.yy + z * p.yz;
        return (float) (Math.toDegrees(Math.atan2(u, v)) / span + 0.5);
    }

    /** The way the blade travels at that place: x, y, z. */
    public static float[] tangent(Plane p, int span, float along) {
        double a = Math.toRadians((along - 0.5f) * span);
        float c = (float) Math.cos(a), s = (float) -Math.sin(a);
        return new float[]{p.xx * c + p.yx * s, p.xy * c + p.yy * s, p.xz * c + p.yz * s};
    }

    /**
     * Sparks. Each one starts on the ring one tick before the edge gets there, then leaves along the tangent and slows down.
     *
     * @param time age of the cut with the partial tick. Only the place is smooth; the picture changes on whole ticks
     * @param row  row of slash_sparks.png (32 x 128, frames of 8 x 4)
     */
    public static void sparks(Plane p, SlashLook.Cut cut, float cx, float cy, float cz, float time, int seed, int count, int row, Out out) {
        for (int i = 0; i < count; i++) {
            float along = 0.06f + 0.90f * VfxTiming.pick(seed, i * 7 + 1, 1000) / 1000f;
            int start = Math.max(0, SlashTimeline.tickAt(along, cut.life()) - 1);
            int life = 5 + VfxTiming.pick(seed, i * 7 + 2, 5);
            float t = time - start;
            if (t < 0 || t >= life) continue;
            float open = 0.84f + 0.16f * along;
            float share = VfxTiming.pick(seed, i * 7 + 3, 100) / 100f;                    // two in three sit near the edge
            float r = i % 3 == 2 ? cut.inner() + (cut.outer() * open - cut.inner()) * share : cut.outer() * open - 3 + 5 * share;
            float speed = 1.6f + 0.024f * VfxTiming.pick(seed, i * 7 + 4, 100);          // texels in the first tick
            float gone = speed * (1 - (float) Math.pow(0.80, t)) / 0.20f;
            float out1 = 0.10f + 0.25f * VfxTiming.pick(seed, i * 7 + 5, 100) / 100f;     // a little outwards
            float across = (VfxTiming.pick(seed, i * 7 + 6, 100) - 50) / 160f;           // and off the plane
            double a = Math.toRadians((along - 0.5f) * cut.span());
            float sin = (float) Math.sin(a), cos = (float) Math.cos(a);
            float du = cos + sin * out1, dv = -sin + cos * out1;
            float u = sin * r + du * gone, v = cos * r + dv * gone, w = across * gone;
            float dx = p.xx * du + p.yx * dv + p.nx() * across, dy = p.xy * du + p.yy * dv + p.ny() * across,
                    dz = p.xz * du + p.yz * dv + p.nz() * across;
            int frame = Math.min(3, (int) t * 4 / life);
            strip(cx + (p.xx * u + p.yx * v + p.nx() * w) * T, cy + (p.xy * u + p.yy * v + p.ny() * w) * T,
                    cz + (p.xz * u + p.yz * v + p.nz() * w) * T, dx, dy, dz, -4, 4, 4,
                    frame * 8 / 32f, (frame * 8 + 8) / 32f, row * 4 / 128f, (row * 4 + 4) / 128f, out);
        }
    }

    /** The impact line: contact at x 16 of 72 texels, the long end runs on with the swing. Five frames, one per
     * tick. Drawn 0.35 blocks nearer to the camera, or the target's own body would hide it. */
    public static void impact(float cx, float cy, float cz, float[] way, int age, int row, Out out) {
        if (age < 0 || age > 4) return;
        float v = (row * 40 + age * 8) / 640f;
        float near = 1 - 0.35f / Math.max(0.7f, (float) Math.sqrt(cx * cx + cy * cy + cz * cz));
        strip(cx * near, cy * near, cz * near, way[0], way[1], way[2], -16, 56, 8, 0, 1, v, v + 8 / 640f, out);
    }

    /** A strip along a direction that turns its face to the camera at 0,0,0. from, to and height in texels. */
    private static void strip(float x, float y, float z, float dx, float dy, float dz, int from, int to, int height,
                              float u0, float u1, float v0, float v1, Out out) {
        double n = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double[] d = {dx / n, dy / n, dz / n};
        double[] s = cross(new double[]{x, y, z}, d);
        double l = Math.sqrt(s[0] * s[0] + s[1] * s[1] + s[2] * s[2]);
        if (l < 1e-4) return;                                                           // seen end on: nothing to draw
        if (s[1] < 0) l = -l;                                                           // the drawing's top stays on top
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
