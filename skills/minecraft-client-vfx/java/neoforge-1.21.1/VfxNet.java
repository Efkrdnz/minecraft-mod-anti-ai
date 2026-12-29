package com.example.examplemod.vfx;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** NeoForge 1.21.1. Mod bus, both sides: the server must know the payload types too. */
@EventBusSubscriber(modid = VfxIds.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class VfxNet {
    private VfxNet() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");      // raise it whenever a packet or VfxKind changes
        // Handlers run on the client thread by default. Keep them lambdas: VfxManager is a client
        // class, and a method reference to it here could be resolved on a dedicated server.
        registrar.playToClient(StartPayload.TYPE, StartPayload.CODEC, (payload, ctx) -> VfxManager.start(payload.msg()));
        registrar.playToClient(StopPayload.TYPE, StopPayload.CODEC, (payload, ctx) -> VfxManager.stop(payload.msg()));
    }

    static void toPlayer(ServerPlayer player, VfxStart msg) {
        PacketDistributor.sendToPlayer(player, new StartPayload(msg));
    }

    static void toPlayer(ServerPlayer player, VfxStop msg) {
        PacketDistributor.sendToPlayer(player, new StopPayload(msg));
    }
}
