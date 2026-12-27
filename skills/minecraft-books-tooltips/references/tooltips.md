# Item tooltips

A tooltip is read in half a second while the player hovers in an inventory. It
answers one question: what does this thing do that I can't see? Everything else
is noise.

## What AI tooltips look like

```
✦ Shadow Monarch's Blade ✦                 (light purple, bold)
§7§o"Forged in the abyss, it hungers..."    (gray italic lore)
                                            (empty spacer line)
§6⚔ Damage: §c15.5                          (gold label, red value)
§6⚡ Attack Speed: §b1.8                     (gold label, aqua value)
§6✦ Special: §dShadow Extraction            (gold label, pink value)
§a▶ Right-click to summon shadows!          (green)
§e➤ Tip: Works best at night!               (yellow)
§8[Rarity: §5§lLEGENDARY§8]                  (rainbow soup)
```

Nine lines, seven colors, six symbols, two of them missing from the vanilla font.
None of it is wrong in code. All of it says "generated".

## The hand-made version

```
Shadow Blade                                (name, rarity color only if it earns it)
Raises fallen mobs as shadows               (gray, one line)
Hold Shift for details                      (gray, only if there are details)

When in Main Hand:                          (vanilla attribute block, automatic)
 15 Attack Damage
 1.8 Attack Speed
```

With Shift held, the hint line is replaced by up to two gray lines:
```
Right-click a defeated mob to raise it
Shadows fade at sunrise
```

## Rules

### Length
- **Default: 0 or 1 description line.** Plenty of good mod items have none.
- **Shift: at most 2 more lines.** If it needs more, it belongs in the guide book
  (and the tooltip can say `Read more in the Field Guide` in gray, once).
- **Line width: about 30-40 characters.** Split long text into two lang keys
  (`.desc.0`, `.desc.1`) at a natural break, or wrap with `Font#split` at a fixed
  pixel width (about 150-200 px). Never let one line run half the screen wide.
- No empty spacer lines inside your own text. Vanilla adds the gap before the
  attribute block itself.

### Content
- Say what is not visible: a hidden effect, a trigger, a condition. "Burns
  undead", "Works only in the Nether", "Charges in sunlight".
- Do not repeat the name, the item type, the mod name (JEI/EMI already show it
  in blue italic), or the rarity.
- Damage, speed, armor, toughness, reach: **attribute modifiers on the item**,
  so vanilla prints them in its own format and color. Never hand-write
  "Damage: 12".
- Counts and charges that change: a short value line ("3 charges"), or better,
  the item bar (`isBarVisible` / `getBarWidth` / `getBarColor`) like a tool's
  durability, or a model predicate that changes the item texture.
- Controls: name the action plainly, with the real key name from the key mapping
  (`KeyMapping#getTranslatedKeyMessage`), not a hard-coded "R" or "[V]".
- Lore: rare, only for unique items, one line, and not italic purple. Vanilla's
  own lore-like lines (music discs, banner patterns, smithing templates) are plain
  gray.

### Color
- Description lines: `ChatFormatting.GRAY`. Shift hint and Shift lines too.
  Keep `DARK_GRAY` for text nobody has to read, such as debug ids: on the dark tooltip
  background it has a contrast of only about 2.7 to 1, gray has about 8.7 to 1.
