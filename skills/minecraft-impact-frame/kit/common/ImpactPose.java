package com.example.examplemod.impact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Client. What moves in a blow: the blade in the first person, the attacker's body, the target. Drawing only, hitboxes stay. */
public final class ImpactPose {
    private record Key(Vector3f at, Quaternionf turn) {
        static Key of(double... k) {
            return new Key(new Vector3f((float) k[0], (float) k[1], (float) k[2]), new Quaternionf().rotationYXZ(
                    (float) Math.toRadians(k[4]), (float) Math.toRadians(k[3]), (float) Math.toRadians(k[5])));
        }

        Key to(Key other, double k) {
            float f = (float) k;
            return new Key(new Vector3f(at).lerp(other.at, f), new Quaternionf(turn).slerp(other.turn, f));
        }
    }

    private static final Key REST = Key.of(0.56, -0.52, -0.72, 0, 0, 0);    // where the game holds an item

    private static float headXRot, headXRotO;
    private static boolean nodded;

    private ImpactPose() {
    }

    // ---------------------------------------------------------------- curves

    private static double clamp(double x) {
        return Math.max(0, Math.min(1, x));
    }

    /** Fast, then slower and slower. */
    static double settle(double x, double power) {
        return 1 - Math.pow(1 - clamp(x), power);
    }

    /** 0 to 1 to 0: how far the body is wound up. Quick at first, then it creeps, so the last ticks are tension. */
    static double windUp(ImpactClock.Blow b) {
        double t = b.t(), end = b.s.windUp();
        if (t < 0 || end == 0) return 0;
        if (t < end) return b.s.speedRamp ? settle(t / end, 2.6) : t / end;
        return 1 - cut(b);
    }

    /** 0 to 1 while the blade cuts. With the ramp it still hangs for a moment, then it snaps. */
    static double cut(ImpactClock.Blow b) {
        if (b.landed()) return 1;
        double x = clamp((b.t() - b.s.windUp()) / (b.s.contact() - b.s.windUp()));
        return b.s.speedRamp ? Math.pow(x, 1.7) : x;
    }

    /** After the release: 1 at the far end, a little more, then back to 0. */
    static double overshoot(ImpactSettings s, double v) {
        if (v <= 0) return 0;
        double out = s.speedRamp ? settle(v / 4, 3) : clamp(v / 4), back = clamp((v - 7) / 9);
        return (out + 0.14 * Math.sin(clamp(v / 7) * Math.PI)) * (1 - back * back * (3 - 2 * back));
    }

    /** A swing that dies away, for what hangs loose. */
    private static double loose(double v, double ticks, double fade) {
        return v <= 0 ? 0 : Math.sin(v / ticks * Math.PI) * Math.exp(-v / fade);
    }

    // ---------------------------------------------------------------- the blade in the first person

