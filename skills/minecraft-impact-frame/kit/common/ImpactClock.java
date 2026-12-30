package com.example.examplemod.impact;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Client. One blow on one clock, in ticks: t since the call, u since the contact, v since the release.
 *
 * <pre>
 *  t 0          wind-up. Silence begins 3 ticks before the contact
 *  t windUp     the cut
 *  u 0          contact: still picture, dark page, light page
 *  u pageTicks  the picture is live: shake, FOV, blur, split and ring begin here, at full strength
 *  u hitstop    release (v 0): push, stretch, follow-through, then everything loose
 * </pre>
 *
 * No numbers to tune here: they are in ImpactSettings. Nothing touches the game's tick.
 */
public final class ImpactClock {
    private static final double LATE = 1.5;                              // so long the blade waits for the server's word
    private static final int GONE = 22;                                  // ticks after the release

    static final class Blow {
        final ImpactSettings s;
        final int attacker, seed;
        final double start;
        final boolean woundUp;
        double contact = -1;                                             // below 0: nothing hit yet
        Vec3 at = Vec3.ZERO, way = new Vec3(1, 0, 0);
        boolean told, quiet, swung;
        final Set<Integer> targets = new HashSet<>();
        private int lastSound = -1;

        Blow(ImpactSettings s, int attacker, double start, boolean woundUp, int seed) {
            this.s = s;
            this.attacker = attacker;
            this.start = start;
            this.woundUp = woundUp;
            this.seed = seed;
        }

        boolean landed() {
            return contact >= 0;
        }

        double t() {
            return time() - start;
        }

        /** Below 0 before the contact. */
        double u() {
            return landed() ? time() - contact : -1;
        }

        /** Below 0 before the release. A miss goes on by itself. */
        double v() {
            return landed() ? u() - s.hold() : t() - s.contact() - LATE;
        }

        boolean mine() {
            LocalPlayer player = Minecraft.getInstance().player;
            return player != null && player.getId() == attacker;
        }

        private boolean onMyScreen() {
            LocalPlayer player = Minecraft.getInstance().player;
            return player != null && (s.onAttackersScreen && player.getId() == attacker || s.onTargetsScreen && targets.contains(player.getId()));
        }
    }

    private static final List<Blow> BLOWS = new ArrayList<>();
    private static long ticks;
    private static float partial;
    private static long lastPages = Long.MIN_VALUE / 2;
    private static boolean pagesAllowed;

    private ImpactClock() {
    }

    static double time() {
        return ticks + partial;
    }

    /** The blow of the player at this screen, or null. */
    static Blow own() {
        for (Blow b : BLOWS) if (b.mine()) return b;
        return null;
    }

    /** The blow that this screen shows: the player's own, or one that hits them. */
    static Blow shown() {
        for (Blow b : BLOWS) if (b.mine() && b.onMyScreen()) return b;
        for (Blow b : BLOWS) if (b.onMyScreen()) return b;
        return null;
    }

    static Blow of(Entity attacker) {
        for (Blow b : BLOWS) if (b.attacker == attacker.getId()) return b;
        return null;
    }

    static Blow on(Entity target) {
        for (Blow b : BLOWS) if (b.landed() && b.targets.contains(target.getId())) return b;
        return null;
    }

    static void clear() {
        BLOWS.clear();
        ImpactSounds.loud();
    }

    // ---------------------------------------------------------------- what the server says

    public static void received(ImpactPacket p) {
        ImpactSettings s = ImpactSettings.byId(p.settings());
        if (p.kind() == ImpactPacket.WIND_UP) {
            Blow swing = new Blow(s, p.attacker(), time(), s.anticipation, p.seed());
            swing.swung = true;
            begin(swing);
            return;
        }
        Blow b = null;
        for (Blow x : BLOWS) if (x.attacker == p.attacker()) b = x;
        if (p.kind() == ImpactPacket.ALSO) {
            if (b != null) b.targets.add(p.target());
            return;
        }
        if (b == null || b.landed() || b.s != s || b.v() > 0) {          // a hit without a swing: the blow begins at the contact
            b = new Blow(s, p.attacker(), time() - s.contact(), false, p.seed());
            begin(b);
        }
        b.targets.add(p.target());
        b.at = p.at();
        b.way = p.way();
        b.told = true;
        // The swing began between two ticks, so its last tick may not be full yet. Waiting for the next one would show the red of the hurt target first.
        if (b.t() >= b.s.contact() - 1) land(b);
    }

    private static void begin(Blow b) {
        BLOWS.removeIf(x -> x.attacker == b.attacker);
        BLOWS.add(b);
    }

