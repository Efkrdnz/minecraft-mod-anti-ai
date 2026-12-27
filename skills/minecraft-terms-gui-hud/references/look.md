# Look: panel, pixel and layout terms

Ordered by how much they change the result. For the drawing procedure use
`minecraft-gui-hud` and `minecraft-pixel-art`.

Contents: Nine-slice, Bevel and inset, Slot grid, GUI scale and integer scaling, Mixels,
Pixel snapping, Limited palette, Visual hierarchy, Negative space, Proximity and common
region, Figure and ground, Silhouette, Skeuomorphism, Chrome, Optical alignment

### Nine-slice (nine-patch) — dokuz dilim, 9 parçalı ölçekleme `general`
- **Meaning:** A small texture cut into 4 corners, 4 edges and a center. Corners keep their size, edges and center repeat, so one sprite fits any panel size.
- **Changes:** Corners stay crisp and edges keep their texture at every width. Replaces stretched PNGs and `fill()` boxes.
- **Prompt:** "Draw the panel as a 32x32 nine-slice sprite with a 4px border. Edges and center tile, never stretch."
- **In Minecraft:** 1.20.2+: PNG in `textures/gui/sprites/`, scaling in `<name>.png.mcmeta` as `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":4}}}`, drawn with `blitSprite`. `border` also takes `left/top/right/bottom`. Vanilla values in 1.21.1: button 200x20 border 3, slider handle 8x20 with a 3px bottom, tab 130x24 with a 0 bottom so it joins the page. Forge 1.20.1: `GuiGraphics#blitNineSliced`. 1.21.2 adds `stretch_inner` for a flat center.
- **Overuse:** Do not slice one-off art such as a book cover or a gauge. A border bigger than half the drawn size breaks the corners.

### Bevel (raised) and inset (sunken) — kabartma ve çökük kenar `general`
- **Meaning:** Two edge colors that fake depth from a top-left light. Light top-left plus dark bottom-right looks raised. Swap them and it looks sunken.
- **Changes:** Panels read as objects and slots as holes. Replaces the flat box with one saturated outline.
- **Prompt:** "Raised panel: 2px `#FFFFFF` top-left, 2px `#555555` bottom-right, `#C6C6C6` face, 1px black outline. Slots inset: `#373737` top-left, `#FFFFFF` bottom-right, `#8B8B8B` face."
- **In Minecraft:** Those hex values are what `inventory.png` and `container/slot.png` hold in 1.21.1. The two corners where light meets dark use the face color. A vanilla button has one light row on top and two dark rows at the bottom.
- **Overuse:** Bevel on every label and divider turns the screen to noise. Raise what can be pressed, sink what holds something, leave the rest flat. Never light one part from another direction.

### Slot grid (18px pitch) — slot ızgarası `minecraft`
- **Meaning:** Slots are 18x18 frames placed every 18px, with the 16x16 item 1px inside.
- **Changes:** The screen lines up with the player inventory below it. Replaces round-number layouts such as 200x150 with 10px padding.
- **Prompt:** "176 wide, slots on the 18px grid starting at x=8, player inventory at (8, 84), hotbar at (8, 142)."
- **In Minecraft:** `Slot` x/y is the item area, so the frame is drawn at x-1, y-1. `AbstractContainerScreen` defaults: `imageWidth` 176, `imageHeight` 166. More shapes: `minecraft-container-screens`.
- **Overuse:** Skill trees, maps and dialogs hold no items. Forcing them on the slot grid makes them look like chests.

### GUI scale and integer scaling — GUI ölçeği, tam sayı ölçekleme `minecraft` / `general`
- **Meaning:** One GUI pixel becomes n x n screen pixels, with n a whole number, so every pixel stays square.
- **Changes:** No blur or shimmer, and nothing falls off small screens. Replaces `pose().scale(0.75f)` and percent-based sizes.
- **Prompt:** "Whole GUI pixels only, no fractional `scale`. Must fit 320x240 GUI pixels and work at scale 1, 2, 3, 4 and Auto."
- **In Minecraft:** The highest scale offered is `max(1, min(floor(w/320), floor(h/240)))`, so a normal window has at least 320x240 GUI pixels. At 1920x1080, scale 4 gives 480x270. Read `guiWidth()` and `guiHeight()`, never the window size.
- **Overuse:** Asking for a custom scale slider per element. Offer it only if players ask for it.

### Mixels (mixed pixel sizes) — karışık piksel boyutu `general`
- Full entry: `../minecraft-terms-textures/references/pixel-craft.md`. In a GUI it comes from `pose().scale`, from a 32x32 PNG drawn into 16x16, and from items at odd scales. Say: "Bigger icon = redraw it bigger, do not scale." One 2x title per screen is fine.

### Pixel snapping — piksele oturtma `general`
- **Meaning:** Rounding positions and sizes to whole pixels before drawing.
- **Changes:** Moving or filling parts step cleanly. Replaces sliding, shimmering edges.
- **Prompt:** "Snap to whole GUI pixels: `int x = (guiWidth - w) / 2`, fill width `Mth.floor(w * ratio)`. No `partialTick` in HUD positions."
- **In Minecraft:** `blitSprite` takes ints, so most drift comes from `pose().translate` with floats.
- **Overuse:** Things that track the world, such as a marker over a mob, should follow smoothly. Snap the sprite's own pixels, not its path.

