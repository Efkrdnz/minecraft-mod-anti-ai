# AI and behaviour terms

Words that decide what the mob does, when, and whether the player can understand it.
Method names are Mojang names. Yarn (Fabric default) names follow after a slash where they differ.

## Goal selector and priority (TR: hedef seçici, goal önceliği) `minecraft`
- **Meaning:** The classic mob AI: a list of goals with a priority number. A lower number wins. Goals that claim the same control (move, look, jump, target) cannot run together.
- **What it changes:** Behaviours stop fighting each other. Replaces a big `if` chain in `tick()` that sets velocity by hand.
- **Prompt line:** "Use the goal selector, no movement code in tick(). Give me the goal table first: priority, goal, flags, starts when, stops when. Float 0, ram 1, melee 2, return home 5, stroll 7, look at player 8, look around 9."
- **In Minecraft:** `registerGoals()` / `initGoals()`, `goalSelector.addGoal(priority, goal)`, separate `targetSelector`, `Goal.Flag` / `Goal.Control`. Same system in 1.20.1 and 1.21.1.
- **Overuse:** Past roughly 10 to 12 goals with many conditions, use a brain or a small state machine inside one goal.

## Brain: memories, sensors, activities (TR: brain sistemi: hafıza, sensör, aktivite) `minecraft`
- **Meaning:** The newer AI. Sensors write memories, memories allow behaviours, activities group behaviours into modes such as idle, fight or avoid.
- **What it changes:** The mob has clear modes and can remember. Useful for villagers, piglins, wardens and multi-phase bosses.
- **Prompt line:** "Use a brain. Activities: CORE, IDLE, FIGHT, AVOID. List for each activity its required memories, its behaviours and the memories erased when it ends. Check activities in this order: AVOID, FIGHT, IDLE."
- **In Minecraft:** `Brain`, `MemoryModuleType`, `SensorType`, `Activity`, `setActiveActivityToFirstValid(List)`. Sensors run every 20 ticks by default. The SmartBrainLib library cuts the boilerplate; check its build for your exact loader and version.
- **Overuse:** For a cow or a simple zombie-like mob it is a lot of code for no visible gain. Pick goals.

## Memory with expiry (TR: süreli hafıza) `minecraft`
- **Meaning:** A stored fact that deletes itself after N ticks.
- **What it changes:** Cooldowns, grudges and "recently saw you" become one tool. Replaces six int timers that nobody saves or resets.
- **Prompt line:** "After a ram, store RAM_COOLDOWN_TICKS for 100 to 140 ticks. After losing sight of the player, keep the last known position for 100 ticks, then forget it."
- **In Minecraft:** `brain.setMemoryWithExpiry(type, value, ticks)`. Memories without a codec are not saved to disk.
- **Overuse:** Do not store what you can read directly, such as current health.

## Goal tick rate (TR: goal'lerin iki tickte bir çalışması) `minecraft`
- **Meaning:** Goals tick every other tick unless they ask for every tick.
- **What it changes:** Wind-ups get the length you wrote. Without it an AI-written "15 tick wind-up" counted inside a goal lasts about 30 ticks and misses the animation.
- **Prompt line:** "Attack timers live in the entity's server tick, not in Goal.tick(). If a goal must count ticks, override requiresUpdateEveryTick() to return true, or convert with adjustedTickDelay()."
- **In Minecraft:** `Goal.requiresUpdateEveryTick()` / `shouldRunEveryTick()`, `adjustedTickDelay` / `getTickCount`, `reducedTickDelay` / `toGoalTicks`. Present in 1.20.1 and 1.21.1.
- **Overuse:** Do not switch every goal to every tick; strolling does not need it and big mob counts will cost server time.

## Aggro range (TR: aggro menzili, fark etme mesafesi) `general`
- **Meaning:** How close you must be before it picks a fight.
- **What it changes:** Encounters start where you planned. Replaces a hard-coded 64 block search for players.
- **Prompt line:** "Aggro range 16 blocks, 8 when the player sneaks, needs line of sight. Set it with the follow range attribute, not with a custom AABB search each tick."
- **In Minecraft:** `Attributes.FOLLOW_RANGE`. Vanilla also shortens the distance for sneaking (x0.8), invisibility and matching mob heads. Reuse that through `NearestAttackableTargetGoal` and `TargetingConditions`.
- **Overuse:** Range above about 32 to 48 makes mobs arrive from places the player never saw, and long paths cost server time.

