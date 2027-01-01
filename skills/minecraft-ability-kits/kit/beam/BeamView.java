package com.example.examplemod.ability;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Client: the picture of one beam. t counts from the call, u from the release, w from the end. */
final class BeamView extends AbilityView<BeamSettings> {
    private static final int AFTER = 60;                                 // cracks cool, smoke rises

    private final int[] ramp;
    private Vec3 way, wayBefore, hand = Vec3.ZERO, end = Vec3.ZERO, endBefore = Vec3.ZERO, stood = Vec3.ZERO;
    private boolean paged, onBlock, hurtsMe;
    private Vec3 face = new Vec3(0, 1, 0);
    private int hurtAt = -99;
    private AbilityGround feet, mark;
    private Vec3 markAt;
    private int markAge;

    BeamView(BeamSettings s, AbilityPacket start) {
        super(s, start);
        ramp = AbilityColor.ramp(s.color, s.shades);
        LivingEntity e = caster();
        way = wayBefore = e == null ? new Vec3(0, 0, 1) : e.getViewVector(1);
        if (e != null) stood = e.position();
    }

    private int u() {
        return age - s.windUpTicks;
    }

    private double u(double time) {
        return time - s.windUpTicks;
    }

    /** The ray has stopped, whoever stopped it. */
    private int stopped() {
        int due = u() - s.fireTicks;
        return endedAt >= 0 ? Math.max(due, age - endedAt) : due;
    }

    private boolean fires() {
        return u() >= 0 && stopped() < 0;
    }

    private boolean brokenOff() {
        return endedAt >= 0 && endedAt < s.windUpTicks;
    }

    @Override
    boolean over() {
        return brokenOff() || stopped() > (s.crack ? AFTER : s.closeTicks + 14) || caster() == null && stopped() > s.closeTicks;
    }

    // ---------------------------------------------------------------- once per tick

    @Override
    void tick() {
        LivingEntity e = caster();
        if (e == null || brokenOff()) return;
        wayBefore = way;
        endBefore = end;
        if (stopped() <= 0) {
            way = Beam.follow(way, e.getViewVector(1), s.turnDegrees);
            stood = e.position();
        }
        hand = e.getEyePosition().add(0, -0.35, 0).add(way.scale(0.9));
        if (stopped() <= 0) {
            end = Beam.reach(e, s, strength, way);
            if (u() <= 0) endBefore = end;
            BlockHitResult block = Beam.ground(e, s, way);
            onBlock = block.getType() != HitResult.Type.MISS && block.getLocation().distanceToSqr(end) < 0.01;
            if (onBlock) face = Vec3.atLowerCornerOf(block.getDirection().getNormal());
        }
        sounds();
        if (age == 0) feet = null;
        if (u() < 0) {
            if (s.gather && s.chips && age > 3 && age % 2 == 0) {        // the ground is pulled toward the hand
                double a = random(age, 1) * 6.283, far = 1.6 + random(age, 2);
                Vec3 from = stood.add(Math.cos(a) * far, 0.1, Math.sin(a) * far);
                chips(from, hand.subtract(from).scale(0.10), 1, 0.2, 0.06);
            }
            return;
        }
        if (u() == 0) {
            feet = new AbilityGround(e.level(), e.position(), 4);
            if (mine()) paged = s.pages && AbilityScreen.pages(20);
            if (s.chips) chips(stood.add(0, 0.1, 0), way.multiply(-0.35, 0, -0.35), 16, 1.2, 0.2);
        }
        if (fires() && onBlock && s.chips) {
            chips(end.subtract(face.scale(0.3)), face.scale(0.28).subtract(way.scale(0.08)), u() < 3 ? 10 : 3, 1.0, 0.16);
            if (age % 3 == 0) piece(ParticleTypes.LARGE_SMOKE, end.add(face.scale(0.4)), face.scale(0.05), 1, 0.9, 0.04);
        }
        if (fires() && onBlock && face.y > 0.5 && (mark == null || markAt.distanceTo(end) > 2.2)) {      // a new crack when it wanders
            mark = new AbilityGround(e.level(), end.add(0, 0.05, 0), 4);
            markAt = end;
            markAge = age;
        }
        if (stopped() == 0 && s.chips) {
            if (onBlock) chips(end.subtract(face.scale(0.3)), face.scale(0.4), 22, 1.6, 0.3);
            piece(ParticleTypes.SMOKE, hand.add(way.scale(mine() ? 1.6 : 0)), way.scale(0.08), mine() ? 4 : 8, 0.3, 0.03);
        }
    }

