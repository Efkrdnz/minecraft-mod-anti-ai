package com.example.examplemod.boss;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Forge 1.20.1, client only. BossLoader.init calls it. */
final class BossLoaderClient {
    private BossLoaderClient() {
    }

    static void init(IEventBus modBus) {
        BossesClient.init(modBus);
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) manager -> BossClient.forget()));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) return;
            BossClient.tick();
            BossBar.tick();
        });
        // The event's PoseStack holds the camera's turn already: do not multiply it in once more
        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
            BossClient.render(e.getPoseStack(), Minecraft.getInstance().renderBuffers().bufferSource(), e.getCamera().getPosition(), e.getPartialTick());
        });
        MinecraftForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] add = BossClient.camera((float) e.getPartialTick());
            e.setYaw(e.getYaw() + add[0]);
            e.setPitch(e.getPitch() + add[1]);
            e.setRoll(e.getRoll() + add[2]);
        });
        MinecraftForge.EVENT_BUS.addListener((CustomizeGuiOverlayEvent.BossEventProgress e) -> {
            var bar = e.getBossEvent();
            if (!BossBar.draw(e.getGuiGraphics(), bar.getId(), bar.getName(), bar.getProgress(), e.getX(), e.getY())) return;
            e.setCanceled(true);
            e.setIncrement(e.getIncrement() + 6);
        });
    }
}
