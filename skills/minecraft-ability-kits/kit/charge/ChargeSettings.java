package com.example.examplemod.ability;

import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

/**
 * Every number, colour, sound and switch of the charge. This is the only file to edit when it should look, hit or feel different.
 * Both sides read it: change it, build, and give the same jar to server and players.
 *
 * Hold the button and the force grows in three stages. Let go and a wall of it runs ahead over the ground. With `then` it can load any other ability
 * instead. The values beside the fields are CHARGE. The other strengths, further down, are made from them.
 * 20 ticks = 1 second. Colours are 0xRRGGBB. "Steps" are one value per tick. Lists of three belong to the three stages.
 */
public class ChargeSettings extends AbilitySettings {
    // ================================================================ 1. colour
    public int color = 0xFF7A2E;            // one colour is enough: the four others are made from it
    public int[] shades = {};               // or five of your own, darkest first

    // ================================================================ 2. holding
    public int[] stageTicks = {10, 16, 20}; // ticks until stage 1, then from 1 to 2, from 2 to 3. A tap always gives stage 1
    public int holdTicks = 60;              // so long it can be kept at the full stage, then it goes off by itself. 0 = as long as they like
    public int swingTicks = 2;              // from letting go to the blow
    public int cooldownTicks = 60;          // from letting go. The item shows it too

    // ================================================================ 3. the fight, server
    public float[] damage = {5, 10, 18};    // once for each target. A player has 20 health
    public boolean armor = true;            // armor protects against it. false: magic, goes through
    public double[] reach = {5, 8, 12};     // blocks
    public double[] width = {3, 4.5, 6.5};  // blocks, at the far end
    public double[] thrown = {0.7, 1.3, 2.1};   // away and up. A vanilla hit is 0.4
    public int fireSeconds = 0;             // sets targets on fire
    public String[] effects = {};           // on every target: id, seconds, level. {"minecraft:poison 5 1", "minecraft:slowness 3 2"}
    public double speed = 1.25;             // blocks the wall runs in one tick
    /** Another ability that goes off instead of the wall, for example BeamSettings.LOADED: then this is only the loading of it. */
    public AbilitySettings then = null;     // needs hardly a wind-up of its own: BeamSettings.LOADED
    public float[] thenStrength = {0.6f, 1, 1.6f};      // for the three stages: times the damage and the push of that ability. A beam also gets thinner or thicker

    // ================================================================ 4. the caster
    public float walk = 0.45f;              // share of the walking speed that is left while holding
    public double recoil = 0.35;            // pushes the caster back at the full stage, less below

    // ================================================================ 5. weight
    /** One knob, for the look only, never the damage: shake, view, blur, colour split and ring are multiplied by it. */
    public float power = 1;
    public float[] stagePower = {0.4f, 0.75f, 1.15f};   // and by this
    public int pagesFrom = 3;               // one dark and one light page with speed lines, from this stage on. 4 = never
    public boolean freeze = true;           // the picture stands still under them. Does nothing without pages
    public int pageTicks = 3;
    public float lines = 1;                 // speed lines on the pages
    public int ink = -1, paper = 0xEDE6D1;  // the two tones of the pages. ink -1 = the darkest shade of the ability
    public float dim = 0.62f;               // the surroundings get darker with every stage, so dark at the last. 0 = not at all
    public boolean shake = true;
    public float shakeDegrees = 4.4f;       // the kick at the blow
    public float[] shakeSteps = {1, -0.62f, 0.7f, -0.36f, 0.3f, -0.16f, 0.1f};
    public float rumbleDegrees = 0.35f;     // while it is held at the full stage, less below
    public float leanDegrees = 2.2f;        // the view leans back while it is held
    public boolean fovKick = true;
    public float fovHold = -0.17f, fovBlow = 0.24f;
    public boolean blur = true, colorSplit = true, shockwave = true;
    public float[] blurSteps = {30, 18, 9, 5, 2};
    public float[] splitSteps = {10, 8, 6, 4, 3, 2, 1};
    public float[] ringRadius = {14, 50, 86, 116, 140};
    public float[] ringPush = {17, 16, 12, 8, 5};
    public boolean onTargetsScreen = true;  // who is hit shakes and sees the split too. Never pages

