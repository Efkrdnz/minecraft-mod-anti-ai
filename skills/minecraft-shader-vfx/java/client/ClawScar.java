package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The smallest complete effect with its own core shader, and a drawn sheet for players with a shader pack on.
 * The age step and the seed travel in the vertex colour, not in a uniform, so ten scars of
 * different ages still share one draw call.
 *
 * <p>To use it, add {@code CLAW_SCAR(20, 48, 0.5f, false, false, 1)} at the end of VfxKind and
 * {@code case CLAW_SCAR -> List.of(new ClawScar(s));} to VfxEffects.
 */
final class ClawScar extends VfxEffect {
    private static final int TICKS_PER_STEP = 2;
    private static final int FALLBACK_FRAMES = 6;   // one above the other
    private static final float HALF = 1;            // 32 texels over 2 blocks

    private final Vector3f right;
    private final Vector3f up;
    private int light = LightTexture.FULL_BRIGHT;

    ClawScar(VfxStart start) {
        super(start, VfxLayer.BLEND, ScarType.SHADER, ScarType.SHEET, 0);
        double yaw = Math.toRadians(start.yaw());
        double lean = Math.toRadians((VfxTiming.pick(start.seed(), 0, 5) - 2) * 11 + 4);    // never level
        Vector3f side = new Vector3f((float) -Math.cos(yaw), 0, (float) -Math.sin(yaw));
        Vector3f top = new Vector3f(0, 1, 0);
        float c = (float) Math.cos(lean);
        float s = (float) Math.sin(lean);
        right = new Vector3f(side).mul(c).add(new Vector3f(top).mul(s));
        up = new Vector3f(top).mul(c).sub(new Vector3f(side).mul(s));
    }

    @Override
    public int maxQuads() {
        return 1;
    }

    @Override
    protected double radius() {
        return 1.45;
    }

    @Override
    protected void onTick(ClientLevel level) {
        light = LevelRenderer.getLightColor(level, BlockPos.containing(start.pos()));
    }

    @Override
    protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
        Vector3f c = f.relative(at);
        int step = age / TICKS_PER_STEP;
        if (f.shaders()) {
            int data = 0xFF000000 | step << 16 | (start.seed() & 255) << 8;         // r = step, g = seed
            quad(f, out, c, 0, 1, data, light);
        } else {
            int frame = Math.min(step * FALLBACK_FRAMES * TICKS_PER_STEP / start.kind().life, FALLBACK_FRAMES - 1);
            quad(f, out, c, frame / (float) FALLBACK_FRAMES, (frame + 1) / (float) FALLBACK_FRAMES,
                    0xFFFFFFFF, LightTexture.FULL_BRIGHT);
        }
    }

    private void quad(VfxFrame f, VertexConsumer out, Vector3f c, float v0, float v1, int argb, int light) {
        corner(f, out, c, -HALF, -HALF, 0, v1, argb, light);
        corner(f, out, c, HALF, -HALF, 1, v1, argb, light);
        corner(f, out, c, HALF, HALF, 1, v0, argb, light);
        corner(f, out, c, -HALF, HALF, 0, v0, argb, light);
    }

    private void corner(VfxFrame f, VertexConsumer out, Vector3f c, float x, float y, float u, float v, int argb, int light) {
        VfxVertex.put(out, f.pose(), c.x + right.x * x + up.x * y, c.y + right.y * x + up.y * y,
                c.z + right.z * x + up.z * y, u, v, argb, light);
    }
}
