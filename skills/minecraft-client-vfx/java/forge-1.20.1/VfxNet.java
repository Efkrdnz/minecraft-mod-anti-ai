package com.example.examplemod.vfx;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1. Call {@link #register} once from the mod constructor, on both sides. */
public final class VfxNet {
    private static final String PROTOCOL = "1";     // raise it whenever a packet or VfxKind changes

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            VfxIds.id("vfx"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private VfxNet() {
    }

    public static void register() {
        // consumerMainThread queues the work on the client thread and marks the packet handled.
        // DistExecutor keeps VfxManager, a client class, from being loaded on a dedicated server.
        CHANNEL.messageBuilder(VfxStart.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(VfxStart::write)
                .decoder(VfxStart::read)
                .consumerMainThread((msg, ctx) ->
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> VfxManager.start(msg)))
                .add();
        CHANNEL.messageBuilder(VfxStop.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(VfxStop::write)
                .decoder(VfxStop::read)
                .consumerMainThread((msg, ctx) ->
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> VfxManager.stop(msg)))
                .add();
    }

    static void toPlayer(ServerPlayer player, VfxStart msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    static void toPlayer(ServerPlayer player, VfxStop msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }
}
