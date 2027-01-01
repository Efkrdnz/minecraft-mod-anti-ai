# Data files, models, loot

## Json

The script moves and rewrites the data files. The places it names here are files that it could not read (a comment or a comma too many: the game was more tolerant than the script) or that have a shape it does not know. Folder names in `data/ID/`, for files that you add later:

| Old | New |
|---|---|
| `recipes`, `loot_tables`, `advancements`, `structures`, `predicates`, `functions`, `item_modifiers` | without the s: `recipe`, `loot_table`, `advancement`, `structure`, `predicate`, `function`, `item_modifier` |
| `tags/items`, `tags/blocks`, `tags/fluids`, `tags/entity_types`, `tags/game_events`, `tags/functions` | `tags/item`, `tags/block`, `tags/fluid`, `tags/entity_type`, `tags/game_event`, `tags/function` |

A file in the old folder is not read and nothing is logged. `worldgen/...`, `damage_type`, `dimension` and all of `assets/` keep their names. In code: `ResourceLocation`s of files that the mod loads itself (`SimpleJsonResourceReloadListener`) keep the folder the code names.

`pack.mcmeta`: `pack_format` 48 for data, 34 for assets. A built-in mod pack works with either.

## Tags

`forge:` is `c:`. The script renames those that exist under another name. The common ones: `c:ingots/iron`, `c:gems`, `c:ores`, `c:tools/shield`, `c:foods`. In code: `Tags.Items.INGOTS_IRON`. A tag that only this mod used can stay under any name, but file and code must say the same. The list is on https://docs.neoforged.net/docs/1.21.1/resources/server/tags .

## Data maps

Some lists in Java are files now. Putting something into the old list in code does nothing:

| Old | New, in `data/neoforge/data_maps/` |
|---|---|
| `ComposterBlock.COMPOSTABLES.put(item, 0.65f)` | `item/compostables.json`: `{"values": {"mymod:bloom": {"chance": 0.65}}}` |
| `GiveGiftToHero`, `VibrationSystem`, parrot sounds, monster room mobs | `villager_profession/raid_hero_gifts`, `game_event/vibration_frequencies`, `entity_type/parrot_imitations`, `entity_type/monster_room_mobs` |

These still work in code and have a file too: `AxeItem.STRIPPABLES` (`block/strippables`), `getBurnTime` (`item/furnace_fuels`), waxing and oxidizing (`block/waxables`, `block/oxidizables`).

## Loader files

What Forge read under `data/forge/` is under `data/neoforge/`: `biome_modifier`, `loot_modifiers/global_loot_modifiers.json`. Types too: `neoforge:add_features`, `neoforge:add_spawns`.

An own `IGlobalLootModifier` or `BiomeModifier`: its codec is a `MapCodec`: `RecordCodecBuilder.mapCodec(...)`, registered in `NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS`, `BIOME_MODIFIER_SERIALIZERS`.

## Models

`"loader": "forge:obj"` is `"neoforge:obj"`. `forge:item_layers`, `composite`, `separate_transforms`, `dynamic_fluid_container` as `neoforge:`. Vanilla models and block states did not change. Item properties: `ItemProperties.register` as before.

## Advancements

`display.icon` is `{"id": "mymod:flask"}`. Item predicates: `"items": "mymod:flask"` as a string or list, in place of `{"tag": ...}` it is `"#c:ingots"`. NBT in them: `"predicates": {"minecraft:custom_data": {"Sips": 3}}`. An own trigger: `SimpleCriterionTrigger` with a codec, registered in `Registries.TRIGGER_TYPE`.

## Copy nbt

`minecraft:copy_nbt` in a loot table is `minecraft:copy_custom_data`: the values go into `custom_data` of the dropped item, not into the block entity again. Two ways:

- The whole content shall come back when the block is placed: `"function": "minecraft:copy_components", "source": "block_entity", "include": ["minecraft:container"]` and `collectImplicitComponents` / `applyImplicitComponents` in the block entity.
- One value of the mod's own: a component of the mod (see `item-data.md`):

```java
@Override protected void collectImplicitComponents(DataComponentMap.Builder c) { super.collectImplicitComponents(c); c.set(ModData.BURNT, burnt); }     // block to item
@Override protected void applyImplicitComponents(DataComponentInput in) { super.applyImplicitComponents(in); burnt = in.getOrDefault(ModData.BURNT, 0); }   // item to block
@Override public void removeComponentsFromTag(CompoundTag tag) { super.removeComponentsFromTag(tag); tag.remove("Burnt"); }                                 // not twice
```

and in the loot table `{"function": "minecraft:copy_components", "source": "block_entity", "include": ["mymod:burnt"]}`. Items from old worlds lose what stood in their `BlockEntityTag` if it has no `id`: tell the user.

`minecraft:looting_enchant` is `minecraft:enchanted_count_increase` with `"enchantment": "minecraft:looting"`; `random_chance_with_looting` is `random_chance_with_enchanted_bonus`.

Sources: primers 1.20.5, 1.21 (folder names); NeoForge news 21.0 (13 June 2024); docs 1.21.1 `resources/server/tags`, `.../loottables/glm`, `worldgen/biomemodifier`, `resources/client/models`; the vanilla data of both versions compared file by file (30 Dec 2026).
