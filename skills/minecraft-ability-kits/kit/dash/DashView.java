package com.example.examplemod.ability;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Client: the picture of one dash. u counts from the leap, w from the stop, o from the moment the cuts open. */
final class DashView extends AbilityView<DashSettings> {
    private record Ghost(float[] shape, ResourceLocation skin, Vec3 at, int born, int life) {
    }

    private record Cut(int entity, int born, Vec3 at) {
    }

    private final int[] ramp;
    private final List<Ghost> ghosts = new ArrayList<>();
    private final List<Cut> cuts = new ArrayList<>();
    private Vec3 way = new Vec3(0, 0, 1), from = Vec3.ZERO, to = Vec3.ZERO, middle = Vec3.ZERO;
    private AbilityGround ground;
    private int lastGhost = -9, opened = -1;
    private boolean paged;

    DashView(DashSettings s, AbilityPacket start) {
        super(s, start);
        ramp = AbilityColor.ramp(s.color, s.shades);
    }

    private int u() {
        return age - s.windUpTicks;
    }

    private int stopped() {
        return u() - s.dashTicks;
    }

    private boolean brokenOff() {
        return endedAt >= 0 && endedAt < s.windUpTicks;
    }

    @Override
    boolean over() {
        return brokenOff() || stopped() > (s.kickOff ? 55 : 24) || caster() == null && stopped() > 12;
    }

    @Override
    void event(AbilityPacket p) {
        if (p.kind() != AbilityPacket.EVENT) return;
        if (p.n() == Dash.LEAP) way = p.a();
        if (p.n() == Dash.PASSED) {
            cuts.add(new Cut((int) p.b().x, age, p.a()));
            if (mine() && s.silence) AbilitySounds.quiet(s.dashTicks + s.cutDelay + 6, 0.12f);
        }
        if (p.n() == Dash.OPEN) {
            opened = age;
            middle = p.a();
            if (mine()) paged = s.pages && AbilityScreen.pages(20);
            AbilitySounds.loud();
            AbilitySounds.play(s.soundCut, middle, s.volume * s.volumeCut, s.pitch);
            AbilitySounds.play(s.soundBody, middle, s.volume * s.volumeBody, s.pitch * 1.15f);
            if (s.chips) for (Cut c : cuts) chips(c.at.add(0, 0.2, 0), way.scale(0.4), 9, 0.9, 0.2);
        }
    }

    @Override
    void tick() {
        LivingEntity e = caster();
        if (e == null || brokenOff()) return;
        int u = u();
        if (age == 0 && s.windUpTicks > 0) AbilitySounds.play(s.soundCrouch, e.position(), s.volume * s.volumeCrouch, s.pitch);
        if (u <= 0) {
            way = Dash.look(e, s);
            from = to = e.position();
        }
        if (u == 0) {
            ground = new AbilityGround(e.level(), from, 4);
            AbilitySounds.play(s.soundLeap, from, s.volume * s.volumeLeap, s.pitch);
            if (s.chips) chips(from.add(0, 0.1, 0), way.scale(-0.5), 22, 0.8, 0.22);
        }
        if (u >= 0 && stopped() <= 1) {
            if (mine()) Dash.push(e, s, way, u);
            to = e.position();
        }
        if (stopped() == 0) {
            AbilitySounds.play(s.soundStop, to, s.volume * s.volumeStop, s.pitch);
            if (s.chips) chips(to.add(way.scale(0.4)).add(0, 0.1, 0), way.scale(0.45), 14, 0.7, 0.14);
        }
    }

    /** The body leaves its pose behind, at unequal distances, and each one lasts a little longer than the one before. */
    @Override
    void drawn(LivingEntity e, ResourceLocation skin, Supplier<float[]> shape) {
        if (e.getId() != casterId || ghosts.size() >= s.ghosts || u() < 0 || stopped() > 0 || lastGhost == age) return;
        double share = (u() + 0.5) / Math.max(1, s.dashTicks);
        if (s.ghosts <= s.dashTicks && ghosts.size() > share * s.ghosts) return;
        lastGhost = age;
        ghosts.add(new Ghost(shape.get(), skin, of(e, AbilityClock.partial()), age, 9 + ghosts.size() * 3));
    }

    // ---------------------------------------------------------------- the world

