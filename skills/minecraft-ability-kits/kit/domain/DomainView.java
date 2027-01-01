package com.example.examplemod.ability;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Client: the picture of one domain. t counts from the call, v from the moment it spreads, w from the moment it is shut, b from the moment it breaks. */
final class DomainView extends AbilityView<DomainSettings> {
    private static final int BREAK = 40;

    private record Mark(int entity, Vec3 at, int born) {
    }

    private record Spike(Vec3 at, int born, int salt) {
    }

    private record Ripple(Vec3 at, int born, int size, int salt) {
    }

    private final int[] ramp, night, water;
    private final Vec3 middle;
    private final List<Mark> marks = new ArrayList<>();
    private final List<Spike> spikes = new ArrayList<>();
    private final List<Ripple> ripples = new ArrayList<>();
    private final Map<Integer, Vec3> steps = new HashMap<>();
    private double turn;
    private Vec3 toMoon = new Vec3(0, 0, 1);
    private AbilityGround ground;
    private boolean paged, pagedEnd, begun;
    private int struckAt = -99;

    DomainView(DomainSettings s, AbilityPacket start) {
        super(s, start);
        ramp = AbilityColor.ramp(s.color, s.shades);
        night = night(ramp, s.night);
        water = new int[]{night[1], night[2], night[2], ramp[2], ramp[3]};
        middle = start.a();
    }

    /** Two dark shades close to each other for the place itself, so that it is calm and the strikes stand out. */
    private static int[] night(int[] ramp, float night) {
        return new int[]{mix(ramp[0], 0x04040A, night * 0.9), mix(mix(ramp[0], ramp[1], 0.42), 0x04040A, night * 0.5), mix(ramp[1], 0x04040A, night * 0.3), mix(ramp[3], ramp[2], 0.25), ramp[4]};
    }

    private static int mix(int a, int b, double k) {
        int out = 0;
        for (int i = 16; i >= 0; i -= 8) {
            int x = a >> i & 255, y = b >> i & 255;
            out |= (int) Math.round(x + (y - x) * Math.max(0, Math.min(1, k))) << i;
        }
        return out;
    }

    /** asy_rand of ability_fx.glsl in Java: the water has to know where the sky draws the moon. */
    private static double moon(int n, int seed) {
        return (scramble(n * 0x9E3779B1 + scramble(seed)) >>> 8) / 16777216.0;
    }

    private static int scramble(int h) {
        h ^= h >>> 16;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        h *= 0xC2B2AE35;
        return h ^ h >>> 16;
    }

    /** Where the moon stands, seen from the middle. */
    private Vec3 toMoon(int seed) {
        double beside = (moon(7, seed) < 0.5 ? -1 : 1) * (0.30 + 0.14 * moon(8, seed)), yaw = Math.toRadians(turn);
        return new Vec3(Math.sin(beside) * Math.cos(yaw) - Math.cos(beside) * Math.sin(yaw), 0, Math.sin(beside) * Math.sin(yaw) + Math.cos(beside) * Math.cos(yaw));
    }

    private boolean brokenOff() {
        return endedAt >= 0 && endedAt < s.windUpTicks;
    }

    /** Ticks since it breaks, below 0 before. */
    private double b(double time) {
        return Math.max(time - s.breaks(), endedAt >= 0 ? time - endedAt : -999);
    }

    private double shut(double time) {
        return clamp((time - s.windUpTicks) / s.closeTicks);
    }

    private boolean inside(Vec3 p) {
        return p.distanceTo(middle) < s.radius * 0.97;
    }

    private boolean meInside() {
        return mc().player != null && inside(mc().player.position().add(0, 0.5, 0));
    }

    @Override
    boolean over() {
        return brokenOff() || b(age) > BREAK + 8;
    }

    // ---------------------------------------------------------------- once per tick

