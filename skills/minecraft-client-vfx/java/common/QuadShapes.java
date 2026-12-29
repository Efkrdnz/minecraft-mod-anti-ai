package com.example.examplemod.vfx;

import java.util.List;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Effect shapes built from textured quads. Needs JOML only, so it is the same file on
 * Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1.
 *
 * Rules kept by every method:
 *  - Positions are relative to the camera. The camera is the origin.
 *  - Corner order is bottom-left, bottom-right, top-right, top-left, seen from the front.
 *  - UVs are measured from the geometry at 16 texels per block. A thinner piece shows fewer
 *    texels. It never shows squashed ones.
 */
public final class QuadShapes {
    /** Texels per block. The same as a vanilla block texture. */
    public static final float DENSITY = 16f;
    public static final float TEXEL = 1f / DENSITY;

    private QuadShapes() {
    }

    /** Size of the whole PNG in texels. */
    public record Sheet(int width, int height) {
    }

    /** One point of a trail. {@code dist} is the distance travelled when the point was made. */
    public record TrailPoint(Vector3f pos, float dist) {
    }

    // ---------------------------------------------------------------- base quads

    /**
     * A flat rectangle. {@code x} and {@code y} are unit vectors, front = x cross y.
     * (uLeft, vTop) is the texel in the top-left corner. Sizes are in texels.
     */
    public static void rect(QuadSink out, Sheet s, Vector3fc bottomCentre, Vector3fc x, Vector3fc y,
                            float widthT, float heightT, float uLeft, float vTop) {
        float hw = widthT * TEXEL / 2f, h = heightT * TEXEL;
        float u0 = uLeft / s.width(), u1 = (uLeft + widthT) / s.width();
        float v0 = vTop / s.height(), v1 = (vTop + heightT) / s.height();
        corner(out, bottomCentre, x, -hw, y, 0, u0, v1);
        corner(out, bottomCentre, x, hw, y, 0, u1, v1);
        corner(out, bottomCentre, x, hw, y, h, u1, v0);
        corner(out, bottomCentre, x, -hw, y, h, u0, v0);
    }

    private static void corner(QuadSink out, Vector3fc o, Vector3fc x, float dx, Vector3fc y, float dy,
                               float u, float v) {
        out.vertex(o.x() + x.x() * dx + y.x() * dy,
                   o.y() + x.y() * dx + y.y() * dy,
                   o.z() + x.z() * dx + y.z() * dy, u, v);
    }

    /**
     * Any flat four-corner shape with UVs measured from {@code anchor}: moving one block along
     * {@code x} is 16 texels in u, one block along {@code y} is 16 texels up in v.
     * Use this for tapered or bent pieces. Stretching 0..1 over them bends the pixels along
     * the diagonal, because the game draws each quad as two triangles.
     */
    public static void measured(QuadSink out, Sheet s, Vector3fc anchor, Vector3fc x, Vector3fc y,
                                float uAnchor, float vAnchor, Vector3fc... corners) {
        if (corners.length != 4) throw new IllegalArgumentException("a quad has 4 corners");
        for (Vector3fc c : corners) {
            float dx = c.x() - anchor.x(), dy = c.y() - anchor.y(), dz = c.z() - anchor.z();
            float across = (dx * x.x() + dy * x.y() + dz * x.z()) * DENSITY;
            float along = (dx * y.x() + dy * y.y() + dz * y.z()) * DENSITY;
            out.vertex(c.x(), c.y(), c.z(), (uAnchor + across) / s.width(), (vAnchor - along) / s.height());
        }
    }

    // ---------------------------------------------------------------- billboards

