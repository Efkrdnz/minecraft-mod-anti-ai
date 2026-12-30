package example.gamefeel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * CLIENT ONLY. One heavy hit on one clock. In ticks from the click:
 *
 *   0 to 6   anticipation: body and blade go back, quick at first, then they creep. The view narrows a little
 *   5        silence, only when something stands in the way
 *   6 to 8   the cut: slow for a moment, then it snaps. Smear frames
 *   8        contact, from here u counts:
 *            u 0 to 3   freeze frame with the two pages
 *            u 3 to 6   hit-stop: the picture is live again, the two fighters are not. Shake, FOV, blur, split and wave start here
 *            u 6 on     release (v counts): push, stretch, follow-through, and everything loose comes after
 *
 * Nothing here touches the game's tick. The server's part is HeavyBlow. Wire-up, sizes and poses: references/heavy-hit.md.
 */
public final class HeavyClock {
    public static final int PAGES = 3;                               // ticks of the freeze frame and of the two pages
    private static final double LATE = 1.5;                          // so long the blade waits for the server's word
    private static final float LEFT = 0.06f;                         // of the volume in the silence. 0 would stop every sound for good

    // per tick since the picture is live again: strongest at once, then less in uneven steps
    private static final float[] SHAKE = {1, -0.66f, 0.5f, -0.3f, 0.2f, -0.1f, 0.05f, 0};
    private static final float[] BLUR = {38, 34, 24, 15, 8, 3}, SPLIT = {10, 8, 6, 5, 3, 2, 1};
    private static final float[] RING = {16, 52, 84, 112, 134, 150, 162}, PUSH = {17, 17, 14, 11, 8, 5, 3};

    /** Your sound events by name, and the shared limit for flashes (ScreenFx::mayFlash of minecraft-shader-vfx). */
    public static Function<String, SoundEvent> sounds = name -> null;
    public static BooleanSupplier mayFlash = () -> false;

    public static final class Blow {
        public final int attacker, seed;
        public Vec3 at = Vec3.ZERO, way = new Vec3(1, 0, 0);
        final Set<Integer> targets = new HashSet<>();
        private final double start;
        private double contact = -1;
        private boolean told, pages, quiet;
        private int lastStep = -1;

        Blow(int attacker, int seed) {
            this.attacker = attacker;
            this.seed = seed;
            this.start = time();
        }

        public boolean landed() { return contact >= 0; }

        /** Since the click. */
        public double t() { return time() - start; }

        /** Since the contact, or below 0. */
        public double u() { return landed() ? time() - contact : -1; }

        /** Since the fighters move again, or below 0. A miss goes on by itself. */
        public double v() { return landed() ? u() - HeavyBlow.HOLD : t() - HeavyBlow.CONTACT - LATE; }

        boolean own() {
            LocalPlayer player = Minecraft.getInstance().player;
            return player != null && player.getId() == attacker;
        }
    }

    private static final List<Blow> BLOWS = new ArrayList<>();
    private static long ticks;
    private static float partial;
    private static boolean quiet;

    private HeavyClock() {}

    // ---------------------------------------------------------------- what the server says

    /** From the wind-up packet. Everybody starts on it, the attacker too, so that the hit packet comes CONTACT ticks later. */
    public static void windUp(int attacker, int seed) {
        BLOWS.removeIf(b -> b.attacker == attacker);
        BLOWS.add(new Blow(attacker, seed & 0xFFFF));
    }

    /** From the hit packet, one for each target. The first one sets the place. */
    public static void hit(int attacker, int target, Vec3 at, Vec3 way) {
        for (Blow b : BLOWS) {
            if (b.attacker != attacker) continue;
            b.targets.add(target);
            if (b.told) return;
            b.told = true;
            b.at = at;
            b.way = way;
            if (b.t() >= HeavyBlow.CONTACT - 0.05) land(b);
        }
    }

    private static void land(Blow b) {
        b.contact = Math.floor(time() + 0.05);                       // on a whole tick, or the 3 ticks of the pages are 2 and a bit
        loud();
        b.pages = b.own() && mayFlash.getAsBoolean();
    }

    // ---------------------------------------------------------------- the clock

    /** From the start of every rendered frame. */
    public static void frame(float partialTick) { partial = partialTick; }

    static double time() { return ticks + partial; }

    /** End of every client tick. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            clear();
            return;
        }
        if (mc.isPaused()) {
            loud();
            return;
        }
        ticks++;
        partial = 0;
        BLOWS.removeIf(b -> b.v() > 22 || mc.level.getEntity(b.attacker) == null);
        for (Blow b : BLOWS) {
            if (b.told && !b.landed() && b.t() >= HeavyBlow.CONTACT - 0.05) land(b);
            steps(b);
            if (b.landed()) chips(b);
        }
        Blow own = own();
        if (own == null || !own.quiet || own.landed() || own.t() > HeavyBlow.CONTACT + LATE) loud();
    }

    /** Also on logout and dimension change. */
    public static void clear() {
        BLOWS.clear();
        loud();
    }

