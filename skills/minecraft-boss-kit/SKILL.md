---
name: minecraft-boss-kit
description: "Ready boss fight for Minecraft mods: phases, ground warnings, own health bar, arena, stun, reset. Use to add a boss, or make one easier, harder, longer, with other attacks."
---

# Boss kit

The fight is finished: waking, choosing attacks, marks on the ground, hits, phases, stun, health bar, arena, several players, reset, saving, death. You choose
**what it is, its body, its attacks and its numbers**. Do not write goals, timers, damage code, packets or a boss bar. All numbers of all bosses are in
**one file**, `BossSettings.java`. `preview/boss_kit.png` shows the example boss in the running game.

Forge 1.20.1 and NeoForge 1.21.1. No other mod or skill is needed. GeckoLib only if the user has a model for it. Fabric: see the end.

What the kit promises, so do not break it: **the area painted on the ground is the area that hurts, to the texel**, because both come from one formula. Once
the mark is there, nothing about it moves.

## Add a boss

**0. Say it in three lines first**, to the user and to yourself, then go on without waiting: its hook in one sentence, what each phase changes, and for each attack what the player does
about it. Four to seven attacks. No two with the same answer. `references/attacks.md` has the table of answers and thirteen attacks to copy.

**1. Install.** The folder is the one with `build.gradle`. `--phases` 1 to 4:

```
python SKILL_FOLDER/scripts/install.py PATH_TO_MOD --boss frost_giant --title "Frost Giant" --phases 3
```

It copies the kit into `<mod package>/boss` and the drawn textures into the assets, adds one line to the constructor of the `@Mod` class, and makes the boss:
its class, entity type, spawn egg, loot table, name, a block in `BossSettings.java` with four plain attacks, and `boss_models/frost_giant.json`, a plain figure.
Read what it prints: a line with `DO BY HAND` is yours. It never overwrites your settings. `--size WIDTH HEIGHT` is the hit box in blocks: body and head,
without arms, horns or tail. 1.9 x 3.3 for a giant, not wider than 2.4; `boss_model.py` says later what fits. What sticks out, like the abdomen of a spider, cannot be hit there. `--egg 7188a0 e6f8f6` are the two colours of its egg, for a helper too. Both can be changed later in its line in `Bosses.java`. `--from frost_giant` starts from the finished example, with its body and seven attacks. Use that only
if the user wants just that, and change its look: else every mod has the same giant.

**2. The body.** Change `boss_models/NAME.json`, then look, then change again, at least twice:

```
python SKILL_FOLDER/scripts/boss_model.py PATH_TO_MOD/boss_models/frost_giant.json --preview look.png --poses poses.png --close face.png --into PATH_TO_MOD
```

Open the pictures: all sides, the black shape and the later phases; every pose of the kit with this body; the head big. The script (numpy and Pillow) writes the
textures and the cubes in Java. The plain figure must not ship. A spider, a crab, a dragon on four legs: "More than two legs" there. What makes a body look made by hand, all fields, and the materials: `references/model.md`.
The user has a model already: "Their own model" below.

**3. The fight.** Read `BossSettings.java` once from the top: every field has a comment there. Then write the block of the boss, and `loot_table(s)/entities/NAME.json`, what it drops.
Check it, until only things are left that you want so:

```
python SKILL_FOLDER/scripts/check_fight.py PATH_TO_MOD frost_giant
```

**4. Build, then try it.** `/summon modid:frost_giant`, stand back, go into survival mode, walk up to it. For one attack at a time: `/boss calm`, then
`/boss attack slam`, `/boss phase 2`, `/boss stun`, `/boss reset`, `/boss angry`. `TEST_COMMAND = false` before a release.

**5. Tell the user** the answer to each attack, that it does nothing to players in creative mode, and what is a placeholder.

**Where it lives:** the boss sleeps where it was placed, that place is the middle of its arena, and it wakes when a survival player comes within `wakeRadius`. It needs
flat ground, about `arenaRadius` wide and 8 high. In a structure, put the entity into the structure file, or call this on the server from an altar or an item:
`BossMob boss = Bosses.FROST_GIANT.get().create(level); boss.moveTo(x, y, z, yaw, 0); level.addFreshEntity(boss);`

## Change it

First look which boss and which attack is meant. Fields of an attack stand inside its `attack("name", ...)`, all others beside `health`.

