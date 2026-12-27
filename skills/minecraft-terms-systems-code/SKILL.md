---
name: minecraft-terms-systems-code
description: "Vocabulary for Minecraft mod progression, balance, economy, content design, architecture and code quality. Use to plan features, tune stats or recipes, structure or clean up mod code, or when a request is vague (add cool items, make a magic mod)."
---

# Terms for mod systems and code

The right professional word carries a whole set of decisions. "Add swords" gives a ladder of
bigger numbers. "Add three sidegrades at the diamond tier" gives three different tools. This
skill holds the words for game systems and for the code under them.

## How to use it

1. **Find the loader and version.** Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1 differ in
   names and folders. Read `build.gradle` or ask.
2. **Turn the request into terms.** Pick one or two design words and one or two code words from
   the tables below. More than about six and they start to conflict.
3. **Read the entry** in the reference file. Each has a ready prompt line, the Minecraft class
   or JSON, and when the word does harm.
4. **Attach a number or a vanilla comparison** to every term. A term without a value is decoration.
5. **Show the plan as a table** before code when stats, recipes or ids are involved. Ids are
   hard to change after release.
6. **Prove it.** End with a table, a test result or a log, not with "it should work".

If the user wrote in Turkish, answer in Turkish and keep the English term in brackets the first
time. Every entry has the Turkish wording.

## The words that change the most

### Game systems

| Say | Instead of the habit | In one line |
|---|---|---|
| **vanilla baseline** | invented round numbers | compare each stat with the nearest vanilla item |
| **sidegrade** | Tier 1 to 6 with +2 damage | gives something, takes something |
| **progression gate** | "best item costs 8 diamonds" | name what must be reached first |
| **dominant strategy** | tuning items one by one | find the option that wins everywhere and break it |
| **hits to kill** | bigger damage, bigger health | 7, 8 and 9 damage all kill 20 health in 3 hits |
| **core loop** | a pile of unrelated items | 4 verbs that lead into each other |
| **vertical slice** | 12 half-done features | 1 feature finished in every layer |
| **emergent gameplay** | a private bubble | must react with at least 3 vanilla systems |
| **vanilla-plus** | mana bar, menus, stat text | would Mojang ship it like this? |
| **sink and faucet** | endless currency | list where it comes from and where it goes |

### Code

| Say | Instead of the habit | In one line |
|---|---|---|
| **server-authoritative** | client decides damage | client sends intent, server checks and acts |
| **physical / logical side** | crash on a dedicated server | no `net.minecraft.client` outside `client` |
| **data-driven** | one class per spell | JSON with a codec and value ranges |
| **common tags** | hard-coded item lists | `#c:ingots/copper` (Forge 1.20.1: `forge:`) |
| **data attachment** | `static Map<Player, Integer>` | state on the player, saved, copied on death |
| **data component** | `getOrCreateTag()` in 1.21 | typed, immutable record on the stack |
| **event before mixin** | `@Overwrite`, `@Redirect` | then `@WrapOperation`, smallest injection |
| **tick budget** | scanning blocks every tick | 50 ms shared by everything; cache and stagger |
| **YAGNI** | `AbstractAbilityManagerFactory` | no interface with one implementation |
| **definition of done** | "compiled, done" | server, 2 players, relog, death, both languages |

## Making a vague request precise

Ask these silently and fill the gaps. Ask the user only what changes the mod's goal.

| The user says | It may lack | Add |
|---|---|---|
| "cool", "strong", "OP" | a comparison | vanilla baseline, hits to kill, gate |
| "more items", "more content" | a reason to exist | core loop, multi-purpose item, no feature creep |
| "different" | a kind of difference | orthogonal design, sidegrade |
| "rare" | a chance and a worst case | loot weight, bad luck protection |
| "easy to understand" | a teaching path | onboarding, discoverability, advancement |
| "clean", "professional" | named problems | god class, duplicate code, magic number, dead code |
| "optimize", "it lags" | a measurement | spark profile, tick budget, cache, staggering |
| "configurable" | who owns the value | CLIENT or SERVER config, datapack, game rule |
| "works with other mods" | which and how | common tags, soft dependency, recipe viewer support |

Template:

> [Loader and version]. [Feature] as a [design term] with [number or vanilla comparison].
> [Code term] with [the concrete mechanism]. Do not [the habit it replaces].
> Show [table, test or log] when done.

Example. The user says "add a frost staff" (a full bow draw is 6 damage in about 1 second):

> NeoForge 1.21.1. Frost Staff as a **sidegrade** to the bow: DPS at most 80% of a fully drawn
> bow, slows for 40 ticks, durability cost 1. **Gate**: needs blaze powder. It must be
> **emergent**: freezes water, puts out fire. **Server-authoritative**, values **data-driven**
> through a codec. No mana bar, no manager class. Show a stats table first, then game tests for
> slow, water and fire.

More pairs, including a Turkish one: [references/prompts.md](references/prompts.md)

## Where to look

| Need | Read |
|---|---|
| Stats, tiers, power, risk, PvP, progression | [references/design-balance.md](references/design-balance.md) |
| Economy, loot, content scope, teaching, naming | [references/design-content.md](references/design-content.md) |
| Sides, networking, data storage, registries, mixins, configs, compat | [references/code-architecture.md](references/code-architecture.md) |
| Structure, performance, testing, versioning, MCreator | [references/code-quality.md](references/code-quality.md) |
| Vanilla damage, durability, armor and hits-to-kill tables | [references/vanilla-baselines.md](references/vanilla-baselines.md) |
| Prompt rewrites | [references/prompts.md](references/prompts.md) |
| Sources and unconfirmed points | [references/sources.md](references/sources.md) |

## Version traps

The words are the same, the names are not. The most frequent mix-ups:

| Topic | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 |
|---|---|---|---|
| Data folders | `recipes`, `loot_tables`, `advancements`, `tags/items` | `recipe`, `loot_table`, `advancement`, `tags/item` | same as NeoForge |
| Common tags | `forge:` | `c:` | `c:` |
| Item data | NBT | data components | data components |
| Entity data | capability | data attachment | Fabric data attachment |
| Packets | `SimpleChannel` | payload, `playToServer` | payload, `playC2S` |
| New id | `new ResourceLocation(ns, path)` | `ResourceLocation.fromNamespaceAndPath` | the same, Yarn: `Identifier.of` |

Names marked "verify" in the references were not confirmed from a source. Check them in the
project's own sources before you use them.

## Limits

- Terms sharpen a decision. They do not replace playing the result.
- Vanilla-plus and power fantasy pull in opposite directions. Ask which one the mod wants, once.
- Architecture words can cause overbuilding. For a mod with a few items, YAGNI wins over
  data-driven, multiloader and API modules.
- Do not put these terms in player-facing text. Tooltips never say "sidegrade".

## See also

- `minecraft-content-voice`: names, tooltips, lang files. `minecraft-ai-tells-audit`: final check.
- `minecraft-anti-ai-style`: the house style and routing.
- `minecraft-terms-combat-feel` (timing, hit feedback), `minecraft-terms-mobs-bosses` (fights, AI
  behaviour), `minecraft-terms-gui-hud` (screens, UX), `minecraft-terms-worldgen-building`
  (structures, loot places).
