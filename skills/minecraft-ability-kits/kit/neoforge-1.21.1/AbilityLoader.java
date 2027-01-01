package com.example.examplemod.ability;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** NeoForge 1.21.1, both sides. One line in the constructor of the mod class: AbilityLoader.init(modBus); */
public final class AbilityLoader {
    private static final String MOD_ID = "examplemod";

    private record Payload(AbilityPacket packet) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "ability"));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = CustomPacketPayload.codec(
                (payload, buf) -> payload.packet().write(buf), buf -> new Payload(AbilityPacket.read(buf)));

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    /** Client to server: a key went down, or a key or button was let go. */
    private record Key(int settings, boolean down) implements CustomPacketPayload {
        static final Type<Key> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "ability_key"));
        static final StreamCodec<RegistryFriendlyByteBuf, Key> CODEC = CustomPacketPayload.codec(
                (key, buf) -> buf.writeByte(key.settings()).writeBoolean(key.down()), buf -> new Key(buf.readByte(), buf.readBoolean()));

        @Override
        public Type<Key> type() {
            return TYPE;
        }
    }

    private AbilityLoader() {
    }

    public static void init(IEventBus modBus) {
        AbilityKits.load();
        // Handlers run on the game's own threads. Keep the first one a lambda: a method reference could load a client class on a server.
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1")
                .playToClient(Payload.TYPE, Payload.CODEC, (payload, context) -> AbilityClock.received(payload.packet()))
                .playToServer(Key.TYPE, Key.CODEC, (key, context) -> {
                    if (context.player() instanceof ServerPlayer p) Ability.key(p, key.settings(), key.down());
                }));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> Ability.startTick());
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> Ability.endTick());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Ability.clear());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> Ability.command(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, (PlayerInteractEvent.RightClickItem e) -> {
            if (!Ability.rightClick(e.getEntity(), e.getHand())) return;
            e.setCancellationResult(InteractionResult.CONSUME);          // SUCCESS would swing the arm
            e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> {
            if (Ability.untouchable(e.getEntity()) && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setCanceled(true);
        });
        if (FMLEnvironment.dist == Dist.CLIENT) AbilityLoaderClient.init(modBus);
    }

    static void effect(LivingEntity target, LivingEntity from, String id, int ticks, int level) {
        var effect = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id));
        if (effect.isPresent()) target.addEffect(new MobEffectInstance(effect.get(), ticks, level), from);
        else LogUtils.getLogger().warn("Abilities: there is no effect {}", id);
    }

    static void send(ServerPlayer to, AbilityPacket packet) {
        PacketDistributor.sendToPlayer(to, new Payload(packet));
    }

    static void toServer(int settings, boolean down) {
        PacketDistributor.sendToServer(new Key(settings, down));
    }
}
