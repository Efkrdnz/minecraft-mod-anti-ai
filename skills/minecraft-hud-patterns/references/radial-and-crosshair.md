# Radial wheels and crosshair-side indicators

Both live in the middle of the screen, where the player is already looking. That
is why they must be small, drawn, and gone the moment they are not needed.

---

## 1. Radial wheel

**What it is.** Hold a key, a wheel of 4-8 choices appears around the crosshair,
move the mouse toward one, release to pick. Vanilla's model for this is the
F3+F4 game mode switcher: hold, cycle, release, no extra confirmation.

**AI mistakes**
- A circle drawn with `fill` lines or a ring of triangles, anti-aliased, with a
  neon outline and a dark translucent disk behind it.
- The whole wheel rotates or "breathes"; the selected slice scales up smoothly.
- Selection by mouse angle with 1-degree precision and dead zones that change
  with GUI scale.
- A full-screen dark gradient behind it, or the 1.21 blur on top of the world.
- Text names in a ring around it, overlapping at small GUI widths.

**Hand-made**
- **Sectors are sprites**, drawn per position (top, right, bottom, left, and the
  four diagonals for 8). Light stays top-left in every sector, so do not rotate
  one sprite around the circle (see `../minecraft-gui-hud/examples/grids/wheel_sector_top.grid`).
- If you must rotate, only by 90 degrees (stays on the pixel grid, but the light
  turns with it). Any other angle blurs and shimmers.
- **Selected sector = a different sprite** (light outline, like a highlighted
  vanilla button), swapped on the frame the selection changes. Plus one quiet
  click sound per change.
- **Hub** in the middle: shows the selected ability's name in vanilla font with
  shadow (one line), or its icon. Not every name around the ring.
- **Disabled/cooling** sectors: the slot overlay from `cooldown-charge-combo.md`
  on the icon, and the sector's disabled frame.
- **Selection**: accumulate mouse movement since the wheel opened, pick a sector
  when the distance passes a fixed threshold (about 10-20 GUI pixels), by
  quadrant/octant (`atan2` is fine for *choosing*, just never for *drawing*).
  Keep the selection when the mouse stops.
- **Open/close** instantly. A 2-frame open (half-size drawn sprite set, then
  full) is the most motion it needs.
- **Size**: 64x64 (4 sectors) to 96x96 (8), so it fits the smallest
  scaled screen vanilla allows (320x240) with room for labels.
- **Implementation**: a `Screen` that is not a pause screen, with the background
  drawing turned off (override `renderBackground` to do nothing on 1.20.2+, so
  the world stays visible without blur/dim), closed on key release. See
  `loader-code.md` for the key-release check. Hide the crosshair while it is open
  (a Screen already does).

**Size of the wheel by count**

| Choices | Layout |
|---|---|
| 2-3 | not a wheel: a row of slots above the crosshair, pick by scroll or number key |
| 4 | plus shape (top, right, bottom, left) |
| 5-8 | octants; unused octants drawn as empty sockets so the shape stays whole |
| 9+ | two rings or pages; better, let the player choose which 8 go on the wheel |

---

## 2. Crosshair-side indicators

**What it is.** A tiny element touching the crosshair area: charge stages, a
"target locked" corner bracket, a hit marker, a reload tick. The vanilla model is
the attack indicator (a small bar 16x4 under the crosshair in "crosshair" mode).

**AI mistakes**
- A circle that grows and shrinks around the crosshair with a sine pulse.
- Replacing the crosshair texture entirely, or drawing a second crosshair.
- Text under the crosshair ("Charging...", "Locked!").
- Colors that vanish on snow or in caves, or a black box to make them readable.

**Hand-made**
- Keep out of the vanilla crosshair's 15x15 square and the attack indicator area
  (about 16x4, starting 8-9 px below the crosshair center). Put yours beside it
  (left/right), or below the attack indicator.
- Two ways to stay readable:
  1. **Like the crosshair itself**: a white-only sprite drawn with the same
     inverted blending vanilla uses for the crosshair (copy the `blendFuncSeparate`
     call from `Gui.renderCrosshair` in your version, then reset blending). It
     shows on any background without an outline.
  2. **Normal blending with a dark edge** from the sprite's own ramp
     (`examples/grids/crosshair_pills.grid`).
- Show only while relevant: charging, aiming at a target, after a hit for 6-10
  ticks. Hidden in third person (vanilla draws no crosshair there), when F1 is on,
  and when a screen is open.
- Hit marker: 2-3 frames (appear, hold, break into 4 corner pixels), not a fading
  X.
- Respect the player's attack indicator setting: if it is on "crosshair", do not
  put your thing in the same spot; move below it.
