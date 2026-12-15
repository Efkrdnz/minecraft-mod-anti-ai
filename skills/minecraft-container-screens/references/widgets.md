# Widgets inside container screens

Every widget here follows one pattern: **an empty state drawn into the background
texture, a full or active state drawn on top by code, cropped or swapped in whole
pixels, driven by synced integers.** Code below is NeoForge 1.21.1 / Mojang names
with 1.20.2+ sprites; the 1.20.1 sheet version and Fabric names are in
`loader-notes.md`.

---

## Progress arrow

- Empty arrow is part of the background; the full arrow is a sprite with the same
  silhouette (`examples/grids/progress_arrow.grid`, 24x16, frames 0/1, rustic 2/3).
- Width in pixels from synced ints, never from a float lerp:
  ```java
  int w = menu.progress() * 24 / Math.max(1, menu.maxProgress());   // whole pixels
  if (w > 0) g.blitSprite(ARROW_FULL, 24, 16, 0, 0, leftPos + 79, topPos + 34, w, 16);
  ```
- Point it the way items flow. Down if the output is below. Two outputs: one arrow
  that forks, drawn as one sprite.
- **AI version**: `"Progress: 45%"`, a green `fill()` bar, an `→` character, a
  smooth bar that slides with `partialTick`.
- **Style variants**: rustic = carved groove that fills with iron or juice;
  arcane = a row of 4-6 rune glyphs that light one by one (sprite swap per glyph);
  tech = arrow or a piston/conveyor strip with 2-3 animation frames while running;
  nature = a vine that grows along a path (crop along the path, 3-4 leaf frames);
  eldritch = a crack that spreads, or an eye that opens in 4 frames.
- Tooltip on hover: remaining time ("4s") or percent, only if the player asked for
  it in config or it is useful (long recipes).

## Fuel flame / burn indicator

- 14x14, lit sprite cropped from the top so it burns down
  (`examples/grids/fuel_flame.grid`):
  ```java
  if (menu.isLit()) {
      int k = menu.litTime() * 13 / Math.max(1, menu.litDuration());   // 0..13
      g.blitSprite(FLAME_LIT, 14, 14, 0, 13 - k, leftPos + 56, topPos + 36 + 13 - k, 14, k + 1);
  }
  ```
- Fuel that is not fire gets its own symbol: a coal glow (rustic), a charging
  crystal (arcane), a battery cell (tech), a sun disc for solar, a sap drop.
  Same size, same crop direction rule (it empties the way the resource is used up).

## Energy gauge

- Frame + window. Window bottom-up. **Segment it** into 4px cells (or 2px notches)
  and snap the fill to whole cells: it reads as a gauge and hides the 1px jitter
  when energy changes every tick (`examples/grids/energy_gauge.grid`).
  ```java
  int cells = (int) ((long) menu.energy() * 11 / Math.max(1, menu.maxEnergy()));  // 0..11
  int h = cells * 4;
  if (h > 0) g.blitSprite(ENERGY_FULL, 12, 48, 0, 46 - h, leftPos + 10, topPos + 17 + 46 - h, 12, h);
  ```
  (window bottom at y = 46 of the 48px sprite; adjust if your frame differs)
- Tooltip: `12,000 / 50,000 FE`, plus `+40 FE/t` while charging. Format with the
  player's locale or plain thousands separators. Not on the panel.
- Color: the style's energy color with a 3-step ramp (amber, red, blue, green...).
  **Not** a red→yellow→green gradient and not neon cyan.
- Low energy: swap the top cell to a dim/blinking sprite every 10 ticks, like
  hearts at low health. No alpha pulsing.

## Fluid tank

1. Background: the empty tank frame (`fluid_tank.grid` frame 0).
2. Fluid: the fluid's own still texture from the block atlas, tinted with its
   client color, tiled in 16x16 pieces from the bottom, the top piece cropped.
3. Overlay: the frame with tick marks and a transparent window (frame 1), on top.

- The fluid is never a flat blue rect. Lava looks like lava because it is lava.
- Gaseous fluids (lighter than air in your mod) may fill top-down; say so in the
  tooltip.
- Tooltip: fluid name, `1,200 / 4,000 mB`. Shift for the registry id if you like.
- Put a bucket-in slot above and a bucket-out slot below next to the tank, or
  accept buckets by clicking the tank (then show it in the tooltip).
- Easiest correct renderer: copy what JEI's `FluidTankRenderer` (or EMI's fluid
  widget) does for your version: get the sprite, set the tint, draw tiled pieces,
  reset the color.

## Tabs

