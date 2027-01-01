package com.example.examplemod.ability;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1, both sides. One line in the constructor of the mod class: AbilityLoader.init(modBus); */
public final class AbilityLoader {
    private static final String MOD_ID = "examplemod", PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "ability"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    /** Client to server: a key went down, or a key or button was let go. */
    private record Key(int settings, boolean down) {
        void write(FriendlyByteBuf buf) {
            buf.writeByte(settings).writeBoolean(down);
        }

        static Key read(FriendlyByteBuf buf) {
            return new Key(buf.readByte(), buf.readBoolean());
        }
    }

    private AbilityLoader() {
    }

    public static void init(IEventBus modBus) {
        AbilityKits.load();
        // DistExecutor keeps the client classes from being loaded on a dedicated server
        CHANNEL.messageBuilder(AbilityPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT).encoder(AbilityPacket::write).decoder(AbilityPacket::read)
                .consumerMainThread((packet, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AbilityClock.received(packet))).add();
        CHANNEL.messageBuilder(Key.class, 1, NetworkDirection.PLAY_TO_SERVER).encoder(Key::write).decoder(Key::read)
                .consumerMainThread((packet, context) -> {
                    if (context.get().getSender() != null) Ability.key(context.get().getSender(), packet.settings, packet.down);
                }).add();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.START) Ability.startTick();
            else Ability.endTick();
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Ability.clear());
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> Ability.command(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, (PlayerInteractEvent.RightClickItem e) -> {
            if (!Ability.rightClick(e.getEntity(), e.getHand())) return;
            e.setCancellationResult(InteractionResult.CONSUME);          // SUCCESS would swing the arm
            e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingAttackEvent e) -> {
            if (Ability.untouchable(e.getEntity()) && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setCanceled(true);
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AbilityLoaderClient.init(modBus));
    }

    static void effect(LivingEntity target, LivingEntity from, String id, int ticks, int level) {
        var effect = BuiltInRegistries.MOB_EFFECT.getOptional(new ResourceLocation(id));
        if (effect.isPresent()) target.addEffect(new MobEffectInstance(effect.get(), ticks, level), from);
        else LogUtils.getLogger().warn("Abilities: there is no effect {}", id);
    }

    static void send(ServerPlayer to, AbilityPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), packet);
    }

    static void toServer(int settings, boolean down) {
        CHANNEL.sendToServer(new Key(settings, down));
    }
}
