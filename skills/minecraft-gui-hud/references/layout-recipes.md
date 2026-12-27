# Layout recipes

Grid units, HUD alignment, scale testing, text, and how to put a style from
`minecraft-art-styles` on any pattern in `hud-patterns.md` / `screen-patterns.md`.

## Grid units (vanilla's numbers)

| Unit | Value | Where it comes from |
|---|---|---|
| Item | 16x16 | items, ability icons, tab icons |
| Slot | 18x18 frame, 18px pitch, item at +1,+1 | every container |
| Big slot | 26x26, item at +5,+5 | crafting result |
| Hotbar | 182x22, 20px slot pitch, item at +3,+3 | HUD bottom center |
| HUD icon | 9x9 on an 8px pitch (outlines overlap 1px), rows 10px apart | hearts, food, armor, air |
| HUD bar | 182x5 | XP, jump, boss bars |
| Effect frame | 24x24, icon 18x18 at +3,+3, 25px pitch | status effects |
| Toast | 160x32, icon at (8,8), text at x=30 | toasts |
| Panel edge to first slot frame | 7px (first item origin at x=8) | containers |
| Title / label | (8,6); inventory label at (8, H-94) | containers |
| Button | 20 tall; options columns 150 wide, 10px apart; rows 24px pitch (4px gap) | options screens |
| Small gap | 4px between groups; 2px between an icon and its frame edge | general |
| Nine-slice border | 4px (plain vanilla-like panels), 8px (ornate corners) | panels |

Sizes come from the content: count slots and rows, add borders, and that is the
panel size. A 176x166 that holds the grid beats a 200x150 that does not.

## Aligning with the vanilla HUD

```
y from the bottom of the GUI (guiHeight - n)
 n = 68  action bar text
 n = 59  held item name (vanilla; moves in some versions/loaders)
 n = 49  left/right stack row 2   (leftHeight/rightHeight = 49 after one row)
 n = 39  left/right stack row 1   (both start at 39)
 n = 29  XP bar / jump bar (5px tall, to n = 24)
 n = 22  hotbar top (to n = 0)
x: hotbar from guiWidth/2 - 91 to guiWidth/2 + 91
   left stack:  left-aligned at guiWidth/2 - 91
   right stack: right-aligned at guiWidth/2 + 91
   offhand slot: guiWidth/2 - 91 - 29 (main arm right), 29x24
   hotbar attack indicator: guiWidth/2 + 91 + 6 or guiWidth/2 - 91 - 22
```
- **Take a row:** read `y = guiHeight - gui.leftHeight` (or `rightHeight`), draw, then
  add 10 (or the real height + 1). Rows above you move up by themselves. NeoForge:
  fields on `Gui`; Forge 1.20.1: on `ForgeGui`; Fabric: compute them (helper in
  `hud-patterns.md`).
- **Order matters:** your layer must run before the vanilla rows it should push.
  NeoForge 1.21.1 draws the XP bar before the stacks; Forge 1.20.1 draws the stacks
  first.
- **Two of your own rows per side is the limit.** With armor, absorption and air
  showing, a third row reaches the held item name and the action bar.
- **Smallest screen:** at the largest GUI scale the GUI can be only 320 wide. That
  leaves 69px on each side of the hotbar, 40px after the offhand slot. Anything
  beside the hotbar needs a fallback position (above the stack, or fewer slots)
  when `guiWidth` is small.
- **Hide with vanilla:** `hideGui` (F1), spectator, creative for survival-type
  resources (`!mc.gameMode.canHurtPlayer()`), and the debug screen for things near
  the crosshair.

## GUI scale testing

1. Test GUI scale 1, 2, 3, 4 and Auto, at 1280x720 and 1920x1080 at least.
2. At each one: no blurry or shimmering pixels (that means a fractional position or a
   non-integer scale), nothing off screen, nothing overlapping the hotbar, chat,
   action bar or held item name.
3. With armor on, absorption hearts, underwater, and riding a horse (jump bar,
   mount hearts).
4. With "Force Unicode Font" on, and with a long language (German) for every label.
5. Screens: everything must fit in 320x240 GUI pixels; check at the biggest scale.

Integer math only: `(guiWidth - w) / 2`, never `/ 2f`. If a width is odd, decide
which side gets the extra pixel and keep it that way.

## Text

- Font line height 9, caps 7px tall, digits advance 6px. Measure with `font.width(...)`.
- Wrap with `font.split(component, width)`; cut with `font.plainSubstrByWidth` and add
  "..." yourself only if there is no room to wrap.
