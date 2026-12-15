# Item models, block models, blockstates

Paths below are for 1.20.1 and 1.21.1 (Forge, NeoForge, Fabric alike).
`mymod` = your mod id. Texture references never include `textures/` or `.png`.

```
assets/mymod/
  blockstates/tin_ore.json
  models/block/tin_ore.json
  models/item/tin_ore.json        (block item)
  models/item/tin_ingot.json
  textures/block/tin_ore.png
  textures/item/tin_ingot.png
```

From 1.21.4 on, items also need an item model definition in
`assets/mymod/items/<id>.json` (`{"model": {"type": "minecraft:model", "model": "mymod:item/tin_ingot"}}`).
Not needed on 1.20.1 or 1.21.1.

## Item models

Flat item (ingots, gems, food):
```json
{ "parent": "minecraft:item/generated", "textures": { "layer0": "mymod:item/tin_ingot" } }
```

Tool or weapon (held at the vanilla tool angle):
```json
{ "parent": "minecraft:item/handheld", "textures": { "layer0": "mymod:item/bronze_sword" } }
```

Two layers (second layer tinted in code by an item color handler):
```json
{
  "parent": "minecraft:item/generated",
  "textures": { "layer0": "mymod:item/flask", "layer1": "mymod:item/flask_liquid" }
}
```
`layer0` gets tint index 0, `layer1` tint index 1. Draw tinted layers in grays.

Block item (uses the block model):
```json
{ "parent": "mymod:block/tin_ore" }
```

## Block models

Same texture on all six faces:
```json
{ "parent": "minecraft:block/cube_all", "textures": { "all": "mymod:block/tin_ore" } }
```

Logs and pillars (`end` = top and bottom, `side` = the four sides):
```json
{
  "parent": "minecraft:block/cube_column",
  "textures": { "end": "mymod:block/ashwood_log_top", "side": "mymod:block/ashwood_log" }
}
```

Different top, bottom and side:
```json
{
  "parent": "minecraft:block/cube_bottom_top",
  "textures": {
    "top": "mymod:block/mossy_slate_top",
    "bottom": "mymod:block/slate",
    "side": "mymod:block/mossy_slate_side"
  }
}
```

Machine with a front (furnace habit):
```json
{
  "parent": "minecraft:block/orientable",
  "textures": {
    "front": "mymod:block/press_front",
    "side": "mymod:block/press_side",
    "top": "mymod:block/press_top"
  }
}
```

Cutout block (Forge 1.19+ and NeoForge read this key; on Fabric set the render
layer in code instead, see `references/blocks-tiling-and-ores.md`):
```json
{
  "parent": "minecraft:block/cube_all",
  "render_type": "minecraft:cutout",
  "textures": { "all": "mymod:block/iron_grate" }
}
```

## Blockstates

Single model:
```json
{ "variants": { "": { "model": "mymod:block/tin_ore" } } }
```

Random variants to break repeats (weights optional, default 1):
```json
{
  "variants": {
    "": [
      { "model": "mymod:block/slate_bricks" },
      { "model": "mymod:block/slate_bricks_cracked_a", "weight": 1 },
      { "model": "mymod:block/slate_bricks", "y": 180 }
    ]
  }
}
```
Only rotate (`"y"`) when the texture's lighting has no direction, or when the
rotation only affects faces where it does not show (rotating `y` 180 swaps which
side face is where, it does not rotate the side textures themselves; it does
rotate the top face).

Pillar with an axis (needs the block to be a rotated pillar block):
```json
{
  "variants": {
    "axis=y": { "model": "mymod:block/ashwood_log" },
    "axis=z": { "model": "mymod:block/ashwood_log", "x": 90 },
    "axis=x": { "model": "mymod:block/ashwood_log", "x": 90, "y": 90 }
  }
}
```

Facing machine:
```json
{
  "variants": {
    "facing=north": { "model": "mymod:block/press" },
    "facing=east":  { "model": "mymod:block/press", "y": 90 },
    "facing=south": { "model": "mymod:block/press", "y": 180 },
    "facing=west":  { "model": "mymod:block/press", "y": 270 }
  }
}
```

## Common AI mistakes in JSON

- Tools on `item/generated` (held flat like a stick): use `item/handheld`.
- Texture paths with `textures/` or `.png`, or the wrong folder (`blocks/`, `items/`
  are pre-1.13 names).
- A full custom element model for a plain cube: use `cube_all`/`cube_column`.
- A random-rotated blockstate on a top-left-lit texture (light jumps per block).
- No render type on a texture with holes (holes render black).
- A block item with its own flat texture when the block model would do.
