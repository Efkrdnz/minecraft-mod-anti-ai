package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A short hit: one drawn 4-frame sheet (64x16, frames of 16) on a quad that faces the camera.
 * 16 texels per block. Broken symmetry: the drawing itself, one of 5 uneven leans, a mirror and
 * a nudge of whole texels, all from the seed.
 */
final class CutMark extends VfxEffect {
    private static final RenderType TYPE = RenderType.entityCutoutNoCull(VfxIds.id("textures/vfx/cut_mark.png"));
    private static final int[] HOLDS = {1, 1, 2, 4};                    // 8 ticks: fast in, slow break-up
    private static final float[] LEANS = {-52, -23, 9, 34, 71};        // degrees, no even spacing
    private static final float TEXEL = 1 / 16f;

    private final float cos;
    private final float sin;
    private final boolean mirrored;
    private final float nudge;

    CutMark(VfxStart start) {
        super(start, VfxLayer.CUTOUT, TYPE, 0);
        double lean = Math.toRadians(LEANS[VfxTiming.pick(start.seed(), 0, LEANS.length)]);
        cos = (float) Math.cos(lean);
        sin = (float) Math.sin(lean);
        mirrored = VfxTiming.pick(start.seed(), 1, 2) == 1;
        nudge = (VfxTiming.pick(start.seed(), 2, 5) - 2) * TEXEL;
    }

    @Override
    public int maxQuads() {
        return 1;
    }

    @Override
    protected double radius() {
        return 0.85;                                // half diagonal of one block, plus the nudge
    }

    @Override
    protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
        int frame = VfxTiming.frame(age, HOLDS);
        float u0 = (mirrored ? frame + 1 : frame) / 4f;
        float u1 = (mirrored ? frame : frame + 1) / 4f;
        Vector3f c = f.relative(at);
        corner(f, out, c, -0.5f, -0.5f, u0, 1);
        corner(f, out, c, 0.5f, -0.5f, u1, 1);
        corner(f, out, c, 0.5f, 0.5f, u1, 0);
        corner(f, out, c, -0.5f, 0.5f, u0, 0);
    }

    private void corner(VfxFrame f, VertexConsumer out, Vector3f c, float x, float y, float u, float v) {
        float rx = x * cos - y * sin + nudge;
        float ry = x * sin + y * cos;
        VfxVertex.put(out, f.pose(),
                c.x + f.right().x * rx + f.up().x * ry,
                c.y + f.right().y * rx + f.up().y * ry,
                c.z + f.right().z * rx + f.up().z * ry,
                u, v, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
    }
}