- Shadow only on HUD and on dark backgrounds; container and paper labels without.
- Scale text only by whole numbers (2x for a rare big title), at integer positions.
  Never 0.75x "to fit"; shorten the words instead (`minecraft-content-voice`).
- Leave about 30% extra width for translations, or make the frame nine-slice and
  size it from `font.width`.
- Colors: the style's label color on panels, `ChatFormatting` colors for meaning
  (gray hint, red warning, yellow highlight, green good).

## Applying a style to any pattern

A style folder (`../minecraft-art-styles/styles/<id>.md` + `assets/<id>/`) gives ramps,
frame construction, gauge language and six source grids: `panel` (32x32, nine-slice,
border 8), `bar` (48x7 empty/full), `resource_icon` (9x9 full/half/empty), `slot`
(18x18 normal/ready), `ability_icon` (16x16), `particle` (8x8). Styles: vanilla,
rustic, arcane, tech, nature, eldritch, infernal, frost, celestial, steampunk,
system, cozy.

Steps
1. Pick one style for the mod (a second one only for a clearly separate faction
   or dimension). Read its `.md`: palette table, text colors, frame rules, gauge
   default, do/don't.
2. For each pattern you use, take the matching source sprite and redraw it at the
   pattern's size with the same ramps, outline rule and ornaments (table below).
   Redraw; do not scale a 48px bar to 182px.
3. Make every state a separate sprite. Hover/focus: outline one step lighter, or
   white like vanilla. Disabled: face and bevel moved two steps darker or toward the
   style's gray, chosen by hand. Selected: the style's accent on the outline only.
   Locked: the sunken version of the frame. Never a runtime tint (`setColor`) for
   states.
4. Keep vanilla parts vanilla: hearts, food, hotbar, vanilla buttons stay as they are
   unless the style says otherwise. Your elements sit next to them and must not clash
   in brightness.
5. Write grids, render, lint, look at the previews (`minecraft-pixel-art`).

| Pattern | Start from | Redraw / add |
|---|---|---|
| Icon row | `resource_icon` | `_blink` set (one step lighter), `bonus_*` in the accent ramp, `locked`, `disabled_*` |
| Segmented gauge | `resource_icon` ramps + `slot` bevel | 7x9 cells: full, empty socket, flash, locked |
| Tube / vial | style gauge language, frame ramp for the cap | glass highlight in the style's lightest frame color, liquid ramp, surface line |
| XP-slot / dual bar | `bar` | 182x5 (or 182x3 split) background/progress at native size |
| Crosshair indicator | `bar` ramps | 16x4 background/progress, 16x16 ready icon |
| Ability slots, pips | `slot` | 22x22 or keep 18x18, `slot_ready`, `slot_disabled` (style ornament: chains, frost, rust), pips in the accent |
| Digits | style text color + accent | 6x8 digits, tier sets stepped by hand |
| Radial wheel | `slot` or `panel` ramps | slot ring, or one sprite per sector lit from the top-left |
| Boss / target bar | `bar` + `panel` corners | 182x5 bar, frame with the style's corner ornament as end caps |
| Effect frame | `panel` ramps | 24x24 frame (normal and ambient) |
| Toast | `panel` | 160x32 nine-slice; text colors from the style |
| In-world marker | `ability_icon` icon rules | 9x9 marker, 2 frames |
| Item bar color | accent ramp | 1-3 fixed hex colors |
| Vignette | `particle` shapes | 3-4 edge images of the style's motif (crystals, roots, cracks, rivets) |
| Compass | `panel` frame + label color | strip with ticks and letters drawn in |
| Screens (all) | `panel` (nine-slice), `slot` | backgrounds, tabs, nodes, connectors, scroller, row sprites, `ImageButton` sprites |

Styled buttons: `new ImageButton(x, y, w, h, new WidgetSprites(normal, disabled, focused), onPress)`
(1.20.2+, sprites nine-sliced via `.mcmeta`) or a `Button` subclass that draws your
sprite in `renderWidget`. Do not override `minecraft:widget/button` itself; that
changes every button in the game and belongs to resource packs.

Bar crop warning: the cropping `blitSprite(sprite, texW, texH, u, v, x, y, w, h)` call
only crops sprites with the default (stretch) scaling; for nine-slice or tile sprites
it draws the whole sprite instead (check `GuiGraphics#blitSprite` in your version). Give
progress sprites no `gui.scaling` in their `.mcmeta` and draw them at their real size.
