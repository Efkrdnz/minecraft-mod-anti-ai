package com.example.examplemod.ability;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge 1.21.1, client only. AbilityLoader.init calls it. */
final class AbilityLoaderClient {
    private static final String MOD_ID = "examplemod";
    private static boolean pushed;

    private AbilityLoaderClient() {
    }

    static void init(IEventBus modBus) {
        AbilityKitsClient.load();
        modBus.addListener(AbilityLoaderClient::shaders);
        modBus.addListener((RegisterKeyMappingsEvent e) -> AbilityKeys.all().forEach(e::register));
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> AbilityClock.frame(e.getPartialTick().getGameTimeDeltaPartialTick(false)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            var level = Minecraft.getInstance().level;
            AbilityClock.tick(level == null || level.tickRateManager().runsNormally());
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, AbilityLoaderClient::copies);
        NeoForge.EVENT_BUS.addListener(AbilityLoaderClient::level);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, (RenderGuiEvent.Pre e) -> AbilityScreen.render());
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] add = AbilityClock.camera(e.getYaw(), e.getPitch());
            e.setYaw(e.getYaw() + add[0]);
            e.setPitch(e.getPitch() + add[1]);
            e.setRoll(e.getRoll() + add[2]);
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov e) -> {
            if (e.usedConfiguredFov()) e.setFOV(e.getFOV() * AbilityClock.fov());      // or the hand jumps too
        });
        NeoForge.EVENT_BUS.addListener((MovementInputUpdateEvent e) -> {
            float walk = AbilityClock.walk();
            e.getInput().forwardImpulse *= walk;
            e.getInput().leftImpulse *= walk;
            if (walk < 0.5f) e.getInput().jumping = false;
        });
        NeoForge.EVENT_BUS.addListener((RenderHandEvent e) -> {
            if (AbilityPose.hand(e.getHand(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), e.getItemStack())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> before(e));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, RenderLivingEvent.Post.class, e -> after(e));
    }

    private static void shaders(RegisterShadersEvent e) {
        for (String name : AbilityDraw.programs()) {
            try {
                boolean screen = name.equals(AbilityScreen.PAGES) || name.equals(AbilityScreen.BLOW);
                e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(MOD_ID, name), screen ? DefaultVertexFormat.POSITION : DefaultVertexFormat.POSITION_TEX_COLOR),
                        shader -> AbilityDraw.loaded(name, shader));
            } catch (IOException | RuntimeException ex) {
                AbilityDraw.failed(name, ex);
            }
        }
    }

    /** First listener, so that the depth is copied before other effects are drawn at the same stage. */
    private static void copies(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) AbilityScreen.stage(AbilityScreen.WORLD);
        else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) AbilityScreen.stage(AbilityScreen.BODY);
        else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) AbilityScreen.stage(AbilityScreen.LEVEL);
    }

    private static void level(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            AbilityDraw.render(e.getPoseStack(), e.getCamera(), e.getPartialTick().getGameTimeDeltaPartialTick(false));
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            AbilityScreen.matrices(e.getModelViewMatrix(), e.getProjectionMatrix(), e.getCamera());
        }
    }

    private static void before(RenderLivingEvent.Pre<?, ?> e) {
        pushed = AbilityPose.before(e.getEntity(), e.getRenderer().getModel(), e.getPoseStack(), e.getPartialTick());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void after(RenderLivingEvent.Post<?, ?> e) {
        AbilityPose.after(e.getEntity(), (LivingEntityRenderer) e.getRenderer(), e.getPartialTick());
        if (pushed) e.getPoseStack().popPose();
        pushed = false;
    }
}