    // ================================================================ 6. parts of the picture
    public boolean flash = true;            // the star at the hand at the blow
    public boolean lump = true;             // what gathers at the hand
    public boolean pull = true;             // a ring closes in and dust rises at every stage
    public boolean wall = true;             // the wall that runs ahead
    public boolean rings = true;            // rings of pressure at the blow
    public boolean cracks = true;           // the ground opens under the caster and along the way
    public boolean chips = true;            // pieces of the ground

    // ================================================================ 7. sounds: id and volume. "" = no sound. Any id works, also "minecraft:entity.warden.sonic_charge"
    public float volume = 1;                // all of them together
    public String soundLoop = "examplemod:ability.charge.loop";     public float volumeLoop = 0.55f;
    public String soundStage = "examplemod:ability.charge.stage";   public float volumeStage = 0.7f;     // higher at every stage
    public String soundBlow = "examplemod:ability.charge.blow";     public float volumeBlow = 1;
    public String soundBody = "examplemod:ability.boom";            public float volumeBody = 1;         // the low part of the blow
    public String soundHit = "examplemod:ability.hit";              public float volumeHit = 0.8f;
    public float pitch = 1;
    public boolean silence = true;          // everything drops away between letting go and the blow

    // ================================================================ strengths. Add your own the same way

    /** The one that was filmed in the game. */
    public static final ChargeSettings CHARGE = add("charge", new ChargeSettings());

    /** Quick and small, for a fist or a dagger. */
    public static final ChargeSettings JAB = add("jab", new ChargeSettings() {{
        stageTicks = new int[]{5, 8, 10};
        damage = new float[]{3, 5, 8};
        reach = new double[]{3, 4.5, 6};
        width = new double[]{2, 2.4, 3};
        thrown = new double[]{0.5, 0.8, 1.2};
        cooldownTicks = 30;
        power = 0.6f;
        pagesFrom = 4;
        walk = 0.8f;
        dim = 0.3f;
        volume = 0.7f;
        pitch = 1.25f;
    }});

    // ================================================================ what starts it. From code: Ability.cast(player, ChargeSettings.CHARGE), it then loads fully
    /** Right click with an item, by its id: Map.of("examplemod:gauntlet", CHARGE). The item needs no code. */
    public static final Map<String, ChargeSettings> ON_RIGHT_CLICK = Map.of();
    /** The same while sneaking, so that one item can hold two abilities. */
    public static final Map<String, ChargeSettings> ON_SNEAK_RIGHT_CLICK = Map.of();
    /** A key: Map.of("r", CHARGE). Players can change it under Controls. */
    public static final Map<String, ChargeSettings> ON_KEY = Map.of();
    /** The key works only with one of these in the main hand: Set.of("examplemod:gauntlet"). Empty: always. */
    public static final Set<String> KEY_ITEMS = Set.of();

    // ================================================================ no numbers below
    @Override
    AbilityCast<?> cast(LivingEntity caster) {
        return new Charge(caster, this);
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

    /** 0 = not even the first stage, 3 = full. */
    int stage(int ticks) {
        int n = 0;
        while (n < 3 && ticks >= stageTicks[n]) ticks -= stageTicks[n++];
        return n;
    }

    /** Ticks from the blow until the wall runs: it waits for the pages, or nobody would see it start. */
    int wait(int stage) {
        return pageTicks > 0 && stage >= pagesFrom ? pageTicks : 0;
    }

    int full() {
        return stageTicks[0] + stageTicks[1] + stageTicks[2];
    }
}
