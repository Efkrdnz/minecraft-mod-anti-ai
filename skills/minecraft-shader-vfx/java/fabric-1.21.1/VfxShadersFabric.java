package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/**
 * Fabric 1.21.1 with Mojang mappings. Call init() from VfxFabricClient. World effects are drawn there;
 * ScreenFx.renderScreen() is called by GameRendererMixin.
 */
public final class VfxShadersFabric {
    private VfxShadersFabric() {
    }

    public static void init() {
        VfxShaderSetup.addBatches();
        CoreShaderRegistrationCallback.EVENT.register(context -> {
            for (Map.Entry<String, VertexFormat> entry : VfxShaders.ALL.entrySet()) {
                String name = entry.getKey();
                try {
                    context.register(VfxIds.id(name), entry.getValue(), shader -> VfxShaders.loaded(name, shader));
                } catch (IOException | RuntimeException ex) {
                    VfxShaders.failed(name, ex);          // one bad file must not close the game
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> ScreenFx.tick());
        // END, not LAST: at LAST a shader pack has not written its final picture yet.
        WorldRenderEvents.END.register(ctx ->
                ScreenFx.renderWorld(ctx.positionMatrix(), ctx.projectionMatrix(), ctx.camera()));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ScreenFx.close());
    }
}
