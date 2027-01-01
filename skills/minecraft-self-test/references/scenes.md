# Scenes

`selftest/scenes.txt` in the mod's folder. One word per line says what happens, in order. `#` starts a comment. The file is read when the game runs: a changed scene needs no new build.

The stage: a flat world at noon, the player in the middle, looking along +z, creative mode, nothing else there. Every scene starts from it again, so scenes do not touch each other. What the mod itself keeps running, such as a show that a key started, does go on: if pictures show the effect of another unit, play that scene alone with `--only`.

```
scene wand_bolt
  say The Cinder Wand throws a bolt that scorches
  hold cinder_wand
  target husk 7
  camera side
  film 50
  wait 4
  use
  wait 44
  expect hurt 5
  expect effect cinderlab:scorched
  expect sound cinderlab:wand_cast
```

Names without a colon are looked up in the mod first, then in `minecraft:`.

## Setting up

| Line | What it does |
|---|---|
| `scene NAME` | begins a scene |
| `say TEXT` | a line on the card in front of the film. Up to four |
| `hold ITEM`, `offhand ITEM`, `wear ITEM`, `bag ITEM COUNT` | main hand, other hand, armor slot, somewhere in the inventory (ammunition) |
| `target MOB DISTANCE [health N] [ai]` | a mob straight ahead, without a will of its own unless `ai` stands there. 200 health if nothing is said |
| `do COMMAND` | any command, as an operator. `do effect give @s speed 30`, `do mymod setlevel @s 5`, `do setblock ~ ~ ~4 mymod:altar`. A command that fails is an error |
| `call server\|client CLASS.METHOD` | a static method of the mod, without arguments or with the player as its only one. For a state no command can set |
| `at X Y Z` | go there. 0 0 0 is the middle of the floor |
| `hungry` | six points of food left, so that food can be eaten in `survival` |
| `survival`, `creative` | game mode. Hunger, ammunition, durability and damage need `survival` |

## Acting

| Line | What it does |
|---|---|
| `use [TICKS]` | right click, held so long. For a bow or a charged staff: `use 25` |
| `use down`, `use up` | hold and let go, for what has to be seen while it is held |
| `mine [TICKS]` | holds the left button on the block under the crosshair. `look block 0 0 2` first |
| `click SLOT [right\|shift]` | a slot of the open menu, counted from 0 as in the menu's code |
| `press X Y` | a click into the open screen, in GUI pixels from its middle: a button |
| `attack`, `crit`, `charge` | left click; jump and hit in the fall; wait until the attack bar is full |
| `key NAME [TICKS]` | presses a key mapping by its name, `key.mymod.dash` or only `dash`, also when it has no key |
| `look target`, `look block X Y Z`, `look YAW PITCH` | turn. 0 0 looks along +z, pitch 90 is straight down |
| `sneak`, `sneak off`, `sprint`, `sprint off`, `jump`, `walk forward\|back\|left\|right TICKS` | moving |
| `wait TICKS` | 20 ticks are a second |
| `close` | closes a screen |

## Looking

| Line | What it does |
|---|---|
| `camera eyes\|behind\|side\|front\|close\|far` | where the picture is taken from. `side` is best for projectiles, dashes and slashes, `front` for what sits on the player, `far` for domains |
| `camera RIGHT UP AHEAD LOOK_AHEAD LOOK_UP` | a camera of your own, in blocks from the player's feet |
| `film TICKS [1\|2\|4]` | films from now on, with 2 pictures a tick if nothing is said. The scene goes on meanwhile. The game is slowed down so that no tick is missed; effects that run on the real clock and not on ticks look too fast then |
| `picture NAME` | one large picture |

Set the camera before `film`, and leave 3 or 4 ticks before the action. A second `camera` and `film` in the same scene shows the same thing from another side. The camera stays where it was put and does not follow: for a long dash take `far`, or stand further back with `at`.

A hit reaches 3 blocks: `target husk 2` and `look target` before `attack`. HUD: `survival`, camera `eyes`, `picture hud`; the other cameras hide it.

## Expecting

Measured from the start of the scene, or from the last `target` line. `not` turns each around: `expect not hurt`.

| Line | True when |
|---|---|
| `expect drawn [PERCENT]` | so much of the picture changed at some moment (0.2 if nothing is said) |
| `expect hurt [N]`, `expect dead`, `expect fire`, `expect pushed [BLOCKS]` | about the target |
| `expect effect ID`, `expect gives ID` | the target has the effect; the player has it |
| `expect moved [BLOCKS]`, `expect wounded [N]` | the player: went so far, lost so much health |
| `expect sound ID`, `expect particles [N]`, `expect entity ID` | played, seen, spawned |
| `expect cooldown`, `expect screen CLASSNAME`, `expect text WORDS` | the held item's; a screen was open; in the chat or above the hotbar |
| `expect block ID X Y Z`, `expect item ID [COUNT]` | in the world, from the middle of the floor; in the inventory |

Write what the feature promises, not what the code does now. An `expect` that you change until it passes tests nothing.
