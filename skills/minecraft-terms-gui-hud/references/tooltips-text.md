# Tooltip and text terms

Ordered by how much they change the result. For tooltip colors, books and code use
`minecraft-books-tooltips`. For the wording itself use `minecraft-content-voice`.

Contents: Progressive disclosure, Tooltip component, Information scent, Attribute lines,
Item bar, Keybind component, Text expansion, Tooltip style, Rarity color, Narration

### Progressive disclosure — kademeli bilgi verme `general`
- **Meaning:** Show the essentials first and the rest when asked.
- **Changes:** Tooltips shrink to one or two lines. Replaces the 9-line stat wall.
- **Prompt:** "Default: name plus 1 gray line. With Shift: 2 more lines. One extra level only. Show the Shift hint only when there is something behind it."
- **In Minecraft:** `Screen.hasShiftDown()` on the client. `TooltipFlag#isAdvanced` (F3+H) is a second, separate level for ids and raw numbers. Long how-to belongs in a guide book, or in Ponder-style scenes as in Create.
- **Overuse:** Hiding what decides use: a cost, a danger, "breaks after one use". Never put that behind Shift.

### Tooltip component (image in a tooltip) — tooltip bileşeni `minecraft`
- **Meaning:** A drawn row inside a tooltip, next to the text rows.
- **Changes:** Pips or items appear in the tooltip. Replaces "Stored: 12x Iron, 3x Gold, 7x Coal".
- **Prompt:** "Tooltip component: a row of up to 5 stored items, 18px pitch, then '+3' in gray. Placed right under the name."
- **In Minecraft:** `Item#getTooltipImage` returns your `TooltipComponent`. A `ClientTooltipComponent` draws it with `getHeight()`, `getWidth(font)`, `renderImage(...)`. Register: `RegisterClientTooltipComponentFactoriesEvent` (Forge, NeoForge, mod bus) or `TooltipComponentCallback` (Fabric). The game puts it on line 2, after the name. From 1.21.2 `getHeight` takes the font.
- **Overuse:** Full menus inside a tooltip. If the player wants to click it, it is a screen.

### Information scent — bilgi kokusu, ipucu gücü `general`
- **Meaning:** How well a label lets you guess what is behind it.
- **Changes:** Tabs, buttons and book entries get names that say what you get. Replaces "Info", "Misc", "Settings 2".
- **Prompt:** "Name each tab by what is inside, key noun first, max 2 words: 'Fuel', 'Side inputs'. Icon = an item from that tab. Page title repeats the tab name."
- **In Minecraft:** Icon-only tabs need a tooltip: `widget.setTooltip(Tooltip.create(...))`, which works on keyboard focus too.
- **Overuse:** Long labels that explain everything. The tooltip can hold the second half.

### Attribute lines — özellik satırları `minecraft`
- **Meaning:** The game's own "When in Main Hand: +7 Attack Damage" block.
- **Changes:** Stats read the same as on every other item. Replaces "⚔ Damage: 7".
- **Prompt:** "Damage and speed as real attribute modifiers, so vanilla writes the lines. Write no stat by hand."
- **In Minecraft:** 1.21.1: `ItemAttributeModifiers` in the item properties. 1.20.1: `getDefaultAttributeModifiers` or a stack-aware loader version. The header text comes from `item.modifiers.*`.
- **Overuse:** Making an attribute for something that is not a number on the player.

### Item bar — eşya üstü çubuk (dayanıklılık çubuğu) `minecraft`
- **Meaning:** The small bar under an item icon.
- **Changes:** Charge is visible in the hotbar with no HUD at all. Replaces a "Charge: 340/500" line.
- **Prompt:** "Show charge as the item bar: 0 to 13 px, one fixed blue, hidden when full."
- **In Minecraft:** `isBarVisible`, `getBarWidth` (0 to 13), `getBarColor` on `Item`. For something else on the icon, Forge and NeoForge have `IItemDecorator`.
- **Overuse:** An item that also has durability. One bar, one meaning.

### Keybind component — tuş adı bileşeni `minecraft`
- **Meaning:** Text that shows the key the player really has bound.
- **Changes:** Hints stay right after rebinding. Replaces a hard-coded "Press R".
- **Prompt:** "Hint uses the bound key: 'Hold %s to charge' with a keybind component. If it is unbound, say so."
- **In Minecraft:** `Component.keybind("key.mymod.charge")`, or `KeyMapping#getTranslatedKeyMessage()`. `isUnbound()` tells you when there is none.
- **Overuse:** Key hints on screen forever. Show them until the key was used about 3 times.

### Text expansion — çeviride metin uzaması `general`
- **Meaning:** Translations are longer than English, so layouts need slack.
- **Changes:** Turkish and German labels fit. Replaces fixed 60px buttons and scaled-down text.
- **Prompt:** "All text from lang keys. Size the button from `font.width(label) + 16`, leave 30% spare width, test in Turkish and German and with Force Unicode Font."
- **In Minecraft:** `Font#width`, `Font#split`. `AbstractWidget` scrolls a label that is too long (`renderScrollingString`). Vanilla 1.21.1 does not wrap item tooltip lines, NeoForge does, so on Fabric break long lines yourself.
- **Overuse:** Buttons that change size while the player looks at them.

### Tooltip style — tooltip stili `minecraft`
- **Meaning:** A custom frame and background for one item's tooltip.
- **Changes:** A special item stands apart without symbols and rainbow text.
- **Prompt:** "Tooltip style for the 3 boss items only: same shape as vanilla, border from `#C8A24A` to `#6B4A17`, background stays near-black."
- **In Minecraft:** Vanilla 1.21.1 colors: background `0xF0100010`, border `0x505000FF` to `0x5028007F`. Forge 1.20.1 and NeoForge 1.21.1: `RenderTooltipEvent.Color`. 1.21.2+: the `tooltip_style` component points to nine-slice `tooltip/<name>_background` and `_frame` sprites.
- **Overuse:** A style for every item. Then none is special.

### Rarity color — nadirlik rengi `minecraft`
- **Meaning:** The color of the item name.
- **Changes:** One signal, used the way the game uses it. Replaces bold multicolor names and "[LEGENDARY]".
- **Prompt:** "Rarity: common for tools, rare for the 2 boss drops, nothing epic. No color codes in names."
- **In Minecraft:** `Item.Properties#rarity(Rarity.RARE)`. Common white, uncommon yellow, rare aqua, epic light purple.
- **Overuse:** Everything epic.

### Narration — sesli anlatım (ekran okuyucu) `minecraft`
- **Meaning:** The text the narrator speaks for a control.
- **Changes:** Icon buttons have a real name. This also forces every icon to have a clear meaning.
- **Prompt:** "Every icon-only button has a `Component` message with its name, for the narrator, even though it is not drawn."
- **In Minecraft:** Pass the message to the widget constructor and fill `updateWidgetNarration` with `defaultButtonNarrationText` or your own. Do not use Unicode symbols as icons: a screen reader reads their official names.
- **Overuse:** Reading out values that change every tick.
