package com.example.examplemod.impact;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** NeoForge 1.21.1, both sides. One line in the constructor of the mod class: ImpactLoader.init(modBus); */
public final class ImpactLoader {
    private static final String MOD_ID = "examplemod";

    private record Payload(ImpactPacket packet) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "impact"));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = CustomPacketPayload.codec(
                (payload, buf) -> payload.packet().write(buf), buf -> new Payload(ImpactPacket.read(buf)));

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    private ImpactLoader() {
    }

    public static void init(IEventBus modBus) {
        // Handlers run on the client's own thread. Keep it a lambda: a method reference could load a client class on a server.
        modBus.addListener((RegisterPayloadHandlersEvent e) ->
                e.registrar("1").playToClient(Payload.TYPE, Payload.CODEC, (payload, context) -> ImpactClock.received(payload.packet())));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> ImpactFrame.startTick());
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> ImpactFrame.endTick());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> ImpactFrame.clear());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ImpactFrame.command(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (CriticalHitEvent e) -> {
            if (e.isCriticalHit() && e.getTarget() instanceof LivingEntity target) ImpactFrame.onCrit(e.getEntity(), target);
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> {
            if (e.getNewDamage() > 0) ImpactFrame.onDamage(e.getEntity(), e.getSource(), e.getEntity().isDeadOrDying());
        });
        if (FMLEnvironment.dist == Dist.CLIENT) ImpactLoaderClient.init(modBus);
    }

    /** To everybody who sees this entity, and to the player themselves. */
    static void send(Entity near, ImpactPacket packet) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(near, new Payload(packet));
    }
}
