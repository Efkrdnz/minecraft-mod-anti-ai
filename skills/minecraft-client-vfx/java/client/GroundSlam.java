package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Two effects under one key: a crack that follows the ground, and a broken ring of dust stamps above it.
 * Send the point of contact as the position. Every player sees the same cracks, because the seed is sent too.
 */
final class GroundSlam {
    private static final int SIZE = 64;                                // decal texels, 4 blocks
    private static final int[] RING_RADIUS_T = {10, 17, 22, 25, 27};   // texels, big first steps
    private static final int[] RING_HEIGHT_T = {5, 7, 6, 4, 2};

    private GroundSlam() {
    }

    static List<VfxEffect> create(VfxStart start) {
        Level level = Minecraft.getInstance().level;
        DecalPatches patches = DecalScanner.scan(level, start.pos(), SIZE, 2, 3);
        return List.of(new Crack(start, patches), new Dust(start, patches));
    }

    /** slam_crack.png, 192x64: 3 frames side by side. It stays in frame 0, then loses pieces in 1 and 2. */
    private static final class Crack extends VfxEffect {
        private static final RenderType TYPE = VfxRenderTypes.decal(VfxIds.id("textures/vfx/slam_crack.png"));
        private final DecalPatches patches;

        Crack(VfxStart start, DecalPatches patches) {
            super(start, VfxLayer.GROUND, TYPE, 0);
            this.patches = patches;
        }

        @Override
        public int maxQuads() {
            return patches.patches().size();
        }

        @Override
        protected double radius() {
            return 3.9;
        }

        @Override
        protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
            Vector3f c = f.relative(at);
            int frame = age < 12 ? 0 : age < 19 ? 1 : 2;
            BufferSink ground = new BufferSink(f.pose(), out, 0xFFFFFFFF, -1);              // light per block
            patches.emit(ground, new QuadShapes.Sheet(SIZE * 3, SIZE), c.x, c.y, c.z, 1 / 64f,
                    frame * SIZE, 0, QuadShapes.pick(start.seed(), 1, 4));
        }
    }

    /** slam_dust.png, 27x8: 3 stamps of 9x8. A new pose every 2 ticks, no tweening. */
    private static final class Dust extends VfxEffect {
        private static final RenderType TYPE = VfxRenderTypes.cutout(VfxIds.id("textures/vfx/slam_dust.png"));
        private final DecalPatches patches;

        Dust(VfxStart start, DecalPatches patches) {
            super(start, VfxLayer.CUTOUT, TYPE, 0);
            this.patches = patches;
        }

        @Override
        public int maxQuads() {
            return 22;
        }

        @Override
        protected double radius() {
            return 2.6;
        }

        @Override
        protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
            int step = age / 2;
            if (step >= RING_RADIUS_T.length) return;
            long seed = start.seed();
            int light = patches.patches().isEmpty() ? LightTexture.FULL_BRIGHT : patches.patches().get(0).light();
            int height = RING_HEIGHT_T[step];
            QuadShapes.stampArc(new BufferSink(f.pose(), out, 0xFFFFFFFF, light), new QuadShapes.Sheet(27, 8),
                    f.relative(at).add(0, 3 / 64f, 0), new Vector3f(1, 0, 0), new Vector3f(0, 0, -1),
                    RING_RADIUS_T[step] * QuadShapes.TEXEL, QuadShapes.unit(seed, 2) * 6.28f, 6.2831853f, 8,
                    t -> height + QuadShapes.pick(seed, (int) (t * 9) + 20, 3) - 1,
                    0.85f - step * 0.12f, 3, 0, 0, patches::heightAt, seed);
        }
    }
}
