# Biome modifiers, custom biomes, dimensions

## Adding to existing biomes

### Forge 1.20.1: `data/<ns>/forge/biome_modifier/<name>.json`
```json
{ "type": "forge:add_features",
  "biomes": "#minecraft:is_overworld",
  "features": "mymod:ore_tin",
  "step": "underground_ores" }
```
```json
{ "type": "forge:add_spawns",
  "biomes": "#minecraft:is_forest",
  "spawners": { "type": "mymod:moth", "weight": 12, "minCount": 1, "maxCount": 3 } }
```
Also `forge:remove_features` (`features`, optional `steps`) and
`forge:remove_spawns` (`entity_types`).

### NeoForge 1.21.1: `data/<ns>/neoforge/biome_modifier/<name>.json`
Same shapes, `neoforge:` prefix: `neoforge:add_features`, `neoforge:add_spawns`,
`neoforge:remove_features`, `neoforge:remove_spawns`. A `forge:` type in a
NeoForge pack, or the old `forge/` folder, is silently ignored or fails to load.
Datagen: `DatapackBuiltinEntriesProvider` with
`NeoForgeRegistries.Keys.BIOME_MODIFIERS` (Forge 1.20.1: `ForgeRegistries.Keys.BIOME_MODIFIERS`).

### Fabric 1.21.1 (code, in `onInitialize`)
```java
// Mojang mappings
ResourceKey<PlacedFeature> ORE_TIN = ResourceKey.create(Registries.PLACED_FEATURE,
        ResourceLocation.fromNamespaceAndPath(MOD_ID, "ore_tin"));
BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
        GenerationStep.Decoration.UNDERGROUND_ORES, ORE_TIN);
BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_FOREST),
        MobCategory.CREATURE, ModEntities.MOTH, 12, 1, 3);
```
Yarn names: `RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(MOD_ID, "ore_tin"))`.
Fabric 1.20.1: `new ResourceLocation(MOD_ID, "ore_tin")` / `new Identifier(MOD_ID, "ore_tin")`.
The placed feature JSON itself is the same on every loader.

### Choosing biomes
- Use tags (`#minecraft:is_forest`, `#minecraft:is_mountain`,
  `#c:...` common tags), and make your own tag for anything specific, so
  packmakers can change it.
- `#minecraft:is_overworld` only for things that really belong everywhere
  (a common ore). A mob or plant in every biome is an AI tell.
- Mob weights: vanilla creature weights are 5-12 per animal, monsters 100 for
  zombie/skeleton/spider. A new passive mob at 10, a new hostile at 10-30, in
  2-5 fitting biomes. Never 100 for a new mob unless it replaces a vanilla one.

## Custom biomes

A biome JSON (`worldgen/biome/<id>.json`) is mostly identity: climate, colors,
sounds, mobs, features. Start from the vanilla biome it is closest to, of the
same game version, and change it.

```json
{
  "has_precipitation": true,
  "temperature": 0.6,
  "downfall": 0.7,
  "effects": {
    "sky_color": 7972607,
    "fog_color": 12638463,
    "water_color": 4159204,
    "water_fog_color": 329011,
    "grass_color": 7969893,
    "foliage_color": 6975545,
    "mood_sound": { "sound": "minecraft:ambient.cave", "tick_delay": 6000,
                    "block_search_extent": 8, "offset": 2.0 }
  },
  "spawners": { "creature": [ { "type": "minecraft:fox", "weight": 8, "minCount": 2, "maxCount": 4 } ],
                "monster": [], "ambient": [], "axolotls": [], "underground_water_creature": [],
                "water_creature": [], "water_ambient": [], "misc": [] },
  "spawn_costs": {},
  "carvers": { "air": [ "minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon" ] },
  "features": [ [], [], [], [], [], [], [], [], [], [], [] ]
}
```
(Shortened: copy the full `monster` list and the 11 feature lists from a
vanilla biome. `carvers` changed shape after 1.21.1, so copy from your version.)

### Identity rules
- **Colors agree**: grass and foliage colors are close to each other and to the
  leaves texture tint; water and water fog are the same hue, fog darker. Vanilla
  sky color follows temperature (warmer = paler); keep it unless the place is
  meant to feel wrong.
