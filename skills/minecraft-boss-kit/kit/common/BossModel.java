package com.example.examplemod.boss;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Client. A vanilla model that moves by itself. Your class only builds the cubes (createBodyLayer) and hands over the baked root.
 * The parts must be called body, head, right_arm, left_arm, right_leg, left_leg. head and arms are children of body, body turns at the hips (its pivot).
 * With four, six or eight legs: BossLegs. A part that is missing is left out. More parts (a tail, a cloak): override setupAnim, call super first, then turn yours.
 */
public class BossModel<T extends BossMob> extends HierarchicalModel<T> {
    protected final ModelPart root;
    private final BossLegs legs;
    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg;

    public BossModel(ModelPart root) {
        this.root = root;
        legs = new BossLegs(root);
        body = part("body");
        head = part("head");
        rightArm = part("right_arm");
        leftArm = part("left_arm");
        rightLeg = part("right_leg");
        leftLeg = part("left_leg");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    /** In the root or in the body. Null when there is none. */
    protected final ModelPart part(String name) {
        if (root.hasChild(name)) return root.getChild(name);
        return root.hasChild("body") && root.getChild("body").hasChild(name) ? root.getChild("body").getChild(name) : null;
    }

    @Override
    public void setupAnim(T boss, float walk, float walkAmount, float clock, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float[] p = BossPose.at(boss.settings(), boss.state(), boss.attack(), boss.age(clock - boss.tickCount), walk, walkAmount, clock, headYaw, headPitch);
        turn(body, p, BossPose.BODY);
        turn(head, p, BossPose.HEAD);
        turn(rightArm, p, BossPose.RIGHT_ARM);
        turn(leftArm, p, BossPose.LEFT_ARM);
        turn(rightLeg, p, BossPose.RIGHT_LEG);
        turn(leftLeg, p, BossPose.LEFT_LEG);
        float leg = rightLeg == null ? 0 : 24 - rightLeg.y, down = p[BossPose.DOWN] * leg;
        for (ModelPart x : new ModelPart[]{body, rightLeg, leftLeg}) if (x != null) x.y += down;
        if (!legs.none()) {                                             // it does not fall over like somebody on two legs: it drops and curls up
            float dead = Math.min(1, p[BossPose.TIP] / 84), sink = p[BossPose.DOWN] * legs.high * 0.75f * (1 - dead) + dead * legs.high * 0.7f;
            boolean stomps = rightLeg == null && boss.attack() != null && boss.attack().pose.equals("stomp");
            root.y += sink;
            legs.move(walk, boss.state() == BossFight.WAIT || boss.state() == BossFight.FALL ? 0 : Math.min(1, walkAmount * 1.4f), sink, dead,
                    stomps ? Math.max(0, Math.min(1, -p[BossPose.RIGHT_LEG] / 82)) : 0);
        } else if (p[BossPose.TIP] != 0) {                                     // around the feet
            double tip = Math.toRadians(p[BossPose.TIP]);
            root.xRot = (float) tip;
            root.y = (float) (24 - 24 * Math.cos(tip) - 6 * Math.sin(tip));
            root.z = (float) (-24 * Math.sin(tip));
        }
    }

    private static void turn(ModelPart part, float[] p, int at) {
        if (part == null) return;
        part.xRot += (float) Math.toRadians(p[at]);
        part.yRot += (float) Math.toRadians(p[at + 1]);
        part.zRot += (float) Math.toRadians(p[at + 2]);
    }
}
