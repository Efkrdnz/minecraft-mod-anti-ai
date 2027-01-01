package com.example.examplemod.ability;

/** The upper half of a cube, blown up to a sphere: texels of nearly the same size everywhere and no pole. After ZoneMeshes of minecraft-shader-vfx. */
final class DomainMesh {
    private static final int PATCHES = 10;                               // along one edge of the cube

    private DomainMesh() {
    }

    /** How far one patch has broken out: 0 = whole, 1 to 5 = cracks, up to 15 = it sinks and comes apart, above = gone. */
    interface Step {
        double of(double height, int place);
    }

    static int texels(double radius) {
        return (int) Math.round(radius * Math.PI / 2 * 16 / 2) * 2;
    }

    /** One face. 0 to 3 are the sides, 4 is the lid. turn: degrees, so that +z of the drawing lies where the caster looked. */
    static void face(AbilityDraw.Sink out, int face, double ox, double oy, double oz, double radius, double turn, int seed, boolean whole, Step step) {
        int half = PATCHES / 2, size = texels(radius);
        double cos = Math.cos(Math.toRadians(turn)), sin = Math.sin(Math.toRadians(turn));
        for (int i = 0; i < PATCHES; i++) for (int j = 0; j < (face == 4 ? PATCHES : half); j++) {
            double a0 = -1 + 2.0 * i / PATCHES, a1 = -1 + 2.0 * (i + 1) / PATCHES;
            double b0 = face == 4 ? -1 + 2.0 * j / PATCHES : (double) j / half, b1 = face == 4 ? -1 + 2.0 * (j + 1) / PATCHES : (double) (j + 1) / half;
            double[][] corners = {{a0, b0}, {a1, b0}, {a1, b1}, {a0, b1}};
            double[] gone = new double[4];
            if (whole) {                                                 // pictures know no holes: a patch is there or not
                if (step.of(way(face, (a0 + a1) / 2, (b0 + b1) / 2)[1], face * 100 + i * 10 + j) > 10) continue;
            } else {                                                     // each corner has its own time, so no edge of a patch shows
                double least = 99;
                for (int k = 0; k < 4; k++) {
                    double[] d = way(face, corners[k][0], corners[k][1]);
                    least = Math.min(least, gone[k] = step.of(d[1], key(d)));
                }
                if (least > 15) continue;
            }
            for (int k = 0; k < 4; k++) {
                double[] c = corners[k], d = way(face, c[0], c[1]);
                double fallen = gone[k] > 5 ? 0.02 * (gone[k] - 5) * (gone[k] - 5) : 0;
                boolean foot = face != 4 && c[1] <= 0;                   // exact there, so that no gap opens to the floor
                int key = key(d);
                double r = foot ? radius : radius * (1 + 0.025 * (2 * random(key, seed) - 1));       // dented, not a perfect ball
                double x = d[0] * r, y = foot ? -1.2 : d[1] * r, z = d[2] * r;
                double u = (c[0] + 1) / 2 * size, v = face == 4 ? (c[1] + 1) / 2 * size : foot ? -19 : c[1] * size / 2;
                out.vertex(ox + x * cos - z * sin, oy + y - fallen, oz + x * sin + z * cos, u, v, 0, 0, 0, (int) Math.round(Math.max(0, Math.min(15, gone[k])) * 16));
            }
        }
    }

    /** The same number for the same corner, from whichever face it is reached. */
    private static int key(double[] d) {
        return (int) Math.round(d[0] * 500) * 73856093 ^ (int) Math.round(d[1] * 500) * 19349663 ^ (int) Math.round(d[2] * 500) * 83492791;
    }

    private static double[] way(int face, double a, double b) {
        double x = Math.tan(a * Math.PI / 4), y = Math.tan(b * Math.PI / 4), dx = x, dy = 1, dz = y;
        if (face != 4) {
            double yaw = face * Math.PI / 2;
            dx = Math.cos(yaw) - x * Math.sin(yaw);
            dz = Math.sin(yaw) + x * Math.cos(yaw);
            dy = y;
        }
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return new double[]{dx / l, dy / l, dz / l};
    }

    static double random(int n, int seed) {
        int h = n * 0x9E3779B1 + seed * 0x85EBCA6B;
        h ^= h >>> 16;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        h *= 0xC2B2AE35;
        h ^= h >>> 16;
        return (h >>> 8) / 16777216.0;
    }
}
