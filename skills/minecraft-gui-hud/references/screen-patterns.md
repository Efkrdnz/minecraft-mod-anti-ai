# Screen pattern catalog

Eleven screen types that mods keep needing. Each has an ASCII layout with pixel
sizes, a sprite list, where nine-slice goes, which vanilla widgets to reuse, and
the pitfalls that make it look AI-made. Code is NeoForge 1.21.1 / Mojang names
unless noted; see `loader-apis.md` for the per-version calls.

The frame look (wood, stone, brass, parchment, runes) comes from the chosen style
in `minecraft-art-styles`. The layouts here stay the same whatever the style.
`layout-recipes.md` has the grid units and the sprite-swap list.

Rules that apply to every screen:
- One drawn background (a full PNG or a nine-slice panel), sized to the content
  grid, not to a round number.
- Title at (8, 6) in the style's label color (`0x404040` on vanilla gray), no shadow.
- Vanilla buttons, edit boxes, sliders, lists and tooltips wherever they fit.
- In 1.21.x vanilla draws the world blur/dim behind screens. Do not paint your own
  full-screen dark fill on top.
- Sounds: `SoundEvents.UI_BUTTON_CLICK` comes with vanilla buttons for free; add your
  own only for meaningful actions (learn, buy, page turn).

## Index

| # | Screen | Base size | Main vanilla pieces |
|---|---|---|---|
| 1 | Container menu | 176x166 (+18 per extra row) | `AbstractContainerScreen`, `Slot` |
| 2 | Tabbed screen | panel + 28x32 tabs | creative/advancement tab sprites, `TabNavigationBar` |
| 3 | Skill / talent tree | 252x140 window, 234x113 view | advancement-screen layout, tooltips |
| 4 | Book / scroll / codex | 192x192 page, or 2-page spread | `PageButton`, `BOOK_PAGE_TURN` |
| 5 | Quest / journal list | 248x166 | `ObjectSelectionList` or a small custom list, creative scroller |
| 6 | Crafting station with progress | 176x166 | furnace/brewing progress sprites, `ContainerData` |
| 7 | Config screen | full screen | loader config UI, `OptionsList`, `CycleButton`, sliders |
| 8 | Map / world panel | nine-slice frame + 128x128 view | `DynamicTexture`, `MapColor`, scissor |
| 9 | Dialogue / NPC box | 240x60 box + 52x52 portrait | `Button`, `Font#split`, entity render |
| 10 | Shop / trade screen | 276x166 | merchant layout, item rendering, out-of-stock sprite |
| 11 | Modal confirm | vanilla screen, or 160x70 panel | `ConfirmScreen`, `CommonComponents` |

---

## 1. Container menu (slot grid math)

```
0                                                   176
+---------------------------------------------------+ 0
| Title (8,6)                                        |
|   machine / storage slots on the 18px grid         |
|                                                    |
| Inventory (8, H-94)                                |
| [ ][ ][ ][ ][ ][ ][ ][ ][ ]   items at y = H-82    |
| [ ][ ][ ][ ][ ][ ][ ][ ][ ]   y = H-64             |
| [ ][ ][ ][ ][ ][ ][ ][ ][ ]   y = H-46             |
|                                                    |
| [ ][ ][ ][ ][ ][ ][ ][ ][ ]   hotbar y = H-24      |
+---------------------------------------------------+ H (166)
   x = 8 + col*18 (item origin; the 18x18 slot frame is at x-1, y-1)
```

- **Slot math.** `Slot(container, index, x, y)` takes the **item origin** (16x16 area);
  the drawn slot frame is 18x18 at (x-1, y-1). Pitch 18. Player inventory: `index =
  col + row * 9 + 9` at `(8 + col*18, H - 82 + row*18)`; hotbar `index = col` at
  `(8 + col*18, H - 24)`. For `H = 166` that is the familiar 84 / 142.
- **Chest-like (N rows of 9).** `H = 114 + rows * 18`; storage rows at `y = 18 + r*18`;
  vanilla `ChestMenu` puts the player inventory at `103 + r*18 + (rows-4)*18` (1px lower
  than the furnace layout). Copy whichever vanilla screen you sit next to.
