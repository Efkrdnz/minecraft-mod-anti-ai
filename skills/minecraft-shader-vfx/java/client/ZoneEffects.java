package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

/** Shields, auras, rifts, marks and domains that are running. One zone sets uniforms, so each is a draw call of its own. */
public final class ZoneEffects implements VfxBatch {
    public static final ZoneEffects BATCH = new ZoneEffects();

    /** Draws one frame with ZoneFx. age: whole ticks. closing: ticks since it was told to end, or -1. */
    @FunctionalInterface
    public interface Drawing {
        void draw(PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, float partialTick, int age, int closing);
    }

    private static final class Zone {
        final int key, outro;
        final Drawing drawing;
        int age, left;                  // left: ticks until it closes by itself
        int closing = -1;

        Zone(int key, int life, int outro, Drawing drawing) {
            this.key = key;
            this.left = life < 0 ? Integer.MAX_VALUE : life;
            this.outro = outro;
            this.drawing = drawing;
        }
    }

    private final List<Zone> live = new ArrayList<>();

    private ZoneEffects() {
    }

    /**
     * @param key   the key of the server's packet; a second start with the same key is ignored
     * @param age   ticks it has already run, for a player who arrives late
     * @param life  ticks until it closes by itself, or -1 to wait for {@link #stop}
     * @param outro ticks the closing takes
     */
    public static void start(int key, int age, int life, int outro, Drawing drawing) {
        VfxManager.syncLevel();
        for (Zone z : BATCH.live) if (z.key == key) return;
        Zone zone = new Zone(key, life < 0 ? -1 : life - age, outro, drawing);
        zone.age = age;
        BATCH.live.add(zone);
    }

    public static void stop(int key) {
        for (Zone z : BATCH.live) if (z.key == key && z.closing < 0) z.closing = 0;
    }

    @Override
    public void tick() {
        live.removeIf(z -> {
            z.age++;
            if (z.closing < 0 && --z.left <= 0) z.closing = 0;
            else if (z.closing >= 0) z.closing++;
            return z.closing >= z.outro;
        });
    }

    @Override
    public void render(PoseStack stack, Camera camera, float partialTick) {
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        for (Zone z : live) z.drawing.draw(stack, buffers, camera.getPosition(), partialTick, z.age, z.closing);
    }

    @Override
    public void clear() {
        live.clear();
    }
}
