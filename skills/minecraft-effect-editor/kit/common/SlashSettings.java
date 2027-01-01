package com.example.examplemod.editor;

/** Everything about drawn slashes that is not in the drawing itself. The editor shows this class like any other: these are its sliders. */
public class SlashSettings {
    // ================================================================ 1. who draws
    public static boolean playersMayDraw = true;    // off: only operators
    public static boolean swords = true;            // what may hold a slash
    public static boolean axes = false;
    public static boolean anyItem = false;          // everything, also food and blocks. Drawn on, they no longer stack
    public static int mostReach = 48;               // players cannot draw further out than this, 16 is one block. [24..48]
    public static int mostArc = 270;                // nor further round, in degrees. [110..270]

    // ================================================================ 2. the cut
    public static boolean hurtsOthers = true;       // everybody the edge passes is hurt, on the tick it passes. Off: only the one you clicked, as in vanilla
    public static float othersDamage = 0.5f;        // share of the weapon's damage for those others. [0..1]
    public static float othersPush = 0.3f;          // how far they are pushed. Vanilla hit: 0.4
    public static int gapTicks = 8;                 // at least so long between two slashes of one player
    public static boolean noVanillaSweep = true;    // the white vanilla sweep would lie on top of the drawing

    // ================================================================ 3. the look
    public static boolean air = true;               // thin grey streaks outside the slash
    public static int sparks = 12;                  // small bits that fly off along the way. [0..24]
    public static boolean hitLine = true;           // a flat dash on everybody the edge hurts
    public static int tiltSpread = 5;               // degrees by which two swings differ, or all look like copies. [0..20]

    // ================================================================ 4. the sound
    public static String sound = "minecraft:entity.player.attack.sweep";       // "" for none
    public static float volume = 0.6f;
}
