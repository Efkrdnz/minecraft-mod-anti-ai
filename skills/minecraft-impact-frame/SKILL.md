---
name: minecraft-impact-frame
description: "Ready impact frame for Minecraft mods: heavy hit, crit or finisher with contrast pages, freeze frame, hit-stop, shake, sound. Use to add one, or to make it harder, shorter, red, less shaky, only on crits."
---

# Impact frame

One heavy hit, sixteen parts on one clock: wind-up, silence, cut, still picture with a dark and a light page, hit-stop, shake, FOV, blur,
colour split, ring, push, stretch, follow-through, loose parts, layered sound. It is a finished kit. Do not write it again: install it,
then change numbers in **one file**, `ImpactSettings.java`. `preview/impact_frame.png` shows it in the running game, after a swing and with
the orange slash of `minecraft-slash-vfx`. The kit draws no slash of its own, only the trail of the blade.

Forge 1.20.1 and NeoForge 1.21.1. No other mod or skill is needed. Fabric: see the end.

## Add it

**1. Install.** The folder is the one with `build.gradle`:

```
python SKILL_FOLDER/scripts/install.py PATH_TO_MOD
```

It copies the Java into `<mod package>/impact`, the two shaders, the sounds and their subtitles into the mod's assets, puts the mod id and
package in, and adds one line to the constructor of the `@Mod` class. It never overwrites an `ImpactSettings.java` that is there. Read
what it prints: a line with `DO BY HAND` is yours. Without Python: "By hand" in `references/how-it-works.md`. In an MCreator workspace the Java goes to
`net.<modid>.impact`, outside the package that MCreator writes; run the script again if a regeneration drops the sounds.

**2. Say what starts it.** Pick one row, or several:

| Wanted on | Do |
|---|---|
| every vanilla crit | nothing, it is on: `ON_CRIT = HEAVY` |
| crits of one weapon only ("my sword's crit") | `CRIT_WEAPONS = Set.of("modid:item_id")`, with the id the item is registered under |
| kills | `ON_KILL = FINISHER`, for one weapon `KILL_WEAPONS`. Melee only, no arrows, and without pages if another one was less than a second ago, so often right after a crit: tell them. It holds 4 ticks longer than `HEAVY` |
| every hit, every third hit | `ON_EVERY_HIT = LIGHT` or `SMALL`, `HIT_EVERY = 3`, for one weapon `HIT_WEAPONS`. `SMALL` has the pages, `LIGHT` has none. A sweep counts once, and 2 seconds without a hit start the count again (`HIT_PAUSE_TICKS`) |
| an ability or attack of the mod | `ImpactFrame.swing(player, ImpactSettings.HEAVY, damage)` in its server code, see below. Then set `ON_CRIT = null`, unless crits should have it too |
| the same, and it burns, poisons, slows | `ImpactFrame.swing(player, ImpactSettings.HEAVY, damage, target -> { ... })`: runs for each target it hurt |
| the same, with its own hit test | `ImpactFrame.swing(player, ImpactSettings.HEAVY, who -> { ... })`, and in there `ImpactFrame.hit(who, target, ImpactSettings.HEAVY)` for each target it hurts |
| a hit the mod has just dealt, also a crit of its own | `ImpactFrame.hit(player, target, ImpactSettings.HEAVY)` right after `target.hurt(...)` returned true |

A vanilla crit is known only when it lands, so it has no wind-up, no swing sound and no silence. For those use `swing`: right click on an item, 5 seconds cooldown:

```java
@Override
public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);      // the kit draws the main hand
    float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2;
    if (!level.isClientSide && ImpactFrame.swing(player, ImpactSettings.HEAVY, damage)) {   // false: still in the last one
        player.getCooldowns().addCooldown(this, 100);
    }
    return InteractionResultHolder.consume(stack);                                          // success would swing the arm once more
}
```

`damage` is a plain number: Sharpness and Fire Aspect are not in it. For durability, or anything that happens once per blow, use
`swing(player, s, who -> { int hurt = ImpactFrame.strike(who, s, damage, target -> { ... }); ... })`. The move is a slanted cut from the right shoulder. There is no overhead slam; say so if they
asked for one, or draw the poses at the end of `ImpactSettings` anew.

**3. Build, then try it.** A crit: hit a mob with that weapon while you fall. The rest: `/impactframe heavy` swings at what stands in front of you, for 1 damage, with
cheats on. It ignores what starts the effect and knows nothing of your poison or counts. `TEST_COMMAND = false` before a release.

**Nothing happens?** The hit did no damage: vanilla lets a target that was hurt within the last 10 ticks take none from an equal or weaker hit. Or it was no crit: fall, full attack
charge, no sprint. Or another weapon than in `CRIT_WEAPONS`. Poison does nothing to zombies, husks, skeletons and other undead: try it on a pig, or use wither.

## Change it

Everything is in `ImpactSettings.java`. The fields hold the values of `HEAVY`. `LIGHT`, `SMALL` and `FINISHER` are made from them (`power *= 1.4f`), so a change to a
field reaches them too, except where one has its own value: `FINISHER` has its own `accent` and `ink`, `LIGHT` and `SMALL` their own `pageTicks` and `hitstopTicks`. First look which strength the hit in question uses, then edit there. The numbers below are for the fields as they come; if one was
changed before, go on from what stands there.

