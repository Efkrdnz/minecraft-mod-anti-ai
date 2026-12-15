---
name: minecraft-hud-patterns
description: Use when a Minecraft mod (Forge, NeoForge, Fabric, MCreator; 1.20.1, 1.21.x and others) needs any HUD or overlay element - a resource display (mana, stamina, rage, heat, souls, sap), cooldown or ability slot, charge or combo counter, radial ability wheel, crosshair-side indicator, marker above a mob or block, or status icons - and you are about to reach for "one bar in a box". Gives a library of hand-made patterns (icon rows, segmented gauges, thin bars, vials, sweep/hourglass cooldowns, pips, wheels, in-world markers), what AI mods get wrong with each, variants per art style, placement next to vanilla HUD, GUI-scale rules, and when to show or hide.
---

# HUD patterns: many shapes, not one bar

`minecraft-gui-hud` says *how* to draw HUD art (textures, nine-slice, vanilla
palette). This skill says *which shape* to use. The AI habit is to answer every
HUD request with the same thing: one horizontal bar in a dark box in a corner. A
hand-made mod picks a shape that matches what the value *is* and where the
player's eyes already are.

Load with it: `minecraft-gui-hud` (rendering rules, palette, loader sprite APIs),
`minecraft-pixel-art` (drawing the sprites), `minecraft-art-styles` (the palette
and frame language of each style), `minecraft-ai-tells-audit` (final pass).

## Pick the pattern from the value, not from habit

| The value is... | Use | Not |
|---|---|---|
| A pool that drains and refills, 10-40 units (mana, stamina, souls) | **Icon row** (9x9 on 8px, 10 per row, full/half/empty) in the left or right stack | a 100px bar with "73/100" |
| A pool where whole units matter (3 charges, 5 dash stacks) | **Segmented gauge** or **pips**: one sprite per unit | a smooth bar you can't count |
| A big, slow pool or a progress (heat, corruption, XP-like) | **Thin bar** 5px tall, near or above the XP bar, filled by whole-pixel crop | a 12px bar mid-screen |
| One special liquid-like resource, the mod's signature | **Vial / tube / gem** shape, vertical, beside the hotbar | a floating panel |
| An ability that has a cooldown | **Ability slot** with a shrinking overlay, or a stepped **hourglass/dial** corner sprite | "Fireball: 3.2s" text |
| A charge being built while holding a key | **Stage sprites** near the crosshair (3-5 stages, a click per stage) | a smooth % bar |
| Hits chained in a short window (combo) | **Pips** that light one by one, empty after a timeout in steps | a big number that scales and shakes |
| Choosing one of 4-8 abilities | **Radial wheel** (hold key, release to pick) | a vertical text list in a box |
| Something about a mob or block in the world | **In-world marker** above it (billboard sprite, frame bob) | an arrow or text in the HUD pointing at it |
| A buff/debuff on the player | A real **MobEffect** with an 18x18 icon, or a **status strip** | a chat line or action-bar spam |

Two values that change together can share one widget (a slot with a cooldown
overlay *and* charge pips under it). Two unrelated values never share one box.

## Pattern library (details in `references/`)

| Pattern | File | One-line rule |
|---|---|---|
| Icon rows, segmented gauges, thin bars, vials/tubes | `resource-displays.md` | One sprite per unit, sized and spaced like hearts; bars crop in whole pixels. |
| Cooldown slots, charge stages, combo pips | `cooldown-charge-combo.md` | Show time as a shrinking overlay or stepped frames; show stages as sprites with a sound. |
| Radial wheels, crosshair-side indicators | `radial-and-crosshair.md` | Sectors are drawn sprites, rotations only by 90 degrees; crosshair helpers leave the 15x15 crosshair alone. |
| Markers above entities and blocks | `in-world-indicators.md` | Billboard a small sprite at a fixed size; respect distance, line of sight and F1. |
| Status icons and effect strips | `status-icons.md` | Use real MobEffects where possible; otherwise an 18x18 icon strip with frame-swap warnings. |
| Placement, GUI scale, pixel grid, show/hide | `placement-scale-visibility.md` | Anchor to the hotbar, never to a corner by default; integer coords at every scale; show on change. |
| Every pattern per art style | `style-variants.md` | Same pattern, the style's own frame, ramp and ornament. |
| Loader code (Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1) | `loader-code.md` | Layer registration, HUD height bookkeeping, world-space quads, input for wheels. |

## Rules that hold for every pattern

### Must
- **Each pattern is sprites.** Full, half, empty, flash, disabled: separate drawn
  frames. The only `fill()` allowed is the vanilla-style translucent cooldown
  overlay and the slot hover highlight.
- **Fit the vanilla HUD.** Stack on `leftHeight` / `rightHeight`, sit by the
  hotbar, or near the crosshair. Never cover the hotbar, hearts, food, XP number,
  selected item name, action bar, boss bars, effects, toasts or chat.
