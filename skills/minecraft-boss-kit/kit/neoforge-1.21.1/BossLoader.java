package com.example.examplemod.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** NeoForge 1.21.1, both sides. One line in the constructor of the mod class: BossLoader.init(modBus); */
public final class BossLoader {
    private static final String MOD_ID = "examplemod";

    private record Payload(BossPacket packet) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "boss"));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = CustomPacketPayload.codec(
                (payload, buf) -> payload.packet().write(buf), buf -> new Payload(BossPacket.read(buf)));

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    private BossLoader() {
    }

    public static void init(IEventBus modBus) {
        Bosses.init(modBus);
        // Handlers run on the client's own thread. Keep it a lambda: a method reference could load a client class on a server.
        modBus.addListener((RegisterPayloadHandlersEvent e) ->
                e.registrar("1").playToClient(Payload.TYPE, Payload.CODEC, (payload, context) -> BossClient.received(payload.packet())));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> BossCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> {
            if (e.getLevel() instanceof ServerLevel level) BossArena.store(level).tick(level);
        });
        // the blocks of an arena are only lent: they cannot be mined, blown up or pushed away
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (e.getLevel() instanceof ServerLevel level && BossArena.store(level).owns(e.getPos())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ExplosionEvent.Detonate e) -> {
            if (e.getLevel() instanceof ServerLevel level) e.getAffectedBlocks().removeIf(BossArena.store(level)::owns);
        });
        NeoForge.EVENT_BUS.addListener((PistonEvent.Pre e) -> {
            if (!(e.getLevel() instanceof ServerLevel level) || BossArena.store(level).arenas.isEmpty()) return;
            var pushed = e.getStructureHelper();
            if (pushed == null || !pushed.resolve()) return;
            for (BlockPos pos : pushed.getToPush()) if (BossArena.store(level).owns(pos)) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((LivingDropsEvent e) -> {
            if (e.getEntity().getTags().contains(BossFight.ADD_TAG)) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((LivingExperienceDropEvent e) -> {
            if (e.getEntity().getTags().contains(BossFight.ADD_TAG)) e.setCanceled(true);
        });
        if (FMLEnvironment.dist == Dist.CLIENT) BossLoaderClient.init(modBus);
    }

    /** To everybody who sees this entity. */
    static void send(Entity near, BossPacket packet) {
        PacketDistributor.sendToPlayersTrackingEntity(near, new Payload(packet));
    }

    static void sendTo(ServerPlayer player, BossPacket packet) {
        PacketDistributor.sendToPlayer(player, new Payload(packet));
    }
}