    private static void land(Blow b) {
        b.contact = time();                                              // not the last whole tick: the dark page would lose what is gone of it
        ImpactSounds.loud();
        sounds(b);
        if (shown() != b) return;
        pagesAllowed = b.s.pages && !Minecraft.getInstance().options.hideLightningFlash().get()
                && (ticks - lastPages >= b.s.flashGapTicks || ticks < lastPages);
        if (pagesAllowed) lastPages = ticks;
        ImpactScreen.reset();
    }

    // ---------------------------------------------------------------- the clock

    /** At the start of every frame. */
    public static void frame(float realPartial) {
        if (!Minecraft.getInstance().isPaused()) partial = realPartial;
    }

    /** At the end of every client tick. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            clear();
            return;
        }
        if (mc.isPaused()) {
            ImpactSounds.loud();
            return;
        }
        ticks++;
        partial = 0;
        BLOWS.removeIf(b -> b.v() > GONE || mc.level.getEntity(b.attacker) == null);
        for (Blow b : BLOWS) {
            if (b.told && !b.landed() && b.t() >= b.s.contact() - 0.05) land(b);
            sounds(b);
            if (b.landed() && b.v() < 0) {                               // who dies of it falls over after the release
                for (int id : b.targets) if (mc.level.getEntity(id) instanceof LivingEntity e && e.deathTime > 0) e.deathTime = 0;
            }
        }
        Blow own = own();
        if (own == null || !own.quiet || own.landed() || own.t() > own.s.contact() + LATE) ImpactSounds.loud();
    }

    /** 0 = none, 1 = dark page, 2 = light page, 3 = no flash wanted: only the trail of the blade gets the accent. */
    static int page() {
        Blow b = shown();
        if (b == null || b.u() < 0 || b.u() >= b.s.pageTicks) return 0;
        if (!pagesAllowed) return b.s.freeze && b.mine() ? 3 : 0;
        return b.u() < b.s.pageTicks / 2.0 == b.s.lightFirst ? 2 : 1;
    }

    static boolean frozen() {
        Blow b = shown();
        return b != null && b.s.freeze && b.u() >= 0 && b.u() < b.s.pageTicks;
    }

    /** Ticks since the picture is live again, or below 0. */
    static double live(Blow b) {
        if (!b.landed()) return -1;
        return b.u() - (b.s.freeze || pagesAllowed ? b.s.pageTicks : 0);
    }

    /** For other effects of the mod: true while they should not get older, so that a slash stands still in the hit-stop too. */
    public static boolean holdsEffects() {
        Blow b = own();
        return b != null && b.landed() && b.v() < 0;
    }

    // ---------------------------------------------------------------- sound and chips, one step per tick

    private static void sounds(Blow b) {
        int u = b.landed() ? (int) Math.floor(b.u() + 0.05) : -1;
        int step = u >= 0 ? 100 + u : Math.min(99, (int) Math.floor(b.t() + 0.05));
        int from = u >= 0 ? Math.max(100, b.lastSound + 1) : b.lastSound + 1;
        b.lastSound = Math.max(step, b.lastSound);
        for (int i = from; i <= step; i++) sound(b, i);
    }

    private static void sound(Blow b, int step) {
        ImpactSettings s = b.s;
        Entity who = Minecraft.getInstance().level.getEntity(b.attacker);
        if (who == null) return;
        Vec3 hand = who.position().add(0, 1.2, 0);
        boolean silence = step < 100 && b.mine() && s.silence && somethingAhead(who, s);
        if (step == 0 && b.woundUp) ImpactSounds.play(s, s.soundGather, hand, s.volumeGather, b.seed);
        if (step == Math.max(0, s.windUp() - (silence ? 4 : 1))) ImpactSounds.play(s, s.soundSwing, hand, s.volumeSwing, b.seed);
        if (step == s.contact() - 3 && silence) {
            b.quiet = true;
            ImpactSounds.quiet(s);
        }
        int release = 100 + s.hold();
        if (s.secondary) {
            if (step == 100) chips(b, s.chipsHit, false);
            if (step == release) chips(b, s.chipsRelease, false);
            if (step == release + 1 || step == release + 2) chips(b, s.chipsDust, true);
        }
        if (step == 100 && !s.layeredSound && b.swung) ImpactSounds.play(s, s.soundPlain, b.at, 1, b.seed);
        if (!s.layeredSound) return;
        if (step == 100) {
            ImpactSounds.play(s, s.soundCrack, b.at, s.volumeCrack, b.seed);
            ImpactSounds.play(s, s.soundBody, b.at, s.volumeBody, b.seed);
        }
        if (step == 101) ImpactSounds.play(s, s.soundRing, b.at, s.volumeRing, b.seed);
        if (step == 100 + Math.max(2, s.hold())) ImpactSounds.play(s, s.soundDebris, b.at, s.volumeDebris, b.seed);
    }

