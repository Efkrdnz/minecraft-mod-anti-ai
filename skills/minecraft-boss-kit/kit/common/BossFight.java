package com.example.examplemod.boss;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The whole fight, on the server: waking, choosing and timing attacks, phases, who is hit, stun, reset, end. Numbers: BossSettings. */
public final class BossFight {
    /** What the boss does. The client gets the same numbers. */
    public static final int WAIT = 0, INTRO = 1, FIGHT = 2, ATTACK = 3, PHASE = 4, STUN = 5, FALL = 6;
    /** Mobs that a boss has called carry this tag. They drop nothing. */
    public static final String ADD_TAG = "boss_add";

    /** One announced area, from its first tick to the end of the burning ground. */
    private static final class Mark {
        final BossSettings.Attack a;
        final BossZone zone;
        final int index, start, warn, travel, stay, seed;
        final Set<Integer> hit = new HashSet<>();
        boolean told;

        Mark(BossSettings.Attack a, int index, BossZone zone, int start, int warn, int travel, int stay, int seed) {
            this.a = a;
            this.index = index;
            this.zone = zone;
            this.start = start;
            this.warn = warn;
            this.travel = travel;
            this.stay = stay;
            this.seed = seed;
        }
    }

    private static final int FOREVER = 1 << 28;

    private final BossMob boss;
    private final BossSettings s;
    private final ServerBossEvent bar;
    private final List<Mark> marks = new ArrayList<>();
    private final Map<String, Integer> ready = new HashMap<>();         // attack name -> clock at which it may come again
    private final Set<UUID> fighters = new HashSet<>();
    private final Set<UUID> adds = new HashSet<>();
    private final Map<UUID, Integer> atWall = new HashMap<>();

    private int state = WAIT, age, phase = 1, clock;
    private Vec3 home;
    private float homeYaw;
    private LivingEntity target;
    private BossSettings.Attack attack, next, last;
    private int lockedAt, hitAt, endAt;                                 // of this attack, in its own age
    private Vec3 from, to;                                              // of a charge or a leap
    private BlockPos pillar;                                            // the charge ends in this one
    private float lockedYaw;
    private int chain, pause, absent, stuck, high, idle, stunRest, deflected;
    private Vec3 before = Vec3.ZERO;
    private boolean phaseDue, killing, calm, struck;                    // struck: this attack has hit somebody
    private DamageSource lastBlow;
    private Player lastPlayer;

