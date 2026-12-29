package com.example.examplemod.vfx;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * NeoForge 1.21.1. At these two stages the camera rotation is already in RenderSystem's
 * model-view matrix. Do not multiply getModelViewMatrix() in: the effect would turn twice.
 */
@EventBusSubscriber(modid = VfxIds.MOD_ID, value = Dist.CLIENT)
public final class VfxClientEvents {
    private VfxClientEvents() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        VfxManager.tick(!mc.isPaused() && (mc.level == null || mc.level.tickRateManager().runsNormally()));
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        boolean late;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) late = false;
        else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) late = true;
        else return;
        VfxManager.render(late, event.getPoseStack(), Minecraft.getInstance().renderBuffers().bufferSource(),
                event.getCamera(), event.getFrustum(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }
}
