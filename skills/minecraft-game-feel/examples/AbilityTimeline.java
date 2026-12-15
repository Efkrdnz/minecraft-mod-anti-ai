package example.gamefeel;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Server-side timeline for one ability: wind-up -> action -> recovery, in ticks.
 * Loader-neutral, Mojang mappings (1.20.1 and 1.21.1). Call {@link #tick} once per
 * server tick for the player (Forge PlayerTickEvent END + server side, NeoForge
 * PlayerTickEvent.Post, Fabric END_SERVER_TICK loop), and {@link DelayedKnockback#tick}
 * once per server tick.
 *
 * Keep one instance per player per ability in a server-side Map<UUID, ...>, cleared
 * on logout. Cooldown that must survive relog goes in a capability / attachment.
 */
public final class AbilityTimeline {

    public enum Phase { IDLE, WINDUP, ACTION, RECOVERY }

    /** Ticks. Example slash: new Spec(3, 2, 5, 15). */
    public record Spec(int windup, int action, int recovery, int cooldown) {}

    public interface Hooks {
        /** Broadcast the wind-up anim to trackers, play the wind-up sound (caster excluded). */
        default void onWindup(ServerPlayer p) {}
        /** Damage, hitboxes, knockback, impact sprites. actionTick = 0 .. action-1. */
        void onAction(ServerPlayer p, int actionTick);
        default void onRecovery(ServerPlayer p) {}
        default void onEnd(ServerPlayer p) {}
        /** Tell the caster's client to cancel its predicted animation. */
        default void onRejected(ServerPlayer p) {}
    }

    /** Accept a request up to this many ticks early (client buffer and clock drift). */
    private static final int GRACE = 2;

    private final Spec spec;
    private final Hooks hooks;
    private Phase phase = Phase.IDLE;
    private int ticksInPhase;
    private long cooldownEnd;

    public AbilityTimeline(Spec spec, Hooks hooks) {
        this.spec = spec;
        this.hooks = hooks;
    }

    /** Called from the UseAbility packet handler (server thread). */
    public boolean tryStart(ServerPlayer p) {
        long now = p.level().getGameTime();
        if (phase != Phase.IDLE || now < cooldownEnd - GRACE || !p.isAlive() || p.isSpectator()) {
            hooks.onRejected(p);
            return false;
        }
        cooldownEnd = now + spec.cooldown();   // cooldown counts from the press
        enter(Phase.WINDUP, p);
        return true;
    }

    /** Getting hit, stunned or swapping items may cancel during wind-up only. */
    public void interrupt(ServerPlayer p) {
        if (phase == Phase.WINDUP) {
            phase = Phase.IDLE;
            hooks.onRejected(p);
        }
    }

    public void tick(ServerPlayer p) {
        if (phase == Phase.IDLE) return;
        if (!p.isAlive()) { phase = Phase.IDLE; return; }
        ticksInPhase++;
        switch (phase) {
            case WINDUP -> { if (ticksInPhase >= spec.windup()) enter(Phase.ACTION, p); }
            case ACTION -> {
                if (ticksInPhase >= spec.action()) enter(Phase.RECOVERY, p);
                else hooks.onAction(p, ticksInPhase);
            }
            case RECOVERY -> { if (ticksInPhase >= spec.recovery()) finish(p); }
            default -> { }
        }
    }

    private void enter(Phase next, ServerPlayer p) {
        phase = next;
        ticksInPhase = 0;
        switch (next) {
            case WINDUP -> {
                hooks.onWindup(p);
                if (spec.windup() <= 0) enter(Phase.ACTION, p);
            }
            case ACTION -> hooks.onAction(p, 0);
            case RECOVERY -> {
                hooks.onRecovery(p);
                if (spec.recovery() <= 0) finish(p);
            }
            default -> { }
        }
    }

    private void finish(ServerPlayer p) {
        phase = Phase.IDLE;
        hooks.onEnd(p);
    }

    public Phase phase() { return phase; }
    public boolean busy() { return phase != Phase.IDLE; }
    public long cooldownEnd() { return cooldownEnd; }

    /**
     * Server half of hit-stop: hold the target still for a few ticks, then apply the
     * knockback. Call AFTER target.hurt(...), so vanilla's own instant knockback is
     * replaced by this delayed one. Keep delay <= 3.
     */
    public static final class DelayedKnockback {
        private record Pending(LivingEntity target, double strength, double dirX, double dirZ, long applyAt) {}

        private static final List<Pending> PENDING = new ArrayList<>();

        /** dirX/dirZ point from the target toward the source, like LivingEntity#knockback. */
        public static void schedule(LivingEntity target, double strength, double dirX, double dirZ, int delay) {
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;   // players get the stop too
            PENDING.add(new Pending(target, strength, dirX, dirZ, target.level().getGameTime() + delay));
        }

        public static void tick() {
            Iterator<Pending> it = PENDING.iterator();
            while (it.hasNext()) {
                Pending k = it.next();
                LivingEntity t = k.target();
                if (!t.isAlive() || t.isRemoved()) { it.remove(); continue; }
                if (t.level().getGameTime() < k.applyAt()) continue;
                t.knockback(k.strength(), k.dirX(), k.dirZ());   // respects knockback resistance
                t.hurtMarked = true;
                it.remove();
            }
        }

        /** Call on server stop so no entity references leak between worlds. */
        public static void clear() { PENDING.clear(); }
    }
}
