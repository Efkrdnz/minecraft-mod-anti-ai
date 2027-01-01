package com.example.examplemod.ability;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Client: the picture of one charge. u counts from the blow, below 0 while it is held. */
final class ChargeView extends AbilityView<ChargeSettings> {
    private static final int AFTER = 60;

    private record Split(Vec3 at, AbilityGround ground, int born, int size) {
    }

    private final int[] ramp;
    private final List<Split> splits = new ArrayList<>();
    private Vec3 way = new Vec3(0, 0, 1), hand = Vec3.ZERO, from = Vec3.ZERO;
    private int blow = Integer.MAX_VALUE, stage, stageAt = -9, hurtAt = -99;
    private boolean paged;
    private AbilityGround feet;

    ChargeView(ChargeSettings s, AbilityPacket start) {
        super(s, start);
        ramp = AbilityColor.ramp(s.color, s.shades);
        stage = s.stage(age);
    }

    private int u() {
        if (blow == Integer.MAX_VALUE) return -999;
        return s.then != null ? Math.min(-1, age - blow) : age - blow;       // it stays loaded until the other ability takes over
    }

    private double u(double time) {
        if (blow == Integer.MAX_VALUE) return -999;
        return s.then != null ? Math.min(-0.5, time - blow) : time - blow;
    }

    private boolean gone() {
        return blow == Integer.MAX_VALUE && endedAt >= 0;                  // broken off while it was held
    }

    private double k() {
        return s.power * s.stagePower[Math.max(0, stage - 1)];
    }

    /** From the call to the full stage, 0 to 1. */
    private double grown(double time) {
        return clamp(time / s.full());
    }

    @Override
    boolean over() {
        if (s.then != null && blow != Integer.MAX_VALUE) {
            for (AbilityView<?> v : AbilityClock.running()) if (v.casterId == casterId && v.cast > cast) return true;
            return age - blow > 4;
        }
        return gone() || caster() == null && u() < 0 || u() > AFTER;
    }

    @Override
    boolean wantsKey() {
        return u() == -999;
    }

    @Override
    void event(AbilityPacket p) {
        if (p.kind() == AbilityPacket.EVENT && p.n() == Charge.GO) {
            blow = age + s.swingTicks;
            stage = (int) p.b().x;
            way = p.a();
            if (s.silence && mine() && s.swingTicks > 0) AbilitySounds.quiet(s.swingTicks + 1, 0.06f);
        }
        if (p.kind() != AbilityPacket.HIT) return;
        var e = mc().level.getEntity(p.n());
        if (e == null) return;
        AbilitySounds.play(s.soundHit, e.position().add(0, 1, 0), s.volume * s.volumeHit, s.pitch);
        if (e == mc().player) hurtAt = age;
    }

    // ---------------------------------------------------------------- once per tick

