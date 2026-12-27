# Economy, content and naming terms

Ranked by effect on the result.

### Vanilla-plus `minecraft`
**TR:** vanilla+, vanilla ruhuna uygun
- **Meaning:** Content that could be added to the base game without changing its style. Quark states its goal this way.
- **What it changes:** One phrase pulls size, naming, visuals and numbers toward vanilla together.
- **Prompt line:** "Vanilla-plus: would Mojang ship this? No new HUD, no mana, no stat text. One new block, one new behaviour, made from materials the player already has."
- **In Minecraft:** Extends vanilla mechanics (bone meal, dispensers, note blocks, cauldrons) before adding new machines.
- **Overuse:** Wrong for total-conversion, anime or tech mods. Mixed in there it makes the exciting parts timid.

### Emergent gameplay `general`
**TR:** kendiliğinden doğan oynanış, sistemlerin etkileşimi
- **Meaning:** Simple rules combine into situations nobody scripted.
- **What it changes:** Features plug into vanilla systems instead of living in a private bubble that only reacts to the mod's own items.
- **Prompt line:** "The frost bomb must interact with 5 vanilla systems: freezes water, puts out fire, skips mobs in the freeze-immune tag, can be shot from a dispenser, triggers sculk sensors."
- **In Minecraft:** Use tags, vanilla damage types, game events, dispenser behaviour, block updates. If your fire is not in `minecraft:is_fire`, fire resistance does nothing.
- **Overuse:** Unlimited combinations bring duplication bugs. Test the obvious abuse.

### Signature feature through design pillars `general`
**TR:** tasarım sütunları, modun omurgası
- **Meaning:** Three to five things the mod is about. Ideas that serve none are cut.
- **What it changes:** The mod gets an identity. Without pillars an agent answers "more content" with the average of every mod.
- **Prompt line:** "Pillars: 1) cold is a resource, 2) you prepare before a storm, 3) no menus. Check each planned feature against them and drop what fits none."
- **In Minecraft:** Create describes itself as leaving design choices to the player and not being played inside UIs. That one sentence explains most of its features.
- **Overuse:** Ten pillars are no pillars.

### Feature creep `general`
**TR:** özellik şişmesi, kapsam kayması
- **Meaning:** Features keep being added past what the thing is for.
- **What it changes:** Keeps a first release from having ten half-working systems, which mod reviewers list among the signs of vibe coding.
- **Prompt line:** "No feature creep. Do only what I listed. Put other ideas in IDEAS.md as one line each and do not build them."
- **In Minecraft:** Warning signs: skill tree, quests, currency, bosses and a new dimension in version 0.1.
- **Overuse:** Do not use it to refuse the missing half of a feature (sound, loot table, translation).

### Vertical slice `general`
**TR:** dikey dilim, uçtan uca bitmiş küçük parça
- **Meaning:** One small feature finished through every layer to near-final quality.
- **What it changes:** One staff with texture, animation, sound, recipe, balance and test, instead of twelve staves with placeholders.
- **Prompt line:** "Build a vertical slice: only the Frost Staff. Final texture, 1 sound, recipe, advancement, loot location, config value, English and Turkish lang keys, 1 game test. Stop there and show me."
- **In Minecraft:** The slice also proves the pipeline: datagen, networking, dedicated server.
- **Overuse:** Not for a quick test of whether an idea is fun. That is a prototype and may be ugly.

### Sink and faucet `general`
**TR:** kaynak girişi ve kaynak gideri, musluk ve gider
- **Meaning:** Faucets create a resource, sinks remove it.
- **What it changes:** A custom currency or essence stays worth something. AI economies usually have only faucets.
- **Prompt line:** "List every faucet and sink for essence with amounts per hour. After 10 hours a normal player should hold less than 2 hours of income. Add a repeatable sink players want, such as recharging or cosmetics."
- **In Minecraft:** Vanilla sinks: tool durability, enchanting levels, fuel, food, rockets, trading.
- **Overuse:** Taxes and upkeep in single player feel like punishment. Prefer sinks that buy something.