    BossFight(BossMob boss, BossSettings settings) {
        this.boss = boss;
        this.s = settings;
        this.bar = new ServerBossEvent(boss.getDisplayName(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
    }

    // ---------------------------------------------------------------- what others may ask

    public int state() {
        return state;
    }

    public int phase() {
        return phase;
    }

    /** The attack that runs, or null. */
    public BossSettings.Attack attack() {
        return state == ATTACK ? attack : null;
    }

    public Vec3 home() {
        return home;
    }

    /** Players who are in the fight now: alive, in survival or adventure, in the arena. */
    public List<ServerPlayer> players() {
        List<ServerPlayer> in = new ArrayList<>();
        for (ServerPlayer p : level().players()) if (canFight(p) && inArena(p)) in.add(p);
        return in;
    }

    // ---------------------------------------------------------------- every tick, from BossMob

    void tick() {
        ServerLevel level = level();
        if (home == null) settle();
        clock++;
        age++;
        if (stunRest > 0) stunRest--;
        if (state != WAIT) watchPlayers();
        switch (state) {
            case WAIT -> sleep();
            case INTRO -> {
                if (target != null) turnTo(target.position(), 4);
                if (age == s.introTicks / 2) sound(s.soundWake, 1.6f, s.pitch);
                if (age >= s.introTicks) go(FIGHT, null);
            }
            case FIGHT -> choose();
            case ATTACK -> act();
            case PHASE -> changePhase();
            case STUN -> {
                boss.getNavigation().stop();
                if (age >= s.stunTicks) go(FIGHT, null);
            }
            default -> {
            }
        }
        if (phaseDue && state != FALL && state != PHASE) startPhase();
        tickMarks(level);
        if (state != WAIT) bar.setProgress(state == INTRO ? Math.min(1, age / (float) s.introTicks) : boss.getHealth() / boss.getMaxHealth());
    }

    /** Where it stands is its place, until somebody comes. */
    private void settle() {
        home = boss.position();
        homeYaw = boss.getYRot();
    }

    private void sleep() {
        if (boss.onGround() && boss.position().distanceToSqr(home) > 0.01) settle();
        if (age % 10 != 0) return;
        for (ServerPlayer p : level().players()) {
            if (canFight(p) && p.distanceToSqr(boss) < s.wakeRadius * s.wakeRadius && boss.hasLineOfSight(p)) {
                begin(p);
                return;
            }
        }
    }

    private void begin(LivingEntity first) {
        target = first;
        fighters.clear();
        for (ServerPlayer p : players()) fighters.add(p.getUUID());
        phase = 1;
        absent = 0;
        ready.clear();
        setHealthFor(Math.max(1, fighters.size()), 1);
        BossArena.Store store = BossArena.store(level());
        if (!s.wall.isEmpty() || !s.pillar.isEmpty()) store.arenas.computeIfAbsent(boss.getUUID(), id -> new BossArena(id, BlockPos.containing(home))).raise(level(), s, home, boss.getRandom());
        go(INTRO, null);
        ground();
        pause = 10;
    }

    /** The line round the arena, and the burning edge of this phase. */
    private void ground() {
        if (s.rim) marks.add(new Mark(s.edge, BossPacket.RIM, circle(home, s.arenaRadius, 0, s.edge), clock, 0, 0, FOREVER, seed()));
        float wide = BossSettings.per(s.phaseEdge, phase);
        if (wide > 0) marks.add(new Mark(s.edge, BossPacket.EDGE, circle(home, s.arenaRadius, s.arenaRadius - wide, s.edge), clock, Math.max(20, s.edge.warn), 0, FOREVER, seed()));
    }

    private static BossZone circle(Vec3 at, double size, double inner, BossSettings.Attack a) {
        return new BossZone(BossZone.CIRCLE, at.x, at.y, at.z, size, inner, 360, 0, 0, 1, a.height, 3);
    }

    // ---------------------------------------------------------------- players: who is there, who left, who is new

    private void watchPlayers() {
        if (state == FALL) return;
        List<ServerPlayer> in = players();
        if (age % 5 == 0) {
            for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (!in.contains(p)) bar.removePlayer(p);
            for (ServerPlayer p : in) {
                if (!bar.getPlayers().contains(p)) {
                    BossLoader.sendTo(p, BossPacket.bar(s, boss.getId(), bar.getId()));       // before the bar itself
                    bar.addPlayer(p);
                }
                if (fighters.add(p.getUUID())) setHealthFor(fighters.size(), boss.getHealth() / boss.getMaxHealth());
            }
        }
        if (target != null && !(target instanceof ServerPlayer p && in.contains(p))) target = null;
        absent = in.isEmpty() ? absent + 1 : 0;
        if (absent >= s.resetTicks) {
            reset();
            return;
        }
        lateComers();
        double far = flat(boss.position(), home);
        if (far > s.arenaRadius + 3 || Math.abs(boss.getY() - home.y) > 12) goHome();
    }

    /** With a wall: who stands against it from outside, back from the bed perhaps, is let in. */
    private void lateComers() {
        BossArena a = arena();
        if (a == null || !a.walled()) return;
        for (ServerPlayer p : level().players()) {
            double far = flat(p.position(), home);
            if (!canFight(p) || far < s.arenaRadius + 0.6 || far > s.arenaRadius + 2.4 || Math.abs(p.getY() - home.y) > 4) {
                atWall.remove(p.getUUID());
                continue;
            }
            if (atWall.merge(p.getUUID(), 1, Integer::sum) < 15) continue;
            atWall.remove(p.getUUID());
            Vec3 way = new Vec3(p.getX() - home.x, 0, p.getZ() - home.z).normalize().scale(s.arenaRadius - 2);
            double x = home.x + way.x, z = home.z + way.z;
            p.teleportTo(x, BossGround.under(level(), x, home.y + 1, z, 5), z);
        }
    }

    private boolean canFight(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && p.level() == boss.level();
    }

    private boolean inArena(Entity e) {
        return home != null && flat(e.position(), home) <= s.arenaRadius + 0.5 && e.getY() > home.y - 8 && e.getY() < home.y + 20;
    }

    private void setHealthFor(int players, float share) {
        double max = Math.min(1024, s.health * (1 + s.healthPerPlayer * (players - 1)));
        boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(max);
        boss.getAttribute(Attributes.ARMOR).setBaseValue(s.armor);
        boss.setHealth((float) max * share);
    }

    /** Nobody is left: as if nothing had happened. */
    public void reset() {
        clearMarks(true);
        removeAdds();
        leaveArena();
        bar.removeAllPlayers();
        fighters.clear();
        target = null;
        phase = 1;
        phaseDue = false;
        next = null;
        boss.setNoGravity(false);
        goHome();
        go(WAIT, null);
        setHealthFor(1, 1);
    }

    private void goHome() {
        level().sendParticles(ParticleTypes.POOF, boss.getX(), boss.getY() + 1, boss.getZ(), 12, 0.6, 0.8, 0.6, 0.02);
        boss.getNavigation().stop();
        boss.setDeltaMovement(Vec3.ZERO);
        boss.moveTo(home.x, home.y, home.z, homeYaw, 0);
        boss.setYHeadRot(homeYaw);
        if (state == ATTACK) go(FIGHT, null);
    }

    // ---------------------------------------------------------------- between two attacks

    private void choose() {
        if (target == null || age % 60 == 0) target = pickTarget();
        boss.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(BossSettings.per(s.phaseSpeed, phase));
        if (target == null) {                                            // all dead or outside
            if (flat(boss.position(), home) > 2) boss.getNavigation().moveTo(home.x, home.y, home.z, 1);
            return;
        }
        double range = range(target);
        double near = boss.getBbWidth() / 2 + 1.1;
        if (flat(boss.position(), target.position()) > near + 0.4) {
            if (age % 8 == 1) {
                Vec3 goal = inside(target.position(), 1.5);
                Path path = boss.getNavigation().createPath(BlockPos.containing(goal), 1);
                boolean reaches = path != null && path.canReach();
                boss.getNavigation().moveTo(path, 1);
                high = reaches && target.getY() - boss.getY() < 2.6 ? 0 : high + 8;
            }
            if (boss.position().distanceToSqr(before) < 0.0016) stuck++;
            else stuck = Math.max(0, stuck - 2);
        } else {
            boss.getNavigation().stop();
            if (target.getY() - boss.getY() < 2.6) high = 0;
            else high++;
        }
        before = boss.position();
        if (boss.getNavigation().isDone()) turnTo(target.position(), s.turnDegrees);
        else headTo(target.position());
        if (pause-- > 0 || calm) return;

        double above = target.getY() - boss.getY();                      // what cannot reach up there is not tried
        BossSettings.Attack a = next;
        next = null;
        if (a == null && (high > 50 || stuck > 50)) a = roll(x -> x.height >= 16 || stuck > 50 && x.move == BossSettings.Move.LEAP);     // a tower, a hole, a tree in the way
        if (a == null) a = roll(x -> above < x.height + 0.5 && range >= x.minRange && range <= x.maxRange && clock >= ready.getOrDefault(x.name, 0) && (x != last || s.attacks.size() < 3));
        if (a == null && idle++ > 70) a = roll(x -> (above < x.height + 0.5 || idle > 140) && (x.maxRange > 8 || range <= x.maxRange));
        if (a == null) {
            if (stuck > 160) {
                stuck = 0;
                goHome();
            }
            return;
        }
        start(a);
    }

    private BossSettings.Attack roll(Predicate<BossSettings.Attack> may) {
        float all = 0;
        for (BossSettings.Attack a : s.attacks.values()) if (a.in(phase) && a.weight > 0 && may.test(a) && !full(a)) all += a.weight;
        float at = boss.getRandom().nextFloat() * all;
        for (BossSettings.Attack a : s.attacks.values()) {
            if (a.in(phase) && a.weight > 0 && may.test(a) && !full(a) && (at -= a.weight) < 0) return a;
        }
        return null;
    }

    /** An attack that only calls helpers, and enough of them are alive. */
    private boolean full(BossSettings.Attack a) {
        if (a.adds.isEmpty() || a.damage > 0 || a.stay > 0) return false;
        adds.removeIf(id -> !(level().getEntity(id) instanceof LivingEntity e) || !e.isAlive());
        return adds.size() >= a.maxAdds;
    }

    /** The nearest one, but rather not the same as last time: nobody is forgotten, nobody gets everything. */
    private LivingEntity pickTarget() {
        RandomSource random = boss.getRandom();
        Map<ServerPlayer, Double> score = new HashMap<>();
        for (ServerPlayer p : players()) score.put(p, flat(p.position(), boss.position()) + (p == target ? 5 : 0) + random.nextDouble() * 5);
        return score.entrySet().stream().min(Comparator.comparingDouble(Map.Entry::getValue)).map(Map.Entry::getKey).orElse(null);
    }

    // ---------------------------------------------------------------- one attack

    /** Starts this attack now, whatever it is doing. False when it cannot: asleep, changing phase or dead. */
    public boolean start(BossSettings.Attack a) {
        if (state != FIGHT && state != ATTACK) return false;
        if (target == null) target = pickTarget();
        attack = a;
        idle = high = stuck = 0;
        lockedAt = -1;
        struck = false;
        from = to = null;
        pillar = null;
        boss.getNavigation().stop();
        go(ATTACK, a);
        sound(a.soundWarn, a.volumeWarn * 1.4f, a.pitchWarn);
        if (a.onStart != null) a.onStart.accept(boss);
        return true;
    }

    private void act() {
        BossSettings.Attack a = attack;
        boss.getNavigation().stop();
        if (lockedAt < 0) {
            if (target != null) turnTo(target.position(), s.turnDegrees * 1.4f);
            if (age < a.aim) return;
            if (!lock(a)) {                                             // nowhere to land, no room to run
                pause = 10;
                go(FIGHT, null);
                return;
            }
        }
        hold(lockedYaw);
        int warn = s.warn(a);
        if (from != null) {
            if (a.move == BossSettings.Move.LEAP) leap(warn);
            else charge();
        }
        if (age < endAt) return;
        boss.setNoGravity(false);
        ready.put(a.name, clock + a.cooldown);
        last = a;
        if (pillar != null) {
            BossArena arena = arena();
            if (arena != null) arena.breakPillar(level(), pillar);
            stun(true);
            return;
        }
        if (!a.then.isEmpty() && phase >= a.thenFrom && (struck || !a.thenOnHit) && target != null && ++chain < 5) {       // five in a row are the most, also when a string bites its tail
            start(s.attacks.get(a.then));
            return;
        }
        chain = 0;
        pause = s.pause(phase);
        target = pickTarget();
        go(FIGHT, null);
    }

    /** From here on nothing moves any more: the marks go down where they will hit. */
    private boolean lock(BossSettings.Attack a) {
        Vec3 me = boss.position();
        Vec3 way = target == null ? Vec3.directionFromRotation(0, boss.getYRot()) : target.position().subtract(me).multiply(1, 0, 1);
        way = way.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, boss.getYRot()) : way.normalize();
        int warn = s.warn(a), travel = a.travel;
        double size = a.size;
        List<BossZone> zones = new ArrayList<>();
        if (a.move == BossSettings.Move.CHARGE) {
            double run = freeRun(me, way, a.size);
            if (run < 2.5) return false;
            size = run + boss.getBbWidth() / 2 + 0.3;
            travel = travel > 0 ? Math.max(2, (int) Math.round(travel * run / a.size)) : Math.max(2, (int) Math.ceil(run / 0.85));
            from = me;
            to = me.add(way.scale(run));
            zones.add(zone(a, me, way, size));
        } else if (a.move == BossSettings.Move.LEAP) {
            Vec3 land = landing(target == null ? me : target.position());
            if (land == null) return false;
            from = me;
            to = land;
            zones.add(zone(a, land, way, size));
        } else {
            int count = Math.max(1, a.count);
            for (int i = 0; i < count; i++) {
                Vec3 dir = way;
                if (a.shape == BossSettings.Shape.LINE && count > 1) dir = way.yRot((float) Math.toRadians((i - (count - 1) / 2.0) * a.degrees / (count - 1)));
                Vec3 at = place(a, me, way, i, zones);
                if (at != null) zones.add(zone(a, at, dir, size));
            }
        }
        if (zones.isEmpty()) return false;
        lockedAt = age;
        lockedYaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
        int start = clock;
        for (BossZone z : zones) {
            marks.add(new Mark(a, a.index, z, start, warn, travel, a.stay, seed()));
            start += a.every;
        }
        hitAt = lockedAt + warn;
        endAt = lockedAt + (zones.size() - 1) * a.every + warn + travel + (a.then.isEmpty() || phase < a.thenFrom || a.thenOnHit ? s.recover(a) : 6);
        if (pillar != null) endAt = hitAt + travel;                    // the crash follows at once
        return true;
    }

    private BossZone zone(BossSettings.Attack a, Vec3 at, Vec3 dir, double size) {
        int shape = switch (a.shape) {
            case CIRCLE -> BossZone.CIRCLE;
            case ARC -> BossZone.ARC;
            case LINE -> BossZone.LINE;
        };
        return new BossZone(shape, at.x, at.y, at.z, size, a.inner, a.degrees, a.width, dir.x, dir.z, a.height, a.height >= 16 ? 16 : 3);
    }

    private Vec3 place(BossSettings.Attack a, Vec3 me, Vec3 way, int i, List<BossZone> before) {
        RandomSource random = boss.getRandom();
        return switch (a.at) {
            case SELF -> me;
            case AHEAD -> onGround(me.add(way.scale(a.ahead)), me.y, 3);
            case TARGET -> i == 0 && target != null ? feet(target, a) : near(a, target == null ? me : target.position(), before);
            case PLAYERS -> {
                List<ServerPlayer> in = players();
                if (in.isEmpty()) yield i == 0 ? me.add(way.scale(3)) : null;
                yield i < in.size() ? feet(in.get(i), a) : near(a, in.get(random.nextInt(in.size())).position(), before);
            }
            case ARENA -> {
                List<ServerPlayer> in = players();
                if (i == 0 && !in.isEmpty()) yield feet(in.get(random.nextInt(in.size())), a);
                for (int tries = 0; tries < 12; tries++) {
                    double angle = random.nextDouble() * Math.PI * 2, far = Math.sqrt(random.nextDouble()) * (s.arenaRadius - a.size);
                    Vec3 at = onGround(home.add(Math.cos(angle) * far, 0, Math.sin(angle) * far), home.y, 5);
                    if (apart(at, before, a.size * 1.7)) yield at;
                }
                yield null;
            }
        };
    }

    /** Beside somebody, not on top of the marks that are there: there is always a way out. */
    private Vec3 near(BossSettings.Attack a, Vec3 who, List<BossZone> before) {
        RandomSource random = boss.getRandom();
        for (int tries = 0; tries < 12; tries++) {
            double angle = random.nextDouble() * Math.PI * 2, far = a.size * (1.9 + random.nextDouble() * 1.8);
            Vec3 at = inside(onGround(who.add(Math.cos(angle) * far, 0, Math.sin(angle) * far), who.y, 5), a.size * 0.5);
            if (apart(at, before, a.size * 1.75)) return at;
        }
        return null;
    }

    private static boolean apart(Vec3 at, List<BossZone> others, double least) {
        for (BossZone z : others) if (Math.hypot(z.x - at.x, z.z - at.z) < least) return false;
        return true;
    }

    private Vec3 feet(LivingEntity e, BossSettings.Attack a) {
        return onGround(e.position(), e.getY(), a.height >= 16 ? 24 : 6);
    }

    private Vec3 onGround(Vec3 at, double y, int down) {
        return new Vec3(at.x, BossGround.under(level(), at.x, y, at.z, down), at.z);
    }

    /** How far the body fits along this way. Remembers a pillar that ends it. */
    private double freeRun(Vec3 me, Vec3 way, double most) {
        double y = me.y;
        for (double d = 0.5; d <= most; d += 0.5) {
            Vec3 at = me.add(way.scale(d));
            if (flat(at, home) > s.arenaRadius - boss.getBbWidth() / 2 + 0.4) return d - 0.5;
            double ground = BossGround.top(level(), Mth.floor(at.x), Mth.floor(at.z), y, 1, 2);
            if (!Double.isNaN(ground)) y = ground;
            AABB box = boss.getDimensions(boss.getPose()).makeBoundingBox(at.x, y + 0.05, at.z).deflate(0.05);
            if (!level().noCollision(boss, box)) {
                BossArena arena = arena();
                if (arena != null) for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
                    if (arena.isPillar(p)) pillar = p.immutable();
                }
                return d - 0.5;
            }
        }
        return most;
    }

