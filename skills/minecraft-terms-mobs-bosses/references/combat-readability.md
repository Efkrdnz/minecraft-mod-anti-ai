# Attack readability terms

Words that make a mob's attack fair, learnable and worth fighting.
Hit-stop, knockback numbers, camera and player timing: skill `minecraft-terms-combat-feel`.
Keyframes, easing, follow-through: `minecraft-terms-animation`. Tables of ready timings: `minecraft-entity-design`.

## Telegraph (TR: saldırıyı önceden belli etme, telegraph) `general`
- **Meaning:** The enemy shows what it is about to do, early enough to act on it.
- **What it changes:** A hit is the player's mistake, not the game's. Replaces damage on contact and damage on the first tick of the animation.
- **Prompt line:** "Every damaging attack has a telegraph in two channels: a pose held 15 to 25 ticks and a sound on its first tick. Ground attacks also mark the exact area that will be hit. Damage runs on the server on the hit tick."
- **In Minecraft:** Creeper hiss and swelling (30 ticks), warden sonic boom charge (about 34 ticks), polar bear rearing up. Sync an attack id and start tick, play the animation from it.
- **Overuse:** A 3 second telegraph on a light swipe is boring. Scale it with damage. Past about 2 seconds players count instead of react.

## Clean read (TR: net okunan hareket) `general`
- **Meaning:** Each attack has its own start pose, so two attacks are never mixed up. The opposite is a muddy read.
- **What it changes:** Players learn the moveset. Replaces four attacks that all begin with "raises right arm".
- **Prompt line:** "Clean reads: write the first 5 ticks of every attack as one line each (body part, direction, sound). No two attacks may share both the body part and the direction. Same attack, same tell, every time."
- **In Minecraft:** At 10 blocks only big bones read: torso lean, both arms, head height. Fingers and jaw do not.
- **Overuse:** A shared start is allowed for one deliberate mix-up, late in the fight.

## Reaction window (TR: tepki süresi) `general`
- **Meaning:** The time between the first readable sign and the hit.
- **What it changes:** Gives wind-ups a number that suits people and servers.
- **Prompt line:** "Reaction window: light attacks 10 to 14 ticks, heavy 20 to 30 ticks, arena-wide 40 ticks. Add 2 to 4 ticks for multiplayer latency. Never below 8 ticks."
- **In Minecraft:** 20 ticks = 1 second. One combat designer puts comfortable reactions at 1 to 1.5 seconds; an analysis of Dark Souls 3 finds at least 340 ms (about 7 ticks) even for fast attacks. Minecraft has no dodge roll, so stay in the upper half unless your mod adds one.
- **Overuse:** If all windows are the same length, the fight becomes a metronome.

## Punish window (TR: karşılık verme aralığı, vurma fırsatı) `general`
- **Meaning:** The recovery after an attack in which the enemy is open. Also called window of opportunity.
- **What it changes:** Creates the rhythm dodge, hit, back off. Replaces a boss that attacks without pause while the player trades hits and golden apples.
- **Prompt line:** "Punish window after each heavy attack: 30 to 50 ticks, boss does not turn, move or attack, pose shows effort (fist stuck in the ground). Long enough to run in from 6 blocks and land 2 full-charge sword hits."
- **In Minecraft:** A sword hit recharges in 12.5 ticks, an axe in 20 to 25, and vanilla mobs take full damage again only after 10 ticks. Size the window from that. Dark Souls 3 makes recovery the longest part of most attacks.
- **Overuse:** After every small swipe it turns the boss into a training dummy. Only heavy attacks and missed combos get one.

