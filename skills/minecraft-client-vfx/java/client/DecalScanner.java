package com.example.examplemod.vfx;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fills a DecalPatches from the blocks under it. Same source on 1.20.1 and 1.21.1 (Mojang names). */
public final class DecalScanner {
    private DecalScanner() {
    }

    /** Looks from {@code up} blocks above the centre to {@code down} blocks below it. 2 and 3 suit most spells. */
    public static DecalPatches scan(Level level, Vec3 centre, int sizeT, int up, int down) {
        DecalPatches out = new DecalPatches(sizeT);
        float half = out.half();
        int minX = (int) Math.floor(centre.x - half), maxX = (int) Math.floor(centre.x + half);
        int minZ = (int) Math.floor(centre.z - half), maxZ = (int) Math.floor(centre.z + half);
        int topY = (int) Math.floor(centre.y) + up, bottomY = (int) Math.floor(centre.y) - down;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = topY; y >= bottomY; y--) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    // Collision shape skips grass and flowers. Snow looks taller than it collides.
                    VoxelShape shape = state.getBlock() instanceof SnowLayerBlock
                            ? state.getShape(level, pos) : state.getCollisionShape(level, pos);
                    if (shape.isEmpty()) continue;

                    boolean covered = false;
                    for (AABB box : shape.toAabbs()) {
                        float top = (float) (y + box.maxY - centre.y);
                        BlockPos lightPos = box.maxY >= 1.0 ? pos.above() : pos;
                        out.addTop((float) (x + box.minX - centre.x), (float) (z + box.minZ - centre.z),
                                   (float) (x + box.maxX - centre.x), (float) (z + box.maxZ - centre.z),
                                   top, LevelRenderer.getLightColor(level, lightPos));
                        covered |= box.minX <= 0 && box.minZ <= 0 && box.maxX >= 1 && box.maxZ >= 1;
                    }
                    if (covered) break;          // a fence or a lantern lets the ground below show too
                }
            }
        }
        return out;
    }
}
