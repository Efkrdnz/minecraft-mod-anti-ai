# Cooldowns, charge stages and combo displays

These are all "time" values. AI mods show time as text or as smooth motion.
Hand-made mods show it as a picture that changes in steps.

---

## 1. Ability slot with cooldown overlay

**What it is.** An 18x18 slot frame sprite with a 16x16 ability icon at +1,+1,
plus an overlay that shrinks while the ability recharges. It is the item-cooldown
look players already know from ender pearls and shields.

**AI mistakes**
- `"Dash: 3.2s"` in a corner, or a countdown number over the icon every frame.
- A radial pie drawn with a triangle per degree, often anti-aliased, often
  spinning the wrong way.
- Grayscale via shader or tint on the whole icon.
- Slot in the screen corner, far from where the player looks.

**Hand-made**
- Place slots beside the hotbar: left of the offhand slot, or right of the hotbar
  past the attack indicator spot (`loader-code.md` has the numbers). 1-4 slots in
  a row on an 18-20px pitch. 5+ abilities: show the active ones, put the rest in
  a radial wheel.
- Overlay, the vanilla way: a translucent rectangle that covers the lower part of
  the 16x16 icon and whose top edge moves down in whole pixels as time passes.
  Vanilla uses white `0x7FFFFFFF` over items; a dark `0x7F000000` reads better
  over bright ability icons. Both are fine; pick one for the whole mod.
  ```java
  // ratio = remaining / total, 1 → 0
  int h = Mth.ceil(16 * ratio);
  if (h > 0) g.fill(x + 1, y + 1 + 16 - h, x + 17, y + 17, 0x7F000000);
  ```
- Alternative for a stronger style: a drawn **step indicator** in the slot corner
  with 4-8 frames picked from the ratio (`examples/grids/cooldown_hourglass.grid`:
  `frame = 4 - Mth.ceil(ratio * 4)`), or a drawn shade sprite cropped like above.
- Ready: swap the slot frame to a `slot_ready` sprite for 3-4 ticks and play one
  soft sound (for example `UI_BUTTON_CLICK` at low volume, or a sound that fits
  the ability's material). No glowing outline, no bounce.
- Not usable (no resource, wrong state): draw a `slot_disabled` frame or a dark
  overlay over the whole icon, and keep the cooldown overlay on top if both apply.
- Key hint: the bound key in small text (vanilla font, shadow) under or on the
  slot's bottom-right corner, like item counts. Use the real key name from the
  `KeyMapping` (`getTranslatedKeyMessage()`), not a hard-coded "R".
- Numbers: only for long cooldowns (30 s+), whole seconds, in the item-count spot.

---

## 2. Charge stages (hold to charge)

**What it is.** A value that builds while a key or mouse button is held: a spell
wind-up, a charged jump, a heavy swing. Vanilla shows this with the bow pulling
frames, the crossbow's three loading sounds, and the attack indicator under the
crosshair.

**AI mistakes**
- A smooth percentage bar that fills linearly, centered mid-screen.
- `"Charging... 47%"` in the action bar every tick.
- Particles spiraling around the player as the only feedback.

**Hand-made**
- 3-5 stages. Each stage is a sprite (`examples/grids/crosshair_pills.grid` has
  4) shown near the crosshair or as the item's own model frames (like the bow).
- Every stage change plays a sound once (crossbow-style: start, middle, end; a
  rising pitch per stage is fine, chosen from a small table, not a formula per tick).
- Full charge has its own frame and holds it; if over-holding is punished, the
  last frame swaps every 4 ticks as a warning.
- Release before the first stage: nothing is shown or the indicator drops back
  to empty at once. No fade-out.

---

## 3. Combo display

**What it is.** A count of hits or actions inside a time window, that resets if
the player waits too long.

**AI mistakes**
- A big number in the middle of the screen that scales up on every hit, shakes,
  changes color through a rainbow and fades with an easing curve.
- "COMBO x5!" in chat or titles.

**Hand-made**
- **Pips**: a row of 3-5 small sprites (`examples/grids/combo_pip_arcane.grid`),
  under the crosshair or under the ability slot. Each hit lights the next pip
  (sprite swap) and plays one short sound.
- **Window timer**: show the remaining window by dimming the pips one by one from
  the end, a step every N ticks, or by a 1px tall thin bar under the pips cropped
  in whole pixels. When it runs out, all pips go to unlit on the same tick.
- Max combo: the whole row swaps to a "max" frame (different shape or a ring
  around each pip), not a color cycle.
- Counts above the pip count (a 20-hit combo): pips stay full and a small number
  appears next to them in vanilla font with shadow. No scaling.

---

## 4. Stacks, charges and ammo on a slot
- Up to 5: pips under the slot (`../minecraft-gui-hud/examples/grids/charge_pip.grid`,
  3x3 on a 4px pitch).
- More: a number in the item-count spot (bottom-right, white, shadow).
- The next charge recharging: the cooldown overlay on the slot, while the pips
  show how many are ready. Two values, one widget, both readable.