- **Saturation like vanilla**: vanilla grass sits around 40-60% saturation. A
  neon green or pure purple biome is the biome version of the "AI panel".
- **One or two native things**: a mob, a plant, a block on the surface (via
  surface rules), a sound. Not five.
- **Mob spawns that make sense**: keep the vanilla monster list (players expect
  zombies at night), add the native mob, remove what does not live there.
- **Decoration density**: compare to the closest vanilla biome; a forest has
  `trees_*` placed features and flowers, a wasteland has almost nothing.
- **Particles** (`effects.particle` with `probability`): ash and spores in
  vanilla use 0.00625-0.025. 0.1+ is a snow globe.
- **Names**: "Ashen Woods", "Fen", "Tin Hills". Not "Ethereal Crystal Expanse".

### Getting the biome into the overworld
Vanilla has no data-only way to add a biome to the overworld noise without
replacing `minecraft:overworld`'s biome source (which breaks other mods). Use
**TerraBlender** (Forge, NeoForge and Fabric): a `Region` with weight and
climate parameters, plus surface rules for the biome's top block. Keep the
region weight low (1-3) and the climate slot next to the vanilla biome it
resembles, so it borders things that make sense.
Fabric API has `NetherBiomes` and `TheEndBiomes` for those dimensions only.

## Dimensions

Two files, both data-driven on all loaders:

`dimension_type/<id>.json` (physics and light):
```json
{
  "ultrawarm": false, "natural": false, "piglin_safe": false,
  "coordinate_scale": 1.0, "has_skylight": false, "has_ceiling": true,
  "ambient_light": 0.05, "fixed_time": 18000,
  "monster_spawn_light_level": 0, "monster_spawn_block_light_limit": 0,
  "bed_works": false, "respawn_anchor_works": false, "has_raids": false,
  "min_y": 0, "height": 256, "logical_height": 256,
  "infiniburn": "#minecraft:infiniburn_overworld",
  "effects": "minecraft:the_nether"
}
```
`dimension/<id>.json` (generator):
```json
{ "type": "mymod:hollow",
  "generator": { "type": "minecraft:noise", "settings": "minecraft:caves",
    "biome_source": { "type": "minecraft:multi_noise", "biomes": [
      { "biome": "mymod:ashen_woods", "parameters": { "temperature": 0.2, "humidity": 0,
        "continentalness": 0, "erosion": 0, "weirdness": 0, "depth": 0, "offset": 0 } },
      { "biome": "mymod:hollow_fen",  "parameters": { "temperature": -0.4, "humidity": 0.5,
        "continentalness": 0, "erosion": 0, "weirdness": 0, "depth": 0, "offset": 0 } } ] } } }
```
- `monster_spawn_light_level` takes an int or an int provider; the provider
  format differs between 1.20.1 and 1.21.1 (see `version-differences.md`).
- Reuse vanilla `noise_settings` (`overworld`, `caves`, `floating_islands`,
  `nether`, `end`, `amplified`) before writing your own; custom density
  functions are a big job.
- `effects`: `minecraft:overworld`, `the_nether` or `the_end` sky/fog behavior.

### AI tells in dimensions
- A void with floating islands of one block, purple fog, glowing everything.
- `fixed_time` noon or midnight with no reason, no weather, no sounds.
- One biome, no structures, no mobs, nothing to do; or every mod mob at once.
- A portal frame of a single gold/obsidian-like block lit with a recolored
  Nether portal.
Hand-made: a reason to go (a resource, a structure, a boss), 2-4 biomes with
their own feel, a few structures from this skill, a way home, a portal with its
own small texture and sound.

### Travel code (short)
- Forge 1.20.1: `entity.changeDimension(level, ITeleporter)`.
- NeoForge / Fabric 1.21.1 (Mojang names): `entity.changeDimension(new DimensionTransition(level, pos, velocity, yRot, xRot, DimensionTransition.DO_NOTHING))`.
- Fabric 1.20.1: `FabricDimensions.teleport(entity, level, new PortalInfo(...))`.
Check against your mappings; these APIs moved in every version.
