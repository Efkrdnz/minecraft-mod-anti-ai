# Before / after

## Item tooltip

Before (what a model writes when asked for "a nice tooltip"):
```
✦ Frostbite Staff ✦
§b§o"The cold of a thousand winters lies within."
§6⚡ Mana Cost: §b25
§6❄ Freeze Duration: §b3.5s
§6⚔ Damage: §c8
§a➤ Right-click to unleash a freezing blast!
§e★ Tip: Combine with Frost Armor for bonus damage!
§d§lEPIC
```

After:
```
Frost Staff
Freezes the first mob it hits
Hold Shift for details
```
Shift:
```
Frost Staff
Costs 25 mana
Frozen mobs take extra damage from falls
```
Damage moved to an attribute modifier. Rarity UNCOMMON. The armor combo went to the
guide book.

## Guide book landing text

Before:
> Welcome, brave adventurer, to the **Arcane Codex**! ✨ Within these ancient pages
> lie the secrets of the mystical arts. Harness the power of mana, forge legendary
> artifacts, and become the ultimate sorcerer! Turn the page to begin your epic journey...

After:
> Notes on mana crystals, altars and the staves you can make from them.
> Start with $(l:basics/mana_crystals)Mana Crystals$(/l).

## Book entry page

Before (one page, 19 lines, does not fit):
> The Mana Altar is a powerful arcane structure that allows you to harness the
> latent mystical energies of mana crystals. To construct the altar, you must first
> gather the required materials: 4x Polished Stone, 1x Mana Crystal Block...
> (continues with a full recipe written out in words, then a list of 6 features)

After (page 1 of 2, a spotlight page + 4 lines):
> [spotlight: Mana Altar]
> Place it on stone and right-click it with a $(item)mana crystal$() to charge it.
> A charged altar refills nearby staves.

Page 2 is the crafting page with one line under it: "Any stone works for the base."

## Advancement

| Before | After |
|---|---|
| `Obtain Frostbite Staff` / `Craft the legendary Frostbite Staff!` | `Cold Hands` / `Craft a frost staff` |
| `Master of Frost` / `Unleash the full fury of winter upon 100 enemies!` (task) | `Deep Freeze` / `Freeze 100 mobs` (challenge, hidden: false) |

## JEI info

Before: `✦ Mana Crystals are a rare and powerful resource! They spawn deep underground in the darkness. Tip: Bring a Fortune pickaxe! ✦`

After: `Found below Y 0 near amethyst geodes. Fortune gives more.`

## Skill node tooltip

Before:
```
§6§l⚔ SHADOW STEP ⚔
§7━━━━━━━━━━━━━━━
§fTeleport behind your enemy in the blink of an eye,
§fstriking from the shadows with deadly precision!
§7━━━━━━━━━━━━━━━
§bCost: §e3 SP   §bCooldown: §e8.0s   §bRange: §e12 blocks
§c🔒 LOCKED - Requires: Shadow Mastery II
```

After:
```
Shadow Step
Teleport behind the mob you're looking at
Needs Shadow Sense
```
Cost is shown by the point icon on the node frame; cooldown is shown by the HUD
cooldown sprite when it's equipped.

## Chat on unlock

Before: `§6[ArcaneMod] §aCongratulations! You have unlocked a new codex entry: §dMana Altar§a!`

After: nothing in chat. The entry gets a small "new" ribbon in the book; Patchouli's
own toast if it's enabled.
