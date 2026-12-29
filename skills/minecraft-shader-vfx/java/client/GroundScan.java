package com.example.examplemod.vfx;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Heights of the ground round a place, looked up once when a zone starts. For ZoneMeshes.ground and wallOnBlocks. */
public final class GroundScan implements ZoneMeshes.Ground {
    private static final int UP = 2, DOWN = 3;          // blocks above and below the origin that still count as its ground

    private final int radius;
    private final float[] tops;

    private GroundScan(int radius) {
        this.radius = radius;
        this.tops = new float[(2 * radius + 1) * (2 * radius + 1)];
    }

    /** radius in blocks, a little more than the effect. */
    public static GroundScan around(Level level, Vec3 origin, int radius) {
        GroundScan scan = new GroundScan(radius);
        int cx = (int) Math.floor(origin.x), cz = (int) Math.floor(origin.z);
        int i = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) scan.tops[i++] = (float) (top(level, cx + x, cz + z, origin.y) - origin.y);
        }
        return scan;
    }

    /** Height of the surface nearest to y in one column, or NaN. Starts at y, so a low ceiling does not hide the floor. */
    public static double top(Level level, int x, int z, double y) {
        int start = (int) Math.floor(y + 1.0E-3);
        double here = solid(level, x, start, z);
        if (Double.isNaN(here)) {
            for (int by = start - 1; by >= start - DOWN; by--) {
                double below = solid(level, x, by, z);
                if (!Double.isNaN(below)) return below;
            }
            return Double.NaN;
        }
        for (int by = start + 1; by <= start + UP; by++) {
            double above = solid(level, x, by, z);
            if (Double.isNaN(above)) return here;
            here = above;
        }
        return Double.NaN;                              // a wall
    }

    /** Top of the block at a place, NaN for air, grass and flowers. */
    private static double solid(Level level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return shape.isEmpty() ? Double.NaN : y + shape.max(Direction.Axis.Y);
    }

    @Override
    public float top(int blockX, int blockZ) {
        if (Math.abs(blockX) > radius || Math.abs(blockZ) > radius) return Float.NaN;
        return tops[(blockX + radius) * (2 * radius + 1) + blockZ + radius];
    }
}
