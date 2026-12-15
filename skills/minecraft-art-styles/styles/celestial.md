# Celestial  (id: `celestial`)

A temple in the sky: white marble moldings between gold rails, four-point stars set in the
corners, a pale day-sky face. Ordered and symmetric on purpose. For light magic, angels,
paladins and star themes.

## Fits
- Holy / light magic, paladins, clerics, healing and blessing systems.
- Angels, sky islands, heavenly dimensions, star or constellation mods.
- Faith / devotion / grace resources, shrine and altar screens.
- Does NOT fit: dark cosmic horror (use `eldritch`) or night-sky astronomy tools (too ornate).
- Does NOT fit: fire-based sun gods (use `infernal` with a gold accent instead).

## Palette
Marble shadows lean lavender (cool), lights lean to a warm white; gold shifts brown → yellow.

| Ramp | Colors | Used for |
|---|---|---|
| Gold | `#5c3a12 #a8701c #e3b23c #fde58a` | outline, rail shadow, gold, rail light |
| Marble | `#6b6688 #b8b3cc #e6e3ef #fffcf0` | molding shadow, marble, marble light, warm white |
| Sky | `#5f8fc8 #9ccbf0 #c8e5fa` | deep sky (slot wells), twinkles, pale sky face |
| Accent | `#fffcf0` | star centers and the brightest dentil pixel |

Text on celestial panels: label `0x3A3560` (deep lavender) without shadow on the pale sky face;
gold text `0xA8701C` for values. White text needs the deep-sky slot well behind it.

## Frame construction (panels, slots, buttons)
- Outline `#5c3a12`, solid; only the four outermost corner pixels are cut.
- Outer gold rail 2 px (`#fde58a` lit row/column, `#a8701c` shadow), inner gold rail 1 px
  (`#e3b23c`), outline again. Between them a 3 px marble dentil molding: blocks 3 px wide with a
  1 px gap, lit `#fffcf0`/`#e6e3ef` top-left, `#b8b3cc` body, `#6b6688` underside and gaps.
  The dentils repeat every 4 px, so every edge length tiles cleanly.
- Corners: where the dentil rows meet, a 3x3 four-point gold star (`#fde58a` arms,
  `#fffcf0` center, `#e3b23c`/`#a8701c` on the shadow arms). Same at all four corners:
  this style is allowed to be symmetric.
- Face: pale sky `#c8e5fa` with two small twinkles (plus shape, `#9ccbf0` arms, `#fffcf0` center)
  and 2 single dots per 16x16 tile, placed off-grid.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`.
- Slots: 18x18 gold bezel (shadow `#a8701c` top/left, light `#fde58a` bottom/right) around a
  deep-sky `#5f8fc8` well, so white icons read. Ready frame: bezel brightens, well turns to
  `#9ccbf0`, gold points appear on the four corners.

## Gauges and HUD language
- Default: a 48x7 marble casing with pointed gold finials at both ends and gold quarter marks
  (every 10 px). Full = holy light: `#fffcf0` top row, `#fde58a` body with a white star glint
  every 10 px, `#e3b23c` foot. Empty = a lavender marble groove.
- Icon row alternative: 9x9 four-point stars, empty = the same star in marble greys.
- Low: dim the stars to marble (sprite swap). Regen: one star at a time lights up with a
  2-frame twinkle sprite; no alpha pulsing.
- Good place: centered above the hotbar like the XP bar (the one style where centered fits).

## Icon language
- Symmetric or near-symmetric shapes: stars, halos, wings, arches, rays in 4 or 8 directions.
- Outline in the dark gold `#5c3a12` for gold parts, `#6b6688` for marble/feathers.
- Gild only part of an icon (a wing's shoulder, a halo); all-gold reads as loot, not holy.
- 6-9 colors. Highlights are warm white, shadows are lavender, never grey.

## Particle and effect language
- Twinkles (8x8, 4 frames: dot → four-point star → points fly off → one glint).
- Feathers that sway down (4 frames, alternating tilt), short vertical light beams drawn as a
  tall thin sprite, halo rings as 16x16 sprites (not computed circles).
- Motion: twinkles hold still and pop; feathers fall slowly. Twinkles full-bright, feathers not.
- Sounds: `block.amethyst_block.chime` (pitch 1.5-2.0), `block.beacon.activate`,
  `block.beacon.power_select`, `block.bell.use` and `block.bell.resonate` for big casts,
  `item.totem.use` for revive-type abilities, `entity.experience_orb.pickup` (pitch 1.5+) for ticks,
  `block.respawn_anchor.set_spawn` for sanctify/bind.

## Words
- Plain liturgical and sky words, short. Saints and stars, not superlatives.
- Good: "Gilded Wing", "Dawn Ward", "Star Mark".
- Bad: "Divine Radiance of the Celestial Seraphim", "✦✦ Holy Light Supreme ✦✦".

## Do / Don't
- Do: use marble moldings and gold rails as the frame language (architecture, not neon).
- Do: keep faces pale and airy, put deep sky only where white icons must read.
- Do: let symmetry and repetition carry the holiness.
- Don't: white translucent box with a yellow 1 px border and a gold fill (the AI holy panel).
- Don't: lens flares, god-ray shaders, bloom, rotating 360-particle halos.
- Don't: pure `#ffff00` gold or pure `#ffffff` white; gold must shift toward brown in shadow.

## Assets in `assets/celestial/`
- `panel.grid` 32x32 gold rails, marble dentils, star corners, sky face (border 8).
- `bar.grid` 48x7 holy light gauge, empty/full. `resource_icon.grid` 9x9 star, full/half/empty.
- `slot.grid` 18x18 normal/ready. `ability_icon.grid` 16x16 gilded wing.
- `particle.grid` 8x8 twinkle, 4 frames.
(rendered previews in `assets/celestial/png/`, see gallery)
