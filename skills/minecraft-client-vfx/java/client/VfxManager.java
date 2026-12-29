package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Owns every running effect on this client. Client only, render thread only.
 * Three calls from the loader: {@link #tick}, {@link #render} for the early and for the late
 * layers. Two from the network: {@link #start} and {@link #stop}.
 */
public final class VfxManager {
    private static final List<VfxEffect> ACTIVE = new ArrayList<>();   // sorted by layer, then grouped by render type
    private static final List<VfxBatch> BATCHES = new ArrayList<>();
    private static ClientLevel level;

    private VfxManager() {
    }

    /** Once, at client start. */
    public static void add(VfxBatch batch) {
        BATCHES.add(batch);
    }

    /** From the packet, on the client thread. */
    public static void start(VfxStart s) {
        syncLevel();
        if (level == null) return;
        for (VfxEffect e : ACTIVE) {
            if (e.key() == s.key()) return;         // told twice: already playing
        }
        int age = VfxTiming.startAge(level.getGameTime(), s.startTick(), s.kind().life, s.kind().seek);
        if (age == VfxTiming.DROP) return;

        int detail = detailFromSettings(s.kind());
        if (detail < 0) return;
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (VfxEffect e : VfxEffects.create(s, detail)) {
            e.begin(age - 1);                       // tick() below brings it to its real age and finds the owner
            if (e.tick(level, camera) && makeRoom(e)) insert(e);
        }
    }

    public static void stop(VfxStop s) {
        if (s.fade()) {
            for (VfxEffect e : ACTIVE) if (e.key() == s.key()) e.fadeOut();
        } else {
            ACTIVE.removeIf(e -> e.key() == s.key());
        }
    }

    /**
     * End of the client tick.
     *
     * @param running false while the game is paused or, from 1.20.3 on, while /tick freeze holds the world
     */
    public static void tick(boolean running) {
        syncLevel();
        if (level == null || !running) return;
        for (VfxBatch batch : BATCHES) batch.tick();
        if (ACTIVE.isEmpty()) return;
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        ACTIVE.removeIf(e -> !e.tick(level, camera));
    }

    /**
     * Leaving a world or changing dimension drops everything. This also runs in {@link #start}:
     * the first packets of a new dimension can arrive before the next tick, and a check in the
     * tick alone would throw them away again. A batch calls it before it adds something, for the same reason.
     */
    public static void syncLevel() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now != level) {
            level = now;
            ACTIVE.clear();
            for (VfxBatch batch : BATCHES) batch.clear();
        }
    }

    /** @param late false: ground and cutout layers. true: blended layers, after water and particles */
    public static void render(boolean late, PoseStack poseStack, MultiBufferSource.BufferSource buffers,
                              Camera camera, Frustum frustum, float partialTick) {
        if (level == null || Minecraft.getInstance().level != level) return;
        if (!late) for (VfxBatch batch : BATCHES) batch.render(poseStack, camera, partialTick);
        if (ACTIVE.isEmpty()) return;
        boolean shaders = !ShaderPacks.active();    // once per frame, not once per effect
        VfxFrame frame = VfxFrame.of(poseStack.last(), camera, partialTick, shaders);
        RenderType open = null;
        VertexConsumer out = null;

        for (VfxEffect e : ACTIVE) {
            if (e.layer.late != late || !e.visible(frame)) continue;
            Vec3 at = e.position(partialTick);
            double d = at.distanceToSqr(frame.camera());
            double reach = e.start.kind().range + e.radius();
            if (d > reach * reach) continue;
            double size = e.radius() * 2;
            if (frustum != null && !frustum.isVisible(AABB.ofSize(at, size, size, size))) continue;

            RenderType type = e.type(shaders);
            if (type != open) {
                if (open != null) buffers.endBatch(open);
                open = type;
                out = buffers.getBuffer(open);
            }
            e.emit(frame, at, out, VfxBudget.lod(d));
        }
        if (open != null) buffers.endBatch(open);   // draw now, while the right framebuffer is bound
    }

    /** 0 = everything, 1 = fewer pieces, -1 = do not start. Asked once, so an effect never changes halfway. */
    private static int detailFromSettings(VfxKind kind) {
        if (!kind.decorative) return 0;
        ParticleStatus setting = Minecraft.getInstance().options.particles().get();
        if (setting == ParticleStatus.MINIMAL) return -1;
        return setting == ParticleStatus.DECREASED ? 1 : 0;
    }

    private static boolean makeRoom(VfxEffect newcomer) {
        while (quadsAsked() + newcomer.maxQuads() > VfxBudget.MAX_QUADS) {
            int i = VfxBudget.victim(ACTIVE, newcomer);
            if (i < 0) return false;
            int key = ACTIVE.get(i).key();
            ACTIVE.removeIf(e -> e.key() == key);   // all parts of it, never half an effect
        }
        return true;
    }

    private static int quadsAsked() {
        int quads = 0;
        for (VfxEffect e : ACTIVE) quads += e.maxQuads();
        return quads;
    }

    /** Behind the last effect with the same render type, or at the end of its layer. */
    private static void insert(VfxEffect e) {
        int at = 0;
        for (int i = 0; i < ACTIVE.size(); i++) {
            VfxEffect other = ACTIVE.get(i);
            if (other.layer.ordinal() > e.layer.ordinal()) break;
            at = i + 1;
            if (sameBatch(other, e) && (at == ACTIVE.size() || !sameBatch(ACTIVE.get(at), e))) break;
        }
        ACTIVE.add(at, e);
    }

    private static boolean sameBatch(VfxEffect a, VfxEffect b) {
        return a.layer == b.layer && a.type(true) == b.type(true);
    }

    /** For F3 or a log line while tuning. */
    public static String debugLine() {
        return "VFX: " + ACTIVE.size() + " effects, up to " + quadsAsked() + "/" + VfxBudget.MAX_QUADS + " quads";
    }
}
