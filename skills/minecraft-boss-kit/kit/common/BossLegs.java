package com.example.examplemod.boss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Client. The legs of a body with four, six or eight of them: bones right_leg_1 to right_leg_4 (from the front to the back) and left_leg_1 to left_leg_4, in the root.
 * If a leg has a second part, name it like the first one with _shin: then the knees go up when it crouches, and the feet stay where they are.
 */
final class BossLegs {
    private record Leg(ModelPart thigh, ModelPart shin, int side, int row) {
    }

    private final List<Leg> legs = new ArrayList<>();
    /** From the ground to the hips, in texels. */
    final float high;

    BossLegs(ModelPart root) {
        float hips = 0;
        for (int side = -1; side <= 1; side += 2) {
            for (int row = 1; row <= 4; row++) {
                String name = (side < 0 ? "right_leg_" : "left_leg_") + row;
                if (!root.hasChild(name)) continue;
                ModelPart thigh = root.getChild(name);
                legs.add(new Leg(thigh, thigh.hasChild(name + "_shin") ? thigh.getChild(name + "_shin") : null, side, row));
                hips = Math.max(hips, 24 - thigh.y);
            }
        }
        high = hips;
    }

    boolean none() {
        return legs.isEmpty();
    }

    /** After resetPose. sink: texels the whole body goes down. dead: 0 to 1, they curl up. lift: 0 to 1, the front pair goes up. */
    void move(float walk, float amount, float sink, float dead, float lift) {
        for (Leg l : legs) {
            float step = walk * 1.1F + ((l.row + (l.side + 1) / 2) % 2 == 0 ? 0 : Mth.PI);             // half of the feet are on the ground at any time
            float up = Math.max(0, -Mth.sin(step)) * 0.3F * amount + (l.row == 1 ? lift * 0.6F : 0);
            l.thigh.yRot += Mth.cos(step) * 0.3F * amount;
            if (l.shin == null) {
                l.thigh.zRot -= l.side * (sink * 0.045F + up + dead * 0.5F);
                continue;
            }
            float tilt = -l.side * l.thigh.zRot, reach = Math.max(4, Math.abs(l.shin.x) * Mth.cos(l.thigh.yRot));
            float bend = (float) Math.asin(Mth.clamp(Mth.sin(tilt) + sink * (1 - dead) / reach, -0.985F, 0.985F)) - tilt;
            l.thigh.zRot -= l.side * (bend + up * 0.6F + dead * 0.5F);
            l.shin.zRot += l.side * (bend + up * 0.2F + dead * 1.6F);
        }
    }
}
