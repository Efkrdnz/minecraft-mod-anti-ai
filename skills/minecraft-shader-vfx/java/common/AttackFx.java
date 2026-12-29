package com.example.examplemod.vfx;

import org.joml.Vector3d;
import org.joml.Vector3f;

/** One attack quad that is alive on the client: what it is, where it is, when it began. No Minecraft types. */
public final class AttackFx {
    /** Name of the shader, default quad size in texels, default life in ticks, rows of the fallback sheet. */
    public enum Kind {
        SLASH_ARC(56, 36, 6, 0, 1, 2, 3, 4, 5),
        CUT_LINE(96, 14, 10, 0, 1, 3, 5, 6, 8, 9),
        ORB_CORE(20, 16, 40, 0, 2, 4, 6, 8, 10),
        TRAIL(200, 10, 56, 0, 1, 2, 3, 4, 5),
        BEAM(112, 32, 20, 0, 1, 2, 6, 9, 16, 17, 18, 19),
        BOLT(96, 28, 6, 0, 1, 2, 3, 4, 5),
        DASH_STREAKS(80, 28, 8, 0, 1, 2, 3, 4, 5, 6, 7),
        IMPACT_BURST(40, 40, 6, 0, 1, 2, 3, 4, 5),
        GROUND_CRACK(64, 64, 60, 0, 1, 2, 6, 10, 20, 46, 54),
        SLAM_WAVE(96, 96, 8, 0, 1, 2, 3, 4, 5, 6, 7);

        public final int width, height, life;
        /** The tick each row of the fallback sheet was drawn at. */
        public final int[] sheetTicks;

        Kind(int width, int height, int life, int... sheetTicks) {
            this.width = width;
            this.height = height;
            this.life = life;
            this.sheetTicks = sheetTicks;
        }

        public String shader() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public enum Place { PLANE, BILLBOARD, RIBBON }

    public final Kind kind;
    public final Place place;
    public final Vector3d at = new Vector3d();       // centre, or the start of a ribbon
    public final Vector3d to = new Vector3d();       // end of a ribbon
    public final Vector3f x = new Vector3f();        // PLANE: direction of texel x. BILLBOARD: the aim
    public final Vector3f y = new Vector3f();        // PLANE: direction of texel y
    public int width, height, life;
    public int seed, row, light = 0xF000F0;
    public float knob;
    public int age;                                  // negative while the effect waits for its turn

    private AttackFx(Kind kind, Place place, int row, int seed) {
        this.kind = kind;
        this.place = place;
        this.width = kind.width;
        this.height = kind.height;
        this.life = kind.life;
        this.row = row;
        this.seed = seed & 255;
    }

    public static AttackFx plane(Kind kind, Vector3d centre, Vector3f x, Vector3f y, int row, int seed) {
        AttackFx fx = new AttackFx(kind, Place.PLANE, row, seed);
        fx.at.set(centre);
        x.normalize(fx.x);
        y.normalize(fx.y);
        return fx;
    }

    public static AttackFx billboard(Kind kind, Vector3d centre, Vector3f aim, int row, int seed) {
        AttackFx fx = new AttackFx(kind, Place.BILLBOARD, row, seed);
        fx.at.set(centre);
        fx.x.set(aim);
        return fx;
    }

    /** Its length in texels comes from the two ends. The shader needs 1 to 32767. */
    public static AttackFx ribbon(Kind kind, Vector3d from, Vector3d to, int row, int seed) {
        AttackFx fx = new AttackFx(kind, Place.RIBBON, row, seed);
        fx.at.set(from);
        fx.to.set(to);
        fx.width = Math.max(1, Math.min(32767, (int) Math.round(from.distance(to) * 16)));
        return fx;
    }

    public AttackFx size(int w, int h) {
        if (place != Place.RIBBON) width = w;
        height = h;
        return this;
    }

    public AttackFx life(int ticks) {
        life = Math.max(1, Math.min(255, ticks));    // it travels in one colour byte
        return this;
    }

    public AttackFx delay(int ticks) {
        age = -ticks;
        return this;
    }

    public AttackFx knob(float value) {
        knob = value;
        return this;
    }

    public AttackFx light(int packed) {
        light = packed;
        return this;
    }
}
