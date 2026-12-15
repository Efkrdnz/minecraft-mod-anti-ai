# Tech / industrial  (id: `tech`)

Riveted steel plates, chamfered corners, slotted screws, hazard stripes and pixel LEDs: a machine's control panel. Functional, cold, a little worn.

## Fits
- Machines, energy, factories, pipes, generators, automation.
- Power armor, gadgets, drills, sci-fi tools.
- Any "status panel" screen (temperature, pressure, charge).
- Does NOT fit: magic or nature themes.
- Does NOT fit: brass/Victorian machines (that is a separate steampunk look).

## Palette
Steel is blue-gray (cool darks, near-white blue light). Hazard yellow and LED green are the only colors, used sparingly.

| Ramp | Colors | Used for |
|---|---|---|
| Steel | `#15181d #2b3139 #474f5a #6b7582 #949ead #c9d0da` | outline, deep shadow and slots, shadow and seams, base, light, highlight |
| Plate face | `#828b98 #a9b2bf` | plate, plate lit edge |
| Hazard | `#e8b828` with `#2b3139` | stripes on the bottom edge and "ready" rims only |
| LED (accent) | `#1c3320 #2e4a30` unlit, `#2f7a2a #5fd23a #c8f59a` lit | gauges, battery cells |

Text on plates: `0x1C2026`, no shadow. On the HUD: white with shadow; values in LED green `0x55FF55` only if a number is truly needed.

## Frame construction (panels, slots, buttons)
- Outline: 1 px `#15181d`, corners chamfered at 45 degrees (3 px cut). This cut is the style's signature; never round corners.
- Bevel: top and left 1 px highlight + 1 px light; bottom and right 1 px deep shadow. Inner groove 1 px dark, then a 1 px shadow row on the face under the top and left edges.
- Corners: a 3x3 slotted screw (lit top-left ring, dark slot center). Top edge: 3 px vent slits every 8 px with a lit lip under each. Sides: a screw every 16 px. Bottom edge: 3 rows of hazard stripes, period 4 (tiles).
- Face: 16x16 steel plates, lit top/left edge, dark seam bottom/right, a rivet near each plate corner. Plates tile.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`; 1.20.1: `blitNineSliced` with 8.
- Slots: 18x18 with clipped corners, sunken ring (dark top-left, light bottom-right), dark steel face with four corner bolt holes.
- Buttons: plate face, chamfered 1 px corners, lit top-left; pressed = sunken. Toggle buttons get a 3x3 LED (lit/unlit) on the left.
- Machine screens: put readouts in recessed windows (dark `#2b3139` with a 1 px shadow), never floating text.

## Gauges and HUD language
- Default: an LED gauge (48x7): steel end caps with screws, recessed window, nine 3x3 cells. Or a row of 9x9 battery cells (two cells each, terminal on the right).
- Empty cells stay visible as dark green, so the player sees capacity. Lit cell = green with a 1 px lit corner and a darker bottom row. No glow, no bloom.
- Low: the last lit cell blinks by swapping to the unlit sprite every 10 ticks (hard on/off). Charging: cells light one by one on tick count.
- Place the gauge near the XP bar or as a right-stack row; machine screens use a vertical version.
- Temperature or pressure: a vertical LED column that goes green, then hazard yellow, then red for the top 2 cells (three sprite sets).

## Icon language
- Orthogonal, boxy shapes (machines are drawn square-on), 45-degree chamfers instead of curves.
- Steel with a lit top-left edge, dark bottom-right; hazard stripes only on the dangerous part. Outline `#15181d`.
- Screws, seams and slots as 1 px details. 7-10 colors.
- Upgrade/module icons: a chip or plate with one LED pixel showing its type, so a row of modules reads at a glance.

## Particle and effect language
- Arc sparks (1 px zigzag, 1-tick frames), weld sparks (2-3 px, fall with gravity and bounce), short steam puffs from vents, metal shavings.
- Arcs and weld sparks full-bright; puffs not. Few and fast: 2-5 particles, lifetime 3-8 ticks.
- Sounds: `block.piston.extend` / `block.piston.contract` (1.1-1.4) for mechanisms, `block.iron_trapdoor.open` for panels, `block.dispenser.dispense` for firing, `block.comparator.click` and `block.lever.click` for UI, `block.copper.place` and `entity.iron_golem.repair` for repairs, `block.redstone_torch.burnout` for overheat, `block.beacon.power_select` (1.6) for fully charged.
- Lasers and beams: a 2-frame drawn beam sprite with a jagged 1 px edge, not a smooth glowing line.

## Words
- Short technical nouns and model-style labels; units when they matter.
- Good: "Bore", "Cell Rack", "Mk II Drill".
- Bad (AI-ish): "Quantum Hyper-Core of Infinite Energy", "⚡ POWER SURGE ⚡".

## Do / Don't
- Do: chamfer corners, show screws, seams and vents.
- Do: keep hazard yellow for edges and warnings, LED green for state.
- Do: show unlit LEDs so the gauge reads as a device.
- Don't: black box with a cyan glowing border and a cyan gradient bar (the "sci-fi" AI panel).
- Don't: scanlines, glow, holograms, smooth sliding needles.
- Don't: brushed-metal noise; steel here is flat plates with clear steps.

## Assets in `assets/tech/`
`panel.grid` (chamfered steel, screws, vents, hazard edge, plate face, nine-slice 8), `bar.grid` (LED gauge), `resource_icon.grid` (battery cell), `slot.grid` (steel / hazard rim), `ability_icon.grid` (Bore: hand drill), `particle.grid` (arc spark).
(rendered previews in `assets/tech/png/`, see gallery)