| They say | Change |
|---|---|
| easier, harder | `difficulty` 0.8 or 1.25: damage, time to react and time to rest together. Health stays. Together with a longer `warn` both count: warn * warning / difficulty |
| dies too fast, takes forever | `health`. Hits to kill = health / damage of the weapon they have there. A diamond sword does 7, armor takes a little. 3 to 5 minutes is long enough |
| second phase earlier, later | first number of `phaseAt`: 0.8 = at 80 percent. One number per change, from high to low. Earlier means longer in the harder phase, so say that when they also want it easier |
| one more phase | one more number in `phaseAt`, one more value in `phaseSpeed` and `phasePause`, and **something new in it**: an attack with `phases = {3}`, `phaseEdge`, another texture |
| longer warning before the slam | `warn` of that attack. 20 ticks = 1 second. For all of them: `warning = 1.3f`. Never under 10 |
| it never lets me hit it | `recover` of the heavy attacks, 40 or more, and `phasePause`. For all: `rest = 1.3f` |
| too slow, boring | `phasePause` down, `then` on an attack: the next one follows at once |
| damage of one attack, of all | its `damage`, or `damage` beside `health`. Half hearts, on Normal, before armor |
| bigger, smaller area | `size`, with `width` for a line, `degrees` for an arc |
| shield should stop it, should not | `shield`. `shieldStuns = true`: a raised shield stuns the boss |
| throws me too far | `knockback`, `lift` |
| more, fewer of them | `count`, and `every` for ticks between two |
| another colour | `markDark`, `markMid`, `markLight`, `markHot`, from dark to nearly white. Fire: `0x2B0F0A 0xA3300F 0xFF9A2E 0xFFF0B8`. Poison: `0x16240F 0x3F7A1F 0xA8E04A 0xF4FFD0`. Void: `0x1A0F2B 0x5A2A8C 0xC48AF0 0xFBEFFF` |
| another pattern | `pattern` = cracks, frost, embers or runes, for all or for one attack |
| marks are hard to see | `markLight` and `markHot` further from the colour of the floor |
| spikes, rocks, bones come out of the ground | `pieces` = a block id, `piecesHigh = 1.5f`. `"ground"`: the floor itself. `""`: nothing |
| something falls from above | `falls` = a block id, with `at = At.PLAYERS` |
| throws things | `thrown` = a block id, `pose = "throw"`, `at = At.PLAYERS`: it flies out of the hand to each mark |
| pulls players towards it, a hook, a chain, a web | `pullTo = 3`, with `chain = "minecraft:chain"` on a LINE with `travel`, and `thrown` = the block at its end. `hook` in `references/attacks.md`. A web: `minecraft:cobweb` and `minecraft:white_wool` |
| the next blow only if the first one hit | `then` with `thenOnHit = true` |
| fire, slowness, poison | `fireTicks`; `effect`, `effectTicks`, `effectLevel` |
| the ground should go on burning | `stay` = ticks, `stayDamage`. Only the mark stays to be seen, `pieces` go back at once |
| calls helpers | `adds` = a mob id: one appears on each mark, `maxAdds` at most. They drop nothing and go with the boss. Zombies, skeletons, drowned burn in the sun. Its own little ones, which dig themselves out: `install.py PATH_TO_MOD --helper sporeling --size 0.6 0.8`, then their body with `boss_model.py` |
| arena bigger, closed, open | `arenaRadius` up to 24; `wall` = the id of a full block or `""`; `pillar` the same |
| the edge should burn from phase 3 on | `phaseEdge = {0, 0, 4}`: so many blocks. Its sound is fire: `edge.soundWarn`, `edge.stayDamage`, `edge.effect` beside `health` |
| players run away and come back, it is healed | that is `resetTicks`: 10 seconds with nobody alive in the arena |
| stronger with friends | `healthPerPlayer` |
| no shaking | `shake = 0` |
| another health bar | One of its own, like the boss itself as the bar: draw it with `minecraft-gui-art`. Quick: `bar` = stone, frost or ember. A new one: copy `scripts/art/stone.bar` into the mod's `boss_models/`, draw, and `scripts/draw_bar.py` makes the picture; its head says how. A new pattern: `scripts/draw_patterns.py` |
| other sounds | `soundWarn`, `soundHit` of the attack, `soundWake` ... of the boss. Any id |
| it should do something of its own | `onStart`, `onStrike`, `onHit` of the attack: your server code. `onHit = (boss, target) -> target.setTicksFrozen(200)`, `onStrike = (boss, place) -> ...` |

A request that fits no field: read `references/how-it-works.md`, then put your code into the boss's own class or a class beside it, and the new number into `BossSettings`.
If the kit's own files must change, say so to the user: the next run of `install.py` puts them back, and says it.

## Their own model

