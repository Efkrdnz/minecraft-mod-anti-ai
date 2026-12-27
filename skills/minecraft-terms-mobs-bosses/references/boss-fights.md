# Boss fight terms

Words for the shape of a whole fight. Boss bar code, colours and phase timings: `minecraft-entity-design`.
Boss music and stingers: `minecraft-terms-sound`. Slam, beam and burst visuals: `minecraft-terms-vfx`.

## Skill check (TR: beceri sınavı) `general`
- **Meaning:** The boss tests something the player already learned on the way. Mike Stout: a boss is a test and a story.
- **What it changes:** The moveset has a subject. Replaces a list of cool attacks.
- **Prompt line:** "This boss is a skill check for shield timing and moving out of ground markers. Name for every attack which of the two it tests. Both are taught earlier by a small mob in the same structure."
- **In Minecraft:** The skill must be a Minecraft one: blocking, bow aim, building cover, water bucket, managing space.
- **Overuse:** A one-trick exam. Two or three skills, not one repeated for five minutes.

## Bullet sponge (TR: can küpü, sünger boss) `general`
- **Meaning:** An enemy whose only difficulty is how long it takes to die. Use the word to forbid it.
- **What it changes:** Length comes from phases and windows, not health.
- **Prompt line:** "Not a bullet sponge: 3 to 5 minutes in the gear expected here. Give me the maths: expected damage per hit x hits per punish window x windows. Then set health."
- **In Minecraft:** Diamond sword 7 damage, netherite 8, before enchantments; max health is capped at 1024. For scale: ender dragon 200, wither 300 (Java), warden 500 and not meant to be fought.
- **Overuse:** Dying in 20 seconds is the opposite failure. Check both ends: bare diamond and Sharpness V netherite.

## Moveset coverage (TR: saldırıların alan kapsaması) `general`
- **Meaning:** Each attack owns a different zone: front, sides, back, near, far, above. Also discussed as controlling space or zoning.
- **What it changes:** Every position has a risk and a reason. Replaces four attacks that all hit "in front, 4 blocks".
- **Prompt line:** "Coverage table for each attack: zone (front, side, back, all round), range in blocks, safe spot. Every attack leaves at least one safe spot, no spot is safe from all attacks."
- **In Minecraft:** Add "above" and "below": players pillar and dig.
- **Overuse:** Covering everything at once is an unavoidable attack.

## Phase (TR: faz, aşama) `general`
- **Meaning:** A part of the fight with its own rules, usually started by a health threshold.
- **What it changes:** The fight develops. Replaces "below 50%: Strength II and Speed II".
- **Prompt line:** "Two phases, change at 50%. Phase 2 removes one attack, adds one and changes the arena or the way it moves. If a player cannot describe the difference in one sentence, it is not a phase."
- **In Minecraft:** A synced int plus a set of allowed attacks per phase. The wither below half health stops hovering and deflects arrows: a clear new rule. Save the phase to NBT and do not go back when it heals.
- **Overuse:** Two or three. Each phase costs model, sound and testing work.

## Phase transition (TR: faz geçişi) `general`
- **Meaning:** The short scene between two phases.
- **What it changes:** Players notice the change and get a breath. Replaces a silent switch of numbers.
- **Prompt line:** "Phase transition, 40 to 60 ticks: current attack ends, shell cracks and drops off as 4 pieces, roar, players within 5 blocks are pushed back, no damage. The boss takes no damage and shows it with a deflect sound."
- **In Minecraft:** Set the phase first, then start the animation, or two hits in one tick can trigger it twice. Clear old projectiles and hazards.
- **Overuse:** Longer than 3 seconds on the tenth try is annoying.

## Phase skip (TR: faz atlama) `general`
- **Meaning:** Strong players do so much damage that a phase never happens.
- **What it changes:** The AI thinks about Sharpness V and end crystals. Often solved with a health gate: damage stops at the threshold.
- **Prompt line:** "No phase skip: clamp health at the 50% line until the transition has played. Damage over the line is lost. No other damage caps."
- **In Minecraft:** Clamp in `actuallyHurt` or the loader's damage event, on the server.
- **Overuse:** Several gates or a cap per hit makes good gear feel useless. One gate per phase line.

