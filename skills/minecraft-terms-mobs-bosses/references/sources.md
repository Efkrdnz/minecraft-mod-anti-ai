# Sources

Read on 2026-12-27. Everything in this skill is written in our own words.
Tick and block values without a source are our starting points, chosen to agree with
`minecraft-entity-design` and `minecraft-game-feel`. Tune them in game.

## Design terms

| Topic | Source |
|---|---|
| Telegraph, fairness, enemies as questions | Mike Stout, "Enemy Attacks and Telegraphing": https://gamedeveloper.com/design/enemy-attacks-and-telegraphing |
| Boss as test and story, eight beats | Mike Stout, "Boss Battle Design and Structure": https://www.gamedeveloper.com/design/boss-battle-design-and-structure |
| Clean and muddy reads, 1 to 1.5 s reaction, vulnerability window | Mike Birkhead, "Boss Design: Tips from a Combat Designer": https://gamedeveloper.com/design/opinion-boss-design---tips-from-a-combat-designer |
| Tells, attack pacing, slot system, near and far groups, off-screen attacks | Bart Vossen, "Enemy design and enemy AI for melee combat systems": https://gamedeveloper.com/design/enemy-design-and-enemy-ai-for-melee-combat-systems |
| Arena, at most 3 to 4 enemy types | Bart Vossen, "Level design for melee combat systems": https://gamedeveloper.com/design/level-design-for-melee-combat-systems |
| Attack anatomy, 340 ms, 2 to 4 active frames, window of opportunity | Jerry Zhang, "Anatomy of an Enemy Attack in Dark Souls 3": https://www.gamedeveloper.com/game-platforms/anatomy-of-an-enemy-attack-in-dark-souls-3 |
| Delayed attacks in Elden Ring | https://automaton-media.com/en/news/20220316-10577/ |
| Input reading | https://pcgamer.com/elden-ring-dataminer-explains-why-enemies-smack-you-when-you-reach-for-a-potion |
| Attack tokens | "Cyber Demons: The AI of DOOM (2016)": https://www.gamedeveloper.com/design/cyber-demons-the-ai-of-doom-2016- |
| Battle circle | https://code.tutsplus.com/battle-circle-ai-let-your-player-feel-like-theyre-fighting-lots-of-enemies--gamedev-13535t |
| Perceived intelligence, limited knowledge, stimuli | Butcher and Griesemer, "The Illusion of Intelligence" (Halo, GDC 2002): https://www.jmeiners.com/shamans/papers/ai/the_illusion_of_intelligence.pdf |
| Enemy function instead of higher stats | Harvey Smith, "Designing Enemies With Distinct Functions": https://www.gamedeveloper.com/design/designing-enemies-with-distinct-functions |
| Four enemy roles, setups | Mike Stout, "Trinity, Part 5: Setups": https://gamedeveloper.com/design/trinity-part-5---setups |
| Enemies that cover each other, behaviour by distance | Kevin Wong, "Enemy design in Death of a Wish": https://www.gamedeveloper.com/design/enemy-design-in-death-of-a-wish |
| Controlling space | Celia Wagar, "Controlling Space with Boss Design": https://critpoints.net/2017/05/25/controlling-space-with-boss-design/ |
| Negative space | Marvin Gregor, "Negative space in combat design": https://uxdesign.cc/negative-space-in-combat-design-ec2f94898844 |
| Distinct bosses, no one-hit kills, escalation | "Boss battle design in Death's Gambit": https://www.gamedeveloper.com/design/die-die-die-boss-battle-design-in-i-death-s-gambit-i- |
| Hard and soft enrage | https://warcraft.wiki.gg/wiki/Enrage_(boss) |
| Leash, evade, reset | https://warcraft.wiki.gg/wiki/leash |
| Adds, aggro, bullet sponge, cheese | https://en.wikipedia.org/wiki/Glossary_of_video_game_terms |
| Intermission, phase | https://raids-com.pages.dev/raiding-terminology-glossary/ |
| Pacing: build up, peak, relax 30 to 45 s | Michael Booth, "The AI Systems of Left 4 Dead": https://cdn.fastly.steamstatic.com/apps/valve/2009/ai_systems_of_l4d_mike_booth.pdf |
| Read hierarchy | Valve, "Stylization with a Purpose" (TF2, GDC 2008): https://cdn.fastly.steamstatic.com/apps/valve/2008/GDC2008_StylizationWithAPurpose_TF2.pdf |
| Shape language | https://rocketbrush.com/blog/shape-language-in-game-character-design-how-to-make-characters-readable-and-consistent |
| Function, habitat and silhouette in creatures | https://www.creativebloq.com/art/digital-art/pro-artists-reveal-how-they-design-imaginary-creatures-that-feel-believable |

## Minecraft design and mods