    private void sounds() {
        int u = u();
        float v = s.volume;
        if (age == 0) AbilitySounds.play(s.soundGather, hand, v * s.volumeGather, s.pitch * 16f / Math.max(6, s.windUpTicks));
        if (u == -3 && s.silence && mine()) AbilitySounds.quiet(3, 0.05f);
        if (u == 0) {
            AbilitySounds.loud();
            AbilitySounds.play(s.soundRelease, hand, v * s.volumeRelease, s.pitch);
            AbilitySounds.play(s.soundBody, hand, v * s.volumeBody, s.pitch);
            AbilitySounds.loop(s.soundLoop, () -> hand, v * s.volumeLoop, s.pitch, this::fires);
        }
        if (stopped() == 0 && u > 0) {
            AbilitySounds.play(s.soundEnd, hand, v * s.volumeEnd, s.pitch);
            if (s.lastDamage > 0) AbilitySounds.play(s.soundBody, end, v * s.volumeBody * 0.8f, s.pitch * 1.12f);
        }
    }

    @Override
    void event(AbilityPacket p) {
        if (p.kind() != AbilityPacket.HIT) return;
        var e = mc().level.getEntity(p.n());
        if (e == null) return;
        AbilitySounds.play(s.soundHit, e.position().add(0, 1, 0), s.volume * s.volumeHit, s.pitch);
        if (e == mc().player) {
            hurtsMe = true;
            hurtAt = age;
        }
    }

    // ---------------------------------------------------------------- the world