    /** The nearest place where the body fits, from the target back to the boss. */
    private Vec3 landing(Vec3 goal) {
        Vec3 me = boss.position();
        for (int i = 0; i <= 8; i++) {
            Vec3 at = inside(goal.lerp(me, i / 8.0), boss.getBbWidth() / 2 + 0.3);
            at = onGround(at, Math.min(at.y, home.y + 3), 8);
            if (level().noCollision(boss, boss.getDimensions(boss.getPose()).makeBoundingBox(at.x, at.y + 0.05, at.z).deflate(0.05))) return at;
        }
        return null;
    }

    private Vec3 inside(Vec3 at, double margin) {
        double far = flat(at, home), most = s.arenaRadius - margin;
        return far <= most ? at : new Vec3(home.x + (at.x - home.x) * most / far, at.y, home.z + (at.z - home.z) * most / far);
    }

    private void charge() {
        int t = age - hitAt;
        int ticks = Math.max(1, marksTravel());
        if (t < 0 || t >= ticks) return;
        Vec3 at = from.lerp(to, (t + 1) / (double) ticks);
        double y = BossGround.top(level(), Mth.floor(at.x), Mth.floor(at.z), boss.getY(), 1, 3);
        boss.setPos(at.x, Double.isNaN(y) ? boss.getY() : y, at.z);
        boss.setDeltaMovement(Vec3.ZERO);
        if (t % 3 == 0) {
            sound(s.soundStep, 1.3f, s.pitch);
            dust(boss.position(), 10, 0.5);
        }
    }

