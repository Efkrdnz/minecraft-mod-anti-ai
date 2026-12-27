# Balance and progression terms

Numbers to compare against are in `vanilla-baselines.md`. Ranked: the first eight change output the most.

### Vanilla baseline `minecraft`
**TR:** vanilla'ya göre denge, vanilla referansı
- **Meaning:** Use a vanilla item, mob or recipe as the measuring stick for every new number.
- **What it changes:** Replaces round invented numbers ("damage 25, durability 5000") with numbers that sit next to vanilla ones and can be argued about.
- **Prompt line:** "Before you write any stat, make a table: my item, the closest vanilla item, damage, attack speed, DPS, durability, cost. Explain every value more than 15% above vanilla."
- **In Minecraft:** Sword DPS runs 6.4 (wood) to 12.8 (netherite). Set stats through attribute modifiers so the vanilla tooltip shows them.
- **Overuse:** An anime-power or endgame mod may leave vanilla on purpose. Then say which tier is the new ceiling and balance against that.

### Sidegrade `general`
**TR:** yatay geliştirme, "daha iyi değil, farklı" eşya
- **Meaning:** An option that gives something and takes something, so it is different and not simply better.
- **What it changes:** Stops the AI habit of a six-tier ladder where each item is the last one with bigger numbers. Players keep two items for two situations.
- **Prompt line:** "Make the frost axe a sidegrade to the diamond axe: same tier and cost, 2 less damage, and hits slow the target for 40 ticks. It must lose to the diamond axe in a plain damage race."
- **In Minecraft:** Lower one attribute modifier (`attack_speed`, `movement_speed`) and add the new behaviour in the hit callback.
- **Overuse:** If the drawback never matters in play it is a hidden upgrade. If every item is a sidegrade nothing feels like progress.

### Progression gate (hard gate, soft gate) `general`
**TR:** ilerleme kapısı; sert kapı / yumuşak kapı
- **Meaning:** The thing a player must reach before the next content opens. A hard gate blocks completely. A soft gate only makes it difficult.
- **What it changes:** Replaces "the best item costs 8 diamonds" with a place in the game's order, so the content cannot all be crafted in the first hour.
- **Prompt line:** "Gate the mod in three steps: iron age (overworld materials), Nether (needs blaze powder), after the dragon (needs dragon's breath). Say for each item which gate it sits behind and why."
- **In Minecraft:** Mining level tags, a recipe ingredient found only in one dimension, a structure's loot table, a boss drop. An ingredient is a better gate than a level check in code, because recipe viewers show it.
- **Overuse:** More than one new hard gate per vanilla stage turns into a chore list. Never hide a gate the player cannot find out about.

### Dominant strategy `general`
**TR:** baskın strateji, her durumda en iyi seçenek
- **Meaning:** One option that beats the others in every situation, which makes the other options pointless.
- **What it changes:** Makes the agent look for the spell or item that kills the choice, instead of tuning each one alone.
- **Prompt line:** "List my 5 abilities with damage per second, range, cost and cooldown. Name any that wins in every column and give it a real weakness. For each ability name one situation where it is the best pick."
- **In Minecraft:** Watch for ranged plus area plus no cost. Vanilla makes ranged tools pay with ammunition, draw time or durability.
- **Overuse:** Clear upgrades between tiers are fine. The test is for options meant to live side by side.

### Power curve (cost curve) `general`
**TR:** güç eğrisi, güç/maliyet eğrisi
- **Meaning:** How power grows against cost or against progress.
- **What it changes:** Values come from one line instead of being guessed one by one, so no item is strangely cheap or weak.
- **Prompt line:** "Put all 7 weapons on one power curve: x = hours or gate, y = DPS. Start at iron sword (9.6), end at 1.3x netherite (about 16.6). Show the table and mark anything off the curve on purpose."
- **In Minecraft:** The vanilla sword steps are small: 1.6 DPS per tier. Copying that slope keeps a mod close to vanilla.
- **Overuse:** Utility (flight, silk touch, teleport) does not fit on a DPS line. Judge it by gate and cost.

