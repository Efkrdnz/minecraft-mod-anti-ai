# Before / after: items and blocks

The "after" textures are the `.grid` files in `grids/`, rendered into
`textures/item/` and `textures/block/`, with enlarged previews in `previews/`.

Picture version: `before-after/compare.png` (every example, AI default next to
hand-made, items on a dark slot and a light background, blocks as a wall) and
`before-after/compare_walls.png` (block walls, larger). The AI versions are real
PNGs made by `before-after/make_compare.py` the way AI code usually makes them;
both sides are checked with `texture_lint.py` and `tile_check.py` and the warning
count is printed under each. Texture-scale mockups, not in-game screenshots.

---

## 1. An ore

### Before (AI default)
```java
// generated at build time or in a data generator - do not ship this
BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
Random r = new Random(42);
for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) {
    int g = 110 + r.nextInt(40);                       // gray noise "stone"
    img.setRGB(x, y, 0xFF000000 | g << 16 | g << 8 | g);
    if (r.nextFloat() < 0.12f) img.setRGB(x, y, 0xFF5EE0FF); // cyan dots = ore
}
```
Problems: about 40 grays (static on the screen), single-pixel ore dots in one
flat color with no light, no deepslate version, does not match the stone around it
in a cave. `texture_lint.py` flags the color count, near-duplicates and gradient
runs; `tile_check.py` flags it as noise.

### After (hand-made)
`grids/tin_ore.grid`: 4-shade stone base with soft lumps, 4 ore clusters of 4-7 px,
each with a light pixel top-left and a dark pixel bottom-right, 1 px of stone
around each. `grids/deepslate_tin_ore.grid`: same clusters and ore ramp on a
layered deepslate base. 8 colors each.

---

## 2. A sword set in two tiers

### Before (AI default)
- Tier 1 drawn as a straight vertical sword centered in the square, flat fill,
  `#000000` outline, a white stripe down the middle.
- Tier 2 = tier 1 with `hue += 180`.
- Both on `item/generated`, so they are held flat.

### After (hand-made)
- `grids/bronze_sword.grid`: 45° blade with a 3-px core (light edge, mid, dark
  edge), one outline pixel per row per side in dark bronze-brown, wooden grip,
  bronze guard and pommel.
- `grids/cobalt_sword.grid`: same tip, angle, grip and pommel. Upgrades: colder,
  brighter blade ramp, 2 extra-bright pixels near the tip, a longer gold guard,
  one gem pixel. You can tell the tiers apart in the hotbar and still see they
  are one set.
- Both on `item/handheld` (`references/models-and-blockstates.md`).

---

## 3. A tiling block

### Before (AI default)
```java
// bricks with a fill loop
for (int row = 0; row < 4; row++)
    for (int col = 0; col < 2; col++)
        fillRect(img, col * 8, row * 4, 7, 3, 0xFF707080);   // flat bricks
// then: darken the outer 1 px ring "for depth"
```
Problems: identical flat bricks, no offset between courses, a dark ring around the
tile that draws a grid on every wall.

### After (hand-made)
`grids/slate_bricks.grid`: running bond (every other course offset by 4 px), each
brick lit top-left and shaded bottom-right, mortar in the darkest cool shade, the
brick that crosses the right edge continues at column 0, a few bricks with a corner
highlight and two small chips so the wall does not look stamped. See
`previews/slate_bricks_tiled.png`.

---

## 4. A glowing animated block

### Before (AI default)
- 32 frames of scrolling Perlin noise in purple, `interpolate: true`.
- A soft semi-transparent halo baked around the rune.
- Whole block emissive, `Math.sin` alpha pulse in a block entity renderer.

### After (hand-made)
`grids/rune_stone.grid`: a carved stone face drawn once, a rune with a groove
shadow on its upper-left side. 3 frames where only the rune changes (dim, mid,
bright), played as `[0, 1, 2, 1]` with `frametime` 8 and `interpolate: false`
(`textures/block/rune_stone.png.mcmeta`). If it must glow in the dark: a light level
on the block, or an emissive overlay of just the rune pixels
(`references/animation-and-emissive.md`).
