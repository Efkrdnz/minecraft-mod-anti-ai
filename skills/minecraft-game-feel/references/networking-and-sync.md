# Networking and sync: snappy in multiplayer

## The model: predict cosmetics, decide gameplay

| Thing | Caster's client | Server | Other clients |
|---|---|---|---|
| wind-up animation + sound | starts on press (prediction) | - | from broadcast packet |
| cooldown / resource check | local mirror, for instant "denied" cue | **authoritative** | - |
| damage, hitboxes, effects, spawned entities | never | on the action tick | - |
| knockback on targets | never | `knockback()` + `hurtMarked` | vanilla motion sync |
| own dash velocity | sets it (players move client-side) | allows/denies, fall distance | vanilla movement sync |
| impact sprites | from hit-confirm packet or predicted | `sendParticles` for others | from server |
| camera, hit-stop pause, HUD | yes | sends the trigger | no |

Rules:
- **Client sends intent, never results.** "I pressed ability 2" (and "released
  at stage 3"), not "I hit entity 41 for 12 damage". Use the server's own
  `player.getLookAngle()` / position. If you send a target id (lock-on), the
  server checks range and line of sight.
- **Server code never touches client classes.** `Minecraft`, `LocalPlayer`,
  `Camera`, `ClientLevel`, renderers and PlayerAnimator calls live in a client-only
  class that only client packet handlers and client events call. Referencing them
  from common code crashes a dedicated server with `NoClassDefFoundError`.
- **Don't double the caster's feedback.** Broadcast animations to players
  *tracking* the caster (not self). Server sounds with the caster as the excluded
  player: `level.playSound(caster, ...)`.
- **Time in game ticks.** Store `level.getGameTime()` when a phase starts or a
  cooldown ends; compare ticks, not `System.currentTimeMillis()`.
- **Forgive a little lag.** Melee hitboxes 0.25 block bigger than the visual;
  accept a buffered request up to 2 ticks early. Don't roll back.
- **Clean up** per-player state on logout and dimension change.

Packets an ability usually needs: `UseAbilityC2S(abilityId)`,
`ReleaseAbilityC2S(abilityId, stage)`, `PlayAbilityS2C(entityId, abilityId, phase)`
to trackers, `AbilityStateS2C(abilityId, cooldownEndTick)` to self,
`HitConfirmS2C(hitStopTicks)` to self, `RejectS2C(abilityId)` to self.

Names below are Mojang mappings. Signatures move between versions; check them in
your workspace (go to definition) before trusting a sketch.

---

## Forge 1.20.1

```java
// ---- common: channel and packets
public final class ModNet {
    private static final String V = "1";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(MODID, "main"), () -> V, V::equals, V::equals);

    public static void register() {            // from FMLCommonSetupEvent
        int id = 0;
        CH.messageBuilder(UseAbilityC2S.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(UseAbilityC2S::encode).decoder(UseAbilityC2S::new)
            .consumerMainThread(UseAbilityC2S::handle).add();
        CH.messageBuilder(PlayAbilityS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(PlayAbilityS2C::encode).decoder(PlayAbilityS2C::new)
            .consumerMainThread(PlayAbilityS2C::handle).add();
    }
}

public record UseAbilityC2S(int ability) {
    public UseAbilityC2S(FriendlyByteBuf b) { this(b.readVarInt()); }
    public void encode(FriendlyByteBuf b) { b.writeVarInt(ability); }
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sp = ctx.get().getSender();
        if (sp != null) AbilityServer.tryStart(sp, ability);
    }
}

public record PlayAbilityS2C(int entityId, int ability, int phase) {
    public PlayAbilityS2C(FriendlyByteBuf b) { this(b.readVarInt(), b.readVarInt(), b.readByte()); }
    public void encode(FriendlyByteBuf b) { b.writeVarInt(entityId); b.writeVarInt(ability); b.writeByte(phase); }
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientAbility.playFor(entityId, ability, phase));
    }
}

// send
ModNet.CH.sendToServer(new UseAbilityC2S(id));                                    // client
ModNet.CH.send(PacketDistributor.TRACKING_ENTITY.with(() -> sp), new PlayAbilityS2C(sp.getId(), id, 0)); // others
ModNet.CH.send(PacketDistributor.PLAYER.with(() -> sp), new HitConfirmS2C(2));   // caster

// ---- client: keys, tick, camera (separate class, value = Dist.CLIENT)
public static final KeyMapping ABILITY = new KeyMapping("key.mymod.ability",
    KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.mymod");

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
class ClientModEvents {
    @SubscribeEvent static void keys(RegisterKeyMappingsEvent e) { e.register(ABILITY); }
}

@Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
class ClientGameEvents {
    @SubscribeEvent static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END && Minecraft.getInstance().player != null) ClientAbility.tick();
    }
    @SubscribeEvent static void camera(ViewportEvent.ComputeCameraAngles e) {
        float pt = (float) e.getPartialTick();
        e.setPitch(e.getPitch() + CameraNudge.pitch(pt));
        e.setRoll(e.getRoll() + CameraNudge.roll(pt));
    }
}

// ---- server: per-player tick and fall damage
@Mod.EventBusSubscriber(modid = MODID)
class ServerEvents {
    @SubscribeEvent static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.side == LogicalSide.SERVER) AbilityServer.tick((ServerPlayer) e.player);
    }
    @SubscribeEvent static void fall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp && AbilityServer.ignoresFall(sp)) e.setDistance(0);
    }
    @SubscribeEvent static void logout(PlayerEvent.PlayerLoggedOutEvent e) { AbilityServer.clear(e.getEntity()); }
}
```

## NeoForge 1.21.1

```java
// ---- common: payloads
public record UseAbilityC2S(int ability) implements CustomPacketPayload {
    public static final Type<UseAbilityC2S> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "use_ability"));
    public static final StreamCodec<ByteBuf, UseAbilityC2S> CODEC =
        StreamCodec.composite(ByteBufCodecs.VAR_INT, UseAbilityC2S::ability, UseAbilityC2S::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
// PlayAbilityS2C(int entityId, int ability, int phase): same pattern,
// StreamCodec.composite(VAR_INT, ::entityId, VAR_INT, ::ability, VAR_INT, ::phase, ::new)

@EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD)
class ModNet {
    @SubscribeEvent static void register(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("1");
        r.playToServer(UseAbilityC2S.TYPE, UseAbilityC2S.CODEC,
            (p, ctx) -> AbilityServer.tryStart((ServerPlayer) ctx.player(), p.ability()));
        // lambda body only runs on the client; ClientAbility is a client-only class
        r.playToClient(PlayAbilityS2C.TYPE, PlayAbilityS2C.CODEC,
            (p, ctx) -> ClientAbility.playFor(p.entityId(), p.ability(), p.phase()));
    }
}
// Handlers run on the main thread by default in 1.21.x; if you change that with
// executesOn(HandlerThread.NETWORK), wrap the body in ctx.enqueueWork(...).

// send
PacketDistributor.sendToServer(new UseAbilityC2S(id));
PacketDistributor.sendToPlayersTrackingEntity(sp, new PlayAbilityS2C(sp.getId(), id, 0));
PacketDistributor.sendToPlayer(sp, new HitConfirmS2C(2));

// ---- client
@EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
class ClientModEvents {
    @SubscribeEvent static void keys(RegisterKeyMappingsEvent e) { e.register(ABILITY); }
}
@EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
class ClientGameEvents {
    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (Minecraft.getInstance().player != null) ClientAbility.tick();
    }
    @SubscribeEvent static void camera(ViewportEvent.ComputeCameraAngles e) {
        float pt = (float) e.getPartialTick();
        e.setPitch(e.getPitch() + CameraNudge.pitch(pt));
        e.setRoll(e.getRoll() + CameraNudge.roll(pt));
    }
}
// KeyConflictContext is net.neoforged.neoforge.client.settings.KeyConflictContext

// ---- server
@EventBusSubscriber(modid = MODID)
class ServerEvents {
    @SubscribeEvent static void tick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer sp) AbilityServer.tick(sp);
    }
    @SubscribeEvent static void fall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp && AbilityServer.ignoresFall(sp)) e.setDistance(0);
    }
    @SubscribeEvent static void logout(PlayerEvent.PlayerLoggedOutEvent e) { AbilityServer.clear(e.getEntity()); }
}
```
Per-player state that must survive relog belongs in a data attachment
(`AttachmentType`, registered in `NeoForgeRegistries.ATTACHMENT_TYPES`). Transient
timeline state (current phase, buffered press) can stay in a server-side
`Map<UUID, AbilityTimeline>`.

## Fabric 1.21.1

Payload records are the same as NeoForge (`CustomPacketPayload`, `Type`,
`StreamCodec`). Yarn names: `CustomPayload`, `CustomPayload.Id`, `PacketCodec`,
`PacketCodecs.VAR_INT`, `PacketCodec.tuple`, `Identifier.of(...)`.

```java
// ---- ModInitializer (common)
PayloadTypeRegistry.playC2S().register(UseAbilityC2S.TYPE, UseAbilityC2S.CODEC);
PayloadTypeRegistry.playS2C().register(PlayAbilityS2C.TYPE, PlayAbilityS2C.CODEC);
ServerPlayNetworking.registerGlobalReceiver(UseAbilityC2S.TYPE,
    (p, ctx) -> AbilityServer.tryStart(ctx.player(), p.ability()));   // runs on the server thread
ServerTickEvents.END_SERVER_TICK.register(server -> {
    for (ServerPlayer sp : server.getPlayerList().getPlayers()) AbilityServer.tick(sp);
});
ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> AbilityServer.clear(handler.getPlayer()));

// send to trackers (PlayerLookup.tracking does not include the entity itself)
for (ServerPlayer other : PlayerLookup.tracking(sp))
    ServerPlayNetworking.send(other, new PlayAbilityS2C(sp.getId(), id, 0));
ServerPlayNetworking.send(sp, new HitConfirmS2C(2));

// ---- ClientModInitializer
public static final KeyMapping ABILITY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
    "key.mymod.ability", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.mymod"));
ClientPlayNetworking.registerGlobalReceiver(PlayAbilityS2C.TYPE,
    (p, ctx) -> ClientAbility.playFor(p.entityId(), p.ability(), p.phase()));
ClientTickEvents.END_CLIENT_TICK.register(client -> {
    if (client.player != null && client.screen == null) ClientAbility.tick();  // no conflict context on Fabric
});
// send
ClientPlayNetworking.send(new UseAbilityC2S(id));
```
Camera on Fabric (no event): a client mixin.
```java
@Mixin(Camera.class)
abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow public abstract float getYRot();
    @Shadow public abstract float getXRot();
    @Inject(method = "setup", at = @At("TAIL"))
    private void mymod$nudge(BlockGetter level, Entity entity, boolean detached, boolean mirror,
                             float partialTick, CallbackInfo ci) {
        float p = CameraNudge.pitch(partialTick);
        if (p != 0) setRotation(getYRot(), getXRot() + p);
    }
}
```
Yarn: `Camera#update`, `setRotation(yaw, pitch)`, `getYaw()`, `getPitch()`.
The 1.21.1 `Camera` has no roll; for a roll nudge inject into
`GameRenderer#bobHurt(PoseStack, float)` (Yarn `tiltViewWhenHurt(MatrixStack, float)`)
at TAIL and `poseStack.mulPose(Axis.ZP.rotationDegrees(CameraNudge.roll(pt)))`.
Fall damage on Fabric: no event; reset `fallDistance` on the server every tick
while the ability state says so (`AbilityServer.tick`), or mixin
`LivingEntity#causeFallDamage`.

## MCreator

MCreator procedures run on the side the trigger runs on. Key binding procedures
are sent to the server by MCreator's generated packet: good for the server part,
but there is no client prediction, so add the wind-up sound and animation from a
client-side procedure or custom code, and keep the damage in the server procedure
on a "wait N ticks" step (the action tick), not at the top of the key procedure.
