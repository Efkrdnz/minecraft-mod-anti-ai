# Attacks: the answers, and thirteen to copy

A fight is a set of questions. Write this table before you write settings, and show it to the user.

| Attack | Where it hits | The player's answer | Phase |
|---|---|---|---|

## Answers there are

| Answer | What asks for it |
|---|---|
| step back | ARC in front, `size` 5 to 7 |
| go behind it | ARC with 200 degrees or more; CIRCLE that lies `AHEAD` |
| step aside | LINE, CHARGE |
| stand between | several LINEs as a fan, `count = 3`, `degrees = 64`: leave gaps of 2 blocks where the player stands |
| keep moving | circles at `PLAYERS`, `count` 4 to 6 |
| run to it | CIRCLE with `inner = 4` and a big `size` |
| run away | CIRCLE at `SELF`, no `inner`, `warn` 34 or more |
| jump | `travel = 14`, `jump = true`: a wave that runs out along the ground |
| raise the shield | `shieldStuns = true`, short `warn` |
| use the arena | CHARGE with pillars: it breaks one and is stunned |
| step aside, or be dragged there | LINE with `chain`, `travel` and `pullTo` |
| choose whom to hit first | `adds` |
| leave this ground | `stay = 120`, `phaseEdge` |

Four to seven attacks, each from another row. The two basic ones in phase 1, everything new alone before it comes together with others (`then`).

## How far can a player get?

Walking 4.3 blocks a second, sprinting 5.6. People need about 8 ticks to react. So from a mark with `warn` ticks they get out if the way is shorter than
`(warn - 8) * 0.22` blocks walking, `* 0.28` sprinting. `warn = 20`: 2.6 and 3.4 blocks. `warn = 26`: 4 and 5. `warn = 34`: 5.7 and 7.3. Compare that with the way to the
nearest border from where a player usually stands, not with `size`. In a wide CIRCLE that lies `AHEAD` a player close to the boss is near the border, so the way is short.

`scripts/check_fight.py PATH_TO_MOD NAME` counts this for every attack out of your settings, and finds distances with too few attacks, towers that are safe, and attacks that
look or sound alike. Run it after each change of the settings.

## To copy

All go inside the block of the boss. Fields that are left out keep the values of `Attack` in the same file.

