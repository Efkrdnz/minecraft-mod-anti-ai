package com.example.examplemod.vfx;

import com.example.examplemod.vfx.AttackFx.Kind;
import java.util.List;
import java.util.function.Consumer;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * The timelines from references/attack-*.md as code. Tick 0 is the tick the packet arrives, which should be the
 * tick the ability goes active; wind-up animation belongs before it. Sound and particles are not here.
 */
public final class AttackRecipes {
    /** Rows of ramps.png. */
    public static final int STEEL = 0, EMBER = 1, FROST = 2, STORM = 3, VOID = 4, VENOM = 5, ROSE = 6, GOLD = 7,
            INK = 8, TIDE = 9, DUST = 10, MOSS = 11;

    private AttackRecipes() {
    }

    /** One swing. combo counts hits: each swing mirrors the last one and slants differently. */
    public static void slash(Consumer<AttackFx> add, Vector3d eye, Vector3f look, int combo, int row, int seed) {
        float[] rolls = {18, -26, 34, -9};
        AttackGeometry.Axes a = AttackGeometry.swing(look, 35, rolls[Math.floorMod(combo, 4)], (combo & 1) == 1);
        Vector3f f = new Vector3f(look).normalize();
        Vector3d c = new Vector3d(eye).add(f.x * 1.1, f.y * 1.1 - 0.35, f.z * 1.1);
        add.accept(AttackFx.plane(Kind.SLASH_ARC, c, a.x(), a.y(), row, seed));
    }

    /** Small star on what was hit. finisher adds the dark tick and a bigger star; use it once per combo. */
    public static void hit(Consumer<AttackFx> add, Vector3d at, Vector3f blow, boolean finisher, int row, int seed) {
        int s = finisher ? 40 : 24;
        add.accept(AttackFx.billboard(Kind.IMPACT_BURST, at, blow, row, seed).size(s, s)
                .life(finisher ? 8 : 6).knob(finisher ? 1 : 0));
    }

    /** Draw-cut: the line hangs for 4 ticks, then the halves slide and every target bursts in turn. */
    public static void drawCut(Consumer<AttackFx> add, Vector3d centre, Vector3f look, float slantDeg,
                               List<Vector3d> targets, int row, int seed) {
        Vector3f f = new Vector3f(look).normalize();
        Vector3f side = f.cross(0, 1, 0, new Vector3f());
        if (side.lengthSquared() < 1e-4f) side.set(1, 0, 0);
        side.normalize();
        Vector3f up = side.cross(f, new Vector3f());
        float c = (float) Math.cos(Math.toRadians(slantDeg)), s = (float) Math.sin(Math.toRadians(slantDeg));
        Vector3f x = new Vector3f(side).mul(c).add(new Vector3f(up).mul(s));
        Vector3f y = new Vector3f(up).mul(c).sub(new Vector3f(side).mul(s));
        add.accept(AttackFx.plane(Kind.CUT_LINE, centre, x, y, row, seed));
        for (int i = 0; i < targets.size(); i++) {
            add.accept(AttackFx.billboard(Kind.IMPACT_BURST, targets.get(i), x, row, seed + 37 * i)
                    .size(24, 24).delay(6 + i).knob(i == targets.size() - 1 ? 1 : 0));
        }
    }

    /** Five ticks of a growing core at the hand, then the ray. widthTexels 12 for a ray, 30 for two hands. */
    public static void beam(Consumer<AttackFx> add, Vector3d hand, Vector3d end, int widthTexels, int holdTicks,
                            int row, int seed) {
        Vector3f aim = new Vector3f((float) (end.x - hand.x), (float) (end.y - hand.y), (float) (end.z - hand.z));
        add.accept(AttackFx.billboard(Kind.ORB_CORE, hand, aim, row, seed).size(12, 10).life(2));
        add.accept(AttackFx.billboard(Kind.ORB_CORE, hand, aim, row, seed).size(20, 16).life(3).delay(2));
        add.accept(AttackFx.ribbon(Kind.BEAM, hand, end, row, seed).size(0, widthTexels).life(holdTicks + 7).delay(5));
        int star = Math.min(40, widthTexels + 6);
        for (int t = 5, i = 0; t < holdTicks + 8; t += i % 2 == 0 ? 5 : 7, i++) {     // uneven beat
            add.accept(AttackFx.billboard(Kind.IMPACT_BURST, end, aim, row, seed + 53 * i)
                    .size(star, star).delay(t).knob(i == 0 ? 1 : 0));
        }
    }

    /** points: the hand, then each target in order. One hop every 2 ticks. */
    public static void chain(Consumer<AttackFx> add, List<Vector3d> points, int row, int seed) {
        for (int i = 0; i + 1 < points.size(); i++) {
            Vector3d a = points.get(i), b = points.get(i + 1);
            Vector3f blow = new Vector3f((float) (b.x - a.x), (float) (b.y - a.y), (float) (b.z - a.z));
            add.accept(AttackFx.ribbon(Kind.BOLT, a, b, row, seed + 47 * i).delay(2 * i));
            add.accept(AttackFx.billboard(Kind.IMPACT_BURST, b, blow, row, seed + 91 * i)
                    .size(24, 24).delay(2 * i + 1).knob(i + 2 == points.size() ? 1 : 0));
        }
    }

    /** from and to are at body centre. The body copies are Afterimages.java. */
    public static void dash(Consumer<AttackFx> add, Vector3d from, Vector3d to, int row, int seed) {
        add.accept(AttackFx.ribbon(Kind.DASH_STREAKS, from, to, row, seed));
    }

    /** ground is the point of contact; light is the packed light just above it. */
    public static void slam(Consumer<AttackFx> add, Vector3d ground, int row, int groundRow, int light, int seed) {
        Vector3f x = new Vector3f(1, 0, 0), y = new Vector3f(0, 0, -1);
        Vector3d low = new Vector3d(ground).add(0, 0.02, 0), high = new Vector3d(ground).add(0, 0.05, 0);
        add.accept(AttackFx.plane(Kind.GROUND_CRACK, low, x, y, row, seed).size(96, 96).light(light));
        add.accept(AttackFx.plane(Kind.SLAM_WAVE, high, x, y, groundRow, seed + 13).light(light));
    }
}
