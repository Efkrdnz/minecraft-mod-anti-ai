# Capabilities and data on players

Old capabilities did two jobs. They are two systems now:

- **Data** that the mod hangs on a player, an entity, a block entity or a chunk: a data attachment.
- **Something others ask a block, an item or an entity for** (its inventory, tank, energy): a capability.

`LazyOptional` is gone. You get the thing or null.

## Block entity

Delete `getCapability`, the `LazyOptional` field, `invalidateCaps`, `reviveCaps` and the `onLoad` that made it. Keep the `ItemStackHandler`. Register it once, on the mod bus:

```java
@SubscribeEvent
public static void capabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.VAT.get(), (vat, side) -> vat.getItems());
}
```

If the old code gave another handler for each side, give it here by `side` (null means "no side"). If what it returns changes while the block stands there, call `invalidateCapabilities()` on the block entity. Items: `event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> ..., ModItems.FLASK.get())`.

If this registration is missing, everything compiles and hoppers and pipes do nothing. Test with a hopper.

## Containers

Forge gave every `BaseContainerBlockEntity` (chest-like blocks with `getContainerSize`) an item handler without a line of code. Now it is registered like any other, or pipes of other mods see nothing (vanilla hoppers work either way):

```java
event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.CRATE.get(), (crate, side) -> new InvWrapper(crate));          // net.neoforged.neoforge.items.wrapper
```

For a `WorldlyContainer`: `new SidedInvWrapper(furnace, side)` when `side` is not null.

## Asking

| Old | New |
|---|---|
| `be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).ifPresent(h -> ...)` | `IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side); if (h != null) ...` |
| `stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)` | `stack.getCapability(Capabilities.FluidHandler.ITEM)` |
| `entity.getCapability(ForgeCapabilities.ITEM_HANDLER)` | `entity.getCapability(Capabilities.ItemHandler.ENTITY)` |
| in the menu of an own block entity | take the handler from the block entity itself: `vat.getItems()` |

Asked every tick for a neighbour: `BlockCapabilityCache.create(...)`.

## Player data

Provider, `CapabilityToken`, `AttachCapabilitiesEvent`, `RegisterCapabilitiesEvent.register(X.class)` and the copy in `PlayerEvent.Clone` all go away. In their place one line:

```java
public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MyMod.ID);
public static final DeferredHolder<AttachmentType<?>, AttachmentType<Mana>> MANA = ATTACHMENTS.register("mana",
        () -> AttachmentType.builder(() -> new Mana()).serialize(Mana.CODEC).copyOnDeath().build());
```

- Register `ATTACHMENTS` on the mod bus.
- `copyOnDeath()` only if the old `Clone` listener copied on death. If it copied only a part, keep the listener: `event.isWasDeath()`, then `event.getEntity().setData(MANA, ...)`.
- Read: `player.getData(MANA)`. It is never missing: the default is made at the first ask.
- A class that already is `INBTSerializable<CompoundTag>`: `AttachmentType.serializable(Mana::new)`, no codec needed.
- Mutable data changes in place and is saved with an entity. For a block entity or a chunk call `setChanged()` / `setUnsaved(true)` after changing it.
- To the client: send the old packet as before, or `.sync(STREAM_CODEC)` in the builder together with `player.setData(...)`.

Data on a level: `SavedData`, not an attachment.

**Old worlds:** what Forge had saved under `ForgeCaps` is not read by an attachment. Players start with the default. Tell the user. If they need the old values, that takes code of its own.

Sources: NeoForge news "The Capability rework" (5 Dec 2023); docs 1.21.1 `datastorage/attachments`, `inventories/capabilities`; `Capabilities.java`, `AttachmentType.java` in branch 1.21.1.
