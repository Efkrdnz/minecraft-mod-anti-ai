# Loot that fits the place

## Think like the people who lived there

Before writing a table, answer: who used this place, what did they own, what
was left after it was abandoned or looted, how dangerous is it to reach?

| Place | Fits | Does not fit |
|---|---|---|
| Woodcutter's lodge | logs, saplings, stone axe, bread, leather | diamonds, enchanted books |
| Ruined watchtower | arrows, a bow, iron nuggets, a map, torches, rotten flesh | netherite, totems |
| Abandoned mine office | raw ores, iron ingots (few), rails, a pickaxe, TNT (rare) | golden apples |
| Arcane library | books, paper, lapis, ink sacs, one low enchanted book | stacks of diamonds |
| Deep, guarded vault | one or two strong items, gold, a mod unique | 10 identical gear sets |

Rules:
- **Danger and distance pay.** Surface huts: common items. Guarded or deep:
  better. Endgame (netherite, elytra, totems, enchanted golden apples, Mending)
  only where vanilla puts things like that, or nowhere.
- **Mostly common, a little rare.** Use weights: commons 10-20, uncommon 3-6,
  rare 1. Two to five pools, each with a reason (supplies, valuables, story item).
- **Small stacks.** `set_count` 1-3 for valuables, 2-8 for supplies. 64 of anything
  is a tell.
- **Some empty slots.** 3-6 rolls in a chest of 27 slots, not 15. An `empty`
  entry with weight is fine.
- **A story item now and then**: a map, a written book, a named item, a mod
  item that only drops here. This is what players remember.
- **Do not change vanilla tables wholesale.** Add one or two entries through a
  loot modifier, at low weight.

## Example (1.21.1, `data/mymod/loot_table/chests/ruined_watchtower.json`)

```json
{
  "type": "minecraft:chest",
  "pools": [
    { "rolls": { "type": "minecraft:uniform", "min": 2, "max": 4 },
      "entries": [
        { "type": "minecraft:item", "name": "minecraft:arrow", "weight": 15,
          "functions": [ { "function": "minecraft:set_count",
                           "count": { "type": "minecraft:uniform", "min": 2, "max": 8 } } ] },
        { "type": "minecraft:item", "name": "minecraft:torch", "weight": 10,
          "functions": [ { "function": "minecraft:set_count",
                           "count": { "type": "minecraft:uniform", "min": 1, "max": 4 } } ] },
        { "type": "minecraft:item", "name": "minecraft:bread", "weight": 8 },
        { "type": "minecraft:item", "name": "minecraft:iron_nugget", "weight": 6,
          "functions": [ { "function": "minecraft:set_count",
                           "count": { "type": "minecraft:uniform", "min": 2, "max": 7 } } ] },
        { "type": "minecraft:empty", "weight": 6 } ] },
    { "rolls": 1,
      "entries": [
        { "type": "minecraft:item", "name": "minecraft:bow", "weight": 3,
          "functions": [ { "function": "minecraft:set_damage",
                           "damage": { "type": "minecraft:uniform", "min": 0.3, "max": 0.8 } } ] },
        { "type": "minecraft:item", "name": "minecraft:map", "weight": 2 },
        { "type": "minecraft:item", "name": "minecraft:spyglass", "weight": 1 },
        { "type": "minecraft:empty", "weight": 8 } ] }
  ]
}
```
Damaged gear (`set_damage`) says "someone used this". So do a few nuggets
instead of ingots.

## Version differences in loot JSON

| | 1.20.1 | 1.21.1 |
|---|---|---|
| Folder | `loot_tables/` | `loot_table/` |
| Random enchant | `enchant_randomly` with `"enchantments": ["minecraft:sharpness"]` | `enchant_randomly` with `"options": "#minecraft:on_random_loot"` or a list |
| Enchant with levels | `"treasure": true` | `"options": "#minecraft:on_random_loot"` (treasure is a tag now) |
| Item data | `set_nbt` | `set_components` |
| Silk touch check | `match_tool` → `"predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", ...}]}` | `match_tool` → `"predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", ...}]}}` |

Ore block drops: copy the vanilla `iron_ore` (or `copper_ore`) block loot table
from the same version and change the item names. Fortune uses
`apply_bonus` with `ore_drops` in both versions. Or use datagen
(`BlockLootSubProvider.createOreDrop`).

## Putting loot into structures

- **Chest in the NBT** with a `LootTable` tag: set it with
  `/data merge block ~ ~ ~ {LootTable:"mymod:chests/ruined_watchtower"}` before
  saving the piece, or let a `rule` processor add it.
- **Archaeology**: suspicious sand/gravel via a `rule` processor with
  `"block_entity_modifier": {"type": "minecraft:append_loot", "loot_table": "mymod:archaeology/ruined_watchtower"}`,
  limited with `capped` to a few blocks per piece (vanilla trail ruins do this).
- **Barrels, pots, item frames**: vary containers; not every structure needs a chest.
- Never fill a chest's `Items` in the NBT: fixed loot is the same in every copy.

## Adding to vanilla chests

- **Forge 1.20.1**: global loot modifier. List it in
  `data/forge/loot_modifiers/global_loot_modifiers.json`
  (`{"replace": false, "entries": ["mymod:tin_in_mineshafts"]}`), write
  `data/mymod/loot_modifiers/tin_in_mineshafts.json` with your registered
  modifier type and a `forge:loot_table_id` condition.
- **NeoForge 1.21.1**: same idea, `data/neoforge/loot_modifiers/global_loot_modifiers.json`
  and `neoforge:loot_table_id`. Recent NeoForge also ships a ready
  `neoforge:add_table` modifier that rolls an extra table; check your version.
- **Fabric**: `LootTableEvents.MODIFY`. 1.20.1 gives the table id as a
  `ResourceLocation`/`Identifier`; 1.21.1 gives a `ResourceKey<LootTable>` and a
  registry lookup. Only touch tables where `source.isBuiltin()`, so data packs
  that replace the table win.
- Add a low-weight pool, do not replace existing pools.