    /**
     * Turns to the camera on every axis. {@code quarterTurns} rolls it by 90 degree steps, so
     * the pixels stay on a grid.
     */
    public static void billboard(QuadSink out, Sheet s, Vector3fc centre, Vector3fc camRight, Vector3fc camUp,
                                 int quarterTurns, float widthT, float heightT, float uLeft, float vTop) {
        Vector3f x = new Vector3f(camRight), y = new Vector3f(camUp);
        for (int i = 0; i < (quarterTurns & 3); i++) {
            Vector3f oldX = new Vector3f(x);
            x.set(y);
            y.set(oldX).negate();
        }
        Vector3f bottom = new Vector3f(y).mul(-heightT * TEXEL / 2f).add(centre);
        rect(out, s, bottom, x, y, widthT, heightT, uLeft, vTop);
    }

    /**
     * Turns around one axis only: light pillars, tall flames, speed lines (axis = velocity).
     * Returns false when the camera looks straight down the axis. Draw an end sprite then.
     */
    public static boolean axisBillboard(QuadSink out, Sheet s, Vector3fc bottom, Vector3fc axis,
                                        float widthT, float heightT, float uLeft, float vTop) {
        Vector3f middle = new Vector3f(axis).mul(heightT * TEXEL / 2f).add(bottom);
        Vector3f side = sideOf(middle, axis);
        if (side == null) return false;
        rect(out, s, bottom, side, axis, widthT, heightT, uLeft, vTop);
        return true;
    }

    /** Screen-right for something at {@code pos} pointing along {@code axis}. Null when end-on. */
    public static Vector3f sideOf(Vector3fc pos, Vector3fc axis) {
        Vector3f side = new Vector3f(pos).cross(axis);
        // sin of the view angle under about 3 degrees: the quad would be a sliver that spins
        if (side.lengthSquared() < 0.0027f * pos.lengthSquared() || side.lengthSquared() < 1e-10f) return null;
        return side.normalize();
    }

    /**
     * Two upright planes that do not follow the camera. The planes use different art
     * (uLeftA, uLeftB) and {@code splay} is not 90, so the cross is not a perfect X.
     * Needs a render type without culling.
     */
    public static void crossed(QuadSink out, Sheet s, Vector3fc bottom, float yaw, float splay,
                               float widthT, float heightT, float uLeftA, float uLeftB, float vTop) {
        Vector3f up = new Vector3f(0, 1, 0);
        for (int i = 0; i < 2; i++) {
            float a = yaw + i * splay;
            Vector3f x = new Vector3f((float) Math.cos(a), 0, (float) Math.sin(a));
            rect(out, s, bottom, x, up, widthT, heightT, i == 0 ? uLeftA : uLeftB, vTop);
        }
    }

    // ---------------------------------------------------------------- beams and bolts

    /**
     * One camera-facing strip from a to b. The texture must tile in v and own the full height
     * of the PNG. Frames sit side by side in u. {@code scrollT}: whole texels toward b.
     */
    public static boolean beam(QuadSink out, Sheet s, Vector3fc a, Vector3fc b, float widthT,
                               float uLeft, float scrollT) {
        Vector3f dir = new Vector3f(b).sub(a);
        float length = dir.length();
        if (length < 1e-4f) return false;
        dir.div(length);
        Vector3f side = sideOf(nearestToCamera(a, b), dir);
        if (side == null) return false;
        rect(out, s, a, side, dir, widthT, length * DENSITY, uLeft, scrollT - length * DENSITY);
        return true;
    }

    /**
     * A beam cut into pieces of 5 to 11 texels. Each piece is a little wider, thinner or moved
     * sideways by whole texels, from {@code seed}. Change the seed every 2 or 3 ticks.
     * {@code uCentre} is the middle of the strip in the PNG; thin pieces crop its edges.
     */
    public static void brokenBeam(QuadSink out, Sheet s, Vector3fc a, Vector3fc b, int widthT,
                                  float uCentre, float scrollT, long seed) {
        Vector3f dir = new Vector3f(b).sub(a);
        float total = dir.length() * DENSITY;
        if (total < 1f) return;
        dir.normalize();
        Vector3f side = sideOf(nearestToCamera(a, b), dir);
        if (side == null) return;
        float at = 0;
        for (int i = 0; at < total; i++) {
            float len = Math.min(5 + pick(seed, i, 7), total - at);
            int w = Math.max(2, widthT + (pick(seed, i + 101, 4) - 2) * 2);   // -4, -2, 0 or +2
            int shift = pick(seed, i + 211, 3) - 1;                          // -1, 0 or +1
            Vector3f from = new Vector3f(dir).mul(at * TEXEL).add(a).add(new Vector3f(side).mul(shift * TEXEL));
            rect(out, s, from, side, dir, w, len, uCentre - w / 2f, scrollT - at - len);
            at += len;
        }
    }

