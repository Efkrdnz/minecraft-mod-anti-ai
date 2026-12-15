# Blocks: tiling, repeats and ores

A block texture is never seen alone. It is seen as a wall of 50 copies, at a
distance, under smooth lighting. Design for the wall.

## Seamless tiling

- **Wrap everything.** Column 15 sits next to column 0 of the next block, row 15
  above row 0. A shape that crosses the right edge continues at the left edge
  (`examples/grids/slate_bricks.grid`: the brick that crosses the edge in courses 2
  and 4).
- **No edge treatment by default.** No darker rim, no lighter rim, no vignette:
  each one draws a grid over the wall. Only framed blocks (machines, lamps,
  chiseled, crates) have a drawn border, and that border is a bevel.
- **Even brightness.** If the left half is darker than the right, the wall shows
  stripes. Keep the large-scale value flat; put contrast in small clumps.
- Check: `python scripts/tile_check.py <file or folder> --preview-dir /tmp/tiles`,
  then open the `_tiled.png` 3x3 previews. Use `--framed` for bordered blocks.

## Avoiding obvious repeats

- **No lone bright or dark specks.** One white pixel in a stone texture becomes a
  perfect dotted grid on a wall. Grow it into a 2-4 px clump or tone it down to the
  next shade. `tile_check.py` counts these.
- **Spread detail evenly**, not one big feature in one corner (a big crack in the
  top-left repeats every 16 px and reads as wallpaper).
- **Low contrast for natural blocks.** Stone, dirt, sand: steps of about 20 in
  value. High contrast is for ores and for focal blocks.
- **Variants instead of more detail.** Two or three textures of the same block
  picked at random in the blockstate break a repeat better than more pixels in one
  texture. Random rotation (`"y": 90` etc.) works only for textures whose shading
  has no direction (sand-like tops, gravel). Do not random-rotate a texture lit from
  the top-left: the light would jump around. See `references/models-and-blockstates.md`.
- **Bricks**: vary only a few bricks (a chip, a missing highlight, one slightly
  darker brick). All-identical bricks look generated; every brick different looks
  noisy.

## Faces: top, side, bottom

- Logs, pillars, crates, machines: decide which faces differ (`cube_column`:
  `end` + `side`; `cube_bottom_top`: `top` + `bottom` + `side`; `orientable`:
  `front` + `side` + `top`).
- **Side textures are lit from the top-left like items** (vanilla habit), top
  textures from the top-left as seen from above.
- Grass-like blocks: the side has the top material hanging over the first 2-4
  rows, with an uneven lower edge. Mossy/snowy variants work the same way.
- Bottom faces can be plainer: the player rarely sees them.

## Ores on vanilla stone and deepslate

Ores live in a world of vanilla stone and deepslate. Players notice an ore whose
base doesn't match the stone around it.

1. **Draw your own base in vanilla's habits** (do not copy vanilla's PNG into the
   mod): gray stone with soft lumps; deepslate darker and cooler, with horizontal
   layer streaks. Match vanilla's average value and contrast so the ore block does
   not stand out as a lighter or darker square in a cave wall. Ramps: the stone
   rows in `references/materials.md`.
2. **Ore clusters, not dots**: 3-5 clusters of 3-8 px each. Each cluster is lit:
   lightest pixel top-left, darkest bottom-right, so it reads as a lump of mineral
   pushing out of the rock.
3. **Keep 1 px of stone around each cluster** and away from the texture edges, so
   clusters never merge across a tiling seam.
4. **The ore's colors must not exist in the base**: the player's eye finds the ore
   by hue. Pick an ore ramp whose mid shade is clearly away from gray (or, for
   gray metals like tin, lighter and bluer than the stone).
5. **Deepslate variant**: same cluster layout and ore ramp, new base
   (`examples/grids/deepslate_tin_ore.grid`). On the darker base the ore's darkest
   shade has less contrast; if clusters get lost, lighten the ore's dark shade
   one step for the deepslate version only.
6. **Other bases** (nether rack, end stone, your own dimension's stone): same
   recipe, new base drawn in that block's habits.
7. **Raw ore item and raw block**: the raw item is a rough nugget silhouette in
   the ore ramp with a bit of base stone stuck to it; the raw block is a tiling
   texture of fused nuggets, no stone. Ingot and storage block follow the metal
   recipe.

AI does: random dots in a saturated color sprinkled per pixel over flat gray; a
gradient glow around each dot; the same ore texture used on deepslate.

## Storage blocks (block of ingots or gems)

- Framed tiles are fine here (vanilla habit): a bevel border plus a center pattern
  showing stacked ingots or a large cut face.
- Use the same ramp as the item, slightly darker overall, so the block does not
  look like a light source.

## Transparent and cutout blocks

- Glass: a frame (1-2 px, bevel) plus 1-3 short diagonal streaks inside; the inside
  transparent or one translucent color. Translucent only on purpose, and then set
  the render type to translucent.
- Leaves, grates, chains: cutout (fully opaque or fully transparent pixels), render
  type cutout or cutout_mipped. Never semi-transparent edges.
- Render type: Forge/NeoForge: `"render_type": "minecraft:cutout"` in the block
  model JSON. Fabric: `BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout())`
  in the client initializer (Yarn name: `RenderLayer.getCutout()`).
