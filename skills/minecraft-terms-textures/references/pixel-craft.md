# Pixel craft

Words for how the pixels themselves are placed. They name both the good habit and
the mistake, so they are also the best words for a review ("find the banding").

## Contents
Pixel cluster · Orphan pixel · Noise · Pixel-perfect line · Jaggies · Doubles ·
Banding · Pillow shading · Anti-aliasing · Colored outline · Selective outlining ·
Broken outline · Dithering · Directional dithering · Negative space · False lines ·
Mixels · Hard alpha

## Pixel cluster (piksel kümesi) `general`
- **Meaning**: a group of touching pixels of one color that forms a small flat shape.
- **Changes**: the surface looks drawn, not sprayed. The strongest single word against noisy AI textures.
- **Prompt**: `Shade only in clusters of 2-6 pixels with irregular L, S and bar shapes. At most 3 single pixels on the whole texture, and each must have a reason (glint, rivet, eye).`
- **In Minecraft**: on stone and dirt vary cluster size and spacing. Clusters may touch at corners; edge to edge they melt into one blob.
- **Overuse**: clusters all of the same size and spacing look like camouflage.

## Orphan pixel (yetim piksel, tek kalmış piksel) `general`
- **Meaning**: a single pixel with no neighbour of its own color.
- **Changes**: removing them makes a texture calm at once. Replaces the per-pixel random speckle.
- **Prompt**: `Do an orphan-pixel pass: list every pixel with no same-color neighbour (8 directions). Delete it, or grow it into a cluster, unless it is a glint, rivet or eye.`
- **In Minecraft**: on a tiling block one bright orphan becomes a dotted grid on the wall. `tile_check.py` in `minecraft-item-block-textures` counts them.
- **Overuse**: removing all of them can kill the glint that makes metal look like metal.

## Noise (gürültü, rastgele kumlanma) `general`
- **Meaning**: pixels that carry no information, usually random light and dark specks.
- **Changes**: naming it as banned stops the `Random`-filled texture. Every pixel then describes a crack, grain line or lump.
- **Prompt**: `No noise: no random per-pixel variation, no noise functions. For every group of pixels you add, say what it is (crack, chip, grain, lump). If you can't, leave the area flat.`
- **In Minecraft**: sand, gravel and concrete-powder-like blocks may look grainy, but still with clusters in 3-4 near shades.
- **Overuse**: a completely clean stone texture reads as plastic. The fix is structure, not flatness.

## Pixel-perfect line (piksel düzgün çizgi) `general`
- **Meaning**: a 1 px line with even steps and no extra corner pixels.
- **Changes**: blades, bows and handles look crisp. Replaces wobbling 1-2 px thick diagonals.
- **Prompt**: `Draw the shaft as a pixel-perfect 45 degree line: exactly one pixel per row per edge. For flatter angles use a regular run pattern (2-2-2 or 3-3-3), never 2-1-3-1.`
- **In Minecraft**: tools run at 45 degrees partly because that diagonal is always clean at 16x16. Aseprite's pencil has a "Pixel-perfect" option.
- **Overuse**: worn stone edges and torn cloth should not be perfectly regular.

## Jaggies (tırtık, basamaklanma) `general`
- **Meaning**: stair steps that break the flow of a line or curve because one run is too long, too short or out of place.
- **Changes**: curves look round. Replaces lumpy circles and bent blades.
- **Prompt**: `Fix the jaggies on the curve: run lengths must rise and fall smoothly, for example 4-2-1-1-2-4, with no single step out of order.`
- **In Minecraft**: check ring, shield, bow, orb and arc particle shapes at 1x.
- **Overuse**: smoothing them away with extra in-between colors gives blur. Move pixels first.

## Doubles (çift piksel, fazla köşe pikseli) `general`
- **Meaning**: extra pixels at the corners of a line that make it 2 px thick there.
- **Changes**: outlines get light and even. Automatic "outline every empty neighbour" passes always create doubles on diagonals.
- **Prompt**: `Remove doubles from the outline: on diagonals the outline steps corner to corner (8-connected), never as an L of three pixels.`
- **In Minecraft**: on a 16x16 sword, doubles eat a third of the blade's width.
- **Overuse**: a deliberate corner pixel can give a square object its weight.

