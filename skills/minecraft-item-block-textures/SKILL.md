---
name: minecraft-item-block-textures
description: Use when a Minecraft mod (any loader or version) needs item or block textures - ingots, gems, tools, weapons, armor icons, food, ores, stone, planks, bricks, machines, crystals, animated or glowing blocks - or their item model, block model or blockstate JSON. Gives material recipes, hue-shifted ramps, outline and silhouette rules, seamless tiling, ores on vanilla stone and deepslate, tool and tier families, .mcmeta animation and sparing emissive layers, so textures look hand-drawn instead of noise-filled, gradient-shaded or recolored.
---

# Item and block textures, the hand-made way

This skill is the "what to draw" layer on top of `minecraft-pixel-art`, which covers
"how to draw" (the `.grid` format, `pixelgrid.py`, `texture_lint.py`). Load both.
For a mod-wide look (rustic, arcane, tech...), also load `minecraft-art-styles`.

## Why AI item and block textures look AI-made

| AI default | What a player sees |
|---|---|
| Texture filled with `Random`/Perlin noise per pixel | Static, TV snow. Stone with 140 colors. Repeats as a visible grid on a wall. |
| Soft gradient from one corner to the other | Airbrushed plastic; a seam every 16 px when tiled. |
| Image-model output downscaled to 16x16 | Mushy edges, semi-transparent fringe, 90+ near-identical colors. |
| Recolored vanilla (hue-rotated diamond sword) | "Ruby sword" that is a pink diamond sword. Players spot it instantly. |
| Pillow shading: dark rim all round, light blob in the middle | Every item looks inflated; no light direction. |
| `#000000` outline, one flat fill, one white highlight | Clip-art, not Minecraft. |
| Glow drawn as a soft halo of fading alpha around the item | Blurry square around the item in the hotbar; breaks on dark and light backgrounds. |
| Each tier a different shape, or the same sprite tinted | Tool sets that don't read as a set, or tiers you can't tell apart. |
| Every block face the same texture, ore dots on a flat gray | A cube with a sticker on it. |

## What hand-made mods do (the rules)

1. **16x16, hard alpha, 4-10 colors per item, 3-5 shades per material.** Blocks may
   use a few more because they cover large areas, but still small ramps in clumps.
2. **Hue-shifted ramps.** Shadows move toward blue/purple, lights toward yellow.
   Check a ramp with `scripts/ramp_check.py` before drawing with it.
3. **Light from the top-left**, on every item and on every block face. Highlights on
   top-left edges, shadow on bottom-right edges. Never a centered blob.
4. **Items get an outline, blocks don't.** Item outline = darkest shade of the item's
   own ramp (dark brown for wood, dark navy for blue metal), 1 px, 8-connected on
   diagonals. Blocks have no outline: they tile, and a dark ring would draw a grid.
   Details: `references/items-and-tool-sets.md`.
5. **Silhouette first.** Fill the shape with one flat color and look at it at 1x
   (actual 16x16). If you can't tell what it is, fix the shape before shading.
6. **Materials have structure, not noise.** Metal = big flat planes and one sharp
   highlight. Gem = facets. Wood = grain lines along the length. Stone = soft lumps.
   Cloth = weave or folds. Recipes: `references/materials.md`.
7. **Blocks tile.** Shapes continue across the edge or there is a deliberate
   border. No lone bright speck (it becomes a dotted grid on a wall). Check with
   `scripts/tile_check.py`. Ores sit on a stone or deepslate base drawn in vanilla's
   habits, in clusters. Details: `references/blocks-tiling-and-ores.md`.
8. **Sets share a skeleton, tiers change material.** One silhouette per tool type
   for the whole mod; tiers swap the ramp and add small, visible upgrades.
9. **Animation by frames**, 2-8 frames, `interpolate: false` unless it is a slow
   liquid or a soft pulse. **Emissive only on the 1-6 pixels that truly glow**
   (eyes, runes, a crystal core). `references/animation-and-emissive.md`.
10. **JSON follows vanilla parents** (`item/generated`, `item/handheld`,
    `block/cube_all`, `cube_column`...), with random-rotation or weighted variants
    to break repeats where the texture allows it. `references/models-and-blockstates.md`.

## Workflow

1. **Name the material and the job**: "tin ingot, item", "tin ore, block, stone and
   deepslate variants", "cobalt sword, tier 2 of the sword family".
2. **Pick the ramps** (`references/materials.md`, or the mod's style sheet in
   `minecraft-art-styles`). Write the hex codes down. Run
   `python scripts/ramp_check.py "#.. #.. #.. #.."`.
3. **Silhouette** (items) or **base pattern** (blocks) as a `.grid`, flat colors.
4. **Shade** with the ramp: light top-left, clusters of 2-4 px, highlight pixels last
   (1-3 per item).
