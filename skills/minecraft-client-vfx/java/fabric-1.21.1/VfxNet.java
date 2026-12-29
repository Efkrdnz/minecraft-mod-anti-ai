package com.example.examplemod.vfx;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Fabric 1.21.1. The common half: payload types and sending. Receiving is in VfxFabricClient. */
public final class VfxNet {
    private VfxNet() {
    }

    /** From ModInitializer.onInitialize, which runs on both sides. */
    public static void register() {
        PayloadTypeRegistry.playS2C().register(StartPayload.TYPE, StartPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StopPayload.TYPE, StopPayload.CODEC);
    }

    static void toPlayer(ServerPlayer player, VfxStart msg) {
        // A client without the mod never said it knows this channel: skip it.
        if (ServerPlayNetworking.canSend(player, StartPayload.TYPE)) ServerPlayNetworking.send(player, new StartPayload(msg));
    }

    static void toPlayer(ServerPlayer player, VfxStop msg) {
        if (ServerPlayNetworking.canSend(player, StopPayload.TYPE)) ServerPlayNetworking.send(player, new StopPayload(msg));
    }
}