    /** From RenderHandEvent. True: drawn here, cancel the event. */
    public static boolean hand(InteractionHand hand, PoseStack stack, MultiBufferSource buffers, int light, ItemStack item) {
        LocalPlayer player = Minecraft.getInstance().player;
        ImpactClock.Blow b = ImpactClock.own();
        if (b == null || hand != InteractionHand.MAIN_HAND || item.isEmpty() || b.v() > 17) return false;
        ImpactSettings s = b.s;
        double v = b.v(), cut = cut(b);
        boolean held = b.landed() && b.u() < s.pageTicks || v >= 0 && v < 1.2;       // the smear stands as long as the picture
        if (s.smear && (cut > 0.12 && v < 0 && (!b.landed() || held) || v >= 0 && v < 1.6 && s.followThrough)) {
            for (int i = s.smearCopies; i > 0; i--) {
                double lag = i * 0.125;
                Key k = v < 0 ? stroke(b, Math.max(0, cut - lag)) : after(s, Math.max(0, v - lag * 1.4));
                // copies thin out and get dark towards the tail. Every other gap is wider
                float thin = Math.max(0.2f, 1 - 0.09f * i);
                draw(player, item, stack, buffers, LightTexture.pack(Math.max(0, 9 - i), Math.max(2, 13 - 2 * i)), k, 1 + 0.10f * i, thin, i % 2 == 0 ? 0.03f : 0);
            }
        }
        Key now = v >= 0 ? after(s, v) : b.t() < s.windUp() ? REST.to(Key.of(s.handBack), b.woundUp ? windUp(b) : 0) : stroke(b, cut);
        float along = 1;
        if (s.squash) {
            if (v < 0 && !b.landed() && cut > 0) along = 1 + 0.5f * (float) Math.sin(cut * Math.PI * 0.8);      // long and thin while it is fast
            else if (v < 0 && b.landed()) along = 0.84f;                                                       // short and thick in the hit
            else if (v >= 0) along = 1 + 0.45f * (float) loose(v + 0.6, 3, 2.4);
        }
        float thick = along < 1 ? 1.2f : 1 / (float) Math.sqrt(along);
        if (s.secondary && v > 3) {                                       // the point comes after the hand and swings out
            now = new Key(now.at, new Quaternionf().rotationZ((float) Math.toRadians(15 * loose(v - 3, 2.6, 4.5))).mul(now.turn));
        }
        draw(player, item, stack, buffers, light, now, along, thick, 0);
        if (ImpactClock.page() > 0 && buffers instanceof MultiBufferSource.BufferSource batch) {
            batch.endBatch();                                             // the page wants to know what is the hand, and the
            ImpactScreen.depth(ImpactScreen.HAND);                        // game clears the depth again before the HUD
        }
        return true;
    }

    private static Key stroke(ImpactClock.Blow b, double k) {
        Key from = b.woundUp ? Key.of(b.s.handBack) : REST, mid = Key.of(b.s.handMid);
        return k < 0.45 ? from.to(mid, k / 0.45) : mid.to(Key.of(b.s.handHit), (k - 0.45) / 0.55);
    }

    private static Key after(ImpactSettings s, double v) {
        Key hit = Key.of(s.handHit), past = Key.of(s.handPast), far = Key.of(s.handFar), low = Key.of(s.handLow);
        if (!s.followThrough) return hit.to(REST, clamp(v / 4));
        if (v < 3) return hit.to(past, s.speedRamp ? settle(v / 3, 2.8) : v / 3);
        if (v < 7) return past.to(far, settle((v - 3) / 4, 2));
        double k = clamp((v - 7) / 9);
        k = k * k * (3 - 2 * k);
        return k < 0.5 ? far.to(low, k * 2) : low.to(REST, k * 2 - 1);
    }

    private static void draw(LocalPlayer player, ItemStack item, PoseStack stack, MultiBufferSource buffers, int light, Key k, float along, float thick, float back) {
        boolean left = player.getMainArm() == HumanoidArm.LEFT;           // everything mirrored
        Quaternionf turn = left ? new Quaternionf(k.turn.x, -k.turn.y, -k.turn.z, k.turn.w) : k.turn;
        stack.pushPose();
        stack.translate(left ? -k.at.x : k.at.x, k.at.y, k.at.z - back);
        stack.scale(along, thick, 1);                                    // before the turn: along the screen, the way it flies
        stack.mulPose(turn);
        Minecraft.getInstance().gameRenderer.itemInHandRenderer.renderItem(player, item,
                left ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, left, stack, buffers, light);
        stack.popPose();
    }

    // ---------------------------------------------------------------- bodies, from RenderLivingEvent

    /** Before the game draws a living thing. True: the stack is pushed, call {@link #after(LivingEntity, EntityModel, PoseStack, MultiBufferSource, float)} as well. */
    public static boolean before(LivingEntity e, EntityModel<?> model, PoseStack stack, float partial) {
        ImpactClock.Blow mine = ImpactClock.of(e), hit = ImpactClock.on(e);
        if (mine == null && hit == null) return false;
        stack.pushPose();
        if (hit != null) target(hit, e, stack);
        if (mine != null) {
            attacker(mine, e, stack, partial);
            if (e instanceof Player && model instanceof HumanoidModel<?> body && mine.woundUp && mine.v() < 0 && cut(mine) < 0.3) {
                if (e.getMainArm() == HumanoidArm.RIGHT) body.rightArmPose = HumanoidModel.ArmPose.THROW_SPEAR;      // over the shoulder. The game sets it anew every frame
                else body.leftArmPose = HumanoidModel.ArmPose.THROW_SPEAR;
            }
        }
        return true;
    }