    @Override
    void tick() {
        LivingEntity e = caster();
        if (e == null || gone()) return;
        int u = u();
        if (u <= 0) {
            way = Charge.flat(e);
            from = e.position();
            hand = e.getEyePosition().add(0, -0.45, 0).add(way.scale(0.55)).add(new Vec3(-way.z, 0, way.x).scale(0.35));
        }
        if (age == 0) AbilitySounds.loop(s.soundLoop, () -> hand, s.volume * s.volumeLoop, s.pitch, () -> u() < -s.swingTicks && !gone() && caster() != null);
        if (u < 0) {
            hold(e);
            return;
        }
        if (u == 0) {
            AbilitySounds.loud();
            if (s.then != null) return;
            float v = s.volume * (0.7f + 0.1f * stage), p = s.pitch * (1.24f - 0.08f * stage);
            AbilitySounds.play(s.soundBlow, from, v * s.volumeBlow, p);
            AbilitySounds.play(s.soundBody, from, v * s.volumeBody, p);
            if (mine()) paged = stage >= s.pagesFrom && AbilityScreen.pages(20);
            feet = new AbilityGround(e.level(), from, 5);
        }
        if (s.then != null) return;
        int run = u - s.wait(stage);
        double reach = s.reach[stage - 1], at = run * s.speed + 1.2;
        if (run >= 0 && at - s.speed < reach) {
            Vec3 on = from.add(way.scale(Math.min(at, reach)));
            double y = AbilityGround.top(e.level(), (int) Math.floor(on.x), (int) Math.floor(on.z), from.y);
            Vec3 floor = new Vec3(on.x, Double.isNaN(y) ? from.y : y, on.z);
            double half = Charge.half(s, stage, at);
            if (s.chips) for (int i = -1; i <= 1; i++) {
                chips(floor.add(new Vec3(-way.z, 0, way.x).scale(half * i * 0.8)).add(0, 0.1, 0), way.scale(0.35), 2 + 3 * stage, half * 0.8, 0.16 + 0.07 * stage);
            }
            // cracks at unequal distances along the way, each a little larger than the one before
            int due = (int) (at / 2.6);
            if (s.cracks && !Double.isNaN(y) && splits.size() < due && splits.size() < 5) {
                Vec3 off = floor.add(new Vec3(-way.z, 0, way.x).scale((random(due, 61) - 0.5) * half));
                splits.add(new Split(off.add(0, 0.05, 0), new AbilityGround(e.level(), off.add(0, 0.05, 0), 4), age, 44 + 10 * stage + (int) (random(due, 62) * 12) * 2));
            }
        }
        if (run == 5 && s.chips) for (Split x : splits) piece(ParticleTypes.POOF, x.at, way.scale(0.04), 2 * stage, 1.6, 0.04);
    }

    private void hold(LivingEntity e) {
        int now = s.stage(age);
        if (u() == -999 && now > stage) {
            stage = now;
            stageAt = age;
            AbilitySounds.play(s.soundStage, hand, s.volume * s.volumeStage * (0.6f + 0.15f * stage), s.pitch * (0.72f + 0.2f * stage));
            if (s.pull) {
                feet = new AbilityGround(e.level(), from, 5);
                if (s.chips) chips(from.add(0, 0.1, 0), Vec3.ZERO, 6 + 7 * stage, 2.2, 0.12 + 0.05 * stage);
            }
        }
        if (s.pull && s.chips && stage > 0 && age % (5 - stage) == 0) {      // grit is lifted off the ground, more and more of it
            double a = random(age, 1) * 6.283, far = 0.7 + random(age, 2) * (0.6 + 0.5 * stage);
            chips(from.add(Math.cos(a) * far, 0.1, Math.sin(a) * far), Vec3.ZERO, 1, 0.2, 0.10 + 0.05 * stage);
        }
    }

    // ---------------------------------------------------------------- the world

