package com.example.examplemod.vfx;

import java.util.HashMap;
import java.util.Map;

/**
 * The same effects without a custom shader: the mesh stays, a baked sheet from textures/fallback/ replaces the
 * GLSL. This is what players with a shader pack see. Plain Java, no Minecraft classes.
 *
 * Mesh uv is in blocks and a cell has 16 texels per block too, so nothing is stretched.
 * Build meshes with seed 0 for ward_plate, aura_flame and summon_curtain: their cells were baked with it.
 */
public final class ZoneSheets {
    private ZoneSheets() {}

    @FunctionalInterface
    public interface Out {
        void vertex(float x, float y, float z, float u, float v);
    }

    /** Row of the sheet from the first two data bytes of a quad. */
    @FunctionalInterface
    public interface Row {
        int of(int r, int g);
    }

    /** cell size in texels; bottom: v 0 is the lower edge of the cell, else its middle. */
    public record Sheet(int cols, int rows, int cellW, int cellH, boolean bottom, Row row) {}

    /** File name without .png -> layout. */
    public static final Map<String, Sheet> SHEETS = new HashMap<>();
    static {
        Row first = (r, g) -> 0;
        SHEETS.put("ward_plate", new Sheet(1, 11, 32, 32, false, (r, g) -> (g - 16) / 7));
        SHEETS.put("aura_flame", new Sheet(6, 6, 32, 48, true, (r, g) -> (g - 40) / 31));
        SHEETS.put("summon_curtain", new Sheet(5, 5, 32, 64, true, (r, g) -> (g - 60) / 37));
        SHEETS.put("void_rift", new Sheet(8, 1, 32, 56, false, first));
        SHEETS.put("void_pool", new Sheet(8, 1, 64, 64, false, first));
        SHEETS.put("ground_sigil", new Sheet(8, 1, 64, 64, false, first));
        SHEETS.put("zone_wall", new Sheet(4, 4, 16, 16, true, (r, g) -> g & 3));
        SHEETS.put("charge_core", new Sheet(4, 4, 48, 48, false, (r, g) -> r));
        SHEETS.put("domain_floor_r12", new Sheet(1, 1, 384, 384, false, first));
        for (int radius = 3; radius <= 5; radius++) {
            int n = 2 * radius * 16 + 16;
            SHEETS.put("zone_rim_r" + radius, new Sheet(2, 1, n, n, false, first));
        }
    }

    /** zone_rim_rN shows the patch of seed 0. This turns and mirrors it into the patch of any seed. */
    public static ZoneMeshes.Sink rim(Out out, String file, int col, int seed) {
        ZoneMeshes.Sink cells = cells(out, file, col);
        int k = seed & 7;
        boolean mirror = (k & 1) == 1;
        int turns = (mirror ? 3 - k & 7 : k) / 2;
        return (x, y, z, u, v, r, g, b, a) -> {
            float p = mirror ? -u : u, q = v;
            for (int i = 0; i < turns; i++) {            // a quarter turn back
                float t = p;
                p = q;
                q = -t;
            }
            cells.vertex(x, y, z, p, q, r, g, b, a);
        };
    }

    /** Writes one mesh with column `col` of a sheet. */
    public static ZoneMeshes.Sink cells(Out out, String file, int col) {
        Sheet s = SHEETS.get(file);
        int c = Math.floorMod(col, s.cols);
        return (x, y, z, u, v, r, g, b, a) -> {
            float cu = 0.5f + u * 16f / s.cellW;
            float cv = 1f - (s.bottom ? 0f : 0.5f) - v * 16f / s.cellH;      // picture rows run downwards
            int line = Math.max(0, Math.min(s.rows - 1, s.row.of(r, g)));
            out.vertex(x, y, z, (c + cu) / s.cols, (line + cv) / s.rows);
        };
    }

    /**
     * A shell needs two pictures: NAME_side_rN.png goes once around, NAME_top_rN.png is the lid. Call it twice.
     * Patches whose event step is above maxStep are left out, which is how the shell closes and breaks here.
     */
    public static ZoneMeshes.Sink shell(Out out, float radius, boolean lid, int maxStep) {
        float q = (float) (Math.PI / 4) * radius;
        return (x, y, z, u, v, r, g, b, a) -> {
            boolean top = u > 200f;
            if (top != lid || a > maxStep) return;
            if (top) out.vertex(x, y, z, (u - 256f + q) / (2 * q), 1f - (v + q) / (2 * q));
            else out.vertex(x, y, z, (u + q) / (8 * q), 1f - Math.max(v, 0f) / q);
        };
    }

    // ------------------------------------------------------------------ which column, from the same numbers
    private static final int[] AURA_ORDER = { 0, 2, 1, 4, 3, 5 }, IDLE_ORDER = { 4, 6, 5, 7, 5, 4, 7, 6 };

    public static int auraColumn(int age) { return AURA_ORDER[Math.floorMod(age / 3, 6)]; }

    /** void_rift and void_pool: open 0..15 while opening or closing, then a slow idle. -1 = draw nothing. */
    public static int voidColumn(int open, int age) {
        return open <= 0 ? -1 : open < 15 ? Math.min(3, open / 4) : IDLE_ORDER[Math.floorMod(age / 7, 8)];
    }

    /** ground_sigil: drawn and erased 0..255 as in the shader. */
    public static int sigilColumn(int drawn, int erased) {
        if (erased > 0) return erased > 220 ? -1 : 5 + Math.min(2, erased / 75);
        return drawn < 40 ? -1 : drawn >= 255 ? 4 : Math.min(3, (drawn - 40) / 54);
    }

    /** summon_curtain: ticks since the strips began to rise and to tear. -1 = nothing yet or gone. */
    public static int curtainColumn(int risen, int torn) {
        if (torn > 0) return torn < 4 ? 3 : torn < 8 ? 4 : -1;
        return risen <= 0 ? -1 : risen < 4 ? 0 : risen < 7 ? 1 : 2;
    }

    /** zone_rim_rN: the second picture has the floor hatched. */
    public static int rimColumn(int warning, int age) { return warning > 5 && (age / 4 & 1) == 0 ? 1 : 0; }

    /** domain_floor without the shader spreads block by block. Wrap the ground lookup with this. */
    public static ZoneMeshes.Ground spreading(ZoneMeshes.Ground ground, float radius, int spread, int seed) {
        return (bx, bz) -> {
            float len = (float) Math.sqrt((bx + 0.5f) * (bx + 0.5f) + (bz + 0.5f) * (bz + 0.5f));
            float lead = 0.75f + 0.5f * ZoneMeshes.rand(bx * 92821 + bz, seed);
            if (len > radius * 1.5f * lead * spread / 255f && spread < 255 || len > radius + 0.7f) return Float.NaN;
            return ground == null ? 0f : ground.top(bx, bz);
        };
    }
}
