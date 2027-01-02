---
name: minecraft-gui-hud
description: "Vanilla-look UI and GUI code for Minecraft mods: config screens, widgets, toasts, nine-slice, GUI palette, HUD registration per loader. To design a GUI or HUD use minecraft-gui-art."
---

# Vanilla-look UI, and the code under every GUI

**Asked to make, design or restyle a GUI, HUD, menu, bar or boss bar? Go to `minecraft-gui-art` first** (full-screen layers: `minecraft-overlay-art`). It invents and draws a screen of the mod's own, in variants. Following only this page gives a correct grey panel or icon row, the same in every mod.

Stay here for three things: the user wants it to **look like vanilla**; a **config or settings screen**, where vanilla widgets are right; and the **code**: nine-slice, sprites, widgets, HUD registration (`references/loader-apis.md`), which art from `minecraft-gui-art` also uses.

## Why AI UIs all look the same

Asked for "a mana bar", most models write something like this:

```java
// THE AI PANEL - do not ship this
g.fill(x - 2, y - 2, x + 102, y + 12, 0xAA000000);        // translucent black box
g.renderOutline(x - 2, y - 2, 104, 14, 0xFFFF8800);       // bright orange border
g.fill(x, y, x + (int)(100 * mana / max), y + 10, 0xFFFF8800); // orange fill
g.drawString(font, "Mana: " + mana + "/" + max, x + 4, y + 1, 0xFFFFFF);
```

It is readable and it is everywhere. Nothing in it was drawn. Vanilla never does
this: every HUD element is a sprite (hearts, hunger shanks, air bubbles, armor,
the XP bar, the boss bar), and every screen is a textured background.

## Rules

Rules marked (vanilla look) hold when the screen shall look like the game's own. The others always hold.

### Must
- **Draw UI from textures.** Backgrounds, frames, bars, icons, slots: all PNGs.
  `fill()` is only for 1px separators, hover highlights (`0x80FFFFFF` over a slot,
  like vanilla) and debug.
- **Use nine-slice for plain panels that resize** (panels, buttons, tooltips, bars),
  so corners and edges stay crisp at any size. See `references/loader-apis.md`.
- (vanilla look) **Match the vanilla GUI palette** for anything that sits in an inventory-style
  screen. See `references/vanilla-gui-palette.md`. Bevel = light top-left edge,
  dark bottom-right edge, never a flat 1px colored outline.
- (vanilla look, config screens) **Prefer vanilla widgets** (`Button`, `EditBox`, `Checkbox`, `AbstractSliderButton`,
  `ObjectSelectionList`) over custom-drawn ones. They already look right and handle
  narration, focus and keyboard.
- **Stay on the pixel grid.** Integer GUI coordinates only. Texture sizes and
  offsets in whole pixels. No `pose().scale(0.75f)` on text or sprites, no
  fractional positions from `lerp`.
- (vanilla look) **Resource bars as icons or bar sprites**, the vanilla way:
  - icon row: 9x9 icons spaced 8px, like hearts/hunger/air (full, half, empty
    sprites), placed in the vanilla HUD rows (see "Where HUD things go");
  - or a bar: empty-bar sprite plus a filled-bar sprite cropped by width, like the
    XP bar (182x5) and boss bar. The fill is a texture with its own shading, not
    a flat color.
- **Show numbers only when the player needs them.** Vanilla shows the XP level,
  not "1234/2000 XP". Hearts, not "17.5/20 HP".
- **Text: the game's font.** (vanilla look) Container labels `0x404040` without shadow.
  HUD text white with shadow. No TTF fonts unless the user asks; a title in drawn letters is fine.

### Must not
- No translucent black panel with a colored border as the default container.
  (If you truly need a dark floating panel, use the vanilla tooltip style; see the
  palette file. It is a very dark purple, not black, with a purple gradient border.)
- No `fillGradient` backgrounds, rounded-rectangle approximations, drop shadows
  made of stacked alpha rects, or "glow" from repeated outlines.
- No sine-wave pulsing, breathing alpha, or smooth easing on HUD elements.
  If something must flash, swap between two sprites on a tick count, like the
  hearts flashing white when damaged or shaking at low health.
- No one-accent-color UI (all orange, all cyan). Use the element's own colors
  (blue mana orbs with dark blue shading and a light highlight).
- No centered floating HUD box in the middle of the screen. No text-only cooldowns
  like "Fireball: 3.2s".

## Where vanilla-look HUD things go

Vanilla has a layout:

- **Hotbar**: bottom center, 182x22.
- **Left above hotbar**: health, then armor above it.
- **Right above hotbar**: food, then air bubbles above it (when underwater),
  then mount health.
- A new resource bar fits best **as another icon row** on the left or right stack
  (respect the shift when armor/air are visible, as vanilla's `leftHeight` /
  `rightHeight` do; Forge/NeoForge `Gui` expose these), **or as a thin bar near
  the XP bar** (like the jump bar on a horse).
- Cooldowns: the vanilla way is the white sweep over an item (`ItemCooldowns`),
  or a small icon with a darkening overlay that shrinks in steps. Put ability
  icons near the hotbar (offhand slot side), not in a corner box.
- Corner HUDs (top-left info) are for debug-like info only.

## Screens

- Slots are 18x18 on an 18px pitch. (vanilla look) Inventory rows start at x=8, and
  176x166 is the usual background.
- (vanilla look) The title sits at (8, 6), "Inventory" label at (8, imageHeight - 94), both
  `0x404040`, no shadow.
- Tabs, scroll bars, arrows, progress arrows (furnace), flames: all sprites, with
  "hover" and "disabled" variants as separate sprites.
- Animated parts (a progress arrow, a bubbling bottle) fill by cropping the
  sprite, in whole pixels.
- Ability trees, maps, shops and the like: `minecraft-gui-art`. (vanilla look) A drawn
  frame texture, the way the advancements screen and the book screen do it.

## Procedure

1. Decide where it lives (screen, HUD row, near hotbar) using the layout above.
2. Draw or generate the sprites first (`minecraft-pixel-art`): frame/background,
   fill, icons, hover/disabled variants. Keep a tiny palette.
3. Register them the loader/version way (`references/loader-apis.md`).
4. Render with `blit`/`blitSprite` at integer positions. Animate by switching
   sprites on `tickCount`, not by time-based floats.
5. Check at GUI scale 2, 3 and 4 and in "Auto"; nothing may blur or shimmer.
6. Run `minecraft-ai-tells-audit` on the result.

## Pattern catalog

Do not default to one bar. Pick the pattern that fits the resource or screen,
then give it the look of the mod's style. **The look comes from
`minecraft-art-styles`** (vanilla, rustic, arcane, tech, nature, eldritch,
infernal, frost, celestial, steampunk, system, cozy); the patterns below only fix
shape, placement and behaviour.

- `references/hud-patterns.md` (16): icon row with half states and overflow row,
  segmented gauge, tube/vial with drawn glass, XP-slot/dual bar, crosshair
  indicator, ability slots with cooldown and charge pips, digit-sprite combo
  counter, radial wheel, boss/target bar, status-effect icons, toasts, in-world
  markers and damage numbers, item bar/decorations/tooltip images, edge vignette,
  compass strip, hotbar-attached charge meter.
- `references/screen-patterns.md` (11): container menu, tabbed screen, skill tree,
  book/scroll/codex, quest journal list, crafting station with progress, config
  screen, map panel, dialogue box, shop/trade, modal confirm.
- `references/layout-recipes.md`: grid units, HUD row alignment
  (`leftHeight`/`rightHeight`), GUI scale testing, text sizing, and which sprites to
  redraw when applying a style to a pattern.
- `examples/grids/`: vanilla-style source grids for a segmented gauge cell, charge
  pip, skill-tree node and radial wheel sector.

## Files
- `references/vanilla-gui-palette.md`: exact vanilla colors, bevels, sizes.
- `references/loader-apis.md`: nine-slice, sprites and HUD registration per
  loader and version.
- `examples/before-after.md`: the AI version and the hand-made version of a
  mana bar, a cooldown, an ability selection screen.
- `references/hud-patterns.md`, `references/screen-patterns.md`,
  `references/layout-recipes.md`: the pattern catalog above.
- `examples/grids/*.grid`: pattern sprites (render with
  `../minecraft-pixel-art/scripts/pixelgrid.py`).

## See also

- `minecraft-gui-art`: a GUI or HUD with a design of its own. `minecraft-overlay-art`: full-screen layers.
- `minecraft-art-styles`: pick the look (palette, frame, gauge form) before drawing any panel.
- `minecraft-hud-patterns`: the full library of HUD element shapes (orb rows, cells, wheels, in-world markers) and where to place them.
- `minecraft-container-screens`: chests, machines and other slot screens (18 px grid, progress arrows, fluid gauges).
- `minecraft-books-tooltips`: tooltips, guide books, codex and scroll screens.
- `minecraft-terms-gui-hud`: exact words with pixels and ticks for a screen or HUD prompt.