    @Override
    void tick() {
        if (brokenOff()) return;
        LivingEntity e = caster();
        if (age == 0 || !begun) {
            begun = true;
            if (age < 3) AbilitySounds.play(s.soundPose, middle.add(0, 1, 0), s.volume * s.volumePose, s.pitch * 18f / Math.max(6, s.windUpTicks));
            AbilitySounds.loop(s.soundLoop, this::ear, s.volume * s.volumeLoop, s.pitch, () -> age >= s.windUpTicks && b(age) < 0 && meInside());
        }
        if (age <= s.windUpTicks || ground == null) {
            if (ground == null) {                                        // who comes later takes the caster's view from now
                ground = new AbilityGround(mc().level, middle.add(0, 0.05, 0), (int) Math.ceil(s.radius) + 1);
            }
            if (e != null) turn = e.getYRot();
            toMoon = toMoon(seed);
        }
        int v = age - s.windUpTicks, w = age - s.shut(), b = (int) b(age);
        if (v == 0) {
            AbilitySounds.play(s.soundSpread, middle, s.volume * s.volumeSpread, s.pitch * 26f / Math.max(10, s.closeTicks));
            chips(middle.add(0, 0.1, 0), Vec3.ZERO, 24, 1.6, 0.26);
        }
        if (w == -4 && s.silence && meInside()) AbilitySounds.quiet(4, 0.05f);
        if (w == 0) {
            AbilitySounds.loud();
            Vec3 at = meInside() ? ear() : middle;
            AbilitySounds.play(s.soundShut, at, s.volume * s.volumeShut, s.pitch);
            AbilitySounds.play(s.soundBody, at, s.volume * s.volumeBody, s.pitch * 0.85f);
            if (mine()) paged = s.pages && AbilityScreen.pages(20);
        }
        if (b == 0) {
            AbilitySounds.play(s.soundBreak, meInside() ? ear() : middle, s.volume * s.volumeBreak, s.pitch);
            AbilitySounds.play(s.soundBody, middle, s.volume * s.volumeBody, s.pitch);
            if (mine() && age >= s.shut()) pagedEnd = s.pages && AbilityScreen.pages(20);
        }
        if (w >= 0 && b < 0) {
            boil();
            if (s.ripples) walkers();
            if (s.ash && meInside() && age % 3 == 0) {
                Vec3 eye = mc().player.getEyePosition();
                double a = random(age, 1) * 6.283, far = 1.5 + 6 * random(age, 2);
                Vec3 at = eye.add(Math.cos(a) * far, 0.5 + 3.5 * random(age, 3), Math.sin(a) * far);
                if (inside(at)) piece(ParticleTypes.WHITE_ASH, at, new Vec3(-toMoon.z * 0.03, -0.04, toMoon.x * 0.03), 1, 0.2, 0);
            }
        }
        spikes.removeIf(x -> age - x.born > 12);
        ripples.removeIf(x -> age - x.born > 14);
    }

    /** Where the place is heard from: no single point. */
    private Vec3 ear() {
        return mc().player == null ? middle : mc().player.getEyePosition();
    }

    /** The marks turn into thorns on the beat. The server hurts in the same tick. */
    private void boil() {
        for (Iterator<Mark> i = marks.iterator(); i.hasNext(); ) {
            Mark m = i.next();
            int since = age - m.born;
            Vec3 at = place(m, 1);
            if (since < s.warnTicks) {
                if (since % 3 == 1) piece(ParticleTypes.BUBBLE_POP, at.add(0, 0.1, 0), Vec3.ZERO, 5, 0.9, 0.05);
                continue;
            }
            i.remove();
            strike(at, m.entity);
        }
    }

    private void strike(Vec3 at, int salt) {
        spikes.add(new Spike(at, age, salt + age));
        ripples.add(new Ripple(at, age, 76, salt));
        AbilitySounds.play(s.soundStrike, at, s.volume * s.volumeStrike, s.pitch);
        piece(ParticleTypes.SPLASH, at.add(0, 0.2, 0), Vec3.ZERO, 14, 0.9, 0.3);
        if (mc().player != null && meInside()) struckAt = age;
    }

    private Vec3 place(Mark m, float partial) {
        var e = mc().level.getEntity(m.entity);
        Vec3 p = e == null ? m.at : of(e, partial);
        double y = ground == null ? p.y : ground.top((int) Math.floor(p.x), (int) Math.floor(p.z));
        return new Vec3(p.x, Double.isNaN(y) ? middle.y : y, p.z);
    }

    private void walkers() {
        if (age % 4 != 0) return;
        for (LivingEntity e : mc().level.getEntitiesOfClass(LivingEntity.class, new AABB(middle, middle).inflate(s.radius))) {
            Vec3 now = e.position(), was = steps.put(e.getId(), now);
            if (was == null || was.distanceTo(now) < 0.25 || !inside(now)) continue;
            double y = ground.top((int) Math.floor(now.x), (int) Math.floor(now.z));
            if (!Double.isNaN(y) && now.y - y < 0.3) ripples.add(new Ripple(new Vec3(now.x, y, now.z), age, 30 + 6 * (int) (3 * random(age, e.getId())), e.getId() + age));
        }
    }

