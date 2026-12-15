# Before / after: GUI and HUD

Code is NeoForge 1.21.1 / Mojang mappings. Adapt calls with `references/loader-apis.md`.

---

## 1. Mana bar

### Before (AI default)
```java
int x = 10, y = 10;
g.fill(x - 2, y - 2, x + 102, y + 12, 0xAA000000);
g.renderOutline(x - 2, y - 2, 104, 14, 0xFF00FFFF);
float pulse = 0.75f + 0.25f * Mth.sin(time * 0.1f);
g.fill(x, y, x + (int)(100 * ratio), y + 10, FastColor.ARGB32.color((int)(255 * pulse), 0, 255, 255));
g.drawCenteredString(font, (int) mana + " / " + (int) max, x + 50, y + 1, 0xFFFFFF);
```
Problems: top-left corner box, flat cyan, pulsing alpha, numbers nobody asked for,
looks like every other AI mod.

### After (hand-made)
Sprites in `textures/gui/sprites/hud/`:
- `mana_empty.png` 9x9: dark blue-gray orb outline, hollow.
- `mana_half.png` 9x9: left half filled.
- `mana_full.png` 9x9: blue orb, 4 shades (dark navy edge, blue, light blue,
  one near-white highlight pixel at top-left).
- `mana_full_blink.png` 9x9: same, lighter, used for 2 ticks after regen.

```java
// right side, above food, like air bubbles
int right = g.guiWidth() / 2 + 91;
int top = g.guiHeight() - gui.rightHeight;
int units = Mth.ceil(mana / max * 20f);           // 20 half-orbs = 10 icons
for (int i = 0; i < 10; i++) {
    int ix = right - i * 8 - 9;
    ResourceLocation s = units >= i * 2 + 2 ? MANA_FULL
                       : units == i * 2 + 1 ? MANA_HALF : MANA_EMPTY;
    if (s != MANA_EMPTY && blinkTicks > 0 && (blinkTicks / 2) % 2 == 0) s = MANA_FULL_BLINK;
    g.blitSprite(s, ix, top, 9, 9);
}
gui.rightHeight += 10;
```
No box, no numbers, sits in the vanilla stack, blinks on regen the way hearts do.

Alternative: a 81x5 bar sprite pair (`mana_bar_empty`, `mana_bar_full`) under the
food row, filled by cropping in whole pixels.

---

## 2. Ability cooldown

### Before
```java
g.drawString(font, "§bDash §7- §f" + String.format("%.1f", cd / 20f) + "s", 5, 5, 0xFFFFFF);
```

### After
- `ability/dash.png` 16x16 icon, drawn like an item.
- Draw it in an 18x18 slot frame sprite left of the offhand slot.
- While cooling down, draw a darkening overlay that shrinks from top to bottom in
  whole pixels: `int h = Mth.ceil(16 * cd / (float) maxCd); g.fill(x, y + 16 - h, x + 16, y + 16, 0x7F000000);`
  (same shape as the vanilla item cooldown, which uses white `0x7FFFFFFF`; `fill` is fine here because it is
  a darkening overlay on top of a sprite, not the art itself).
- When ready, flash the slot frame to a `slot_ready` sprite for 4 ticks.

---

## 3. Ability selection screen

### Before
A full-screen `fillGradient(0xC0101010, 0xD0101010)`, a centered black box with a
purple border, ability names in a list with "▶" arrows, hover = purple text glow.

### After
- One background texture, 176x166 or similar, drawn as a page or a stone tablet
  with the vanilla bevel, using the mod's own palette.
- Abilities as 16x16 icons in 18x18 slots on an 18px grid. Locked = `ability/locked`
  sprite with a dark overlay, not grayed-out text.
- Hover: vanilla slot highlight `0x80FFFFFF`, and the name/description in a normal
  vanilla tooltip (`g.renderTooltip(font, lines, Optional.empty(), mx, my)`).
- Title at (8, 6) in `0x404040`, no shadow.
- Let vanilla draw the background blur/dim (1.21+); do not paint your own.