### Renewable resource `minecraft`
**TR:** yenilenebilir kaynak
- **Meaning:** Can be obtained forever in Survival without glitches or commands.
- **What it changes:** Makes the agent decide what happens on a five-year server or in a skyblock world.
- **Prompt line:** "Mark each new material renewable or finite. Building blocks and anything used up must be renewable. Only trophies may be finite."
- **In Minecraft:** Mob drops, crops, trading, bartering, archaeology and structure loot differ. Loot from generated chests runs out in explored land.
- **Overuse:** Making everything renewable by a farm removes the reason to explore.

### Loot pool, weight, rolls `minecraft`
**TR:** ganimet havuzu, ağırlık, çekiliş sayısı
- **Meaning:** A loot table has pools. Each roll of a pool draws one entry, and chance is weight divided by the pool's total.
- **What it changes:** Exact, readable drop rates in JSON instead of `if (random.nextFloat() < 0.05f)` in Java.
- **Prompt line:** "Make a loot table: pool 1 rolls 2 to 4 common items. Pool 2 rolls once, core weight 1 against empty weight 19 (5%). Show the chance per chest."
- **In Minecraft:** `data/<ns>/loot_table/` in 1.21+, `loot_tables/` in 1.20.1. Fields `rolls`, `bonus_rolls`, `weight`, `quality`.
- **Overuse:** Do not weight an item players need to progress. Give it a guaranteed pool.

### Bad luck protection (pity) `general`
**TR:** şanssızlık koruması, garantili düşme
- **Meaning:** Something that limits very long dry streaks.
- **What it changes:** Turns "2% boss drop" into something with a known worst case.
- **Prompt line:** "The core drops at 10%. After each miss add 5%, reset on a drop. Or give 1 fragment per kill and let 6 fragments craft a core. Prefer fragments: no hidden state."
- **In Minecraft:** Fragments need only a recipe. A counter needs a data attachment and must survive death.
- **Overuse:** Not for optional cosmetics.

### Multi-purpose item `minecraft`
**TR:** çok amaçlı eşya
- **Meaning:** Mojang's design booklet asks for items with broad use, because inventories are already full.
- **What it changes:** Removes the chains of single-use parts (raw, dust, plate, rod, gear) that fill AI tech mods.
- **Prompt line:** "Every new item needs at least 2 uses outside its own recipe chain. Merge or remove those that have 1. Maximum 8 new items in total."
- **In Minecraft:** Copper, amethyst and honeycomb are good examples: tool, block and utility.
- **Overuse:** Do not invent a fake second use. Merging is usually better.

### Depth versus complexity `general`
**TR:** derinlik ve karmaşıklık farkı
- **Meaning:** Complexity is what the player must learn and track. Depth is how interesting the decisions are afterwards.
- **What it changes:** Cuts bars, currencies and sub-menus that add rules without decisions.
- **Prompt line:** "Spend complexity like a budget: 1 new resource, 1 new screen at most. For each rule, name the decision it creates. Remove rules that create none."
- **In Minecraft:** Redstone has few parts and huge depth.
- **Overuse:** Tech-mod players may want the complexity. Ask which players the mod is for.

### Onboarding `general`
**TR:** oyuncuyu alıştırma, ilk dakikalar
- **Meaning:** How a new player learns the mod in the first minutes.
- **What it changes:** Teaching by doing, one thing at a time, instead of a wall of chat text or a 40-page book on first join.
- **Prompt line:** "First 10 minutes: the player meets 1 mechanic. No book on spawn, no welcome message. The first craftable item explains itself in use. Any on-screen hint is 8 words or fewer and shows only if they are stuck."
- **In Minecraft:** Advancement tree, recipe unlocks, an item in a common structure. Screens and books: `minecraft-terms-gui-hud`.
- **Overuse:** Vanilla-like items need no lesson.