    /**
     * A jagged bolt. Joints are uneven along the line and pushed sideways, most in the middle.
     * New seed = new shape: change it every 2 ticks and stop after 4 to 6.
     */
    public static Vector3f[] boltNodes(Vector3fc a, Vector3fc b, int joints, float reach, long seed) {
        Vector3f dir = new Vector3f(b).sub(a);
        Vector3f p = Math.abs(dir.y) > 0.9f * dir.length() ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
        Vector3f n1 = new Vector3f(dir).cross(p).normalize();
        Vector3f n2 = new Vector3f(dir).cross(n1).normalize();
        Vector3f[] nodes = new Vector3f[joints + 2];
        nodes[0] = new Vector3f(a);
        nodes[joints + 1] = new Vector3f(b);
        for (int i = 1; i <= joints; i++) {
            float t = (i + (unit(seed, i) - 0.5f) * 0.7f) / (joints + 1);
            float pull = reach * Math.min(1f, 4f * t * (1f - t) + 0.25f);
            nodes[i] = new Vector3f(dir).mul(t).add(a)
                    .add(new Vector3f(n1).mul((unit(seed, i + 31) * 2 - 1) * pull))
                    .add(new Vector3f(n2).mul((unit(seed, i + 67) * 2 - 1) * pull));
        }
        return nodes;
    }

    /** Draws the nodes as short beams. Each piece runs on by half its width to close the joints. */
    public static void bolt(QuadSink out, Sheet s, Vector3f[] nodes, int widthT, float uLeft, float scrollT) {
        for (int i = 0; i + 1 < nodes.length; i++) {
            Vector3f dir = new Vector3f(nodes[i + 1]).sub(nodes[i]);
            if (dir.lengthSquared() < 1e-6f) continue;
            dir.normalize(widthT * TEXEL / 2f);
            beam(out, s, new Vector3f(nodes[i]).sub(dir), new Vector3f(nodes[i + 1]).add(dir),
                 widthT, uLeft, scrollT + i * 5);
        }
    }

    // ---------------------------------------------------------------- trails

    /**
     * Camera-facing ribbon through old positions, newest first. The texture tiles in v and is
     * pinned to the distance travelled, so it stays where it was painted in the world and does
     * not slide along with the head. {@code widthsT[i]} is the width at point i.
     */
    public static void ribbon(QuadSink out, Sheet s, List<TrailPoint> points, float[] widthsT, float uCentre) {
        int n = points.size();
        if (n < 2) return;
        Vector3f[] dirs = new Vector3f[n - 1], sides = new Vector3f[n - 1];
        for (int i = 0; i < n - 1; i++) {
            Vector3f p = points.get(i).pos(), q = points.get(i + 1).pos();
            Vector3f d = new Vector3f(p).sub(q);
            if (d.lengthSquared() < 1e-8f) continue;
            dirs[i] = d.normalize();
            sides[i] = sideOf(new Vector3f(p).add(q).mul(0.5f), d);
        }
        for (int i = 0; i < n - 1; i++) {
            if (dirs[i] == null || sides[i] == null) continue;
            TrailPoint head = points.get(i), tail = points.get(i + 1);
            Vector3f hOff = miter(sides[i], i > 0 ? sides[i - 1] : null).mul(widthsT[i] * TEXEL / 2f);
            Vector3f tOff = miter(sides[i], i + 2 < n ? sides[i + 1] : null).mul(widthsT[i + 1] * TEXEL / 2f);
            measured(out, s, tail.pos(), sides[i], dirs[i], uCentre, -tail.dist() * DENSITY,
                    new Vector3f(tail.pos()).sub(tOff), new Vector3f(tail.pos()).add(tOff),
                    new Vector3f(head.pos()).add(hOff), new Vector3f(head.pos()).sub(hOff));
        }
    }

