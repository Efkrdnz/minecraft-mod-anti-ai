# Vanilla GUI palette and measurements

Measured from vanilla textures (Java Edition 1.20-1.21). Use these when a mod UI
should sit next to vanilla UI. Verify against the actual jar textures if exactness
matters (`assets/minecraft/textures/gui/`).

## Container background ("inventory gray")

| Part | Color |
|---|---|
| Outer outline | `#000000` (corners are cut: the corner pixel is transparent, giving a 1px rounded look) |
| Highlight (top and left inner edge, 2px) | `#FFFFFF` |
| Shadow (bottom and right inner edge, 2px) | `#555555` |
| Face | `#C6C6C6` |
| Label text | `0x404040`, no shadow |

## Slot (18x18, item area 16x16 at +1,+1)

| Part | Color |
|---|---|
| Top and left edge | `#373737` (dark, slot is sunken) |
| Bottom and right edge | `#FFFFFF` |
| Face | `#8B8B8B` |
| Hover highlight | `0x80FFFFFF` over the 16x16 area |

Raised = light top-left, dark bottom-right. Sunken = the reverse. That bevel is the
whole look. A flat 1px border in one color is the AI look.

## Buttons
- Use the vanilla button sprites (`widget/button`, `widget/button_highlighted`,
  `widget/button_disabled` in 1.20.2+; `textures/gui/widgets.png` in 1.20.1).
- Default height 20. Text white with shadow, `0xA0A0A0` when disabled.

## Tooltip (the one "dark panel" vanilla has)
- Background `0xF0100010` (very dark purple, nearly opaque).
- Border: vertical gradient `0x505000FF` (top) to `0x5028007F` (bottom), 1px, inset.
- 1.20.1: `TooltipRenderUtil.renderTooltipBackground`. 1.20.2+: same class; 1.21.2+
  uses the `tooltip/background` and `tooltip/frame` nine-slice sprites.
- If you want a dark floating panel, reuse this style or the tooltip sprites
  instead of inventing black + neon border.

## HUD
| Element | Size |
|---|---|
| Hotbar | 182x22, selection frame about 24x24 (exact size differs by version) |
| Heart / hunger / armor / air icon | 9x9, spaced 8px, 10 per row |
| XP bar | 182x5, level text green `0x80FF20` with a black 1px outline (drawn 4 times offset) |
| Boss bar | 182x5, colors: pink, blue, red, green, yellow, purple, white, plus notch overlays |
| Horse jump bar | 182x5, sits where the XP bar is |

## Text colors seen in vanilla UI
- White `0xFFFFFF` with shadow on HUD and buttons.
- Gray `0xA0A0A0` for disabled, `0x808080` for hints.
- Yellow `0xFFFF55` for highlighted/selected, green `0x55FF55` for positive,
  red `0xFF5555` for warnings. These are the `ChatFormatting` colors; stick to
  them for text.

## Palette habits worth copying
- Shadows are not black: the darkest UI gray is `#373737`, outlines are `#000000`
  only on the outermost edge.
- Colored sprites (hearts, hunger) use 3-5 shades: dark outline-ish shade, base,
  lighter, highlight pixel. Hearts: dark red outline, red, light red, a white
  highlight pixel in the top-left lobe.
