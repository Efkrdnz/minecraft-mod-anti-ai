package com.example.examplemod.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1, both sides. One line in the constructor of the mod class: BossLoader.init(modBus); */
public final class BossLoader {
    private static final String MOD_ID = "examplemod", PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "boss"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private BossLoader() {
    }

    public static void init(IEventBus modBus) {
        Bosses.init(modBus);
        // DistExecutor keeps the client classes from being loaded on a dedicated server
        CHANNEL.messageBuilder(BossPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BossPacket::write)
                .decoder(BossPacket::read)
                .consumerMainThread((packet, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BossClient.received(packet)))
                .add();
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> BossCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel level) BossArena.store(level).tick(level);
        });
        // the blocks of an arena are only lent: they cannot be mined, blown up or pushed away
        MinecraftForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (e.getLevel() instanceof ServerLevel level && BossArena.store(level).owns(e.getPos())) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((ExplosionEvent.Detonate e) -> {
            if (e.getLevel() instanceof ServerLevel level) e.getAffectedBlocks().removeIf(BossArena.store(level)::owns);
        });
        MinecraftForge.EVENT_BUS.addListener((PistonEvent.Pre e) -> {
            if (!(e.getLevel() instanceof ServerLevel level) || BossArena.store(level).arenas.isEmpty()) return;
            var pushed = e.getStructureHelper();
            if (pushed == null || !pushed.resolve()) return;
            for (BlockPos pos : pushed.getToPush()) if (BossArena.store(level).owns(pos)) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingDropsEvent e) -> {
            if (e.getEntity().getTags().contains(BossFight.ADD_TAG)) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingExperienceDropEvent e) -> {
            if (e.getEntity().getTags().contains(BossFight.ADD_TAG)) e.setCanceled(true);
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BossLoaderClient.init(modBus));
    }

    /** To everybody who sees this entity. */
    static void send(Entity near, BossPacket packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> near), packet);
    }

    static void sendTo(ServerPlayer player, BossPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
