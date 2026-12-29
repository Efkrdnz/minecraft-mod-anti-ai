import com.example.examplemod.vfx.*;
import java.io.*;

/** Prints the real meshes of java/common for slash_scene.py. Lines in: LOOK yaw pitch cx cy cz time seed, then LINE ... */
public class SlashDump {
    static final StringBuilder SB = new StringBuilder();

    static void head(String layer, int age, int seed, int life, int row, int outer, int inner, int span, String sheet) {
        SB.append("MESH " + layer + " " + age + " " + (seed & 255) + " " + life + " " + row + " " + outer + " " + inner + " " + span + " " + sheet + "\n");
    }

    public static void main(String[] args) throws Exception {
        SlashShape.Out out = (x, y, z, u, v) -> SB.append(x + " " + y + " " + z + " " + u + " " + v + "\n");
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        for (String l; (l = in.readLine()) != null; ) {
            String[] p = l.trim().split("\\s+");
            SB.append("SHOT\n");
            if (p[0].equals("CUTS")) {
                for (SlashLook k : SlashLook.values()) for (SlashLook.Cut c : k.cuts)
                    SB.append("CUT " + k + " " + c.outer() + " " + c.inner() + " " + c.span() + " " + c.life() + " " + c.ramp().ordinal() + " "
                            + (c.air() == null ? -1 : c.air().ordinal()) + " " + c.airOuter() + " " + c.airInner() + " " + c.airSpan() + " " + c.sheet() + "\n");
                continue;
            }
            SlashLook look = SlashLook.valueOf(p[0]);
            float[] f = new float[p.length];
            for (int i = 1; i < p.length; i++) f[i] = Float.parseFloat(p[i]);
            float cx = f[3], cy = f[4], cz = f[5], time = f[6];
            int seed = (int) f[7], age = (int) Math.floor(time);
            float hitAt = p.length > 8 ? f[8] : -1;
            int first = 0;
            for (int i = 0; i < look.cuts.length; i++) {
                SlashLook.Cut c = look.cuts[i];
                SlashShape.Plane plane = SlashShape.plane(c, f[1], f[2]);
                int a = age - c.delay();
                if (a < 0 || a >= c.life()) continue;
                if (c.air() != null) {
                    head("wind", a, seed + i * 41, c.life(), c.air().ordinal(), c.airOuter(), c.airInner(), c.airSpan(), c.sheet());
                    SlashShape.ring(plane, cx, cy, cz, c.airOuter(), c.airInner(), c.airSpan(), 14, SlashShape.behind(plane, cx, cy, cz, 0.02f), out);
                }
                head("stroke", a, seed + i * 41, c.life(), c.ramp().ordinal(), c.outer(), c.inner(), c.span(), c.sheet());
                SlashShape.ring(plane, cx, cy, cz, c.outer(), c.inner(), c.span(), 14, 0, out);
            }
            SlashLook.Cut m = look.cuts[0];
            SlashShape.Plane plane = SlashShape.plane(m, f[1], f[2]);
            head("sparks", age, seed, 12, 0, 0, 0, 0, "-");
            SlashShape.sparks(plane, m, cx, cy, cz, time - m.delay(), seed, look.sparks, look.sparkRamp.ordinal(), out);
            if (hitAt >= 0) {
                double an = Math.toRadians((hitAt - 0.5f) * m.span());
                float r = 1.8f, u = (float) Math.sin(an) * r, v = (float) Math.cos(an) * r;
                head("line", age, seed, 12, 0, 0, 0, 0, "-");
                SlashShape.impact(cx + plane.xx() * u + plane.yx() * v, cy + plane.xy() * u + plane.yy() * v, cz + plane.xz() * u + plane.yz() * v,
                        SlashShape.tangent(plane, m.span(), hitAt), age - m.delay() - SlashTimeline.tickAt(hitAt, m.life()), look == SlashLook.CLAW || look == SlashLook.RAKE ? 2 : 0, out);
            }
        }
        System.out.print(SB);
    }
}
