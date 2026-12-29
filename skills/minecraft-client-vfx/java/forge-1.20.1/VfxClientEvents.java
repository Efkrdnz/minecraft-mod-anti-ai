package com.example.examplemod.vfx;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge 1.20.1. The event's PoseStack already holds the camera rotation. Add none. */
@Mod.EventBusSubscriber(modid = VfxIds.MOD_ID, value = Dist.CLIENT)
public final class VfxClientEvents {
    private VfxClientEvents() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) VfxManager.tick(!Minecraft.getInstance().isPaused());
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        boolean late;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) late = false;
        else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) late = true;
        else return;
        VfxManager.render(late, event.getPoseStack(), Minecraft.getInstance().renderBuffers().bufferSource(),
                event.getCamera(), event.getFrustum(), event.getPartialTick());
    }
}