| Topic | Source |
|---|---|
| "The player caused it or had a chance to prevent it", opt-in challenges | Mojang developers in https://www.gamesradar.com/games/open-world/minecraft-devs-want-to-avoid-treating-players-in-a-way-that-feels-unfair-so-mojangs-guiding-principle-is-that-bad-things-happen-but-theyre-technically-the-players-fault |
| Warden: not a boss, sound driven, player's choice | https://minecraft.net/article/meet-warden |
| Hook, telegraphed and avoidable attacks, no one-hit kills, simplicity | Mowzie's Mobs page: https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs |
| Mobs with a purpose, provoked rather than hostile | Alex's Mobs page: https://www.curseforge.com/minecraft/mc-mods/alexs-mobs |
| Players on reskinned "bosses" | https://www.planetminecraft.com/forums/minecraft/datapacks/rant-please-stop-making-bosses-in-datapacks-and-mods-if-they-re-not-actual-bosses-620582/ |

## Minecraft facts

| Fact | Source |
|---|---|
| Sensors every 20 ticks, detection modifiers, activities, malus -1 blocks | https://minecraft.wiki/w/Mob_AI |
| Warden anger, sonic boom 1.7 s, stats | https://minecraft.wiki/w/Warden |
| Ravager stun 2 s on shield block, size | https://minecraft.wiki/w/Ravager |
| Wither 220 tick charge, half-health rule, size | https://minecraft.wiki/w/Wither |
| Dragon parts, crystals, 200 tick death | https://minecraft.wiki/w/Ender_Dragon |
| Breeze, creeper, polar bear, wolf, iron golem, creaking, guardian | https://minecraft.wiki/w/Breeze and the page of each mob |
| Trial spawner scaling and cooldown | https://minecraft.wiki/w/Trial_Spawner |
| Mob caps, group spawning | https://minecraft.wiki/w/Mob_spawning |
| Despawn at 128 and 32 blocks | https://minecraft-archive.fandom.com/wiki/Despawn |
| Swamp monster weights (creeper, spider, slime 100, total 516) | https://minecraft.wiki/w/Swamp |
| Boss bar styles | https://minecraft.wiki/w/Bossbar and https://mappings.dev/1.21.1/net/minecraft/world/BossEvent$BossBarOverlay.html |
| Goals tick every other tick | Yarn javadoc: https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/entity/ai/goal/Goal.html |

## API names

| Checked | Source |
|---|---|
| `Mob`: `restrictTo`, `isWithinRestriction`, `setPathfindingMalus`, `getSensing`, `setPersistenceRequired`, `requiresCustomPersistence`, `removeWhenFarAway`, `setAggressive` in 1.20.1 and 1.21.1 | https://mappings.dev/1.20.1/net/minecraft/world/entity/Mob.html, https://mappings.dev/1.21.1/net/minecraft/world/entity/Mob.html |
| `BlockPathTypes` (1.20.1), `PathType` (1.21.1) | mappings.dev, package `net.minecraft.world.level.pathfinder` |
| `MeleeAttackGoal.checkAndPerformAttack(LivingEntity, double)` in 1.20.1, `(LivingEntity)` in 1.21.1; `getAttackReachSqr` only in 1.20.1 | mappings.dev, class `MeleeAttackGoal` |
| `HurtByTargetGoal.setAlertOthers`, `AvoidEntityGoal`, `NearestAttackableTargetGoal`, `MoveTowardsRestrictionGoal`, `GoalSelector`, `Brain`, `MemoryModuleType`, `Activity`, `NeutralMob` | mappings.dev 1.21.1 |
| `Attributes.SCALE` and `STEP_HEIGHT` in 1.21.1, not in 1.20.1 | mappings.dev, class `Attributes` |
| `Ravager`: `blockedByShield`, `stunnedTick`, `isImmobile` | https://mappings.dev/1.21.1/net/minecraft/world/entity/monster/Ravager.html |
| `PartEntity`, `isMultipartEntity`, `getParts`, part ids | https://github.com/neoforged/NeoForge/tree/1.21.1 and https://github.com/MinecraftForge/MinecraftForge/tree/1.20.1 |
| `neoforge:add_spawns`, `neoforge:add_spawn_costs` | https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier |
| Spawn placement events | https://docs.neoforged.net/docs/1.21.4/entities/livingentity (1.21.1 page not available) |
| Synced data | https://docs.neoforged.net/docs/1.21.4/entities/data |
| SmartBrainLib | https://modrinth.com/mod/smartbrainlib |

## Still to verify

- Default malus values other than -1 and 0. No reachable page lists the full table; read `PathType` or `BlockPathTypes` in your workspace.
- Fabric API has no multipart entity support that we found; library names and builds were not tested.
- Forge 1.20.1 has no spawn cost biome modifier: its `ForgeBiomeModifiers` class adds and removes only features and spawns.
- `canRide`, `actuallyHurt`, `PanicGoal`, `AreaEffectCloud`, `FlyingMoveControl`, `checkMonsterSpawnRules` and the ground, flying, water and climbing navigation classes: long-standing vanilla names, not re-checked on a page for this skill. `LeapAtTargetGoal`, `AmphibiousPathNavigation` and `SimpleWeightedRandomList` were checked for 1.21.1.
- Sword and axe recharge times and the block light 0 rule: well-known vanilla rules, not confirmed on a page here. (The 10 tick damage immunity is confirmed: NeoForge 1.21.1's patch of `LivingEntity#hurt`.)
- "Health gate" and "phase skip" are common player and designer words; we found no single defining source.
- The code hints were not compiled. No mob from the example prompts was built or fought in game.
