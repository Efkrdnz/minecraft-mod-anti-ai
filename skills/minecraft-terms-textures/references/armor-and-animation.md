# Armor, palettes, animation and glow

## Contents
Texel density · Box UV continuity · Value blocks · Trim-friendly area ·
Palette swap · Paletted permutations · Dyeable layer · Flipbook animation ·
Frame hold and ping-pong · Interpolation · Emissive mask · Placeholder art

## Texel density (doku yoğunluğu, piksel yoğunluğu) `general`
- Full entry: `../minecraft-terms-models-rendering/references/blockbench-and-uv.md`. For armor it means 64x32 layers, 1 texture pixel per model unit, not a 128x sheet. A scaled-up boss needs more model detail, not a finer texture.

## Box UV continuity (kutu UV sürekliliği) `minecraft`
- **Meaning**: lines painted on one side of a cube go on at the same height on the next side.
- **Changes**: belts and plate edges wrap around the body. AI paints the front and leaves sides and back blank or unrelated.
- **Prompt**: `Belt at rows 26-27 on the front, both sides and the back, meeting at every corner. Paint order: front, sides, back, top, bottom.`
- **In Minecraft**: on an armor layer the four side faces lie in one strip: side, front, side, back. Pixel map: `minecraft-armor-wearables`.
- **Overuse**: not every detail needs to wrap; a chest emblem stays on the front.

## Value blocks, squint test (değer blokları, göz kısma testi) `general`
- **Meaning**: the big light and dark areas left when you squint or view from far away.
- **Changes**: an armor set is recognised at 20 blocks. Replaces busy detail that turns into gray mush.
- **Prompt**: `Squint test: shrink the front view to 8x16 px. The set must read as 3 value blocks: light helmet, dark chest, mid legs. If they merge, change values, not detail.`
- **In Minecraft**: test on Steve, Alex and a dark skin, in F5, by day and in a cave.
- **Overuse**: camouflage or shadow armor may break this on purpose.

## Trim-friendly area (süslemeye uygun sakin alan) `minecraft`
- **Meaning**: quiet parts of the armor where a vanilla trim pattern can be seen.
- **Changes**: the armor works with a feature players love. AI fills all the space or forgets trims.
- **Prompt**: `Leave chest centre, helmet sides and shin fronts in 1-2 mid shades so trims stay readable. Test with a gold and a netherite trim.`
- **In Minecraft**: add the pieces to `minecraft:trimmable_armor`. Vanilla armor model only; GeckoLib armor has no trims by itself.
- **Overuse**: a unique boss set can skip trims, if you leave it out of the tag.

## Palette swap (palet değişimi) `general`
- **Meaning**: exchanging each color of a finished drawing for one from another palette, shade by shade.
- **Changes**: real variants (wood types, team colors) with proper hue-shifted ramps. Not the same as a **hue rotation**, which turns all colors by one angle and gives the cheap recolor look.
- **Prompt**: `Make 4 wood variants by palette swap: write a separate hand-picked 5-shade ramp for each and map shade to shade. No hue slider. Then change 3-6 structure pixels per variant.`
- **In Minecraft**: change the palette lines of a `.grid` file and render again with `pixelgrid.py`.
- **Overuse**: an ore, gem or tier made only by palette swap still looks like a recolor. Never swap a vanilla texture and call it yours.

## Paletted permutations (paletle çoğaltma) `minecraft`
- **Meaning**: the game builds sprites itself from one key-colored texture plus small palette images. Armor trims work this way.
- **Changes**: 10 materials from one drawing, and new materials cost one tiny file. Replaces dozens of exported PNGs.
- **Prompt**: `Draw the pattern using only the 8 grays of trim_palette.png. Add it to the armor_trims atlas with paletted_permutations, and add a darker palette for use on armor of the same material.`
- **In Minecraft**: atlas source `paletted_permutations` with `textures`, `palette_key`, `permutations`; since 1.19.3. Colors that are not in the key stay unchanged. In 1.20.1 and 1.21.1, trims on armor use `atlases/armor_trims.json` and icons use `atlases/blocks.json`. Much later versions moved both.
- **Overuse**: overkill for 2 variants.

