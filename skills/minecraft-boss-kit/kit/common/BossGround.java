package com.example.examplemod.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Where the floor is. Both sides: the client paints on it, the server puts marks and walls on it. */
final class BossGround {
    private BossGround() {
    }

    /** Height of the floor nearest to y in one column, NaN when there is none between y - down and y + up. A low ceiling does not hide it. */
    static double top(Level level, int x, int z, double y, int up, int down) {
        int start = (int) Math.floor(y + 1e-3);
        double here = solid(level, x, start, z);
        if (Double.isNaN(here)) {
            for (int by = start - 1; by >= start - down - 1; by--) {
                double below = solid(level, x, by, z);
                if (!Double.isNaN(below)) return below >= y - down - 1e-3 ? below : Double.NaN;
            }
            return Double.NaN;
        }
        for (int by = start + 1; by <= start + up + 1; by++) {
            double above = solid(level, x, by, z);
            if (Double.isNaN(above)) return here <= y + up + 1e-3 ? here : Double.NaN;
            here = above;
        }
        return Double.NaN;
    }

    /** The floor under a place, or y itself. */
    static double under(Level level, double x, double y, double z, int down) {
        double t = top(level, (int) Math.floor(x), (int) Math.floor(z), y, 1, down);
        return Double.isNaN(t) ? y : t;
    }

    private static double solid(Level level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return shape.isEmpty() ? Double.NaN : y + shape.max(Direction.Axis.Y);
    }
}