## Tracking (TR: saldırı sırasında hedefe dönme) `general`
- **Meaning:** How much the attack still turns toward you during the wind-up. The cut-off is the moment it stops.
- **What it changes:** Decides whether side-stepping works. Replaces attacks that rotate with the player until the hit lands.
- **Prompt line:** "Tracking: full turn speed for the first 60% of the wind-up, 0 for the last 6 ticks and the whole active part. Lock the aim point at the cut-off and draw the ground marker there."
- **In Minecraft:** Stop calling `getLookControl().setLookAt`, stop navigation and hold `yBodyRot` / `yHeadRot` from the cut-off. Lower `getMaxHeadYRot` or turn speed for heavy mobs.
- **Overuse:** Zero tracking lets the player beat the mob by walking in a circle. Keep one wide sweep or a back attack for that.

## Attack string (TR: saldırı zinciri, kombo) `general`
- **Meaning:** Two to four attacks in fixed order, with its own rhythm.
- **What it changes:** The player learns a pattern, not a button. Replaces single swings on a timer.
- **Prompt line:** "String A: swipe, swipe, slam, hits at ticks 14, 26, 50. The pause before the slam is the lesson. Punish window only after the slam. If the target is over 6 blocks away after hit 2, stop the string."
- **In Minecraft:** A list of `(tick, attack)` in one state. Vanilla ignores a second hit of equal damage within 10 ticks, so space hits at least 10 to 12 ticks apart.
- **Overuse:** Five or more hits, or strings that cannot be left, feel like a cutscene.

## Delayed attack (TR: geciktirilmiş saldırı) `general`
- **Meaning:** The wind-up holds longer than the player expects.
- **What it changes:** Punishes panic reactions. Elden Ring made it famous, and a joke.
- **Prompt line:** "Exactly one delayed attack, only in phase 2: same raise as the slam, held 16 ticks longer, with a creak sound during the hold so attentive players can tell."
- **In Minecraft:** Hold the pose with a tiny tremble (0.5 px) so it does not look like lag.
- **Overuse:** More than one per boss, or random delays, reads as unfair or as server lag.

## Counterplay (TR: karşı oynama, her saldırının cevabı) `general`
- **Meaning:** There is something the player can do about it: block, side-step, break line of sight, jump, interrupt.
- **What it changes:** Attacks become questions with answers. Replaces unavoidable damage and random teleports behind the player.
- **Prompt line:** "Add a counterplay column to the attack table. Each attack has at least one answer with vanilla tools (shield, jump, block, bow, water bucket), and no single answer beats every attack."
- **In Minecraft:** Vanilla examples: a shield block can stun the ravager, wind charges can be hit back, a solid wall stops the guardian's beam.
- **Overuse:** An answer that needs one specific item from page 40 of your guide book is a lock, not counterplay.

## Stagger (TR: sersemletme, stagger) `general`
- **Meaning:** A short state where the enemy is knocked out of its action. Often filled by a hidden meter (posture, poise).
- **What it changes:** Rewards good play with an opening you caused. Replaces enemies that ignore every hit.
- **Prompt line:** "Stagger: blocking the charge with a shield stuns it for 40 ticks (stands still, head down, particles from the head), then it roars and pushes back 3 blocks. It takes 25% more damage while down. 200 tick immunity after that."
- **In Minecraft:** Copy the ravager idea: `blockedByShield(LivingEntity)` starts `stunnedTick`, then a roar. Freeze AI by returning true from `isImmobile()` during it.
- **Overuse:** Without immunity after a stagger, two players can lock the boss forever.

## Weak point (TR: zayıf nokta) `general`
- **Meaning:** A part that takes more damage, or the only part that takes any.
- **What it changes:** Aim and position matter. Replaces 500 HP on a mob you hit anywhere.
- **Prompt line:** "Weak point: the open furnace door on the back, x2 damage, open only during the punish window. Shown by shape and light, with its own hit sound. Hits elsewhere do 100%, not 0."
- **In Minecraft:** Needs hitbox parts, or a check of hit angle: compare the attacker direction with `yBodyRot`. The ender dragon's head takes full damage and other parts about a quarter. The Ferrous Wroughtnaut from Mowzie's Mobs can only be hurt when its weakness is exposed.
- **Overuse:** Immune everywhere else, with no hint, looks like a bug. Play a clear deflect sound at least.

