package com.example.examplemod.impact;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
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

/** Forge 1.20.1, client only. ImpactLoader.init calls it. */
final class ImpactLoaderClient {
    private static final String MOD_ID = "examplemod";
    private static final Matrix4f VIEW = new Matrix4f();
    private static boolean pushed;

    private ImpactLoaderClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(ImpactLoaderClient::shaders);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent e) -> {
            if (e.phase == TickEvent.Phase.START) ImpactClock.frame(e.renderTickTime);
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) ImpactClock.tick();
        });
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ImpactLoaderClient::level);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, (RenderGuiEvent.Pre e) -> ImpactScreen.render());
        MinecraftForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] add = ImpactClock.camera(e.getYaw(), e.getPitch());
            e.setYaw(e.getYaw() + add[0]);
            e.setPitch(e.getPitch() + add[1]);
            e.setRoll(e.getRoll() + add[2]);
        });
        MinecraftForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov e) -> {
            if (e.usedConfiguredFov()) e.setFOV(e.getFOV() * ImpactClock.fov());      // or the hand jumps too
        });
        MinecraftForge.EVENT_BUS.addListener((MovementInputUpdateEvent e) -> {
            float walk = ImpactClock.walk();
            e.getInput().forwardImpulse *= walk;
            e.getInput().leftImpulse *= walk;
            if (walk == 0) e.getInput().jumping = false;
        });
        MinecraftForge.EVENT_BUS.addListener((RenderHandEvent e) -> {
            if (ImpactPose.hand(e.getHand(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), e.getItemStack())) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> before(e));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, RenderLivingEvent.Post.class, e -> after(e));
    }

    private static void shaders(RegisterShadersEvent e) {
        for (String name : new String[]{ImpactScreen.PAGES, ImpactScreen.BLOW}) {
            try {
                e.registerShader(new ShaderInstance(e.getResourceProvider(), new ResourceLocation(MOD_ID, name), DefaultVertexFormat.POSITION),
                        shader -> ImpactScreen.loaded(name, shader));
            } catch (IOException | RuntimeException ex) {
                ImpactScreen.failed(name, ex);
            }
        }
    }

    /** First listener, so that the depth is copied before other effects are drawn at the same stage. */
    private static void level(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            ImpactScreen.stage(ImpactScreen.WORLD);
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            ImpactScreen.stage(ImpactScreen.BODY);
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            VIEW.set(e.getPoseStack().last().pose());        // at AFTER_LEVEL Forge 1.20.1 passes another pose stack
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            ImpactScreen.stage(ImpactScreen.LEVEL);
            ImpactScreen.matrices(VIEW, e.getProjectionMatrix(), e.getCamera());
        }
    }

    private static void before(RenderLivingEvent.Pre<?, ?> e) {
        pushed = ImpactPose.before(e.getEntity(), e.getRenderer().getModel(), e.getPoseStack(), e.getPartialTick());
    }

    private static void after(RenderLivingEvent.Post<?, ?> e) {
        if (pushed) ImpactPose.after(e.getEntity(), e.getRenderer().getModel(), e.getPoseStack(), e.getMultiBufferSource(), e.getPartialTick());
        pushed = false;
    }
}
