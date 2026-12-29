package com.example.examplemod.vfx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Remembers where something was, once per client tick. Same source on 1.20.1 and 1.21.1. */
public final class TrailBuffer {
    private static final double MIN_STEP = 0.15;      // blocks; shorter steps make needle-thin quads

    private record Entry(Vec3 pos, float dist, int tick) {
    }

    private final int keepTicks;
    private final List<Entry> entries = new ArrayList<>();   // oldest first

    public TrailBuffer(int keepTicks) {
        this.keepTicks = keepTicks;
    }

    /** Call from the client tick, not from render. */
    public void tick(Vec3 now, int tick) {
        entries.removeIf(e -> tick - e.tick() > keepTicks);
        Entry last = entries.isEmpty() ? null : entries.get(entries.size() - 1);
        double step = last == null ? 0 : now.distanceTo(last.pos());
        if (last != null && step < MIN_STEP) return;
        if (step > 8) entries.clear();               // teleport: do not draw a line across the map
        entries.add(new Entry(now, last == null || step > 8 ? 0 : last.dist() + (float) step, tick));
    }

    /**
     * Newest first and relative to the camera. {@code head} is the interpolated position of
     * this frame. The point stored in the current tick is left out, because the frame is still
     * on its way there. Pass the same tick counter as in {@link #tick}.
     */
    public List<QuadShapes.TrailPoint> points(Vec3 head, Vec3 camera, int tick) {
        List<QuadShapes.TrailPoint> out = new ArrayList<>(entries.size() + 1);
        for (int i = entries.size() - 1; i >= 0; i--) {
            Entry e = entries.get(i);
            if (e.tick() >= tick) continue;
            if (out.isEmpty()) {
                out.add(new QuadShapes.TrailPoint(relative(head, camera), e.dist() + (float) head.distanceTo(e.pos())));
            }
            out.add(new QuadShapes.TrailPoint(relative(e.pos(), camera), e.dist()));
        }
        return out;
    }

    /** Whole-texel widths from {@code maxT} at the head to 2 at the end, in uneven steps. */
    public static float[] widths(int count, int maxT, long seed) {
        float[] w = new float[count];
        for (int i = 0; i < count; i++) {
            float t = count == 1 ? 0 : i / (float) (count - 1);
            int step = Math.round((1 - t) * maxT) + QuadShapes.pick(seed, i, 3) - 1;
            w[i] = Mth.clamp(step, 2, maxT);
        }
        return w;
    }

    private static Vector3f relative(Vec3 p, Vec3 camera) {
        return new Vector3f((float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z));
    }
}