```java
attack("sweep", new Attack() {{ shape = Shape.ARC; size = 5.5f; degrees = 140; warn = 16; recover = 22; cooldown = 50; maxRange = 5; damage = 8; knockback = 1.5f;
    pose = "sweep"; pieces = ""; soundWarn = "minecraft:entity.iron_golem.attack"; soundHit = "minecraft:entity.player.attack.sweep"; pitchHit = 0.5f; }});

attack("slam", new Attack() {{ at = At.AHEAD; ahead = 4; size = 4.5f; aim = 10; warn = 22; recover = 40; maxRange = 7; damage = 13; lift = 0.45f; pose = "raise"; piecesMany = 0.6f; }});

attack("wave", new Attack() {{ size = 13; inner = 1.5f; warn = 22; travel = 16; jump = true; recover = 36; cooldown = 180; maxRange = 12; damage = 9; lift = 0.5f;
    pose = "stomp"; piecesHigh = 0.8f; piecesMany = 0.5f; soundWarn = "minecraft:entity.hoglin.angry"; }});

attack("rain", new Attack() {{ at = At.PLAYERS; size = 1.9f; count = 5; every = 4; height = 16; aim = 6; warn = 26; recover = 20; cooldown = 160; minRange = 3; maxRange = 24;
    damage = 8; knockback = 0.4f; pose = "point"; falls = "minecraft:magma_block"; soundWarn = "minecraft:block.bell.resonate"; }});

attack("boulders", new Attack() {{ at = At.PLAYERS; size = 2.2f; count = 3; every = 6; height = 16; aim = 10; warn = 28; recover = 24; cooldown = 140; minRange = 4; maxRange = 24;
    damage = 9; pose = "throw"; thrown = "minecraft:cobblestone"; pieces = "minecraft:cobblestone"; soundWarn = "minecraft:entity.ravager.celebrate"; }});

attack("fan", new Attack() {{ shape = Shape.LINE; size = 14; width = 2.4f; count = 3; degrees = 64; aim = 4; warn = 18; travel = 9; recover = 34; cooldown = 120; minRange = 3; maxRange = 14;
    damage = 10; pose = "stomp"; pieces = "minecraft:pointed_dripstone"; piecesHigh = 1.6f; piecesMany = 0.75f;
    soundWarn = "minecraft:block.grindstone.use"; }});

attack("charge", new Attack() {{ shape = Shape.LINE; move = Move.CHARGE; size = 18; width = 3.4f; aim = 12; warn = 20; recover = 36; cooldown = 180; minRange = 5; maxRange = 22;
    damage = 12; knockback = 2; pose = "charge"; soundWarn = "minecraft:entity.ravager.roar"; }});

attack("leap", new Attack() {{ move = Move.LEAP; size = 5; warn = 26; recover = 34; cooldown = 160; minRange = 5; maxRange = 24; damage = 13; pose = "leap"; piecesMany = 0.6f;
    soundWarn = "minecraft:entity.goat.screaming.prepare_ram"; pitchWarn = 0.5f; }});

attack("nova", new Attack() {{ size = 14; inner = 4; warn = 34; travel = 8; recover = 40; cooldown = 260; maxRange = 16; damage = 12; pose = "roar";
    soundWarn = "minecraft:entity.warden.sonic_charge"; }});

attack("bash", new Attack() {{ shape = Shape.LINE; size = 4.5f; width = 3; aim = 6; warn = 12; recover = 26; cooldown = 70; maxRange = 3.5f; damage = 7; shieldStuns = true;
    pose = "throw"; pieces = ""; soundWarn = "minecraft:entity.vindicator.ambient"; soundHit = "minecraft:item.shield.block"; }});

attack("puddles", new Attack() {{ at = At.ARENA; size = 2.5f; count = 5; every = 3; warn = 24; stay = 140; recover = 16; cooldown = 300; maxRange = 24; damage = 5; stayDamage = 3; fireTicks = 40;
    pose = "point"; pattern = "embers"; pieces = ""; falls = "minecraft:magma_block"; soundWarn = "minecraft:item.firecharge.use"; }});

attack("call", new Attack() {{ at = At.ARENA; size = 1.2f; count = 2; every = 6; warn = 30; recover = 20; cooldown = 500; maxRange = 24; damage = 0; adds = "minecraft:husk"; maxAdds = 2;
    pose = "point"; pattern = "runes"; soundWarn = "minecraft:entity.evoker.prepare_summon"; }});

attack("hook", new Attack() {{ shape = Shape.LINE; size = 14; width = 2.4f; aim = 10; warn = 20; travel = 5; recover = 36; cooldown = 200; minRange = 4; maxRange = 14; damage = 4;
    pullTo = 3; chain = "minecraft:chain"; thrown = "minecraft:iron_block"; then = "slam"; thenOnHit = true; pose = "throw"; pieces = ""; soundWarn = "minecraft:block.chain.place"; }});
```

**Strings.** `then = "slam"` starts the next attack at once, hit or not, so `recover` of the first one does not count. `thenOnHit = true`: only if somebody was hit, else it stands
open for `recover`. `thenFrom = 2`: only from phase 2 on. The next one still has its own `aim` and `warn`, so it stays fair.
Two in a row are enough. Do not make a ring of them: the kit stops it only after five.

**Weights.** Attacks that hurt most come least: `cooldown` 160 and more. `weight = 2` for the basic ones.

**Range.** `minRange` and `maxRange` are measured from the edge of the body to the target. Up to 7 blocks at least two attacks must be possible, in every phase, or one
repeats. Farther away one is enough: it walks closer meanwhile. Two at opposite edges are `2 * arenaRadius` apart, so the one for far away needs `maxRange = 32`.

**Poses.** `raise`: both arms up, down in front. `sweep`: right arm from side to side. `throw`: right arm over the shoulder. `point`: left arm up. `stomp`: right foot.
`charge`: head down, runs. `leap`: crouches. `roar`: chest out, both arms aside. So a weapon or a thick arm belongs on the right. `charge` and `leap` also work without the `move`,
as a crouch. More than eight attacks need a pose of their own: `how-it-works.md`.

**Helpers.** `adds` takes any mob id. Zombies, skeletons, strays, drowned burn in the sun, husks do not. One of its own: `install.py PATH_TO_MOD --helper sporeling --size 0.6 0.8`,
then its body as for a boss, and `adds = "MODID:sporeling"`. Health, damage, speed: its `Helper` in `BossSettings.java`. It moves the same bones, each only if it is there, also four to eight legs (`model.md`); without legs it hops.
With `maxAdds` of them alive, an attack that does nothing but call is left out.

**Damage against iron armor on Normal:** light 7 to 9, heavy 12 to 15. Nothing kills from full health.

## Checks

- Nobody moves and everybody dies? Good. Somebody who only runs in circles is never hit? Add one that aims where they are, `PLAYERS`.
- Two marks at the same time: is there ground without a mark that can be reached?
- Read the poses: no two attacks with the same `pose` and nearly the same `aim`, or the first ticks look alike.
