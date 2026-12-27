# UX and readability terms

Words for how it feels to use, and for who can read it. Ordered by effect.

Contents: Feedforward, Feedback and response time, Redundant coding, Contrast ratio,
Recognition over recall, External consistency, Clutter, Mode

### Feedforward (cost and result preview) — ön gösterim, bedel ön izlemesi `general`
- **Meaning:** Showing what an action will do before it is done.
- **Changes:** The player sees the cost on the resource itself. Replaces "Cost: 30 mana" text and failed casts.
- **Prompt:** "While the spell is selected, the 3 pips it would spend blink. If there are not enough, the missing ones show as an outline."
- **In Minecraft:** AppleSkin is the known example: hold food and the hunger row previews the gain. Placement previews and the enchanting table's clue work the same way.
- **Overuse:** Previewing everything the cursor passes. Only for the selected or held thing, and never two previews on one row.

### Feedback and response time — geri bildirim, tepki süresi `general`
- **Meaning:** The visible or audible answer to an action. Up to about 0.1 s feels instant.
- **Changes:** Presses feel connected. Replaces waiting for the server before anything happens.
- **Prompt:** "Answer every key press within 2 ticks on the client: sprite swap plus one sound. If the server says no, show the blocked state."
- **In Minecraft:** 2 ticks are 0.1 s. Play the client part at once and let the server confirm the real change. Click sounds: `playDownSound`.
- **Overuse:** Flash, sound, particles and shake for the same small event. One or two channels are enough.

### Redundant coding (not color alone) — çift kodlama, yalnız renge güvenmeme `general`
- **Meaning:** Giving one piece of information in two ways, such as color and shape.
- **Changes:** Color-blind players and dark monitors are covered, and icons get better. Replaces red and green dots.
- **Prompt:** "Input, output and off modes differ by shape as well as color: arrow in, arrow out, empty ring."
- **In Minecraft:** Poisoned, withered, frozen and hardcore hearts are each drawn differently, not only tinted. Test by turning a screenshot gray.
- **Overuse:** Shape, color, text and sound for a minor state.

### Contrast ratio — kontrast oranı `general`
- **Meaning:** A number for how far apart two colors are in brightness, from 1:1 to 21:1.
- **Changes:** Text is readable by measure, not by taste. Replaces dark gray on black and pastel on parchment.
- **Prompt:** "Text at least 4.5:1 against its background, big elements at least 3:1. List the ratio for each text color."
- **In Minecraft:** Computed from vanilla colors: label `#404040` on panel `#C6C6C6` is 6.1:1, gray text on a tooltip 8.8:1, dark gray (`#555555`) on a tooltip only 2.7:1, dark red 2.6:1. Use dark gray only for text nobody needs. The 4.5:1 and 3:1 values come from Xbox Accessibility Guideline 102.
- **Overuse:** Pure white on pure black everywhere. Decoration needs no ratio.

### Recognition over recall — hatırlatma yerine tanıtma `general`
- **Meaning:** Let people see their options instead of having to remember them.
- **Changes:** Icons are things the player already knows. Replaces abstract runes and unlabeled hotkeys.
- **Prompt:** "Ability icons show the object or the result, not a symbol. Bound key in small text on the slot, name in a tooltip."
- **In Minecraft:** Use the mod's own item textures as tab and category icons, as creative tabs do.
- **Overuse:** Labels on everything a player uses 200 times a day.

### External consistency — oyunla tutarlılık (vanilla uyumu) `general`
- **Meaning:** Doing things the way the rest of the platform does, here vanilla.
- **Changes:** Players need no explanation. Replaces new meanings for right-click, Shift and Escape.
- **Prompt:** "Keep vanilla conventions: Escape and the inventory key close, Shift-click moves, right-click takes half, top-left title, output on the right."
- **In Minecraft:** If you change one convention for a good reason, change only that one.
- **Overuse:** Using it as an excuse for a dull screen. Layout and input stay vanilla, the material can be yours.

### Clutter (signal and noise) — görsel kalabalık `general`
- **Meaning:** Everything on screen that does not help the current decision.
- **Changes:** Gives permission to delete. Replaces mod-name headers, dividers, counters and duplicate info.
- **Prompt:** "Remove anything the player would not act on. List what you removed. Never repeat info vanilla already shows."
- **In Minecraft:** Count your permanent HUD elements. More than two from one mod is a warning sign.
- **Overuse:** Removing units, warnings or the one number people plan with.

### Mode — kip, mod durumu `general`
- **Meaning:** A state in which the same input does something else.
- **Changes:** The current mode is visible where the player looks. Replaces a chat line "Mode: Dig".
- **Prompt:** "The tool has 3 modes. Each changes the item model's tip, so the mode is visible in the hand and hotbar. Switching shows the name once above the hotbar."
- **In Minecraft:** An item model property (1.20.1 and 1.21.1) or `items/*.json` (1.21.4+) for the look, and `displayClientMessage(text, true)` for the name.
- **Overuse:** More than 4 modes on one key. Use a radial menu.