## Leash (TR: takip sınırı, tasma mesafesi) `general`
- **Meaning:** The farthest it will follow you from home before it gives up and goes back. Not the lead item.
- **What it changes:** Guards stay at their post, bosses stay in their arena. Replaces a boss dragged to the village.
- **Prompt line:** "Leash: home is the altar position, radius 24. Outside it for 60 ticks, drop the target and walk home. A boss heals to full only when no player has been in the arena for 200 ticks."
- **In Minecraft:** `restrictTo(pos, radius)` / `setPositionTarget`, `isWithinRestriction()`, `MoveTowardsRestrictionGoal`. Save the home position to NBT. The creaking is a vanilla example: it is bound to a 32 block radius around its heart (added in 1.21.2, so not in 1.21.1). In code and prompts say "home radius" so it is not confused with leads.
- **Overuse:** A visible invisible wall. If the player can stand one block outside and shoot, add a ranged answer or make the mob retreat out of sight.

## Line of sight (TR: görüş hattı) `general`
- **Meaning:** It can only act on you if nothing solid is between you.
- **What it changes:** Hiding works. Replaces mobs that target and shoot through walls.
- **Prompt line:** "Needs line of sight to pick a target and to start any ranged attack. If sight is lost during the wind-up, finish the shot at the last seen position."
- **In Minecraft:** `getSensing().hasLineOfSight(target)` / `getVisibilityCache().canSee`, which caches the raycast. `mustSee` flag in `NearestAttackableTargetGoal`.
- **Overuse:** A mob that forgets you the instant you step behind a tree looks stupid. Pair it with the next term.

## Last known position (TR: son görülen konum) `general`
- **Meaning:** When it loses you, it goes where it last saw or heard you and searches there.
- **What it changes:** The mob seems to think, and the player can fool it. Halo's AI team built on limited knowledge for this reason.
- **Prompt line:** "On losing sight: walk to the last known position, look left and right for 40 ticks, then return to idle. Never read the player's real position while it is hidden."
- **In Minecraft:** A `BlockPos` field or a memory with expiry. The warden stores a disturbance location and investigates it.
- **Overuse:** Skip it for mindless swarms; giving up quickly suits them.

## Stimulus (TR: uyaran, algı) `general`
- **Meaning:** The event it reacts to: sound, sight, damage, light, an item.
- **What it changes:** Behaviour has a cause the player can discover. Replaces `random.nextInt(100) < 5` as the reason for everything.
- **Prompt line:** "List the stimuli and the response to each: block broken within 12 blocks = turn head, player sprinting within 8 = stand up, torch within 4 = back away. No random triggers for combat behaviour."
- **In Minecraft:** The vibration system (`VibrationSystem`, game events) for hearing, light level checks, `HURT_BY` memories. Warden anger is a good model: each stimulus adds points, it turns hostile at 80 and calms by 1 per second.
- **Overuse:** Three clear stimuli beat ten subtle ones that look like a bug.

## Neutral mob (TR: nötr mob) `minecraft`
- **Meaning:** Leaves you alone until you provoke it.
- **What it changes:** The world feels inhabited, and fights are the player's own doing. Replaces "every new mob is hostile".
- **Prompt line:** "Neutral. Provoked by hitting it or by coming within 4 blocks of its young. Shows a warning pose for 30 ticks first, stays angry 20 to 40 seconds, then calms down."
- **In Minecraft:** `NeutralMob` / `Angerable` with persistent anger time. Polar bears defend cubs this way.
- **Overuse:** If nothing in the mod is ever dangerous unprovoked, nights get dull.

