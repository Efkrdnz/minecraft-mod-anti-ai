package com.example.examplemod.impact;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1, both sides. One line in the constructor of the mod class: ImpactLoader.init(modBus); */
public final class ImpactLoader {
    private static final String MOD_ID = "examplemod", PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "impact"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ImpactLoader() {
    }

    public static void init(IEventBus modBus) {
        // DistExecutor keeps the client classes from being loaded on a dedicated server
        CHANNEL.messageBuilder(ImpactPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ImpactPacket::write)
                .decoder(ImpactPacket::read)
                .consumerMainThread((packet, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ImpactClock.received(packet)))
                .add();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.START) ImpactFrame.startTick();
            else ImpactFrame.endTick();
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> ImpactFrame.clear());
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ImpactFrame.command(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (CriticalHitEvent e) -> {
            boolean crit = e.getResult() == Event.Result.ALLOW || e.getResult() == Event.Result.DEFAULT && e.isVanillaCritical();
            if (crit && e.getTarget() instanceof LivingEntity target) ImpactFrame.onCrit(e.getEntity(), target);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingDamageEvent e) -> {
            if (e.getAmount() > 0) ImpactFrame.onDamage(e.getEntity(), e.getSource(), e.getAmount() >= e.getEntity().getHealth());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ImpactLoaderClient.init(modBus));
    }

    /** To everybody who sees this entity, and to the player themselves. */
    static void send(Entity near, ImpactPacket packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> near), packet);
    }
}