    @Override
    void draw(AbilityDraw d) {
        if (gone()) return;
        LivingEntity e = caster();
        int u = u();
        boolean own = ownEyes();
        Vec3 up = new Vec3(0, 1, 0), side = new Vec3(-way.z, 0, way.x), at;
        if (own) {
            at = d.camera.add(d.right.scale(0.78 * (mc().player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT ? -1 : 1))).subtract(d.up.scale(0.62)).add(d.look.scale(1.9));
        } else {
            at = (e == null ? from : of(e, d.partial)).add(0, 1.15, 0).add(side.scale(0.42)).subtract(way.scale(u < 0 ? 0.25 : -0.7));
        }
        int since = age - stageAt;
        if (u < 0) {
            if (s.lump) d.part("ability_core", ramp, seed, age, 99).sheet(stage * 10 + age / 4 % 2 * 5).with("Stage", stage).billboard(at, d.right, 48, 48);
            if (s.pull && since < 7 && stage > 0) {
                int wide = 40 + 22 * stage;
                d.part("ability_ring", ramp, seed + stage * 7, 6 - since, 8).with("Aim", 0.4, -1).with("Thick", 4 + 2 * stage).billboard(at, d.right, wide, wide);
                if (feet != null) d.part("ability_ring", ramp, seed + stage * 11, 7 - since, 9).with("Aim", 0.7, 0.4).with("Thick", 6 + stage).lightAt(from).ground(from.add(0, 0.05, 0), feet, 60 + 24 * stage, 0.02);
            }
            if (stage == 3 && age % 5 < 3) {                                  // it can hardly be held
                int o = age / 5;
                Vec3 to = at.add((random(o, 3) - 0.5) * 2.4, random(o, 4) * 1.6 - 1, (random(o, 5) - 0.5) * 2.4);
                d.part("ability_bolt", ramp, seed + o, age % 5, 3).with("Node", 7).ribbon(at, to, 22);
            }
            return;
        }
        if (s.then != null) return;
        int run = u - s.wait(stage);
        double reach = s.reach[stage - 1], far = Math.min(reach, run * s.speed + 1.2 + d.partial * (run * s.speed + 1.2 < reach ? s.speed : 0));
        double size = new double[]{0.62, 0.85, 1.2}[stage - 1];
        if (s.flash && u < 6) {
            d.part("ability_burst", ramp, seed, u, 6).knob(1).with("Spikes", 9).billboard(at.add(way.scale(0.6)), way, even(96 * size), even(96 * size));
        }
        if (s.rings) for (int i = 0; i <= stage; i++) {
            int a = u - i * 2;
            double ahead = 1.2 + i * 2.2 + random(i, 5) + a * 0.35;
            if (a >= 0 && a < 8 && ahead < reach) d.part("ability_ring", ramp, seed + 20 + i * 7, a, 8).with("Aim", 0.4, -1).with("Thick", 9 - i)
                    .plane(from.add(0, 1.2, 0).add(way.scale(ahead)), side, up, even((92 - i * 13) * size), even((92 - i * 13) * size));
        }
        if (s.wall && run >= 0) {
            int gone = Math.max(0, (int) Math.ceil(run - (reach - 1.2) / s.speed)), life = 6;        // it falls apart where it ends
            if (gone < life) {
                double half = Charge.half(s, stage, far), high = (1.2 + 0.85 * stage) * (0.55 + 0.45 * Math.min(1, (run + 1) / 3.0));
                for (int i = -1; i <= 1; i++) {                               // three leaves, the outer ones bent back and not alike
                    double bend = i * (0.55 + 0.25 * random(i + 2, 71));
                    Vec3 along = side.scale(Math.cos(bend)).subtract(way.scale(Math.abs(Math.sin(bend)))), leaf = i < 0 ? along.scale(-1) : along;
                    if (i < 0) along = side.scale(Math.cos(bend)).add(way.scale(Math.abs(Math.sin(bend))));
                    double part = half * (i == 0 ? 0.95 : 0.75), tall = high * (i == 0 ? 1 : 0.55 + 0.25 * random(i + 2, 72));
                    Vec3 middle = from.add(way.scale(far)).add(i == 0 ? Vec3.ZERO : leaf.scale(half * 0.45 + part / 2));
                    double y = AbilityGround.top(mc().level, (int) Math.floor(middle.x), (int) Math.floor(middle.z), from.y);
                    if (Double.isNaN(y)) continue;
                    int w = even(part * 16), h = even(tall * 16);
                    d.part("ability_front", ramp, seed + i * 31 + 40, u, life).knob(gone).plane(new Vec3(middle.x, y + h / 32.0, middle.z), along, up, w, h);
                }
            }
            // what it tears up on its way: teeth that stand for a moment, each turned its own way, so there is something to see from every side
            for (int i = 0; ; i++) {
                double ahead = 1.5 + i * 1.45 + random(i, 75) * 0.7;
                int stood = (int) Math.floor(run - (ahead - 1.2) / s.speed);
                if (ahead > reach || stood < 0) break;
                if (stood > 10) continue;
                double bend = (i % 2 == 0 ? 1 : -1) * (0.55 + 0.75 * random(i, 76)), half = Charge.half(s, stage, ahead);
                Vec3 along = side.scale(Math.cos(bend)).add(way.scale(Math.sin(bend))), on = from.add(way.scale(ahead)).add(side.scale((random(i, 77) - 0.5) * half * 0.9));
                double y = AbilityGround.top(mc().level, (int) Math.floor(on.x), (int) Math.floor(on.z), from.y);
                if (Double.isNaN(y)) continue;
                int w = even(half * (1.0 + 0.5 * random(i, 78)) * 16), h = even((0.7 + 0.62 * stage) * (0.65 + 0.55 * random(i, 79)) * (stood == 0 ? 0.6 : 1) * 16);
                d.part("ability_front", ramp, seed + i * 17 + 3, stood, 7).knob(Math.max(0, stood - 3)).plane(new Vec3(on.x, y + h / 32.0, on.z), along, up, w, h);
            }
            if (run < 9) {
                double back = Math.max(0, far - 5.5);
                Vec3 a = from.add(way.scale(back + 0.4)), b = from.add(way.scale(far));
                d.part("ability_streaks", ramp, seed, run, 11).with("Density", 0.35 + 0.15 * stage).ribbon(a.add(0, 0.8, 0), b.add(0, 0.8, 0), even(26 + 8 * stage));
            }
        }
        if (!s.cracks || feet == null) return;
        d.part("ability_crack", ramp, seed, u, AFTER).with("Arms", 5 + stage / 2).with("HotTicks", 6 + 5 * stage).lightAt(from).ground(from.add(0, 0.05, 0), feet, 48 + 16 * stage, 0.012);
        if (u < 9) d.part("ability_ring", ramp, seed + 9, u, 9).knob(1).with("Aim", way.x, way.z).with("Thick", 11).lightAt(from).ground(from.add(0, 0.05, 0), feet, 72 + 26 * stage, 0.02);
        for (Split x : splits) d.part("ability_crack", ramp, seed + x.born * 5, age - x.born, AFTER).with("Arms", 5).with("HotTicks", 8 + 5 * stage).lightAt(x.at).ground(x.at, x.ground, x.size, 0.012);
    }

