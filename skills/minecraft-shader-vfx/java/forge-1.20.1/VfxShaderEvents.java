package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.Map;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Matrix4f;

/** Forge 1.20.1. Call init(modBus) on the client only. World effects are drawn by VfxClientEvents. */
public final class VfxShaderEvents {
    private static final Matrix4f VIEW = new Matrix4f();

    private VfxShaderEvents() {
    }

    public static void init(IEventBus modBus) {
        VfxShaderSetup.addBatches();
        modBus.addListener(VfxShaderEvents::register);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) ScreenFx.tick();
        });
        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            // At AFTER_LEVEL, and only there, Forge 1.20.1 passes the projection's pose stack instead
            // of the camera's. Remember the camera pose from the stage before.
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
                VIEW.set(e.getPoseStack().last().pose());
            } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
                ScreenFx.renderWorld(VIEW, e.getProjectionMatrix(), e.getCamera());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((RenderGuiEvent.Pre e) -> ScreenFx.renderScreen());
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
