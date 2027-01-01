# How the kit works

Read this before you change its code, or when something has to be wired by hand.

## Who does what

| Class | Side | Job |
|---|---|---|
| `BossSettings` | both | all numbers, all attacks. Yours |
| `Bosses`, `BossesClient` | both, client | entity types, eggs, how each looks. Yours |
| `BossMob` | both | the entity. Extend it. Hands everything to `BossFight` |
| `BossFight` | server | the fight: one `state` (WAIT, INTRO, FIGHT, ATTACK, PHASE, STUN, FALL), a list of marks, who is hit |
| `BossZone` | both | an area: circle, ring, arc, line. `hits` for the server, `edge` and `way` for the painter. No Minecraft in it |
| `BossPaint` | client | which texel of a mark has which of four colours at which tick. No Minecraft in it |
| `BossClient` | client | puts that picture on the ground, blocks that fall and fly, shaking |
| `BossPose` | client | the angles of the body at every tick. No Minecraft in it |
| `BossModel`, `BossLegs`, `BossRenderer`, `BossGeo` | client | hand the angles to a vanilla or GeckoLib model |
| `BossBar` | client | draws the bar where vanilla's would be |
| `BossHelper`, `BossHelperRenderer` | both, client | a small mob for `adds`, and its looks |
| `BossArena` | server | blocks that are lent to the arena, and giving them back |
| `BossGround` | both | where the floor is in a column |
| `BossPacket`, `BossLoader`, `BossLoaderClient`, `BossVersion`, `BossDraw`, `BossMobBase` | | packets, events, differences between the versions |

## One attack, tick by tick

`aim` ticks: pose and sound, it still turns. Then `BossFight.lock`: the areas are fixed and sent to the clients, the body stops turning. `warn` ticks later: the hit.
With `travel` the hit runs from the start of the area to its far end, and so does the light on the ground, and a charging boss. Then `recover` ticks of standing still. Then
`cooldown` for this attack and `phasePause` until the next.

- Who counts as hit: the middle of the feet, set on the same grid of 16 texels per block that the client paints, not more than `height` above the floor and 3 below. Each target once per mark.
- Client and server count ticks by themselves from the packet on. With a slow connection mark and damage come late by the same time, so they stay together.
- The mark is an ordinary texture that is painted anew every second tick and lies on the blocks, drawn with `entityCutoutNoCull`. No shader file, so a shader pack changes nothing about it.

## What usually goes wrong, and what the kit does about it

| | |
|---|---|
| players leave or die | after `resetTicks` without anybody alive in the arena: healed, phase 1, back to its place, helpers gone, blocks back |
| one of several dies | the fight goes on. With a wall: whoever stands against it from outside for a moment is let in |
| somebody joins later | health grows by `healthPerPlayer`, in the same share. It does not shrink again |
| one player gets all the attacks | after each attack it takes the nearest one, but rather another than before |
| the world is closed in the middle | phase, health, place, helpers and blocks are saved. It goes on after 50 ticks, with no attack running |
| far too strong weapons | health stops at the line of each phase until the change has been seen |
| arrows from outside, lava, golems | no damage (`onlyPlayersHurt`) |
| a tower, a hole | after two and a half seconds it takes an attack with `height` 16 or more |
| it is stuck | it takes a LEAP if it has one, else it goes back to its place |
| walls that stay in the world | each block is written down in the save before it is set. If the boss is gone and nobody knows why, they go after 10 seconds |
| boats, leads, portals, water, cobwebs, knockback | do nothing to it |

## By hand

**Without Python:** copy `kit/common`, the folder of your version, and with GeckoLib `kit/geckolib/<version>` into a package `boss` beside your mod class. Replace
`com.example.examplemod` by your package and `examplemod` by your mod id, also inside texts in quotation marks. Copy `kit/assets/examplemod` to `assets/<modid>`. In the constructor of the mod class:
`BossLoader.init(modBus);` with the mod's `IEventBus`. A boss is then: a class like the one in the comment of `BossMob`, a line in `Bosses` (the comment shows where), a line in `BossesClient`,
a block in `BossSettings`, textures, a loot table, names in `en_us.json`, and `models/item/NAME_spawn_egg.json` with parent `minecraft:item/template_spawn_egg`.

**MCreator:** the script puts the kit into `net.<modid>.boss`, outside the package MCreator writes, and its line into the user code block of the mod class. The boss is not an MCreator element then.
Add its names in the Localization editor, or they are lost with the next regeneration.

**Fabric 1.21.1, not tried:** `kit/common` with Mojang names fits except for `BossVersion`, `BossMobBase`, `BossDraw` (take those of NeoForge 1.21.1; `canBeLeashed` and the step height are the same).
To write: payload and receiver (`PayloadTypeRegistry`, `ClientPlayNetworking`), `ServerTickEvents.END_WORLD_TICK` for `BossArena.store(level).tick(level)`, `PlayerBlockBreakEvents.BEFORE`,
`ClientTickEvents`, `WorldRenderEvents.AFTER_ENTITIES` for `BossClient.render`, attributes with `FabricDefaultAttributeRegistry`. Mixins: `BossHealthOverlay` for the bar, `Camera` or `GameRenderer` for the shaking,
`Explosion` and `PistonBaseBlock` for the lent blocks, drops of `ADD_TAG` mobs.

**A renderer of your own** (a rope, a cloak that blows, a lantern that lights): extend `BossRenderer`, override `render`, call super, draw. Register it in `BossesClient` in place of `vanilla(...)`,
with the same two listeners. Only another model class: `vanilla(..., WormModel::new)`. On the client `boss.state()`, `boss.attack()`, `boss.age(partialTick)` say what runs and since when; the hit comes at `attack.aim + boss.settings().warn(attack)`.
Parts of the model: `getModel().root().getChild("body")`.

**Your code in an attack:** `onStart(boss)`, `onStrike(boss, place)` once for each mark with its middle, `onHit(boss, target)`. All on the server. Do not call `boss.fight().start(...)` in `onHit`:
the attack that is cut off gets no cooldown. Use `then` with `thenOnHit`.

## Add a shape, a pose, a pattern

- **Shape:** `BossZone.edge` (blocks to the border, below 0 outside), `way` (0 to 1 from start to end) and `bounds`. Painter, hits and packets then know it. Then a name in `BossSettings.Shape` and a line in `BossFight.zone`.
- **Pose:** three rows of twenty angles in `BossPose.KEYS`: wound up, hit, afterwards. The two arms never alike.
- **Pattern:** a text file with strokes for `scripts/draw_patterns.py --from`, its head says how. Or draw a tile in four greys (0, 85, 170, 255) and put it into `textures/boss/pattern/`.
