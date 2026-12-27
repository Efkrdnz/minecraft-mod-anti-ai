# Resource displays: icon rows, segmented gauges, thin bars, vials

All four replace "the bar in a box". Pick by how the value behaves (see the table
in `SKILL.md`). Sizes are in GUI pixels at scale 1.

---

## 1. Icon row (hearts / hunger style)

**What it is.** 10 icons, 9x9, on an 8px pitch (they overlap by 1px), each worth
2 units: full, half, empty sprites. It reads as "how much is left" at a glance
and sits in a vanilla stack, so the player already knows where to look.

**What AI mods do wrong**
- Draw circles with `fill` or reuse the heart texture tinted blue.
- Put the row in a top-left corner with a label "Mana:".
- Show 20 icons at once, or one icon per point (100 icons).
- Animate the whole row with a sine "breathing" pulse.

**What hand-made mods do**
- Own sprites: `full`, `half`, `empty`, plus optional `full_flash` (regen) and a
  container variant (the dark socket drawn behind each icon, like hearts' container).
- Left half filled = half state, like hearts. Draw empty sockets for the whole
  row, then full/half on top.
- Fill order follows the side: left stack fills left-to-right (like health),
  right stack fills right-to-left (like food).
- More than 20 units: scale the units per icon, or stack a second row 10px up
  only if the second row means something (like absorption). Never 3+ rows.
- Low: when the value is in the last icon, swap that icon to a flash frame every
  10 ticks (`tick / 10 % 2`). Food does a 1px shake on low saturation; health
  jiggles at low HP. A 1px vertical offset picked per icon per tick (seeded
  random, like vanilla) is fine; sine offsets are not.
- Regen: the icon that just filled shows its flash frame for 2-4 ticks.

**Shape ideas by resource** (each must still read at 9x9): drops, orbs, flames,
leaves, skulls, gears, crystals, hearts-but-not-hearts (a bolt, a feather).
The silhouette must differ from hearts, food, armor and air or it reads as
vanilla information.

**Code sketch** (any loader): see `../minecraft-gui-hud/examples/before-after.md`
section 1, and `loader-code.md` for the layer and height bookkeeping.

---

## 2. Segmented gauge (one cell per unit)

**What it is.** A row of separate cells (5-12), each a sprite, with a 1px gap.
Use it when whole units matter: dash charges, ammo, spell slots, stacks.

**AI mistake.** A smooth bar with `charges/maxCharges` as the fill. The player
can't count it, so they don't know if one more dash is available.

**Hand-made**
- Cells 5-9 px wide, same height as the stack row (9px) or as the XP bar (5px).
- States: full, empty (sunken socket, see `examples/grids/gauge_cell_rustic.grid`),
  and *recharging* for the next cell. Show recharge progress inside that one
  cell only, cropped bottom-up in whole pixels, or with 2-3 "partly full" frames.
- Big counts (12+): group cells in fives with a 2px gap or a divider sprite,
  like tally marks, so they can be counted.
- If cells are spent by an action, flash the cell that was just spent (2 ticks
  of a bright "spent" frame) so the player connects the press to the cost.

---

## 3. Thin bar (XP / jump / boss bar style)

**What it is.** A 5px tall bar, empty sprite plus a full sprite cropped by
`floor(width * ratio)`. Width 81 (half the XP bar) or 182 (full width) fits
the vanilla grid best.

**AI mistake.** 10-14px tall, flat color, centered in a box at the screen center
or top, `"73/100"` written on it, smooth fill that moves sub-pixel.

**Hand-made**
- Lives near the XP bar: above it at `sh - 32 - 6` (only when it does not clash
  with the item name or the left/right stacks at your GUI width), or *replaces*
  it while active (the horse jump bar does exactly this), or on top of the
  screen like a boss bar for world-level things (an invasion, a ritual).
- The fill sprite has its own shading: light top row, base, dark bottom row; a
  notch or rib every 8-20px (see `examples/grids/tube_tech.grid`). The empty
  sprite is the same frame, sunken.
- Changes snap: crop the fill in whole pixels; if you want motion, add a 1-2
  frame "leading edge" sprite at the fill end, swapped on ticks.
- A number, if it is really needed, sits centered above the bar in the
  vanilla XP-level way (colored text with a 1px dark outline drawn four times).

---

## 4. Vial / tube / gem (the signature resource)

**What it is.** One vertical container that drains and fills: a potion vial,
a glass tube, a soul jar, a crystal. Good for the one resource that *is* the mod.

**AI mistake.** A huge vertical bar on the screen edge with a glow, or a "liquid"
fill made with a sine wave surface.

**Hand-made**
- Small: 9-12 px wide, 16-32 px tall. Stands at the end of the hotbar (right of
  the attack indicator, or left of the offhand slot), or at the top of a stack.
- Two frames (empty, full) drawn as the same object; fill rises from the bottom
  by cropping the full frame in whole pixels (keep the cork/cap from the empty
  frame). See `examples/grids/vial_nature.grid`.
- Liquid surface motion: 2-3 frames of the top fill row with a different pixel
  raised, swapped every 4-6 ticks. Bubbles: 1-2 highlight pixels in the fill that
  move up one pixel per frame. Both are drawn frames, not math.
- Overfilled / overcharged: a separate frame (cracked glass, glowing cap), not a
  brighter tint.

---

## Numbers, labels and colors (all four)
- No label text ("Mana:"). The sprite is the label; teach it once with a tooltip
  in the guide book or the mod page.
- Number only when the player plans with it: small, white with shadow, at the end
  of the row, or colored with outline like the XP level. Never "x/y".
- Each resource gets its own ramp (blue mana, yellow stamina, red rage...). Two
  resources in one mod must differ in silhouette *and* hue, not only hue, for
  color-blind players.
