package com.example.examplemod.impact;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Every number, colour, sound and switch of the impact frame. This is the only file to edit when it should look or feel different.
 * Both sides read it: change it, build, and give the same jar to server and players.
 *
 * The values beside the fields are HEAVY. The other strengths, further down, are made from them: "power *= 1.4f" is 1.4 times HEAVY.
 * So a change to a field reaches all of them, except where one sets a value of its own with "=".
 * 20 ticks = 1 second. Colours are 0xRRGGBB. "Steps" are one value per tick, the first one is the first tick after the still picture.
 */
public class ImpactSettings {
    // ================================================================ 1. the sixteen parts, on or off
    public boolean anticipation = true;     // wind-up before the blow. Only for ImpactFrame.swing: a crit has no "before"
    public boolean silence = true;          // the sound drops away right before contact. Also only for swing
    public boolean smear = true;            // thin dark copies of the blade behind it
    public boolean speedRamp = true;        // slow, then a snap. Off: everything moves evenly
    public boolean pages = true;            // the impact frame itself: one dark page, one light page. Off: the picture still stands, only the blade is coloured
    public boolean freeze = true;           // the picture stands still under the pages
    public boolean hitstop = true;          // both fighters stop
    public boolean shake = true;            // camera, along the way of the blade
    public boolean fovKick = true;
    public boolean blur = true;             // streaks away from the hit
    public boolean colorSplit = true;       // red and blue pulled apart
    public boolean shockwave = true;        // ring that bends the picture
    public boolean squash = true;           // target flat in the hit, long afterwards. The blade too
    public boolean followThrough = true;    // blade, body and camera go past the hit
    public boolean secondary = true;        // head, point of the blade and chips of the ground come late
    public boolean layeredSound = true;     // crack, thud, ring, debris. Off: a swing plays soundPlain, a crit only what vanilla plays

    // ================================================================ 2. how hard
    /** One knob, for the look only, never the damage: shake, FOV, blur, colour split, ring and how far the bodies bend are multiplied by it. 1.3 = harder, 0.6 = softer. Bodies bend no further than at 1.6. */
    public float power = 1;

    // ================================================================ 3. how long, in ticks
    public int windUpTicks = 6;             // from the call to the cut
    public int cutTicks = 2;                // from the cut to the contact
    public int pageTicks = 3;               // still picture. The first half is the dark page, the second half the light one
    public int hitstopTicks = 6;            // from the contact, so the still picture is part of it. The player cannot walk so long
    public int flashGapTicks = 20;          // at least so long between two pairs of pages. Do not go below 20: photosensitive players

    // ================================================================ 4. the pages
    public int ink = 0x0D0A14;              // ground of the dark page, bodies of the light page
    public int paper = 0xEDE6D1;            // the other way round. At night or for tired eyes: 0x8C8778
    public int accent = 0xF28C1F;           // the trail of the blade in the hand, and a slash if the mod draws one
    public boolean lightFirst = false;
    public float lines = 1;                 // speed lines. 0 = none, 1.6 = many
    public float clearDark = 38, clearLight = 26;       // no lines so close to the hit, in big pixels
    public float zoomLight = 1.07f;         // the second page jumps so much closer

    // ================================================================ 5. camera
    public float shakeDegrees = 3.6f;       // first kick
    public float rollDegrees = 2.2f;
    public float[] shakeSteps = {1, -0.66f, 0.5f, -0.3f, 0.2f, -0.1f, 0.05f};
    public float leanDegrees = 1.7f;        // the view leans back in the wind-up and past the hit afterwards
    public float fovWindUp = -0.08f, fovHit = -0.16f, fovRelease = 0.20f;       // -0.16 = 16 percent narrower
    public int fovTicks = 11;               // until the view is normal again

    // ================================================================ 6. picture after the pages, in big pixels
    public float[] blurSteps = {38, 34, 24, 15, 8, 3};
    public float[] splitSteps = {10, 8, 6, 5, 3, 2, 1};
    public float[] ringRadius = {16, 52, 84, 112, 134, 150, 162};
    public float[] ringPush = {17, 17, 14, 11, 8, 5, 3};
    public float ringWidth = 36;

    // ================================================================ 7. the fight, server
    public double knockback = 0.95;         // one push, at the end of the hit-stop. Vanilla hit: 0.4. Knockback enchantment and sprinting come on top
    public double reach = 3.4;              // blocks, for ImpactFrame.swing(attacker, settings, damage)
    public double arcDegrees = 50;          // to each side
    public float walkInWindUp = 0.35f;      // share of the walking speed

    // ================================================================ 8. sounds: id and volume. "" = no sound. Any id works, also "minecraft:block.anvil.land" (0.5 is loud enough)
    /** All of them together. Vanilla's own hit and crit sounds are not in it. */
    public float volume = 1;
    public String soundGather = "examplemod:impact.gather";     public float volumeGather = 0.7f;      // wind-up, only with swing
    public String soundSwing = "examplemod:impact.swing";       public float volumeSwing = 0.8f;       // the cut, only with swing
    public String soundCrack = "examplemod:impact.crack";       public float volumeCrack = 1;          // contact, sharp
    public String soundBody = "examplemod:impact.body";         public float volumeBody = 1;           // contact, low
    public String soundRing = "examplemod:impact.ring";         public float volumeRing = 0.6f;        // one tick later, metal
    public String soundDebris = "examplemod:impact.debris";     public float volumeDebris = 0.6f;      // release
    public String soundPlain = "minecraft:entity.player.attack.crit";                                   // when layeredSound is off, after a swing
    public float pitch = 1, pitchSpread = 0.06f;
    public float silenceVolume = 0.06f;     // what is left of everything in the silence. Not 0: that would stop sounds for good

