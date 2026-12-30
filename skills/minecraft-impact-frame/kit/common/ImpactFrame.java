package com.example.examplemod.impact;

import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Start an impact frame from server code. One call:
 *
 * <pre>
 *  ImpactFrame.swing(player, ImpactSettings.HEAVY, 12);          an ability or attack of its own: winds up, cuts, hurts what is in front
 *  ImpactFrame.hit(player, target, ImpactSettings.HEAVY);        your code has just hurt the target: starts at the contact
 * </pre>
 *
 * Vanilla crits start it by themselves, see ImpactSettings.ON_CRIT. Nothing here changes the server's clock: only the two fighters wait.
 */
public final class ImpactFrame {
    private record Swing(LivingEntity attacker, ServerLevel level, long at, Consumer<LivingEntity> onContact) {
    }

    private static final class Held {
        final LivingEntity target;
        final long until;
        final double push, fromX, fromZ;
        double extra;                                                   // what sprinting or an enchantment adds to a plain vanilla push

        Held(LivingEntity target, long until, double push, double fromX, double fromZ) {
            this.target = target;
            this.until = until;
            this.push = push;
            this.fromX = fromX;
            this.fromZ = fromZ;
        }

        void stop() {
            Vec3 v = target.getDeltaMovement();
            extra = Math.max(extra, Math.sqrt(v.x * v.x + v.z * v.z) - 0.4);
            target.setDeltaMovement(0, Math.min(0, v.y), 0);
            target.hurtMarked = true;
        }
    }

    private record Crit(UUID attacker, int target, long at) {
    }

    private record Landed(ImpactSettings s, long at) {
    }

    private record Count(int hits, long at) {
    }

    private static final List<Swing> SWINGS = new ArrayList<>();
    private static final List<Held> HELD = new ArrayList<>();
    private static final Map<UUID, Landed> LANDED = new HashMap<>();
    private static final Map<UUID, Count> COUNTS = new HashMap<>();
    private static Crit crit;
    private static boolean striking;

    private ImpactFrame() {
    }

    // ---------------------------------------------------------------- what you call

    /** Wind-up, cut, damage to everything in front. False when this attacker is still in a swing. */
    public static boolean swing(LivingEntity attacker, ImpactSettings s, float damage) {
        return swing(attacker, s, damage, target -> {
        });
    }

    /** The same, and something more for each target it has hurt: fire, poison, a slower walk. */
    public static boolean swing(LivingEntity attacker, ImpactSettings s, float damage, Consumer<LivingEntity> alsoTo) {
        return swing(attacker, s, who -> strike(who, s, damage, alsoTo));
    }

    /** True from the start of a swing to its contact. */
    public static boolean isSwinging(LivingEntity attacker) {
        for (Swing x : SWINGS) if (x.attacker == attacker) return true;
        return false;
    }

    /** With a hit test of your own: onContact runs on the tick of the contact. Call hit(...) in it for every target it hurts. */
    public static boolean swing(LivingEntity attacker, ImpactSettings s, Consumer<LivingEntity> onContact) {
        if (!(attacker.level() instanceof ServerLevel level)) return false;
        if (isSwinging(attacker)) return false;
        ImpactLoader.send(attacker, new ImpactPacket(ImpactPacket.WIND_UP, s.id, attacker.getId(), -1, Vec3.ZERO, Vec3.ZERO, attacker.getRandom().nextInt(0x7FFF)));
        SWINGS.add(new Swing(attacker, level, level.getGameTime() + s.contact(), onContact));
        return true;
    }

    /** The target has just been hurt. For several targets call it for each, the one in front first. */
    public static void hit(LivingEntity attacker, LivingEntity target, ImpactSettings s) {
        Vec3 middle = target.getBoundingBox().getCenter(), to = flat(middle.subtract(attacker.position()));
        // from the right to the left and a little down, as the arm swings
        hit(attacker, target, s, middle.subtract(to.scale(target.getBbWidth() / 2)), new Vec3(to.z, -0.22, -to.x).normalize());
    }

