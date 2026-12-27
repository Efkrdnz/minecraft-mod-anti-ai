# Screen, widget and input terms

Ordered by how much they change the result. For geometry and full code use
`minecraft-container-screens` and `minecraft-gui-hud`.

Contents: Widget states, Blocked state with a reason, Empty-slot silhouette, Progress
fill, Affordance and signifier, Focus and keyboard navigation, Ghost item, Quick-move,
Hit target, Layout containers, Scissor, Exclusion area, Paper doll, Empty state,
Confirmation, Live preview, Background blur

### Widget states — bileşen durumları `general`
- **Meaning:** The set of looks one control has: normal, hovered or focused, disabled, selected.
- **Changes:** Controls answer the player. Replaces one sprite tinted by `setColor` or a hover box.
- **Prompt:** "Button with 3 drawn sprites: normal, highlighted (outline goes white), disabled (whole face two steps darker, no top light). No runtime tint."
- **In Minecraft:** 1.20.2+: `WidgetSprites(enabled, disabled, focused)`, or four sprites with `disabledFocused`, passed to `ImageButton`. Vanilla `button_highlighted` turns the black outline white, and `button_disabled` drops the light top row. 1.20.1: rows in one sheet. There is no pressed sprite in vanilla, only the click sound.
- **Overuse:** States that look almost the same. If you cannot tell two apart at GUI scale 1, redraw them.

### Blocked state with a reason — nedenini söyleyen engel durumu `general`
- **Meaning:** Showing that something cannot be done and why, at the place where it fails.
- **Changes:** No more "why does it not work". Replaces a silent gray button or a chat error.
- **Prompt:** "When the recipe is invalid, draw a crossed arrow over the progress arrow. Tooltip on it: one line with the reason, e.g. 'Needs 3 more copper'."
- **In Minecraft:** Vanilla puts a 28x21 error sprite over the arrow in the anvil and smithing screens (`container/anvil/error`), with texts such as "Too Expensive!" and "Item can't be upgraded this way".
- **Overuse:** Listing every failed condition. Show the first one the player can fix.

### Empty-slot silhouette — boş yuva silüeti `minecraft`
- **Meaning:** A faint shape inside an empty slot that shows what goes in.
- **Changes:** The slot explains itself. Replaces text labels such as "FUEL" beside slots.
- **Prompt:** "Empty-slot icon for each input: 16x16, one flat color `#555555`, an outline of the item type. It disappears when the slot is filled."
- **In Minecraft:** Override `Slot#getNoItemIcon`, which returns an atlas and texture pair in 1.20.1 and 1.21.1. Slots that take several item types can cycle icons with `CyclingSlotBackground`, as the smithing table does.
- **Overuse:** Plain storage slots. A silhouette there suggests a limit that does not exist.

### Progress fill (cropped sprite) — kırparak dolan ilerleme göstergesi `minecraft`
- **Meaning:** An empty sprite with a full copy on top, cropped to the current amount in whole pixels.
- **Changes:** Progress has shape and shading. Replaces a green `fill()` rectangle and "45%".
- **Prompt:** "Arrow 24x16, empty in the background, full sprite cropped left to right: `Mth.ceil(24 * progress / max)` px. Percent only in the tooltip."
- **In Minecraft:** `blitSprite(id, 24, 16, 0, 0, x, y, filled, 16)` in 1.21.1. Do not give this sprite nine-slice scaling. Sync through `ContainerData`: each value is sent as a short, so split anything above 32767 in two.
- **Overuse:** Filling something whose shape has no direction, such as a round gem.

### Affordance and signifier — kullanılabilirlik ipucu, işaretçi `general`
- **Meaning:** An affordance is what you can do with a thing. A signifier is the visible cue that tells you so.
- **Changes:** Clickable parts look clickable. Replaces flat text that turns out to be a button.
- **Prompt:** "Signifiers: anything clickable is raised and highlights on hover. Anything that only shows data is flat or sunken and never highlights."
- **In Minecraft:** Raised bevel = press. Sunken = put something in or read. A 12x15 raised thumb in a sunken track = drag.
- **Overuse:** Adding "Click here" text on top of a good signifier.

### Focus and keyboard navigation — odak ve klavye gezintisi `general`
- **Meaning:** One control is current, visibly marked, and keys move that mark in a sensible order.
- **Changes:** The screen works with Tab, arrows, Enter and Escape. Replaces mouse-only custom widgets.
- **Prompt:** "Every control reachable with Tab, top-left to bottom-right. Focus uses the highlighted sprite. First focus: the search box. Escape closes."
- **In Minecraft:** Extend `AbstractWidget` or use vanilla widgets, add them with `addRenderableWidget` in that order, set the start with `setInitialFocus`. Check `isHoveredOrFocused()`, not just hover. `updateWidgetNarration` makes the narrator read it.
- **Overuse:** Making labels and decoration focusable. Do not steal the inventory key from a focused text box.

### Ghost item (filter slot) — hayalet eşya, filtre yuvası `minecraft`
- **Meaning:** A slot that shows an item as a setting. No real item is stored.
- **Changes:** Filters are set by dragging, and nothing is lost. Replaces typing item ids or storing a real stack.
- **Prompt:** "9 ghost slots for the filter: clicking with an item copies it, count 1, the player keeps the stack. Right-click clears. Different slot frame from real slots."
- **In Minecraft:** The menu must handle the click itself and never move the stack. `renderFakeItem` draws it, and `Slot#isFake` exists in 1.21.1 but not in 1.20.1. Let JEI drop on it with `IGhostIngredientHandler`.
- **Overuse:** Ghost slots that look like normal ones. Players will think their item vanished.