    // ================================================================ 9. bodies
    public int smearCopies = 6;
    public double attackerTurnBack = 40, attackerTurnHit = 24, attackerTurnPast = 46;       // degrees
    public double attackerLeanBack = 13, attackerLeanHit = 17, attackerLeanPast = 12;
    public double attackerStepBack = 0.14, attackerStepHit = 0.30, attackerStepPast = 0.12; // blocks
    public double targetLean = 36, targetShift = 0.42;                                      // after the release: degrees back, blocks away
    public double targetFlat = 0.62, targetLow = 0.8, targetLong = 0.6;                     // in the hit: depth and height. After it: so much longer
    public double targetNod = 30;                                                           // degrees the head lags behind
    public int chipsHit = 7, chipsRelease = 16, chipsDust = 5;                              // pieces of the ground under the target
    /** Blade in the first person: x right, y up, z to the eye, then turns around x, y, z in degrees. For the right hand, the left is mirrored. */
    public double[] handBack = {0.66, -0.10, -0.92, 25, 0, -38};        // wound up, over the shoulder
    public double[] handMid = {0.60, -0.16, -0.78, -20, 20, -30};
    public double[] handHit = {0.34, -0.42, -0.70, -70, 75, 30};        // in the target
    public double[] handPast = {-0.62, -0.46, -0.70, -62, 105, 38};     // follow-through
    public double[] handFar = {-0.70, -0.64, -0.62, -50, 122, 52};
    public double[] handLow = {0.30, -0.95, -0.70, -20, 30, 10};        // on the way back to rest

    // ================================================================ 10. whose screen
    public boolean onAttackersScreen = true;
    public boolean onTargetsScreen = false;     // for a boss that hits a player. Bodies and sounds are for everybody anyway

    // ================================================================ strengths. Add your own the same way
    private static final List<ImpactSettings> ALL = new ArrayList<>();

    /** The one that was filmed in the game. For few hits: a crit, a finisher. */
    public static final ImpactSettings HEAVY = add("heavy", new ImpactSettings());

    /** For hits that come often. Short, and no pages: nobody wants a flash with every hit. */
    public static final ImpactSettings LIGHT = add("light", new ImpactSettings() {{
        pages = false;
        silence = false;
        colorSplit = false;
        power *= 0.45f;
        windUpTicks -= 2;
        pageTicks = 1;
        hitstopTicks = 3;
        knockback *= 0.6;
        chipsHit = 3;
        chipsRelease = 6;
        chipsDust = 0;
    }});

    /** A small one with pages, for now and then: every third hit, a small ability. */
    public static final ImpactSettings SMALL = add("small", new ImpactSettings() {{
        silence = false;
        power *= 0.6f;
        windUpTicks -= 2;
        pageTicks = 2;
        hitstopTicks = 3;
        knockback *= 0.7;
        lines *= 0.6f;
        chipsHit = 3;
        chipsRelease = 8;
        chipsDust = 0;
    }});

    /** Bigger and longer than HEAVY, and red. For kills and the last blow of a boss. */
    public static final ImpactSettings FINISHER = add("finisher", new ImpactSettings() {{
        accent = 0xDB211F;
        ink = 0x2B0608;
        power *= 1.4f;
        windUpTicks += 3;
        pageTicks += 2;
        hitstopTicks += 4;
        knockback *= 1.5;
        lines *= 1.3f;
        chipsRelease += 8;
    }});

    // ================================================================ what starts it by itself. null = nothing
    /** A player's vanilla melee hits: a kill goes before a crit, a crit before the rest. Abilities and your own attacks call ImpactFrame.swing or hit. */
    public static final ImpactSettings ON_CRIT = HEAVY;
    public static final ImpactSettings ON_KILL = null;
    public static final ImpactSettings ON_EVERY_HIT = null;
    /** 3: ON_EVERY_HIT means every third hit. The count starts again after a pause of so many ticks. */
    public static final int HIT_EVERY = 1, HIT_PAUSE_TICKS = 40;
    /** Only with these items in the main hand, for example Set.of("examplemod:my_sword"). Empty: with anything, also the bare hand. */
    public static final Set<String> CRIT_WEAPONS = Set.of();
    public static final Set<String> KILL_WEAPONS = Set.of();
    public static final Set<String> HIT_WEAPONS = Set.of();
    /** /impactframe heavy: one swing at whatever stands in front of you, 1 damage, for tuning. Operators only. False before a release. */
    public static final boolean TEST_COMMAND = true;

    // ================================================================ no numbers below
    public String name = "";
    int id;

    private static ImpactSettings add(String name, ImpactSettings s) {
        s.name = name;
        s.id = ALL.size();
        ALL.add(s);
        return s;
    }

    public static List<ImpactSettings> all() {
        return ALL;
    }

    static ImpactSettings byId(int id) {
        return ALL.get(id >= 0 && id < ALL.size() ? id : 0);
    }

    int windUp() {
        return anticipation ? Math.max(1, windUpTicks) : 0;
    }

    /** From the call to the contact. */
    int contact() {
        return windUp() + Math.max(1, cutTicks);
    }

    /** From the contact to the release. */
    int hold() {
        return hitstop ? Math.max(hitstopTicks, freeze || pages ? pageTicks : 0) : 0;
    }
}