### Hits to kill, time to kill (TTK) `general`
**TR:** kaç vuruşta öldürür, öldürme süresi
- **Meaning:** Balance by how many hits or seconds a fight takes, not by the size of the damage number.
- **What it changes:** Shows which stat changes are real. Against 20 health with no armor, 7, 8 and 9 damage all need 3 hits.
- **Prompt line:** "Set mob health from hits to kill: 4 hits with an iron sword, 3 with diamond. It should kill an unarmored player in no fewer than 5 hits. Show the arithmetic." In seconds: common mob 2-4, elite 10-15, mini boss 60-90.
- **In Minecraft:** Full-charge melee hits. Include armor: see the hits table in `vanilla-baselines.md`.
- **Overuse:** Do not raise health to make a fight "harder". That gives a bullet sponge, an enemy that only takes longer. See `minecraft-terms-mobs-bosses`.

### Core loop `general`
**TR:** temel oynanış döngüsü, ana döngü
- **Meaning:** The actions a player repeats, where each one leads to the next and ends in progress.
- **What it changes:** Turns a pile of unrelated items into a mod with a reason to continue. AI mods often have content and no loop.
- **Prompt line:** "Write the mod's core loop in 4 verbs, for example: find ruins, collect essence, craft a rune, reach deeper ruins. Every item must serve one of these verbs. List the items that serve none."
- **In Minecraft:** The loop should pass through things players already do: mining, travelling, farming, fighting, building.
- **Overuse:** A small vanilla-plus mod can hook into the vanilla loop and needs none of its own.

### Meaningful choice (trade-off, opportunity cost) `general`
**TR:** anlamlı seçim, ödünleşim
- **Meaning:** A choice where picking one thing gives up another, and the right answer depends on the situation.
- **What it changes:** Replaces skill trees and upgrade menus where players simply take everything.
- **Prompt line:** "The staff holds 2 of 6 runes. Swapping needs an anvil visit and 1 level. No rune pair may be best against both groups and single targets."
- **In Minecraft:** Slot limits, `exclusive_set` on data-driven enchantments (1.21+), one armor slot, one offhand.
- **Overuse:** Choices the player cannot understand yet are guesses. Do not ask before they have tried the options.

### Risk versus reward `general`
**TR:** risk-ödül dengesi
- **Meaning:** Better rewards need more danger, effort or commitment.
- **What it changes:** Gives strong content a visible price other than more diamonds.
- **Prompt line:** "The blood dagger hits for 9 but costs the user 2 health per hit and cannot take them below 1 heart. Its shrine is in the open Nether, never beside a portal."
- **In Minecraft:** Location, exposure during use, health or hunger cost, durability, losing items on death.
- **Overuse:** A random chance to lose everything is not risk the player manages. It teaches them not to use the item.

### Power creep `general`
**TR:** güç enflasyonu, güç kayması
- **Meaning:** New content is slightly stronger each time until the old content is useless.
- **What it changes:** Makes updates add situations, not a higher tier. The usual AI answer to "add more swords" is power creep.
- **Prompt line:** "Add 3 swords without power creep: none may beat the current best sword's DPS. Each needs a use the current swords do not have."
- **In Minecraft:** Also check against vanilla. If your first tier beats netherite you made vanilla obsolete.
- **Overuse:** One new top tier with its own gate is normal progression, not creep.

### Diminishing returns (soft cap) `general`
**TR:** azalan verim, yumuşak sınır
- **Meaning:** Each extra point of the same bonus is worth less than the previous one.
- **What it changes:** Prevents 100% cooldown reduction, permanent invulnerability and stacked multipliers without an ugly hard limit.
- **Prompt line:** "Stack cooldown reduction as `bonus = 0.6 * n / (n + 3)`: 15% at 1 item, 30% at 3, never above 60%. Add a test for n = 0, 1, 3 and 100."
- **In Minecraft:** Vanilla caps protection enchantments at 80% in total. Prefer `ADD_VALUE` or `ADD_MULTIPLIED_BASE`; `ADD_MULTIPLIED_TOTAL` modifiers multiply each other (1.20.1 names: `ADDITION`, `MULTIPLY_BASE`, `MULTIPLY_TOTAL`).
- **Overuse:** Pointless on a bonus that can only be applied once. A plain maximum is easier to read.