## Alert others (TR: yardıma çağırma, grup aggro'su) `general`
- **Meaning:** One member's fight becomes the group's fight.
- **What it changes:** Packs act as packs, and the player thinks about who to hit first.
- **Prompt line:** "When hurt, alerts its own kind within 10 blocks that can see it. The caller howls first (20 ticks); killing it during the howl stops the alert."
- **In Minecraft:** `new HurtByTargetGoal(this).setAlertOthers()` / `RevengeGoal.setGroupRevenge()`. Pass classes to `setAlertOthers` for kinds that should ignore the call.
- **Overuse:** Chain alerts pull a whole dungeon. Limit range and do not let alerted mobs alert again.

## Attack token (TR: saldırı jetonu, saldırı sırası) `general`
- **Meaning:** Only the enemies holding a token may attack; the rest wait, circle or taunt. DOOM (2016) limits tokens per attack type.
- **What it changes:** Groups are fair and look coordinated. Replaces six mobs hitting on the same tick.
- **Prompt line:** "Attack tokens: at most 2 melee and 1 ranged attacker per player at once. A mob takes a token before its wind-up and returns it after recovery, on death, or when it loses its target. Mobs without a token circle at 4 to 6 blocks."
- **In Minecraft:** Not in vanilla. Keep a small server-side map from player UUID to holders and check it in `canUse()`. Expire tokens after about 100 ticks so an unloaded mob cannot hold one forever.
- **Overuse:** Wrong for zombies and other mindless hordes, where the crowd is the threat. Use for soldiers, knights, wolves.

## Preferred range (TR: tercih ettiği mesafe) `general`
- **Meaning:** The distance the mob tries to keep, by role.
- **What it changes:** Archers back off, brutes close in. Replaces every mob walking into your face.
- **Prompt line:** "Preferred range 8 to 12 blocks. Closer than 5: step back while facing the player. Farther than 14: approach. Strafes, changes side every 30 to 50 ticks."
- **In Minecraft:** `getMoveControl().strafe(forward, sideways)` as in the skeleton's `RangedBowAttackGoal`.
- **Overuse:** A mob that backs off faster than you walk is a chase, not a fight. Keep retreat speed under player walking speed.

## Kiting and gap closer (TR: kaçarak vurma (kite), mesafe kapatma hamlesi) `general`
- **Meaning:** Kiting is hitting while staying out of reach. A gap closer is the enemy's answer: a leap, charge or pull.
- **What it changes:** The fight has an answer to running backwards with a bow. Replaces both the free win and the lazy fix of giving the boss Speed II.
- **Prompt line:** "Anti-kite: if the target stays 8 to 16 blocks away for 60 ticks, use a leap (20 tick crouch, lands where the player stood at take-off, 30 tick recovery). Never faster than a sprinting player while walking."
- **In Minecraft:** `LeapAtTargetGoal` for small hops. For big ones set velocity once at take-off. Breeze and goat are vanilla examples of long jumps and rams.
- **Overuse:** If the gap closer has no recovery, ranged players have no way to play at all.

## Pathfinding malus (TR: yol bulma cezası) `minecraft`
- **Meaning:** A cost per block type for this mob's paths. Higher means avoid, negative means never enter, 0 means no objection.
- **What it changes:** A fire creature walks through fire, a water creature takes the river, a wary animal walks around berry bushes. Replaces teleporting out of trouble.
- **Prompt line:** "Set pathfinding malus in the constructor: WATER 0 (likes water), DANGER_FIRE -1 and DAMAGE_FIRE -1 (never near fire). Say which mob behaviour each value creates."
- **In Minecraft:** `setPathfindingMalus` / `setPathfindingPenalty` with `BlockPathTypes` in 1.20.1 and `PathType` in 1.21.1 (Yarn `PathNodeType`). Lava, fences, powder snow and closed doors default to -1.
- **Overuse:** Malus 0 on lava without fire immunity kills your own mob.

## Navigation (TR: hareket tipi, navigation) `minecraft`
- **Meaning:** The path system for its way of moving: ground, water, flying, climbing, amphibious.
- **What it changes:** Fliers fly around trees and swimmers turn in water. Replaces a flying mob that is a ground mob with no gravity.
- **Prompt line:** "Flying navigation with FlyingMoveControl, hovers 2 to 4 blocks above ground, lands to rest every 600 to 1200 ticks. Falls with weight when it dies."
- **In Minecraft:** Override `createNavigation(Level)`: `GroundPathNavigation`, `FlyingPathNavigation`, `WaterBoundPathNavigation`, `AmphibiousPathNavigation`, `WallClimberNavigation`. Mobs wider than 1 block need 2 wide paths, so plan rooms for them.
- **Overuse:** `noPhysics` on a ghost is fine; on a boss it means attacks from inside walls.

