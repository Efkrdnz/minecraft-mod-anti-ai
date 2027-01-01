# Networking

`SimpleChannel` is gone. A message is a `CustomPacketPayload` with a `TYPE` and a `StreamCodec`, registered in `RegisterPayloadHandlersEvent` on the mod bus.

## Messages

```java
public record SipPacket(int amount) implements CustomPacketPayload {
    public static final Type<SipPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MyMod.ID, "sip"));
    public static final StreamCodec<ByteBuf, SipPacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SipPacket::amount, SipPacket::new);

    @Override
    public Type<SipPacket> type() { return TYPE; }
}
```

The script keeps the old `encode` and `decode` and wraps them with `StreamCodec.of((buffer, message) -> message.encode(buffer), SipPacket::decode)`. That is fine to leave. `composite` takes up to six parts.

## Registration

```java
@EventBusSubscriber(modid = MyMod.ID, bus = EventBusSubscriber.Bus.MOD)
public class Network {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");      // the version, both sides must have the same
        registrar.playToServer(SipPacket.TYPE, SipPacket.STREAM_CODEC, SipPacket::handle);
        registrar.playToClient(LevelPacket.TYPE, LevelPacket.STREAM_CODEC, LevelPacket::handle);
    }
}
```

The class registers itself. Take the old call out of the constructor or the setup event. Where the script could not see which way a message goes it wrote `playBidirectional` and a note: make it `playToServer` or `playToClient`, and in a handler for the client take out the cast to `ServerPlayer`. A client must not be able to send what only the server should.

## Handlers

`handle(SipPacket message, IPayloadContext context)`. It runs on the main thread already; `context.enqueueWork` still works. `context.player()` is the sender on the server and the own player on the client. `setPacketHandled` is gone. A handler `playToClient` that names client classes: keep it a lambda or put the work into a client class.

## Sending

| Old target | `PacketDistributor.` |
|---|---|
| `sendToServer(msg)` | `sendToServer(msg)` |
| `PLAYER.with(() -> p)` | `sendToPlayer(p, msg)` |
| `ALL.noArg()` | `sendToAllPlayers(msg)` |
| `DIMENSION.with(() -> key)` | `sendToPlayersInDimension(serverLevel, msg)` |
| `NEAR.with(...)` | `sendToPlayersNear(serverLevel, notThisPlayerOrNull, x, y, z, radius, msg)` |
| `TRACKING_ENTITY`, `..._AND_SELF` | `sendToPlayersTrackingEntity(e, msg)`, `sendToPlayersTrackingEntityAndSelf(e, msg)` |
| `TRACKING_CHUNK.with(() -> chunk)` | `sendToPlayersTrackingChunk(serverLevel, chunk.getPos(), msg)` |

## Items in packets

`writeItem`, `writeComponent` and everything out of a registry need the registries. Write on a `RegistryFriendlyByteBuf`:

| Old | New |
|---|---|
| `buf.writeItem(s)`, `buf.readItem()` | `ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, s)`, `.decode(buf)` |
| `buf.writeComponent(c)`, `readComponent()` | `ComponentSerialization.STREAM_CODEC.encode(buf, c)`, `.decode(buf)` |
| `ingredient.toNetwork(buf)`, `fromNetwork` | `Ingredient.CONTENTS_STREAM_CODEC` |
| `buf.writeRegistryId(...)` | `ByteBufCodecs.registry(Registries.ITEM)` |

## Optional

A mod that works when only one side has it: `event.registrar("1").optional()`. Then ask before sending: `player.connection.hasChannel(SipPacket.TYPE)`.

In single player a packet is handed over without being written. A mistake in the codec shows only on a real server: test there once.

Sources: NeoForge news "The Networking Refactor" (31 Dec 2023), then changed in 20.5 (docs 1.21.1 `networking/payload`, `networking/streamcodecs`); `PacketDistributor.java`, `PayloadRegistrar.java` in branch 1.21.1.