## Dyeable layer (boyanabilir katman) `minecraft`
- **Meaning**: the light-gray part of armor that takes the dye color, with a second layer for parts that keep theirs.
- **Changes**: every dye looks good. Replaces dyeing a texture that is already brown.
- **Prompt**: `Dyed layer in 4 light grays, darkest #7a7a7a. Buckles and rivets in the undyed overlay. Preview with white, black, red and lime dye.`
- **In Minecraft**: 1.20.1 `DyeableLeatherItem`; 1.21.1 the `minecraft:dyed_color` component and the `#minecraft:dyeable` tag. Steps: `minecraft-armor-wearables`.
- **Overuse**: dyeable metal looks painted. Keep it for cloth and leather.

## Flipbook animation, .mcmeta (kare kare doku animasyonu) `minecraft`
- **Meaning**: frames stacked in one PNG, played by an `animation` block in `<name>.png.mcmeta`.
- **Changes**: movement is drawn. Replaces rotating or fading the texture in code.
- **Prompt**: `4-frame vertical strip (16x64), frametime 6 ticks. Only the 8 ember pixels change; the stone is identical in every frame.`
- **In Minecraft**: `frametime` is in ticks (20 = 1 second), default 1. Vanilla values: sea lantern 5, lantern 8, magma 8. The same on all three loaders.
- **Overuse**: all copies play in sync, so a strong flash on a common block makes the whole wall blink.

## Frame hold and ping-pong loop (kare bekletme, ileri geri döngü) `general`
- **Meaning**: some frames stay longer than others; ping-pong plays the frames forward and then back (0, 1, 2, 1).
- **Changes**: gives rhythm (rest, then a short event) and a smooth loop from 3 drawings. Replaces 30 generated frames at one speed.
- **Prompt**: `Rune: 3 drawn frames (dim, mid, bright) played dim, mid, bright, mid. Hold the dim frame 50 ticks, the others 3-4: {"index": 0, "time": 50} in the frames list.`
- **In Minecraft**: entries in `frames` can be a number or `{"index": n, "time": ticks}`.
- **Overuse**: fire, water and smoke move one way; played backwards they look wrong. More on timing: `minecraft-terms-animation`.

## Interpolation (kareler arası yumuşatma) `minecraft`
- **Meaning**: the game blends from one frame to the next.
- **Changes**: right for slow color changes, wrong for moving shapes, which smear. AI turns it on everywhere.
- **Prompt**: `interpolate: false, because the sparks move. Use true only on the slow lava glow, where the shapes stay in place.`
- **In Minecraft**: default is false. Vanilla magma (3 frames of 8 ticks) and prismarine (300 ticks per frame) use true; sea lantern does not. It only has an effect when `frametime` is above 1.
- **Overuse**: blended in-between colors leave the palette and look airbrushed.

## Emissive mask, glowmask (parlama maskesi) `general`
- Renderer side and version differences: `../minecraft-terms-models-rendering/references/render-types-and-light.md` (Emissive mask, Emissive). Drawing side: `Glowmask: copy the texture, keep only the 6 rune pixels, everything else transparent. No soft ring. The same pixels are already the brightest in the base texture.` Aim for under 5% of the surface.

## Placeholder art, programmer art (geçici çizim, programcı çizimi) `general`
- **Meaning**: art made only so the game can be tested. In Minecraft, "Programmer Art" is also the name of the old default textures from before 1.14.
- **Changes**: the unfinished texture is marked as such and gets replaced. AI presents its first draft as final.
- **Prompt**: `Mark every texture you made as placeholder or final in TEXTURES.md, with one line on what an artist should improve first.`
- **In Minecraft**: name the reference style: "modern default (1.14+) look" or "Programmer Art look". They differ in noise and contrast.
- **Overuse**: "placeholder" is no excuse to skip silhouette and palette.