    private static void attacker(ImpactClock.Blow b, LivingEntity e, PoseStack stack, float partial) {
        ImpactSettings s = b.s;
        double v = b.v(), wind = b.woundUp ? windUp(b) : 0, cut = cut(b);
        double over = s.followThrough ? overshoot(s, v) : 0, still = v < 0 ? cut : Math.max(0, 1 - v / 4);

        // the game's own swing, but on this clock: up to the hit, wait there, then through
        e.attackAnim = e.oAttackAnim = v < 0 ? (float) (0.17 * cut)
                : (float) Math.min(0.999, s.followThrough ? 0.17 + 0.42 * settle(v / 4, 2) + 0.41 * clamp((v - 6) / 9) : 0.17 + 0.83 * clamp(v / 4));

        double turn = s.attackerTurnBack * wind - s.attackerTurnHit * still * (1 - over) - s.attackerTurnPast * over;      // to the right
        double lean = -s.attackerLeanBack * wind + s.attackerLeanHit * still * (1 - over) + s.attackerLeanPast * over;    // forward
        double step = -s.attackerStepBack * wind + s.attackerStepHit * still + s.attackerStepPast * over;                 // forward
        if (b.landed() && v < 0 && b.u() >= s.pageTicks) step += (((int) b.u() & 1) == 0 ? 0.018 : -0.018);
        float tall = 1;
        if (s.squash) tall = (float) (1 - 0.09 * wind + 0.10 * (b.landed() ? 0 : Math.sin(cut * Math.PI)) - (b.landed() && v < 0 ? 0.1 : 0));
        if (e.getMainArm() == HumanoidArm.LEFT) turn = -turn;
        float yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
        stack.mulPose(Axis.YP.rotationDegrees(-yaw));                    // forward is +z from here
        stack.translate(0, 0, step);
        stack.mulPose(Axis.YP.rotationDegrees((float) -turn));
        stack.mulPose(Axis.XP.rotationDegrees((float) lean));
        stack.scale(1 / Mth.sqrt(tall), tall, 1 / Mth.sqrt(tall));
        stack.mulPose(Axis.YP.rotationDegrees(yaw));
    }

    /** Away from the attacker and a little the way of the blade. */
    private static Vec3 away(ImpactClock.Blow b, LivingEntity e) {
        Entity who = Minecraft.getInstance().level.getEntity(b.attacker);
        Vec3 to = who == null ? b.way : e.position().subtract(who.position()).multiply(1, 0, 1).normalize();
        return to.scale(0.8).add(b.way.multiply(0.55, 0, 0.55)).normalize();
    }

    /** How far the target leans, 1 = all the way back. */
    private static double leaning(ImpactSettings s, double v) {
        if (v <= 0) return 0;
        return v < 3 ? (s.speedRamp ? settle(v / 3, 2.6) : v / 3) : Math.cos((v - 3) / 6.5 * Math.PI) * Math.exp(-(v - 3) / 4.2);
    }

