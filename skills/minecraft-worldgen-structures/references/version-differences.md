# 1.20.1 vs 1.21.1, and loader notes

The safest habit: **copy vanilla JSON of the exact target version** and edit it.
Get it from the client jar (`data/minecraft/...`) or by running the vanilla
data generator (`java -DbundlerMainClass=net.minecraft.data.Main -jar server.jar --all`).
Writing worldgen JSON from memory mixes versions.

## Data pack layout

| | 1.20.1 | 1.21.1 |
|---|---|---|
| `pack_format` | 15 | 48 |
| Structure NBT | `data/<ns>/structures/` | `data/<ns>/structure/` |
| Loot tables | `loot_tables/` | `loot_table/` |
| Block / item / entity tags | `tags/blocks`, `tags/items`, `tags/entity_types` | `tags/block`, `tags/item`, `tags/entity_type` |
| Recipes, advancements, functions | plural folders | singular folders |
| Worldgen folders (`worldgen/structure`, `template_pool`, `structure_set`, `processor_list`, `placed_feature`, `configured_feature`, `biome`) | singular | singular (unchanged) |
| Biome tags | `tags/worldgen/biome/` | `tags/worldgen/biome/` (unchanged) |
| `DataVersion` in saved NBT | 3465 | 3955 |

A 1.21.1 pack with `structures/` or `loot_tables/` loads without errors and
simply has nothing in it. The lint checks folder names against `--target`.

## Worldgen JSON

| | 1.20.1 | 1.21.1 |
|---|---|---|
| Jigsaw `size` | 0-7 | 0-20 |
| `terrain_adaptation` | `none`, `beard_thin`, `beard_box`, `bury` | adds `encapsulate` |
| Jigsaw extras | - | `pool_aliases`, `dimension_padding`, `liquid_settings` |
| Jigsaw block NBT | `name`, `target`, `pool`, `final_state`, `joint` | adds `placement_priority`, `selection_priority` |
| Int providers (`uniform`, `biased_to_bottom`, `clamped`) | bounds wrapped: `{"type": "minecraft:uniform", "value": {"min_inclusive": 0, "max_inclusive": 3}}` | flat: `{"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 3}` (changed in 1.20.2) |
| Height providers, float providers | same | same |
| Ore / placed feature types | same | same |
| Biome `effects`, `spawners`, `carvers` | same | same (carvers change after 1.21.1) |

Plain constants (`"count": 12`) work everywhere; use them when you can.

## Loot JSON
See `loot.md`: `set_nbt` → `set_components`, enchantment fields take holder
sets / tags in 1.21.1, `match_tool` predicates use `predicates` with components.

## Loader notes

### Forge 1.20.1
- All worldgen through data packs in `src/main/resources/data/`.
- Biome modifiers: `data/<ns>/forge/biome_modifier/`, types `forge:*`.
- Datagen: `DatapackBuiltinEntriesProvider` with a `RegistrySetBuilder`
  (`Registries.CONFIGURED_FEATURE`, `PLACED_FEATURE`, `STRUCTURE`,
  `STRUCTURE_SET`, `TEMPLATE_POOL`, `PROCESSOR_LIST`,
  `ForgeRegistries.Keys.BIOME_MODIFIERS`).
- Custom `StructureType` / `StructureProcessorType` / `PlacementModifierType`:
  `DeferredRegister` on `Registries.STRUCTURE_TYPE` etc.
- Global loot modifiers: `data/forge/loot_modifiers/`, codec registered with
  `ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS`.

### NeoForge 1.21.1
- Same data layout as vanilla 1.21.1 (singular folders).
- Biome modifiers: `data/<ns>/neoforge/biome_modifier/`, types `neoforge:*`,
  datagen key `NeoForgeRegistries.Keys.BIOME_MODIFIERS`.
- Structure modifiers (`neoforge/structure_modifier/`) can change spawns of
  existing structures.
- Global loot modifiers: `data/neoforge/loot_modifiers/`,
  `NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS` (MapCodec).
- `ResourceLocation.fromNamespaceAndPath(ns, path)`; `new ResourceLocation` is gone.

### Fabric 1.21.1 (and 1.20.1)
- Structures, pools, sets, processors, ores, biomes, dimensions: plain data pack
  JSON in `src/main/resources/data/`, nothing to register unless the type is custom.
- Adding to biomes: `BiomeModifications` (fabric-biome-api-v1), in code.
- Custom overworld biomes: TerraBlender (or a full biome source replacement).
- Datagen: `FabricDynamicRegistryProvider` + `DataGeneratorEntrypoint.buildRegistry`.
- Loot: `LootTableEvents.MODIFY` (callback shape differs between 1.20.1 and 1.21.1).
- Mapping names: examples in this skill use Mojang names; Yarn users read
  `Identifier`, `RegistryKey`, `RegistryKeys`, `BiomeKeys`.

### MCreator
- The Structure element places one NBT on the surface with ground/air rules.
  Fine for small things (a well, a rock pile).
- For jigsaw structures, structure sets, processor lists and ores with
  trapezoid heights, add the JSON in the workspace's data folder
  (Workspace > Resources > files) using the paths above; MCreator bundles it.
- MCreator's ore element: check the generated placed feature for `in_square`,
  a deepslate target and a sensible count; edit with the lint's advice.