## Hitbox parts (TR: çok parçalı hitbox) `minecraft`
- **Meaning:** One entity with several boxes: head, body, tail.
- **What it changes:** Big and long creatures can be hit where you see them. Replaces a 6x6x6 invisible cube around a dragon.
- **Prompt line:** "Hitbox parts: head 1.5x1.5 (weak point), body 2.5x2.5, tail 1x1 x 2. Main collision box stays 1.8 wide for pathfinding. Update the parts every tick from the body yaw and the current pose."
- **In Minecraft:** `PartEntity` with `isMultipartEntity()` and `getParts()` on Forge 1.20.1 and NeoForge 1.21.1; vanilla uses `EnderDragonPart`. Fabric API has no equivalent that we found: use a library or a mixin (verify for your version). Part ids must follow the parent's id on both sides; see the NeoForge patch of `EnderDragon.setId`.
- **Overuse:** Mobs up to golem size do not need it.

## Attack hitbox (TR: saldırının vuruş alanı) `general`
- **Meaning:** The area and ticks in which the attack hurts. Separate from the box that receives damage.
- **What it changes:** You are hit by what you see. Replaces "everyone within 5 blocks takes 10".
- **Prompt line:** "Attack hitbox for the sweep: 120 degree arc, 4 blocks, active on ticks 14 to 16, each target once per swing. Slightly smaller than the weapon looks. Draw it as debug lines while testing."
- **In Minecraft:** Query entities in an AABB, then filter by angle and distance. 1.21.1 melee reach is `getAttackBoundingBox()`; in 1.20.1 `MeleeAttackGoal.getAttackReachSqr`. `checkAndPerformAttack` lost its distance parameter between these versions. Soulslikes keep it active only 2 to 4 frames.
- **Overuse:** Do not hit-test every tick of a long animation; players get hit by the follow-through.

## Off-screen attack (TR: ekran dışından gelen saldırı) `general`
- **Meaning:** An attack from where the player is not looking.
- **What it changes:** First person hides half the fight. Naming it makes the AI add sound and restraint.
- **Prompt line:** "Mobs outside the target's 100 degree front view may not start a melee attack unless they play a positional warning sound first, and they wait 10 ticks longer. Ranged attacks from behind always whistle."
- **In Minecraft:** Dot product of the player's view vector and the direction to the mob. Vanilla's creeper hiss is the lesson: the sound is the telegraph.
- **Overuse:** Full immunity from behind makes turning your back a strategy. Slow it, do not ban it.

## Fair damage (TR: adil hasar) `general`
- **Meaning:** No unavoidable hits, no surprise one-hit kills, damage that matches how clear the warning was.
- **What it changes:** Players blame themselves and try again. Mojang states it as: either the player caused it or had a chance to prevent it.
- **Prompt line:** "Against full iron armour on Normal: light hit 2 to 3 hearts, heavy 4 to 5, no attack kills from full health. A skilled player could finish the fight unhit."
- **In Minecraft:** Vanilla scales mob damage by difficulty. Test in the armour a player really has at that point of the game.
- **Overuse:** Fair is not soft. The warden can kill an armoured player in a few hits and is still fair, because the shriekers warned you long before.

## Cheese (TR: ucuz taktik, kolay yoldan kesme) `general`
- **Meaning:** A cheap trick that skips the fight: pillar up, dig a 1x2 hole, shoot from a boat trap.
- **What it changes:** The AI plans for how Minecraft players really behave: they place blocks.
- **Prompt line:** "List the five easiest cheeses (3 block pillar, 1x2 hole, boat or minecart, lava bucket, bow from outside the arena) and give one in-character answer to each. No invisible barriers, no 'you cannot build here'."
- **In Minecraft:** Pillar: throw a rock that knocks back. Hole: ground slam through blocks. Boat: refuse to ride with `canRide` / `startRiding`. The warden answers pillars with its sonic boom.
- **Overuse:** Clever play is part of Minecraft. Close what skips the whole fight, leave the rest.