    private static int even(double texels) {
        return Math.max(2, (int) Math.round(texels / 2) * 2);
    }

    // ---------------------------------------------------------------- the screen

    private double live(double time) {
        return u(time) - (paged && s.freeze ? s.pageTicks : 0);
    }

    @Override
    AbilityScreen.Shot shot() {
        if (gone()) return null;
        AbilityScreen.Shot x = new AbilityScreen.Shot();
        double u = u(time());
        x.seed = seed;
        x.way = way;
        if (mine()) {
            x.at = u < 0 ? hand : from.add(0, 1, 0).add(way.scale(5));
            if (u < 0) {
                double due = s.dim * (0.15 + 0.85 * stage / 3.0), was = s.dim * (stage < 2 ? 0 : 0.15 + 0.85 * (stage - 1) / 3.0);
                x.dim = stage == 0 ? s.dim * 0.15 * clamp(age / 6.0) : was + (due - was) * clamp((age - stageAt) / 4.0);
                x.open = 74 - 12 * stage;
                if (age - stageAt < 3) x.split = s.colorSplit ? 2 * k() : 0;
            } else if (s.then == null && u < 12) {
                double live = live(time());
                if (paged && u < s.pageTicks) {
                    x.page = u < s.pageTicks / 2.0 ? 1 : 2;
                    x.freeze = s.freeze;
                    x.lines = s.lines;
                    x.zoom = 1.08;
                    x.ink = s.ink < 0 ? ramp[0] : s.ink;
                    x.paper = s.paper;
                    x.accent = ramp[2];
                }
                if (live >= 0) {
                    if (s.blur) x.blur = held(s.blurSteps, live) * k();
                    if (s.colorSplit) x.split = held(s.splitSteps, live) * k();
                    if (s.shockwave) {
                        x.radius = held(s.ringRadius, live);
                        x.push = held(s.ringPush, live) * k();
                    }
                }
            }
        } else if (s.onTargetsScreen && age - hurtAt < 5) {
            x.at = mc().player.position().add(0, 1.2, 0);
            x.split = s.colorSplit ? 8 * k() * (5 - age + hurtAt) / 5 : 0;
        }
        return x.page > 0 || x.dim > 0 || x.blur > 0 || x.split > 0 || x.push > 0 ? x : null;
    }