    @Override
    void event(AbilityPacket p) {
        if (p.kind() == AbilityPacket.EVENT && p.n() == Domain.WARN) marks.add(new Mark((int) p.b().x, p.a(), age));
        if (p.kind() != AbilityPacket.HIT) return;
        var e = mc().level.getEntity(p.n());
        if (e != null) AbilitySounds.play(s.soundHit, e.position().add(0, 1, 0), s.volume * s.volumeHit, s.pitch);
    }

    @Override
    void ended() {
        if (age >= s.shut() && s.lastDamage > 0) for (LivingEntity e : mc().level.getEntitiesOfClass(LivingEntity.class, new AABB(middle, middle).inflate(s.radius))) {
            if (e.getId() != casterId && AbilityClock.struck(e) != null) strike(new Vec3(e.getX(), ground == null ? middle.y : Domain.floor(e), e.getZ()), e.getId());
        }
        marks.clear();
    }

    // ---------------------------------------------------------------- the world

    @Override
    void draw(AbilityDraw d) {
        if (brokenOff() || ground == null) return;
        double t = time(), v = t - s.windUpTicks, b = b(t);
        LivingEntity e = caster();
        if (v < 0) {                                                     // the pose: something gathers over the water that is not there yet
            if (e == null) return;
            Vec3 at = ownEyes() ? d.camera.add(d.look.scale(2.4)).subtract(d.up.scale(0.8)) : of(e, d.partial).add(0, 1.25, 0).add(Vec3.directionFromRotation(0, e.getYRot()).scale(0.45));
            int stage = Math.min(3, age * 4 / Math.max(1, s.windUpTicks));
            d.part("ability_core", ramp, seed, age, 99).sheet(stage * 10 + age / 4 % 2 * 5).with("Stage", Math.min(stage, 2)).billboard(at, d.right, 48, 48);
            int left = s.windUpTicks - age;
            if (left < 8) d.part("ability_ring", ramp, seed + 3, Math.max(0, left - 1), 8).with("Aim", toMoon.x, toMoon.z).with("Thick", 7).lightAt(middle).ground(middle.add(0, 0.05, 0), ground, 110, 0.02);
            return;
        }
        boolean in = d.camera.distanceTo(middle) < s.radius * 0.97;
        double open = clamp(v / Math.max(1, s.closeTicks * 0.75)), shut = clamp((v - s.closeTicks * 0.25) / (s.closeTicks * 0.75));
        int gone = (int) Math.floor(b);
        Vec3 light = d.onSheets() ? toMoon(23) : toMoon;                 // the sheets were drawn with this number
        if (s.floor && (in || shut < 1 || b >= 0) && gone < 22) {
            d.part("ability_water", night, seed, age, 999).knob(open).with("Aim", toMoon.x, toMoon.z).with("Clock", age).with("Gone", clamp((b - 5) / 16)).sheetTurn(-0.4, 0.92, light.x, light.z)
                    .inside(s.radius * Math.min(1, 1.25 * open) * (b < 5 ? 1 : 1 - clamp((b - 5) / 16))).ground(middle, ground, (int) Math.round(s.radius * 32), 0.03);
        }
        if (s.sky && shut > 0 && gone < BREAK) {
            String program = in ? "ability_sky" : "ability_shell";
            int size = DomainMesh.texels(s.radius);
            DomainMesh.Step step = (height, patch) -> {
                double order = DomainMesh.random(patch, seed + 9);
                return b < 0 ? 0 : Math.max(0, b + 1 - order * 14 - 9 * (1 - height));
            };
            DomainMesh.Step sheet = (height, patch) -> shut < 1 && 0.45 * DomainMesh.random(patch, seed + 9) + 0.55 * height > shut ? 99 : step.of(height, patch);
            for (int i = 0; i < 5; i++) {
                int face = i;
                d.part(program, night, seed, age, 999).knob(shut).sheet(face).with("Face", face).with("Clock", age)
                        .mesh(size, size, out -> DomainMesh.face(out, face, middle.x - d.camera.x, middle.y - d.camera.y, middle.z - d.camera.z, s.radius, turn, seed, d.onSheets(), d.onSheets() ? sheet : step));
            }
        }
        if (in || shut < 0.6) reeds(d, open, b);
        for (Mark m : marks) {
            int since = age - m.born;
            Vec3 at = place(m, d.partial).add(0, 0.05, 0);
            d.part("ability_ring", ramp, seed + m.entity, Math.max(0, Math.min(7, 7 - since * 8 / Math.max(1, s.warnTicks))), 8).with("Aim", toMoon.x, toMoon.z).with("Thick", 5).ground(at, ground, 44, 0.05);
        }
        if (s.ripples) for (Ripple r : ripples) {
            d.part("ability_ring", r.size > 60 ? ramp : water, seed + r.salt, Math.min(7, (age - r.born) * 8 / 14), 8).with("Aim", toMoon.x, toMoon.z).with("Thick", r.size > 60 ? 6 : 2).ground(r.at.add(0, 0.05, 0), ground, r.size, 0.045);
        }
        for (Spike x : spikes) {
            Vec3 flat = d.right.multiply(1, 0, 1).normalize();
            int k = age - x.born;
            d.part("ability_spike", ramp, seed + x.salt * 7, k, 13).plane(x.at.add(0, 1.95, 0), flat, new Vec3(0, 1, 0), 44, 64);
            if (s.flash && k < 6) d.part("ability_burst", ramp, seed + x.salt, k, 6).knob(1).with("Spikes", 8).billboard(x.at.add(0, 1.1, 0), new Vec3(0, 1, 0), 78, 78);
        }
    }