### Effective health `general`
**TR:** efektif can, zırhla birlikte gerçek dayanıklılık
- **Meaning:** Health and damage reduction combined: how much raw damage it takes to kill.
- **What it changes:** Stops armor sets that look modest and are close to immortal.
- **Prompt line:** "Give the effective health of a player in my armor against hits of 7 and 12, next to full diamond. Keep it within 20% of diamond."
- **In Minecraft:** Armor counts up to 20 of the attribute's 30, and strong hits get through armor better. Toughness reduces that effect. Percentage resistance on top multiplies.
- **Overuse:** Not needed for cosmetic or utility armor.

### Orthogonal design (distinct function) `general`
**TR:** birbirinden bağımsız roller, işlevce farklı tasarım
- **Meaning:** Options differ in what they do (range, area, mobility, timing), not only in numbers.
- **What it changes:** Five elemental staves become five tools instead of one projectile in five colors.
- **Prompt line:** "Make the 4 staves orthogonal. Fill a grid of range, area, target count, movement and setup time. No two staves may share more than 2 columns. Do not give them all a projectile."
- **In Minecraft:** Use what Minecraft offers: block changes, fluids, light, redstone, items on the ground, mounts.
- **Overuse:** Past roughly 6 to 8 roles players stop remembering which is which.

### Counterplay `general`
**TR:** karşı oynanış, karşı koyma imkanı
- What the other side can do about it. Full entry: `../minecraft-terms-mobs-bosses/references/combat-readability.md`. For PvP and player abilities, name one answer per ability: dodge, shield, break line of sight, drink milk. If there is none, add a 12-tick wind-up.

### Feedback loop (snowballing) `general`
**TR:** pozitif/negatif geri besleme, kartopu etkisi
- **Meaning:** Positive: success makes the next success easier. Negative: it holds the leader back.
- **What it changes:** Finds the "kills give strength, strength gives kills" design before a server does.
- **Prompt line:** "Souls give +1 damage per 10 kills. Add a negative loop: souls fade 1 per minute and drop on death. The bonus stops at +4."
- **In Minecraft:** Common in level, soul and prestige systems.
- **Overuse:** Some snowball is the fun of a sandbox. Limit it, do not remove it.

### Endgame `general`
**TR:** oyun sonu içeriği
- **Meaning:** What there is to do once the main progress is finished.
- **What it changes:** Gives the last item a use. The usual mistake is an "ultimate sword" with nothing left to fight.
- **Prompt line:** "Do not add a stronger weapon after the dragon. Add a repeatable activity: a ruin that respawns every 3 in-game days, pays in decoration blocks and one sidegrade."
- **In Minecraft:** Vanilla's late rewards are mobility and building (elytra, shulker boxes, beacons) more than damage.
- **Overuse:** Small mods do not need one.

### Double or halve `general`
**TR:** ikiye katla ya da yarıya indir
- **Meaning:** When a number feels wrong, change it by a factor of two first, then refine.
- **What it changes:** Replaces endless +5% edits that nobody can feel.
- **Prompt line:** "The dash feels weak. Give me three builds behind a config value: current, distance doubled, cooldown halved. Do not change anything else."
- **In Minecraft:** Works best with a value you can reload: config, datapack or data map.
- **Overuse:** Not for a shipped, already balanced mod with players on servers.

### Softlock `general`
**TR:** oyuncunun ilerleyemez hale gelmesi, tıkanma
- **Meaning:** The game still runs but the player can no longer progress.
- **What it changes:** Catches one-time boss drops lost in lava and bound items that vanish on death.
- **Prompt line:** "Go through the progression and list every softlock: a unique item destroyed, a structure mined away, a boss killed by another player. Give each a second way to get the item."
- **In Minecraft:** Lava, the void, the 5-minute item despawn, multiplayer loot, `/kill`, a peaceful difficulty switch.
- **Overuse:** Losing gear on death is vanilla risk, not a softlock.
