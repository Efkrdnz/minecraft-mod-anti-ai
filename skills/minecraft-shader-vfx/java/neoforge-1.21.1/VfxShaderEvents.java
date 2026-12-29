package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.Map;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge 1.21.1. Call init(modBus) from the client-only mod class. World effects are drawn by VfxClientEvents. */
public final class VfxShaderEvents {
    private VfxShaderEvents() {
    }

    public static void init(IEventBus modBus) {
        VfxShaderSetup.addBatches();
        modBus.addListener(VfxShaderEvents::register);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ScreenFx.tick());
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            // The pose stack is empty at this stage. The camera rotation is in the model-view matrix.
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
                ScreenFx.renderWorld(e.getModelViewMatrix(), e.getProjectionMatrix(), e.getCamera());
            }
        });
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Pre e) -> ScreenFx.renderScreen());
    }

    private static void register(RegisterShadersEvent e) {
        for (Map.Entry<String, VertexFormat> entry : VfxShaders.ALL.entrySet()) {
            String name = entry.getKey();
            try {
                e.registerShader(new ShaderInstance(e.getResourceProvider(), VfxIds.id(name), entry.getValue()),
                        shader -> VfxShaders.loaded(name, shader));     // keep the instance the callback hands you
            } catch (IOException | RuntimeException ex) {
                VfxShaders.failed(name, ex);              // one bad file must not close the game
            }
        }
    }
}
