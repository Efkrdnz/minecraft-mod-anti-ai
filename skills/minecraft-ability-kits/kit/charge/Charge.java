package com.example.examplemod.ability;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Server: one charge. Grows while it is held, then a wall runs ahead over the ground, or another ability goes off with the strength of the stage. */
final class Charge extends AbilityCast<ChargeSettings> {
    /** Event: let go. a = the way, b.x = the stage. */
    static final int GO = 1;

    private final Set<LivingEntity> met = new HashSet<>();
    private boolean let;
    private int went = -1, stage;
    private Vec3 way = Vec3.ZERO, from = Vec3.ZERO;

    Charge(LivingEntity caster, ChargeSettings s) {
        super(caster, s);
    }

    @Override
    void letGo() {
        let = true;
    }

    @Override
    void tick() {
        if (went < 0) {
            if (!(caster instanceof Player)) caster.setDeltaMovement(caster.getDeltaMovement().multiply(s.walk, 1, s.walk));
            stage = s.stage(t);
            boolean late = held ? s.holdTicks > 0 && t >= s.full() + s.holdTicks : t >= s.full() + 3;
            if (stage == 0 || !let && !late) return;
            went = t;
            way = flat(caster);
            startCooldown();
            tell(GO, way, new Vec3(stage, 0, 0));
        }
        int u = t - went - s.swingTicks;
        if (u < 0) return;
        if (u == 0) {
            way = flat(caster);
            from = caster.position();
            if (s.then != null) {
                Ability.follow(this, s.then, s.thenStrength[stage - 1]);
                end();
                return;
            }
            if (s.recoil > 0) {
                caster.setDeltaMovement(caster.getDeltaMovement().add(way.scale(-s.recoil * stage / 3.0)));
                caster.hurtMarked = true;
            }
        }
        u -= s.wait(stage);
        if (u < 0) return;
        double far = u * s.speed + 1.2, reach = s.reach[stage - 1];
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(reach + 3), e -> Ability.canHit(caster, e) && !met.contains(e))) {
            Vec3 to = e.position().subtract(from);
            double ahead = to.dot(way) - e.getBbWidth() / 2, side = Math.abs(to.x * way.z - to.z * way.x) - e.getBbWidth() / 2;
            if (ahead > Math.min(far, reach) || ahead < -0.8 || side > half(s, stage, Math.max(0, ahead)) || Math.abs(to.y) > 2.6 || !caster.hasLineOfSight(e)) continue;
            met.add(e);
            double k = s.thrown[stage - 1];
            hit(e, s.damage[stage - 1], s.armor, 2 + stage, way.scale(k).add(0, 0.22 + 0.18 * k, 0));
        }
        if (far >= reach) end();
    }

    static Vec3 flat(LivingEntity e) {
        return Vec3.directionFromRotation(0, e.getYRot());
    }

    /** Half the width of the wall so far ahead: it starts at a third and opens. */
    static double half(ChargeSettings s, int stage, double ahead) {
        return s.width[stage - 1] / 2 * (0.4 + 0.6 * Math.min(1, ahead / s.reach[stage - 1]));
    }

    @Override
    boolean busy() {
        return went < 0 || t < went + s.swingTicks + 4;
    }
}
