package com.example.examplemod.ability;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** Server. One running cast. Damage, pushes and the end of it are decided here; the picture is AbilityView's. */
abstract class AbilityCast<S extends AbilitySettings> {
    private static final double SEEN = 96;                               // blocks
    private static int last;

    final S s;
    final LivingEntity caster;
    final ServerLevel level;
    final int id = ++last & 0xFFFFFF, seed;
    /** Ticks since the call. tick() sees 0 first. */
    int t;
    /** True while a key or button is held for it. False for a command, a mob or a call from code: then nobody lets go. */
    boolean held;
    Item item;
    /** Times the damage and the push. A charge that loads this ability sets it. */
    float strength = 1;
    Consumer<LivingEntity> alsoTo = e -> { };
    private final Set<UUID> told = new HashSet<>();
    private boolean over;

    AbilityCast(LivingEntity caster, S s) {
        this.s = s;
        this.caster = caster;
        this.level = (ServerLevel) caster.level();
        this.seed = caster.getRandom().nextInt(256);
    }

    abstract void tick();

    /** The key was let go. */
    void letGo() {
    }

    /** While true, the caster cannot start another one. */
    boolean busy() {
        return true;
    }

    /** While true, nothing can hurt the caster. */
    boolean untouchable() {
        return false;
    }

    /** False when it goes on without the caster. */
    boolean endsWithCaster() {
        return true;
    }

    final boolean isOver() {
        return over;
    }

    /** Ends it. The clients play the closing part. */
    final void end() {
        if (over) return;
        over = true;
        send(new AbilityPacket(AbilityPacket.END, id, s.id, caster.getId(), seed, t, 0, Vec3.ZERO, Vec3.ZERO));
    }

    final void startCooldown() {
        Ability.cool(caster, s);
        if (item != null && !Ability.holdsTwo(item) && caster instanceof Player p) p.getCooldowns().addCooldown(item, s.cooldown());
    }

    // ---------------------------------------------------------------- to the clients

    /** Who sees it for the first time hears that it began, and how long ago. */
    final void introduce() {
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(caster) < SEEN * SEEN && told.add(p.getUUID())) {
                AbilityLoader.send(p, new AbilityPacket(AbilityPacket.START, id, s.id, caster.getId(), seed, t, held ? 1 : 0, startAt(), new Vec3(strength, 0, 0)));
            }
        }
    }

    /** A place that goes with the start. */
    Vec3 startAt() {
        return caster.position();
    }

    final void tell(int what, Vec3 a, Vec3 b) {
        send(new AbilityPacket(AbilityPacket.EVENT, id, s.id, caster.getId(), seed, t, what, a, b));
    }

    private void send(AbilityPacket packet) {
        for (ServerPlayer p : level.players()) if (told.contains(p.getUUID())) AbilityLoader.send(p, packet);
    }

    // ---------------------------------------------------------------- hitting

    /** Hurts it. If that worked: holds it for so many ticks, then throws it, and tells the clients. */
    final boolean hit(LivingEntity target, float damage, boolean armor, int hold, Vec3 thrown) {
        if (!Ability.hurt(caster, target, damage * strength, armor)) return false;
        thrown = thrown.scale(strength);
        Ability.hold(target, hold, thrown);
        send(new AbilityPacket(AbilityPacket.HIT, id, s.id, caster.getId(), seed, t, target.getId(), thrown, new Vec3(hold, damage * strength, 0)));
        if (s.fire() > 0) target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), s.fire() * 20));
        for (String line : s.effects()) {
            String[] part = line.trim().split("\\s+");
            AbilityLoader.effect(target, caster, part[0], part.length > 1 ? (int) (Float.parseFloat(part[1]) * 20) : 100, part.length > 2 ? Integer.parseInt(part[2]) - 1 : 0);
        }
        alsoTo.accept(target);
        return true;
    }
}
