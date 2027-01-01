package com.example.examplemod.boss;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Client. A helper's looks: textures/entity/NAME.png and the cubes of boss_model.py. */
public class BossHelperRenderer extends MobRenderer<BossHelper, BossHelperRenderer.Model> {
    private final ResourceLocation texture;

    public BossHelperRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name, float shadow) {
        this(context, new Model(context.bakeLayer(layer)), name, shadow);
    }

    /** With a model class of your own. */
    public BossHelperRenderer(EntityRendererProvider.Context context, Model model, String name, float shadow) {
        super(context, model, shadow);
        texture = BossVersion.id("examplemod:textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(BossHelper mob) {
        return texture;
    }

    /** Moves the same bones as a boss, each only if it is there: body, head, right_arm, left_arm, right_leg, left_leg. With four, six or eight legs: BossLegs. Without legs it hops. */
    public static class Model extends HierarchicalModel<BossHelper> {
        /** Ticks it needs to dig itself out of the ground. */
        private static final float RISE = 14;
        private final BossLegs legs;
        private final ModelPart root, body, head, rightArm, leftArm, rightLeg, leftLeg;

        public Model(ModelPart root) {
            this.root = root;
            legs = new BossLegs(root);
            body = part("body");
            head = part("head");
            rightArm = part("right_arm");
            leftArm = part("left_arm");
            rightLeg = part("right_leg");
            leftLeg = part("left_leg");
        }

        /** In the root or in the body. A part of its own that nobody has drawn stands for one that is not there. */
        private ModelPart part(String name) {
            if (root.hasChild(name)) return root.getChild(name);
            if (root.hasChild("body") && root.getChild("body").hasChild(name)) return root.getChild("body").getChild(name);
            return new ModelPart(java.util.List.of(), java.util.Map.of());
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(BossHelper mob, float walk, float walkAmount, float clock, float headYaw, float headPitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            float amount = Math.min(1, walkAmount * 1.5F), step = Mth.cos(walk * 1.2F), rock = Mth.sin(walk * 1.2F);
            rightLeg.xRot += step * 1.05F * amount;
            leftLeg.xRot -= step * 0.95F * amount;
            rightArm.xRot -= step * 0.7F * amount;
            leftArm.xRot += step * 0.55F * amount;
            body.xRot += 0.14F * amount + Mth.sin(clock * 0.08F) * 0.02F;
            body.zRot += rock * 0.13F * amount;
            head.yRot += Mth.clamp(headYaw, -50, 50) * Mth.DEG_TO_RAD;
            head.xRot += headPitch * Mth.DEG_TO_RAD;
            head.zRot += Mth.sin(walk * 1.2F - 0.9F) * 0.1F * amount;
            float hidden = Math.max(0, 1 - clock / RISE);
            root.y += hidden * hidden * Math.max(10, mob.getBbHeight() * 16);
            body.xRot -= hidden * 0.5F;
            if (!legs.none()) legs.move(walk * 1.4F, amount, 0, 0, attackTime > 0 ? Mth.sin(attackTime * Mth.PI) : hidden);
            else if (!root.hasChild("right_leg")) body.y -= Math.abs(rock) * 3 * amount;
            if (attackTime > 0) {                                       // butts, with an arm if it has one
                float hit = Mth.sin(attackTime * Mth.PI);
                body.xRot += hit * 0.6F;
                rightArm.xRot -= hit * 1.6F;
            }
        }
    }
}
