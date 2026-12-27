# Blocks and tiling

A block is seen as a wall of fifty copies. These words control the repeat.

## Contents
Seamless tiling · Tiling artifact · Visual hierarchy: filler, trim, hero ·
Random variants · Random rotation and mirroring · Running bond · Face roles ·
Host rock match · Connected textures · Continuous texture · Overlay and transition ·
Biome tint · Cutout, mipped, translucent · Mipmaps and alpha bleed · Random offset

## Seamless tiling (kusursuz döşeme, ek yeri belli olmayan doku) `general`
- **Meaning**: column 15 continues in column 0 and row 15 in row 0, with no visible join (**seam**).
- **Changes**: walls look like one surface. Replaces the darker rim or gradient that draws a grid.
- **Prompt**: `Seamless 16x16: at least 3 clusters must cross the left-right edge and 2 the top-bottom edge and continue on the other side. No darker or lighter outer ring.`
- **In Minecraft**: run `tile_check.py` from `minecraft-item-block-textures`. Aseprite and Blockbench can preview the tile while you draw.
- **Overuse**: framed blocks (crates, lamps, chiseled) are meant to show their edge.

## Tiling artifact, repeat (tekrar izi, desen tekrarı) `general`
- **Meaning**: a feature that stands out, so its repeat shows as a pattern even though the edges fit.
- **Changes**: the check moves from "do the edges match" to "does the wall look alive". AI stops at the first.
- **Prompt**: `Render a 3x3 and an 8x8 tile. Name the feature your eye finds first and tone it down until no feature is first. Spread darkness evenly over the four quadrants.`
- **In Minecraft**: do it while the texture has only 2-3 shades; later it is hard to fix.
- **Overuse**: a texture with nothing to notice at all is flat color.

## Visual hierarchy: filler, trim, hero (dolgu, süs şeridi, vitrin bloğu) `general`
- **Meaning**: filler blocks cover area, trim blocks edge it, hero blocks are placed once. Level artists use the same split.
- **Changes**: each block gets the right amount of detail. Replaces a set in which every block is a chiseled showpiece.
- **Prompt**: `Block set of 6: 3 fillers (low contrast, no frame), 2 trims (pillar, slab edge), 1 hero (chiseled, high contrast). A 10x6 wall of fillers must feel calm.`
- **In Minecraft**: fillers need stairs, slabs and walls that look right cut in half, so avoid big centred motifs on them.
- **Overuse**: only fillers makes a palette nobody can build with.

## Random variants, weighted (rastgele varyant, ağırlıklı varyant) `minecraft`
- **Meaning**: several models for one block state; the game picks one by position, using weights.
- **Changes**: breaks the repeat without more detail per texture. Replaces one overloaded texture.
- **Prompt**: `3 variants of the brick: plain (weight 10), chipped (weight 2), mossy corner (weight 1). Same courses and same average value in all three. Write the blockstate JSON.`
- **In Minecraft**: an array under a variant key in `blockstates/*.json`; `weight` defaults to 1. The same on Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1. The choice depends on position, so a block looks the same after a reload. In vanilla 1.21.1 only 34 of 1062 blockstate files use it, all natural or powder-like blocks, no bricks or planks.
- **Overuse**: equal weights for a striking variant turn it into the pattern. Keep special ones at 5-15%.

## Random rotation and mirroring (rastgele döndürme ve aynalama) `minecraft`
- **Meaning**: the same texture turned by 90 or 180 degrees, or flipped, as free variants.
- **Changes**: up to 16 looks from one PNG. Rarely thought of by AI, which draws more detail instead.
- **Prompt**: `The texture has no light direction, so add rotation variants: y 0/90/180/270 for the top face. For the sides use a mirrored model (parent minecraft:block/cube_mirrored_all) with y 0/180.`
- **In Minecraft**: vanilla does this: sand has 4 y-rotations, netherrack 16 x/y rotations, stone uses normal + mirrored, each at y 0 and 180. A y-rotation turns only the top and bottom picture; the side pictures just move to other sides.
- **Overuse**: bricks, planks and anything lit from one side must not be turned. Set `uvlock` to true when a rotated model must keep its texture straight (stairs, walls).

## Running bond (şaşırtmalı tuğla örgüsü) `general`
- **Meaning**: brick courses in which each row is offset by half a brick. Other real bonds: stack, Flemish, herringbone.
- **Changes**: masonry looks laid by a mason. Replaces a plain grid with black lines.
- **Prompt**: `Running bond: 4 courses of 4 px (3 px brick + 1 px mortar), bricks 7 px + 1 px mortar, offset 4 px every second row. Mortar in the darkest stone shade, not black. Vary 2 bricks only.`
- **In Minecraft**: 16 divides cleanly by 4 and 8, so keep courses at 4 or 8 px or the pattern won't tile.
- **Overuse**: the same bond on every stone in the mod. Change scale or bond by material.

## Face roles (yüz görevleri: üst, yan, ön) `minecraft`
- **Meaning**: each side of the block has its own job: top is worked on, front faces the player, sides show construction.
- **Changes**: the block looks like an object. Replaces one picture on six faces.
- **Prompt**: `Grinder block: front with the mouth and the focal point, sides with plate seams only, top with the hopper, bottom plain dark. Seams line up around the corners.`
- **In Minecraft**: `cube_column` (end, side), `cube_bottom_top` (top, bottom, side), `orientable` (front, side, top). Set `particle` to the side texture.
- **Overuse**: six unique faces on a stone nobody turns.