- **Whole GUI pixels.** Integer positions, integer crops, no non-integer
  `pose().scale`, no `partialTick` in positions. Rotate only by 90 degrees.
- **Change state by swapping frames on ticks.** Flash = 2-4 ticks of a lighter
  frame. Low = the last unit swaps frames every 10 ticks. No sine, no easing.
- **Show it only when it means something.** Full and idle for ~3 s = hidden, like
  the air bubbles. Hidden on F1, in spectator, and (for survival resources) in
  creative.
- **One sound per state change that the player must notice** (ready, stage
  reached, empty). Vanilla sound events at a set pitch, never per tick.
- **Read at GUI scale 1 to 4**, on snow and in a dark cave. A dark outline from
  the element's own ramp does this; a black box behind it does not.

### Must not
- No single bar for everything. No box behind a HUD element. No corner panel.
- No numbers unless the player plans with them (and then small, vanilla font,
  shadowed, next to the element, like the XP level).
- No smooth radial pie built from hundreds of triangles; no rotating rings.
- No scaling "pop", shaking, bouncing or glowing outlines on combo/charge.
- No duplicate of vanilla info (your own health bar, your own effect list).

## Procedure
1. Name the value and how it behaves (pool, stacks, timer, stage, choice, target).
2. Pick the pattern from the table; pick the art style (`minecraft-art-styles`)
   and look up its variant in `references/style-variants.md`.
3. Decide placement and visibility (`references/placement-scale-visibility.md`).
4. Draw every frame as a `.grid` with `minecraft-pixel-art/scripts/pixelgrid.py`;
   start from a file in `examples/grids/` if one fits. Lint the PNGs.
5. Register and draw it the loader way (`references/loader-code.md`).
6. Test: GUI scale 1-4 and Auto, 854x480 window, F1, creative, spectator,
   underwater (air row), riding a horse (mount health and jump bar), with 3+
   effects active, with a boss bar showing.
7. Run `minecraft-ai-tells-audit`.

## Examples (`examples/`)
`examples/preview/before_after.png` shows the same HUD without and with this
skill (a mockup at GUI scale 3, not an in-game screenshot; `before.png` and
`after.png` are the two halves).

Eight hand-drawn sprites, one per pattern family, in six art styles. Each `.grid`
says where it goes and how its frames are used; rendered strips and 12x previews
are in `examples/png/`. All frames pass `texture_lint.py` as GUI sprites.

| File | Pattern | Style | Frames |
|---|---|---|---|
| `orb_row_eldritch.grid` | icon row, 9x9 | dark/eldritch | full, half, empty |
| `gauge_cell_rustic.grid` | segmented gauge cell, 7x9 | rustic wood-and-iron | full, empty |
| `tube_tech.grid` | thin 4-cell bar, 33x5 | tech/industrial | empty, full |
| `vial_nature.grid` | vertical vial, 9x16 | nature/organic | empty, full |
| `cooldown_hourglass.grid` | stepped cooldown, 7x8 | vanilla-faithful | 100/75/50/25 %, ready |
| `combo_pip_arcane.grid` | combo/charge pip, 5x5 | arcane/runic | lit, unlit |
| `crosshair_pills.grid` | crosshair-side charge, 21x9 | vanilla-faithful | 0, 1/3, 2/3, full |
| `target_marker.grid` | in-world marker, 7x7 | vanilla-faithful (crimson) | up, down |

Render one: `python ../minecraft-pixel-art/scripts/pixelgrid.py examples/grids/vial_nature.grid -o <assets>/textures/gui/sprites/hud/sap_vial`
(writes `sap_vial_0.png`, `sap_vial_1.png`, one sprite per frame).

## Checklist (before calling a HUD element done)
- [ ] The pattern matches the value (pool / stacks / timer / stage / choice / target).
- [ ] Every state is a drawn frame; no `fill` art, no gradient, no box behind it.
- [ ] Placed in a vanilla zone, using `leftHeight`/`rightHeight` or a computed
      offset on Fabric; moves up when armor, air or mount rows appear.
- [ ] Nothing overlaps the hotbar, item name, action bar, boss bars, effects, toasts.
- [ ] Integer coordinates and crops at GUI scale 1, 2, 3, 4 and Auto; no shimmer.
- [ ] State changes are tick-based frame swaps; nothing uses `sin`/`cos`/lerp.
- [ ] Hidden on F1 and in spectator; idle-and-full hides after a short delay.
- [ ] Numbers shown only where the player plans with them.
- [ ] One sound per important change, none per tick.
- [ ] Art follows one style from `minecraft-art-styles`; outline is a dark ramp
      color, not `#000000` (vanilla-faithful panels excepted).
- [ ] PNGs pass `texture_lint.py`; placeholders are named as placeholders to the user.