    private static Vector3f miter(Vector3f side, Vector3f neighbour) {
        if (neighbour == null || side.dot(neighbour) < 0.2f) return new Vector3f(side);   // sharp bend: leave it cut
        Vector3f m = new Vector3f(side).add(neighbour).normalize();
        return m.div(Math.max(0.6f, m.dot(side)));
    }

    /**
     * Weapon trail between the two ends of a blade, newest pair first. UVs are measured from
     * the tip, so the bright edge drawn at u = uTip follows the tip and the inner side is cropped.
     */
    public static void bladeTrail(QuadSink out, Sheet s, List<Vector3f> hilts, List<Vector3f> tips, float uTip) {
        float travelled = 0;
        for (int i = 0; i + 1 < tips.size(); i++) {
            Vector3f t0 = tips.get(i), t1 = tips.get(i + 1), h0 = hilts.get(i), h1 = hilts.get(i + 1);
            Vector3f y = new Vector3f(t0).sub(t1);
            float step = y.length();
            if (step < 1e-4f) continue;
            y.div(step);
            Vector3f inward = new Vector3f(h1).sub(t1);
            Vector3f x = inward.sub(new Vector3f(y).mul(inward.dot(y))).normalize().negate();
            measured(out, s, t0, x, y, uTip, travelled * DENSITY, h1, t1, t0, h0);
            travelled += step;
        }
    }

    // ---------------------------------------------------------------- flat shapes, rings, arcs

    /** Lies on the ground and faces up. The top of the picture points north after 0 turns. */
    public static void flat(QuadSink out, Sheet s, Vector3fc centre, int quarterTurns,
                            float widthT, float heightT, float uLeft, float vTop) {
        billboard(out, s, centre, new Vector3f(1, 0, 0), new Vector3f(0, 0, -1), quarterTurns,
                  widthT, heightT, uLeft, vTop);
    }

    /**
     * Points along an arc that carry one stamp each. {@code right} and {@code up} span the
     * plane; for a ground ring use east and north. Neighbouring stamps go missing together,
     * so the ring breaks into 2 to 4 uneven parts and not into a dotted line.
     * The top row of the art is the outer edge and always shows. A low stamp loses its inner rows.
     *
     * @param sweep    radians; 2 PI for a ring
     * @param keep     0..1, share of the stamps that stay
     * @param heights  stamp height in texels at t = 0..1 along the arc
     * @param ground   null, or the surface height under each stamp, so a ring climbs steps
     */
    public static void stampArc(QuadSink out, Sheet s, Vector3fc centre, Vector3fc right, Vector3fc up,
                                float radius, float start, float sweep, int stampT, Profile heights,
                                float keep, int variants, float uLeft, float vTop, Ground ground, long seed) {
        int count = Math.max(1, Math.round(Math.abs(sweep) * radius * DENSITY / stampT));
        for (int i = 0; i < count; i++) {
            if (unit(seed, i / 3 + 400) > keep) continue;
            float t = (i + 0.5f) / count;
            int h = Math.round(heights.at(t));
            if (h < 1) continue;
            float a = start + sweep * t;
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            Vector3f outward = new Vector3f(right).mul(cos).add(new Vector3f(up).mul(sin));
            Vector3f along = new Vector3f(right).mul(sin).add(new Vector3f(up).mul(-cos));
            float r = radius + (pick(seed, i + 500, 3) - 1) * TEXEL - h * TEXEL;   // outer edge stays put, +-1 texel
            Vector3f foot = new Vector3f(outward).mul(r).add(centre);
            if (ground != null) {
                float y = ground.at(foot.x - centre.x(), foot.z - centre.z());
                if (Float.isNaN(y)) continue;                                  // a hole: no stamp in the air
                foot.y += y;
            }
            rect(out, s, foot, along, outward, stampT + 1, h, uLeft + pick(seed, i + 600, variants) * (stampT + 1), vTop);
        }
    }