- **Big result slot** 26x26 frame with the item at +5,+5 (crafting table result).
- **Position.** `leftPos = (width - imageWidth) / 2`, `topPos = (height - imageHeight) / 2`,
  both integers. Wider than 176? Keep the inventory block at x=8 relative to a 176
  wide area and center it in the wider panel, or align it left like the merchant.

```java
public MyMenu(int id, Inventory inv, Container box) {
    super(ModMenus.MY.get(), id);
    for (int i = 0; i < 3; i++) addSlot(new Slot(box, i, 44 + i * 18, 35));
    int h = 166;
    for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++)
        addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, h - 82 + r * 18));
    for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, h - 24));
}
// quickMoveStack(Player, int) and stillValid(Player) are required; write quickMoveStack carefully (dupe bugs).
```

**Sprites** Background PNG on a 256x256 sheet (`textures/gui/container/<name>.png`, drawn
with `blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight)`), slots painted into the
background. Vanilla containers still do this in 1.21.1. Progress/flame/arrow sprites as
separate GUI sprites.

**Nine-slice** Only if the screen resizes (it usually does not). A fixed container is one
hand-drawn PNG, which is where it can get character (rivets, wood grain, a stained corner).

**Registration** Screen: NeoForge 1.21.1 `RegisterMenuScreensEvent#register(type, MyScreen::new)`;
Forge 1.20.1 `MenuScreens.register` in `FMLClientSetupEvent#enqueueWork`; Fabric
`HandledScreens.register` (Yarn) / `MenuScreens.register` (Mojang, made accessible by Fabric API).
Menu types with extra data: NeoForge `IMenuTypeExtension.create`, Forge 1.20.1
`IForgeMenuType.create`, Fabric `ExtendedScreenHandlerType`.

**Pitfalls (AI tells)**
- Slots drawn with `fill()` boxes, or slot frames that are 1px off the `Slot` positions.
- A dark theme panel with white shadowed labels inside an inventory.
- Round-number sizes (200x180) with the player inventory floating in the middle.
- A decorative header bar with the title centered in caps.

---

## 2. Tabbed screen

Two kinds; pick by what the screen is.

**a. Inventory-style tabs** (creative inventory, advancements): icon tabs attached to
the panel edge.
```
   +----+ +----+ +====+          tabs 26x32 (creative) / 28x32 (advancements)
   |icon| |icon| |icon|  <- selected tab is drawn AFTER the panel, 2-4px taller,
+--+----+-+----+-+    +-------------------+   and covers the panel's top border
|                                         |   so it merges with the panel
|  panel 195x136 (creative) or yours      |
|                                         |
+-----------------------------------------+
```
- **Sprites** `tab_top_unselected_1..N`, `tab_top_selected_1..N` (the first and last differ
  because they meet the panel corner; vanilla names `container/creative_inventory/tab_top_*`),
  `tab_bottom_*` if tabs also go below; 16x16 icons centered in the tab.
- **Draw order** unselected tabs → panel → selected tab → icons. Hover = vanilla tooltip
  with the tab name. Disabled tab = `_disabled` sprite, no tooltip action.
- **Nine-slice** the panel can be nine-slice; tabs are fixed sprites.

**b. Text tabs** for settings-like screens: use vanilla `TabNavigationBar` + `TabManager`
with `GridLayoutTab` (1.20.x+, used by the Create World screen). It brings the tab
sprites, keyboard navigation and narration. Verify the builder API in your version.

**Pitfalls** colored pill buttons floating above the panel; selected tab shown by a
glow or an underline bar; tabs that do not touch the panel; icons from emoji.

---

## 3. Skill / talent tree

Built like the advancements screen: a fixed window, a pannable inner view, nodes
in frames, elbow connectors.

```
+--------------------------------------------------------------+  window 252x140
| Title (8,6)                                      [pts icon] 3 |
| +----------------------------------------------------------+ |
| |  tiled background (16x16 block-like tile), pannable      | |  view 234x113 at (9,18)
| |      [node]----+                                         | |
| |                |                                         | |
| |                +----[node]------[node]                   | |
| |                |                                         | |
| |                +----[node]                               | |
| +----------------------------------------------------------+ |
+--------------------------------------------------------------+
```
- **Nodes** 26x26 frame with the 16x16 icon at +5,+5 (vanilla advancement frames), or
  22x22 with the icon at +3,+3 (example `examples/grids/skill_node.grid`). Pitch at least
  28px so connectors have room.