    /** at: the place of the hit. way: which way the blade goes there. */
    public static void hit(LivingEntity attacker, LivingEntity target, ImpactSettings s, Vec3 at, Vec3 way) {
        if (!(target.level() instanceof ServerLevel level) || isSwinging(attacker)) return;       // a click in the wind-up does not end the swing
        long now = level.getGameTime();
        Landed last = LANDED.get(attacker.getUUID());
        boolean also = last != null && last.s == s && now >= last.at && now - last.at < Math.max(2, s.hold());
        if (!also) LANDED.put(attacker.getUUID(), new Landed(s, now));
        ImpactLoader.send(attacker, new ImpactPacket(also ? ImpactPacket.ALSO : ImpactPacket.HIT, s.id, attacker.getId(), target.getId(), at, way,
                level.getRandom().nextInt(0x7FFF)));
        HELD.removeIf(h -> h.target == target);
        Held held = new Held(target, now + s.hold(), s.knockback, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        held.stop();
        HELD.add(held);
    }

    // ---------------------------------------------------------------- called by ImpactLoader

    /** Start of every server tick: the push of the vanilla hit has to go before anything moves. */
    public static void startTick() {
        for (Held h : HELD) if (!h.target.isRemoved()) h.stop();
    }

    /** End of every server tick. */
    public static void endTick() {
        List<Swing> due = new ArrayList<>();
        SWINGS.removeIf(x -> {
            if (!x.attacker.isAlive() || x.attacker.level() != x.level) return true;
            if (x.level.getGameTime() < x.at) return false;
            due.add(x);
            return true;
        });
        for (Swing x : due) x.onContact.accept(x.attacker);
        HELD.removeIf(h -> {
            if (h.target.isRemoved()) return true;                       // a dying target is held and thrown too
            if (h.target.level().getGameTime() < h.until) {
                h.stop();
                return false;
            }
            h.target.knockback(h.push + h.extra, h.fromX, h.fromZ);               // minds knockback resistance
            h.target.hurtMarked = true;
            return true;
        });
    }

    public static void clear() {
        SWINGS.clear();
        HELD.clear();
        LANDED.clear();
        COUNTS.clear();
        crit = null;
    }

    /** A player's melee hit is going to be a crit. Whether it hurts at all is known a moment later. */
    public static void onCrit(Player attacker, LivingEntity target) {
        if (!attacker.level().isClientSide()) crit = new Crit(attacker.getUUID(), target.getId(), attacker.level().getGameTime());
    }

    /** Something has been hurt. */
    public static void onDamage(LivingEntity target, DamageSource source, boolean kills) {
        if (striking || !(source.getEntity() instanceof Player attacker) || source.getDirectEntity() != attacker || target.level().isClientSide()) return;
        boolean isCrit = crit != null && crit.attacker.equals(attacker.getUUID()) && crit.target == target.getId() && crit.at == target.level().getGameTime();
        crit = null;
        String item = BuiltInRegistries.ITEM.getKey(attacker.getMainHandItem().getItem()).toString();
        ImpactSettings s = kills && ImpactSettings.ON_KILL != null && with(ImpactSettings.KILL_WEAPONS, item) ? ImpactSettings.ON_KILL
                : isCrit && ImpactSettings.ON_CRIT != null && with(ImpactSettings.CRIT_WEAPONS, item) ? ImpactSettings.ON_CRIT
                : ImpactSettings.ON_EVERY_HIT != null && with(ImpactSettings.HIT_WEAPONS, item) && counted(attacker) ? ImpactSettings.ON_EVERY_HIT : null;
        if (s != null) hit(attacker, target, s);
    }

    private static boolean counted(Player attacker) {
        long now = attacker.level().getGameTime();
        Count last = COUNTS.get(attacker.getUUID());
        if (last != null && last.at == now) return false;                // the others that a sweep hurts belong to the same click
        int hits = last == null || now < last.at || now - last.at > ImpactSettings.HIT_PAUSE_TICKS ? 1 : last.hits + 1;
        COUNTS.put(attacker.getUUID(), new Count(hits, now));
        return hits % Math.max(1, ImpactSettings.HIT_EVERY) == 0;
    }

    private static boolean with(Set<String> weapons, String item) {
        return weapons.isEmpty() || weapons.contains(item);
    }

    /** /impactframe NAME, for every strength in ImpactSettings. */
    public static void command(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (!ImpactSettings.TEST_COMMAND) return;
        var root = Commands.literal("impactframe").requires(c -> c.hasPermission(2));
        for (ImpactSettings s : ImpactSettings.all()) {
            root.then(Commands.literal(s.name).executes(c -> swing(c.getSource().getPlayerOrException(), s, 1) ? 1 : 0));
        }
        dispatcher.register(root);
    }

    // ----------------------------------------------------------------

    /** Hurts everything in front, reach and arc as in the settings, with an impact frame on each. Says how many it hurt. */
    public static int strike(LivingEntity attacker, ImpactSettings s, float damage, Consumer<LivingEntity> alsoTo) {
        Vec3 look = Vec3.directionFromRotation(0, attacker.getYRot());
        double most = Math.cos(Math.toRadians(s.arcDegrees));
        List<LivingEntity> found = attacker.level().getEntitiesOfClass(LivingEntity.class, attacker.getBoundingBox().inflate(s.reach), e -> e != attacker
                && e.isAlive() && !e.isSpectator() && !attacker.isAlliedTo(e) && !e.isAlliedTo(attacker) && e.distanceTo(attacker) <= s.reach + e.getBbWidth() / 2
                && flat(e.position().subtract(attacker.position())).dot(look) >= most && attacker.hasLineOfSight(e));
        found.sort(Comparator.comparingDouble(e -> -flat(e.position().subtract(attacker.position())).dot(look)));
        DamageSource source = attacker instanceof Player p ? attacker.damageSources().playerAttack(p) : attacker.damageSources().mobAttack(attacker);
        striking = true;                                                // or ON_KILL and ON_EVERY_HIT start a second one
        try {
            int count = 0;
            for (LivingEntity e : found) {
                if (!e.hurt(source, damage)) continue;
                hit(attacker, e, s);
                alsoTo.accept(e);
                count++;
            }
            return count;
        } finally {
            striking = false;
        }
    }

    private static Vec3 flat(Vec3 v) {
        return new Vec3(v.x, 0, v.z).normalize();
    }
}
