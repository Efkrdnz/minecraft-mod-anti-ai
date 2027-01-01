package com.example.examplemod.boss;

/**
 * The area of one attack. The server asks it who is hit, the client asks it which pixels to paint: one formula for both, on the same grid of
 * 16 texels per block. So what is marked is what gets hit. No Minecraft class in here.
 */
public final class BossZone {
    public static final int CIRCLE = 0, ARC = 1, LINE = 2;

    public final int shape;
    public final double x, y, z;                // middle of a circle or arc, start of a line; y is the ground
    public final double size, inner;            // radius or length; inner: nothing nearer than this
    public final double degrees, width;         // whole angle of an arc; whole width of a line
    public final double dirX, dirZ;             // which way an arc or a line points, length 1
    public final double up, down;               // how far above and below y it reaches

    public BossZone(int shape, double x, double y, double z, double size, double inner, double degrees, double width, double dirX, double dirZ, double up, double down) {
        this.shape = shape;
        this.x = x;
        this.y = y;
        this.z = z;
        this.size = size;
        this.inner = inner;
        this.degrees = degrees;
        this.width = width;
        double l = Math.sqrt(dirX * dirX + dirZ * dirZ);
        this.dirX = l < 1e-6 ? 0 : dirX / l;
        this.dirZ = l < 1e-6 ? 1 : dirZ / l;
        this.up = up;
        this.down = down;
    }

    /** Middle of the texel a place lies in. */
    public static double snap(double v) {
        return (Math.floor(v * 16) + 0.5) / 16;
    }

    /** Is somebody hit whose feet stand here? Only the middle of the feet counts, on the texel the client painted. */
    public boolean hits(double px, double py, double pz) {
        return py >= y - down - 0.01 && py <= y + up + 0.01 && edge(snap(px), snap(pz)) >= 0;
    }

    /** Blocks to the nearest border: 0 on it, more inside, negative outside. */
    public double edge(double px, double pz) {
        double dx = px - x, dz = pz - z;
        if (shape == LINE) {
            double along = dx * dirX + dz * dirZ, across = Math.abs(dx * dirZ - dz * dirX);
            return Math.min(Math.min(along - inner, size - along), width / 2 - across);
        }
        double r = Math.sqrt(dx * dx + dz * dz), e = size - r;
        if (inner > 0) e = Math.min(e, r - inner);
        if (shape == ARC && degrees < 360) {
            double half = Math.toRadians(degrees / 2), a = Math.acos(Math.max(-1, Math.min(1, r < 1e-6 ? 1 : (dx * dirX + dz * dirZ) / r)));
            double side = half - a;
            e = Math.min(e, Math.abs(side) >= Math.PI / 2 ? Math.signum(side) * r : r * Math.sin(side));
        }
        return e;
    }

    /** 0 where the attack starts, 1 at its far end. */
    public double way(double px, double pz) {
        double dx = px - x, dz = pz - z, d = shape == LINE ? dx * dirX + dz * dirZ : Math.sqrt(dx * dx + dz * dz);
        return Math.max(0, Math.min(1, (d - inner) / Math.max(1e-6, size - inner)));
    }

    /** Corners in whole blocks: least x, least z, greatest x, greatest z. */
    public int[] bounds() {
        double x0 = x - size, z0 = z - size, x1 = x + size, z1 = z + size;
        if (shape == LINE) {
            double ex = x + dirX * size, ez = z + dirZ * size, wx = Math.abs(dirZ) * width / 2, wz = Math.abs(dirX) * width / 2;
            x0 = Math.min(x, ex) - wx;
            x1 = Math.max(x, ex) + wx;
            z0 = Math.min(z, ez) - wz;
            z1 = Math.max(z, ez) + wz;
        }
        return new int[]{(int) Math.floor(x0), (int) Math.floor(z0), (int) Math.floor(x1), (int) Math.floor(z1)};
    }
}
