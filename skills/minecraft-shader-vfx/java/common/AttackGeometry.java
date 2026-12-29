package com.example.examplemod.vfx;

import org.joml.Vector3d;
import org.joml.Vector3f;

/** Corner maths for the attack quads. Positions come out relative to the camera, UVs in texels. */
public final class AttackGeometry {
    public interface Out {
        void vertex(float x, float y, float z, float u, float v);
    }

    /** A plane, as two directions. */
    public record Axes(Vector3f x, Vector3f y) {
    }

    private AttackGeometry() {
    }

    public static void emit(AttackFx fx, Vector3d camera, Vector3f camRight, Vector3f camUp, Vector3f camForward, Out out) {
        Vector3f c = relative(fx.at, camera);
        switch (fx.place) {
            case PLANE -> quad(c, fx.x, fx.y, fx.width, fx.height, out);
            case BILLBOARD -> {
                // Turn the picture so its x axis follows the aim as the camera sees it.
                Vector3f view = c.lengthSquared() > 1e-6f ? c.normalize(new Vector3f()) : new Vector3f(camForward);
                Vector3f x = new Vector3f(fx.x).sub(new Vector3f(view).mul(fx.x.dot(view)));
                if (x.length() < 0.15f * Math.max(fx.x.length(), 1e-3f)) x.set(camRight);   // aimed at the eye
                x.normalize();
                Vector3f y = x.cross(view, new Vector3f());
                if (y.dot(camUp) < 0) y.negate();
                quad(c, x, y, fx.width, fx.height, out);
            }
            case RIBBON -> ribbon(c, relative(fx.to, camera), fx.width, fx.height, out);
        }
    }

    public interface SheetOut {
        /** u and v from 0 to 1 inside one frame of the sheet. */
        void vertex(float x, float y, float z, float u, float v);
    }

    /**
     * The same quad for a baked sheet. A ribbon longer than the sheet's tile is cut into pieces, so the
     * pixels keep their size: a beam keeps its muzzle and torn end and repeats the middle, the rest repeat whole.
     */
    public static void emitSheet(AttackFx fx, Vector3d camera, Vector3f camRight, Vector3f camUp, Vector3f camForward,
                                 SheetOut out) {
        if (fx.place != AttackFx.Place.RIBBON) {
            emit(fx, camera, camRight, camUp, camForward, (x, y, z, u, v) ->
                    out.vertex(x, y, z, u / fx.width, v / fx.height));
            return;
        }
        int tile = fx.kind.width, length = fx.width;
        int head = fx.kind == AttackFx.Kind.BEAM ? 24 : 0, tail = fx.kind == AttackFx.Kind.BEAM ? 16 : 0;
        Vector3f a = relative(fx.at, camera), along = relative(fx.to, camera).sub(a);
        Vector3f s = side(new Vector3f(along).mul(0.5f).add(a), along, fx.height);
        along.div(length);                                                   // one texel along the ribbon
        if (length <= head + tail) {
            piece(a, along, s, 0, length, 0, tile, out);
            return;
        }
        if (head > 0) piece(a, along, s, 0, head, 0, tile, out);
        int loop = tile - head - tail;
        for (int x = head; x < length - tail; x += loop) {
            piece(a, along, s, x, Math.min(x + loop, length - tail), head, tile, out);
        }
        if (tail > 0) piece(a, along, s, length - tail, length, tile - tail, tile, out);
    }

    private static void piece(Vector3f a, Vector3f along, Vector3f s, int x0, int x1, int u0, int tile, SheetOut out) {
        Vector3f p = new Vector3f(along).mul(x0).add(a), q = new Vector3f(along).mul(x1).add(a);
        float l = u0 / (float) tile, r = (u0 + x1 - x0) / (float) tile;
        out.vertex(p.x - s.x, p.y - s.y, p.z - s.z, l, 0);
        out.vertex(q.x - s.x, q.y - s.y, q.z - s.z, r, 0);
        out.vertex(q.x + s.x, q.y + s.y, q.z + s.z, r, 1);
        out.vertex(p.x + s.x, p.y + s.y, p.z + s.z, l, 1);
    }

    public static Vector3f relative(Vector3d p, Vector3d camera) {
        return new Vector3f((float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z));
    }

    private static void quad(Vector3f c, Vector3f x, Vector3f y, int w, int h, Out out) {
        Vector3f a = new Vector3f(x).mul(w / 32f), b = new Vector3f(y).mul(h / 32f);     // half size in blocks
        out.vertex(c.x - a.x - b.x, c.y - a.y - b.y, c.z - a.z - b.z, 0, 0);
        out.vertex(c.x + a.x - b.x, c.y + a.y - b.y, c.z + a.z - b.z, w, 0);
        out.vertex(c.x + a.x + b.x, c.y + a.y + b.y, c.z + a.z + b.z, w, h);
        out.vertex(c.x - a.x + b.x, c.y - a.y + b.y, c.z - a.z + b.z, 0, h);
    }