    @Override
    void camera(float[] add, float yaw, float pitch) {
        if (!s.shake || gone()) return;
        double t = time(), u = u(t);
        if (mine()) {
            double wind = u < 0 ? grown(t) : Math.max(0, 1 - u / 1.5);
            if (s.then != null && u >= 0) return;
            add[1] -= (float) (s.leanDegrees * wind);
            add[2] -= (float) (s.leanDegrees * 0.6 * wind);
            if (u < 0) {
                if (stage > 0) rumble(add, s.rumbleDegrees * new double[]{0.2, 0.5, 1}[stage - 1]);
                double jolt = age - stageAt < 4 ? Math.exp(-(t - stageAt) / 1.2) : 0;
                add[1] += (float) (0.8 * jolt * k());
                return;
            }
            double kick = steps(s.shakeSteps, live(t)) * k();
            add[1] -= (float) (s.shakeDegrees * kick);
            add[0] -= (float) (s.shakeDegrees * 0.4 * kick);
            add[2] += (float) (s.shakeDegrees * 0.55 * kick);
        } else if (u >= 0 && u < 9 && mc().player != null) {
            double near = 1 - Math.sqrt(mc().player.distanceToSqr(from)) / 18;
            if (near > 0) rumble(add, near * (1 - u / 9) * 1.4 * k());
            if (s.onTargetsScreen && age - hurtAt < 6) rumble(add, 2.6 * k());
        }
    }

    private void rumble(float[] add, double degrees) {
        double p = AbilityClock.partial();
        for (int i = 0; i < 3; i++) {
            double a = random(age, 40 + i) - 0.5, b = random(age + 1, 40 + i) - 0.5;
            add[i] += (float) ((a + (b - a) * p) * 2 * degrees);
        }
    }

    @Override
    double fov() {
        if (!mine() || !s.fovKick || gone()) return 0;
        double t = time(), u = u(t), live = live(t), hold = s.fovHold * s.power;
        if (u < 0) return hold * (0.75 * stage / 3.0 + 0.25 * grown(t)) - (age - stageAt < 5 ? 0.025 * Math.exp(-(t - stageAt)) : 0);
        if (s.then != null) return 0;
        if (live < 0) return hold * 1.2;
        return live < 10 ? s.fovBlow * Math.min(1.6, k()) * Math.pow(1 - live / 10, 2) : 0;
    }

    @Override
    float walk() {
        return gone() || u() > 3 ? 1 : u() >= 0 ? 0.1f : s.walk;
    }

    // ---------------------------------------------------------------- bodies

    @Override
    double[] hand(double t) {
        double u = u(t);
        if (gone() || u > 13) return null;
        if (u < 0) {
            double g = grown(t), jolt = 0.006 * stage * (random((int) (t * 2), 50) - 0.5) * 2, back = u > -s.swingTicks ? 0.35 * (1 + u / Math.max(1, s.swingTicks)) : 0;
            return new double[]{0.02 * g + jolt, 0.10 * g + jolt, -0.12 * g - back * 0.4, 22 * g + 20 * back, 8 * g, 14 * g};
        }
        double out = settle(u / 1.1, 3), rest = u < 4 ? 1 : 1 - settle((u - 4) / 9, 2);
        return new double[]{-0.34 * out * rest, 0.06 * out * rest, 0.42 * out * rest, -74 * out * rest, 24 * out * rest, 0};
    }

    @Override
    double[] stance(double t) {
        double u = u(t);
        if (gone() || u > 12) return null;
        if (u < 0) {
            double g = 0.5 * grown(t) + 0.5 * stage / 3.0;
            return new double[]{12 * g, 38 * g, -0.12 * g, 1 - 0.14 * g};
        }
        double rest = u < 3 ? 1 : 1 - settle((u - 3) / 9, 1.8), kick = Math.exp(-u / 2.2);
        return new double[]{(20 + 10 * kick) * rest, -34 * rest, 0.28 * rest, (1 - 0.08 + 0.06 * kick - 0.02) * rest + 1 - rest};
    }

    @Override
    HumanoidModel.ArmPose arms(double t) {
        if (gone() || u() > 6) return null;
        return u(t) < 0 ? HumanoidModel.ArmPose.CROSSBOW_CHARGE : null;
    }
}
