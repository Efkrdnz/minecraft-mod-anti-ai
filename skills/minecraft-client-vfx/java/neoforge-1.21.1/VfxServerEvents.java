package com.example.examplemod.vfx;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** NeoForge 1.21.1. Game bus, both sides (an integrated server needs it too). */
@EventBusSubscriber(modid = VfxIds.MOD_ID)
public final class VfxServerEvents {
    private VfxServerEvents() {
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        ServerVfx.tick(event.getServer().overworld().getGameTime());
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerVfx.forget(player, event.getTarget());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerVfx.forget(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerVfx.forget(player);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerVfx.forget(player);
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        ServerVfx.clear();
    }
}
