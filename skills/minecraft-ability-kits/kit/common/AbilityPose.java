package com.example.examplemod.ability;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Client. Moves the hand in the first person, the caster's body and the bodies that were hit. Drawing only, hitboxes stay. */
public final class AbilityPose {
    private static final double RIGHT = 0.56, DOWN = -0.52, AHEAD = -0.72;     // where the game holds an item

    private AbilityPose() {
    }

    // ---------------------------------------------------------------- first person

    /** From RenderHandEvent. True: drawn here, cancel the event. */
    public static boolean hand(InteractionHand hand, PoseStack stack, MultiBufferSource buffers, int light, ItemStack item) {
        LocalPlayer player = Minecraft.getInstance().player;
        double[] k = null;
        for (AbilityView<?> v : AbilityClock.running()) {
            double[] own = v.mine() ? v.hand(v.time()) : null;
            if (own != null) k = own;
        }
        if (k == null || hand != InteractionHand.MAIN_HAND || item.isEmpty()) return false;
        boolean left = player.getMainArm() == HumanoidArm.LEFT;           // everything mirrored
        int side = left ? -1 : 1;
        stack.pushPose();
        stack.translate(side * (RIGHT + k[0]), DOWN + k[1], AHEAD - k[2]);
        stack.mulPose(Axis.YP.rotationDegrees((float) (side * k[4])));
        stack.mulPose(Axis.XP.rotationDegrees((float) k[3]));
        stack.mulPose(Axis.ZP.rotationDegrees((float) (side * k[5])));
        Minecraft.getInstance().gameRenderer.itemInHandRenderer.renderItem(player, item,
                left ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, left, stack, buffers, light);
        stack.popPose();
        if (AbilityScreen.pageWanted() && buffers instanceof MultiBufferSource.BufferSource batch) {
            batch.endBatch();                                            // the page wants to know what is the hand, and the
            AbilityScreen.depth(AbilityScreen.HAND);                     // game clears the depth again before the HUD
        }
        return true;
    }

    // ---------------------------------------------------------------- bodies, from RenderLivingEvent

    /** Before the game draws a living thing. True: the stack is pushed, pop it afterwards. */
    public static boolean before(LivingEntity e, EntityModel<?> model, PoseStack stack, float partial) {
        AbilityView<?> v = null;
        AbilityClock.Struck hit = AbilityClock.struck(e);
        double[] k = null;
        for (AbilityView<?> x : AbilityClock.running()) {
            double[] own = x.casterId == e.getId() ? x.stance(x.time()) : null;
            if (own == null) continue;
            v = x;
            k = own;
        }
        if (k == null && hit == null) return false;
        stack.pushPose();
        if (hit != null) struck(hit, stack);
        if (k == null) return true;
        float yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot), side = e.getMainArm() == HumanoidArm.LEFT ? -1 : 1;
        stack.mulPose(Axis.YP.rotationDegrees(-yaw));                    // ahead is +z from here
        stack.translate(0, 0, k[2]);
        stack.mulPose(Axis.YP.rotationDegrees((float) (-side * k[1])));
        stack.mulPose(Axis.XP.rotationDegrees((float) k[0]));
        float tall = (float) k[3], wide = 1 / Mth.sqrt(tall);
        stack.scale(wide, tall, wide);
        stack.mulPose(Axis.YP.rotationDegrees(yaw));
        HumanoidModel.ArmPose arms = v.arms(v.time());
        if (arms != null && e instanceof Player && model instanceof HumanoidModel<?> body) {      // the game sets it anew every frame
            if (side > 0) body.rightArmPose = arms;
            else body.leftArmPose = arms;
        }
        return true;
    }

    /** After the game drew a living thing: a view may want to keep how it stood. */
    public static <T extends LivingEntity> void after(T e, LivingEntityRenderer<T, ?> renderer, float partial) {
        for (AbilityView<?> v : AbilityClock.running()) {
            v.drawn(e, renderer.getTextureLocation(e), () -> {
                PoseStack stack = new PoseStack();                       // the same steps as LivingEntityRenderer
                float size = e instanceof Player ? 0.9375f : 1;
                stack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)));
                stack.scale(-size, -size, size);
                stack.translate(0, -1.501f, 0);
                return AbilityVersion.shape(renderer.getModel(), stack);
            });
        }
    }

    /** It gives a little and trembles while it is held, then leans away from the force and is stretched along it. */
    private static void struck(AbilityClock.Struck x, PoseStack stack) {
        double u = AbilityClock.time() - x.at, v = u - x.hold;
        Vec3 way = x.way.multiply(1, 0, 1);
        if (way.lengthSqr() < 1.0E-6) return;
        way = way.normalize();
        double lean, push, along, tall;
        if (v < 0) {
            lean = 7 * x.strong;
            push = 0.05 + ((int) u % 2 == 0 ? 0.06 : -0.035);
            along = 1 - 0.22 * Math.min(1, x.strong);
            tall = 0.93;
        } else {
            double k = v < 3 ? 1 - Math.pow(1 - v / 3, 2.6) : Math.cos((v - 3) / 6.5 * Math.PI) * Math.exp(-(v - 3) / 4.2);
            double long_ = Math.sin((v + 0.8) / 2.7 * Math.PI) * Math.exp(-(v + 0.8) / 3) * x.strong;
            lean = 30 * x.strong * k;
            push = 0.3 * x.strong * k;
            along = Math.max(0.5, 1 + 0.5 * long_);
            tall = Math.max(0.6, 1 + 0.18 * long_);
        }
        float yaw = (float) Math.toDegrees(Math.atan2(way.x, way.z));
        stack.mulPose(Axis.YP.rotationDegrees(yaw));
        stack.translate(0, 0, push);
        stack.mulPose(Axis.XP.rotationDegrees((float) lean));
        float side = (float) (1 / Math.sqrt(Math.max(0.3, along * tall)));
        stack.scale(side, (float) tall, (float) along);
        stack.mulPose(Axis.YP.rotationDegrees(-yaw));
    }
}