    @Override
    void draw(AbilityDraw d) {
        LivingEntity e = caster();
        int u = u(), w = stopped();
        if (brokenOff()) return;
        boolean own = ownEyes();
        Vec3 aim = wayBefore.lerp(way, d.partial).normalize(), from;
        if (own) {
            from = d.camera.add(d.right.scale(0.36 * (mc().player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT ? -1 : 1))).subtract(d.up.scale(0.37)).add(d.look.scale(1.0));
        } else {
            Vec3 eye = e == null ? hand : of(e, d.partial).add(0, e.getEyeHeight() - 0.32, 0);
            from = eye.add(aim.scale(0.95));
        }
        Vec3 to = endBefore.lerp(end, d.partial);
        Vec3 lump = own ? d.camera.add(from.subtract(d.camera).scale(2.2)) : from;      // further away, or it fills the view
        double wide = Beam.wide(s, strength) * (own ? s.ownWidth : 1), scale = Math.max(0.5, Beam.wide(s, strength) / 2.2) * (own ? 0.8 : 1);

        if (!own) {                                                      // who stands in it must still see something
            Vec3 line = to.subtract(from), off = d.camera.subtract(from);
            double k = clamp(off.dot(line) / Math.max(0.01, line.lengthSqr()));
            if (off.subtract(line.scale(k)).length() < wide * 0.8) wide *= 0.5;
        }

        if (u < 0) {
            if (s.gather) {
                int stage = Math.min(3, age * 4 / Math.max(1, s.windUpTicks));
                d.part("ability_core", ramp, seed, age, 99).sheet(stage * 10 + age / 4 % 2 * 5).with("Stage", stage).billboard(lump, d.right, 48, 48);
                if (u >= -4 && s.width > 1) d.part("ability_ring", ramp, seed + 3, Math.max(0, -u - 1), 6).with("Aim", 0.4, -1).with("Thick", 5).billboard(lump, d.right, even(60 * scale), even(60 * scale));
            }
            return;
        }
        if (w < s.closeTicks) {
            int broad = even(wide * 16 * 1.32);
            int tick = w >= 0 ? 90 + w : u < 6 ? u : 6 + u / 3 % 2 * 3;
            d.part("ability_beam", ramp, seed, u, 999).knob(w >= 0 ? w : -1).with("Flow", s.flow).with("CloseTicks", s.closeTicks).with("Sides", s.width > 1 ? 1 : 0)
                    .sheet(tick).ribbon(from, to, broad);
        }
        Vec3 along = to.subtract(from);
        double far = along.length();
        if (far < 0.1) return;
        along = along.scale(1 / far);
        Vec3 side = Math.abs(along.y) > 0.95 ? new Vec3(1, 0, 0) : along.cross(new Vec3(0, 1, 0)).normalize(), top = side.cross(along);

        if (s.flash && u < 6) d.part("ability_burst", ramp, seed, u, 6).knob(1).with("Spikes", 9).billboard(from.add(along.scale(0.4)), along, even(70 * scale), even(70 * scale));
        if (s.rings) {
            for (int i = 0; i < 3; i++) {                                // three at the release, unequal distances
                int a = u - i * 2;
                double at = 1.0 + i * 2.1 + random(i, 5) * 0.8 + a * 0.5;
                if (a >= 0 && a < 8 && at < far) d.part("ability_ring", ramp, seed + 20 + i * 7, a, 8).with("Aim", 0.4, -1).with("Thick", 9 - i)
                        .plane(from.add(along.scale(at)), side, top, even((86 - i * 14) * scale), even((86 - i * 14) * scale));
            }
            for (int k = Math.max(0, (u - 8) / 5); k <= u / 5; k++) {    // and then one after the other that runs along
                int a = u - k * 5 - (int) (random(k, 6) * 3);
                double at = 2 + a * (2.6 + random(k, 7));
                if (a >= 0 && a < 8 && k * 5 < s.fireTicks && w < 2 && at < far) d.part("ability_ring", ramp, seed + 60 + k * 13, a, 8).with("Aim", random(k, 8) - 0.5, -1).with("Thick", 6)
                        .plane(from.add(along.scale(at)), side, top, even(wide * 16 * 2.1), even(wide * 16 * 2.1));
            }
        }
        for (int i = 0; i < s.sparks && w < 2; i++) {
            int n = (u + i) / 3, o = n * 17 + i * 5;
            double a = 0.5 + random(o, 11) * Math.min(8, far * 0.4), b = Math.min(far, a + 4 + random(o, 12) * 8), r = wide * 0.45;
            Vec3 p = from.add(along.scale(a)).add(side.scale((random(o, 13) - 0.5) * 2 * r)).add(top.scale((random(o, 14) - 0.5) * 2 * r));
            Vec3 q = from.add(along.scale(b)).add(side.scale((random(o, 15) - 0.5) * 3 * r)).add(top.scale((random(o, 16) - 0.5) * 3 * r));
            d.part("ability_bolt", ramp, seed + o, (u + i) % 3, 3).with("Node", 10).ribbon(p, q, 22);
        }
        if (w < 2 && s.width > 1 || u < 6) {
            int n = u / 4, big = even((u < 4 ? 92 : 62 + random(n, 21) * 22) * scale);
            d.part("ability_burst", ramp, seed + n * 13, u % 4 + (n == 0 ? 0 : 1), 6).knob(n == 0 ? 1 : 0).with("Spikes", 9).billboard(to.subtract(along.scale(0.35)), onBlock ? face : along.scale(-1), big, big);
        }
        if (w >= 0 && w < 7 && s.lastDamage > 0) d.part("ability_ring", ramp, seed + 5, w, 7).with("Aim", 0.4, -1).with("Thick", 10).billboard(to.subtract(along.scale(0.5)), side, even(110 * scale), even(110 * scale));

        if (!s.crack) return;
        if (feet != null) {
            d.part("ability_crack", ramp, seed, u, s.fireTicks + AFTER).with("Arms", 6).with("HotTicks", 14).lightAt(stood).ground(stood.add(0, 0.05, 0), feet, 72, 0.012);
            if (u < 9) d.part("ability_ring", ramp, seed + 9, u, 9).knob(1).with("Aim", -way.x, -way.z).with("Thick", 11).lightAt(stood).ground(stood.add(0, 0.05, 0), feet, 100, 0.02);
        }
        if (mark != null) d.part("ability_crack", ramp, seed + markAge, age - markAge, AFTER + 30).with("Arms", 7).with("HotTicks", 50).lightAt(markAt).ground(markAt, mark, 88, 0.012);
    }

