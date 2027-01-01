package com.example.examplemod.editor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1, both sides. One line in the constructor of the mod class: EditorLoader.init(modBus); */
public final class EditorLoader {
    static final String MOD_ID = "examplemod";
    private static final String PROTOCOL = "1";
    private static SimpleChannel channel;

    private EditorLoader() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(EditorStore::start));
        if (EditorSetup.SLASH) {
            channel = NetworkRegistry.newSimpleChannel(new ResourceLocation(MOD_ID, "drawn_slash"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
            // DistExecutor keeps the client classes from being loaded on a dedicated server
            channel.messageBuilder(SlashPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT).encoder(SlashPacket::write).decoder(SlashPacket::read)
                    .consumerMainThread((packet, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SlashView.received(packet))).add();
            channel.messageBuilder(SlashAsk.class, 1, NetworkDirection.PLAY_TO_SERVER).encoder(SlashAsk::write).decoder(SlashAsk::read)
                    .consumerMainThread((ask, context) -> {
                        if (context.get().getSender() != null) DrawnSlash.asked(context.get().getSender(), ask);
                    }).add();
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
                if (e.phase == TickEvent.Phase.END) DrawnSlash.tick();
            });
            MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> DrawnSlash.clear());
            MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (AttackEntityEvent e) -> {
                // 1.20.1 has no event for the sweep. Vanilla sweeps only when the player has hardly walked in this tick, and works that number
                // out anew at the start of the next one. So for this one hit it looks like a run.
                Player player = e.getEntity();
                if (DrawnSlash.replacesSweep(player)) player.walkDistO = player.walkDist - 100;
            });
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EditorLoaderClient.init(modBus));
    }

    /** To everybody who sees this entity, and to the player themselves. */
    static void send(Entity near, SlashPacket packet) {
        channel.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> near), packet);
    }

    static void ask(SlashAsk ask) {
        channel.sendToServer(ask);
    }

    static Path gameFolder() {
        return FMLPaths.GAMEDIR.get();
    }

    static Path configFolder() {
        return FMLPaths.CONFIGDIR.get();
    }

    /** Names of all classes in this mod's own file. */
    static List<String> classes() {
        List<String> out = new ArrayList<>();
        ModList.get().getModFileById(MOD_ID).getFile().getScanResult().getClasses().forEach(c -> out.add(c.clazz().getClassName()));
        return out;
    }
}
