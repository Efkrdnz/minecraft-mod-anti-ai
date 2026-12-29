# Vague prompt to sharp prompt

Each pair keeps the user's idea and adds only the terms that decide the result. Change the
numbers to fit the mod. The lines work the same in Claude Code and in Codex.

## 1. A machine block

**Vague:** `Make a detailed 3D model for my ore washer machine.`

**Sharp:** `Ore washer, one block, at most 7 elements, whole-pixel grid, 1:1 texels with per-face
UV. Primary form: a 14 px wide basin on four 2x2 px feet. Secondary: a pipe on the back, 1 px
overhang on the rim. Focal point: the spout on the north face; the other sides stay plain. Bolts
and seams are painted. noOcclusion and a VoxelShape from the basin and the feet. cullface only
on faces at 0 or 16.`

**Why:** "detailed" becomes a focal point plus an element limit; feet give negative space and a
silhouette; the last two lines prevent the see-through floor and the full-cube outline.

## 2. A magic altar

**Vague:** `Create an epic glowing altar with runes and a cool shader.`

**Sharp:** `Stone altar, 16x12x16 px, 4 elements: base, step, neck, slab top with 1 px overhang.
Grounded, wide base. Runes are painted, 3 px tall, on the neck only. Emissive on the rune pixels
only, with shade and AO off there. Light level 6 when active, 0 when idle, through a lit
property. No custom shader, no bloom, no floating ring.`

**Why:** "epic" turns into visual weight; "glowing" is split into emissive pixels and light level;
the shader is refused by name.

## 3. A weapon in 3D

**Vague:** `Make my hammer item 3D and high quality.`

**Sharp:** `War hammer: flat 16x16 sprite in slots, ground and frames; 3D model only in the
hands (separate_transforms loader). 5 elements at most. Chunky: handle 2x2 px, head 10x6x6 px,
about a third of the length. Silhouette breaks on one side with a back spike. Display: start from
item/handheld numbers, grip 4 px above the end of the handle. gui_light front.`

**Why:** the slot stays readable, the hand gets depth, and the grip is a position, not a guess.

## 4. A swamp creature

**Vague:** `Design a scary realistic swamp monster in Blockbench.`

**Sharp:** `Swamp creature, cow-sized, 14 cubes at most, Box UV, one 64x64 texture, 1:1 texels.
Blockout first in one color, next to a cow. Shape language: low and wide, one mossy shell as the
only odd feature. Bones: root > body > head, body > leg_front_left and so on, pivots at the
joints. Moss is one overlay layer, inflate 0.5, half of it transparent. Eyes 2x1 px, not emissive.`

**Why:** "scary" is carried by the shape, not by red eyes; the shell makes the silhouette;
the overlay adds texture without more cubes.

## 5. A glass or crystal block

**Vague:** `Make a transparent crystal block.`

**Sharp:** `Crystal glass: the pane is translucent with two alpha levels (90 and 180), the 1 px
frame is cutout. Adjacent blocks hide their shared faces. One translucent layer only, nothing
translucent inside. Test in front of water and stained glass.`

**Why:** "transparent" is two different render types; the shared-face rule removes the inner grid;
one layer avoids sorting errors.

## 6. A block that shows an item

**Vague:** `Make a pedestal that displays the item, floating and spinning with glow.`

**Sharp:** `Pedestal body: baked JSON model, 3 elements. Only the item is drawn by a BER, resting
1 px above the top, turning 2 degrees per tick with partialTick interpolation. Use the light at
the position above the block, not FULL_BRIGHT. Bounding box 1x2x1, item drawn within 24 blocks.
No glow, no particles.`

**Why:** the split keeps AO on the body and saves frames; the light line stops accidental glow in
caves; the box stops popping at the screen edge.

## 7. Natural ground

**Vague:** `Add an ash stone block for my biome, make it look natural.`

**Sharp:** `Ash stone: cube_all, 4 random variants by rotating y 0/90/180/270. The texture has no
top-left light direction and no single bright pixel, so rotation does not show. AO on, no
darkened edges in the texture. Bricks of the same stone: no rotation, one cracked variant with
weight 1 against 12.`

**Why:** "natural" is mostly the absence of a visible grid; directional light in the texture would
give the rotation away.

## 8. Fixing an existing model

**Vague:** `This model looks bad, improve it.`

**Sharp:** `Review this model against these terms and report numbers first: element count, faces
that are not 1:1, coordinates that are not whole pixels, faces sharing a plane, angles other
than 22.5 and 45, boundary faces without cullface, sides with equal detail. Then remove the
smallest elements until at most 8 remain and move their detail into the texture. Keep the silhouette.`

**Why:** every term is countable, so "bad" becomes a list. The outline is protected while the
rest gets simpler.

## 9. A shader request

**Vague:** `Add a cool heat distortion shader to my furnace.`

**Sharp:** `Heat above the furnace: first try a 4-frame cutout plane, 16x16, 2 ticks per frame,
shade false. If I still want distortion after seeing it, make a core shader with a fallback
path: when an Iris shader pack is in use, draw the plane instead. Same size and timing in both.`

**Why:** the cheap version is judged first; the fallback is planned before the shader exists.

## 10. Lag

**Vague:** `My mod lags near my gears, optimize it.`

**Sharp:** `Profile first. Then: static / dynamic split so that axles and frames are baked;
only turning gears stay in the BER. One texture and one RenderType per renderer, no buffer flush in
the loop, view distance 48. Tell me how many gears are drawn. If over 200, propose instancing
with a plain BER fallback, do not add the dependency yet.`

**Why:** the usual cause is named and measured, and a new library stays the user's decision.

## 11. An enchanting table

**Vague:** `Make me a cool, detailed enchanting table model.`

**Sharp:** `Enchanting table, 16x12x16 pixels, at most 6 elements. Silhouette: wide base, narrow neck, top
that overhangs by 1 pixel. One focal point: the crystal socket in the top. Two thirds of the surface stay
plain; nails and seams are painted in the texture, not modelled. Texel density 1:1, per-face UV, whole-pixel
grid. Emissive on 4 crystal pixels only, light level 5. No bloom, no halo, no shader.`

**Why:** "detailed" became one focal point and a cube limit. The silhouette does the work of "cool". The
glow was split into pixels and light level.