## Ambient behaviour (TR: ortam davranışı, boşta yaptıkları) `general`
- **Meaning:** Small things it does when no player matters: scratch, dig, sniff, sun itself.
- **What it changes:** The mob is interesting before the fight. This is what makes creature mods feel alive.
- **Prompt line:** "Three ambient behaviours, each 40 to 100 ticks, one every 10 to 30 seconds, only when idle and unhurt: dig at grass, shake off water, look up at the sky. Any damage or target cancels them."
- **In Minecraft:** Low-priority goals plus an animation state. Ambient sound spacing: `getAmbientSoundInterval()`.
- **Overuse:** Constant fidgeting is noise. Stillness is part of it.

## Daily schedule (TR: günlük rutin) `minecraft`
- **Meaning:** What it does depends on the time of day.
- **What it changes:** Players can plan: raid the camp while the guards sleep.
- **Prompt line:** "Schedule: work 2000 to 9000, gather at the fire 9000 to 12000, sleep until 24000. Two guards stay awake. Sleeping mobs have a third of the normal aggro range."
- **In Minecraft:** `Schedule` with `brain.setSchedule(...)`, or `level.getDayTime() % 24000` checked in goal conditions.
- **Overuse:** Pointless in the Nether, the End and closed dungeons.

## Predator and prey (TR: av-avcı ilişkisi) `general`
- **Meaning:** Mobs have relations with each other, not only with the player.
- **What it changes:** Emergent scenes and tactics (bring a cat). Replaces a world where every creature only knows the player.
- **Prompt line:** "Hunts rabbits and chickens, at most one hunt per 6000 ticks, eats what it kills. Flees from wolves within 8 blocks."
- **In Minecraft:** `NearestAttackableTargetGoal<>(this, Rabbit.class, ...)`, `AvoidEntityGoal`. Use entity type tags so other mods' animals count too.
- **Overuse:** Uncapped hunting empties farms. Never target named or tamed animals.

## Flee threshold (TR: kaçma eşiği) `general`
- **Meaning:** The health or loss at which it stops fighting and runs.
- **What it changes:** Living things seem to want to live. Grunts in Halo are remembered for this.
- **Prompt line:** "Below 25% health, or when its leader dies: 60% chance once to flee for 100 ticks, dropping its shield. Then it comes back or despawns normally."
- **In Minecraft:** A goal like `PanicGoal` with your own condition, or an AVOID activity.
- **Overuse:** Undead, constructs and bosses should not flee. Chasing every last mob is a chore.

## Weighted attack selection (TR: ağırlıklı saldırı seçimi) `general`
- **Meaning:** The next attack is picked by weights that depend on distance, phase and what it just did.
- **What it changes:** Fights vary but make sense. Replaces `switch(random.nextInt(4))`.
- **Prompt line:** "Weights by distance: under 4 blocks: swipe 5, slam 3, leap 0; 4 to 10: swipe 0, slam 1, leap 4, throw 3. Never the same attack three times in a row. 20 to 40 ticks between attacks."
- **In Minecraft:** `SimpleWeightedRandomList` or a small record list; the choice runs on the server and the attack id is synced once.
- **Overuse:** If the player cannot tell why an attack came, the weights are too clever. Two distance bands are often enough.

## Input reading (TR: oyuncunun hareketini okuma) `general`
- **Meaning:** The enemy reacts to what the player starts doing, such as eating or drawing a bow.
- **What it changes:** Used once per fight, it makes a boss feel sharp.
- **Prompt line:** "If the player starts eating within 10 blocks, 40% chance to use the thrown spear, normal 20 tick telegraph, at most once every 10 seconds."
- **In Minecraft:** `player.isUsingItem()` and `getUseItem()` on the server.
- **Overuse:** Easy to hate. Never react on the same tick, never every time, never to dodge every arrow.
