package com.example.examplemod.vfx;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server side of one swing. Sends the picture once, then hits each target on the tick on which the edge passes it, so
 * the damage and the drawing agree without another packet. Server thread only.
 */
public final class SlashAttack {
    private static final float HEIGHT = 0.55f;                       // the same as the height of the VfxKind

    private static final class Swing {
        final LivingEntity attacker;
        final ServerLevel level;
        final SlashLook look;
        final float yaw, pitch, damage;
        final long began;
        final Set<Integer> done = new HashSet<>();

        Swing(LivingEntity attacker, ServerLevel level, SlashLook look, float damage) {
            this.attacker = attacker;
            this.level = level;
            this.look = look;
            this.yaw = attacker.getYRot();
            this.pitch = attacker.getXRot();
            this.damage = damage;
            this.began = level.getGameTime();
        }
    }

    private static final List<Swing> LIVE = new ArrayList<>();

    private SlashAttack() {
    }

    /** Call it on the server when the swing goes active, after the wind-up. */
    public static void swing(LivingEntity attacker, SlashLook look, float damage) {
        if (!(attacker.level() instanceof ServerLevel level)) return;
        ServerVfx.attach(attacker, kind(look));
        LIVE.add(new Swing(attacker, level, look, damage));
    }

    /** End of every server tick, beside ServerVfx.tick. */
    public static void tick(long gameTime) {
        // Dead, over, or gone through a portal: the swing ends there.
        LIVE.removeIf(s -> !s.attacker.isAlive() || s.attacker.level() != s.level || gameTime - s.began >= s.look.life());
        for (Swing s : List.copyOf(LIVE)) {                          // a copy: a hit may start a counter-swing
            int age = (int) (gameTime - s.began);
            for (SlashLook.Cut cut : s.look.cuts) hit(s, cut, SlashTimeline.head(age - cut.delay(), cut.life()));
        }
    }

    /** Server stopped, beside ServerVfx.clear. */
    public static void clear() {
        LIVE.clear();
    }

    private static void hit(Swing s, SlashLook.Cut cut, float head) {
        if (head < 0) return;
        Vec3 centre = s.attacker.position().add(0, s.attacker.getBbHeight() * HEIGHT, 0);
        SlashShape.Plane plane = SlashShape.plane(cut, s.yaw, s.pitch);
        double reach = cut.reach() + 0.4;
        for (LivingEntity target : s.level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(centre, reach * 2, reach * 2, reach * 2),
                t -> t != s.attacker && t.isAlive() && !t.isSpectator() && !s.attacker.isAlliedTo(t))) {
            if (s.done.contains(target.getId())) continue;
            Vec3 to = target.getBoundingBox().getCenter().subtract(centre);
            if (Math.sqrt(to.x * to.x + to.z * to.z) - target.getBbWidth() / 2 > reach) continue;
            float along = SlashShape.along(plane, cut.span(), (float) to.x, (float) to.y, (float) to.z);
            if (along < 0 || along > 1 || along > head) continue;    // outside the swing, or the edge is not there yet
            if (!s.attacker.hasLineOfSight(target)) continue;
            s.done.add(target.getId());                              // once per swing, also when two cuts cross on it
            if (!target.hurt(source(s.attacker), s.damage)) continue;

            // The line lies on the target's near side and points the way the blade went.
            float[] way = SlashShape.tangent(plane, cut.span(), along);
            Vec3 at = target.getBoundingBox().getCenter().subtract(to.normalize().scale(target.getBbWidth() / 2));
            float yaw = (float) Math.toDegrees(Math.atan2(-way[0], way[2]));
            float pitch = (float) -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, way[1]))));
            ServerVfx.play(s.level, cut.ramp() == SlashLook.Ramp.CLAW ? VfxKind.SLASH_LINE_CLAW : VfxKind.SLASH_LINE, at, yaw, pitch);
        }
    }

    private static DamageSource source(LivingEntity attacker) {
        return attacker instanceof Player player ? attacker.damageSources().playerAttack(player) : attacker.damageSources().mobAttack(attacker);
    }

    private static VfxKind kind(SlashLook look) {
        return switch (look) {
            case LEVEL -> VfxKind.SLASH_LEVEL;
            case BACKHAND -> VfxKind.SLASH_BACKHAND;
            case RISING -> VfxKind.SLASH_RISING;
            case CRIT -> VfxKind.SLASH_CRIT;
            case CLAW -> VfxKind.SLASH_CLAW;
            case RAKE -> VfxKind.SLASH_RAKE;
        };
    }
}
