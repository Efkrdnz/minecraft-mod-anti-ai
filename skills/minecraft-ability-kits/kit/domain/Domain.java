package com.example.examplemod.ability;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Server: one domain. Stands where it was opened, holds its enemies in and strikes every one of them on a beat. */
final class Domain extends AbilityCast<DomainSettings> {
    /** Event: the water boils here. a = the place, b.x = the entity. */
    static final int WARN = 1;

    private final Vec3 middle;
    private final Set<LivingEntity> inside = new HashSet<>();

    Domain(LivingEntity caster, DomainSettings s) {
        super(caster, s);
        middle = new Vec3(caster.getX(), floor(caster), caster.getZ());
    }

    /** The ground under somebody who may be in the air. */
    static double floor(LivingEntity e) {
        double y = AbilityGround.top(e.level(), (int) Math.floor(e.getX()), (int) Math.floor(e.getZ()), e.getY());
        return Double.isNaN(y) ? e.getY() : y;
    }

    @Override
    Vec3 startAt() {
        return middle == null ? caster.position() : middle;
    }

    @Override
    void tick() {
        if (t == 0) startCooldown();
        if (t < s.windUpTicks) {
            caster.setDeltaMovement(0, Math.min(0, caster.getDeltaMovement().y), 0);
            return;
        }
        if (t < s.shut()) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(middle, middle).inflate(s.radius), e -> Ability.canHit(caster, e))) {
            if (e.position().distanceTo(middle) < s.radius - 0.3) inside.add(e);       // also who walks in later
        }
        inside.removeIf(e -> !e.isAlive() || e.level() != level || !s.holdsIn && e.position().distanceTo(middle) > s.radius || e.position().distanceTo(middle) > s.radius + 24);
        for (LivingEntity e : inside) if (s.holdsIn) keep(e);
        int u = t - s.shut();
        if (u % 20 == 0) {
            if (s.slow > 0) for (LivingEntity e : inside) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, s.slow - 1, false, false));
            if (s.casterStrength > 0 && caster.position().distanceTo(middle) < s.radius) caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30, s.casterStrength - 1, false, false));
        }
        boolean last = t >= s.breaks();
        int beat = u % Math.max(1, s.strikeEvery);
        if (!last && s.damage > 0 && beat == s.strikeEvery - s.warnTicks) for (LivingEntity e : inside) tell(WARN, e.position(), new Vec3(e.getId(), 0, 0));
        if (last || s.damage > 0 && beat == 0 && u > 0) for (LivingEntity e : Set.copyOf(inside)) {
            float hurt = last ? s.lastDamage : s.damage;
            Vec3 away = e.position().subtract(middle).multiply(1, 0, 1);
            if (hurt > 0) hit(e, hurt, s.armor, last ? 5 : 3, (last && away.length() > 0.1 ? away.normalize().scale(0.6) : Vec3.ZERO).add(0, s.lift, 0));
        }
        if (last) end();
    }

    /** Back over the line, whoever tries to walk, fly or be thrown out. */
    private void keep(LivingEntity e) {
        Vec3 off = e.position().subtract(middle);
        double far = off.length(), edge = s.radius - 0.7;
        if (far <= edge) return;
        Vec3 in = off.scale(-1 / far);
        if (far > s.radius + 1) {                                        // a teleport, or a very hard throw
            Vec3 back = middle.add(off.multiply(1, 0, 1).normalize().scale(edge - 0.5)).add(0, 0.1, 0);
            e.teleportTo(back.x, back.y, back.z);
        }
        Vec3 v = e.getDeltaMovement();
        double out = -v.dot(in);
        e.setDeltaMovement(v.add(in.scale(Math.max(0, out) + 0.22)));
        e.hurtMarked = true;
    }

    /** The caster can do other things once it is shut. */
    @Override
    boolean busy() {
        return t < s.shut();
    }

    @Override
    boolean endsWithCaster() {
        return s.endsWithCaster || t < s.shut();
    }
}
