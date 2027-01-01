package com.example.examplemod.ability;

import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

/**
 * Every number, colour, sound and switch of the dash. This is the only file to edit when it should look, hit or feel different.
 * Both sides read it: change it, build, and give the same jar to server and players.
 *
 * A short crouch, a leap through everybody in the way, a stop. Who was passed stands still with a cut hanging in the air. A moment later all the cuts
 * open at once. The values beside the fields are DASH. The other strengths, further down, are made from them.
 * 20 ticks = 1 second. Colours are 0xRRGGBB. "Steps" are one value per tick.
 */
public class DashSettings extends AbilitySettings {
    // ================================================================ 1. colour
    public int color = 0x2FC7A4;            // one colour is enough: the four others are made from it
    public int[] shades = {};               // or five of your own, darkest first

    // ================================================================ 2. the leap
    public double distance = 9;             // blocks
    public int windUpTicks = 3;             // the crouch
    public int dashTicks = 4;               // so many ticks for the whole distance. 1 = a blink
    public boolean vertical = false;        // true: also up and down, wherever the caster looks
    public boolean untouchable = true;      // nothing can hurt the caster during the leap
    public int cooldownTicks = 50;          // from the call. The item shows it too

    // ================================================================ 3. the fight, server
    public float damage = 10;               // for everybody who was passed. 0 = a dodge, nobody is held or cut
    public boolean armor = true;            // armor protects against it. false: magic, goes through
    public int fireSeconds = 0;             // sets targets on fire
    public String[] effects = {};           // on every target: id, seconds, level. {"minecraft:poison 5 1", "minecraft:slowness 3 2"}
    public double width = 2.4;              // blocks, to both sides together
    public int cutDelay = 6;                // ticks between the stop and the moment when all cuts open
    public double knockback = 0.9;          // the way of the leap. A vanilla hit is 0.4

    // ================================================================ 4. weight
    /** One knob, for the look only, never the damage: shake, view, blur, colour split and lines are multiplied by it. */
    public float power = 1;
    public boolean pages = true;            // one dark and one light page with speed lines when the cuts open. Only when somebody was hit
    public boolean freeze = true;           // the picture stands still under them. Does nothing without pages
    public int pageTicks = 3;
    public float lines = 1;                 // speed lines on the pages
    public int ink = -1, paper = 0xEDE6D1;  // the two tones of the pages. ink -1 = the darkest shade of the ability
    public float rush = 0.9f;               // speed lines over the live picture during the leap. 0 = none
    public boolean shake = true;
    public float shakeDegrees = 3.4f;       // when the cuts open
    public float[] shakeSteps = {1, -0.66f, 0.5f, -0.3f, 0.2f, -0.1f};
    public float stopDegrees = 3.2f;        // the view dips when the caster stops
    public float crouchDegrees = 2.2f;      // the view dips before the leap
    public float rollDegrees = 3;           // and rolls to one side during it
    public boolean fovKick = true;
    public float fovCrouch = -0.10f, fovLeap = 0.30f;
    public boolean blur = true, colorSplit = true, shockwave = true;
    public float[] blurSteps = {30, 26, 16, 8, 4};
    public float[] splitSteps = {9, 7, 5, 3, 2, 1};
    public float[] ringRadius = {16, 52, 84, 112, 134};
    public float[] ringPush = {15, 14, 11, 8, 5};

    // ================================================================ 5. parts of the picture
    public int ghosts = 4;                  // poses that stay behind, seen by others and from outside
    public boolean streaks = true;          // slivers along the way
    public float density = 0.75f;           // how many of them
    public boolean kickOff = true;          // ring, crack and dust where it began
    public boolean flash = true;            // a star on every cut when it opens
    public boolean cuts = true;             // the line that hangs across everybody who was passed
    public boolean chips = true;            // pieces of the ground

    // ================================================================ 6. sounds: id and volume. "" = no sound. Any id works, also "minecraft:entity.phantom.flap"
    public float volume = 1;                // all of them together
    public String soundCrouch = "examplemod:ability.dash.crouch";   public float volumeCrouch = 0.5f;
    public String soundLeap = "examplemod:ability.dash.leap";       public float volumeLeap = 0.9f;
    public String soundStop = "examplemod:ability.dash.stop";       public float volumeStop = 0.6f;
    public String soundCut = "examplemod:ability.dash.cut";         public float volumeCut = 1;          // all cuts open
    public String soundBody = "examplemod:ability.boom";            public float volumeBody = 0.7f;      // the low part of it
    public float pitch = 1;
    public boolean silence = true;          // everything drops away between the stop and the cuts, when somebody was hit

    // ================================================================ strengths. Add your own the same way

    /** The one that was filmed in the game. */
    public static final DashSettings DASH = add("dash", new DashSettings());

    /** Only a dodge: short, nobody is hurt, again after a second. */
    public static final DashSettings DODGE = add("dodge", new DashSettings() {{
        distance = 5;
        windUpTicks = 0;
        dashTicks = 3;
        cooldownTicks = 22;
        damage = 0;
        pages = false;
        power = 0.55f;
        ghosts = 2;
        density = 0.5f;
        rush = 0.5f;
        volume = 0.6f;
        pitch = 1.2f;
    }});

    // ================================================================ what starts it. From code: Ability.cast(player, DashSettings.DASH)
    /** Right click with an item, by its id: Map.of("examplemod:blade", DASH). The item needs no code. */
    public static final Map<String, DashSettings> ON_RIGHT_CLICK = Map.of();
    /** The same while sneaking, so that one item can hold two abilities. */
    public static final Map<String, DashSettings> ON_SNEAK_RIGHT_CLICK = Map.of();
    /** A key: Map.of("r", DASH). Players can change it under Controls. */
    public static final Map<String, DashSettings> ON_KEY = Map.of();
    /** The key works only with one of these in the main hand: Set.of("examplemod:blade"). Empty: always. */
    public static final Set<String> KEY_ITEMS = Set.of();

    // ================================================================ no numbers below
    @Override
    AbilityCast<?> cast(LivingEntity caster) {
        return new Dash(caster, this);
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
