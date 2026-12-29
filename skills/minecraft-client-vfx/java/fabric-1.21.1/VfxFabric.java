package com.example.examplemod.vfx;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/** Fabric 1.21.1, "main" entrypoint. */
public final class VfxFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        VfxNet.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> ServerVfx.tick(server.overworld().getGameTime()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerVfx.clear());
        // Fires BEFORE the spawn packet (Forge and NeoForge: after it). Sending an effect from here
        // would name an entity the client does not have yet. forget() only marks; the next tick sends.
        EntityTrackingEvents.START_TRACKING.register((entity, player) -> ServerVfx.forget(player, entity));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerVfx.forget(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> ServerVfx.forget(newPlayer));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> ServerVfx.forget(player));
    }
}