    private int marksTravel() {
        for (Mark m : marks) if (m.a == attack && m.travel > 0) return m.travel;
        return 1;
    }

    /** In the air for the last ticks of the warning, down one tick before the hit. */
    private void leap(int warn) {
        int air = Math.min(16, warn - 2), t = age - (hitAt - 1 - air);
        if (t < 1 || t > air) return;
        if (t == 1) {
            boss.setNoGravity(true);
            dust(from, 14, 0.6);
            sound(s.soundStep, 1.5f, s.pitch * 0.8f);
        }
        double u = t / (double) air, high = 2.6 + flat(from, to) * 0.12;
        Vec3 at = from.lerp(to, u);
        boss.setPos(at.x, at.y + high * 4 * u * (1 - u), at.z);
        boss.setDeltaMovement(Vec3.ZERO);
        boss.fallDistance = 0;
        if (t == air) boss.setNoGravity(false);
    }

    // ---------------------------------------------------------------- marks and hits

    private void tickMarks(ServerLevel level) {
        for (Mark m : List.copyOf(marks)) {
            int t = clock - m.start;
            if (t < 0 || !marks.contains(m)) continue;
            if (!m.told) {
                m.told = true;
                BossLoader.send(boss, BossPacket.mark(s, boss.getId(), m.index, t, m.warn, m.travel, m.seed, m.zone));
                if (m.index == BossPacket.EDGE) soundAt(m.a.soundWarn, home, 1.4f, m.a.pitchWarn);
            }
            if (m.index == BossPacket.RIM) continue;
            if (t == m.warn) {
                soundAt(m.a.soundHit, new Vec3(m.zone.x, m.zone.y, m.zone.z), m.a.volumeHit * 1.5f, m.a.pitchHit);
                if (m.a.onStrike != null) m.a.onStrike.accept(boss, new Vec3(m.zone.x, m.zone.y, m.zone.z));
                if (!m.a.adds.isEmpty()) callAdd(level, m);
            }
            if (t >= m.warn && t <= m.warn + m.travel) strike(level, m, t - m.warn);
            if (m.stay > 0 && t > m.warn + m.travel && (t - m.warn - m.travel) % 10 == 0) burn(level, m);
            if (t >= m.warn + m.travel + m.stay) marks.remove(m);
        }
    }