    @Override
    void draw(AbilityDraw d) {
        if (brokenOff()) return;
        LivingEntity e = caster();
        int u = u(), w = stopped();
        boolean own = ownEyes();
        Vec3 body = new Vec3(0, e == null ? 0.95 : e.getBbHeight() * 0.52, 0), side = new Vec3(-way.z, 0, way.x), up = new Vec3(0, 1, 0);
        if (side.lengthSqr() < 0.01) side = new Vec3(1, 0, 0);

        for (Ghost g : ghosts) {
            Vec3 at = g.at.subtract(d.camera).multiply(1, 0, 1);
            if (age - g.born < g.life && (at.lengthSqr() > 1.2 || !own)) d.part("ability_ghost", ramp, seed + g.born, age - g.born, g.life).body(g.at, g.shape, g.skin);
        }
        if (u < 0) return;
        Vec3 now = e != null && w <= 0 ? of(e, d.partial) : to;
        double far = now.subtract(from).length();
        if (s.streaks && w < 11 && far > 0.6) {
            Vec3 head = own && w < 2 ? now.subtract(way.scale(1.1)) : now.add(way.scale(0.3));
            d.part("ability_streaks", ramp, seed, u, s.dashTicks + 11).with("Density", s.density).ribbon(from.add(body), head.add(body), 40);
            d.part("ability_streaks", ramp, seed + 90, u, s.dashTicks + 7).with("Density", s.density * 0.6).ribbon(from.add(body).add(side.scale(0.5)), head.add(body).add(side.scale(0.35)).subtract(way.scale(0.6)), 26);
        }
        if (s.kickOff) {
            if (u < 8 && !(own && u < 5)) {                            // too near to the own eyes at first
                d.part("ability_ring", ramp, seed + 3, u, 8).with("Aim", 0.5, -1).with("Thick", 9).plane(from.add(body).add(way.scale(0.4 + 0.25 * u)), side, up, 62, 62);
                d.part("ability_burst", ramp, seed, Math.min(u, 6), 7).with("Spikes", 8).billboard(from.add(0, 0.35, 0), way.scale(-1).add(0, 0.3, 0), 44, 44);
            }
            if (ground != null) {
                Vec3 on = from.add(0, 0.05, 0);
                if (u < 10) d.part("ability_ring", ramp, seed + 9, u, 10).knob(1).with("Aim", -way.x, -way.z).with("Thick", 11).lightAt(on).ground(on, ground, 88, 0.02);
                d.part("ability_crack", ramp, seed, u, 60).with("Arms", 5).with("HotTicks", 9).lightAt(on).ground(on, ground, 60, 0.012);
            }
        }
        // In the own eyes all of it lies behind: there, one long cut runs across the view when they open.
        if (s.cuts && own && opened >= 0 && age - opened < 9 && d.look.dot(middle.subtract(d.camera)) < 0) {
            int open = age - opened, hand = random(1, 5) < 0.5 ? 1 : -1;
            Vec3 at = d.camera.add(d.look.scale(3.1)).add(d.right.scale(0.3 * hand)), across = d.right.scale(Math.cos(0.38)).add(d.up.scale(Math.sin(0.38) * hand));
            d.part("ability_cut", ramp, seed + 77, 1 + open, 10).with("HoldTicks", 1 + s.pageTicks).plane(at, across, across.cross(d.look).scale(-1), 118, 24);
            if (s.flash && open < 6) d.part("ability_burst", ramp, seed + 78, open, 6).knob(1).with("Spikes", 7).billboard(at.add(across.scale(1.1)), across, 60, 60);
        }
        if (s.cuts) for (Cut c : cuts) {
            Entity hurt = mc().level.getEntity(c.entity);
            Vec3 at = hurt == null || opened >= 0 ? c.at.add(0, 1, 0) : hurt.getBoundingBox().getCenter();
            int since = age - c.born, open = opened < 0 ? -1 : age - opened, hang = 60;
            double lean = (12 + 30 * random(c.entity, 3)) * ((c.entity & 1) == 0 ? 1 : -1);
            Vec3 across = d.right.scale(Math.cos(Math.toRadians(lean))).add(d.up.scale(Math.sin(Math.toRadians(lean))));
            Vec3 near = at.subtract(at.subtract(d.camera).normalize().scale(0.75));      // in front of the body
            int life = 9, cut = open < 0 ? Math.min(since, 1) : 1 + open;
            if (open < life) d.part("ability_cut", ramp, seed + c.entity, cut, 1 + life).with("HoldTicks", 1).plane(near, across, across.cross(d.look), 74, 16);
            if (open >= 0 && open < 6) {
                if (s.flash) d.part("ability_burst", ramp, seed + c.entity, open, 6).knob(1).with("Spikes", 9).billboard(near, across, 74, 74);
                d.part("ability_cut", ramp, seed + c.entity + 5, open, 7).with("HoldTicks", 0).plane(near, across.scale(0.4).add(across.cross(d.look)), across, 52, 14);
            }
            if (open >= 0 && open < 8) d.part("ability_ring", ramp, seed + c.entity, open, 8).with("Aim", 0.6, -1).with("Thick", 8).billboard(near, across, 88, 88);
        }
    }

    // ---------------------------------------------------------------- the screen

    /** Ticks since the cuts opened and the picture moves again, below 0 before. */
    private double live() {
        return opened < 0 ? -1 : time() - opened - (paged && s.freeze ? s.pageTicks : 0);
    }

