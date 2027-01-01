package com.example.examplemod.ability;

import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

/**
 * Every number, colour, sound and switch of the beam. This is the only file to edit when it should look, hit or feel different.
 * Both sides read it: change it, build, and give the same jar to server and players.
 *
 * The values beside the fields are BEAM. The other strengths, further down, are made from them.
 * 20 ticks = 1 second. Colours are 0xRRGGBB. "Steps" are one value per tick.
 */
public class BeamSettings extends AbilitySettings {
    // ================================================================ 1. colour
    public int color = 0x3D7BFF;            // one colour is enough: the four others are made from it
    public int[] shades = {};               // or five of your own, darkest first: {0x14101C, 0x3A0A2E, 0x8C1F5A, 0xF06CA0, 0xFFF0F6}

    // ================================================================ 2. the fight, server
    public float damage = 4;                // per hit. A player has 20 health
    public int hitEvery = 5;                // ticks between two hits, so 4 hits a second
    public float lastDamage = 8;            // one more at the very end, with the big push
    public boolean armor = true;            // armor protects against it. false: magic, goes through
    public int fireSeconds = 0;             // sets targets on fire
    public String[] effects = {};           // on every target: id, seconds, level. {"minecraft:poison 5 1", "minecraft:slowness 3 2"}
    public boolean pierce = true;           // goes through everybody. false: stops at the first
    public double length = 26;              // blocks
    public double width = 2.2;              // blocks. What it hits is a little thinner than what is seen
    public double push = 0.10;              // each hit moves the target so far along
    public double lastPush = 1.5;           // the throw at the end. A vanilla hit is 0.4
    public double recoil = 0.55;            // pushes the caster back at the release

    // ================================================================ 3. how long, in ticks
    public int windUpTicks = 16;            // from the call to the release
    public int fireTicks = 40;              // the ray
    public int closeTicks = 5;              // it narrows and breaks up
    public int cooldownTicks = 160;         // from the call. The item shows it too

    // ================================================================ 4. the caster
    public float walk = 0.25f;              // share of the walking speed that is left
    public float turnDegrees = 5;           // so far the ray can follow the view in one tick. 90 = at once, 2 = very heavy

    // ================================================================ 5. weight
    /** One knob, for the look only, never the damage: shake, view, blur, colour split and ring are multiplied by it. */
    public float power = 1;
    public boolean pages = true;            // one dark and one light page with speed lines at the release
    public boolean freeze = true;           // the picture stands still under them. Does nothing without pages
    public int pageTicks = 3;
    public float lines = 1;                 // speed lines on the pages. 0 = none, 1.6 = many
    public int ink = -1, paper = 0xEDE6D1;  // the two tones of the pages. ink -1 = the darkest shade of the ability
    public boolean dim = true;              // the surroundings get darker while it gathers and fires
    public float dimWindUp = 0.6f, dimFire = 0.3f;
    public boolean shake = true;
    public float shakeDegrees = 4.2f;       // the kick at the release, against the ray
    public float[] shakeSteps = {1, -0.6f, 0.75f, -0.4f, 0.35f, -0.2f, 0.12f};
    public float rumbleDegrees = 0.55f;     // while it fires
    public float leanDegrees = 2.4f;        // the view leans back while it gathers
    public boolean fovKick = true;
    public float fovWindUp = -0.12f, fovFire = 0.13f;
    public boolean blur = true, colorSplit = true, shockwave = true;
    public float[] blurSteps = {40, 34, 24, 16, 10, 6, 3};
    public float[] splitSteps = {10, 8, 6, 5, 4, 3, 2, 1};
    public float[] ringRadius = {14, 48, 84, 114, 138, 156};
    public float[] ringPush = {17, 16, 13, 10, 7, 4};
    public boolean onTargetsScreen = true;  // who is hit shakes and sees the split too. Never pages

    // ================================================================ 6. parts of the picture
    public boolean gather = true;           // the lump at the hand in the wind-up
    public boolean flash = true;            // the star at the hand at the release
    public boolean rings = true;            // rings of pressure round the ray
    public int sparks = 2;                  // jagged sparks round the ray, 0 = none
    public boolean crack = true;            // cracks under the caster and where it hits the ground
    public boolean chips = true;            // pieces of the block it hits
    public int flow = 5;                    // texels per tick that the drawing runs along the ray
    public double ownWidth = 0.85;          // thinner in the caster's own eyes, or it covers the view

    // ================================================================ 7. sounds: id and volume. "" = no sound. Any id works, also "minecraft:entity.warden.sonic_boom"
    public float volume = 1;                // all of them together
    public String soundGather = "examplemod:ability.beam.gather";   public float volumeGather = 0.8f;
    public String soundRelease = "examplemod:ability.beam.release"; public float volumeRelease = 1;
    public String soundBody = "examplemod:ability.boom";            public float volumeBody = 1;         // the low part of the release
    public String soundLoop = "examplemod:ability.beam.loop";       public float volumeLoop = 0.7f;
    public String soundHit = "examplemod:ability.hit";              public float volumeHit = 0.6f;
    public String soundEnd = "examplemod:ability.beam.end";         public float volumeEnd = 0.8f;
    public float pitch = 1;
    public boolean silence = true;          // everything drops away for the last 3 ticks before the release

    // ================================================================ strengths. Add your own the same way

    /** The one that was filmed in the game. */
    public static final BeamSettings BEAM = add("beam", new BeamSettings());

    /** A thin quick one: hardly any wind-up, no pages, for a gun or a wand that is used all the time. */
    public static final BeamSettings RAY = add("ray", new BeamSettings() {{
        damage = 3;
        lastDamage = 0;
        width = 0.7;
        ownWidth = 1;
        windUpTicks = 4;
        fireTicks = 8;
        cooldownTicks = 24;
        walk = 0.8f;
        turnDegrees = 90;
        recoil = 0.1;
        lastPush = 0.4;
        power = 0.4f;
        pages = false;
        freeze = false;
        silence = false;
        dimWindUp = 0;
        dimFire = 0;
        rings = false;
        sparks = 0;
        crack = false;
        volume = 0.6f;
        pitch = 1.3f;
    }});

    /** For a charge, as `then`: the charge was the wind-up. */
    public static final BeamSettings LOADED = add("loaded_beam", new BeamSettings() {{
        windUpTicks = 3;
        gather = false;
    }});

    // ================================================================ what starts it. From code: Ability.cast(player, BeamSettings.BEAM)
    /** Right click with an item, by its id: Map.of("examplemod:staff", BEAM). The item needs no code. */
    public static final Map<String, BeamSettings> ON_RIGHT_CLICK = Map.of();
    /** The same while sneaking, so that one item can hold two abilities. */
    public static final Map<String, BeamSettings> ON_SNEAK_RIGHT_CLICK = Map.of();
    /** A key: Map.of("r", BEAM). Players can change it under Controls. */
    public static final Map<String, BeamSettings> ON_KEY = Map.of();
    /** The key works only with one of these in the main hand: Set.of("examplemod:staff"). Empty: always. */
    public static final Set<String> KEY_ITEMS = Set.of();

    // ================================================================ no numbers below
    @Override
    AbilityCast<?> cast(LivingEntity caster) {
        return new Beam(caster, this);
    }

    @Override
    int fire() {
        return fireSeconds;
    }

    @Override
    String[] effects() {
        return effects;
    }

    @Override
    int cooldown() {
        return cooldownTicks;
    }
}
