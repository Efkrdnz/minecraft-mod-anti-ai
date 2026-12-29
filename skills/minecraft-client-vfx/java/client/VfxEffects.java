package com.example.examplemod.vfx;

import java.util.List;

/** Kind to look. The one place that connects what the server names with what this client draws. */
final class VfxEffects {
    private VfxEffects() {
    }

    static List<VfxEffect> create(VfxStart s, int detail) {
        return switch (s.kind()) {
            case CUT_MARK -> List.of(new CutMark(s));
            case EMBER_AURA -> List.of(new EmberAura(s, detail));
            case GROUND_SLAM -> GroundSlam.create(s);
        };
    }
}
