package com.example.examplemod.vfx;

import net.minecraft.world.phys.Vec3;

/** One method per screen effect. Call them on the client thread, from the handler of a packet. */
public final class ScreenShaders {
    /** Names of the JSON files under assets/examplemod/shaders/core/. */
    public static final String[] SCREEN = {
        "screen_shockwave", "screen_palette", "screen_edge", "screen_impact", "screen_lowres",
        "screen_contrast", "screen_blow"};                                                        // POSITION
    public static final String[] WORLD = {"world_ripple", "world_rift"};                          // POSITION_TEX

    private ScreenShaders() {}

    /** 7 ticks. Radius per tick: fast first, then slower. Nothing on tick 0 so the hit reads first. */
    private static final float[] WAVE = {0, 34, 60, 82, 100, 114, 124};

    public static void shockwaveAt(Vec3 where, int seed) {
        ScreenFx.screen(ScreenFx.Slot.SHOCKWAVE, "screen_shockwave", WAVE.length, (s, age) -> {
            float[] c = ScreenFx.project(where);
            boolean seen = c != null;
            float push = age < 4 ? 6 : 3;
            s.safeGetUniform("Center").set(seen ? c[0] : 0.5F, seen ? c[1] : 0.5F);
            s.safeGetUniform("Radius").set(seen ? WAVE[age] : 0F);
            s.safeGetUniform("Push").set((float) Math.round(push * ScreenFx.distortion()));
            s.safeGetUniform("Width").set(age < 4 ? 20F : 12F);
            s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        });
    }

    /**
     * Domain: on for as long as the server says so. Spread takes 10 ticks in 5 steps.
     * dark = the light level at the player is below about 6 (night, cave).
     */
    public static void domain(Vec3 centre, boolean dark, int seed) {
        ScreenFx.screen(ScreenFx.Slot.PALETTE, "screen_palette", Integer.MAX_VALUE, (s, age) -> {
            float[] c = ScreenFx.project(centre);
            s.safeGetUniform("Center").set(c != null ? c[0] : 0.5F, c != null ? c[1] : 0.5F);
            s.safeGetUniform("Gain").set(dark ? 2.5F : 1F);
            s.safeGetUniform("Progress").set(Math.min(5, age / 2 + 1) / 5F);
            s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        });
    }

    /** step 0..3. The side depths differ so the frame is never even. */
    public static void frost(int step, int seed) {
        if (step <= 0) {
            ScreenFx.stop(ScreenFx.Slot.EDGE);
            return;
        }
        ScreenFx.screen(ScreenFx.Slot.EDGE, "screen_edge", Integer.MAX_VALUE, (s, age) -> {
            float k = Math.min(3, step);
            s.safeGetUniform("Mode").set(1F);
            s.safeGetUniform("Sides").set(14 * k, 11 * k, 13 * k, 8 * k);
            s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
            s.safeGetUniform("Edge0").set(0.66F, 0.83F, 0.90F);
            s.safeGetUniform("Edge1").set(0.80F, 0.92F, 0.95F);
            s.safeGetUniform("Edge2").set(0.92F, 0.97F, 0.98F);
        });
    }

    /** 2 ticks, at most once per second, skipped when flashes are off. For the one heavy hit of a fight use HeavyScreen instead. */
    public static void impactFrame(Vec3 hit, boolean dark, int seed) {
        ScreenFx.screen(ScreenFx.Slot.IMPACT, "screen_impact", 2, (s, age) -> {
            float[] c = ScreenFx.project(hit);
            s.safeGetUniform("Center").set(c != null ? c[0] : 0.5F, c != null ? c[1] : 0.5F);
            s.safeGetUniform("Low").set(dark ? 0.10F : 0.28F);
            s.safeGetUniform("High").set(dark ? 0.30F : 0.55F);
            // In the dark a light paper tone would be a real flash.
            if (dark) s.safeGetUniform("Paper").set(0.48F, 0.44F, 0.42F);
            else s.safeGetUniform("Paper").set(0.80F, 0.75F, 0.66F);
            s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        });
    }

    /** Big pixels for a short state. Grows to double size over 4 ticks. */
    public static void lowRes(int life) {
        ScreenFx.screen(ScreenFx.Slot.LOW_RES, "screen_lowres", life, (s, age) ->
                s.safeGetUniform("PixelSize").set(ScreenFx.bigPixel() * (age < 4 ? 1 : 2)));
    }

    private static final float[] RIPPLE = {14, 34, 48, 58, 64};

    /** 8 x 8 block quad that faces the camera. Use Texels 128 x 128, the default in the JSON. */
    public static void ripple(Vec3 centre, int seed) {
        ScreenFx.world("world_ripple", RIPPLE.length, (s, age) -> {
            s.safeGetUniform("Radius").set(RIPPLE[age]);
            s.safeGetUniform("Push").set((float) Math.round((age < 3 ? 7 : 4) * ScreenFx.distortion()));
            s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        }, (age, camera) -> {
            Vec3 look = centre.subtract(camera.getPosition()).normalize();
            Vec3 side = look.cross(new Vec3(0, 1, 0));
            side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
            Vec3 up = side.cross(look);
            Vec3 r = side.scale(4);
            Vec3 u = up.scale(4);
            return new Vec3[] {centre.subtract(r).subtract(u), centre.add(r).subtract(u),
                    centre.add(r).add(u), centre.subtract(r).add(u)};
        });
    }

    /** Upright 2 x 3 block tear that keeps its facing. right = unit vector along the quad. */
    public static void rift(Vec3 foot, Vec3 right, int life, int seed) {
        ScreenFx.world("world_rift", life, (s, age) -> {
            int open = Math.min(age, Math.min(8, life - 1 - age));
            s.safeGetUniform("Open").set((float) open);
            s.safeGetUniform("Frame").set((float) (age / 3));
            s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        }, (age, camera) -> {
            Vec3 a = foot.subtract(right);
            Vec3 b = foot.add(right);
            return new Vec3[] {a, b, b.add(0, 3, 0), a.add(0, 3, 0)};
        });
    }
}
