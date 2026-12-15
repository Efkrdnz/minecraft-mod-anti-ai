# Container screen geometry

All numbers are GUI pixels relative to the screen's top-left (`leftPos`, `topPos`).
Slot numbers are **menu coordinates**: the top-left of the 16x16 item area, the
numbers you pass to `new Slot(container, index, x, y)`. The slot's drawn frame is
18x18 at (x-1, y-1).

Measured from vanilla 1.20-1.21 menus. Before relying on a number for an exact
copy, open the vanilla class in your workspace (`FurnaceMenu`, `ChestMenu`,
`HopperMenu`, `DispenserMenu`, and their screens) and read it there.

## The grid

- Slot pitch: **18px**. Columns at x = 8, 26, 44, 62, 80, 98, 116, 134, 152.
- A full 9-wide row spans x 8..169 (frames 7..170); 176 - 162 = 14, so 7px of panel
  each side of the frames, which is what the bevel and outline need.
- Rows inside the machine area usually sit on y = 17, 35, 53 (the furnace's input,
  output and fuel rows), giving 3 rows between the title and the inventory label.
- Odd placements are fine when the flow asks for it (a flame between two inputs),
  but **neighbouring slots keep the 18px pitch**. Two slots 20px apart look broken.

## Standard 176x166 machine (furnace shape)

| Thing | Position | Size |
|---|---|---|
| Title label | (8, 6) | font height 9 |
| Input slot | (56, 17) | 16x16 item, frame (55,16) |
| Fuel slot | (56, 53) | |
| Flame (empty in bg, lit on top) | (56, 36) | 14x14 |
| Arrow (empty in bg, full on top) | (79, 34) | 24x16 |
| Output slot | (116, 35) | big 26x26 frame at (111, 30) |
| "Inventory" label | (8, 72) = (8, imageHeight - 94) | |
| Player inventory rows | (8, 84), (8, 102), (8, 120) | 9 each |
| Hotbar | (8, 142) | 9 |
| Bottom margin | 166 - 158 = 8 | |

Vanilla's 1.20.1 furnace sheet keeps the lit flame at uv (176, 0) and the arrow at
uv (176, 14), drawn as `blit(TEX, x+56, y+36+12-k, 176, 12-k, 14, k+1)` and
`blit(TEX, x+79, y+34, 176, 14, l+1, 16)`. From 1.20.2 these are the sprites
`container/furnace/lit_progress` and `container/furnace/burn_progress`.

## Other shapes

| Screen | Size | Container slots | Player inventory |
|---|---|---|---|
| Chest, n rows (1-6) | 176 x (114 + n*18) | 9 x n from (8, 18) | (8, 103 + (n-4)*18), hotbar 58 lower |
| Dispenser / dropper 3x3 | 176x166 | (62 + c*18, 17 + r*18) | (8, 84) |
| Hopper 5x1 | 176x133 | (44 + c*18, 20) | (8, 51) |
| Furnace-type | 176x166 | see above | (8, 84) |

Note the chest's player inventory sits 1px lower than the furnace's (y 85 for 3
rows). Copying the wrong one is how screens end up a pixel off.

### Taller machines
Need a 4th machine row or a tall tank? Grow the screen, don't squeeze the grid:
- imageHeight = 166 + extra, inventory at (8, 84 + extra), label at (8, imageHeight - 94).
- Keep the total under about 222 (a 6-row chest) so it fits GUI scale 4 at 1080p.

### Wider machines
- Prefer side panels (a separate 8px-framed panel that touches the main one) over
  a wider main panel; the player inventory stays at x=8 of the main panel.
- If the main panel must be wider (say 194 for an extra column), keep the inventory
  centered on 9 columns: x = (imageWidth - 162) / 2, and say so to the user.
- Hard limit: imageWidth + tabs + side panels <= 480 at GUI scale 4 on 1080p, and
  JEI/EMI/REI still need their item list space on both sides.

### Odd sizes
Keep imageWidth and imageHeight even. `leftPos = (width - imageWidth) / 2` is an
int; odd sizes make the screen jump by a pixel between GUI scales.

## Grid math

```
frameX = slot.x - 1                    frameY = slot.y - 1
bigFrameX = slot.x - 5                 bigFrameY = slot.y - 5        (26x26)
column c:  x = 8 + c * 18              row r:  y = 17 + r * 18
center a widget of width w between slots A and B:
   x = (A.x + 16 + B.x) / 2 - w / 2    (whole pixels, round down)
center vertically on a row:  y = slot.y + 8 - h / 2
```
Vanilla's arrow (79, 34) is 24x16 and lines up with the output row (35) to
within a pixel; check the arrow against the item, not against the frame.

## Labels

- Title: `g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false)`,
  defaults (8, 6). Fabric Yarn: `titleX`, `titleY`, `drawText(..., false)`.
- Inventory label: `inventoryLabelX = 8`, `inventoryLabelY = imageHeight - 94`.
  Yarn: `playerInventoryTitleX/Y`. Set them in the constructor after changing
  imageHeight, or the label lands on the slots.
- Left-aligned. Only center a title when the panel is a narrow single-column
  device and the style calls for a plaque; even then use whole pixels:
  `x = (imageWidth - font.width(title)) / 2`.
- Long names: shorten the lang string ("Alloy Kiln", not "Advanced Alloy Smelting
  Kiln Mk. II"), never scale the font.

## Hover highlight

Vanilla draws `0x80FFFFFF` over the 16x16 item area of the hovered slot (1.21.2+
uses `slot_highlight_back` / `slot_highlight_front` sprites). Don't replace it with
a colored glow; if your style needs a different highlight, make it a sprite.