    /** Clumps of dead reeds near the edge: crowded in some places, missing in others, never in the caster's first line of sight. */
    private void reeds(AbilityDraw d, double open, double b) {
        if (b > 12) return;
        double at = random(0, 81) * 360;
        for (int i = 0; i < s.reeds; i++) {
            at += 9 + 62 * random(i, 82) * random(i, 83) * 22 / Math.max(6, s.reeds) * 1.6;
            double far = s.radius * (0.60 + 0.32 * random(i, 84)), yaw = Math.toRadians(at + turn);
            double beside = Math.abs(net.minecraft.util.Mth.wrapDegrees(at));
            if (beside < 9 || open < (far / s.radius) * 0.8) continue;
            double x = middle.x - Math.sin(yaw) * far, z = middle.z + Math.cos(yaw) * far, y = ground.top((int) Math.floor(x), (int) Math.floor(z));
            if (Double.isNaN(y)) continue;
            double grown = clamp((open - far / s.radius * 0.8) * 6) * (1 - clamp(b / 10));
            if (d.onSheets() && grown < 0.5) continue;
            int high = 44 + (int) (random(i, 85) * 20) / 2 * 2;
            d.part("ability_reed", night, seed + i * 11, age, 999).knob(grown).with("Clock", age).plane(new Vec3(x, y + high / 32.0, z), d.right.multiply(1, 0, 1).normalize(), new Vec3(0, 1, 0), 44, high);
        }
    }

    // ---------------------------------------------------------------- the screen

    /** Ticks since the last great moment, and whether it had pages. */
    private double moment(double time) {
        double b = b(time), w = time - s.shut();
        return b >= 0 ? (age - b < s.shut() ? -1 : b) : w;
    }

    private boolean pagesNow() {
        return b(age) >= 0 ? pagedEnd : paged;
    }

    private double live(double time) {
        return moment(time) - (pagesNow() && s.freeze ? s.pageTicks : 0);
    }

    @Override
    AbilityScreen.Shot shot() {
        if (brokenOff()) return null;
        AbilityScreen.Shot x = new AbilityScreen.Shot();
        double t = time(), m = moment(t), live = live(t);
        x.seed = seed;
        x.way = new Vec3(0, 1, 0);
        x.at = middle.add(0, 1.5, 0);
        if (age < s.shut() && mine()) {
            x.dim = s.dim * (age < s.windUpTicks ? Math.floor(5 * clamp((t + 1) / s.windUpTicks)) / 5 : 1 - 0.5 * shut(t));
            x.open = 60;
        }
        if (!meInside() || mc().player == null) return x.dim > 0 ? x : null;
        x.at = mc().player.getEyePosition().add(mc().player.getViewVector(1).scale(8));
        if (m >= 0 && m < 14) {
            if (pagesNow() && m < s.pageTicks) {
                x.page = m < s.pageTicks / 2.0 ? 1 : 2;
                x.freeze = s.freeze;
                x.lines = s.lines;
                x.zoom = 1.07;
                x.ink = s.ink < 0 ? ramp[0] : s.ink;
                x.paper = s.paper;
                x.accent = ramp[2];
                x.dim = 0;
            }
            if (live >= 0) {
                if (s.blur) x.blur = held(s.blurSteps, live) * s.power;
                if (s.colorSplit) x.split = held(s.splitSteps, live) * s.power;
                if (s.shockwave) {
                    x.radius = held(s.ringRadius, live);
                    x.push = held(s.ringPush, live) * s.power;
                }
            }
        } else if (age - struckAt < 4 && s.colorSplit) {
            x.split = 4 * s.power * (4 - age + struckAt) / 4;
        }
        return x.page > 0 || x.dim > 0 || x.blur > 0 || x.split > 0 || x.push > 0 ? x : null;
    }

