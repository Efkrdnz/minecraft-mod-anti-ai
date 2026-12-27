# Encounter and spawning terms

Words for groups, difficulty and where mobs come from.
Structures and biomes themselves: `minecraft-terms-worldgen-building`. Loot, XP and progression balance: `minecraft-terms-systems-code`.

## Enemy role (TR: düşman rolü) `general`
- **Meaning:** The job in a fight. Mike Stout's four extremes: swarmer (weak, close), near (tough, close, low damage), far (fragile, ranged, hurts), heavy (tough, ranged, hurts).
- **What it changes:** Mobs differ by what they make you do. Replaces a set of mobs that differ by health.
- **Prompt line:** "Assign one role to each of the 4 mobs: swarmer, near, far, heavy. One sentence each: what does the player do differently when this one is in the room?"
- **In Minecraft:** Spiders and silverfish swarm, piglin brute stands near, skeleton is far, ravager is heavy.
- **Overuse:** Animals and oddities need no combat role.

## Encounter mix (TR: düşman karışımı) `general`
- **Meaning:** Which roles appear together, and on what terrain. Two roles that cover each other's weakness are stronger than more of one.
- **What it changes:** Small fights become interesting. Replaces "spawn 8 zombies".
- **Prompt line:** "Encounter mix for the hall: 2 near in front, 2 far on the ledge, a way up to the ledge on both sides. Never more than 3 mob types in one fight."
- **In Minecraft:** Place spawners or structure mobs per position, not one mixed spawner in the middle. A 2015 survey of melee games found three types per fight to be normal, four the maximum.
- **Overuse:** Several far units in the open are just arrows from the dark.

## Difficulty curve (TR: zorluk eğrisi) `general`
- **Meaning:** How the challenge rises over time, with rests.
- **What it changes:** Puts the mob at a point in the game. Replaces one mob balanced for nobody.
- **Prompt line:** "This mob is for players in full iron with a shield, before the Nether. In that gear one mob takes 4 to 6 hits to kill and takes 5 hits to kill the player. Introduce it alone, then in pairs, then mixed."
- **In Minecraft:** Gear steps: leather, iron, diamond, netherite, elytra. Vanilla also has world difficulty and regional difficulty (`DifficultyInstance` in `finalizeSpawn`).
- **Overuse:** Scaling mobs to the player's level removes the feeling of getting stronger.

## Pacing (TR: tempo, gerilim ritmi) `general`
- **Meaning:** Build up, peak, rest, repeat. Left 4 Dead rests the team 30 to 45 seconds after a peak.
- **What it changes:** Dungeons breathe. Replaces a mob every 6 blocks.
- **Prompt line:** "Pacing for the dungeon: quiet entrance, small fight, 30 second quiet room with a chest, trap corridor, big fight, silence, boss door. Mark the rests on the plan."
- **In Minecraft:** Trial chambers do it with corridors between chambers and a 30 minute spawner cooldown.
- **Overuse:** Do not run a hidden director in the open world; players feel followed.

## Player scaling (TR: oyuncu sayısına göre ayarlama) `general`
- **Meaning:** Adjusting the encounter to how many players are there.
- **What it changes:** Works alone and with four friends. Replaces health x players.
- **Prompt line:** "Per extra player: +2 total mobs, +1 at the same time, boss health +35%, boss attacks may pick a second target. Damage per hit never scales. Count players once, at the start."
- **In Minecraft:** The trial spawner is the vanilla model: default 6 mobs in total +2 per extra player, 2 at once +1 per extra player, and it does not scale back down.
- **Overuse:** Rescaling health during the fight makes the bar jump.

## Opt-in danger (TR: oyuncunun kendi seçtiği tehlike) `general`
- **Meaning:** The player decides to start the hard fight, knowing it.
- **What it changes:** Bosses stop ruining bases. Mojang describes placing harder challenges late and making them opt-in.
- **Prompt line:** "Opt-in: the boss is summoned only by placing the item on the altar. The altar shows what will happen (carved figure of the boss). It never spawns naturally."
- **In Minecraft:** Wither, trial spawners, ominous events and sculk shriekers all work this way.
- **Overuse:** Common night mobs should not ask for permission.