    /** A value along 0..1. */
    public interface Profile {
        float at(float t);
    }

    /** Surface height relative to the effect centre, or NaN where there is none. */
    public interface Ground {
        float at(float dx, float dz);
    }

    /** Thin start, full width at {@code peak}, fast end. A peak of 0.5 looks computed: use 0.6 to 0.75. */
    public static Profile slashProfile(float maxT, float peak) {
        return t -> t < peak ? maxT * (0.15f + 0.85f * t / peak) : maxT * (1f - (t - peak) / (1f - peak));
    }

    // ---------------------------------------------------------------- shell

    /**
     * A faceted dome: an upright wall and one leaning tier. Some panels are missing.
     * Front faces look outward. Pass {@code inside = true} to emit the far side for a second,
     * dimmer draw. Panels differ by the art column {@code pick(...)} chooses.
     */
    public static void shell(QuadSink out, Sheet s, Vector3fc foot, float radius, float wallT, float topT,
                             int sides, float yaw, float missing, int panelT, int variants, boolean inside, long seed) {
        float lean = radius * 0.55f;
        for (int tier = 0; tier < 2; tier++) {
            float r0 = radius, r1 = tier == 0 ? radius : lean;
            float y0 = tier == 0 ? 0 : wallT * TEXEL, y1 = tier == 0 ? wallT * TEXEL : (wallT + topT) * TEXEL;
            for (int i = 0; i < sides; i++) {
                if (unit(seed, tier * 50 + i) < missing) continue;
                Vector3f a0 = rim(foot, r0, y0, yaw, i, sides), b0 = rim(foot, r0, y0, yaw, i + 1, sides);
                Vector3f a1 = rim(foot, r1, y1, yaw, i, sides), b1 = rim(foot, r1, y1, yaw, i + 1, sides);
                // seen from outside, i + 1 is on the left
                Vector3f left = inside ? a0 : b0, rightP = inside ? b0 : a0;
                Vector3f leftTop = inside ? a1 : b1, rightTop = inside ? b1 : a1;
                Vector3f x = new Vector3f(rightP).sub(left).normalize();
                Vector3f mid = new Vector3f(left).add(rightP).mul(0.5f);
                Vector3f y = new Vector3f(leftTop).add(rightTop).mul(0.5f).sub(mid).normalize();
                float uMid = (pick(seed, tier * 50 + i + 900, variants) + 0.5f) * panelT;
                measured(out, s, mid, x, y, uMid, s.height(), left, rightP, rightTop, leftTop);
            }
        }
    }

    private static Vector3f rim(Vector3fc foot, float r, float y, float yaw, int i, int sides) {
        float a = yaw + (float) (Math.PI * 2 * i / sides);
        return new Vector3f((float) Math.cos(a) * r, y, (float) Math.sin(a) * r).add(foot);
    }

    // ---------------------------------------------------------------- helpers

    /** The point of a..b closest to the camera. Keeps a long beam from twisting as you pass it. */
    static Vector3f nearestToCamera(Vector3fc a, Vector3fc b) {
        Vector3f d = new Vector3f(b).sub(a);
        float t = -(a.x() * d.x + a.y() * d.y + a.z() * d.z) / Math.max(1e-6f, d.lengthSquared());
        return d.mul(Math.max(0f, Math.min(1f, t))).add(a);
    }

    /** Same numbers on every client for the same seed, without a shared Random. */
    public static float unit(long seed, int index) {
        long z = seed + index * 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return ((z ^ (z >>> 31)) >>> 40) / (float) (1 << 24);
    }

    /** Whole number from 0 to bound - 1. */
    public static int pick(long seed, int index, int bound) {
        return Math.min(bound - 1, (int) (unit(seed, index) * bound));
    }
}
