package com.example.examplemod.vfx;

import java.util.List;

/** Limits, kept apart from rendering so they can be tested and tuned in one place. */
public final class VfxBudget {
    /** Sum of the quads that all active effects may ask for. A starting point: measure, then change it. */
    public static final int MAX_QUADS = 2048;

    /** What the budget needs to know about one running effect. */
    public interface Cost {
        int priority();          // 0 = decoration, 1 = normal, 2 = the viewer's own, 3 = gameplay warning

        int maxQuads();

        double distanceSq();     // to the camera, refreshed each tick
    }

    private VfxBudget() {
    }

    /**
     * 0 = full, 1 = fewer pieces, 2 = the one or two pieces that carry the shape.
     * At 1080p and FOV 70 one 1/16-block texel is 2 screen pixels tall at 24 blocks and 1 pixel at 48.
     * Detail past that cannot be seen and only shimmers.
     */
    public static int lod(double distanceSq) {
        if (distanceSq < 24 * 24) return 0;
        return distanceSq < 48 * 48 ? 1 : 2;
    }

    /**
     * Index of the running effect to end so that the newcomer fits, or -1 when the newcomer
     * itself matters least. Lowest priority goes first, then the farthest.
     */
    public static int victim(List<? extends Cost> active, Cost newcomer) {
        int worst = -1;
        Cost bar = newcomer;
        for (int i = 0; i < active.size(); i++) {
            Cost c = active.get(i);
            boolean worse = c.priority() != bar.priority()
                    ? c.priority() < bar.priority()
                    : c.distanceSq() > bar.distanceSq();
            if (worse) {
                worst = i;
                bar = c;
            }
        }
        return worst;
    }
}
