---
name: minecraft-container-screens
description: "Slots and code of Minecraft container screens: chests, furnaces, machines, crafting stations, backpacks. Slot grid, progress, fluid and energy gauges, tabs, JEI/EMI/REI. Look: minecraft-gui-art."
---

# Container and machine screens, the hand-made way

**For how the screen looks, go to `minecraft-gui-art` first.** There the chest or machine becomes a drawn thing with its slots in it, in variants. This skill holds what must be right under any art (slot positions, menus, quick move, syncing, gauges, recipe viewers), and the quick way to a plain vanilla-like panel (`references/style-variants.md`, `scripts/compose_screen.py`). Where a rule below speaks of the bevel, the grey panel, x=8 or 176x166, it means that vanilla-like panel.

A container screen is the one GUI every player opens a hundred times. Players have
the vanilla furnace and chest burned into their eyes, so any screen that ignores the
slot grid, the inventory position or the bevel looks wrong at once, and AI-made
machine screens almost always do.

This skill is the container-specific layer on top of `minecraft-gui-hud`. For the
palettes of each art style load `minecraft-art-styles`; for drawing the PNGs load
`minecraft-pixel-art`; finish with `minecraft-ai-tells-audit`.

## What AI-made machine screens look like

```java
// THE AI MACHINE SCREEN - do not ship this
imageWidth = 200; imageHeight = 180;                              // round numbers, not the slot grid
g.fill(leftPos, topPos, leftPos + 200, topPos + 180, 0xEE1A1A2E);  // flat dark panel
g.renderOutline(leftPos, topPos, 200, 180, 0xFF00E5FF);           // neon border
for (Slot s : menu.slots) g.fill(leftPos + s.x, topPos + s.y, leftPos + s.x + 16, topPos + s.y + 16, 0xFF2A2A40);
g.fill(leftPos + 80, topPos + 40, leftPos + 80 + (int)(40 * progress), topPos + 46, 0xFF00FF88); // green bar
g.drawCenteredString(font, "§b§lCRUSHER", leftPos + 100, topPos + 6, 0xFFFFFF);
g.drawString(font, "Energy: " + energy + " / " + max + " FE", leftPos + 10, topPos + 60, 0x00E5FF);
g.drawString(font, "Progress: " + (int)(progress * 100) + "%", leftPos + 10, topPos + 70, 0xFFFFFF);
```

The tells, in order of how fast a player spots them:
1. Flat dark panel, 1px saturated border, no bevel, no texture (the AI panel).
2. Slots drawn with `fill()`, flat, no sunken bevel, or 1px off the item (frame drawn
   at the slot position instead of one pixel up-left).
3. Player inventory missing, moved, or not at x=8 on the 18px grid.
4. Progress as text ("Progress: 45%"), as a flat green fill rect, or as a "→" glyph.
5. Energy as text on the panel and/or a red-to-green gradient bar; fluid as a flat
   blue rectangle instead of the fluid's own texture.
6. Centered, colored, bold, shadowed title; `§` codes in labels.
7. Rounded web-style buttons drawn with `fill()`, hover color swaps, "ON/OFF" text.
8. Side configuration as six squares with letters N S E W U D.
9. Tabs and side panels drawn outside the screen without telling JEI/EMI/REI, so
   they sit under the item list.
10. Numbers everywhere, sizes like 200x180 or 300x250 that do not fit GUI scale 4.

## Rules

### Must
- **Build the background from drawn parts on the slot grid.** 176 wide is the
  standard; height follows the content (166 with the player inventory at y=84).
  Use `scripts/compose_screen.py` to place a nine-slice panel, slot frames and
  widgets at exact pixels from a JSON layout.
- **Slots are 18x18 frames on an 18px pitch.** A menu `Slot` at (x, y) is the
  16x16 item area; its frame goes at (x-1, y-1). Sunken bevel: dark top/left,
  light bottom/right. Output slots read deeper: a 26x26 frame at (x-5, y-5).
- **Player inventory exactly like vanilla**: 3 rows at (8, 84 + row*18), hotbar
  4px lower at (8, 142), "Inventory" label at (8, imageHeight - 94). If the
  container is taller, move all of it down together and keep the 8px bottom margin.
- **Labels are font text, not baked into the PNG.** Title at (8, 6) left-aligned,
  `0x404040`, no shadow, no `§` codes. On dark style faces use the style's light
  label color, still without shadow (see `references/style-variants.md`).
- **Every moving part is an empty sprite in the background plus a full sprite drawn
  on top, cropped in whole pixels.** Arrow left to right, flame top down (burns
  out), gauges bottom up. Snap segmented gauges to whole cells.
