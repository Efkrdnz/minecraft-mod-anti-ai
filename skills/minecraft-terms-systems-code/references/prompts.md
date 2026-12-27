# Vague prompt to precise prompt

Each pair shows which words do the work. Copy the shape, change the numbers.

## 1. "Add some cool swords"
> Add 3 swords to my NeoForge 1.21.1 mod as **sidegrades** at the diamond tier. **Vanilla baseline**: diamond sword, 7 damage, 11.2 DPS. None may beat it in DPS by more than 10%. They must be **orthogonal**: one for groups, one for mobility, one for armored targets. Show a table with DPS, **hits to kill** on 20 health with no armor and with full iron, and what each one is bad at. Wait for my OK before you write code.

- *sidegrade* stops the three-step ladder. *Orthogonal* stops three recolors. *Hits to kill* shows whether the stat differences are real.

## 2. "Make a magic mod"
> Plan first, no code. Give me 3 **design pillars**, the **core loop** in 4 verbs, and a **progression gate** for each stage (iron age, Nether, after the dragon). Then plan one **vertical slice**: one spell, finished with texture, sound, recipe, advancement, both languages and a game test. **No feature creep**: other ideas go to IDEAS.md, one line each.

- *Pillars* and *core loop* give the mod an identity. *Vertical slice* gives one finished spell instead of 20 half ones.

## 3. "Add a currency and a shop"
> Add coins. List every **faucet** and **sink** with coins per hour. A normal player should hold under 2 hours of income after 10 hours. Main sink: something players want to buy again. Mark what the shop sells as **renewable** or finite. Then find 5 **degenerate strategies**, including AFK farms and buy-sell loops, and fix the ones that skip a **gate**.

- *Faucet and sink* makes the agent do the sums. *Degenerate strategy* finds the villager loop before players do.

## 4. "The boss should drop something good"
> The drop must open a new activity, not be a stronger weapon (no **power creep**). Use a **loot table** with pools and weights. Core chance 10%, with **bad luck protection** through fragments: 1 per kill, 6 craft a core. Check for **softlocks**: item lost in lava, another player gets the kill.

- *Power creep* changes what the reward is. *Bad luck protection* gives it a worst case. *Softlock* covers the ugly cases.

## 5. "Make abilities with cooldown and mana"
> **Server-authoritative**: the client sends only the slot number, the server checks everything. Mana is a **data attachment** on the player, copied on death, synced to the owner when it changes. **No static maps** with players. Abilities are **data-driven** JSON with a **codec** and value ranges. **YAGNI**: no interface with one implementation. Done means it works on a **dedicated server** with 2 players, after relog and after death.

- Without these words you usually get a client-side cooldown, a `static Map<Player, Integer>` and an abstract manager class.

## 6. "Clean up my code" (AI-written or MCreator export)
> Do not change behaviour. First list the 5 worst **god classes**, **duplicate code** blocks and **magic numbers** with file and line. Then fix one group at a time and build after each. Remove **dead code** and list it. Never rename a registered id. This is an **MCreator** workspace: leave generated files alone unless the element is **locked**.

- Named problems give a finite list. "Clean up" alone gives a rewrite.

## 7. "My server lags with the mod"
> Measure first: a **spark** profile, 60 seconds, 100 machines loaded. Name the 3 methods that use most of the **tick budget**. Then apply **caching** (recipe lookups), **staggering** (scan every 20 ticks, offset by position) and no ticker when idle. Show MSPT before and after.

- *Measure first* stops guessing. The other words are the three fixes that usually matter.

## 8. "Change how vanilla does X"
> Look for an **event before a mixin** and tell me which ones you checked. If you need one, follow **mixin discipline**: `@WrapOperation` or `@ModifyExpressionValue`, prefixed `@Unique` members, no `@Overwrite` or `@Redirect`, logic in a normal class. Tell me which popular mods touch the same method.

## 9. "Add support for other mods"
> Use **common tags** (`c:` on Fabric and NeoForge 1.21.1, `forge:` on Forge 1.20.1) in every recipe first. Then add **JEI** as a **soft dependency** in `compat/jei/`. Start the game with and without it and show both logs. No other integrations.

## 10. Turkish example: "moda yeni eşyalar ekle"
> Moda 4 yeni eşya ekle. **Vanilla-plus** olsun. Her eşya **çok amaçlı** (multi-purpose) olsun, kendi tarif zinciri dışında en az 2 kullanımı bulunsun. Her birinin hangi **ilerleme kapısının** (progression gate) arkasında olduğunu yaz. İsimler malzeme + nesne, en fazla 3 kelime. Önce tabloyu göster, onaylayınca kodla.

- Keep the English term in brackets. Agents know the English words best, and the Turkish keeps the request clear to you.

## Pattern
1. Loader and Minecraft version.
2. One or two terms for the design, one or two for the code. More than about six terms and they start to fight each other.
3. A number, or a vanilla item to compare with, for each term.
4. What must not happen (the habit the term replaces).
5. What proof you want: a table, a test, a log.
