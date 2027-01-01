package com.example.examplemod.ability;

import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Server: one beam. Wind-up, then hits along a line that follows the caster's view, then one last push. */
final class Beam extends AbilityCast<BeamSettings> {
    private Vec3 way;

    Beam(LivingEntity caster, BeamSettings s) {
        super(caster, s);
        way = caster.getLookAngle();
    }

    @Override
    void tick() {
        if (t == 0) startCooldown();
        way = follow(way, caster.getLookAngle(), s.turnDegrees);
        if (!(caster instanceof Player)) caster.setDeltaMovement(caster.getDeltaMovement().multiply(s.walk, 1, s.walk));
        int u = t - s.windUpTicks;
        if (u < 0) return;
        if (u == 0 && s.recoil > 0) {
            caster.setDeltaMovement(caster.getDeltaMovement().add(way.multiply(-s.recoil, 0, -s.recoil)));
            caster.hurtMarked = true;
        }
        boolean last = u >= s.fireTicks;
        if (last || u % Math.max(1, s.hitEvery) == 0) strike(last);
        if (last) end();
    }

    private void strike(boolean last) {
        float hurt = last ? s.lastDamage : s.damage;
        if (hurt <= 0) return;
        Vec3 from = caster.getEyePosition(), to = reach(caster, s, strength, way);
        for (LivingEntity e : inside(caster, s, strength, from, to)) {
            Vec3 thrown = last ? new Vec3(way.x, Math.max(0.28, way.y * 0.6 + 0.2), way.z).scale(s.lastPush) : way.multiply(s.push, 0, s.push);
            hit(e, hurt, s.armor, last ? 3 : Math.max(1, s.hitEvery - 2), thrown);
        }
    }

    // ---------------------------------------------------------------- both sides

    /** Turns one direction toward another, at most so many degrees. */
    static Vec3 follow(Vec3 from, Vec3 to, double degrees) {
        double angle = Math.acos(Math.max(-1, Math.min(1, from.dot(to)))), most = Math.toRadians(degrees);
        if (angle <= most || angle < 1.0E-4) return to;
        double k = most / angle, a = Math.sin((1 - k) * angle) / Math.sin(angle), b = Math.sin(k * angle) / Math.sin(angle);
        Vec3 out = from.scale(a).add(to.scale(b));
        return out.lengthSqr() < 1.0E-6 ? to : out.normalize();
    }

    /** Where the ray ends: a block, the first target if it does not go through, or its full length. */
    static Vec3 reach(LivingEntity caster, BeamSettings s, float strength, Vec3 way) {
        Vec3 from = caster.getEyePosition(), to = ground(caster, s, way).getLocation();
        if (s.pierce) return to;
        List<LivingEntity> hit = inside(caster, s, strength, from, to);
        return hit.isEmpty() ? to : from.add(way.scale(Math.max(1, hit.get(0).getBoundingBox().getCenter().subtract(from).dot(way))));
    }

    /** Blocks. A charge that loaded it makes it thinner or thicker. */
    static double wide(BeamSettings s, float strength) {
        return s.width * (0.5 + 0.5 * strength);
    }

    static BlockHitResult ground(LivingEntity caster, BeamSettings s, Vec3 way) {
        Vec3 from = caster.getEyePosition(), to = from.add(way.scale(s.length));
        BlockHitResult hit = caster.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        return hit.getType() == HitResult.Type.MISS ? BlockHitResult.miss(to, hit.getDirection(), hit.getBlockPos()) : hit;
    }

    /** Everybody in the ray, the nearest first. Only the first one if it does not go through. */
    static List<LivingEntity> inside(LivingEntity caster, BeamSettings s, float strength, Vec3 from, Vec3 to) {
        double r = wide(s, strength) * 0.4;
        List<LivingEntity> found = caster.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(r + 1), e -> {
            AABB box = e.getBoundingBox().inflate(r);
            return Ability.canHit(caster, e) && (box.contains(from) || box.clip(from, to).isPresent());
        });
        found.sort(Comparator.comparingDouble(e -> e.distanceToSqr(caster)));
        return s.pierce || found.isEmpty() ? found : found.subList(0, 1);
    }
}