    private void strike(ServerLevel level, Mark m, int t) {
        if (m.a.damage <= 0 && m.a.onHit == null && m.a.effect.isEmpty()) return;
        double front = m.travel <= 0 ? 1 : (t + 1) / (double) m.travel, behind = m.travel <= 0 ? -1 : front - Math.max(2.0 / m.travel, 1.2 / m.zone.size);
        for (LivingEntity e : in(level, m.zone)) {
            double way = m.zone.way(e.getX(), e.getZ());
            if (way > front || way < behind || !m.hit.add(e.getId())) continue;
            if (m.a.jump && !e.onGround() && !e.isPassenger()) {
                m.hit.remove(e.getId());                                // still in the air: it may come down on it
                continue;
            }
            hurt(m, e);
        }
    }

    private void hurt(Mark m, LivingEntity e) {
        BossSettings.Attack a = m.a;
        DamageSource source = boss.damageSources().mobAttack(boss);
        if (!a.shield && e.isUsingItem()) e.stopUsingItem();
        boolean blocked = e.isDamageSourceBlocked(source);
        boolean hurt = a.damage <= 0 || e.hurt(source, s.hurts(a.damage));
        if (blocked) {
            if (a.shieldStuns) stun(false);
            return;
        }
        if (!hurt) return;
        if (a == attack && !struck) {
            struck = true;
            if (a.thenOnHit) endAt = Math.min(endAt, age + 12);         // time to be dragged there
        }
        if (a.pullTo >= 0) {
            Vec3 way = new Vec3(boss.getX() - e.getX(), 0, boss.getZ() - e.getZ());
            double far = Math.max(0, way.length() - a.pullTo) * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            way = way.normalize().scale(far / (e instanceof Player ? 2.52 : 5));       // so many times its speed it flies before the ground stops it. A player hears of it a tick late, already braked: measured
            e.setDeltaMovement(way.x, 0.34, way.z);
            e.hurtMarked = true;
        } else if (a.knockback != 0 || a.lift != 0) {
            Vec3 way = push(m, e);
            double keep = 1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), far = a.knockback * 0.55 * keep;
            Vec3 v = e.getDeltaMovement();                              // the game itself has already thrown it up a little
            e.setDeltaMovement(v.x * 0.3 + way.x * far, a.lift > 0 ? 0.1 + a.lift * keep : v.y, v.z * 0.3 + way.z * far);
            e.hurtMarked = true;
        }
        if (a.fireTicks > 0) BossVersion.burn(e, a.fireTicks);
        if (!a.effect.isEmpty()) BossVersion.effect(e, a.effect, a.effectTicks, a.effectLevel - 1, boss);
        if (a.onHit != null) a.onHit.accept(boss, e);
    }

    /** Away from the boss, out of the way of a charge, or away from the middle of a mark that lies somewhere else. */
    private Vec3 push(Mark m, LivingEntity e) {
        BossSettings.Attack a = m.a;
        boolean own = a.at == BossSettings.At.SELF || a.at == BossSettings.At.AHEAD;
        Vec3 way = new Vec3(e.getX() - (own ? boss.getX() : m.zone.x), 0, e.getZ() - (own ? boss.getZ() : m.zone.z));
        if (a.move == BossSettings.Move.CHARGE) {
            double side = (e.getX() - m.zone.x) * m.zone.dirZ - (e.getZ() - m.zone.z) * m.zone.dirX;
            double s = Math.abs(side) < 0.05 ? (e.getId() & 1) * 2 - 1 : Math.signum(side);
            way = new Vec3(m.zone.dirZ * s + m.zone.dirX * 0.45, 0, -m.zone.dirX * s + m.zone.dirZ * 0.45);
        }
        return way.lengthSqr() < 0.04 ? Vec3.directionFromRotation(0, boss.getYRot()) : way.normalize();                    // right under it: to the front
    }

    private void burn(ServerLevel level, Mark m) {
        for (LivingEntity e : in(level, m.zone)) {
            if (!e.onGround() && e.getY() > m.zone.y + 1.2 || !e.hurt(boss.damageSources().mobAttack(boss), s.hurts(m.a.stayDamage))) continue;
            if (!m.a.effect.isEmpty()) BossVersion.effect(e, m.a.effect, m.a.effectTicks, m.a.effectLevel - 1, boss);
            if (m.a.fireTicks > 0) BossVersion.burn(e, m.a.fireTicks);
        }
    }

    /** Players, their animals, villagers, golems. Not the boss's own side. */
    private List<LivingEntity> in(ServerLevel level, BossZone z) {
        int[] b = z.bounds();
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(b[0], z.y - z.down - 1, b[1], b[2] + 1, z.y + z.up + 1, b[3] + 1),
                e -> e != boss && e.isAlive() && !(e instanceof Enemy) && !(e instanceof ArmorStand) && !(e instanceof Player p && !canFight(p)) && z.hits(e.getX(), e.getY(), e.getZ()));
    }

    private void callAdd(ServerLevel level, Mark m) {
        adds.removeIf(id -> !(level.getEntity(id) instanceof LivingEntity e) || !e.isAlive());
        if (adds.size() >= m.a.maxAdds) return;
        Entity e = BossVersion.create(level, m.a.adds);
        if (e == null) return;
        e.moveTo(m.zone.x, m.zone.y, m.zone.z, boss.getRandom().nextFloat() * 360, 0);
        e.addTag(ADD_TAG);
        if (e instanceof Mob mob) {
            BossVersion.finish(level, mob);
            mob.setPersistenceRequired();
            if (target != null) mob.setTarget(target);
        }
        level.addFreshEntity(e);
        adds.add(e.getUUID());
    }

    private void removeAdds() {
        for (UUID id : adds) {
            Entity e = level().getEntity(id);
            if (e == null) continue;
            level().sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 0.8, e.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
            e.discard();
        }
        adds.clear();
    }

    /** all: also the line round the arena and the burning edge. */
    private void clearMarks(boolean all) {
        marks.removeIf(m -> all || m.index >= 0);
        BossLoader.send(boss, BossPacket.clear(s, boss.getId(), all));
    }

    // ---------------------------------------------------------------- phases, stun, being hit

    /** Health stops at the line of the next phase until the change has been seen. */
    float gate(float health) {
        if (killing || state == WAIT || state == FALL || phase > s.phaseAt.length) return health;
        float line = s.phaseAt[phase - 1] * boss.getMaxHealth();
        if (state == PHASE) line = Math.min(line, boss.getHealth());
        if (health > line || boss.getHealth() < line) return health;
        if (state != PHASE) phaseDue = true;
        return line;
    }

    private void startPhase() {
        phaseDue = false;
        clearMarks(true);
        boss.setNoGravity(false);
        boss.getNavigation().stop();
        phase++;
        go(PHASE, null);
    }

    private void changePhase() {
        boss.getNavigation().stop();
        if (target != null) turnTo(target.position(), 4);
        if (age == s.phaseTicks * 2 / 5) {
            sound(s.soundPhase, 2, s.pitch);
            dust(boss.position(), 40, 1.6);
            for (ServerPlayer p : players()) {
                double dx = p.getX() - boss.getX(), dz = p.getZ() - boss.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
                if (l > s.phasePush) continue;
                p.setDeltaMovement(dx / l * 1.1, 0.35, dz / l * 1.1);
                p.hurtMarked = true;
            }
        }
        if (age < s.phaseTicks) return;
        ground();
        ready.clear();
        pause = 15;
        go(FIGHT, null);
    }

    /** always: also right after the last time. A shield has to wait. */
    public void stun(boolean always) {
        if (state != ATTACK && state != FIGHT || !always && stunRest > 0) return;
        stunRest = s.stunRest;
        clearMarks(false);
        boss.setNoGravity(false);
        pause = 20;
        sound(s.soundStun, 1.4f, s.pitch);
        go(STUN, null);
    }

    /** What a blow does to it: 0 nothing, 1 as usual, more while it is stunned. */
    float takes(DamageSource source) {
        if (source.getEntity() instanceof Player p) {
            if (!inArena(p)) return refuse();
            lastPlayer = p;
        } else if (s.onlyPlayersHurt && !(source.getEntity() instanceof OwnableEntity pet && pet.getOwner() instanceof Player)) {
            return 0;
        }
        if (state == WAIT) {
            if (source.getEntity() instanceof Player p && canFight(p)) begin(p);
            return source.getEntity() instanceof Player p && !canFight(p) ? 1 : 0;
        }
        if (state == INTRO || state == PHASE || state == FALL) return refuse();
        return state == STUN ? s.stunDamage : 1;
    }

    private float refuse() {
        if (clock - deflected > 4) {
            deflected = clock;
            sound(s.soundDeflect, 0.35f, 1.5f);
            level().sendParticles(ParticleTypes.CRIT, boss.getX(), boss.getY() + boss.getBbHeight() * 0.6, boss.getZ(), 5, 0.4, 0.4, 0.4, 0.1);
        }
        return 0;
    }

    /** /kill and the void: no phase stops them. */
    void killing(boolean on) {
        killing = on;
    }

    // ---------------------------------------------------------------- the end

    void fall(DamageSource source) {
        if (state == FALL) return;
        lastBlow = source;
        if (home == null) settle();
        clearMarks(true);
        removeAdds();
        boss.setNoGravity(false);
        boss.getNavigation().stop();
        boss.setDeltaMovement(0, Math.min(0, boss.getDeltaMovement().y), 0);
        bar.setProgress(0);
        go(FALL, null);
        sound(s.soundFall, 1.6f, s.pitch);
    }

    void tickFall() {
        if (home == null) settle();
        if (state != FALL) fall(boss.damageSources().generic());        // the world was loaded in the middle of it
        age++;
        if (age == s.deathTicks * 5 / 8) {
            sound(s.soundStep, 2, s.pitch * 0.7f);
            dust(boss.position(), 40, 1.4);
        }
        if (age < s.deathTicks) return;
        leaveArena();
        bar.removeAllPlayers();
        dust(boss.position(), 60, 1.6);
        boss.end(lastBlow == null ? boss.damageSources().generic() : lastBlow, lastPlayer);
    }

    /** The entity goes for good: win, /kill, or another mod removed it. */
    void removed() {
        bar.removeAllPlayers();
        removeAdds();
        leaveArena();
        BossLoader.send(boss, BossPacket.clear(s, boss.getId(), true));
    }

    private void leaveArena() {
        BossArena a = arena();
        if (a != null) a.leave();
    }

    private BossArena arena() {
        return BossArena.store(level()).arenas.get(boss.getUUID());
    }

    // ---------------------------------------------------------------- somebody starts or stops seeing it

    void seen(ServerPlayer p) {
        BossLoader.sendTo(p, BossPacket.act(s, boss.getId(), state, attack == null || state != ATTACK ? BossPacket.NONE : attack.index, phase, age));
        for (Mark m : marks) if (m.told) BossLoader.sendTo(p, BossPacket.mark(s, boss.getId(), m.index, clock - m.start, m.warn, m.travel, m.seed, m.zone));
    }

    void unseen(ServerPlayer p) {
        bar.removePlayer(p);
    }

    // ---------------------------------------------------------------- saving

    void save(CompoundTag tag) {
        if (home == null) return;
        CompoundTag t = new CompoundTag();
        t.putInt("state", state == FALL || state == WAIT ? state : FIGHT);
        t.putInt("phase", state == PHASE ? phase : phaseDue ? phase + 1 : phase);
        t.putInt("fighters", Math.max(1, fighters.size()));
        t.putDouble("x", home.x);
        t.putDouble("y", home.y);
        t.putDouble("z", home.z);
        t.putFloat("yaw", homeYaw);
        ListOfIds.save(t, "fighterIds", fighters);
        ListOfIds.save(t, "adds", adds);
        tag.put("BossFight", t);
    }

    void load(CompoundTag tag) {
        if (!tag.contains("BossFight")) return;
        CompoundTag t = tag.getCompound("BossFight");
        state = t.getInt("state");
        phase = Mth.clamp(t.getInt("phase"), 1, s.phases());
        home = new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
        homeYaw = t.getFloat("yaw");
        ListOfIds.load(t, "fighterIds", fighters);
        ListOfIds.load(t, "adds", adds);
        pause = 50;                                                     // time to find one's feet
        if (state != WAIT && state != FALL) ground();
        if (state == FALL) state = FIGHT;                               // tickFall starts the end anew
        boss.setNoGravity(false);
    }

    private static final class ListOfIds {
        static void save(CompoundTag t, String key, Set<UUID> ids) {
            long[] raw = new long[ids.size() * 2];
            int i = 0;
            for (UUID id : ids) {
                raw[i++] = id.getMostSignificantBits();
                raw[i++] = id.getLeastSignificantBits();
            }
            t.putLongArray(key, raw);
        }

        static void load(CompoundTag t, String key, Set<UUID> ids) {
            long[] raw = t.getLongArray(key);
            for (int i = 0; i + 1 < raw.length; i += 2) ids.add(new UUID(raw[i], raw[i + 1]));
        }
    }

    // ---------------------------------------------------------------- for /boss

    void jumpToPhase(int to) {
        phase = Mth.clamp(to, 1, s.phases()) - 1;
        killing = true;
        boss.setHealth(boss.getMaxHealth() * (phase == 0 ? 1 : s.phaseAt[phase - 1]));
        killing = false;
        startPhase();
    }

    void calm(boolean on) {
        calm = on;
    }

    // ---------------------------------------------------------------- small things

    private void go(int state, BossSettings.Attack a) {
        this.state = state;
        this.attack = a;
        age = 0;
        BossLoader.send(boss, BossPacket.act(s, boss.getId(), state, a == null ? BossPacket.NONE : a.index, phase, 0));
    }

    private ServerLevel level() {
        return (ServerLevel) boss.level();
    }

    private int seed() {
        return boss.getRandom().nextInt();
    }

    private double range(LivingEntity e) {
        return Math.max(0, flat(e.position(), boss.position()) - boss.getBbWidth() / 2);
    }

    static double flat(Vec3 a, Vec3 b) {
        return Math.hypot(a.x - b.x, a.z - b.z);
    }

    private void turnTo(Vec3 at, float degrees) {
        double dx = at.x - boss.getX(), dz = at.z - boss.getZ();
        if (dx * dx + dz * dz < 0.01) return;
        hold(Mth.approachDegrees(boss.getYRot(), (float) Math.toDegrees(Math.atan2(-dx, dz)), degrees));
        headTo(at);
    }

    private void hold(float yaw) {
        boss.setYRot(yaw);
        boss.yBodyRot = yaw;
        boss.setYHeadRot(yaw);
    }

    private void headTo(Vec3 at) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(at.x - boss.getX()), at.z - boss.getZ()));
        boss.setYHeadRot(boss.getYRot() + Mth.clamp(Mth.wrapDegrees(yaw - boss.getYRot()), -50, 50));
        boss.setXRot(Mth.clamp((float) Math.toDegrees(Math.atan2(boss.getEyeY() - at.y - 1.6, flat(at, boss.position()))), -30, 40));
    }

    private void sound(String id, float volume, float pitch) {
        soundAt(id, boss.position().add(0, boss.getBbHeight() * 0.6, 0), volume, pitch);
    }

    private void soundAt(String id, Vec3 at, float volume, float pitch) {
        if (id.isEmpty() || volume * s.volume <= 0) return;
        level().playSound(null, at.x, at.y, at.z, BossVersion.sound(id), SoundSource.HOSTILE, volume * s.volume, pitch * (0.95f + boss.getRandom().nextFloat() * 0.1f));
    }

    /** Bits of the ground it stands on. */
    private void dust(Vec3 at, int many, double wide) {
        BlockState under = level().getBlockState(BlockPos.containing(at.x, at.y - 0.2, at.z));
        if (!under.isAir()) level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), at.x, at.y + 0.1, at.z, many, wide, 0.1, wide, 0.15);
    }
}
