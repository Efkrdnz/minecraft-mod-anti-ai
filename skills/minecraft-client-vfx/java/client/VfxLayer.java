package com.example.examplemod.vfx;

/** Draw order. Effects of one layer and one render type share a single draw call. */
public enum VfxLayer {
    /** Flat on blocks, no depth write. */
    GROUND(false),
    /** Hard pixels that write depth. The default: order inside it does not matter. */
    CUTOUT(false),
    /** Real transparency. Drawn after water and particles. */
    BLEND(true),
    /** Adds light. Small cores only. Drawn last. */
    GLOW(true);

    public final boolean late;

    VfxLayer(boolean late) {
        this.late = late;
    }
}
