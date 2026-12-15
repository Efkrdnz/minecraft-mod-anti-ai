package example.gamefeel;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Dash: client moves the player (players are client-authoritative), server decides
 * if it is allowed and handles fall distance. Mojang mappings, written for 1.21.1;
 * 1.20.1 differences are in comments. Split DashClient into its own client-only
 * file in a real mod.
 *
 * Timeline: tick 0 press (lean, whoosh, request) / ticks 1-4 velocity 1.0 b/t /
 * ticks 5-9 friction slide-out / cooldown 40.
 */
public final class DashAbility {

    public static final int ACTION_TICKS = 4;
    public static final double SPEED = 1.0;          // blocks per tick during action
    public static final int COOLDOWN = 40;

    // 1.21.1: modifiers have ResourceLocation ids. 1.20.1: a fixed UUID + name instead.
    private static final ResourceLocation STEP_ID =
        ResourceLocation.fromNamespaceAndPath("mymod", "dash_step");

    /** Called on BOTH sides at dash start/end, so the client predicts the step-up. */
    static void setDashStep(Player p, boolean on) {
        // 1.20.1 Forge: p.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get()) (check your version)
        AttributeInstance step = p.getAttribute(Attributes.STEP_HEIGHT);
        if (step == null) return;
        step.removeModifier(STEP_ID);
        if (on) step.addTransientModifier(
            new AttributeModifier(STEP_ID, 0.5, AttributeModifier.Operation.ADD_VALUE));
        // 1.20.1: new AttributeModifier(STEP_UUID, "dash step", 0.5, AttributeModifier.Operation.ADDITION)
    }

    // ------------------------------------------------------------------ client
    /** CLIENT ONLY. */
    public static final class DashClient {
        private static int actionLeft;
        private static Vec3 dir = Vec3.ZERO;

        /** From the key handler (after input buffering). Returns false -> play denied cue. */
        public static boolean tryStart(LocalPlayer p, long cooldownEndMirror) {
            if (p.level().getGameTime() < cooldownEndMirror || actionLeft > 0
                || p.isPassenger() || p.isFallFlying() || p.isSpectator()) return false;

            // direction from movement input, rotated by yaw (same math as Entity#getInputVector)
            float side = p.input.leftImpulse, fwd = p.input.forwardImpulse;   // Yarn: movementSideways / movementForward
            double lx = side, lz = fwd;
            if (lx == 0 && lz == 0) lz = 1;                                    // no input: forward
            double len = Math.sqrt(lx * lx + lz * lz);
            lx /= len; lz /= len;
            float yaw = p.getYRot() * Mth.DEG_TO_RAD;
            double sin = Mth.sin(yaw), cos = Mth.cos(yaw);
            dir = new Vec3(lx * cos - lz * sin, 0, lz * cos + lx * sin);       // pitch ignored on purpose

            actionLeft = ACTION_TICKS;
            setDashStep(p, true);
            p.level().playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_FLAP,
                SoundSource.PLAYERS, 0.4f, 1.6f + p.getRandom().nextFloat() * 0.2f, false);
            // + play the lean clip, FOV +6% for ACTION_TICKS, send UseAbilityC2S(DASH)
            return true;
        }

        /** Client tick, end phase. */
        public static void tick(LocalPlayer p) {
            if (actionLeft <= 0) return;
            if (p.horizontalCollision) actionLeft = 0;        // hit a wall: stop, no sliding along it
            else {
                Vec3 v = p.getDeltaMovement();
                double vy = p.onGround() ? v.y : Math.max(v.y, 0.0);   // air dash stays level, no float up
                p.setDeltaMovement(dir.x * SPEED, vy, dir.z * SPEED);
                actionLeft--;
            }
            if (actionLeft == 0) setDashStep(p, false);   // friction does the slide-out from here
        }

        /** RejectS2C: the server said no. Stop where we are; nothing else plays. */
        public static void cancel(LocalPlayer p) {
            actionLeft = 0;
            setDashStep(p, false);
        }
    }

    // ------------------------------------------------------------------ server
    public static final class DashServer {
        /** Store per player (server-side map or attachment/capability). */
        public static final class State { long cooldownEnd; long activeUntil = -1; }

        /** UseAbilityC2S(DASH) handler, server thread. */
        public static boolean onRequest(ServerPlayer p, State s) {
            long now = p.level().getGameTime();
            if (now < s.cooldownEnd - 2 || p.isPassenger() || p.isFallFlying() || p.isSpectator()) {
                return false;                                   // send RejectS2C
            }
            s.cooldownEnd = now + COOLDOWN;
            s.activeUntil = now + ACTION_TICKS + 2;
            p.resetFallDistance();                              // Yarn: onLanding()
            setDashStep(p, true);
            // everyone nearby except the caster, who already heard it
            p.level().playSound(p, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_FLAP,
                SoundSource.PLAYERS, 0.4f, 1.7f);
            // send PlayAbilityS2C to trackers, AbilityStateS2C(DASH, s.cooldownEnd) to p
            return true;
        }

        /** Every server tick for the player. */
        public static void tick(ServerPlayer p, State s) {
            if (s.activeUntil < 0) return;
            long now = p.level().getGameTime();
            if (now <= s.activeUntil) {
                p.resetFallDistance();        // the dash itself adds no fall; a drop after it still hurts
            } else {
                setDashStep(p, false);
                s.activeUntil = -1;
            }
        }
    }

    private DashAbility() {}
}
