package com.example.examplemod.vfx;

/**
 * Every effect the server may start. Loaded on both sides, so no client class may appear here.
 * Add new kinds at the end and raise the channel version: the ordinal goes over the network.
 */
public enum VfxKind {
    //          life  range height seek   decorative priority
    CUT_MARK   (8,    48,   0.5f,  false, false,     1),
    EMBER_AURA (-1,   64,   0.0f,  true,  true,      0),
    GROUND_SLAM(24,   48,   0.0f,  false, false,     1);

    /** Ticks, or -1 for "until the server stops it". */
    public final int life;
    /** Blocks. Players farther away are not told, and clients do not draw it beyond this. */
    public final int range;
    /** Where on an owner it sits: 0 = feet, 0.5 = middle, 1 = top of the hitbox. */
    public final float height;
    /** Join in the middle (long effects) or always play from the first frame (hits). */
    public final boolean seek;
    /** May be thinned out by the player's particle setting. False for anything a player must react to. */
    public final boolean decorative;
    public final int priority;

    private static final VfxKind[] ALL = values();

    VfxKind(int life, int range, float height, boolean seek, boolean decorative, int priority) {
        this.life = life;
        this.range = range;
        this.height = height;
        this.seek = seek;
        this.decorative = decorative;
        this.priority = priority;
    }

    public static VfxKind byId(int id) {
        if (id < 0 || id >= ALL.length) throw new IllegalArgumentException("Unknown effect id " + id);
        return ALL[id];
    }
}