## Host rock match (ana kaya uyumu) `minecraft`
- **Meaning**: the ore's background has the same value, contrast and structure as the rock around it.
- **Changes**: only the mineral shows in a cave wall, not a square. Replaces a flat gray base with dots.
- **Prompt**: `Ore on stone and deepslate: the base must vanish when placed in a vanilla wall. 3-5 mineral clusters of 3-8 px, light top-left, dark bottom-right, 1 px of rock around each, none crossing the edge.`
- **In Minecraft**: test by placing it among vanilla blocks in a screenshot. Draw your own base; don't ship Mojang's file.
- **Overuse**: ores for your own dimension should match that dimension's stone, not vanilla's.

## Connected textures, CTM (bağlantılı doku) `minecraft`
- **Meaning**: a block changes its texture depending on equal neighbours, so frames run around the whole group.
- **Changes**: glass, panels and pillars become large surfaces. Replaces a frame on every single block.
- **Prompt**: `Connected texture for the glass: frame only on outer edges of the group. Use the 5-tile layout, draw the corners first. The block must also look fine without the connecting mod.`
- **In Minecraft**: not in vanilla. Fusion: Forge, NeoForge, Fabric, with `"fusion": {"type": "connecting", "layout": "pieced"}` in the texture's `.mcmeta`. Continuity: Fabric, OptiFine format. Athena: Forge, NeoForge, Fabric. The full OptiFine `ctm` method uses 47 tiles, the compact one 5. Check the file list for your exact version.
- **Overuse**: on natural stone it removes the block feel. Ask the user before adding a dependency.

## Continuous texture (büyük desen, çok bloklu doku) `minecraft`
- **Meaning**: one larger picture spread over a grid of blocks, for example 2x2. OptiFine calls the method `repeat`.
- **Changes**: pattern scale can be larger than a block. Replaces shrinking a mural into 16x16.
- **Prompt**: `Marble as a continuous 3x3 texture: 48x48 px, veins 1 px wide crossing block borders, no vein ending exactly at a border.`
- **In Minecraft**: Fusion `"type": "continuous"` with `rows` and `columns`; Continuity through the OptiFine format. Vanilla can only imitate it with separate block states.
- **Overuse**: a 3x3 mural breaks as soon as a player builds a 2-wide wall.

## Overlay and transition (kaplama ve geçiş dokusu) `general`
- **Meaning**: a partly transparent texture laid over the base, so one material grows over another.
- **Changes**: moss, snow, sand or grass meets stone with an uneven edge. Replaces a straight color border.
- **Prompt**: `Moss overlay for the side face: hangs from the top edge, 2-6 px deep, uneven, clusters of 2-4 px, 3 drips of different length. Everything else fully transparent.`
- **In Minecraft**: vanilla's grass block does this: a second full-size element carries `grass_block_side_overlay`, tinted, over the dirt side. Needs a cutout render type.
- **Overuse**: overlays on all sides at the same depth make a green box.

## Biome tint (biyom rengi) `minecraft`
- **Meaning**: a gray texture multiplied by the biome's grass or foliage color.
- **Changes**: plants fit every biome. Replaces a fixed green that glows in a swamp and a desert.
- **Prompt**: `Draw the leaves in 4 grays, no green. Add tintindex 0 to the faces and register the foliage color. Show it with plains, swamp and savanna colors.`
- **In Minecraft**: `tintindex` on faces plus `RegisterColorHandlersEvent.Block` (Forge, NeoForge) or `ColorProviderRegistry.BLOCK` (Fabric). The item form needs its own handler. Colormaps are 256x256 files in `textures/colormap`.
- **Overuse**: magical or dead plants should keep their own fixed color.

## Cutout, cutout mipped, translucent (kesme saydamlık, yarı saydam) `minecraft`
- Full entries: `../minecraft-terms-models-rendering/references/render-types-and-light.md`. What the texture must do: holes have alpha 0, everything else 255, unless the block is really see-through. Name the render type in the prompt, or holes turn black.

## Mipmaps and alpha bleed (uzak görünüm dokusu, saydam piksel sızması) `general`
- **Meaning**: mipmaps are smaller copies used at a distance. When they are averaged, the hidden color of fully transparent pixels can leak into the edge.
- **Changes**: leaves and grates keep their color far away. Replaces dark or white fringes nobody can explain from the PNG.
- **Prompt**: `Fill the RGB of fully transparent pixels with the nearest leaf color (alpha stays 0) and keep it on export. Check the block at 5, 20 and 60 blocks.`
- **In Minecraft**: block textures are mipmapped. 1.21.11 added `mipmap_strategy` (`auto`, `mean`, `cutout`, `strict_cutout`, `dark_cutout`) and `alpha_cutoff_bias` to the texture's `.mcmeta`; they do nothing in 1.20.1 and 1.21.1. How visible the bleed is in 1.20.1/1.21.1 depends on the block: verify in game.
- **Overuse**: wasted effort on GUI sprites and particles, whose atlases have no mipmaps.

## Random offset (rastgele kaydırma) `minecraft`
- **Meaning**: the game shifts each plant a little inside its block.
- **Changes**: a flower field looks grown, not planted on graph paper.
- **Prompt**: `Give the flower a random XZ offset and make 2 weighted model variants, one slightly taller.`
- **In Minecraft**: `BlockBehaviour.Properties.offsetType(BlockBehaviour.OffsetType.XZ)` or `XYZ`, in 1.20.1 and 1.21.1. The shift depends on x and z, so two-block-tall plants stay aligned.
- **Overuse**: crops, saplings in pots and anything touching a neighbour must stay on the grid.