    /** Runs from a to b and turns about that line to show its face to the camera, which sits at 0,0,0. */
    private static void ribbon(Vector3f a, Vector3f b, int length, int width, Out out) {
        Vector3f s = side(new Vector3f(a).add(b).mul(0.5f), new Vector3f(b).sub(a), width);
        out.vertex(a.x - s.x, a.y - s.y, a.z - s.z, 0, 0);
        out.vertex(b.x - s.x, b.y - s.y, b.z - s.z, length, 0);
        out.vertex(b.x + s.x, b.y + s.y, b.z + s.z, length, width);
        out.vertex(a.x + s.x, a.y + s.y, a.z + s.z, 0, width);
    }

    /**
     * Trail behind a projectile. Points run newest first and are relative to the camera; dist is blocks
     * travelled since launch at each point. Pass round(dist[0] * 16) as the shader's quadSize.x.
     */
    public static void trail(Vector3f[] points, float[] dist, int width, Out out) {
        for (int i = 0; i + 1 < points.length; i++) {
            Vector3f a = points[i + 1], b = points[i];
            Vector3f sa = side(a, tangent(points, i + 1), width), sb = side(b, tangent(points, i), width);
            float ua = dist[i + 1] * 16, ub = dist[i] * 16;
            out.vertex(a.x - sa.x, a.y - sa.y, a.z - sa.z, ua, 0);
            out.vertex(b.x - sb.x, b.y - sb.y, b.z - sb.z, ub, 0);
            out.vertex(b.x + sb.x, b.y + sb.y, b.z + sb.z, ub, width);
            out.vertex(a.x + sa.x, a.y + sa.y, a.z + sa.z, ua, width);
        }
    }

    /** Trail for the baked sheet, which holds the last 60 texels (3.75 blocks). Cuts the ribbon there. */
    public static void trailSheet(Vector3f[] points, float[] dist, int width, SheetOut out) {
        float blocks = 60 / 16f;
        int n = 1;
        while (n < points.length && dist[0] - dist[n] < blocks) n++;
        Vector3f[] p = java.util.Arrays.copyOf(points, Math.min(n + 1, points.length));
        float[] d = java.util.Arrays.copyOf(dist, p.length);
        if (n < points.length) {
            float t = (d[n - 1] - (d[0] - blocks)) / Math.max(d[n - 1] - d[n], 1e-4f);
            p[n] = new Vector3f(p[n - 1]).lerp(p[n], t);
            d[n] = d[0] - blocks;
        }
        trail(p, d, width, (x, y, z, u, v) -> out.vertex(x, y, z, 1 - (d[0] - u / 16) / blocks, v / width));
    }

    private static Vector3f tangent(Vector3f[] p, int i) {
        return new Vector3f(p[Math.max(i - 1, 0)]).sub(p[Math.min(i + 1, p.length - 1)]);
    }

    private static Vector3f side(Vector3f at, Vector3f along, int width) {
        Vector3f s = along.cross(new Vector3f(at).negate(), new Vector3f());
        if (s.lengthSquared() < 1e-8f) return s.set(0, 0, 0);     // seen end on: nothing to draw
        return s.normalize().mul(width / 32f);
    }

    /**
     * The plane a slash lies in. Looking along {@code look}: lift tips the far edge up so a player
     * who swings level still sees the blade's face, roll slants the cut, mirror is the return swing.
     */
    public static Axes swing(Vector3f look, float liftDeg, float rollDeg, boolean mirror) {
        Vector3f f = new Vector3f(look).normalize();
        Vector3f side = f.cross(0, 1, 0, new Vector3f());
        if (side.lengthSquared() < 1e-4f) side.set(1, 0, 0);      // looking straight up or down
        side.normalize();
        Vector3f up = side.cross(f, new Vector3f());
        double lift = Math.toRadians(liftDeg), roll = Math.toRadians(rollDeg);
        Vector3f y = new Vector3f(f).mul((float) Math.cos(lift)).add(new Vector3f(up).mul((float) Math.sin(lift)));
        Vector3f face = side.cross(y, new Vector3f());
        Vector3f x = new Vector3f(side).mul((float) Math.cos(roll)).add(face.mul((float) Math.sin(roll)));
        return new Axes(mirror ? x.negate() : x, y);
    }
}
