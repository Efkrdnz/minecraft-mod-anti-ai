package com.example.examplemod.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Heights of the ground round a place, looked up once. For cracks, rings and floors that lie on uneven blocks. */
final class AbilityGround {
    private static final int UP = 2, DOWN = 3;                           // blocks above and below that still count as its ground

    final int x, z, radius;
    private final float[] tops;

    AbilityGround(Level level, Vec3 origin, int radius) {
        this.radius = radius;
        x = (int) Math.floor(origin.x);
        z = (int) Math.floor(origin.z);
        tops = new float[(2 * radius + 1) * (2 * radius + 1)];
        for (int i = 0; i < tops.length; i++) tops[i] = (float) top(level, x - radius + i / (2 * radius + 1), z - radius + i % (2 * radius + 1), origin.y);
    }

    /** Height of the surface in a block column, NaN = draw nothing there. */
    float top(int blockX, int blockZ) {
        int i = blockX - x + radius, j = blockZ - z + radius, n = 2 * radius + 1;
        return i < 0 || j < 0 || i >= n || j >= n ? Float.NaN : tops[i * n + j];
    }

    /** The surface nearest to y in one column, or NaN. Starts at y, so a low ceiling does not hide the floor. */
    static double top(Level level, int x, int z, double y) {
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
        return Double.NaN;                                               // a wall
    }

    private static double solid(Level level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return shape.isEmpty() ? Double.NaN : y + shape.max(Direction.Axis.Y);
    }
}
