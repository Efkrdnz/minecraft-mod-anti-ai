package com.example.examplemod.vfx;

import java.util.ArrayList;
import java.util.List;

/**
 * The top faces a ground decal lies on, cut to the decal's square. Build once when the effect
 * appears (and again about every 10 ticks if blocks can change). Do not scan blocks per frame.
 * World coordinates are kept relative to the decal centre, so floats stay exact far from 0,0.
 */
public final class DecalPatches {
    public record Patch(float x0, float z0, float x1, float z1, float y, int light) {
    }

    private final float half;
    private final List<Patch> patches = new ArrayList<>();

    /** @param sizeT decal size in texels; 48 is 3 blocks */
    public DecalPatches(int sizeT) {
        this.half = sizeT * QuadShapes.TEXEL / 2f;
    }

    public float half() {
        return half;
    }

    public List<Patch> patches() {
        return patches;
    }

    /** Highest surface at a point, relative to the centre. NaN outside the decal or over a hole. */
    public float heightAt(float dx, float dz) {
        float best = Float.NaN;
        for (Patch p : patches) {
            if (dx >= p.x0() && dx <= p.x1() && dz >= p.z0() && dz <= p.z1() && !(p.y() <= best)) best = p.y();
        }
        return best;
    }

    /** Adds one top face. Parts outside the decal are cut off. */
    public void addTop(float x0, float z0, float x1, float z1, float y, int light) {
        x0 = Math.max(x0, -half);
        z0 = Math.max(z0, -half);
        x1 = Math.min(x1, half);
        z1 = Math.min(z1, half);
        if (x1 - x0 > 1e-4f && z1 - z0 > 1e-4f) patches.add(new Patch(x0, z0, x1, z1, y, light));
    }

    /**
     * Straight-down projection: the picture is the same on every step, only the height differs.
     *
     * @param cx,cy,cz decal centre relative to the camera
     * @param lift     blocks above the surface; 1/64 is enough next to a polygon offset
     * @param vTop     top row of the frame in the PNG
     */
    public void emit(QuadSink out, QuadShapes.Sheet s, float cx, float cy, float cz, float lift,
                     float uLeft, float vTop, int quarterTurns) {
        for (Patch p : patches) {
            out.light(p.light());
            float y = cy + p.y() + lift;
            corner(out, s, p.x0(), p.z1(), cx, y, cz, uLeft, vTop, quarterTurns);
            corner(out, s, p.x1(), p.z1(), cx, y, cz, uLeft, vTop, quarterTurns);
            corner(out, s, p.x1(), p.z0(), cx, y, cz, uLeft, vTop, quarterTurns);
            corner(out, s, p.x0(), p.z0(), cx, y, cz, uLeft, vTop, quarterTurns);
        }
    }

    private void corner(QuadSink out, QuadShapes.Sheet s, float x, float z, float cx, float y, float cz,
                        float uLeft, float vTop, int turns) {
        float a = x, b = z;
        for (int i = 0; i < (turns & 3); i++) {
            float t = a;
            a = b;
            b = -t;
        }
        out.vertex(cx + x, y, cz + z,
                (uLeft + (a + half) * QuadShapes.DENSITY) / s.width(),
                (vTop + (b + half) * QuadShapes.DENSITY) / s.height());
    }
}