- Top tabs 28x32 (`tab.grid`), side tabs 32x28 (rotate the drawing, keep light on
  top-left). Unselected: darker face, drawn **before** the panel so the panel
  covers its bottom 4px. Selected: panel face color, drawn **after** the panel so it
  covers the panel's top edge and reads as one piece.
- Content: a 16x16 item icon (`g.renderFakeItem(stack, x+6, y+9)` on a top tab),
  never a text label, never an emoji. Name in the tooltip.
- Max 5-6 tabs per edge; more means the screen is doing too much.
- Tabs outside the panel bounds must be reported to JEI/EMI/REI.
- **AI version**: colored rectangles with centered text, an underline under the
  active tab, tabs floating with a gap.

## Buttons and toggles

- Prefer vanilla `Button` (nine-slice sprites, narration, focus) for text buttons
  and `ImageButton` + `WidgetSprites(enabled, disabled, enabledFocused,
  disabledFocused)` (1.20.2+) for icon buttons. 1.20.1: `ImageButton` with a sheet
  region and a y-offset per state.
- Small icon buttons: 16x16 or 18x18, raised bevel (light top-left), pressed state
  is the sunken bevel and the icon moves 1px down-right.
- Toggle (on/off, redstone mode, auto-eject): one button that cycles, showing the
  current mode as an icon (a redstone torch lit/unlit item, a gunpowder for
  "ignore"), mode name in the tooltip. Not "ON/OFF" text, not a green/red square.
- Text on buttons: white with shadow (vanilla button text), short verbs ("Start",
  "Eject"), lang keys.
- **AI version**: rounded rectangles from `fill()` with corner pixels removed,
  hover = brighter fill, a gradient, a drop shadow, an emoji or ✓/✗.

## Side configuration

The thing that most often turns into a spreadsheet of colored squares.

- Lay the six faces out as an **unfolded block** (cross shape): Up on top, then
  Left / Front / Right / Back across the middle, Down below. 10x10 pips
  (`side_config.grid`) with 1px gaps, or 16x16 if you draw the machine's own face
  textures in them.
- Even better: draw the machine block's real face textures (front with its
  furnace mouth, sides, top) scaled to 16x16, and put a small colored corner flag
  or border sprite on them for the mode. Players recognize their machine.
- Mode by sprite (off / input / output / both) AND tooltip ("North: Input"), so
  it never relies on color alone. Use blue/orange/green with 3-step ramps; avoid
  pure red/green pairs.
- Relative faces (Front, Left...) over compass letters, unless the mod is about
  pipes and compass matters.
- Put it on a side tab panel (slides out from the right, 8px-framed, same style),
  not on the main panel. Report it to JEI/EMI/REI.

## Recipe-book style side panel

For a list of recipes, upgrades, a filter list or a "codex" beside the machine:
- Vanilla's recipe book is a ~147x166 panel left of the container; when open, the
  container moves right (vanilla shifts it by 77). Reuse that idea: your panel sits
  flush on the left, same height as the main panel, and the main screen moves
  right so the pair stays centered. Don't overlap the main panel.
- Toggle it with a 20x18 icon button at the vanilla recipe-book button spot
  (left side, near the crafting area) or on a tab.
- Inside: a grid of 25x25 sunken cells (or the machine's slot frame) with item
  icons, a 12x15 scroll thumb in a sunken track, and a search box (`EditBox`).
  Page arrows are sprites.
- If you only want recipe lookup, **don't build this**: register a JEI/EMI/REI
  click area on the arrow instead. Players already have those mods.

## Scroll bars

- Track: a sunken 14px-wide strip in the background. Thumb: 12x15 raised sprite
  (`scroll_thumb.grid`), disabled sprite when nothing to scroll.
- Position in whole pixels: `int y = trackTop + (int) ((trackH - 15) * scroll)`.
- Mouse wheel and drag both, like the creative inventory.

## Tooltips over widgets

- Override `renderTooltip` (or check in `render` after `super.render`) and use
  `isHovering(x, y, w, h, mouseX, mouseY)` with the widget's menu-relative box.
- Draw with `g.renderComponentTooltip(font, lines, mouseX, mouseY)` (1.20.1) or
  `g.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY)`. Vanilla
  tooltip look; don't draw your own black box.
- Lines: name first (white), value lines gray (`ChatFormatting.GRAY`), hints dark
  gray. No `§b§l`, no icons made of Unicode symbols.

## Animated idle states

A running machine can show it: a 2-4 frame sprite (spinning gear, bubbling
liquid, flickering coal) switched every 2-4 ticks by `tickCount`, only while
running. The background stays still. No sine bobbing, no alpha breathing.
