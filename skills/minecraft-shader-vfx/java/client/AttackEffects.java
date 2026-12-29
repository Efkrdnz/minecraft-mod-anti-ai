package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3f;

/** Living attack quads. All quads of one kind share a draw call. */
public final class AttackEffects implements VfxBatch {
    public static final AttackEffects BATCH = new AttackEffects();
    private static final int LIMIT = 256;
    private static final double FAR = 48;           // beyond this a texel is smaller than a screen pixel
    private static final List<AttackFx> LIVE = new ArrayList<>();

    private AttackEffects() {
    }

    /** Pass this as the Consumer of AttackRecipes: AttackRecipes.slash(AttackEffects::add, ...). */
    public static void add(AttackFx fx) {
        VfxManager.syncLevel();
        if (LIVE.size() < LIMIT) LIVE.add(fx);
    }

    @Override
    public void tick() {
        LIVE.removeIf(fx -> ++fx.age >= fx.life);
    }

    @Override
    public void clear() {
        LIVE.clear();
    }

    /**
     * Once per frame, straight after entities and BEFORE translucent blocks. The quads are opaque
     * cutouts that write depth, so water and glass drawn later cover them correctly.
     */
    @Override
    public void render(PoseStack stack, Camera camera, float partialTick) {
        if (LIVE.isEmpty()) return;
        Vec3 p = camera.getPosition();
        Vector3d cam = new Vector3d(p.x, p.y, p.z);
        Vector3f right = new Vector3f(camera.getLeftVector()).negate();
        Vector3f up = new Vector3f(camera.getUpVector()), forward = new Vector3f(camera.getLookVector());
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();

        for (AttackFx.Kind kind : AttackFx.Kind.values()) {
            boolean shader = AttackTypes.ready(kind);
            RenderType type = null;
            VertexConsumer out = null;
            for (AttackFx fx : LIVE) {
                if (fx.kind != kind || fx.age < 0 || fx.at.distanceSquared(cam) > FAR * FAR) continue;
                if (!shader && type != null) buffers.endBatch(type);         // sheets differ per ramp row
                if (type == null || !shader) {
                    type = shader ? AttackTypes.shaded(kind) : AttackTypes.sheet(kind, fx.row);
                    out = buffers.getBuffer(type);
                }
                VertexConsumer vc = out;
                if (shader) {
                    AttackGeometry.emit(fx, cam, right, up, forward, (x, y, z, u, v) ->
                            AttackVertices.shaded(vc, stack.last(), x, y, z, u, v, fx));
                } else {
                    sheetQuad(fx, cam, right, up, forward, (x, y, z, u, v) ->
                            AttackVertices.sheet(vc, stack.last(), x, y, z, u, v, fx.light));
                }
            }
            if (type != null) buffers.endBatch(type);
        }
    }

    /** For effects that something else keeps alive, such as the body of a projectile. */
    static void drawOne(AttackFx fx, PoseStack stack, Camera camera, MultiBufferSource.BufferSource buffers) {
        Vec3 p = camera.getPosition();
        Vector3d cam = new Vector3d(p.x, p.y, p.z);
        Vector3f right = new Vector3f(camera.getLeftVector()).negate();
        Vector3f up = new Vector3f(camera.getUpVector()), forward = new Vector3f(camera.getLookVector());
        boolean shader = AttackTypes.ready(fx.kind);
        RenderType type = shader ? AttackTypes.shaded(fx.kind) : AttackTypes.sheet(fx.kind, fx.row);
        VertexConsumer out = buffers.getBuffer(type);
        if (shader) {
            AttackGeometry.emit(fx, cam, right, up, forward, (x, y, z, u, v) ->
                    AttackVertices.shaded(out, stack.last(), x, y, z, u, v, fx));
        } else {
            sheetQuad(fx, cam, right, up, forward, (x, y, z, u, v) ->
                    AttackVertices.sheet(out, stack.last(), x, y, z, u, v, fx.light));
        }
        buffers.endBatch(type);
    }

    /** Fallback: the same quad with a frame of the baked sheet. 3 seeds across, one row per listed tick. */
    private static void sheetQuad(AttackFx fx, Vector3d cam, Vector3f right, Vector3f up, Vector3f forward,
                                  AttackGeometry.Out out) {
        int[] ticks = fx.kind.sheetTicks;
        int left = fx.life - fx.age, frame = 0;
        int scaled = fx.kind == AttackFx.Kind.BEAM
                ? (left <= 4 ? fx.kind.life - left : fx.age < 6 ? fx.age : 6 + fx.age / 3 % 2 * 3)   // hold the middle
                : fx.age * fx.kind.life / Math.max(fx.life, 1);
        while (frame + 1 < ticks.length && ticks[frame + 1] <= scaled) frame++;
        int row = frame, column = fx.seed % 3;
        AttackGeometry.emitSheet(fx, cam, right, up, forward, (x, y, z, u, v) -> out.vertex(x, y, z,
                (column + u) / 3f, (row + 1 - v) / ticks.length));
    }
}
