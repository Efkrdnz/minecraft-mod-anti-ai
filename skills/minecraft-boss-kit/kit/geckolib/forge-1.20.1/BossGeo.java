package com.example.examplemod.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GeckoLib models for the kit. Forge 1.20.1, GeckoLib 4. The files: geo/entity/NAME.geo.json, textures/entity/NAME.png (and NAME_2.png, NAME_glow.png as for a
 * vanilla model), animations/entity/NAME.animation.json, which may be empty.
 * What has a clip in BossSettings (Attack.clip, clipWalk ...) is played from the animations. Everything else is posed by the kit, on bones called
 * body, head, right_arm, left_arm, right_leg, left_leg. Both can be mixed.
 */
public final class BossGeo {
    private BossGeo() {
    }

    /** From registerControllers of the boss. */
    public static <T extends BossMob & GeoEntity> void controllers(T boss, AnimatableManager.ControllerRegistrar controllers) {
        int[] last = {-1};
        controllers.add(new AnimationController<>(boss, "boss", 3, state -> {
            boolean walks = state.isMoving();
            String clip = clip(boss, walks);
            if (boss.acts() != last[0]) {                               // the same attack once more starts from its beginning
                last[0] = boss.acts();
                state.getController().forceAnimationReset();
            }
            if (clip.isEmpty()) return PlayState.STOP;
            state.getController().setAnimationSpeed(speed(boss));
            boolean again = boss.state() == BossFight.FIGHT || boss.state() == BossFight.WAIT || boss.state() == BossFight.STUN;
            return state.setAndContinue(again ? RawAnimation.begin().thenLoop(clip) : RawAnimation.begin().thenPlayAndHold(clip));
        }));
    }

    private static String clip(BossMob boss, boolean walks) {
        BossSettings s = boss.settings();
        return switch (boss.state()) {
            case BossFight.WAIT -> s.clipWait;
            case BossFight.INTRO -> s.clipIntro;
            case BossFight.PHASE -> s.clipPhase;
            case BossFight.STUN -> s.clipStun;
            case BossFight.FALL -> s.clipFall;
            case BossFight.ATTACK -> boss.attack() == null ? "" : boss.attack().clip;
            default -> walks ? s.clipWalk : s.clipIdle;
        };
    }

    /** An attack clip is stretched so that its hit falls on the tick of the hit. After that it plays as it was made. */
    private static double speed(BossMob boss) {
        BossSettings.Attack a = boss.attack();
        if (a == null || a.clipHit <= 0) return 1;
        int wind = a.aim + boss.settings().warn(a) - BossPose.flight(boss.settings(), a);
        return boss.age(0) < wind ? a.clipHit * 20 / wind : 1;
    }

    /** Where is what in the model. */
    private static final class Model<T extends BossMob & GeoEntity> extends DefaultedEntityGeoModel<T> {
        Model(ResourceLocation id) {
            super(id);
        }

        @Override
        public void setCustomAnimations(T boss, long instance, AnimationState<T> state) {
            if (!clip(boss, state.isMoving()).isEmpty()) return;
            float partial = state.getPartialTick(), clock = boss.tickCount + partial;
            float yaw = Mth.wrapDegrees(Mth.rotLerp(partial, boss.yHeadRotO, boss.yHeadRot) - Mth.rotLerp(partial, boss.yBodyRotO, boss.yBodyRot));
            float[] p = BossPose.at(boss.settings(), boss.state(), boss.attack(), boss.age(partial), state.getLimbSwing(), state.getLimbSwingAmount(), clock, yaw,
                    Mth.lerp(partial, boss.xRotO, boss.getXRot()));
            CoreGeoBone leg = turn("right_leg", p, BossPose.RIGHT_LEG);
            float down = leg == null ? 0 : p[BossPose.DOWN] * leg.getPivotY();
            CoreGeoBone body = turn("body", p, BossPose.BODY), other = turn("left_leg", p, BossPose.LEFT_LEG);
            turn("head", p, BossPose.HEAD);
            turn("right_arm", p, BossPose.RIGHT_ARM);
            turn("left_arm", p, BossPose.LEFT_ARM);
            if (body != null) body.setPosY(-down);
            if (leg != null) leg.setPosY(-down);
            if (other != null) other.setPosY(-down);
        }

        /** GeckoLib counts x and y the other way round than a vanilla model. */
        private CoreGeoBone turn(String name, float[] p, int at) {
            CoreGeoBone bone = getAnimationProcessor().getBone(name);
            if (bone == null) return null;
            bone.setRotX(bone.getInitialSnapshot().getRotX() - (float) Math.toRadians(p[at]));
            bone.setRotY(bone.getInitialSnapshot().getRotY() - (float) Math.toRadians(p[at + 1]));
            bone.setRotZ(bone.getInitialSnapshot().getRotZ() + (float) Math.toRadians(p[at + 2]));
            return bone;
        }
    }

    /** Register it in BossesClient. */
    public static class Renderer<T extends BossMob & GeoEntity> extends GeoEntityRenderer<T> {
        public Renderer(EntityRendererProvider.Context context, String name, float shadow) {
            super(context, new Model<>(BossVersion.id("examplemod:" + name)));
            shadowRadius = shadow;
            addRenderLayer(new GeoRenderLayer<>(this) {
                @Override
                public void render(PoseStack pose, T boss, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial, int light, int overlay) {
                    ResourceLocation glow = BossRenderer.find(boss.settings().name + "_glow", boss.state() == BossFight.WAIT ? 0 : boss.phase());
                    if (glow.getPath().endsWith("nothing.png")) return;
                    RenderType eyes = RenderType.eyes(glow);
                    getRenderer().reRender(model, pose, buffers, boss, eyes, buffers.getBuffer(eyes), partial, light, overlay, 1, 1, 1, 1);
                }
            });
        }

        @Override
        public ResourceLocation getTextureLocation(T boss) {
            return BossRenderer.find(boss.settings().name, boss.phase());
        }

        @Override
        protected void applyRotations(T boss, PoseStack pose, float clock, float yaw, float partial) {
            super.applyRotations(boss, pose, clock, yaw, partial);
            if (boss.state() != BossFight.FALL || !boss.settings().clipFall.isEmpty()) return;
            float tip = BossPose.at(boss.settings(), boss.state(), null, boss.age(partial), 0, 0, clock, 0, 0)[BossPose.TIP];
            pose.translate(0, 0.375 * Math.sin(Math.toRadians(tip)), 0);
            pose.mulPose(Axis.XP.rotationDegrees(-tip));
        }
    }
}