    private static void target(ImpactClock.Blow b, LivingEntity e, PoseStack stack) {
        ImpactSettings s = b.s;
        double u = b.u(), v = b.v(), bend = Math.min(1.6, s.power);
        Vec3 way = away(b, e);
        float yaw = (float) Math.toDegrees(Math.atan2(way.x, way.z));
        double lean = 0, push = 0, along = 1, tall = 1;
        if (v < 0) {
            lean = 5;                                                   // it already gives a little
            push = 0.05;
            if (!s.freeze || u >= s.pageTicks) push += ((int) u & 1) == 0 ? 0.055 : -0.035;     // it shakes in the hit
        } else if (s.followThrough) {
            lean = s.targetLean * bend * leaning(s, v) + 5 * Math.max(0, 1 - v);
            push = s.targetShift * bend * leaning(s, v);
        }
        if (s.squash) {
            if (v < 0) {                                                // flat and wide, so it shows from every side
                along = 1 - (1 - s.targetFlat) * Math.min(1, bend);
                tall = 1 - (1 - s.targetLow) * Math.min(1, bend);
            } else {
                double k = loose(v + 0.8, 2.7, 3) * bend;
                along = Math.max(0.4, 1 + s.targetLong * k);
                tall = Math.max(0.5, 1 + 0.2 * k);
            }
        }
        double side = 1 / Math.sqrt(Math.max(0.3, along * tall));
        stack.mulPose(Axis.YP.rotationDegrees(yaw));                     // the way it is thrown is +z from here
        stack.translate(0, 0, push);
        stack.mulPose(Axis.XP.rotationDegrees((float) lean));
        stack.scale((float) side, (float) tall, (float) along);
        stack.mulPose(Axis.YP.rotationDegrees(-yaw));
        if (s.secondary) {                                               // the head stays behind when the body goes and swings on when it stops
            double late = v < 0 ? 0.12 * Math.min(1, u) : leaning(s, v) - leaning(s, v - 2.2), swing = loose(v - 1, 3.1, 4.6);
            float nod = (float) (s.targetNod * bend * (late + 0.32 * swing));
            headXRot = e.getXRot();
            headXRotO = e.xRotO;
            nodded = true;
            e.setXRot(headXRot + nod);
            e.xRotO = headXRotO + nod;
        }
    }

    /** After the game drew it. Only when before returned true. */
    public static void after(LivingEntity e, EntityModel<?> model, PoseStack stack, MultiBufferSource buffers, float partial) {
        if (nodded) {
            e.setXRot(headXRot);
            e.xRotO = headXRotO;
            nodded = false;
        }
        ImpactClock.Blow b = ImpactClock.of(e);
        if (b != null && b.s.smear && model instanceof HumanoidModel<?> body && e instanceof Player) smear(b, e, body, stack, buffers, partial);
        stack.popPose();
    }

    /** Copies of the blade along the way of the arm, seen from outside. */
    private static void smear(ImpactClock.Blow b, LivingEntity e, HumanoidModel<?> body, PoseStack stack, MultiBufferSource buffers, float partial) {
        double cut = cut(b), v = b.v();
        if (cut < 0.25 || v > 1.4 || b.landed() && v < 0 && b.u() >= b.s.pageTicks || e.getMainArm() != HumanoidArm.RIGHT || e.isCrouching()) return;
        ItemStack item = e.getMainHandItem();
        if (item.isEmpty()) return;
        float yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot), x = body.rightArm.xRot, y = body.rightArm.yRot, z = body.rightArm.zRot;
        for (int i = 1; i < b.s.smearCopies; i++) {
            float k = i * (float) cut / b.s.smearCopies;
            body.rightArm.xRot = Mth.lerp(k, x, -2.7f);
            body.rightArm.yRot = Mth.lerp(k, y, 1.25f);
            body.rightArm.zRot = Mth.lerp(k, z, 0.5f);
            stack.pushPose();
            stack.mulPose(Axis.YP.rotationDegrees(180 - yaw));           // the same steps as LivingEntityRenderer and ItemInHandLayer
            stack.scale(-0.9375f, -0.9375f, 0.9375f);
            stack.translate(0, -1.501f, 0);
            body.translateToHand(HumanoidArm.RIGHT, stack);
            stack.mulPose(Axis.XP.rotationDegrees(-90));
            stack.mulPose(Axis.YP.rotationDegrees(180));
            stack.translate(1 / 16f, 0.125f, -0.625f);
            stack.scale(1 - 0.07f * i, 1, 1 + 0.05f * i);
            Minecraft.getInstance().gameRenderer.itemInHandRenderer.renderItem(e, item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, stack, buffers,
                    LightTexture.pack(Math.max(0, 9 - 2 * i), Math.max(2, 13 - 2 * i)));
            stack.popPose();
        }
        body.rightArm.xRot = x;
        body.rightArm.yRot = y;
        body.rightArm.zRot = z;
    }
}