### Discoverability `general`
**TR:** keşfedilebilirlik
- **Meaning:** The player can find out that a feature exists and how to reach it.
- **What it changes:** No more hidden shift-right-click combinations nobody will find.
- **Prompt line:** "For each feature say how a player without a wiki finds it: recipe book, advancement, tooltip, structure or villager trade. A feature with no answer needs one."
- **In Minecraft:** Recipe advancements (datagen makes them), creative tab order, item tags that make recipe viewers group items.
- **Overuse:** Secrets are good when nothing needed for progress depends on them.

### Advancement `minecraft`
**TR:** ilerleme (advancement)
- **Meaning:** The vanilla goal tree, driven by criteria and triggers in JSON.
- **What it changes:** Guidance and tracking without a custom quest UI.
- **Prompt line:** "One advancement tab, 8 to 12 entries, one per gate. Titles of 2 to 4 plain words. Announce to chat only for the 2 hardest. Use `inventory_changed` triggers where possible."
- **In Minecraft:** `data/<ns>/advancement/` in 1.21+, `advancements/` in 1.20.1. Fields `parent`, `display`, `criteria`, `requirements`, `rewards`, `hidden`. Wording: `minecraft-content-voice`.
- **Overuse:** One per item is noise.

### Recipe viewer support `minecraft`
**TR:** JEI/EMI/REI desteği
- **Meaning:** Custom recipes appear in JEI, EMI or REI.
- **What it changes:** The first thing many modded players check. A machine without it looks unfinished.
- **Prompt line:** "Register the altar as a real recipe type with a serializer, then add a JEI category showing inputs, output and time. Keep it in a `compat.jei` package that only JEI loads."
- **In Minecraft:** A custom `RecipeType` and `RecipeSerializer`, not a hard-coded map in the block. In JEI a class marked `@JeiPlugin` implementing `IModPlugin`.
- **Overuse:** Plain crafting and smelting recipes show up without any work.

### Grind `general`
**TR:** grind, tekrar eden angarya
- **Meaning:** Repeating a task for reward after it stopped being interesting.
- **What it changes:** Costs are judged in minutes of play, not in item counts.
- **Prompt line:** "Convert each recipe to minutes of normal play. Nothing over 30 minutes unless it can be automated or combined with something else the player does."
- **In Minecraft:** Let hoppers, dispensers and farms help. Vanilla players expect to automate.
- **Overuse:** Some effort gives the reward its value. Zero cost is as dull.

### Degenerate strategy (exploit) `general`
**TR:** oyunu bozan taktik, açık
- **Meaning:** Players find the most efficient way, even if it ruins their own fun. "Water finds a crack."
- **What it changes:** Asks for abuse cases before release.
- **Prompt line:** "Act as a player who wants to break this. Find 5 abuses: AFK farm, dispenser or hopper input, item duplication on chunk unload, trading loop, two players at once. Fix those that skip a gate and leave the harmless ones."
- **In Minecraft:** Also check recipes that uncraft into more than they cost, and Fortune or Looting on custom drops.
- **Overuse:** Clever farms are part of Minecraft. Do not patch out every trick.

### In-world feedback (diegetic) `general`
**TR:** oyun dünyası içinden geri bildirim
- State is shown by the object, not by text or bars. Full entry: `../minecraft-terms-gui-hud/references/hud.md` (Diegetic UI). On the code side that means block states, light level and comparator output: `Show the altar's 4 charge levels as 4 block states, light 0, 4, 8, 12, comparator 0 to 15. No chat.`

### Naming convention `general`
**TR:** isimlendirme kuralı
- **Meaning:** One pattern for all names, for players and in code.
- **What it changes:** "Frost Staff", `frost_staff`, `FrostStaffItem`, `FROST_STAFF` match, instead of `IceWandOfDoom2`.
- **Prompt line:** "Display names: material + object, 1 to 3 plain words. Ids: snake_case, same words. Classes end in their type (Item, Block, BlockEntity, Menu, Screen). List all names in a table first."
- **In Minecraft:** Ids are saved in worlds. Changing one after release deletes the item from saves unless you add a migration. NeoForge docs recommend the type suffix; entities go without. Player-facing wording: `minecraft-content-voice`.
- **Overuse:** Unique bosses and places may have proper names.
