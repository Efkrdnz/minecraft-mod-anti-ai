package com.example.examplemod.boss;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Every number, colour, sound and attack of every boss. This is the only file to edit when a fight should be easier, longer or different.
 * Both sides read it: change it, build, and give the same jar to server and players.
 *
 * The values beside the fields are a plain boss. Each boss further down changes what it wants to have otherwise.
 * 20 ticks = 1 second. Damage and health are half hearts, on Normal; vanilla makes damage smaller on Easy and greater on Hard.
 * Colours are 0xRRGGBB. A list with one value per phase may be shorter than the phases: the last value then counts for the rest.
 */
public class BossSettings {
    // ================================================================ 1. one knob for all of it
    /** 1 = as built. 0.8 = easier: a fifth less damage, a quarter more time to react and to rest. 1.25 = harder. Health stays. */
    public float difficulty = 1;

    // ================================================================ 2. the body
    public float health = 300;                  // hits to kill = health / damage of the expected weapon. Diamond sword 7, at most 1024
    public float healthPerPlayer = 0.6f;        // for each further player in the arena, 0.6 = plus 60 percent
    public float armor = 4;
    public float damage = 1;                    // times the damage of every attack
    public boolean onlyPlayersHurt = true;      // lava, falling, suffocating, golems do nothing to it
    public float turnDegrees = 9;               // how fast it turns, per tick

    // ================================================================ 3. rhythm
    public float warning = 1;                   // times the warning of every attack. 1.3 = everything is announced longer
    public float rest = 1;                      // times the pause between attacks and the open time after them
    public int introTicks = 60;                 // from waking up to the first attack. It cannot be hurt in it

    // ================================================================ 4. phases
    public float[] phaseAt = {0.5f};            // health at which the next phase begins. {0.66f, 0.33f} = three phases, {} = one
    public float[] phaseSpeed = {0.25f, 0.30f}; // walking speed. A player walks about 0.22 and sprints 0.28 on this scale
    public int[] phasePause = {30, 22};         // ticks between two attacks
    public float[] phaseEdge = {0, 0, 4};       // so many blocks of the outer arena burn (freeze, ...) for the whole phase
    public int phaseTicks = 50;                 // the change itself. It cannot be hurt in it
    public float phasePush = 5;                 // blocks around it from which players are pushed back at the change

    // ================================================================ 5. arena
    public float arenaRadius = 16;              // around the place where it was summoned. Whoever is outside is not in the fight
    public float wakeRadius = 9;                // it wakes when a player in survival comes so near
    public boolean rim = true;                  // thin line on the ground along the border
    public String wall = "";                    // block that rises along the border and goes again afterwards, "minecraft:packed_ice". "" = no wall
    public int wallHeight = 4;
    public String pillar = "";                  // block for pillars inside, "" = none. A charge that runs into one breaks it and stuns the boss
    public int pillars = 4;
    public int pillarHeight = 4;
    public int resetTicks = 200;                // nobody alive in the arena for so long: healed, phase 1, asleep, blocks back

    // ================================================================ 6. stunned: by a pillar, or by a shield (Attack.shieldStuns)
    public int stunTicks = 50;
    public float stunDamage = 1.25f;            // it takes so much more while it is stunned
    public int stunRest = 200;                  // so long a shield cannot stun it again

    // ================================================================ 7. warnings on the ground
    public String pattern = "cracks";           // textures/boss/pattern/<name>.png: cracks, frost, embers, runes
    public int markDark = 0x2A1A14;             // filling
    public int markMid = 0x8C3B1E;
    public int markLight = 0xF0A03C;            // border
    public int markHot = 0xFFF0B8;              // right before the hit, and the hit
    public float shake = 1;                     // camera when something heavy lands near. 0 = none

    // ================================================================ 8. health bar
    public String bar = "stone";                // textures/boss/bar/<name>.png: stone, frost, ember
    public int nameColor = 0xFFFFFF;

    // ================================================================ 9. sounds: any id. "" = none
    public String soundWake = "minecraft:entity.ravager.roar";
    public String soundPhase = "minecraft:entity.ravager.roar";
    public String soundDeflect = "minecraft:block.anvil.land";      // hit while it cannot be hurt
    public String soundStun = "minecraft:entity.ravager.stunned";
    public String soundFall = "minecraft:entity.iron_golem.death";  // last blow
    public String soundIdle = "minecraft:entity.ravager.ambient";
    public String soundHurt = "minecraft:entity.iron_golem.hurt";
    public String soundStep = "minecraft:entity.iron_golem.step";
    public float volume = 1;
    public float pitch = 0.8f;                  // of its voice. Lower = bigger

