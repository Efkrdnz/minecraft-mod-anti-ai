---
name: minecraft-content-voice
description: Use when writing any player-facing text for a Minecraft mod - item, block, entity, effect and ability names, en_us.json / tr_tr.json lang entries, tooltips, lore, advancements, chat, action bar and title messages, config comments, mod descriptions for CurseForge/Modrinth. Keeps the wording plain and vanilla-like instead of the overblown, emoji-heavy style that marks text as AI-written.
---

# Player-facing text that doesn't read as AI

## The tells
- **Epic compound names**: "Ethereal Blade of the Shattered Void", "Celestial
  Aegis", "Arcane Nexus Core". Vanilla names are 1-3 plain words: "Netherite
  Sword", "Echo Shard", "Recovery Compass", "Trial Key".
- **Marketing verbs**: unleash, harness, wield the power of, ancient, forbidden,
  mystical, legendary, imbued, infused, primordial, ultimate.
- **Lore on everything**: two gray italic lines under every item.
- **Symbols and emoji**: ✦ ⚡ ★ ❖ ➤ ▶ ⚔ 🔥 in names, tooltips, chat.
- **Chat as a log**: `§6[MyMod]§r §aAbility activated!`, "§cYou don't have enough
  mana!", "Cooldown: 3.2s" every time something happens.
- **Stat walls in tooltips**: "Damage: 12.5 | Speed: 1.6 | Crit: 15% | Mana Cost: 20".
- **Color soup**: every tooltip line a different `§` color, rarity always EPIC.
- **Mod page voice**: "Embark on an epic journey...", "Elevate your gameplay",
  "Whether you're a seasoned player or a newcomer", lists of features with emoji
  bullets.

## Rules
- Name things for what they are: material + object ("Frost Staff", "Blood Altar",
  "Wind Charm"). Proper nouns only for unique things (bosses, structures).
- Tooltips: only what the player cannot see otherwise, in one short line, gray
  (`ChatFormatting.GRAY`). Use vanilla's attribute lines for stats (attribute
  modifiers on the item) instead of writing them by hand.
- Lore: rare, only for a few special items, and short. Unique items only.
- Feedback goes to the right channel, rarely:
  - failure (no mana): a quiet sound (`UI_BUTTON_CLICK` low pitch, or a custom "fizzle")
    and/or a brief HUD flash on the mana row. Not chat.
  - action bar only for things the player must read right now, and in plain words
    ("Not enough mana"). No mod-name prefix.
  - chat only for things worth keeping in the log (a boss spawned, a rare event).
- Colors: use the `Rarity` system sparingly (most items COMMON/UNCOMMON). One
  accent color per tooltip at most.
- No symbols or emoji in names or tooltips, unless the game style of the mod is
  built around a glyph language the user designed.
- Every string in the lang file, never hard-coded literals. Keys follow vanilla:
  `item.<modid>.frost_staff`, `effect.<modid>.chilled`, `<modid>.ability.dash`.
- Advancement titles: short and a bit playful like vanilla ("Hot Stuff",
  "Isn't It Iron Pick"). Descriptions: one sentence saying what to do.
- Mod pages: say what the mod adds in plain sentences, show screenshots/GIFs,
  list versions and loaders. No hype words, no emoji bullets.
- For anime/franchise-inspired mods, use the source's own terms correctly
  instead of inventing fantasy ones, and keep them short.

## Before / after

| Before | After |
|---|---|
| `✦ Ethereal Blade of the Void ✦` | `Void Blade` |
| `§5§oForged in the heart of a dying star, this blade hungers for souls.` | (no lore) or `§7Hits harder at night` |
| `§6[MyMod]§r §bYou have unleashed Shadow Extraction!` | sound + HUD icon flash; no message |
| `§cNot enough mana! (12/20)` in chat | action bar `Not enough mana`, or just a fizzle sound |
| Tooltip: `⚔ Damage: 12 ⚡ Speed: 1.6 ✦ Crit: 15%` | vanilla attribute lines, plus `§7Critical hits freeze the target` |
| Mod page: "🔥 Embark on an epic journey of power! 🔥" | "Adds frost magic: 3 staves, 5 spells, and a frozen temple structure." |

## Turkish and other languages
Same rules in every language file. In `tr_tr.json`, use natural Turkish game
terms (for example "Buz Asası", not a word-by-word translation of an English
epic name), and keep the same short length.

## See also

- `minecraft-books-tooltips`: how the text is laid out in tooltips and guide books.
- `minecraft-art-styles`: each style's naming flavor.
- `minecraft-sound-design`: subtitles for sounds.
