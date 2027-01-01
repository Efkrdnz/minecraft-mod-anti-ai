# Data on a stack

A stack has no tag any more. It has components: small typed values, listed in `DataComponents`.

## Kept tag

The script keeps the mod's own tag inside the component `CUSTOM_DATA`. Reading `getTag()` became a copy, and what was written into it is written back with `CustomData.set(...)`. That works like before and is the quick way: nothing else has to change.

By hand, one change at a time: `CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("Sips", 3))`. A tag inside the tag (`getOrCreateTagElement("Settings")`): `tag -> { CompoundTag s = tag.getCompound("Settings"); s.putInt("Mode", 1); tag.put("Settings", s); }`. Reading: `stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()`.

Better for values that the mod reads often, shows or compares: an own component.

```java
public static final DeferredRegister.DataComponents DATA = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MyMod.ID);
public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SIPS = DATA.registerComponentType("sips",
        b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
```

`stack.getOrDefault(SIPS, 0)`, `stack.set(SIPS, 3)`, `stack.remove(SIPS)`. The value must be immutable with `equals` and `hashCode`: a record, a number, a `List.of`. Never a `CompoundTag` or an `ItemStack` (take `ItemContainerContents` for items in an item).

Look at every place that is noted here for one mistake the compiler does not find: a tag that is changed after it was written back. The copy changes, the stack does not.

## Vanilla keys

| Old key in the tag | Component |
|---|---|
| `Damage`, `Unbreakable` | `DAMAGE` (or `setDamageValue`), `UNBREAKABLE` |
| `Enchantments`, `StoredEnchantments` | `ENCHANTMENTS`, `STORED_ENCHANTMENTS` |
| `display.Name`, `display.Lore`, `display.color` | `CUSTOM_NAME`, `LORE`, `DYED_COLOR` |
| `CustomModelData` | `CUSTOM_MODEL_DATA` |
| `Potion`, `CustomPotionEffects` | `POTION_CONTENTS` |
| `BlockEntityTag`, `BlockStateTag` | `BLOCK_ENTITY_DATA` (needs `id` in it), `BLOCK_STATE` |
| `EntityTag` | `ENTITY_DATA` (needs `id` in it) |
| `HideFlags` | a `show_in_tooltip` field in each component, or `HIDE_TOOLTIP`, `HIDE_ADDITIONAL_TOOLTIP` |
| `SkullOwner` | `PROFILE` |

A tag under one of these names that the script put into `CUSTOM_DATA` does nothing: the game does not read it there.

`ItemStack.isSameItemSameTags` is `isSameItemSameComponents`. `stack.save(tag)` is `stack.save(registries)` and fails for an empty stack: `saveOptional`. `ItemStack.of(tag)` is `ItemStack.parseOptional(registries, tag)`.

Old worlds: the game itself moves unknown keys into `custom_data` when it loads a stack, so what the script kept finds the values of items made with the old mod. A `BlockEntityTag` without an `id` in it is dropped.

## Commands

`/give @p mymod:flask{Sips:3}` is `/give @p mymod:flask[custom_data={Sips:3}]`. In a selector or predicate: `[custom_data~{Sips:3}]`.

Sources: docs 1.21.1 `items/datacomponents`; NeoForge news "NeoForge 20.5 for Minecraft 1.20.5" (23 Apr 2024); primer 1.20.5; `DataComponents` and `ItemStack` in the 1.21.1 jar.
