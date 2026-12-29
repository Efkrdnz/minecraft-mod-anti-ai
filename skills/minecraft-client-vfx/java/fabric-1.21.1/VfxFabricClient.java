package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;

/** Fabric 1.21.1 with Mojang names, "client" entrypoint, in the client source set. */
public final class VfxFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(StartPayload.TYPE, (payload, ctx) -> VfxManager.start(payload.msg()));
        ClientPlayNetworking.registerGlobalReceiver(StopPayload.TYPE, (payload, ctx) -> VfxManager.stop(payload.msg()));

        ClientTickEvents.END_CLIENT_TICK.register(mc ->
                VfxManager.tick(!mc.isPaused() && (mc.level == null || mc.level.tickRateManager().runsNormally())));

        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> draw(ctx, false));
        // LAST, not AFTER_TRANSLUCENT: its own documentation says the camera transform is still set here.
        WorldRenderEvents.LAST.register(ctx -> draw(ctx, true));
    }

    private static void draw(WorldRenderContext ctx, boolean late) {
        PoseStack pose = ctx.matrixStack();
        VfxManager.render(late, pose != null ? pose : new PoseStack(),
                Minecraft.getInstance().renderBuffers().bufferSource(), ctx.camera(), ctx.frustum(),
                ctx.tickCounter().getGameTimeDeltaPartialTick(false));
    }
}