    // ================================================================ 10. the end
    public int deathTicks = 80;                 // from the last blow to the loot
    public int xp = 100;                        // what it drops besides: the loot table of the entity

    // ================================================================ 11. only for a GeckoLib model with animations of its own. "" = the kit's pose
    public String clipIdle = "", clipWalk = "";         // "animation.frost_giant.walk"
    public String clipWait = "", clipIntro = "", clipPhase = "", clipStun = "", clipFall = "";

    /** The attacks of this boss, in the order in which they were added. */
    public final Map<String, Attack> attacks = new LinkedHashMap<>();

    // ================================================================ one attack
    /** Where the area of an attack is. */
    public enum At {
        SELF,           // around the boss. An ARC or LINE starts at it
        AHEAD,          // Attack.ahead blocks in front of it
        TARGET,         // where the target stands when the mark appears
        PLAYERS,        // one for each player, and then more near them until there are Attack.count
        ARENA           // scattered over the arena, at least one at a player
    }

    public enum Shape { CIRCLE, ARC, LINE }

    /** What the boss itself does. */
    public enum Move { STAY, CHARGE, LEAP }

    public static class Attack {
        // ---- the area. It is painted on the ground and it is what hurts, to the pixel
        public Shape shape = Shape.CIRCLE;
        public At at = At.SELF;
        public float size = 5;                  // radius, or length of a LINE
        public float inner = 0;                 // nothing happens nearer than this: stand close to it
        public float degrees = 120;             // of an ARC
        public float width = 3;                 // of a LINE
        public float ahead = 3;
        public float height = 3;                // blocks above the ground it still reaches. 16 = also on a tower: every boss needs one such attack
        public int count = 1;                   // for PLAYERS and ARENA. Also LINEs: a fan of so many
        public int every = 0;                   // ticks between two of them
        public Move move = Move.STAY;           // CHARGE runs along its LINE, LEAP jumps to the middle of its CIRCLE

        // ---- time, in ticks
        public int aim = 8;                     // it winds up and still turns with you. No mark yet
        public int warn = 20;                   // the mark is there, nothing moves any more. Then the hit. In the game: warn * warning / difficulty, at least 10
        public int travel = 0;                  // so long the hit runs from the start to the far end. 0 = everywhere at once
        public int recover = 30;                // afterwards it stands still and is open. The reward for getting out
        public int stay = 0;                    // so long the ground goes on hurting
        public int cooldown = 100;

        // ---- when
        public float weight = 1;                // 2 = twice as often as the others
        public float minRange = 0, maxRange = 6;// blocks from the boss to the target
        public int[] phases = {};               // {2, 3} = only in these. {} = in all
        public String then = "";                // name of the attack that follows at once, hit or not. recover does not count then
        public int thenFrom = 1;                // from this phase on
        public boolean thenOnHit = false;       // it follows only if somebody was hit

        // ---- what it does
        public float damage = 10;
        public float stayDamage = 3;            // every 10 ticks on ground that goes on hurting
        public float knockback = 1;             // away from the boss, or from the middle of a mark that lies elsewhere
        public float pullTo = -1;               // 3 = drags who is hit to 3 blocks before the boss, from any distance. Then knockback and lift do not count. -1 = no
        public float lift = 0.25f;
        public boolean jump = false;            // with travel: who is in the air when it passes is not hit
        public boolean shield = true;           // a raised shield stops it
        public boolean shieldStuns = false;     // and stuns the boss
        public String effect = "";              // "minecraft:slowness"
        public int effectTicks = 60, effectLevel = 1;
        public int fireTicks = 0;
        public String adds = "";                // one of these mobs comes out of each mark: "minecraft:husk", your own. Undead ones but husks burn in the sun
        public int maxAdds = 4;

