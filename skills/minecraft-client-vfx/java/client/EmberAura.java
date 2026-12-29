package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A long effect on an entity: up to 5 small flames that keep their own places around it.
 * Sheet 32x8, 4 frames of 8x8, 16 texels per block. It moves smoothly with its owner and
 * changes only on ticks. Broken symmetry: uneven angles, heights and radii from the seed, one
 * slot always left empty, and every flame loops with its own offset.
 */
final class EmberAura extends VfxEffect {
    private static final RenderType TYPE = RenderType.entityCutoutNoCull(VfxIds.id("textures/vfx/ember.png"));
    private static final int[] HOLDS = {3, 2, 4, 2};
    private static final int SLOTS = 6;
    private static final float HALF = 4 / 16f;      // 8 texels wide

    private final float[] x = new float[SLOTS];
    private final float[] y = new float[SLOTS];
    private final float[] z = new float[SLOTS];
    private final int gap;
    private final int detail;

    EmberAura(VfxStart start, int detail) {
        super(start, VfxLayer.CUTOUT, TYPE, 6);
        this.detail = detail;
        int seed = start.seed();
        gap = VfxTiming.pick(seed, 0, SLOTS);
        for (int i = 0; i < SLOTS; i++) {
            // A sixth of a turn each, pushed off by up to 25 degrees either way.
            double angle = Math.toRadians(i * 60 + VfxTiming.pick(seed, 10 + i, 51) - 25);
            float r = (9 + VfxTiming.pick(seed, 20 + i, 6)) / 16f;          // 9 to 14 texels out
            x[i] = (float) Math.cos(angle) * r;
            z[i] = (float) Math.sin(angle) * r;
            y[i] = (4 + VfxTiming.pick(seed, 30 + i, 21)) / 16f;            // 4 to 24 texels up
        }
    }

    @Override
    public int maxQuads() {
        return SLOTS - 1;
    }

    @Override
    protected double radius() {
        return 2.1;                                 // highest and widest flame corner
    }

    @Override
    protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
        int left = Math.max(1, (SLOTS - 1) >> Math.max(lod, detail));       // 5, 2 or 1 flames
        left = Math.round(left * (1 - outroProgress()));                    // closing: they go out one by one
        Vector3f base = f.relative(at);
        for (int i = 0; i < SLOTS && left > 0; i++) {
            if (i == gap) continue;
            left--;
            int frame = VfxTiming.frameLooped(age, i * 5, HOLDS);
            float u0 = frame / 4f;
            float u1 = u0 + 0.25f;
            Vector3f c = new Vector3f(base).add(x[i], y[i], z[i]);
            corner(f, out, c, -HALF, -HALF, u0, 1);
            corner(f, out, c, HALF, -HALF, u1, 1);
            corner(f, out, c, HALF, HALF, u1, 0);
            corner(f, out, c, -HALF, HALF, u0, 0);
        }
    }

    private static void corner(VfxFrame f, VertexConsumer out, Vector3f c, float dx, float dy, float u, float v) {
        // Sideways along the screen, but always upright: flames do not lean when the player looks down.
        VfxVertex.put(out, f.pose(), c.x + f.right().x * dx, c.y + dy, c.z + f.right().z * dx,
                u, v, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
    }
}