- **Node states** (one sprite each): `locked` (sunken, dark), `available` (raised, neutral:
  enough points and parent learned), `unlocked` (raised, the style's accent ramp), `maxed`
  (unlocked plus corner ornaments), `hover` = vanilla slot highlight `0x80FFFFFF` over the
  icon area, or a 1px lighter frame variant. Different shapes per tier (square = minor,
  notched = major, spiked = keystone) like task/goal/challenge frames.
- **Connectors** tileable sprites, 5px thick: `line_h` (8x5, tiles), `line_v` (5x8),
  `corner_ne/nw/se/sw` (5x5), `t_*` junctions. Three state sets: locked (dark), available
  (gray), unlocked (accent). Route like advancements: horizontal out of the parent, vertical
  at the midpoint x, horizontal into the child. Vanilla draws these as a 3px black line with
  a 1px white center (`hLine`/`vLine`); 1px lines are acceptable, tile sprites look better.
- **Panning** `mouseDragged` adds whole pixels to `scrollX/scrollY`; clamp to the tree
  bounds; clip with `g.enableScissor(x0, y0, x1, y1)` / `disableScissor()`. No zoom, or
  integer zoom (1x/2x) only.
- **Info** vanilla tooltip on hover: name (white), one or two plain lines, cost line in
  `ChatFormatting.GRAY`, "Requires: X" in `ChatFormatting.RED` when locked.
- **Learning** click an `available` node → a vanilla `Button` "Learn" in the footer, or
  shift-click; send to the server; play one short sound on success.

**Nine-slice** the window frame (border 8-9px); the background tile uses
`"type": "tile"` scaling or repeated `blit`s.

**Pitfalls** circles with glows and gradient lines; diagonal anti-aliased connectors;
float pan offsets (shimmer); smooth zoom; node names written under every node;
a constellation of stars on a black-purple gradient.

---

## 4. Book / scroll / codex

**Single page (vanilla book)**
```
            (width-192)/2
            +------------------------------+ y=2
            |                    Page 1 of 3| (page text at x+192-44-w, y=18, black)
            |   text area 114px wide        |
            |   at (x+36, y+30)             |
            |   14 lines x 9px              |
            |                               |
            |        [<] (x+43,159)  [>] (x+116,159)   PageButton 23x13
            +------------------------------+ 192x192 texture (book.png)
                     [ Done ]  vanilla Button below the book
```
- **Two-page codex** spread around 290x180 (needs a 512 sheet, or two 146x180 page
  sprites mirrored by hand): left page = chapter index or picture, right page = text.
  Bookmarks as 16x24 tab sprites sticking out of the right edge (pattern 2 drawing order).
- **Scroll** a vertical nine-slice: top roller (16px), bottom roller (16px), parchment
  middle that tiles; mouse wheel scrolls in whole lines (9px).

**Sprites** page background(s), `page_forward/backward` (+ `_highlighted`; vanilla
`widget/page_forward` etc.), bookmark tabs, small illustrations drawn 1:1 (32x32, 64x48),
chapter initial letters as 16x16 sprites if you want a fancy first letter.

**Widgets** `PageButton(x, y, isForward, onPress, playTurnSound)` plays
`SoundEvents.BOOK_PAGE_TURN`. Item pictures via `g.renderItem(stack, x, y)`.

**Text** dark text, no shadow: black `0x000000` on vanilla paper, a dark brown like
`0x3F2A14` on parchment. Wrap with `font.split(component, 114)`. Headings by
`ChatFormatting.BOLD`/`UNDERLINE` in the same font, never a scaled font. Paginate by
line count, not by characters.

**Pitfalls** a dark translucent panel with white text called a "codex"; fading or
sliding page transitions; fonts scaled by 0.8; "Chapter I: The Awakening of
Ancient Power"; a bullet point on every line; screenshots shrunk into the page.

---

## 5. Quest / journal list

```
+-----------------------------------------------------------+  248x166
| Journal (8,6)                                              |
| +----------------------------+ +-+ +-----------------------+|
| |[i] Find the old mine     ! | |#| | Find the old mine      ||  detail pane
| |[i] Bring 8 iron          v | |#| | text, wrapped 104px    ||  (nine-slice inset)
| |[i] Talk to the smith       | | | | Rewards: [item][item]  ||
| |  ... rows 20px, icon 16    | | | |                        ||
| +----------------------------+ +-+ |          [ Track ]     ||
|  list 120x126                scroller 12x15 in a 14px track  ||
+-----------------------------------------------------------+
```
- **Rows** 20px tall: 16x16 icon at +2,+2, title at (22, 6) in the label color, state
  sprites at the right end: `new` (5x9 "!"), `done` (7x7 check), `tracked` (7x7 pin).
  Selected row = `row_selected` sprite (sunken, like a slot); hovered = `0x80FFFFFF` over
  the row or a `row_hover` sprite. Completed titles in `0x808080`, not struck through.
- **Scrolling** in whole pixels with a scissor, scroller sprite like the creative one
  (`container/creative_inventory/scroller` 12x15 and `scroller_disabled`), mouse wheel moves
  one row.
- **Widgets** `ObjectSelectionList` works (1.21.1 ctor `(Minecraft, width, height, y, itemHeight)`;
  1.20.1 `(Minecraft, width, height, y0, y1, itemHeight)`) but brings its own list
  background and separators; inside a drawn panel turn those off (1.20.1
  `setRenderBackground(false)` / `setRenderTopAndBottom(false)`; 1.20.5+ override
  `renderListBackground` / `renderListSeparators`, both `protected`, present in 1.21.1) or write the small custom
  list above, which is often less code. Detail text: `font.split`, rewards as item icons
  with `renderItemDecorations` for counts. "Track" = vanilla `Button`.
- **Progress** as text in the detail pane ("3 / 8 iron") is fine; that is a count the
  player needs. No per-row progress bars.

**Pitfalls** rounded colored cards per quest; "[ACTIVE]" badges in caps; percent bars
on every row; quest titles with exclamation marks; a list that scrolls smoothly with
inertia.

---

## 6. Crafting station with progress sprites

```
+----------------------------------------------------+ 176x166
| Grinder (8,6)                                       |
|     [in]                                            |
|           [==>]  arrow 24x16 at (79,34)    [[out]]  |  result 26x26 frame
|     [fuel] /\ flame 14x14 at (56,36)                 |
|                                                     |
| Inventory (8,72)  ...player inventory as pattern 1  |
+----------------------------------------------------+
```
- **Progress sprites** arrow cropped by width (left to right); flame cropped from the top
  (shrinks down); brewing-style bubbles as 2-6 frames picked by `tick`; a gauge (pattern 2/3
  from `hud-patterns.md`) for stored energy or fluid, drawn inside a sunken slot-like well.
```java
// renderBg, after the background (the furnace's own math, 1.21.1)
int arrow = Mth.ceil(menu.progress() * 24f);
g.blitSprite(ARROW_FULL, 24, 16, 0, 0, leftPos + 79, topPos + 34, arrow, 16);
if (menu.isLit()) {
    int f = Mth.ceil(menu.litProgress() * 13f) + 1;
    g.blitSprite(FLAME_FULL, 14, 14, 0, 14 - f, leftPos + 56, topPos + 36 + 14 - f, 14, f);
}
```
- **Data** sync with `ContainerData` + `addDataSlots(data)`; values travel as shorts, so
  send progress and max separately and keep each under 32767.
- **Idle/working** the machine's own art can swap (`gear_0..3` frames every 4 ticks only while
  working). Gears rotate by frames, not by `pose().mulPose`.