    /** The blow of the player at this screen, or null. */
    public static Blow own() {
        for (Blow b : BLOWS) if (b.own()) return b;
        return null;
    }

    /** For the attacker's model. */
    public static Blow of(Entity attacker) {
        for (Blow b : BLOWS) if (b.attacker == attacker.getId()) return b;
        return null;
    }

    /** For the target's model. */
    public static Blow on(Entity target) {
        for (Blow b : BLOWS) if (b.landed() && b.targets.contains(target.getId())) return b;
        return null;
    }

    // ---------------------------------------------------------------- curves for poses, all 0 to 1

    /** Fast, then slower and slower. */
    public static double settle(double x, double power) { return 1 - Math.pow(1 - clamp(x), power); }

    /** How far the body is wound up. Quick at first, then it creeps: the last ticks are tension. */
    public static double woundUp(double t) {
        if (t < 0) return 0;
        return t < HeavyBlow.WIND_UP ? settle(t / HeavyBlow.WIND_UP, 2.6) : 1 - cut(t);
    }

    /** The blade's way through the cut. It hangs for a moment, then it snaps. This is the speed ramp. */
    public static double cut(double t) {
        return Math.pow(clamp((t - HeavyBlow.WIND_UP) / (HeavyBlow.CONTACT - HeavyBlow.WIND_UP)), 1.7);
    }

    /** Follow-through after the release: to the far end, a little more, then back. */
    public static double overshoot(double v) {
        if (v <= 0) return 0;
        double back = clamp((v - 7) / 9);
        return (settle(v / 4, 3) + 0.14 * Math.sin(clamp(v / 7) * Math.PI)) * (1 - back * back * (3 - 2 * back));
    }

    /** A swing that dies away, for what hangs loose: a head, arms, a cape, the point of the blade. -1 to 1. */
    public static double loose(double v, double ticks, double fade) {
        return v <= 0 ? 0 : Math.sin(v / ticks * Math.PI) * Math.exp(-v / fade);
    }

    private static double clamp(double x) { return Math.max(0, Math.min(1, x)); }

    // ---------------------------------------------------------------- the screen

    /** 0 = none, 1 = dark page, 2 = light page. */
    public static int page() {
        Blow b = own();
        if (b == null || !b.pages || b.u() < 0 || b.u() >= PAGES) return 0;
        return b.u() < PAGES / 2.0 ? 1 : 2;
    }

    /** Freeze frame: show the first picture of the hit again. Without pages it is the plain picture that stands. */
    public static boolean frozen() {
        Blow b = own();
        return b != null && b.u() >= 0 && b.u() < PAGES;
    }

    /** Blur, split, ring radius, ring width, push in big pixels. bend = the Distortion Effects slider. */
    public static float[] screen(float bend) {
        double w = live();
        return new float[] {step(BLUR, w) * bend, step(SPLIT, w) * bend, step(RING, w), 36, step(PUSH, w) * bend};
    }

    /** Ticks since the picture is live again, or below 0. */
    private static double live() {
        Blow b = own();
        return b == null || !b.landed() ? -1 : b.u() - PAGES;
    }

    private static float step(float[] steps, double w) { return w < 0 || w >= steps.length ? 0 : steps[(int) w]; }

    // ---------------------------------------------------------------- camera and controls

    /** Degrees to add: yaw, pitch, roll. The shake runs along the blade's way on the screen, not at random. */
    public static float[] camera(float yaw, float pitch) {
        float[] out = new float[3];
        Blow b = own();
        if (b == null) return out;
        float back = (float) woundUp(b.t()), over = (float) overshoot(b.v());
        out[0] = 1.7f * back - 1.8f * over;                          // the view leans away before the blow and past it afterwards
        out[1] = -0.9f * back;
        out[2] = 1.3f * back - 1.6f * over;
        double w = live();
        if (w >= 0 && w < SHAKE.length - 1) {
            int i = (int) w;
            float k = SHAKE[i] + (SHAKE[i + 1] - SHAKE[i]) * (float) (w - i);
            Vec3 ahead = Vec3.directionFromRotation(pitch, yaw), up = Vec3.directionFromRotation(pitch - 90, yaw), right = ahead.cross(up);
            float x = (float) b.way.dot(right), y = (float) b.way.dot(up);
            float cross = (b.seed >> i & 1) == 0 ? 0.16f : -0.12f;    // a little off the line, or it looks like a machine
            out[0] += 3.6f * k * (x - y * cross);
            out[1] -= 3.6f * k * (y + x * cross);
            out[2] += 2.2f * k * x;
        }
        float scale = Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        for (int i = 0; i < 3; i++) out[i] *= scale;
        return out;
    }

    /** Times the FOV of the world, not of the hand. Narrow before the blow, narrow in it, wide right after. */
    public static double fov() {
        Blow b = own();
        if (b == null) return 1;
        double k = 0, w = live();
        if (!b.landed()) k = b.v() < 0 ? -0.08 * woundUp(Math.min(b.t(), HeavyBlow.WIND_UP)) : 0;
        else if (w < 0) k = -0.16;
        else if (w < 11) k = w < 0.6 ? -0.16 + 0.36 * w / 0.6 : 0.2 * Math.pow(1 - w / 11, 2.2);
        return 1 + k * Minecraft.getInstance().options.fovEffectScale().get();
    }