| They say | Change |
|---|---|
| harder, stronger, more weight | `power` times 1.3, `knockback` plus 0.3. Not `hitstopTicks`: it holds the player as well. Or use `FINISHER` for this hit. None of it is damage |
| softer, less extreme | `power` times 0.6. Or use `SMALL` |
| shorter, faster, "it blocks me too long" | `hitstopTicks` 4, `pageTicks` 2; with `swing` also `windUpTicks` 4 |
| longer, more dramatic | two ticks more on `hitstopTicks`, one on `pageTicks`, three on `windUpTicks`. More than 10, 5 and 9 feels like lag |
| less shake | half of `shakeDegrees` and `rollDegrees`. Both are multiplied by `power` |
| the shaking makes me sick or dizzy, no shake | `shake = false`, `leanDegrees = 0`, `fovKick = false`, `zoomLight = 1`. Still too much: `shockwave = false`, `blur = false` |
| red, blue, another colour | `accent` and `ink`, the dark ground of the pages, or it is hard to see. Red `0xDB211F`, `0x2B0608`. Blue `0x3D7BFF`, `0x06122E`. Green `0x4FBF3A`, `0x08200C`. The light page stays cream; tint `paper` as well (blue `0xD6E4F5`, red `0xF2D9D3`) if all of it should be in that colour. The colour of kills is in `FINISHER`; delete its `accent` and `ink` and it has the one of the crit |
| no flash, my eyes | for one player: the game's own option Hide Lightning Flashes, the kit obeys it. For all: `pages = false`. The picture still stands, but the colour is then only on the blade: tell them |
| a softer flash | `paper = 0x8C8778` |
| more or fewer lines | `lines` 1.6, 0.4, 0. They stand on the two pages. The streaks right after them are `blur` |
| no blur, no colour fringes, no ring | `blur`, `colorSplit`, `shockwave` = false |
| no zoom | `fovKick = false`, `zoomLight = 1` |
| do not stop my player | `hitstop = false`, and `freeze = false` for the picture |
| `LIGHT` flashes in the accent colour | its blade is coloured for one tick: `freeze = false` in `LIGHT` |
| no push, more push | `knockback` 0, 1.5 |
| quieter, louder | `volume` 0.6, far too loud 0.35, louder 1.3. Vanilla's hit and crit sounds play on top and are not in it |
| another sound on it | in the strength that gets it: `soundRing` and `volumeRing` (metal, one tick later) to add a colour, `soundBody` and `volumeBody` to change the thud. Any id, `""` for none. An anvil: `"minecraft:block.anvil.land"`, 0.5 |
| no silence before it | `silence = false` |
| only on crits, only this sword, not so often | `ON_EVERY_HIT = null`, `ON_KILL = null`, `CRIT_WEAPONS` |
| a different one for each weapon or ability | add a strength (below) and pass it to `swing` or `hit` |
| also when a boss hits the player | `onTargetsScreen = true` in the strength the boss uses |

A strength of your own, beside the others in the same file:

```java
public static final ImpactSettings FROST = add("frost", new ImpactSettings() {{
    accent = 0x4FB4E0;
    hitstopTicks = 8;
}});
```

If a request fits no field, read `references/how-it-works.md` first, then change the kit's code. Put a new number into `ImpactSettings`, not into the class that uses it.

## Keep

- **Few hits.** If every hit is heavy, none is. `HEAVY` on crits and abilities, `LIGHT` for what comes often.
- **`flashGapTicks` stays at 20 or more**, and the kit keeps obeying Hide Lightning Flashes, Distortion Effects and FOV Effects. A second blow within a second comes without pages, whichever was first.
- **Damage stays on the server.** The kit only shows what the server says.
- With slashes from `minecraft-slash-vfx` or your own effects: do not make them older while `ImpactClock.holdsEffects()` is true (client), or they run on through the hit-stop.
- The leads that `minecraft-ai-tells-audit` finds in the kit's own files (a sine, GL calls, shader lines) are meant to be there.
- One impact frame per hit: remove an older `ScreenShaders.impactFrame`, shake or hit-stop from the same attack.

## What was tried

**Seen in the real game on 2026-12-30**, NeoForge 21.1.269 (1.21.1) and Forge 47.4.0 (1.20.1), in two small mods that the installer had set up: both compile and load the shaders.
A vanilla crit with one weapon only, a kill, a right-click `swing` with its own damage and poison, every third hit, all four strengths, no pages under Hide Lightning
Flashes, left-handed, the nod of a mob's head, and six settings changed one after the other. A dedicated server starts with it.

**Not tried:** a real graphics card (it ran on a software renderer), a shader pack, a second player or anyone joined to a dedicated server, night, `onTargetsScreen`, a real MCreator workspace. One
later change, a swing that lands together with the red of the hurt target and not up to a tick after it, was seen on Forge only. The shock ring leans to the side the blow goes to since 2027-01-01; that one line ran in the game in `minecraft-ability-kits`, not here. Tell the user what applies to them.

**Fabric 1.21.1 has no ready wiring and nothing was tried there.** `kit/common` should fit; camera, FOV, hand and bodies need mixins: `references/how-it-works.md`.

## Files

- `scripts/install.py`: puts the kit into a mod. `--dry-run` only says what it would do. `scripts/make_sounds.py`: how the sounds were made.
- `kit/common`, `kit/forge-1.20.1`, `kit/neoforge-1.21.1`, `kit/assets`: the kit. `references/how-it-works.md`: the clock, the masks, the wiring, installing by hand, Fabric.

## See also

- `minecraft-effect-editor`: a window in the game with a slider for every field of `ImpactSettings`. `minecraft-ability-kits`: a beam, dash, charge or domain with the same kind of release. Do not start both from one hit.
- `minecraft-slash-vfx`: the slash that belongs to the swing. `minecraft-game-feel`: timing of all the other hits.
- `minecraft-shader-vfx`: other screen effects, among them a smaller impact accent. `minecraft-terms-combat-feel`: the words for each part.