    private static boolean somethingAhead(Entity who, ImpactSettings s) {
        Vec3 look = Vec3.directionFromRotation(0, who.getYRot());
        return !who.level().getEntitiesOfClass(LivingEntity.class, who.getBoundingBox().inflate(s.reach), e -> e != who && e.isAlive()
                && e.distanceTo(who) < s.reach && e.position().subtract(who.position()).multiply(1, 0, 1).normalize().dot(look) > 0.6).isEmpty();
    }

    /** Pieces of the ground under the target, most of them the way the blade went. */
    private static void chips(Blow b, int count, boolean dust) {
        Minecraft mc = Minecraft.getInstance();
        BlockState ground = mc.level.getBlockState(BlockPos.containing(b.at.x, b.at.y - 1.6, b.at.z));
        if (ground.isAir()) return;
        RandomSource r = mc.level.getRandom();
        for (int i = 0; i < count; i++) {
            // asked of the engine directly, because BLOCK particles ignore the speed that addParticle passes on
            var chip = mc.particleEngine.createParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), b.at.x + (r.nextDouble() - 0.5) * 0.7,
                    b.at.y - (dust ? 1 : 0.2) + (r.nextDouble() - 0.5) * 0.6, b.at.z + (r.nextDouble() - 0.5) * 0.7, 0, 0, 0);
            if (chip == null) continue;                                  // the game's Particles option
            double strong = 0.04 + 0.34 * r.nextDouble() * r.nextDouble();     // a few fly far, most drop near
            chip.setParticleSpeed(b.way.x * strong + (r.nextDouble() - 0.5) * 0.14, 0.08 + r.nextDouble() * 0.26, b.way.z * strong + (r.nextDouble() - 0.5) * 0.14);
        }
    }

    // ---------------------------------------------------------------- camera, view, walking

    /** Degrees to add: yaw, pitch, roll. Scaled by the Distortion Effects option. */
    public static float[] camera(float yaw, float pitch) {
        float[] out = new float[3];
        Blow b = shown();
        if (b == null) return out;
        ImpactSettings s = b.s;
        double v = b.v(), w = live(b);
        if (b.mine() && s.anticipation && b.woundUp) {
            float back = s.leanDegrees * (float) ImpactPose.windUp(b);
            out[0] += back;
            out[1] -= 0.53f * back;
            out[2] += 0.76f * back;
        }
        if (b.mine() && s.followThrough && v > 0) {
            float over = s.leanDegrees * (float) ImpactPose.overshoot(s, v);
            out[0] -= 1.06f * over;
            out[2] -= 0.94f * over;
        }
        if (s.shake && w >= 0 && w < s.shakeSteps.length) {
            int i = (int) w;
            float next = i + 1 < s.shakeSteps.length ? s.shakeSteps[i + 1] : 0;
            float k = (s.shakeSteps[i] + (next - s.shakeSteps[i]) * (float) (w - i)) * s.power;
            Vec3 ahead = Vec3.directionFromRotation(pitch, yaw), up = Vec3.directionFromRotation(pitch - 90, yaw), right = ahead.cross(up);
            float x = (float) b.way.dot(right), y = (float) b.way.dot(up);
            float cross = (b.seed >> i & 1) == 0 ? 0.16f : -0.12f;        // a little off the line, or it looks like a machine
            out[0] += s.shakeDegrees * k * (x - y * cross);
            out[1] -= s.shakeDegrees * k * (y + x * cross);
            out[2] += s.rollDegrees * k * x;
        }
        float scale = Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        for (int i = 0; i < 3; i++) out[i] *= scale;
        return out;
    }

    /** Times the FOV. Scaled by the FOV Effects option. */
    public static double fov() {
        Blow b = shown();
        if (b == null || !b.s.fovKick) return 1;
        ImpactSettings s = b.s;
        double k = 0, w = live(b);
        if (!b.landed()) {
            k = b.woundUp ? s.fovWindUp * ImpactPose.settle(b.t() / s.windUp(), 2.6) * (1 - ImpactPose.settle(b.v() / 5, 2)) : 0;
        } else if (w < 0) {
            k = s.fovHit;
        } else if (w < s.fovTicks) {
            k = w < 0.6 ? s.fovHit + (s.fovRelease - s.fovHit) * w / 0.6 : s.fovRelease * Math.pow(1 - w / s.fovTicks, 2.2);
        }
        return 1 + k * Math.min(2, s.power) * Minecraft.getInstance().options.fovEffectScale().get();
    }

    /** Share of the walking speed that is left. 0: the player stands where they are. */
    public static float walk() {
        Blow b = own();
        if (b == null) return 1;
        if (b.landed() && b.v() < 0) {
            LocalPlayer p = Minecraft.getInstance().player;
            p.setDeltaMovement(0, Math.min(0, p.getDeltaMovement().y), 0);
            return 0;
        }
        return b.woundUp && b.t() < b.s.contact() ? b.s.walkInWindUp : 1;
    }
}