- **Tooltip** on the gauge: "1200 / 4000 FE" is fine there (players look it up on hover),
  not printed permanently.

**Pitfalls** a progress bar with "42%" text; a spinning gear rotated smoothly; a
glowing outline while working; slots that are not on the 18px grid.

---

## 7. Config screen

**First choice: the loader's config UI**, generated from your config spec.
- NeoForge 1.21.1: `ModConfigSpec` + `modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new)` (client).
- Forge 1.20.1: `ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
  () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new MyConfigScreen(parent)))`.
- Fabric: Mod Menu's `ModMenuApi#getModConfigScreenFactory` with Cloth Config or YACL.

**Own screen** (when the generated one is not enough), laid out like vanilla options:
```
+------------------------------------------------------------+
|                    Title (centered, white)                  |  header 33px
|------------------------------------------------------------|
|  [ Option A: On      ] 150x20   [ Option B: 3         ] 150x20 |  OptionsList rows,
|  [ Slider: 75%       ]          [ Mode: Compact       ]    |  24px pitch, columns at
|  [ Key name ______________________________ ] EditBox       |  width/2-155 and width/2+5
|------------------------------------------------------------|
|                        [ Done ] 200x20                      |  footer 33px
+------------------------------------------------------------+
```
- **Widgets** `CycleButton.onOffBuilder(value)`, `CycleButton.builder(...)` for enums,
  `AbstractSliderButton` subclass, `EditBox`, `Button` with `Tooltip.create(...)`,
  `HeaderAndFooterLayout` (1.20.3+), `OptionsList` (1.21: `list.addSmall(...)` of widgets or
  `OptionInstance`s; verify), `CommonComponents.GUI_DONE`.