- At most **one** accent per tooltip, used for one meaning everywhere in the mod
  (for example BLUE for a mana cost, like vanilla's blue attribute lines; RED for
  a drawback, like vanilla's negative effects).
- Name color = rarity. Most items COMMON. UNCOMMON (yellow) / RARE (aqua) / EPIC
  (light purple) only for things that are actually rare in play.
- No bold, no italic, no underline, no `§k` obfuscated text in tooltips. One
  exception: an item whose whole point is being unreadable (a cursed scroll) may
  obfuscate one word, once.
- Never write `§` codes in Java strings or lang values. Use
  `Component.translatable(key).withStyle(ChatFormatting.GRAY)`. Lang values stay
  plain text, so translators can't break them.

### Symbols and fonts
- The vanilla default font draws ASCII and Latin accents from bitmap sheets.
  Anything else (✦ ⚔ ★ ➤ ❤ ● and all emoji) falls back to Unifont, which is a
  different size and stroke. It looks wrong next to the bitmap letters.
- If the mod truly has a glyph language (runes, a "system" alphabet), make it a
  **custom bitmap font** (`assets/<modid>/font/<name>.json` with a `bitmap`
  provider and a drawn PNG at the vanilla 8px height) and use it on purpose,
  for that and nothing else.
- For icons inside a tooltip (a mana orb next to a cost), use a tooltip image
  component (below), not a Unicode character.

### Shift-for-more
- Hint line: `Hold Shift for details` in gray. Translate "Shift" through a
  lang key or the key name so it reads right in every language.
- Only show the hint when there are details. A hint on every item is noise.
- `Screen.hasShiftDown()` is client-only. Call it from client code: the tooltip
  event (always client), or a client helper the item calls. On Forge/NeoForge,
  `appendHoverText` itself is only called on the client, but keep the
  `Screen` reference out of common classes that load on a dedicated server
  if your setup verifies them eagerly.
- Advanced tooltips (F3+H, `TooltipFlag.isAdvanced()`): fine for debug ids and
  internal values. Players who turned it on want that. Keep it dark gray.

### Custom tooltip looks
- Default: keep the vanilla tooltip background. It is the one dark floating panel
  vanilla has, and players read it as "Minecraft".
- Tinting the border per mod or per rarity is fine if it stays in the vanilla
  shape: very dark background (alpha about `0xF0`), a 1px border that runs from
  a lighter to a darker shade of one hue. Colors per style are in
  `style-variants.md`. Forge 1.20.1 and NeoForge 1.21.1: `RenderTooltipEvent.Color`.
  Fabric 1.21.1: no Fabric API hook; a mixin into the tooltip background renderer,
  or keep vanilla. 1.21.2+: the `tooltip_style` item component points at your
  own nine-slice `tooltip/<name>_background` and `_frame` sprites.
- Never: rounded rectangles, drop shadows, gradients across the whole background,
  glowing animated borders, a header bar with the item name in a different box.
- Image tooltips (a row of 9x9 icons, a mini map, a bundle-like grid): return a
  `TooltipComponent` from `Item#getTooltipImage` and register a client renderer
  (see `loader-notes.md`). Draw the icons as sprites at 1x, like the bundle tooltip.

## Lang layout

```json
{
  "item.mymod.shadow_blade": "Shadow Blade",
  "item.mymod.shadow_blade.desc": "Raises fallen mobs as shadows",
  "item.mymod.shadow_blade.desc.shift.0": "Right-click a defeated mob to raise it",
  "item.mymod.shadow_blade.desc.shift.1": "Shadows fade at sunrise",
  "tooltip.mymod.hold_shift": "Hold %s for details",
  "tooltip.mymod.key.shift": "Shift"
}
```

`tr_tr.json`, same keys, same length:
```json
{
  "item.mymod.shadow_blade": "Gölge Kılıcı",
  "item.mymod.shadow_blade.desc": "Ölen yaratıkları gölge olarak kaldırır",
  "tooltip.mymod.hold_shift": "Ayrıntılar için %s basılı tut"
}
```

## A shared helper

Put the pattern in one client helper so every item behaves the same:

```java
// client-only. Mojang mappings; see loader-notes.md for where to call it.
public final class Tooltips {
    public static void add(String key, List<Component> lines) {
        Language lang = Language.getInstance();
        if (lang.has(key + ".desc")) {
            lines.add(Component.translatable(key + ".desc").withStyle(ChatFormatting.GRAY));
        }
        if (!lang.has(key + ".desc.shift.0")) return;
        if (Screen.hasShiftDown()) {
            for (int i = 0; lang.has(key + ".desc.shift." + i) && i < 2; i++) {
                lines.add(Component.translatable(key + ".desc.shift." + i).withStyle(ChatFormatting.GRAY));
            }
        } else {
            lines.add(Component.translatable("tooltip.mymod.hold_shift",
                    Component.translatable("tooltip.mymod.key.shift").withStyle(ChatFormatting.WHITE))
                .withStyle(ChatFormatting.GRAY));
        }
    }
}
```

The `i < 2` cap is the point: it makes the short tooltip the only possible one.