    @Override
    void camera(float[] add, float yaw, float pitch) {
        if (!s.shake || brokenOff() || mc().player == null) return;
        double t = time();
        if (mine() && age < s.windUpTicks) {
            double k = settle(t / s.windUpTicks, 2);
            add[1] -= (float) (s.leanDegrees * k);
        }
        if (!meInside()) return;
        double v = t - s.windUpTicks;
        if (v >= 0 && age < s.shut()) rumble(add, 0.5 + 0.7 * shut(t));     // the ground works while it closes
        double kick = steps(s.shakeSteps, live(t)) * s.power + 0.33 * steps(s.shakeSteps, t - struckAt) * s.power;
        add[1] += (float) (s.shakeDegrees * kick);
        add[0] += (float) (s.shakeDegrees * 0.3 * kick * (random(1, 9) < 0.5 ? 1 : -1));
        add[2] += (float) (s.shakeDegrees * 0.5 * kick);
        double b = b(t);
        if (b >= 0 && b < 20) rumble(add, 1 - b / 20);
    }

    private void rumble(float[] add, double k) {
        double p = AbilityClock.partial();
        for (int i = 0; i < 3; i++) {
            double a = random(age, 40 + i) - 0.5, b = random(age + 1, 40 + i) - 0.5;
            add[i] += (float) ((a + (b - a) * p) * s.rumbleDegrees * s.power * k);
        }
    }

    @Override
    double fov() {
        if (!s.fovKick || brokenOff() || !meInside()) return 0;
        double t = time(), live = live(t), k = Math.min(1.6, s.power);
        if (age < s.shut()) return mine() ? s.fovPose * k * settle(t / s.windUpTicks, 1.8) * (1 - 0.4 * shut(t)) : 0;
        if (moment(t) >= 0 && live < 0) return s.fovPose * k * 1.2;
        return live >= 0 && live < 12 ? s.fovShut * k * Math.pow(1 - live / 12, 2) : 0;
    }

    @Override
    float walk() {
        return brokenOff() || age >= s.windUpTicks + 4 ? 1 : s.walk;
    }

    // ---------------------------------------------------------------- bodies

    /** How far the pose is held: up in the wind-up, thrust down when it spreads, back once it is shut. */
    @Override
    double[] hand(double t) {
        double v = t - s.windUpTicks;
        if (brokenOff() || v > 16) return null;
        if (v < 0) {
            double k = settle(t / s.windUpTicks, 2);
            return new double[]{-0.40 * k, 0.24 * k, 0.05 * k, -16 * k, 40 * k, 0};
        }
        double down = settle(v / 1.4, 3), rest = v < 7 ? 1 : 1 - settle((v - 7) / 9, 2);
        return new double[]{-0.40 * rest, (0.24 - 0.34 * down) * rest, (0.05 + 0.20 * down) * rest, (-16 - 58 * down) * rest, 40 * rest, 0};
    }

    @Override
    double[] stance(double t) {
        double v = t - s.windUpTicks;
        if (brokenOff() || v > 16) return null;
        if (v < 0) {
            double k = settle(t / s.windUpTicks, 2);
            return new double[]{-7 * k, 0, 0, 1 + 0.05 * k};
        }
        double rest = v < 7 ? 1 : 1 - settle((v - 7) / 9, 2);
        return new double[]{18 * settle(v / 1.4, 3) * rest, 0, 0, 1 - 0.16 * rest};
    }

    @Override
    HumanoidModel.ArmPose arms(double t) {
        return brokenOff() || t > s.windUpTicks + 3 ? null : HumanoidModel.ArmPose.CROSSBOW_CHARGE;
    }
}