    /** Times the walking input. 0 = hold the player where they stand: also drop the jump. */
    public static float walk() {
        Blow b = own();
        if (b == null) return 1;
        if (b.landed() && b.u() < HeavyBlow.HOLD) {
            LocalPlayer p = Minecraft.getInstance().player;
            p.setDeltaMovement(0, Math.min(0, p.getDeltaMovement().y), 0);
            return 0;
        }
        return b.t() < HeavyBlow.CONTACT ? 0.35f : 1;
    }

    // ---------------------------------------------------------------- sound

    /** Every client plays the layers by itself, so they sit on the very tick of the picture. */
    private static void steps(Blow b) {
        int t = (int) Math.floor(b.t() + 0.05), now = b.landed() ? 100 + (int) Math.floor(b.u() + 0.05) : t;
        for (int i = b.landed() ? Math.max(100, b.lastStep + 1) : b.lastStep + 1; i <= now; i++) sound(b, i);
        b.lastStep = Math.max(b.lastStep, now);
    }

    private static void sound(Blow b, int step) {
        Entity who = Minecraft.getInstance().level.getEntity(b.attacker);
        if (who == null) return;
        Vec3 hand = who.position().add(0, 1.2, 0);
        boolean silence = b.own() && somethingAhead(who);
        if (step == 0) play("heavy.gather", hand, 0.7f, b.seed);
        if (step == (silence ? 2 : 5)) play("heavy.swing", hand, 0.8f, b.seed);
        if (step == HeavyBlow.CONTACT - 3 && silence) {
            b.quiet = true;
            quiet();
        }
        if (step == 100) {
            play("heavy.crack", b.at, 1, b.seed);
            play("heavy.body", b.at, 1, b.seed);
        }
        if (step == 101) play("heavy.ring", b.at, 0.6f, b.seed);
        if (step == 100 + HeavyBlow.HOLD) play("heavy.debris", b.at, 0.6f, b.seed);
    }

    private static boolean somethingAhead(Entity who) {
        Vec3 look = Vec3.directionFromRotation(0, who.getYRot());
        return !who.level().getEntitiesOfClass(LivingEntity.class, who.getBoundingBox().inflate(3), e -> e != who && e.isAlive()
                && e.distanceTo(who) < 3.4 && e.position().subtract(who.position()).multiply(1, 0, 1).normalize().dot(look) > 0.6).isEmpty();
    }

    private static void play(String name, Vec3 at, float volume, int seed) {
        SoundEvent sound = sounds.apply(name);
        if (sound == null) return;
        float pitch = 1 + ((seed ^ name.hashCode() * 31) & 15) / 15f * 0.12f - 0.06f;
        Minecraft.getInstance().level.playLocalSound(at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    /** Turns the listener down, not the sounds and not the player's options: what plays goes on and is there again afterwards. */
    private static void quiet() {
        quiet = true;
        volume(LEFT);
    }

    private static void loud() {
        if (!quiet) return;
        quiet = false;
        volume(1);
    }

    private static void volume(float share) {
        Minecraft mc = Minecraft.getInstance();
        float own = mc.options.getSoundSourceVolume(SoundSource.MASTER);
        if (own > 0) mc.getSoundManager().updateSourceVolume(SoundSource.MASTER, own * share);
    }

    // ---------------------------------------------------------------- loose things

    /** Chips of the ground under the target. Most go the way of the blade, and they still fall when the blow is over. */
    private static void chips(Blow b) {
        double u = b.u(), v = b.v();
        int count = u < 1 ? 7 : v >= 0 && v < 1 ? 16 : v >= 1 && v < 3 ? 5 : 0;
        if (count == 0) return;
        Minecraft mc = Minecraft.getInstance();
        BlockState ground = mc.level.getBlockState(BlockPos.containing(b.at.x, b.at.y - 1.6, b.at.z));
        if (ground.isAir()) return;
        RandomSource r = mc.level.getRandom();
        for (int i = 0; i < count; i++) {
            // not level.addParticle: a block particle throws the speed away that it is given
            Particle chip = mc.particleEngine.createParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), b.at.x + (r.nextDouble() - 0.5) * 0.7,
                    b.at.y - (v >= 1 ? 1 : 0.2) + (r.nextDouble() - 0.5) * 0.6, b.at.z + (r.nextDouble() - 0.5) * 0.7, 0, 0, 0);
            if (chip == null) continue;
            double strong = 0.04 + 0.34 * r.nextDouble() * r.nextDouble();     // a few fly far, most drop near
            chip.setParticleSpeed(b.way.x * strong + (r.nextDouble() - 0.5) * 0.14, 0.08 + r.nextDouble() * 0.26, b.way.z * strong + (r.nextDouble() - 0.5) * 0.14);
        }
    }
}