## Escalation (TR: tırmanma, kademeli zorlaşma) `general`
- **Meaning:** It starts simple and adds one thing at a time.
- **What it changes:** The first 30 seconds teach. Replaces all attacks from second one.
- **Prompt line:** "First 20 seconds: only the two basic attacks, slow. Then add the slam. Combine attacks only in phase 2, and only ones already seen alone."
- **In Minecraft:** An attack pool that grows with fight time and phase.
- **Overuse:** On the tenth attempt a slow start is a chore. Keep it under 30 seconds.

## Intermission (TR: ara bölüm) `general`
- **Meaning:** A break between phases with a different task: survive, destroy, chase.
- **What it changes:** Changes the rhythm without a new moveset.
- **Prompt line:** "Intermission at 50%: boss climbs out of reach, 3 heart blocks in the walls light up, players break them within 30 seconds, each one missed heals 5%."
- **In Minecraft:** The end crystals are the vanilla version: they heal the dragon 1 HP every 10 ticks until destroyed.
- **Overuse:** One per fight. Waiting with nothing to do is not an intermission.

## Adds (TR: boss'un çağırdığı yan moblar, add'ler) `general`
- **Meaning:** Extra enemies that join a boss fight.
- **What it changes:** Asks "who first?". Replaces endless zombie spawns.
- **Prompt line:** "Adds: 2 shieldless acolytes at 70% and 40%, rise from marked graves over 30 ticks, 12 HP. While one lives it heals the boss 1 HP per second. Max 3 alive, all die with the boss. No loot, no XP."
- **In Minecraft:** Tag them with the boss UUID, `finalizeSpawn` them, and remove them when the boss is gone. The evoker's vexes are a good vanilla model because they expire.
- **Overuse:** Adds with no role are clutter. In a fight about precise dodging, use none.

## Soft enrage (TR: yumuşak enrage, süre uzadıkça zorlaşma) `general`
- **Meaning:** The fight gets steadily harder to survive if it drags on.
- **What it changes:** Stops endless circling, without a sudden death.
- **Prompt line:** "Soft enrage: every 60 seconds one ring of the floor turns to magma, announced for 60 ticks. After 5 minutes 40% of the arena is left. The boss itself does not change."
- **In Minecraft:** Shrinking floor, rising water, more frequent hazards. Restore the blocks after the fight.
- **Overuse:** Not on bosses for a first diamond set; new players are slow.

## Hard enrage (TR: sert enrage, süre dolunca öldürme) `general`
- **Meaning:** A timer after which you lose. A raid tool, made to check group damage (a DPS check).
- **What it changes:** Mostly a word to exclude in Minecraft.
- **Prompt line:** "No hard enrage and no DPS check. If players only survive, the soft enrage handles it."
- **In Minecraft:** Gear differs wildly between packs, so a fixed timer is either meaningless or impossible.
- **Overuse:** Acceptable for an optional challenge mode with a visible timer.

## Arena (TR: arena, dövüş alanı) `general`
- **Meaning:** The room is part of the boss: size, floor, cover, height, exits.
- **What it changes:** Attacks fit the space. Replaces a 100 block boss platform of flat obsidian, or a boss that suffocates in a tree.
- **Prompt line:** "Arena first, then moveset: round, 27 blocks wide (longest dash is 10), 8 high, floor flat within 1 block, 4 pillars 2x2 that block the beam and break after 3 hits, no dark corners where mobs spawn."
- **In Minecraft:** Structure piece with the boss placed by a summoning block or altar. Rule of thumb: radius a little over the longest attack plus 4 blocks of space. Boss code may then rely on the room's shape.
- **Overuse:** Do not make it protected. If blocks can be placed, plan for it; if not, give a reason in the world.

