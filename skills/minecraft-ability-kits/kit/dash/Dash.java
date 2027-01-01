package com.example.examplemod.ability;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Server: one dash. A player moves on their own client, as with every step they make; here it is only watched whom they pass. */
final class Dash extends AbilityCast<DashSettings> {
    /** Events. LEAP: a = the way. PASSED: b.x = the entity. OPEN: all cuts open now, a = the middle of them. */
    static final int LEAP = 1, PASSED = 2, OPEN = 3;

    private final Set<LivingEntity> passed = new LinkedHashSet<>();
    /** How long to wait for a player whose steps reach the server late: a slow connection, or a client that stuttered. */
    private static final int LATE = 26;

    private Vec3 way, was, start;
    /** The tick, from the leap, at which the dash is over on the server. -1 = still under way. */
    private int arrived = -1;

    Dash(LivingEntity caster, DashSettings s) {
        super(caster, s);
        way = look(caster, s);
        was = caster.position();
    }

    static Vec3 look(LivingEntity e, DashSettings s) {
        return s.vertical ? e.getLookAngle() : Vec3.directionFromRotation(0, e.getYRot());
    }

    @Override
    void tick() {
        if (t == 0) startCooldown();
        int u = t - s.windUpTicks;
        if (u < 0) return;
        if (u == 0) {
            way = look(caster, s);
            start = caster.position();
            tell(LEAP, way, start);
        }
        caster.fallDistance = 0;
        if (!(caster instanceof Player)) push(caster, s, way, u);
        if (arrived < 0 && u >= s.dashTicks && there(u)) arrived = u;
        if (s.damage > 0 && (arrived < 0 || u <= arrived + 2)) pass();
        was = caster.position();
        if (arrived < 0 || u < arrived + s.cutDelay) return;
        Vec3 middle = Vec3.ZERO;
        for (LivingEntity e : passed) middle = middle.add(e.getBoundingBox().getCenter().scale(1.0 / passed.size()));
        if (!passed.isEmpty()) tell(OPEN, middle, Vec3.ZERO);
        for (LivingEntity e : passed) hit(e, s.damage, s.armor, 4, new Vec3(way.x, 0.35, way.z).scale(s.knockback));
        end();
    }

    /** Has the dash come to its end here too? Counting ticks is not enough: the steps of a player arrive as late as their connection is slow. */
    private boolean there(int u) {
        if (!(caster instanceof Player) || u >= s.dashTicks + LATE) return true;
        // standing still in the middle is no sign of the end: that is what a client that hangs looks like from here
        return caster.position().subtract(start).dot(way) >= s.distance * 0.8 || !level.noCollision(caster, caster.getBoundingBox().move(way.scale(0.4)).move(0, 0.05, 0));
    }

    private void pass() {
        double r = s.width / 2;
        Vec3 up = new Vec3(0, caster.getBbHeight() / 2, 0), from = was.add(up), to = caster.position().add(up);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(r + 1), e -> Ability.canHit(caster, e) && !passed.contains(e))) {
            AABB box = e.getBoundingBox().inflate(r - 0.3, 0.6, r - 0.3);
            if (!box.contains(from) && !box.contains(to) && box.clip(from, to).isEmpty() || !caster.hasLineOfSight(e)) continue;
            passed.add(e);
            Ability.hold(e, s.dashTicks + s.cutDelay + 4, Vec3.ZERO);
            tell(PASSED, e.position(), new Vec3(e.getId(), 0, 0));
        }
    }

    @Override
    boolean busy() {
        return t < s.windUpTicks + s.dashTicks + 2;
    }

    @Override
    boolean untouchable() {
        return s.untouchable && t >= s.windUpTicks && (arrived < 0 || t <= s.windUpTicks + arrived + 1);
    }

    /** Both sides: whoever moves this body calls it every tick. u counts from the leap. */
    static void push(LivingEntity e, DashSettings s, Vec3 way, int u) {
        if (u > s.dashTicks) return;
        Vec3 v = way.scale(u < s.dashTicks ? s.distance / Math.max(1, s.dashTicks) : 0.22);
        e.setDeltaMovement(v.x, s.vertical ? v.y : Math.min(0, e.getDeltaMovement().y) * (u < s.dashTicks ? 0 : 1), v.z);
        e.hasImpulse = true;
    }
}