        // ---- how it looks and sounds
        public String pose = "raise";           // raise, sweep, stomp, charge, leap, point, throw, roar: see BossPose
        public String pieces = "ground";        // what is thrown up in the hit: the ground itself, a block id, or "" for nothing
        public float piecesHigh = 0.5f;         // blocks. 1.5 with ice or dripstone = spikes
        public float piecesMany = 0.4f;         // share of the ground that is thrown up
        public String falls = "";               // block that falls on each mark and lands with the hit
        public String thrown = "";              // block that flies from the boss to each mark and lands with the hit. With a chain: what hangs at its end
        public String chain = "";               // for a LINE with travel: links of this block run out with the hit and back again, "minecraft:chain"
        public String pattern = "";             // another pattern than the boss's own
        public float shake = 1;
        public String soundWarn = "minecraft:entity.ravager.attack";     // give each attack its own: players hear it before they look. An id that does not exist is silent
        public String soundHit = "minecraft:entity.generic.explode";
        public float volumeWarn = 1, volumeHit = 0.7f, pitchWarn = 0.7f, pitchHit = 0.8f;

        // ---- only for a GeckoLib model with animations of its own
        public String clip = "";                // "animation.frost_giant.slam". "" = the kit's pose
        public float clipHit = 1;               // second of the clip in which it hits. The kit stretches the clip so that it fits warn

        // ---- your own code, on the server. null = nothing
        public Consumer<BossMob> onStart;
        public BiConsumer<BossMob, Vec3> onStrike;          // with the middle of the mark. Once for each mark
        public BiConsumer<BossMob, LivingEntity> onHit;

        public String name = "";                // set by attack(name, ...)
        int index;

        public boolean in(int phase) {
            if (phases.length == 0) return true;
            for (int p : phases) if (p == phase) return true;
            return false;
        }
    }

    // ================================================================ the ground that burns in a late phase, see phaseEdge
    public Attack edge = new Attack() {{
        index = -1;
        warn = 60;
        damage = 0;
        stayDamage = 3;
        height = 2;
        pieces = "";
        soundWarn = "minecraft:block.fire.ambient";
        soundHit = "";
    }};

    // ================================================================ a small mob that a boss calls, see Attack.adds. install.py --helper makes one
    public static class Helper {
        public float health = 8;
        public float damage = 3;
        public float armor = 0;
        public float speed = 0.28f;             // a zombie has 0.23
        public String soundIdle = "", soundHurt = "minecraft:entity.silverfish.hurt", soundFall = "minecraft:entity.silverfish.death";
        public float pitch = 1;
    }

    private static final List<BossSettings> ALL = new ArrayList<>();

    // ================================================================ BOSSES. install.py --boss puts new ones here

    // ================================================================ no numbers below
    /** For the command /boss. False before a release. */
    public static final boolean TEST_COMMAND = true;

    public String name = "";
    int id;

    /** Adds an attack, or changes one that is there. */
    protected final void attack(String name, Attack a) {
        a.name = name;
        a.index = attacks.containsKey(name) ? attacks.get(name).index : attacks.size();
        attacks.put(name, a);
    }

    public static BossSettings add(String name, BossSettings s) {
        s.name = name;
        s.id = ALL.size();
        ALL.add(s);
        for (Attack a : s.attacks.values()) {
            if (!a.then.isEmpty() && !s.attacks.containsKey(a.then)) throw new IllegalStateException("Boss " + name + ": " + a.name + ".then names no attack: " + a.then);
        }
        return s;
    }

    public static List<BossSettings> all() {
        return ALL;
    }

    static BossSettings byId(int id) {
        return ALL.get(id >= 0 && id < ALL.size() ? id : 0);
    }

    /** -1 is the edge. */
    Attack attack(int index) {
        for (Attack a : attacks.values()) if (a.index == index) return a;
        return edge;
    }

    public int phases() {
        return phaseAt.length + 1;
    }

    static float per(float[] list, int phase) {
        return list.length == 0 ? 0 : list[Math.min(phase, list.length) - 1];
    }

    static int per(int[] list, int phase) {
        return list.length == 0 ? 0 : list[Math.min(phase, list.length) - 1];
    }

    // what difficulty, warning, rest and damage make of a number
    /** Real ticks of the warning. Also for your own renderer. */
    public int warn(Attack a) {
        return Math.max(10, Math.round(a.warn * warning / difficulty));
    }

    int recover(Attack a) {
        return Math.round(a.recover * rest / difficulty);
    }

    int pause(int phase) {
        return Math.round(per(phasePause, phase) * rest / difficulty);
    }

    float hurts(float amount) {
        return amount * damage * difficulty;
    }
}
