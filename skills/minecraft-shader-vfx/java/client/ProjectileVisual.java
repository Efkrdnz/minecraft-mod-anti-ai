package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * Body and trail of a projectile. It follows the entity on the client and outlives it by a few ticks,
 * so the trail can burn off; give the entity itself NoopRenderer. Works with and without a shader pack.
 */
public final class ProjectileVisual {
    public static final VfxBatch BATCH = new Batch();

    private static final int WIDTH = 10, LENGTH = 56, BURN = 6;      // texels, texels, ticks
    private static final List<ProjectileVisual> LIVE = new ArrayList<>();

    private final Entity entity;
    private final int row, seed;
    private final List<Vec3> past = new ArrayList<>();                // one per tick, newest first
    private float travelled;                                          // blocks up to past.get(0)
    private int age, burn;

    private ProjectileVisual(Entity entity, int row, int seed) {
        this.entity = entity;
        this.row = row;
        this.seed = seed & 255;
        past.add(middle(entity.position()));
    }

    /** Once, when the entity joins the client level. */
    public static void follow(Entity entity, int row, int seed) {
        VfxManager.syncLevel();
        LIVE.add(new ProjectileVisual(entity, row, seed));
    }

    private Vec3 middle(Vec3 feet) {
        return feet.add(0, entity.getBbHeight() * 0.5, 0);
    }

    private static final class Batch implements VfxBatch {
        @Override
        public void tick() {
            LIVE.removeIf(ProjectileVisual::step);
        }

        @Override
        public void clear() {
            LIVE.removeIf(p -> p.entity.level() != Minecraft.getInstance().level);
        }

        @Override
        public void render(PoseStack stack, Camera camera, float partialTick) {
            MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
            for (ProjectileVisual p : LIVE) p.draw(stack, camera, buffers, partialTick);
        }
    }

    private boolean step() {
        age++;
        if (entity.isRemoved()) return ++burn > BURN;
        Vec3 now = middle(entity.position());
        float moved = (float) now.distanceTo(past.get(0));
        if (moved > 0.15f) {
            travelled += moved;
            past.add(0, now);
            while (past.size() > 24) past.remove(past.size() - 1);
        }
        return false;
    }

    private void draw(PoseStack stack, Camera camera, MultiBufferSource.BufferSource buffers, float partialTick) {
        Vec3 c = camera.getPosition();
        boolean alive = burn == 0 && !entity.isRemoved();
        // The point of this tick is still ahead of the picture, so the ribbon starts at the drawn position.
        Vec3 head = alive ? middle(entity.getPosition(partialTick)) : past.get(0);
        int first = alive ? 1 : 0;
        int n = Math.max(past.size() - first, 0) + (alive ? 1 : 0);
        Vector3f[] points = new Vector3f[n];
        float[] dist = new float[n];
        float at = travelled - (alive ? (float) head.distanceTo(past.get(0)) : 0);
        Vec3 last = head;
        for (int i = 0; i < n; i++) {
            Vec3 q = alive && i == 0 ? head : past.get(alive ? i : i + first);
            at -= i == 0 ? 0 : (float) q.distanceTo(last);
            last = q;
            points[i] = new Vector3f((float) (q.x - c.x), (float) (q.y - c.y), (float) (q.z - c.z));
            dist[i] = at;
        }

        if (n > 1) {
            AttackFx fx = AttackFx.ribbon(AttackFx.Kind.TRAIL, new Vector3d(), new Vector3d(), row, seed).life(LENGTH);
            fx.width = Math.round(dist[0] * 16);                      // for this shader: the head's own count
            fx.height = WIDTH;
            fx.age = burn;
            boolean shader = AttackTypes.ready(fx.kind);
            RenderType type = shader ? AttackTypes.shaded(fx.kind) : AttackTypes.sheet(fx.kind, row);
            VertexConsumer out = buffers.getBuffer(type);
            if (shader) {
                AttackGeometry.trail(points, dist, WIDTH, (x, y, z, u, v) ->
                        AttackVertices.shaded(out, stack.last(), x, y, z, u, v, fx));
            } else {
                int frame = Math.min(burn, 5), column = seed % 3;
                AttackGeometry.trailSheet(points, dist, WIDTH, (x, y, z, u, v) ->
                        AttackVertices.sheet(out, stack.last(), x, y, z, (column + u) / 3f, (frame + 1 - v) / 6f, 0xF000F0));
            }
            buffers.endBatch(type);
        }
        if (!alive) return;

        Vec3 aim = head.subtract(past.get(Math.min(1, past.size() - 1)));
        if (aim.lengthSqr() < 1e-4) aim = entity.getDeltaMovement();
        AttackFx body = AttackFx.billboard(AttackFx.Kind.ORB_CORE, new Vector3d(head.x, head.y, head.z),
                new Vector3f((float) aim.x, (float) aim.y, (float) aim.z), row, seed);
        body.age = age % 12;                                          // six poses, then again
        AttackEffects.drawOne(body, stack, camera, buffers);
    }
}