## Area denial (TR: alan kapatma) `general`
- **Meaning:** Making ground unsafe for a while, to move the player. Marvin Gregor calls the safe ground negative space.
- **What it changes:** Movement becomes a decision. Replaces homing damage that follows you.
- **Prompt line:** "Area denial: 3 oil puddles, 3 blocks wide, 160 ticks each, visible edge, never on top of a player at spawn, always leave a connected path at least 3 blocks wide."
- **In Minecraft:** `AreaEffectCloud` or your own flat entity with a drawn sprite; dragon breath is the vanilla case. Cap the number alive.
- **Overuse:** If the whole floor is covered, it is unavoidable damage with extra steps.

## Build-up (TR: hazırlık, boss'tan önce işaretler) `general`
- **Meaning:** Signs of the boss before you meet it, and a small version of its trick.
- **What it changes:** Arrival has weight and the player is prepared. Replaces a boss that spawns at random in the woods.
- **Prompt line:** "Build-up in the structure: claw marks 3 blocks high, one corridor where a small trap uses the same ground marker as the boss slam, the roar once at the last door."
- **In Minecraft:** Sculk shriekers warn several times before a warden comes. Mojang likes hard challenges to be opt-in: the player presses the button.
- **Overuse:** No lore walls. Two or three signs in the world, no book.

## Intro (TR: boss girişi) `general`
- **Meaning:** The first seconds, when it shows itself.
- **What it changes:** Shows size and danger before damage starts. Replaces the title "§5The Shadow King has awakened!".
- **Prompt line:** "Intro, 60 to 80 ticks: stands up from the throne, dust falls, one roar, bar fills. It cannot attack or be hurt. Skipped if the player has fought it before. Player keeps control of the camera."
- **In Minecraft:** The wither charges for 220 ticks while its bar fills, then explodes: long, but it is the player's own summon and they can run.
- **Overuse:** Forced camera and black bars do not fit Minecraft.

## Boss bar (TR: boss can barı) `minecraft`
- **Meaning:** The vanilla bar on top of the screen.
- **What it changes:** Notches show the phase lines. Replaces custom gradient bars and health numbers.
- **Prompt line:** "Vanilla boss bar, colour from the boss's palette, NOTCHED_10 with phase changes on notch lines (50%), shown only inside the arena, plain name."
- **In Minecraft:** `ServerBossEvent` / `ServerBossBar`; overlays `PROGRESS`, `NOTCHED_6`, `_10`, `_12`, `_20`; `setDarkenScreen`, `setPlayBossMusic`, `setCreateWorldFog`. With 6 notches the lines are at sixths, so 50% fits and 25% does not.
- **Overuse:** Not for mini-bosses. A bar for every elite makes the real one ordinary.

## Death sequence (TR: ölüm sahnesi) `general`
- **Meaning:** The beat between the last hit and the reward.
- **What it changes:** Lets the player enjoy the win. Replaces a 1,000 particle explosion on the same tick.
- **Prompt line:** "Death sequence, 80 ticks: attacks and adds stop at once, it kneels at tick 10, light in the chest goes out at 40, falls apart into 5 pieces at 60, loot at 80 where it can be reached. One sound per step."
- **In Minecraft:** Override `tickDeath()` and use `deathTime`; vanilla removes at 20 ticks, the dragon takes 200. Drop loot where it cannot burn or fall into the void. Remove the boss bar when it starts.
- **Overuse:** Normal mobs keep the vanilla tip-over.

## Reset (TR: dövüşün sıfırlanması) `general`
- **Meaning:** What happens when everyone died or left.
- **What it changes:** Retry works on a server. Replaces a boss left at 3% for the next visitor.
- **Prompt line:** "Reset when no living survival player is in the arena for 200 ticks: remove adds, hazards and projectiles, restore broken pillars, heal to full, phase 1, back to the start position, waiting pose."
- **In Minecraft:** Do it on the server tick and also on chunk load. Decide what happens on a server restart mid-fight.
- **Overuse:** Do not reset because one of four players died.