    private static int even(double texels) {
        return Math.max(2, (int) Math.round(texels / 2) * 2);
    }

    // ---------------------------------------------------------------- the screen

    /** Ticks since the picture moves again after the pages, below 0 before. */
    private double live(double time) {
        return u(time) - (paged && s.freeze ? s.pageTicks : 0);
    }

    @Override
    AbilityScreen.Shot shot() {
        int u = u(), w = stopped();
        AbilityScreen.Shot x = new AbilityScreen.Shot();
        x.seed = seed;
        if (mine()) {
            x.at = u < 0 ? hand : end;
            x.way = way;
            if (s.dim) x.dim = u < 0 ? s.dimWindUp * Math.floor(4 * clamp((age + 1.0) / Math.max(1, s.windUpTicks - 3))) / 4 : w < 0 ? s.dimFire : w < 4 ? s.dimFire * (1 - w / 4.0) : 0;
            x.open = u < 0 ? 70 - 40 * clamp(age / (double) Math.max(1, s.windUpTicks)) : 46;
            if (u >= 0 && w < 12) {
                double live = live(time());
                if (paged && u(time()) < s.pageTicks) {
                    x.page = u(time()) < s.pageTicks / 2.0 ? 1 : 2;
                    x.freeze = s.freeze;
                    x.lines = s.lines;
                    x.zoom = 1.07;
                    x.ink = s.ink < 0 ? ramp[0] : s.ink;
                    x.paper = s.paper;
                    x.accent = ramp[2];
                    x.dim = 0;
                }
                blow(x, live, 1);
                if (w >= 0 && s.lastDamage > 0) blow(x, w + partial(), 0.6);
            }
        } else if (hurtsMe && s.onTargetsScreen && age - hurtAt < 4) {
            x.at = mc().player.position().add(0, 1.2, 0);
            x.way = way;
            x.split = s.colorSplit ? 5 * s.power * (4 - age + hurtAt) / 4 : 0;
        }
        return x.page > 0 || x.dim > 0 || x.blur > 0 || x.split > 0 || x.push > 0 ? x : null;
    }

    private static float partial() {
        return AbilityClock.partial();
    }

    private void blow(AbilityScreen.Shot x, double live, double k) {
        if (live < 0) return;
        if (s.blur) x.blur = Math.max(x.blur, held(s.blurSteps, live) * s.power * k);
        if (s.colorSplit) x.split = Math.max(x.split, held(s.splitSteps, live) * s.power * k);
        if (s.shockwave && live < s.ringRadius.length) {
            x.radius = held(s.ringRadius, live);
            x.push = held(s.ringPush, live) * s.power * k;
        }
    }

    @Override
    void camera(float[] add, float yaw, float pitch) {
        double t = time(), u = u(t);
        if (!s.shake || brokenOff()) return;
        if (mine()) {
            double wind = u < 0 ? settle(t / s.windUpTicks, 2.2) : Math.max(0, 1 - u / 1.5);
            add[1] -= (float) (s.leanDegrees * wind);
            add[2] += (float) (s.leanDegrees * 0.5 * wind);
            if (u < 0 && u > -6) rumble(add, 0.35 * (6 + u) / 6);        // it hardly holds any more
            double kick = steps(s.shakeSteps, live(t)) * s.power;
            add[1] -= (float) (s.shakeDegrees * kick);
            add[0] += (float) (s.shakeDegrees * 0.35 * kick * (random(1, 31) < 0.5 ? 1 : -1));
            add[2] += (float) (s.shakeDegrees * 0.5 * kick);
            int w = stopped();
            if (fires() && live(t) >= 0) rumble(add, 1);
            if (w >= 0 && s.lastDamage > 0) add[1] -= (float) (s.shakeDegrees * 0.55 * steps(s.shakeSteps, w + partial()) * s.power);
        } else if (hurtsMe && s.onTargetsScreen && age - hurtAt < 5) {
            rumble(add, 2.4);
        } else if (fires() && mc().player != null) {                     // who stands near the ray feels it
            double near = 1 - Math.sqrt(mc().player.distanceToSqr(end)) / 14;
            if (near > 0) rumble(add, near);
        }
    }

