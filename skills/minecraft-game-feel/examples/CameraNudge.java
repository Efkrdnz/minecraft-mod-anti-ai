package example.gamefeel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * CLIENT ONLY. Small, stepped camera nudges plus the client half of hit-stop.
 * Never reference this class from common or server code.
 *
 * Wire-up:
 *  - client tick (end):           CameraNudge.tick();
 *  - Forge 1.20.1 / NeoForge 1.21.1 ViewportEvent.ComputeCameraAngles:
 *        e.setPitch(e.getPitch() + CameraNudge.pitch(pt)); e.setRoll(e.getRoll() + CameraNudge.roll(pt));
 *  - Fabric 1.21.1: Camera#setup mixin for pitch, GameRenderer#bobHurt mixin for roll
 *    (see references/networking-and-sync.md).
 *  - packets: HitConfirmS2C(n) -> HitStop.start(n); SlamS2C(pos) -> CameraNudge.kickFrom(pos, 1.5f, 0, 8).
 */
public final class CameraNudge {

    /** Fraction of the kick per tick. Steps, not a curve. Ends at 0 within 6 ticks. */
    private static final float[] STEPS = {1.0f, 0.66f, 0.66f, 0.33f, 0.33f, 0.0f};
    /** Hard cap in degrees, whatever a caller asks for. */
    private static final float MAX_DEG = 1.5f;

    /** Mod config toggle (wire to your config). */
    public static boolean enabled = true;

    private static final RandomSource RNG = RandomSource.create();
    private static float pitchKick, rollKick;
    private static int step = -1;
    private static float prevPitch, curPitch, prevRoll, curRoll;

    private CameraNudge() {}

    /**
     * pitchDeg > 0 dips the view down (slam), < 0 kicks it up (recoil).
     * rollDeg gets a random sign each step.
     */
    public static void kick(float pitchDeg, float rollDeg) {
        float scale = scale();
        if (scale <= 0f) return;
        float p = Mth.clamp(pitchDeg, -MAX_DEG, MAX_DEG) * scale;
        float r = Mth.clamp(rollDeg, 0f, MAX_DEG) * scale;
        // a new kick never stacks above the cap; the bigger one wins
        if (step < 0 || Math.abs(p) >= Math.abs(pitchKick) || r >= rollKick) {
            pitchKick = p;
            rollKick = r;
            step = 0;
        }
    }

    /** Kick with distance falloff from a world position (0 beyond maxDist). */
    public static void kickFrom(Vec3 source, float pitchDeg, float rollDeg, double maxDist) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        double d = player.position().distanceTo(source);
        if (d >= maxDist) return;
        float f = (float) (1.0 - d / maxDist);
        kick(pitchDeg * f, rollDeg * f);
    }

    public static void tick() {
        prevPitch = curPitch;
        prevRoll = curRoll;
        HitStop.tick();
        if (step < 0) { curPitch = 0f; curRoll = 0f; return; }
        if (step >= STEPS.length) { step = -1; curPitch = 0f; curRoll = 0f; return; }
        float f = STEPS[step++];
        curPitch = pitchKick * f;
        curRoll = rollKick * f * (RNG.nextBoolean() ? 1f : -1f);   // random sign, not a sine wave
    }

    /** Interpolated between ticks so it does not judder at high frame rates. */
    public static float pitch(float partialTick) {
        return Mth.lerp(partialTick, prevPitch, curPitch);
    }

    public static float roll(float partialTick) {
        return Mth.lerp(partialTick, prevRoll, curRoll);
    }

    /** Vanilla "Distortion Effects" slider (0..1) times the mod toggle. */
    private static float scale() {
        if (!enabled) return 0f;
        return Minecraft.getInstance().options.screenEffectScale().get().floatValue();
    }

    /**
     * Client half of hit-stop: while active, pause your own ability animation
     * (PlayerAnimator SpeedModifier at 0, or hold the GeckoLib keyframe) and hold
     * the impact sprite's first frame. The world keeps running.
     */
    public static final class HitStop {
        private static int ticksLeft;

        public static void start(int ticks) {
            ticksLeft = Math.max(ticksLeft, Math.min(ticks, 3));   // never more than 3
        }

        public static boolean active() { return ticksLeft > 0; }

        static void tick() { if (ticksLeft > 0) ticksLeft--; }
    }
}