- Save on Done and on Esc (`onClose`), return to the parent screen.
- Group with plain section titles (white, centered), not colored headers.

**Pitfalls** iOS-style toggle switches drawn with `fill`; a dark glass panel; colored
section headers with icons; sliders with a glowing knob; settings that do not save on Esc.

---

## 8. Map / world panel

```
+--------------------------------------------+  frame: nine-slice, border 8
| Map (8,6)                         [+] [-]   |  vanilla buttons or 13x13 sprites
| +----------------------------------------+ |
| |  128x128 view, 1 texel per block at 1x  | |
| |  (2x, 3x zoom = 2, 3 screen px/texel)   | |
| |          ^ player 8x8                   | |
| |    x marker 8x8                         | |
| +----------------------------------------+ |
|  X: 120  Z: -48 (only if the mod is about coordinates)
+--------------------------------------------+
```
- **Image** a `DynamicTexture` over a `NativeImage`, registered once with
  `mc.getTextureManager().register(id, tex)`. Fill colors from `MapColor`
  (`state.getMapColor(level, pos)` and `MapColor#calculateRGBColor(MapColor.Brightness)`)
  for the vanilla map look; update a few chunks per tick and call `tex.upload()`, never per
  frame. `NativeImage#setPixelRGBA` takes ABGR in 1.21.1; 1.21.2+ replaced it with
  `setPixel(x, y, argb)` / `getPixel`.
- **Zoom** integer only. **Pan** whole texels. Clip with a scissor. Nearest filtering
  (the default for `DynamicTexture`); never linear.
- **Markers** 8x8 sprites like vanilla map decorations; the player arrow as 8 hand-drawn
  direction sprites rather than a freely rotated quad. Hover = vanilla tooltip.
- **Unexplored** a drawn paper or fog tile (16x16, tiles), not a gradient.

**Pitfalls** a blurry upscaled map; a round minimap rotating smoothly with a glowing
ring; markers as colored circles; fog of war as a radial gradient; coordinates
everywhere.

---

## 9. Dialogue / NPC box

```
                 +--------+
                 | Name   |  name tab, nine-slice, auto width
 +------------+  +--------+--------------------------------------+
 |  portrait  |  | Text, wrapped at 200px, up to 4 lines.          |
 |  48x48 in  |  | Revealed a few characters per tick.             |
 |  52x52     |  |                                                 |
 |  frame     |  |                                          [v]    |  continue mark 7x5, 2 frames
 +------------+  +-------------------------------------------------+  box 240x60
                   [ 1. Ask about the mine ]  [ 2. Leave ]           vanilla Buttons, 20 tall
   placed bottom center, above where the hotbar is
```
- **Sprites** `dialogue/box` (nine-slice, border 6-8), `dialogue/name_tab` (nine-slice),
  `dialogue/portrait_frame` 52x52, portraits 48x48 drawn by hand per NPC (or render the
  entity in the frame with `InventoryScreen.renderEntityInInventoryFollowsMouse`, 1.21.1:
  `(GuiGraphics, x1, y1, x2, y2, scale, float yOffset, float mouseX, float mouseY, LivingEntity)`), `dialogue/continue_0/1` 7x5, `dialogue/option_arrow` 5x7 for hovered text
  options.
- **Typewriter by ticks** wrap the **whole** line first (`font.split(text, 200)`), then reveal
  `shown += 2` characters per tick across those lines, so words never jump between lines while
  typing. Pause 6 ticks after `.?!` and 3 after `,`. Click / Space: if typing, finish the line;
  else advance. Continue mark bobs 1px every 10 ticks.