### Quick-move (shift-click) — hızlı taşıma `minecraft`
- **Meaning:** Shift-click sends a stack to the place it belongs.
- **Changes:** The screen feels finished. AI-made menus often move items to the wrong slot, or crash.
- **Prompt:** "Quick-move: fuel items go to the fuel slot, valid inputs to the input slot, anything else between inventory and hotbar. Output goes to the inventory, hotbar last slot first."
- **In Minecraft:** Override `quickMoveStack` in the menu and use `moveItemStackTo`. Return `ItemStack.EMPTY` when nothing moved, or the game keeps looping.
- **Overuse:** Clever guessing. If an item fits two slots, choose one rule and keep it.

### Hit target (Fitts's law) — tıklama alanı `general`
- **Meaning:** Bigger and nearer targets are faster to hit.
- **Changes:** Fewer misclicks. Replaces 7px close buttons and tiny arrows.
- **Prompt:** "Clickable area at least 12x12 GUI pixels even if the icon is 8x8. Put the button next to the slot it acts on."
- **In Minecraft:** Vanilla buttons are 20 high and slots 18x18. Widget size is the hit area, so the sprite can be smaller than the widget.
- **Overuse:** Giant buttons with one short word.

### Layout containers — yerleşim kapsayıcıları `minecraft`
- **Meaning:** Vanilla classes that place widgets in rows, columns, grids, or a header, body and footer.
- **Changes:** Config and list screens line up like vanilla ones. Replaces hand-typed coordinates for 20 widgets.
- **Prompt:** "Config screen with `HeaderAndFooterLayout`: title in the header, options in two 150px columns, Done in the footer."
- **In Minecraft:** `HeaderAndFooterLayout`, `GridLayout`, `LinearLayout`, `FrameLayout`, `EqualSpacingLayout` in `net.minecraft.client.gui.layouts`, present in 1.20.1 and 1.21.1. Rearrange on resize.
- **Overuse:** Container screens. There the slot grid decides, not a layout class.

### Scissor (clipping) — makaslama, kırpma alanı `minecraft` / `general`
- **Meaning:** A rectangle outside which nothing is drawn.
- **Changes:** Scrolling lists end cleanly at the frame. Replaces rows that pop in and out or overlap the border.
- **Prompt:** "Clip the list to its inset area with scissor. Rows cut off mid-row at the edge so it is clear there is more."
- **In Minecraft:** `enableScissor(x1, y1, x2, y2)` with corners, not width and height, then `disableScissor()` in the same method.
- **Overuse:** Clipping text to hide that it is too long. Wrap it or shorten it.

### Exclusion area — hariç tutma alanı (JEI/EMI/REI) `minecraft`
- **Meaning:** A rectangle you report so recipe viewers keep their item list out of it.
- **Changes:** Side tabs are not buried under the item list.
- **Prompt:** "Report the 28px side tabs as an exclusion area to JEI, EMI and REI, and update it when a tab opens."
- **In Minecraft:** JEI: `IGuiContainerHandler#getGuiExtraAreas`. Names for the others are in `minecraft-container-screens`.
- **Overuse:** Reporting the full screen width, which hides the item list for good.

### Paper doll — karakter maketi `general`
- **Meaning:** The picture of the character in the equipment screen, dressed in what they wear.
- **Changes:** Equipment slots get meaning from their place around a body. Replaces a list of slot names.
- **Prompt:** "Paper doll in a 49x70 sunken window, equipment slots around it at the matching body height."
- **In Minecraft:** `InventoryScreen.renderEntityInInventoryFollowsMouse`.
- **Overuse:** On screens that have nothing to do with the body.

### Empty state — boş durum ekranı `general`
- **Meaning:** What a list or page shows when there is nothing in it yet.
- **Changes:** A new player learns the next step. Replaces a blank panel or "No data".
- **Prompt:** "Empty state for the quest list: one gray centered line, 'Talk to a villager to get a quest'. No icon, no button."
- **In Minecraft:** One `drawCenteredString` in the list area. The words follow `minecraft-content-voice`.
- **Overuse:** Illustrations and jokes. Empty storage slots need no message.

### Confirmation (confirm dialog, hold to confirm) — onay, basılı tutarak onaylama `general`
- **Meaning:** An extra step before something that cannot be undone.
- **Changes:** Accidents stop without slowing normal use. Replaces "Are you sure?" on everything.
- **Prompt:** "Only 'Reset all skills' asks. Hold 30 ticks, the button face fills left to right in whole pixels, releasing cancels. The label names the act."
- **In Minecraft:** `ConfirmScreen` covers the dialog case, and its `setDelay(ticks)` keeps the buttons off at first so a double click cannot pass. Hold to confirm needs a small `AbstractWidget` subclass.
- **Overuse:** Confirming what can be undone. Then offer undo instead.

### Live preview — canlı ön izleme `general`
- **Meaning:** The effect of a setting is visible while it is being changed.
- **Changes:** Players set it once. Replaces "apply, close, look, reopen".
- **Prompt:** "HUD position option: show the real HUD row behind the screen, moving as the option changes. Cancel restores the old value."
- **In Minecraft:** The loom, stonecutter and smithing table show the result before it is taken. For a HUD option, skip the background blur on that screen.
- **Overuse:** Previews that cost frames, such as a full structure re-rendered each frame.

### Background blur and dim — arka plan bulanıklığı `minecraft`
- **Meaning:** What the game draws between the world and your screen.
- **Changes:** Your screen matches the others. Replaces a second dark `fill()` over the whole screen.
- **Prompt:** "Use the vanilla background only. No extra full-screen fill, no second blur."
- **In Minecraft:** `renderBackground` draws it. The player sets the strength (Menu Background Blur, default 50%). In 1.21.6+ blur may run once per frame, so a second one is an error.
- **Overuse:** Blur behind something the player has to watch the world through, such as a wheel or a HUD editor.
