package com.example.examplemod.ability;

import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

/**
 * Every number, colour, sound and switch of the domain. This is the only file to edit when it should look, hit or feel different.
 * Both sides read it: change it, build, and give the same jar to server and players.
 *
 * The place in one sentence: a black lake under a broken moon, with dead reeds that all lean one way. It spreads over the ground, falls shut above,
 * holds everybody in, and strikes up out of the water again and again. The values beside the fields are DOMAIN.
 * 20 ticks = 1 second. Colours are 0xRRGGBB. "Steps" are one value per tick.
 */
public class DomainSettings extends AbilitySettings {
    // ================================================================ 1. colour
    public int color = 0x8E5BE8;            // moon, water light, strikes. The four others are made from it
    public int[] shades = {};               // or five of your own, darkest first
    public float night = 0.55f;             // how dark sky, water and shell are against the strikes. 0 = like them, 0.8 = nearly black

    // ================================================================ 2. the place
    public double radius = 12;              // blocks. 10 to 15 looks best. Flat ground, 3 blocks up or down at the most
    public int windUpTicks = 18;            // the pose before it begins
    public int closeTicks = 26;             // until the sky is shut
    public int lastsTicks = 240;            // from the moment it is shut
    public int cooldownTicks = 900;         // from the call. The item shows it too
    public boolean holdsIn = true;          // nobody who is hit by it can leave before it ends
    public boolean endsWithCaster = true;   // breaks when the caster dies or leaves the dimension

    // ================================================================ 3. the fight, server
    public float damage = 4;                // each strike, for every enemy inside. A player has 20 health
    public int strikeEvery = 30;            // ticks between two strikes
    public int warnTicks = 9;               // so long the water boils under a target before it is struck. The strike does not miss
    public float lastDamage = 10;           // one more when it breaks
    public boolean armor = false;           // true: armor protects against it. false: magic, goes through
    public int fireSeconds = 0;             // sets targets on fire
    public String[] effects = {};           // on every target: id, seconds, level. {"minecraft:poison 5 1", "minecraft:slowness 3 2"}
    public double lift = 0.55;              // a strike throws up so hard. A vanilla hit is 0.4
    public int slow = 2;                    // Slowness for enemies inside: 0 = none, 1 = I, 2 = II
    public int casterStrength = 1;          // Strength for the caster inside: 0 = none

    // ================================================================ 4. the caster
    public float walk = 0;                  // share of the walking speed that is left during the pose

    // ================================================================ 5. weight
    /** One knob, for the look only, never the damage: shake, view, blur, colour split and ring are multiplied by it. */
    public float power = 1;
    public boolean pages = true;            // one dark and one light page with speed lines when it falls shut, and when it breaks. Caster only
    public boolean freeze = true;           // the picture stands still under them. Does nothing without pages
    public int pageTicks = 4;
    public float lines = 1;                 // speed lines on the pages
    public int ink = -1, paper = 0xEDE6D1;  // the two tones of the pages. ink -1 = the darkest shade of the ability
    public float dim = 0.5f;                // the surroundings get darker during the pose
    public boolean shake = true;            // for everybody inside
    public float shakeDegrees = 3.6f;       // when it falls shut and when it breaks. A strike has a third of it
    public float[] shakeSteps = {1, -0.7f, 0.6f, -0.45f, 0.32f, -0.2f, 0.12f, -0.06f};
    public float rumbleDegrees = 1.1f;      // while it closes and while it breaks
    public float leanDegrees = 1.6f;        // the view leans back during the pose
    public boolean fovKick = true;
    public float fovPose = -0.16f, fovShut = 0.18f;
    public boolean blur = true, colorSplit = true, shockwave = true;
    public float[] blurSteps = {34, 28, 18, 10, 5};
    public float[] splitSteps = {10, 8, 6, 4, 3, 2, 1};
    public float[] ringRadius = {14, 46, 80, 110, 136};
    public float[] ringPush = {16, 15, 12, 8, 5};

    // ================================================================ 6. parts of the picture
    public boolean flash = true;            // a star at every strike
    public boolean floor = true;            // the water over the real ground
    public boolean sky = true;              // moon and night inside, the dark shell outside
    public int reeds = 11;                  // clumps of dead reeds round the edge, 0 = none
    public boolean ash = true;              // flakes that sink slowly
    public boolean ripples = true;          // rings on the water where somebody moves

    // ================================================================ 7. sounds: id and volume. "" = no sound. Any id works, also "minecraft:ambient.cave"
    public float volume = 1;                // all of them together
    public String soundPose = "examplemod:ability.domain.pose";     public float volumePose = 0.8f;
    public String soundSpread = "examplemod:ability.domain.spread"; public float volumeSpread = 0.9f;
    public String soundShut = "examplemod:ability.domain.shut";     public float volumeShut = 1;
    public String soundLoop = "examplemod:ability.domain.loop";     public float volumeLoop = 0.5f;
    public String soundStrike = "examplemod:ability.domain.strike"; public float volumeStrike = 0.8f;
    public String soundHit = "examplemod:ability.hit";              public float volumeHit = 0.6f;
    public String soundBreak = "examplemod:ability.domain.break";   public float volumeBreak = 1;
    public String soundBody = "examplemod:ability.boom";            public float volumeBody = 1;         // the low part of shut and break
    public float pitch = 1;
    public boolean silence = true;          // everything drops away just before it falls shut

    // ================================================================ strengths. Add your own the same way

    /** The one that was filmed in the game. */
    public static final DomainSettings DOMAIN = add("domain", new DomainSettings());

    // ================================================================ what starts it. From code: Ability.cast(player, DomainSettings.DOMAIN)
    /** Right click with an item, by its id: Map.of("examplemod:bell", DOMAIN). The item needs no code. */
    public static final Map<String, DomainSettings> ON_RIGHT_CLICK = Map.of();
    /** The same while sneaking, so that one item can hold two abilities. */
    public static final Map<String, DomainSettings> ON_SNEAK_RIGHT_CLICK = Map.of();
    /** A key: Map.of("r", DOMAIN). Players can change it under Controls. */
    public static final Map<String, DomainSettings> ON_KEY = Map.of();
    /** The key works only with one of these in the main hand: Set.of("examplemod:bell"). Empty: always. */
    public static final Set<String> KEY_ITEMS = Set.of();

    // ================================================================ no numbers below
    @Override
    AbilityCast<?> cast(LivingEntity caster) {
        return new Domain(caster, this);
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

    /** Ticks from the call until it is shut, and until it breaks. */
    int shut() {
        return windUpTicks + closeTicks;
    }

    int breaks() {
        return shut() + lastsTicks;
    }
}