### Limited palette — sınırlı palet `general`
- **Meaning:** A small fixed set of colors per sprite, reused across the set.
- **Changes:** Icons look drawn, not filtered. Replaces gradients and one-accent-color UI.
- **Prompt:** "Max 4 colors per HUD icon: dark, base, highlight, outline. Same 12-color palette for the whole GUI."
- **In Minecraft:** The vanilla full heart uses 3 colors, the empty heart 2, the furnace arrow 3, the recipe toast 3. The hunger icon is the rich one, with 9.
- **Overuse:** A palette so small that empty, half and full look alike.

### Visual hierarchy — görsel hiyerarşi `general`
- **Meaning:** Arranging size, contrast and grouping so the eye goes to the most important thing first.
- **Changes:** The player finds the output slot or the warning at once. Replaces screens where every part has a border, a color and a label.
- **Prompt:** "Hierarchy: 1) output slot, 26x26 frame, 2) progress arrow, 3) everything else in panel gray. Only one accent color, used once."
- **In Minecraft:** Vanilla does it with size, not color: the crafting result has a 26x26 frame, inputs 18x18. Test by squinting at or blurring a screenshot.
- **Overuse:** Adding a second and third "important" thing cancels the first.

### Negative space — boş alan, nefes payı `general`
- **Meaning:** Empty area left on purpose so parts separate without lines.
- **Changes:** Fewer boxes and dividers. Replaces box-in-box layouts.
- **Prompt:** "Separate groups with 8px of empty panel instead of a divider. 2px between an icon and its label. No inner frames."
- **In Minecraft:** The furnace screen is mostly empty panel around five elements. The gap between inventory and hotbar is 4px, and that alone marks two groups.
- **Overuse:** Web-sized padding. On a 176px panel, 16px of padding on each side wastes a slot column.

### Proximity and common region — yakınlık ve ortak alan `general`
- **Meaning:** Things that sit close, or inside one shared area, are read as one group.
- **Changes:** Labels, values and buttons attach to the right thing. Replaces evenly spaced controls.
- **Prompt:** "Fuel slot and flame 2px apart as one group, 18px or more to the next group. Put the filter slots in one sunken tray, no other tray on the screen."
- **In Minecraft:** A sunken tray is one nine-slice inset behind several slots. Closeness is enough in most cases.
- **Overuse:** A tray per group. More than two makes the panel a form.

### Figure and ground — şekil ve zemin ayrımı `general`
- **Meaning:** Whether an element separates from whatever is behind it.
- **Changes:** The HUD stays readable on snow and in caves with no dark box. Replaces the translucent black panel.
- **Prompt:** "Separate it from the world with a 1px dark outline in the sprite itself, not a box. Test on snow, sand, Nether and in a cave."
- **In Minecraft:** Hearts and food sit on a dark drawn container sprite. HUD text uses the vanilla shadow (`drawString` draws it by default).
- **Overuse:** An outline on elements inside a screen, where the panel is already the ground.

### Silhouette — siluet `general`
- **Meaning:** The outer shape of an icon with its inside filled in one color.
- **Changes:** Abilities can be told apart at 16x16 and in the corner of the eye. Replaces a set of glowing orbs that differ by color.
- **Prompt:** "Each of the 6 ability icons must be recognisable as a solid black 16x16 shape. No circular badge behind them."
- **In Minecraft:** Vanilla uses real silhouettes for empty slots: `item/empty_slot_ingot` is a single color, `#555555`.
- **Overuse:** Shapes so abstract that nobody can say what they are. Prefer an object over a symbol.

### Skeuomorphism (material UI) — gerçek nesneye benzetme `general`
- **Meaning:** An interface that borrows the look or behaviour of a real object.
- **Changes:** The screen gets a material and a reason for its layout: a page, a workbench, a gauge plate. Replaces the abstract panel.
- **Prompt:** "Make it a brewer's ledger: paper page, ink labels, one wax-seal button. The material is paper only."
- **In Minecraft:** The book, lectern and cartography table screens show the object itself. The material should match the block that opens the screen.
- **Overuse:** Wood, brass, parchment and gems on one screen. One main material, one accent. Slot positions never move for the theme.

### Chrome (frame versus content) — çerçeve, arayüz kabuğu `general`
- **Meaning:** The parts that surround the content: frames, title bars, tabs, dividers.
- **Changes:** Forces a budget for decoration. Replaces header bars with the mod's name and corner ornaments on every box.
- **Prompt:** "Chrome budget: 7px frame, one title line, nothing else. No header bar, no mod logo, no footer."
- **In Minecraft:** A vanilla container has 7px of frame before the first slot frame and one text title.
- **Overuse:** Cutting the frame completely. The bevel is what makes it a Minecraft panel.

### Optical alignment — göze göre hizalama `general`
- **Meaning:** Placing something where it looks centered, even when the numbers say otherwise.
- **Changes:** Arrows, swords and flames stop looking 1px off. Replaces blind `(w - iw) / 2`.
- **Prompt:** "Center by eye: nudge the arrow 1px toward its tip, and list any nudge in a comment."
- **In Minecraft:** At 16x16 an odd-sized icon has no true center. Pick one side and keep it for the whole set.
- **Overuse:** Slots, bars and text baselines. Those follow the grid.