5. **Render and look**: `python ../minecraft-pixel-art/scripts/pixelgrid.py my.grid
   -o <assets>/textures/item/my`, then the same with `-o /tmp/prev/my --preview 16`
   and open the preview (keep previews out of the assets folder).
6. **Lint**: `python ../minecraft-pixel-art/scripts/texture_lint.py <assets>/textures`.
   Blocks also: `python scripts/tile_check.py <assets>/textures/block --preview-dir /tmp/tiles`
   and open the 3x3 previews.
7. **Write the JSON** (model, blockstate, item model) from the templates.
8. **Tell the user** which textures are your placeholders and would gain from a
   human pass in Aseprite, LibreSprite, Pixelorama or Blockbench.

MCreator users: draw the PNG the same way, then import it as an item/block texture;
pick "item/handheld" style ("Tool" item render) for tools, "Normal" for other items,
and set the block's render type (cutout for holes, translucent only for glass-like).

## Art-style variants (short)

Each style is fully described in `minecraft-art-styles`; this is what changes on
items and blocks. More detail per material in `references/style-variants.md`.

| Style | Items | Blocks |
|---|---|---|
| Vanilla-faithful | Vanilla ramp lengths, simple shapes, one highlight | Soft lumps, low contrast, no borders |
| Rustic wood-and-iron | Brown-black outlines, iron bands, rivets as 1 px | Planks, iron straps, worn corners |
| Arcane / runic | Cool stone + one glow hue, rune pixels as accent | Carved runes, framed faces, slow 3-4 frame glow |
| Tech / industrial | Hard planes, bolts, a 1-2 px status light | Panels with bevel borders, grilles, vents, `--framed` |
| Nature / organic | Leaf and bark ramps, irregular outlines, no straight edges | Moss creeping over stone, roots, tiling clumps |
| Dark / eldritch | Desaturated purples and bone, a single sick accent | Veins, flesh-stone mix, slow animated pulse by frames |

## Examples (in `examples/`)

All drawn as `.grid` files, rendered with `pixelgrid.py`, and passing `texture_lint.py`
and `tile_check.py`:

| Grid | Texture | Shows |
|---|---|---|
| `grids/tin_ore.grid` | block | ore clusters on a hand-drawn stone base |
| `grids/deepslate_tin_ore.grid` | block | same ore on a deepslate-style layered base |
| `grids/tin_ingot.grid` | item | metal planes, selective outline |
| `grids/bronze_sword.grid` | item | tier 1 of a sword family |
| `grids/cobalt_sword.grid` | item | tier 2: same skeleton, new ramp, small upgrades |
| `grids/slate_bricks.grid` | block | seamless running-bond bricks with variation |
| `grids/rune_stone.grid` | block | 3 frames played as 0,1,2,1 by `.mcmeta` |

Rendered PNGs are in `examples/textures/{item,block}/`, enlarged previews and 3x3
tilings in `examples/previews/`. `examples/before-after.md` walks through the AI
version and the hand-made version of an ore, a sword set, a tiling block and a
glowing block; `examples/before-after/compare.png` shows all of them side by side
(rebuild with `python examples/before-after/make_compare.py`).

## Scripts

- `scripts/ramp_check.py`: step contrast, hue shift direction, ramp length.
- `scripts/tile_check.py`: seams on the wrap, lone specks that repeat, noise, flat
  fills; writes 3x3 tiled previews.
- Uses `minecraft-pixel-art/scripts/pixelgrid.py` and `texture_lint.py` (not copied).

## Checklist (before calling textures done)

- [ ] 16x16 (or the mod's single chosen resolution), hard alpha, PNG RGBA.
- [ ] 4-10 colors per item; every ramp passes `ramp_check.py` (hue shift, steps > 12).
- [ ] Light comes from the top-left on every item and every block face.
- [ ] Items: 1 px outline in the item's own darkest shade, none in pure black.
      Blocks: no outline, unless the block is framed on purpose.
- [ ] Silhouette reads at 1x in the hotbar, on light and dark backgrounds.
- [ ] Material structure (planes, facets, grain, lumps, weave), not noise.
- [ ] Blocks: `tile_check.py` clean, 3x3 preview looked at; ores have stone and
      deepslate variants that sit on vanilla-like bases.
- [ ] Tool and armor sets share one skeleton; tiers differ in ramp plus 1-2
      visible upgrades, and can be told apart in the hotbar.
- [ ] Animations: 2-8 drawn frames, `.mcmeta` next to the PNG, `interpolate` off
      unless it is a liquid or slow pulse.
- [ ] Emissive: only the pixels that glow, never a soft halo.
- [ ] Models use vanilla parents; handheld for tools; render type set for cutout
      or translucent blocks.
- [ ] `texture_lint.py` passes, or each warning is explained.
- [ ] User told which textures are AI placeholders.
