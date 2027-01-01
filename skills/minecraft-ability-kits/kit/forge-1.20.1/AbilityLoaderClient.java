package com.example.examplemod.ability;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Matrix4f;

/** Forge 1.20.1, client only. AbilityLoader.init calls it. */
final class AbilityLoaderClient {
    private static final String MOD_ID = "examplemod";
    private static final Matrix4f VIEW = new Matrix4f();
    private static boolean pushed;

    private AbilityLoaderClient() {
    }

    static void init(IEventBus modBus) {
        AbilityKitsClient.load();
        modBus.addListener(AbilityLoaderClient::shaders);
        modBus.addListener((RegisterKeyMappingsEvent e) -> AbilityKeys.all().forEach(e::register));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent e) -> {
            if (e.phase == TickEvent.Phase.START) AbilityClock.frame(e.renderTickTime);
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) AbilityClock.tick(true);
        });
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, AbilityLoaderClient::copies);
        MinecraftForge.EVENT_BUS.addListener(AbilityLoaderClient::level);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, (RenderGuiEvent.Pre e) -> AbilityScreen.render());
        MinecraftForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] add = AbilityClock.camera(e.getYaw(), e.getPitch());
            e.setYaw(e.getYaw() + add[0]);
            e.setPitch(e.getPitch() + add[1]);
            e.setRoll(e.getRoll() + add[2]);
        });
        MinecraftForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov e) -> {
            if (e.usedConfiguredFov()) e.setFOV(e.getFOV() * AbilityClock.fov());      // or the hand jumps too
        });
        MinecraftForge.EVENT_BUS.addListener((MovementInputUpdateEvent e) -> {
            float walk = AbilityClock.walk();
            e.getInput().forwardImpulse *= walk;
            e.getInput().leftImpulse *= walk;
            if (walk < 0.5f) e.getInput().jumping = false;
        });
        MinecraftForge.EVENT_BUS.addListener((RenderHandEvent e) -> {
            if (AbilityPose.hand(e.getHand(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), e.getItemStack())) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> before(e));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, RenderLivingEvent.Post.class, e -> after(e));
    }

    private static void shaders(RegisterShadersEvent e) {
        for (String name : AbilityDraw.programs()) {
            try {
                boolean screen = name.equals(AbilityScreen.PAGES) || name.equals(AbilityScreen.BLOW);
                e.registerShader(new ShaderInstance(e.getResourceProvider(), new ResourceLocation(MOD_ID, name), screen ? DefaultVertexFormat.POSITION : DefaultVertexFormat.POSITION_TEX_COLOR),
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
            VIEW.set(e.getPoseStack().last().pose());        // at AFTER_LEVEL Forge 1.20.1 passes another pose stack
            AbilityDraw.render(e.getPoseStack(), e.getCamera(), e.getPartialTick());
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            AbilityScreen.matrices(VIEW, e.getProjectionMatrix(), e.getCamera());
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
