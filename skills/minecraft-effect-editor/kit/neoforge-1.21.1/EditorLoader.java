package com.example.examplemod.editor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** NeoForge 1.21.1, both sides. One line in the constructor of the mod class: EditorLoader.init(modBus); */
public final class EditorLoader {
    static final String MOD_ID = "examplemod";

    private record Slash(SlashPacket packet) implements CustomPacketPayload {
        static final Type<Slash> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "drawn_slash"));
        static final StreamCodec<RegistryFriendlyByteBuf, Slash> CODEC = CustomPacketPayload.codec((p, buf) -> p.packet().write(buf), buf -> new Slash(SlashPacket.read(buf)));

        @Override
        public Type<Slash> type() {
            return TYPE;
        }
    }

    private record Ask(SlashAsk ask) implements CustomPacketPayload {
        static final Type<Ask> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "ask_slash"));
        static final StreamCodec<RegistryFriendlyByteBuf, Ask> CODEC = CustomPacketPayload.codec((p, buf) -> p.ask().write(buf), buf -> new Ask(SlashAsk.read(buf)));

        @Override
        public Type<Ask> type() {
            return TYPE;
        }
    }

    private EditorLoader() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(EditorStore::start));
        if (EditorSetup.SLASH) {
            // Handlers run on the game's own thread. Keep the first one a lambda: a method reference could load a client class on a server.
            modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1")
                    .playToClient(Slash.TYPE, Slash.CODEC, (p, context) -> SlashView.received(p.packet()))
                    .playToServer(Ask.TYPE, Ask.CODEC, (p, context) -> DrawnSlash.asked((ServerPlayer) context.player(), p.ask())));
            NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> DrawnSlash.tick());
            NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> DrawnSlash.clear());
            NeoForge.EVENT_BUS.addListener((SweepAttackEvent e) -> {
                if (DrawnSlash.replacesSweep(e.getEntity())) e.setSweeping(false);
            });
        }
        if (FMLEnvironment.dist == Dist.CLIENT) EditorLoaderClient.init(modBus);
    }

    /** To everybody who sees this entity, and to the player themselves. */
    static void send(Entity near, SlashPacket packet) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(near, new Slash(packet));
    }

    static void ask(SlashAsk ask) {
        PacketDistributor.sendToServer(new Ask(ask));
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
