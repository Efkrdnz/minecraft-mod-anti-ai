package com.example.examplemod.impact;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge 1.21.1, client only. ImpactLoader.init calls it. */
final class ImpactLoaderClient {
    private static final String MOD_ID = "examplemod";
    private static boolean pushed;

    private ImpactLoaderClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(ImpactLoaderClient::shaders);
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> ImpactClock.frame(e.getPartialTick().getGameTimeDeltaPartialTick(false)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ImpactClock.tick());
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ImpactLoaderClient::level);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, (RenderGuiEvent.Pre e) -> ImpactScreen.render());
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] add = ImpactClock.camera(e.getYaw(), e.getPitch());
            e.setYaw(e.getYaw() + add[0]);
            e.setPitch(e.getPitch() + add[1]);
            e.setRoll(e.getRoll() + add[2]);
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov e) -> {
            if (e.usedConfiguredFov()) e.setFOV(e.getFOV() * ImpactClock.fov());      // or the hand jumps too
        });
        NeoForge.EVENT_BUS.addListener((MovementInputUpdateEvent e) -> {
            float walk = ImpactClock.walk();
            e.getInput().forwardImpulse *= walk;
            e.getInput().leftImpulse *= walk;
            if (walk == 0) e.getInput().jumping = false;
        });
        NeoForge.EVENT_BUS.addListener((RenderHandEvent e) -> {
            if (ImpactPose.hand(e.getHand(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), e.getItemStack())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> before(e));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, RenderLivingEvent.Post.class, e -> after(e));
    }

    private static void shaders(RegisterShadersEvent e) {
        for (String name : new String[]{ImpactScreen.PAGES, ImpactScreen.BLOW}) {
            try {
                e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(MOD_ID, name), DefaultVertexFormat.POSITION),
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
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            ImpactScreen.stage(ImpactScreen.LEVEL);
            ImpactScreen.matrices(e.getModelViewMatrix(), e.getProjectionMatrix(), e.getCamera());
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