- **GeckoLib.** Install with `--geckolib`. The mod must depend on GeckoLib 4. Put their files at `geo/entity/NAME.geo.json`, `textures/entity/NAME.png` and
  `animations/entity/NAME.animation.json`, and do not run `boss_model.py`. The kit moves bones called `body`, `head`, `right_arm`, `left_arm`, `right_leg`, `left_leg`
  by itself, so a model without any animation fights too. For their own animations name the clips: `clip` and `clipHit` in an attack (`clipHit` = the second in the clip
  where it hits, the kit stretches the clip to fit `warn`), `clipWalk`, `clipIdle`, `clipWait`, `clipIntro`, `clipPhase`, `clipStun`, `clipFall` in the boss. What has no clip is posed by the kit.
- **Vanilla (Java) model.** Give `BossesClient` their `createBodyLayer` in place of `NameCubes::create`. Same part names, `head` and arms as children of `body`, pivot of `body` at the hips.
  Other parts just come along. More than two legs: `right_leg_1`, `left_leg_1` ... in the root. A body that is none of these (a worm, wings): a class that
  extends `BossModel`, with its own `setupAnim`, given to `vanilla(...)` in `BossesClient` as a last argument, `WormModel::new`. `BossPose.at(...)` gives the angles,
  `boss.state()`, `boss.attack()`, `boss.age(partialTick)` tell what to show.
- **A mob that exists already.** Change its class to extend `BossMob`, with `super(type, level, BossSettings.NAME)`, and take out its goals, its `hurt`, `die`,
  boss bar and attack timers. In MCreator: lock the code of the element first.
- Later phases: `NAME_2.png`, `NAME_3.png` beside the texture are used by themselves, `NAME_glow.png` (or `NAME_glow_2.png`) shines in the dark.

## Keep

- **Every attack has an answer**, and no single answer beats them all. One attack with `height = 16` reaches players on towers; without one, a dirt pillar wins the fight.
- **A phase is a new rule**, not more damage.
- `warn` 14 or more for light attacks, 20 to 30 for heavy ones, 34 or more if one must run far. `recover` 30 to 45 after heavy ones.
- **Health is not difficulty.** Say the sum to the user: health / damage per hit, hits per open window.
- The arena only fills air and plants, writes down what was there and puts it back after a win, a reset, a `/kill` or a crash. Its blocks cannot be mined. No sand or gravel.
- Names plain, "Frost Giant". No chat lines, no titles.
- The leads that `minecraft-ai-tells-audit` finds in the kit's own files are meant to be there.

## What was tried

In the real game, on Forge 1.20.1 and NeoForge 1.21.1, with a software renderer: the frost giant with all seven attacks, three phases, stun, death; reset after leaving, save and load in the middle, `/kill`,
a boss that a tool removed, two players (the second one simulated), a tower, blows from outside. A field of 120 chickens stood in and around each mark: who stood on it was hit, who did not was not.
The ground was the same afterwards. Both loaders also with a GeckoLib model. Four more bosses that assistants made with this page alone from one sentence each. `pullTo` was measured on NeoForge: from 5, 9 and 13 blocks it ends where it says. Not tried: a shader pack, a real graphics card, a real server
with several people, other boss or bar mods, Fabric, MCreator's regeneration.

**Fabric has no ready wiring.** What it needs: `references/how-it-works.md`.

## Files

- `scripts/install.py`, `scripts/boss_model.py`, `scripts/check_fight.py`, `scripts/draw_bar.py`, `scripts/draw_patterns.py`; `scripts/art/` holds what is drawn by hand.
- `kit/common`, `kit/forge-1.20.1`, `kit/neoforge-1.21.1`, `kit/geckolib`, `kit/assets`: the kit. `examples/frost_giant`: body and fight of the example, `examples/starter`: the plain one, `examples/helper`: the plain helper.
- `references/attacks.md`, `references/model.md`, `references/how-it-works.md`.

## See also

- `minecraft-terms-mobs-bosses`: the words for a fight, to turn a vague wish into attacks. `minecraft-entity-design`: silhouettes, proportions, faces.
- `minecraft-ability-kits`: a beam or domain the boss casts, `Ability.cast(boss, ...)` in `onStart`. Not played together yet: its area must lie under a mark of the same size, or the mark is no longer honest. `minecraft-self-test`: plays the mod and films the boss.
- `minecraft-impact-frame`: for the player's blows, or on a boss's: `onHit = (boss, target) -> ImpactFrame.hit(boss, target, ImpactSettings.SMALL)`, with `onTargetsScreen = true` there.
- `minecraft-shader-vfx`: more than a mark, like a domain or a beam, started in `onStrike`. `minecraft-worldgen-structures`: the place around it. `minecraft-sound-design`: its own voice.
