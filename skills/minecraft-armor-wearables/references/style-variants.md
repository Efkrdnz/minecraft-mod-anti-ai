# Armor and wearables per art style

Base palettes, frames and particle language for each style live in
`minecraft-art-styles`. This file says what changes when the thing is worn. Ramps
below are starting points: hue-shift them for your theme, keep 3-5 shades.

## vanilla-faithful
- **Shapes**: vanilla's armor model only. No extra cubes. Coverage per tier like
  vanilla (leather open, iron covers more, netherite chunky edges).
- **Shading**: vanilla's: flat mid tone, one light row on top edges, dark bottom row,
  a center ridge on the chest, a few highlight pixels.
- **Identity**: a new material ramp plus one small signature (a stripe, a gem
  pixel in the helmet brow). Example: `#2c2f3a #4e5363 #8a8f9e #c4c8d2 #f0f2f5`.
- **Wearables**: keep to Curios/Trinkets with tiny on-body renders or none.
- **AI version to avoid**: vanilla iron armor hue-shifted green and called "jade".

## rustic
- **Shapes**: layered: padded cloth under riveted plates, leather straps, fur or rope
  trim at collar and boot tops. Pauldrons as 1-unit cubes at most.
- **Palette**: warm leathers and bronze; darks lean red-brown, not gray.
  Leather `#2e1a10 #5a3520 #8a5a35 #b48452`, bronze `#3a1e12 #6b3a1c #a5652a #d69a4c #f6d38e`.
- **Details**: rivet pixels in pairs, stitches as dashed 1px lines, a darker wear
  pixel at edges (planned, not random).
- **Wearables**: satchels, belt pouches, waterskins, straw hats; backpacks with a
  bedroll on top.
- **AI version to avoid**: "worn" made with noise speckle and brown gradients.

## arcane / runic
- **Shapes**: robes and hoods (hat layer for the hood rim), light plates over cloth,
  a circlet instead of a full helmet, long tabard on the body front.
- **Palette**: deep cloth (indigo, plum) + pale metal (silver, white-gold) + one rune
  color. Rune color pixels: 1-3 per face, emissive layer if they glow.
- **Details**: runes as tiny 3x3 glyphs, the same glyph on every piece; a gem in the
  brow or chest that matches the set's focus item.
- **Wearables**: amulets (2x3 on the chest), rings (1px band), spellbook on the belt,
  floating orbits not at all.
- **AI version to avoid**: purple everything with cyan glow edges and a pulsing
  aura overlay.

## tech / industrial
- **Shapes**: panels and boxes, a visor slit or a single lens, backpacks with a
  battery cell, hoses as 1-unit tubes. Straight lines, square corners.
- **Palette**: painted steel (`#1e2430 #3a4456 #67758a #a3b0c2`) + one paint color
  (safety yellow, signal red) + one indicator pixel color (green or amber).
- **Details**: bolts at panel corners, a hazard stripe of 2px steps on one piece,
  indicator lights as sprite swaps (on/off), never a smooth glow.
- **Wearables**: jetpacks, goggles on the hat layer, tool belts.
- **AI version to avoid**: chrome reflections, neon edge lines, sci-fi hex patterns.

## nature / organic
- **Shapes**: bark plates, leaf layers, shells, scales, antlers (one statement piece).
  Edges are uneven but still on the pixel grid; no neat rectangles of plate.
- **Palette**: wood and leaf ramps (`#1a2e12 #2e5220 #4a7d2c #7cae3a #c3e07a`,
  bark `#2a1a10 #4a3220 #6e4e30`), plus one flower or berry accent.
- **Details**: leaf clusters of 2-4 pixels, scale rows as a repeating 2px pattern,
  moss only in shadowed areas.
- **Wearables**: flower crowns, leaf capes, seed pouches.
- **AI version to avoid**: green gradient metal with vines painted across in noise.

## dark / eldritch
- **Shapes**: bone and chitin plates, ribcage on the chest front, a helmet that hides
  part of the face on purpose, asymmetry through a custom model if needed.
- **Palette**: near-black with hue (`#0e0a14 #1e1430 #36244e #5a3f74`), bone
  (`#4a4232 #8a7e60 #c9bf9a`), one sick-glow color (green or cyan), 2-4 pixels per piece.
- **Details**: eye pixels on the emissive layer, cracks as 1px dark lines, teeth
  rows on the helmet brim.
- **Wearables**: cursed amulets, hooded cloaks, chains (1px links on the body).
- **AI version to avoid**: pure black armor with red glowing lines everywhere,
  spikes on every edge, a smoke particle loop around the player.

## Tier ladder example (any style)

| Tier | Change from previous |
|---|---|
| 1 | base ramp, open helmet, no pauldrons, motif as 1-2 pixels |
| 2 | new ramp, nose guard or visor, belt plate, motif on every piece |
| 3 | richer ramp + accent metal, pauldrons (1 unit), motif bigger (3-4 px) |
| 4 (endgame) | one statement element (crest, hood, wings on the back slot), emissive detail |

Every tier keeps the same base shape and the same motif position, so a player can
tell "this is the next tier of that set" from across a base.
