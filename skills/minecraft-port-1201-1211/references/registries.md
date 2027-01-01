# Registries

`ForgeRegistries.ITEMS` is `BuiltInRegistries.ITEM`. `getValue(id)` is `get(id)`, `getKey(x)` stays, `getCodec()` is `byNameCodec()`. `get` never returns null for items and blocks: a wrong id gives air. Ask `containsKey(id)` or `getOptional(id)` first where the old code checked for null.

## RegistryObject

`RegistryObject<Item>` is `DeferredHolder<Item, Item>`: first the type of the registry, then of the thing. `DeferredHolder<BlockEntityType<?>, BlockEntityType<MyEntity>>`. It is a `Supplier` and a `Holder`, so `.get()` works and effects, attributes and potions can be handed over without `.get()`. Shorter, if you like: `DeferredRegister.createItems(ID)` with `DeferredItem<Item>`, `createBlocks(ID)` with `DeferredBlock<Block>`.

`DeferredRegister.create(...)` takes a registry or its key: `Registries.CREATIVE_MODE_TAB`, `NeoForgeRegistries.ATTACHMENT_TYPES`.

An own registry: `new RegistryBuilder<>(KEY).sync(true).create()` in a static field, registered in `NewRegistryEvent`.

## Tags

`ForgeRegistries.ITEMS.tags().getTag(KEY).contains(x)` is `x.builtInRegistryHolder().is(KEY)`. All things in a tag: `BuiltInRegistries.ITEM.getTag(KEY)` gives an `Optional` of holders.

## Data registries

Enchantments, painting variants and jukebox songs are JSON files, like biomes and damage types. No registering in code: a `ResourceKey`, and the thing itself out of `level.registryAccess()`. Enchantments: `enchantments.md`. Painting: `data/ID/painting_variant/NAME.json` with `asset_id`, `width`, `height` in blocks, not pixels, and the tag `minecraft:placeable`.

## Particles

`new SimpleParticleType(true)` stays. A particle with own data:

```java
public class SparkType extends ParticleType<SparkOptions> {
    public MapCodec<SparkOptions> codec() { return SparkOptions.CODEC; }
    public StreamCodec<? super RegistryFriendlyByteBuf, SparkOptions> streamCodec() { return SparkOptions.STREAM_CODEC; }
}
```

`Deserializer`, `writeToNetwork` and `writeToString` are gone. The command syntax is `particle id{size:2}`.

## Aliases

`MissingMappingsEvent` is gone: `ITEMS.addAlias(id("old_name"), id("new_name"))` at the `DeferredRegister`.

## Gone

Look up the class in the table at the end of the topic's own file. What has no table: search the old class name in the NeoForge repository's history and in the primers (`sources.md`), then ask `api.py` whether the replacement is in this version.

Sources: NeoForge news "The Registry Rework" (19 Nov 2023); docs 1.21.1 `concepts/registries`; primers 1.20.5 and 1.21 by ChampionAsh5357.
