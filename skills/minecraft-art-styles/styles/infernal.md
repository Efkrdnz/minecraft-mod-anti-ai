# Infernal  (id: `infernal`)

Heavy blackstone and basalt held together by glowing magma seams: hot, cracked, a little
uneven. For fire magic, demons, Nether expansions and anything that burns.

## Fits
- Fire and lava magic, pyromancer or demon classes, blaze/ghast themed bosses.
- Nether dimension mods, Nether forges, soul-fire altars, "hell" difficulty modes.
- Rage / heat / overheat resources that fill up and hurt when full.
- Does NOT fit: holy fire or sun magic (use `celestial`), cozy cooking stoves (use `cozy`).
- Does NOT fit: clean sci-fi plasma weapons (the cracks read as stone, not tech).

## Palette
Darks lean purple, lights lean warm grey; the magma ramp shifts red → orange → yellow.

| Ramp | Colors | Used for |
|---|---|---|
| Blackstone | `#1a0e12 #24161c #33222a #4a3540 #6a5258 #937872` | outline, mortar, face, frame base, lit edge, highlight |
| Magma | `#4a0f08 #7a1e0e #cf3f12 #f88a24 #ffd860` | flame outline, crack edge, lava, bright lava, hot core |
| Accent | `#fff2c0` | one white-hot pixel per icon, never a line |
| Soul variant | `#1d4a4c #3fa6a8 #8ff0e8` | swap the magma ramp for soul fire; keep the blackstone |

Text on infernal panels: label `0xE8C9A0` (warm parchment) with the vanilla text shadow.
Numbers that matter can use `0xFFD860`. Never pure white on the brick face.

## Frame construction (panels, slots, buttons)
- Outline `#1a0e12`, solid. Outer corners are chipped (2 px transparent notch), not cut cleanly.
- Frame is a 5 px raised band of blackstone bricks: lit row/column `#937872`/`#6a5258` on the top
  and left of every brick, shadow `#33222a` on the bottom/right. Inner outline, then a 1 px
  mortar shadow on the face (top/left) or a lit lip `#6a5258` (bottom/right): the face sits sunken.
- Brick seams every 9 and 7 px (top), 8 and 9 px (bottom), so the edge is irregular but still
  repeats every 16 px. 1-3 pixels of magma glow in some seams, never in all of them.
- Corners: a separate 7x7 cornerstone with its own outline and one diagonal lava crack
  (`#7a1e0e → #cf3f12 → #f88a24 → #7a1e0e`). Each corner's crack runs a different way.
- Face: running-bond blackstone bricks 8 wide x 4 tall in two dark tones plus mortar. At most
  one dim magma pixel per 16x16 tile; more turns into a polka pattern.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`
  in the sprite's `.png.mcmeta`; 1.20.1: blit the 9 pieces yourself with an 8 px border.
- Slots: 18x18, sunken (dark top/left, lit bottom/right), small 3-pixel cornerstones inside the
  rim; the "ready" frame turns the bevel into magma (`#7a1e0e` top/left, `#f88a24` bottom/right).

## Gauges and HUD language
- Default: a 48x7 lava channel in a blackstone casing, split by basalt ribs every 8 px. The
  lava has a bright top row, a red body and dark crust lumps on the bottom row.
- Empty = cold dark stone (`#24161c`/`#33222a`), not a darker orange. Full = lava.
- Icon row alternative: 9x9 flames, empty = a cooled blackstone flame (same silhouette).
- Low or overheated: swap to a sprite with more crust pixels or a cracked casing frame.
  Flicker by swapping 2-3 frames at 4-6 ticks, never by sine alpha.
- Sits where vanilla sits: above the hotbar next to hunger, or replacing the XP bar.

## Icon language
- Silhouettes are jagged and asymmetric: flames lean, rocks are chipped, horns curve one way.
- Outline: `#1a0e12` for stone, `#4a0f08` for fire. Light from top-left on stone; fire is lit
  from its own core (brightest pixel low and central).
- 6-9 colors per icon. One `#fff2c0` pixel at most.

## Particle and effect language
- Cinders (8x8, 4 frames: spark → crusted cinder with glowing cracks → breaks into 2-3 bits → ash).
- Magma drips that fall and splash (3 frames), heat-shimmer is a screen texture, not a shader.
- Motion: cinders rise and drift 0.02-0.04 blocks/tick, ash falls. Full-bright only on the frames
  that are actually glowing; ash frames use world light.
- Sounds: `block.fire.ambient`, `item.firecharge.use` (pitch 0.8-1.0), `entity.blaze.shoot`,
  `block.lava.pop`, `block.lava.extinguish`, `block.basalt.break`, `block.respawn_anchor.charge`,
  `particle.soul_escape` for the soul variant. Lower pitch (0.7-0.9) for heavy spells.

## Words
- Short, physical, Nether-flavored nouns: what it is made of, what it does.
- Good: "Magma Fist", "Cinder Ward", "Blackstone Brand".
- Bad: "Infernal Hellfire of the Abyssal Flame", "✦ Demonic Inferno Unleashed ✦".

## Do / Don't
- Do: make stone the main material and let fire show only through cracks and seams.
- Do: vary crack direction and seam spacing so it looks laid by hand.
- Do: keep cold states readable (blackstone grey), so full and empty differ in value, not just hue.
- Don't: black panel + orange 1 px border + orange fill bar (the AI panel in fire colors).
- Don't: glow everywhere, additive bloom, `Math.sin` flicker, or hundreds of `FLAME` particles in a ring.
- Don't: use pure red `#ff0000` / pure orange; the ramp has to shift hue.

## Assets in `assets/infernal/`
- `panel.grid` 32x32 brick frame, cornerstones, brick face (border 8).
- `bar.grid` 48x7 lava gauge, empty/full. `resource_icon.grid` 9x9 flame, full/half/empty.
- `slot.grid` 18x18 normal/ready. `ability_icon.grid` 16x16 falling magma rock.
- `particle.grid` 8x8 cinder, 4 frames.
(rendered previews in `assets/infernal/png/`, see gallery)
