# Network and sync

Code: `java/both-sides/ServerVfx.java`, `VfxStart.java`, and `VfxNet.java` for each loader.

## Packets by loader

| | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 (Mojang names) |
|---|---|---|---|
| Shape | any class | record that implements `CustomPacketPayload` | the same |
| Register | `NetworkRegistry.newSimpleChannel`, then `messageBuilder(...).add()` on both sides | `RegisterPayloadHandlersEvent`, `registrar("1").playToClient(TYPE, CODEC, handler)` on both sides | `PayloadTypeRegistry.playS2C().register(TYPE, CODEC)` on both sides, receiver only on the client |
| Handler thread | `consumerMainThread` queues it on the client thread | client thread by default | render thread |
| One player | `PacketDistributor.PLAYER.with(() -> player)` | `PacketDistributor.sendToPlayer` | `ServerPlayNetworking.send` |
| Around a point | `PacketDistributor.NEAR` with a `TargetPoint` | `sendToPlayersNear` | loop over `PlayerLookup.around` |
| Watching an entity | `TRACKING_ENTITY_AND_SELF` | `sendToPlayersTrackingEntityAndSelf` | `PlayerLookup.tracking(entity)`, and the player itself separately |
| Client without the mod | refused at login by the version check | refused at login, unless the registrar is `.optional()` | ask `ServerPlayNetworking.canSend` first |

Traps:

- Forge's `TargetPoint` names its radius `r2`. It is a **radius**, not its square: do not square it.
- `tracking(entity)` and `TRACKING_ENTITY` leave out the player who *is* the entity. That player then never sees their own ability.
- With `consumerNetworkThread` you must call `ctx.enqueueWork` and `setPacketHandled(true)` yourself. Touching the effect list
  from the network thread crashes now and then with a `ConcurrentModificationException`.
- Yarn projects use `CustomPayload`, `PacketCodec` and `CustomPayload.Id` for the same things.
- `ServerVfx` here only needs "send to one player", because it already knows who is in range.

## Keep client classes off a dedicated server

A dedicated server has no `net.minecraft.client`. A field, a method signature or a superclass that names it fails when
the class loads. In single player everything seems fine.

- Shared classes (`VfxKind`, `VfxStart`, `ServerVfx`) import nothing from `net.minecraft.client`, not even in an unused method.
- Forge 1.20.1: `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> VfxManager.start(msg))`, and event classes with
  `@Mod.EventBusSubscriber(value = Dist.CLIENT)`.
- NeoForge 1.21.1: a separate `@Mod(value = "examplemod", dist = Dist.CLIENT)` class or `@EventBusSubscriber(value = Dist.CLIENT)`.
  Payload handlers stay lambdas.
- Fabric: client source set (`splitEnvironmentSourceSets()` in Loom) and the `client` entrypoint. Then the compiler finds the mistake.
- Single player runs both sides in one process. Server code must not reach into `VfxManager` "because it works": it is
  another thread, and on a server it does not exist.

Test by starting the dedicated server run configuration. Nothing else shows it.

## Late joiners

| Effect | What to do |
|---|---|
| shorter than about 2 seconds | nothing. Sent once, missed is missed |
| long, on an entity or a place | `ServerVfx` keeps it while it lives and looks every 5 ticks for players in range who were not told yet |
| must survive a restart | save the cause on the entity or block entity, sync that, and derive the effect from it |
| state of a block | block entity `getUpdateTag` and `getUpdatePacket`; the renderer reads the state |

The check every 5 ticks replaces the tracking and chunk events for sending. The events are still used, but only to
**forget** that a player was told: on entering or re-entering tracking, login, respawn and dimension change. The next check sends it again.

That order matters. `PlayerEvent.StartTracking` on Forge and NeoForge fires *after* the entity's spawn packet.
Fabric's `EntityTrackingEvents.START_TRACKING` fires *before* it. An effect sent straight from the Fabric event names an entity
the client does not know. As a second safety, `VfxEffect` waits up to 10 ticks for its owner.

## Changing dimension, leaving, joining

The client drops all effects when `Minecraft.level` is another object than before. Check that in the tick **and** in
`start`. The first packet of the new dimension can arrive before the next tick; with a check in the tick alone, that tick
sees the new level, clears the list and takes the new effect with it.

On the server, clear the static list in `ServerStoppedEvent` (Fabric `SERVER_STOPPED`). Otherwise the next single player world in the
same session starts with the old one's effects.

## Bandwidth

40 bytes per start is nothing. What hurts is a start every tick. For a beam that is held, send start and stop. For a
machine gun, attach one looping muzzle effect. If direction must change while it lives, read it from the entity's
synced rotation.