## Banding (bantlaşma, bant çizgisi) `general`
- **Meaning**: rows of shades that line up along each other, so the same step runs beside an edge again and again and the pixel grid shows.
- **Changes**: shading follows the form, not the outline. Replaces parallel stripes from dark to light.
- **Prompt**: `No banding: shade borders must not run parallel to the outline or to each other for more than 3 pixels. Offset their ends and vary band width (1 to 3 px).`
- **In Minecraft**: most common on ingots, blades and armor plates where each shade becomes one neat stripe.
- **Overuse**: brushed, layered or woven materials have true parallel lines; break them, don't remove them.

## Pillow shading (yastık gölgeleme) `general`
- **Meaning**: dark all around the edge and light in the middle, with no light direction.
- **Changes**: banning it by name removes the puffy, inflated look. It is the most common AI shading mistake.
- **Prompt**: `No pillow shading. The lightest area touches the top-left edge; the bottom-right edge is the darkest; the centre is the midtone.`
- **In Minecraft**: also check buttons, food, gems and block faces. On a block it draws a grid across the wall.
- **Overuse**: a soft light in the middle is right only when the light truly comes from the viewer or from inside (lamp, furnace mouth).

## Anti-aliasing, manual (elle kenar yumuşatma, AA) `general`
- **Meaning**: placing a few in-between pixels by hand to soften a step inside the sprite.
- **Changes**: used on 2-4 spots it smooths a curve. Named with a limit, it stops tools from blurring every edge.
- **Prompt**: `No automatic anti-aliasing. Manual AA only inside the sprite, at most 4 pixels, using a shade that already exists in the ramp. No AA against the transparent background.`
- **In Minecraft**: Mojang's artist said the new default textures cut back on anti-aliasing to look crisper. At 16x16, "none" is usually the right amount.
- **Overuse**: everywhere it gives the smeared look of a downscaled image.

## Colored outline (renkli dış çizgi) `general`
- **Meaning**: the outline uses the darkest shade of the material beside it instead of black.
- **Changes**: the item sits in Minecraft's look. Replaces the `#000000` clip-art line.
- **Prompt**: `1 px outline in each part's own darkest shade: dark brown around the wood, dark navy around the steel. No #000000.`
- **In Minecraft**: for items only. Blocks get no outline, because it would draw a grid on walls.
- **Overuse**: an outline as light as the fill disappears on a gray slot. Keep it about 25 or more below the shadow shade.

## Selective outlining, selout (seçici dış çizgi) `general`
- **Meaning**: the outline changes along the edge. Today's common use: lighter where light hits, darker on the shadow side. Older pixel art guides use the word for smoothing an outline into a dark background, and call that a mistake.
- **Changes**: the item gets volume from its outline alone. Replaces a uniform line. Because the word has two meanings, always say what you want.
- **Prompt**: `Selective outline: on the top-left edges use the material's dark-mid shade, on the bottom-right edges its darkest shade. No semi-transparent pixels, no blending into the background.`
- **In Minecraft**: Blockbench's Minecraft style guide asks for the same: shade the outline to match the top-left light.
- **Overuse**: changing shade every pixel makes a dotted edge. 2-3 outline shades per item.

## Broken outline, lost edge (kesik dış çizgi) `general`
- **Meaning**: the outline stops for a pixel or two where the light is strongest or two parts merge.
- **Changes**: removes the "sticker" look. Replaces a closed contour around every inner part.
- **Prompt**: `Keep the outer outline closed, but drop the inner lines where blade and fuller meet: let the value change draw that edge.`
- **In Minecraft**: use it on inner lines. On the outer edge, gaps make items vanish on bright backgrounds.
- **Overuse**: more than 2 gaps at 16x16 look like missing pixels.

