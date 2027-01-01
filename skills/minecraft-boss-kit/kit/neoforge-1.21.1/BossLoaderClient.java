package com.example.examplemod.boss;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.Minecraft;

/** NeoForge 1.21.1, client only. BossLoader.init calls it. */
final class BossLoaderClient {
    private BossLoaderClient() {
    }

    static void init(IEventBus modBus) {
        BossesClient.init(modBus);
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) manager -> BossClient.forget()));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            BossClient.tick();
            BossBar.tick();
        });
        // At this stage the camera's turn is in the game's own matrix already: do not multiply it in once more
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
            BossClient.render(e.getPoseStack(), Minecraft.getInstance().renderBuffers().bufferSource(), e.getCamera().getPosition(),
                    e.getPartialTick().getGameTimeDeltaPartialTick(false));
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] add = BossClient.camera((float) e.getPartialTick());
            e.setYaw(e.getYaw() + add[0]);
            e.setPitch(e.getPitch() + add[1]);
            e.setRoll(e.getRoll() + add[2]);
        });
        NeoForge.EVENT_BUS.addListener((CustomizeGuiOverlayEvent.BossEventProgress e) -> {
            var bar = e.getBossEvent();
            if (!BossBar.draw(e.getGuiGraphics(), bar.getId(), bar.getName(), bar.getProgress(), e.getX(), e.getY())) return;
            e.setCanceled(true);
            e.setIncrement(e.getIncrement() + 6);
        });
    }
}