- **Voice blip** optional: one short quiet sound every 2-3 characters, a fixed pitch per NPC
  from a small set, with a config toggle.
- **Screen** `isPauseScreen()` false (or true in singleplayer if the design wants it); numbers
  1-4 pick options; Esc closes or picks the "leave" option.
- **Text** dark on a light box (`0x404040`), or white with shadow on a dark style box. The
  name in the style's accent text color. NPC lines short, plain, in character
  (`minecraft-content-voice`).

**Pitfalls** a black translucent bar across the bottom with a cyan border; typing timed
with `System.currentTimeMillis()`; text reflowing while it types; a downscaled painted
portrait; "▶" before options; every line ending in "...".

---

## 10. Shop / trade screen

```
+------------------------------------------------------------------------+ 276x166
| Trades (title)            | Shopkeeper (8,6 of right part)              |
| +--------------------+ +-+|                                             |
| |[c][c] -> [r]       | |#||   [cost][cost]  ==>  [result]              |
| |[c]    -> [r]   x   | | ||    slots, merchant-like, or a Buy button   |
| |  offer rows 88x20  | | ||                                             |
| |  7 visible         | | ||  Inventory ... player inventory, pattern 1  |
| +--------------------+ +-+|                                             |
+------------------------------------------------------------------------+
  left: offers list (x+5, from y+18), scroller in a 6px track; right: a 176-wide container area
```
(Numbers follow vanilla `MerchantScreen`; copy the exact ones from your workspace.)

- **Offer row** cost item icons (`renderItem` + `renderItemDecorations` for counts) → arrow
  sprite → result icon. Out of stock: vanilla `container/villager/out_of_stock` cross over the
  arrow plus a darkened row sprite. Discount: the old count with the strike sprite
  (`container/villager/discount_strikethrough`), new count beside it.
- **Currency** real items (emeralds, your coin item) shown as icons with counts. If the
  currency is a number (a stored balance), show a 9x9 coin sprite + the number in the
  vanilla font, white with shadow in a slot-like well, or `0x404040` on the panel.
- **Buying** merchant style (put cost in slots, take the result) or a vanilla `Button`
  "Buy" disabled when unaffordable. Everything validated on the server; the client only
  asks.
- **Shopkeeper** optional 32x32 portrait in the top right of the panel; sounds from the
  shopkeeper (`SoundEvents.VILLAGER_YES` / `VILLAGER_NO`-like), not a cash register.

**Pitfalls** "$1,240" or "Coins: 1240" in gold glowing text; rarity-colored card grids with
rounded corners; "BUY NOW" buttons; sale banners; a floating price tag over items.

---

## 11. Modal confirm

**Use vanilla.** `ConfirmScreen` exists for exactly this:
```java
mc.setScreen(new ConfirmScreen(ok -> {
        if (ok) ResetTalents.send();
        mc.setScreen(parent);                               // always return
    },
    Component.translatable("screen.mymod.reset.title"),       // "Reset talents?"
    Component.translatable("screen.mymod.reset.message"),     // what is lost, plainly
    Component.translatable("screen.mymod.reset.confirm"),     // "Reset" (names the act)
    CommonComponents.GUI_CANCEL));
```
Also `AlertScreen` for a message with one button, and
`CommonComponents.GUI_YES/GUI_NO/GUI_PROCEED/GUI_CANCEL`.

**Inside a container** (when leaving the screen would lose state): a small nine-slice
panel, e.g. 160x70, centered over the container, title + 1-2 wrapped lines + two vanilla
buttons (`Cancel` left, act right, 70x20 each, 4px apart). While it is open, set the other
widgets `active = false` and ignore slot clicks; draw it with
`g.pose().translate(0, 0, 400)` so items render under it.

```
+------------------------------------------+  160x70, nine-slice
|  Reset talents?                           |
|  You get your 12 points back.             |
|                                           |
|    [ Cancel ]          [ Reset ]          |  70x20 each
+------------------------------------------+
```
Esc = cancel. The confirm button names the act ("Reset", "Sell all"), not "Yes".

**Pitfalls** a red glowing box with "⚠ ARE YOU SURE?" in caps; a countdown before you
may click; a full-screen black overlay; "OK" for a destructive act.