## Dithering (noktalama, dama desenli geçiş) `general`
- **Meaning**: mixing two colors in a pattern to suggest a third.
- **Changes**: mostly useful as a word to forbid. Checkerboard blending is a retro cliché that AI adds to look "pixel-art".
- **Prompt**: `No checkerboard dithering. If a transition needs help, add one shade to the ramp or interlock the two clusters like fingers, 2-3 px deep.`
- **In Minecraft**: from 10 blocks away a dithered face shimmers. Better kept for a fixed retro style.
- **Overuse**: any dither covering a quarter of a 16x16 face is a pattern of its own.

## Directional dithering (yönlü geçiş, damarlı geçiş) `minecraft`
- **Meaning**: a rough border made of short runs in one direction instead of a checkerboard. Resource pack artists call it linear dithering.
- **Changes**: gives wood grain, fur and layered stone a natural edge. Replaces both the checkerboard and the razor-straight stripe.
- **Prompt**: `Blend the two bark shades with horizontal-run edges: runs of 2-5 px that overlap by 1-2 px, all along the grain, no single pixels.`
- **In Minecraft**: use on planks, logs, deepslate-like stone, wool, hair. Keep plain edges on gems, honey, slime and polished metal.
- **Overuse**: on smooth materials it reads as dirt.

## Negative space, rest area (boş alan, dinlenme alanı) `general`
- **Meaning**: parts left flat on purpose so the detailed parts can be seen.
- **Changes**: the texture has a calm area and a focus. Replaces detail spread evenly over every pixel.
- **Prompt**: `Leave at least 50% of the face in the base shade. Put detail in 3-4 spots of different size; the rest is empty on purpose.`
- **In Minecraft**: matters most on blocks used in bulk and on armor chest plates, where trims need a quiet background.
- **Overuse**: one crack on an empty face draws the eye 50 times on a wall.

## False lines, tangents (yanlış çizgi, denk gelen kenarlar) `general`
- **Meaning**: separate edges that happen to line up and read as one long line.
- **Changes**: removes stripes nobody drew. AI puts details on the same row or column because it thinks in grids.
- **Prompt**: `Check for false lines: no two separate details may share an edge row or column within 3 px. Shift one by 1-2 px. Repeat the check on the 3x3 tile.`
- **In Minecraft**: on blocks they run across the whole wall. On armor, chest and leg details that line up by chance look like a belt.
- **Overuse**: real seams, courses and bands should line up across blocks.

## Mixels (karışık piksel boyutu) `general`
- **Meaning**: pixels of different sizes in one picture or one scene.
- **Changes**: keeps every texel the same size, the core of the Minecraft look. Replaces 64x items beside 16x blocks, or a sprite scaled by 1.5.
- **Prompt**: `No mixels: every texture at 16 px per block, scaled only by whole numbers with nearest neighbour. If a detail doesn't fit in 16x16, drop the detail.`
- **In Minecraft**: applies to models and screens too. Common causes: `poseStack.scale` on one part of a mob, `pose().scale` in a GUI, a 32x32 PNG drawn into 16x16. Slight inflation (0.25-0.5) of an overlay layer is normal. See **Texel density** in `../minecraft-terms-models-rendering/references/blockbench-and-uv.md`.
- **Overuse**: a true 32x pack is fine if everything in it is 32x. Text and maps have their own scale.

## Hard alpha (sert saydamlık, tam saydam ya da tam dolu) `general`
- **Meaning**: every pixel is fully opaque or fully transparent.
- **Changes**: clean edges in slots and on the ground. Replaces the gray fringe of cut-out or resized AI images.
- **Prompt**: `Alpha is 0 or 255 only. No soft edges, no shadow under the item, no glow halo.`
- **In Minecraft**: cutout render types keep or drop each pixel, so half-transparent edges turn ragged. Real partial alpha needs `translucent` (stained glass, ice, slime).
- **Overuse**: don't force it on glass panes meant to be tinted.