    @Override
    AbilityScreen.Shot shot() {
        if (!mine() || brokenOff()) return null;
        AbilityScreen.Shot x = new AbilityScreen.Shot();
        int u = u(), w = stopped();
        x.seed = seed + age / 2;
        x.line = ramp[4];
        x.way = way;
        x.at = to.add(0, 1.2, 0).add(way.scale(12));
        if (u >= 0 && w < 2) {
            x.rush = s.rush * s.power * (w < 0 ? 1 : 0.5);
            x.blur = s.blur ? (w < 0 ? 22 : 10) * s.power : 0;
            x.split = s.colorSplit ? (w < 0 ? 5 : 2) * s.power : 0;
        }
        if (opened >= 0) {
            double o = time() - opened, live = live();
            x.at = middle;
            x.seed = seed;
            if (paged && o < s.pageTicks) {
                x.page = o < s.pageTicks / 2.0 ? 1 : 2;
                x.freeze = s.freeze;
                x.lines = s.lines;
                x.zoom = 1.07;
                x.ink = s.ink < 0 ? ramp[0] : s.ink;
                x.paper = s.paper;
                x.accent = ramp[2];
            }
            if (live >= 0) {
                if (s.blur) x.blur = held(s.blurSteps, live) * s.power;
                if (s.colorSplit) x.split = held(s.splitSteps, live) * s.power;
                if (s.shockwave) {
                    x.radius = held(s.ringRadius, live);
                    x.push = held(s.ringPush, live) * s.power;
                }
            }
        }
        return x.page > 0 || x.rush > 0 || x.blur > 0 || x.split > 0 || x.push > 0 ? x : null;
    }

    @Override
    void camera(float[] add, float yaw, float pitch) {
        if (!mine() || !s.shake || brokenOff()) return;
        double t = time(), u = t - s.windUpTicks, w = u - s.dashTicks;
        if (u < 0) add[1] += (float) (s.crouchDegrees * settle(t / Math.max(1, s.windUpTicks), 2) * s.power);
        else if (w < 0) {
            add[2] += (float) ((random(2, 9) < 0.5 ? s.rollDegrees : -s.rollDegrees) * Math.sin(clamp(u / s.dashTicks) * Math.PI) * s.power);
            add[1] += (float) ((random(age, 8) - 0.5) * 0.8 * s.power);
        } else if (w < 8) add[1] += (float) (s.stopDegrees * s.power * Math.sin(clamp(w / 2.5) * Math.PI / 2) * Math.pow(1 - w / 8, 2));
        double k = steps(s.shakeSteps, live()) * s.power;
        add[0] += (float) (s.shakeDegrees * k * (random(1, 9) < 0.5 ? 1 : -1));
        add[1] -= (float) (s.shakeDegrees * 0.45 * k);
        add[2] += (float) (s.shakeDegrees * 0.6 * k);
    }

    @Override
    double fov() {
        if (!mine() || !s.fovKick || brokenOff()) return 0;
        double t = time(), u = t - s.windUpTicks, w = u - s.dashTicks, live = live();
        double k = u < 0 ? s.fovCrouch * settle(t / Math.max(1, s.windUpTicks), 2) : w < 0 ? s.fovLeap * settle((u + 0.4) / 1.4, 2) : w < 7 ? s.fovLeap * Math.pow(1 - w / 7, 2.5) : 0;
        if (opened >= 0) k = live < 0 ? -0.14 : live < 9 ? 0.17 * Math.pow(1 - live / 9, 2) : 0;
        return k * Math.min(1.7, s.power);
    }

    @Override
    float walk() {
        return brokenOff() || stopped() > 1 ? 1 : 0;
    }

    // ---------------------------------------------------------------- bodies

    @Override
    double[] hand(double t) {
        double u = t - s.windUpTicks, w = u - s.dashTicks;
        if (brokenOff() || w > 14) return null;
        if (u < 0) {
            double k = settle(t / Math.max(1, s.windUpTicks), 2);
            return new double[]{0.12 * k, -0.10 * k, -0.18 * k, -12 * k, 30 * k, -20 * k};
        }
        double out = settle(u / 1.2, 3), rest = w < 3 ? 1 : 1 - settle((w - 3) / 11, 2);
        double hold = opened < 0 && !cuts.isEmpty() ? 1 : rest;            // the blade stays out until the cuts open
        return new double[]{(-0.72 * out) * hold, 0.10 * out * hold, 0.16 * out * hold, -62 * out * hold, 82 * out * hold, 18 * out * hold};
    }

    @Override
    double[] stance(double t) {
        double u = t - s.windUpTicks, w = u - s.dashTicks;
        if (brokenOff() || w > 9) return null;
        if (u < 0) {
            double k = settle(t / Math.max(1, s.windUpTicks), 2);
            return new double[]{26 * k, 30 * k, -0.15 * k, 1 - 0.18 * k};
        }
        if (w < 0) return new double[]{44, -20, 0.1, 0.94 + 0.10 * Math.sin(clamp(u / 2) * Math.PI)};
        double k = w < 1.5 ? 1 : 1 - settle((w - 1.5) / 7.5, 1.6);
        return new double[]{-14 * k, -26 * k, 0, 1 - 0.14 * k};            // leans back against the stop
    }

    @Override
    HumanoidModel.ArmPose arms(double t) {
        return null;
    }
}