- **Fluids use the fluid's own still texture**, tinted with its client color and
  tiled in 16px pieces from the bottom, under a frame with tick marks.
- **Numbers go in tooltips** over the gauge or arrow (`1,200 / 4,000 mB`, `75%`),
  not printed on the panel.
- **Buttons and toggles are sprites with states** (normal, hovered, pressed or on,
  disabled). Prefer vanilla `Button`/`ImageButton`/`WidgetSprites`. Put an item
  icon on a button (redstone dust, a torch, a hopper) instead of a drawn glyph or
  words.
- **Report every pixel you draw outside `leftPos..leftPos+imageWidth`** (tabs,
  side panels) to JEI, EMI and REI (`references/loader-notes.md`).
- **Fit GUI scale 4 at 1080p**: everything, side tabs included, inside 480x270.
- **Match the screen to the block's art style**, and keep the slot grid and
  inventory position the same in every style (`references/style-variants.md`).

### Must not
- No `fill()` panels, `renderOutline` borders, `fillGradient` gauges, or rounded
  rectangles. `fill()` is only for the slot hover highlight and 1px debug.
- No sine pulsing on a ready machine, no smooth sub-pixel progress, no glow
  outlines. A working machine shows it by sprite swaps on tick counts.
- No custom full-screen dim or blur: 1.20.2+ draws the background for you, and
  1.21.x crashes if you blur twice in a frame.
- No `pose().scale()` on labels to fit text; shorten the text.
- No GUI wider than 256 or taller than about 222 (a 6-row chest) without a reason.

## Layout in one picture (standard 176x166 machine)

```
(0,0)  title at (8,6)                                       (176,0)
       [in](35,17) [in](53,17)
             flame(45,36) 14x14        arrow(79,34) 24x16   [OUT 26x26 frame](111,30)
       [fuel](44,53)                                         output slot at (116,35)
       "Inventory" at (8,72)
       player rows  (8,84) (8,102) (8,120)   9 slots each, 18px pitch
       hotbar       (8,142)
(0,166)
```
Exact vanilla numbers and other screen shapes (chest rows, hopper, dispenser,
tall machines, double columns) are in `references/layout-geometry.md`.

## Widget quick guide

| Widget | Size (typical) | How it fills | Where it sits |
|---|---|---|---|
| Progress arrow | 24x16 (vanilla 24x16/17) | left→right, `24 * progress / max` px, integer math | between input and output, vertically centered on the output |
| Fuel flame | 14x14 | top-down, `k = 13 * left / total`, draw rows 13-k..13 | under the input, above the fuel slot |
| Energy gauge | 12x48 frame, 8x44 window | bottom-up, snapped to 4px cells | left edge of the machine area, x 8-12 |
| Fluid tank | 18x50 frame, 16x48 window | bottom-up, fluid texture tiled 16px | next to the slots it feeds, with bucket in/out slots beside it |
| Top tab | 28x32 | selected / unselected sprites | above the panel, overlapping its top edge by 4px |
| Side config pip | 10x10 | 4 sprites (off, in, out, both) | on a side panel or a config tab, laid out like an unfolded block |
| Scroll thumb | 12x15 | enabled / disabled | in a sunken 14px track, moves in whole pixels |

Full instructions, including recipe-book style side panels and redstone toggles,
are in `references/widgets.md`.

## Art styles

Same geometry, different materials. Pick one per mod (or one per machine tier)
and apply it to every part, including the slots and the arrow:

| Style | Panel | Slots | Arrow / progress | Gauges | Label |
|---|---|---|---|---|---|
| vanilla-faithful | `#C6C6C6` face, white/`#555555` bevel | `#8B8B8B` sunken | gray → white arrow | gray tank, item-style icons | `#404040` |
| rustic wood-and-iron | planks, iron corner brackets | carved into wood | carved arrow, iron fill | wood-framed tank, coal-and-ember flame | `#3F2A14` or parchment strip |
| arcane/runic | cut stone, carved runes | cut stone sockets | rune chain lighting up | crystal vial, glyph pips | `#D8CCE8` |
| tech/industrial | steel plate, seam line, bolts | steel sockets | arrow or piston strip | segmented cell gauge, tank with ticks | `#404040` on mid-gray steel |
| nature/organic | living wood, bark rim, leaf corners | bark/woven sockets | vine growing along a path | sap bulb, seed pips | `#3B2A14` |
| dark/eldritch | cracked dark slate, bone corners | void sockets | spreading crack / eye opening | ichor vial, bone pips | `#B8AE96` |