## Spawn weight and group size (TR: spawn ağırlığı, grup boyutu) `minecraft`
- **Meaning:** The chance to be picked against the other mobs of that biome and category, and how many come together.
- **What it changes:** The mob is as common as its idea. Replaces weight 100, group 4 in every biome.
- **Prompt line:** "Weight 8, group 1 to 2, only in #mymod:has_bog_lurker (a biome tag). Show the vanilla list for swamp monsters next to it and the resulting percentage."
- **In Minecraft:** `forge:add_spawns` / `neoforge:add_spawns` biome modifiers with `type`, `weight`, `minCount`, `maxCount`; Fabric `BiomeModifications.addSpawn`. In the vanilla swamp the common monsters have weight 100 each and all monsters add up to 516, so 8 is about 1.5% of monster picks.
- **Overuse:** A spawn config for every mob is polite; twenty numbers per mob is not.

## Spawn cost (TR: spawn maliyeti) `minecraft`
- **Meaning:** A budget that spreads a mob out: each one has a charge, and new ones need room in the energy budget.
- **What it changes:** Rare means spaced out, not "none, then five". Vanilla uses it in soul sand valley and the warped forest.
- **Prompt line:** "Use spawn cost so two of them are rarely near each other. Start from the vanilla soul sand valley values and tell me the spacing you measured in game."
- **In Minecraft:** `spawn_costs` in the biome JSON, or `neoforge:add_spawn_costs` with `energy_budget` and `charge`. Forge 1.20.1 has no such biome modifier; write a small one in code or a biome JSON override.
- **Overuse:** Unneeded for mobs with low weight in a crowded biome.

## Mob cap and category (TR: mob limiti, kategori) `minecraft`
- **Meaning:** Each category has a limit on natural spawns: monsters 70, creatures 10, ambient 15.
- **What it changes:** Your fish do not stop zombies, your birds do not stop cows.
- **Prompt line:** "Category AMBIENT for the fireflies, not CREATURE, so they do not use the animal cap. Tell me the category and its cap for every mob you add."
- **In Minecraft:** `MobCategory` / `SpawnGroup` in `EntityType.Builder.of`. Persistent mobs do not count toward the cap.
- **Overuse:** Do not create your own category to get around the cap without thinking of server load.

## Spawn placement (TR: spawn koşulu, nerede doğabileceği) `minecraft`
- **Meaning:** The rule for the exact spot: on ground, in water, light level, block below.
- **What it changes:** No spawns inside blocks or in lit bases. Without a registered rule a mob may spawn in mid-air.
- **Prompt line:** "Spawn placement: on ground, on moss or mud only, below y 60, darkness as for vanilla monsters. Reuse the vanilla check instead of writing a light number."
- **In Minecraft:** `SpawnPlacementRegisterEvent` with `SpawnPlacements.Type` (Forge 1.20.1), `RegisterSpawnPlacementsEvent` with `SpawnPlacementTypes` (NeoForge 1.21.1), `SpawnRestriction` (Fabric Yarn). `Monster.checkMonsterSpawnRules` covers darkness; hostile mobs need block light 0 since 1.18, so "light 7 or less" is an outdated number AI still writes.
- **Overuse:** Six conditions at once and nobody ever sees the mob. Test with a spawn counter.

## Despawn and persistence (TR: kaybolma ve kalıcılık) `minecraft`
- **Meaning:** Hostile mobs vanish away from players. Persistent ones stay.
- **What it changes:** Bosses, guards and pets are still there tomorrow, and random monsters do not pile up.
- **Prompt line:** "Structure guards: persistent. Wild ones: normal despawn. A named, tamed or item-carrying mob never despawns. State the choice for each mob."
- **In Minecraft:** Beyond 128 blocks most go at once; beyond 32 they go at random after a while. `setPersistenceRequired()`, `requiresCustomPersistence()`, `removeWhenFarAway(double)`.
- **Overuse:** Persistence on natural spawns fills the world and the save file.
