# Rustic wood and iron  (id: `rustic`)

Oak beams, plank faces, iron corner plates and rivets: a barn door or a village tool chest. Warm, sturdy, hand-built.

## Fits
- Farming, cooking, villages, trades, carts, mills, beekeeping.
- Medieval and survival mods (camps, forges, hunting, backpacks).
- Workstations and storage blocks made of wood.
- Does NOT fit: magic or sci-fi themes (wood reads as low-tech).
- Does NOT fit: tiny HUD-only mods; the frame is chunky and wants room.

## Palette
Wood leans red-brown in the darks and yellow-tan in the lights; iron leans blue in the shadow.

| Ramp | Colors | Used for |
|---|---|---|
| Beam wood | `#2a170c #4a2c16 #7a4e26 #b07a3e` | outline, grain and shadow, beam base, lit beam edge |
| Plank face | `#8c6232 #c49a5e #dcb57c` | seams, plank face, board-end highlight |
| Iron | `#2e3038 #5c6270 #9ba1ae #dfe3ea` | plate shadow, plate, plate lit edge, rivet head |
| Honey (accent) | `#5e2e0c #a85e16 #e09a30 #f8d878` | bar fill, lantern glow, "ready" rim |

Text on the plank face: `0x3b2412` (dark brown), no shadow. On the HUD: white with shadow.

## Frame construction (panels, slots, buttons)
- Outline: 1 px `#2a170c`, solid, square corners (beams, not rounded).
- Beams: 5 px deep. Top and left beams have a 1 px lit edge (`#b07a3e`); bottom and right beams do not, so the frame still reads lit from the top-left. Grain = 3-5 px dark dashes, never single pixels.
- A 1 px dark groove separates beam from face; the face row/column next to the top and left beams is the seam color (shadow under the beam).
- Corners: a 6x6 iron plate with a light top-left edge, dark bottom-right edge and one 2x2 rivet (highlight, light, light, dark). Edges: a 2 px iron strap with a rivet every 16 px (tiles at 16).
- Face: horizontal boards 4 px tall, seam row every 4, joints staggered between rows (period 16x8), one nail per board. Tiles cleanly.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`; 1.20.1: `blitNineSliced` with 8.
- Slots: 18x18 sunken wooden box (dark top-left, lit bottom-right), dark plank face with two faint seams, iron rivet pixel in each corner.
- Buttons: plank face with the beam bevel (lit top-left 1 px, dark bottom-right 1 px); pressed = bevel reversed.
- Big screens: split areas with a 2 px beam divider, not a 1 px line.

## Gauges and HUD language
- Default: a row of 9x9 lanterns (lit / left pane lit / dark), or a 48x7 wooden trough with iron end bands and four wooden rungs that split it into 5 cells.
- The rungs are drawn in both the empty and the full sprite, so the fill looks poured between them. Fill: honey, light top row, dark bottom row.
- Low: the last lit lantern swaps to a 2-frame flicker sprite (flame 1 px shorter). Regen: rungs flash honey-gold for 2 ticks. No sine pulse.
- Place it in a vanilla HUD stack (hunger side fits stamina and food-like resources).
- Cooldown: the slot face darkens in 4 steps, like a shutter closing, then the honey rim flashes.

## Icon language
- Tools and produce, diagonal like vanilla items. Iron parts have their sharp edge lit (`#e3e6ec`); wooden handles have a lit side and a dark side.
- Outline per material: dark iron for metal, `#2a170c` for wood. No black.
- 6-9 colors. Silhouettes chunky; no thin glowing lines.
- Food and produce icons get one warm highlight pixel and a 1 px darker underside, like vanilla bread.

## Particle and effect language
- Dust puffs (stomp, plough, landing), wood chips, chaff, a lantern spark. 8x8, 3-4 frames: clump, puff, three clumps drifting apart, specks.
- Not full-bright (only the lantern spark is). Gravity on chips and chaff, slight rise on dust, lifetime 8-14 ticks, 3-6 particles per event.
- Sounds: `block.wood.place` / `block.wood.break` (0.8-1.1) for UI and hits, `item.hoe.till` and `block.rooted_dirt.break` for ground actions, `block.lantern.place` (1.2) for resource ready, `block.chain.place` for iron parts, `entity.villager.work_farmer` and `block.composter.fill` for farm abilities, `block.anvil.land` (0.4 volume, 1.4 pitch) for a heavy blow.
- Fits well with vanilla `minecraft:block` crumb particles of the block being worked; add one drawn puff, not a cloud.

## Words
- Trade and tool words, sentence case: what a farmer or smith would call it.
- Good: "Reap", "Hearty Stew", "Iron-Banded Crate".
- Bad (AI-ish): "Harvest of Infinite Bounty", "Legendary Sickle of the Fields".

## Do / Don't
- Do: let the planks show their seams and joints; wood is never one flat color.
- Do: use iron only on corners, straps and fittings, a little at a time.
- Do: keep beams thick (5 px) so the frame feels built.
- Don't: brown box with an orange 1 px border and an orange fill.
- Don't: wood "texture" from noise or a photo, or grain made of scattered single pixels.
- Don't: gold and gems; rustic is honest material.

## Assets in `assets/rustic/`
`panel.grid` (beams, plank face, iron plates, nine-slice 8), `bar.grid` (wooden trough with rungs / honey fill), `resource_icon.grid` (lantern lit/half/dark), `slot.grid` (wooden box / honey rim), `ability_icon.grid` (Reap: sickle), `particle.grid` (dust puff).
(rendered previews in `assets/rustic/png/`, see gallery)