Construction rules per style and the AI version of each style to avoid are in
`references/style-variants.md`. Exact palettes come from `minecraft-art-styles`.

## Procedure

1. **Plan the menu first**: list the slots and what each is for, the synced values
   (progress, burn time, energy, fluid), and the buttons. Keep the count small.
2. **Lay it out on the grid**: write a layout JSON (copy one from
   `examples/layouts/`). Player inventory at (8, 84). Inputs left, output right,
   flow left to right, fuel and power below or to the left.
3. **Draw the parts** as `.grid` files in your style (`minecraft-pixel-art`), or
   start from `examples/grids/`: panel (32x32 nine-slice), slot, big slot, arrow,
   flame, gauge, tank, tab, pips, scroll thumb, each with its empty and full frames.
4. **Compose**: `python scripts/compose_screen.py my_machine.json -o <out> --preview 4`.
   Read the warnings and `<name>_layout.txt` (slot coordinates and UVs to paste).
5. **Wire it in code** for your loader (`references/loader-notes.md`): menu type,
   screen registration, `renderBg`, labels, cropped sprites, tooltips, data sync.
6. **Add JEI/EMI/REI** click areas over the arrow and exclusion areas for tabs.
7. **Check in game** at GUI scale 2, 3, 4 and Auto, with JEI/EMI open, with the
   recipe book open if you support it, and in the style's darkest light (if the face
   is dark, check that labels and item counts still read).
8. **Lint and audit**: `python ../minecraft-pixel-art/scripts/texture_lint.py <textures>`,
   then `minecraft-ai-tells-audit`. Tell the user which textures are AI-drawn
   placeholders that would look better after a pass by hand.

## MCreator

- Use one **image** element for the background PNG (made as above) instead of
  rectangle elements. Draw the slot frames into the PNG at (slot x - 1, slot y - 1),
  and check in game that MCreator's slots land exactly on them.
- Snap slots to the editor's grid so they land on the 18px pitch; put the player
  inventory where MCreator places it by default (x=8 relative, 84 down for 166).
- Progress: several image elements, each shown by a procedure condition
  ("progress >= 25%" ...), gives the stepped arrow look for free. Keep 6-12 steps.
- Labels: use the label element in `#404040`, left-aligned at the title spot.

## Files
- `references/layout-geometry.md`: vanilla numbers, screen shapes, grid math.
- `references/widgets.md`: arrows, flames, gauges, tanks, tabs, buttons, toggles,
  side config, recipe-book style panels, scroll bars, tooltips.
- `references/style-variants.md`: the six styles applied to each part, plus the
  AI version of each style.
- `references/loader-notes.md`: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 code
  (menu types, screens, sprites vs blit, fluids, energy, data sync, JEI/EMI/REI).
- `examples/before-after.md`: an AI machine screen rewritten the hand-made way.
- `examples/preview/before_after.png`: that crusher without and with this skill,
  side by side at game scale (mockup, drawn without Minecraft running).
- `examples/grids/`: 15 hand-placed parts (6 panels, slots in 6 styles, big slot,
  arrow, flame, energy gauge, fluid tank, tab, side pips, scroll thumb).
- `examples/layouts/`: three layouts (vanilla kiln, rustic cider press, tech crusher).
- `examples/rendered/textures/gui/`: what those produce, lint-clean.
- `scripts/compose_screen.py`: layout JSON + grids → background sheet, sprites,
  preview, slot coordinates.

## Checklist (before calling a container screen done)
- [ ] Background is a drawn texture; no `fill()` except the slot hover highlight.
- [ ] Every slot frame at (slot.x - 1, slot.y - 1), on an 18px pitch.
- [ ] Player inventory at (8, 84)-style position, hotbar 4px lower, 8px bottom margin.
- [ ] Title at (8, 6) and "Inventory" at (8, imageHeight - 94), plain font, style label color, no shadow, no `§`.
- [ ] Arrow, flame, gauges: empty sprite in the background, full sprite cropped in whole pixels from synced ints.
- [ ] Fluids use the fluid's texture and tint; energy is a drawn gauge; numbers only in tooltips.
- [ ] Buttons and toggles have hover/pressed/disabled sprites and an item icon or a short tooltip.
- [ ] Tabs and side panels reported to JEI/EMI/REI; recipe click area on the arrow.
- [ ] Fits 480x270 at GUI scale 4 including tabs; no blur/dim of your own.
- [ ] One art style used on every part; same grid as vanilla.
- [ ] `texture_lint.py` passes on every GUI PNG; placeholders named to the user.

## See also

- `minecraft-terms-gui-hud`: exact words for slots, widget states and layout.