    /** A new small jolt every tick, never the same way twice. */
    private void rumble(float[] add, double k) {
        double p = partial();
        for (int i = 0; i < 3; i++) {
            double a = random(age, 40 + i) - 0.5, b = random(age + 1, 40 + i) - 0.5;
            add[i] += (float) ((a + (b - a) * p) * 2 * s.rumbleDegrees * s.power * k);
        }
    }

    @Override
    double fov() {
        if (!mine() || !s.fovKick || brokenOff()) return 0;
        double t = time(), u = u(t), w = stopped() + partial();
        double k = Math.min(1.8, s.power);
        if (u < 0) return s.fovWindUp * k * settle(t / s.windUpTicks, 1.8);
        double live = live(t);
        if (live < 0) return s.fovWindUp * k * 1.4;
        if (w < 0) return k * (s.fovFire * (1 + 0.9 * Math.max(0, 1 - live / 5)));
        return w < 9 ? k * s.fovFire * Math.pow(1 - w / 9, 2) : 0;
    }

    @Override
    float walk() {
        return brokenOff() || stopped() >= 0 ? 1 : s.walk;
    }

    // ---------------------------------------------------------------- bodies

    @Override
    double[] hand(double t) {
        double u = u(t), w = stopped() + partial();
        if (brokenOff() || w > 12) return null;
        if (u < 0) {                                                     // drawn back and up, then it creeps and trembles
            double k = settle(t / s.windUpTicks, 2.4), jolt = u > -7 ? 0.012 * (random((int) (t * 2), 50) - 0.5) * (7 + u) / 3 : 0;
            return new double[]{-0.04 * k + jolt, 0.13 * k + jolt, -0.10 * k, 14 * k, 4 * k, 12 * k};
        }
        double out = settle(u / 1.2, 3), back = w < 0 ? 0 : clamp(w / 12), rest = 1 - back * back * (3 - 2 * back);
        double kick = u < 6 ? Math.exp(-u / 2) * 0.16 : 0, jolt = w < 0 ? 0.022 : 0;
        double x = (random(age, 51) - 0.5) * jolt, y = (random(age, 52) - 0.5) * jolt;
        return new double[]{(-0.10 * out + x) * rest, (0.08 * out + y + kick * 0.5) * rest, (0.34 * out - kick) * rest, (-52 * out + kick * 60) * rest, 6 * out * rest, 0};
    }

    @Override
    double[] stance(double t) {
        double u = u(t), w = stopped() + partial();
        if (brokenOff() || w > 10) return null;
        if (u < 0) {
            double k = settle(t / s.windUpTicks, 2.4);
            return new double[]{-9 * k, 24 * k, -0.10 * k, 1 - 0.07 * k};
        }
        double rest = w < 0 ? 1 : 1 - clamp(w / 10), kick = Math.exp(-u / 2.5);
        return new double[]{(14 - 26 * kick + (w < 0 ? (random(age, 53) - 0.5) * 3 : 0)) * rest, -10 * rest, (0.10 - 0.30 * kick) * rest, 1 - 0.05 * rest};
    }

    @Override
    HumanoidModel.ArmPose arms(double t) {
        if (stopped() > 3 || brokenOff()) return null;
        return u(t) < 0 ? HumanoidModel.ArmPose.CROSSBOW_CHARGE : HumanoidModel.ArmPose.BOW_AND_ARROW;
    }
}
