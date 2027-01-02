---
name: minecraft-ability-kits
description: "Ready abilities for Minecraft mods: beam or laser, dash, charged blow, domain. Use to put one on an item or key, or to make it longer, red, stronger, quieter, less shaky."
---

# Ability kits

Four finished abilities on one clock, one sync and one installer. Each has a wind-up, a release and an aftermath, with damage, cooldown, sound, a hand and body that
move, and a picture that every player near it sees. Take one, or several. Do not write them again: install, then change numbers in **one file per ability**.
`preview/abilities.png` shows all four in the running game.

| Name | What it is | Settings file |
|---|---|---|
| `beam` | gathers at the hand, then a ray that follows the view, goes through everybody and ends in a last push | `BeamSettings` (`BEAM`, `RAY` for a gun or wand, `LOADED` for a charge) |
| `dash` | a crouch and a leap through everybody in the way; they stand still, then all cuts open at once | `DashSettings` (`DASH`, `DODGE` without damage) |
| `charge` | hold the button, three stages in 2.3 seconds, let go: a wall of force runs ahead. A tap gives stage 1, and 3 seconds after the full stage it goes off by itself. Or it loads another ability | `ChargeSettings` (`CHARGE`, `JAB`) |
| `domain` | a black lake under a broken moon closes round the caster, holds enemies in, also who walks in later, and strikes them on a beat | `DomainSettings` (`DOMAIN`) |

Forge 1.20.1 and NeoForge 1.21.1. No other mod or skill is needed. Fabric: see the end.

## Add it

"Add a beam ability to my staff, blue" is these three steps.

**1. Install.** The folder is the one with `build.gradle`:

```
python SKILL_FOLDER/scripts/install.py PATH_TO_MOD beam
```

Name the abilities that are wanted: `beam dash charge domain`, or `all`. It copies the Java into `<mod package>/ability`, shaders, pictures and sounds into the mod's
assets, puts the mod id and package in, and adds one line to the constructor of the `@Mod` class. Run it again to add another one later: a settings file that is there is never
overwritten, every other file of the kit is written anew. Read what it prints: a line with `DO BY HAND` is yours. Without Python: "By hand" in `references/how-it-works.md`. In an MCreator workspace the
Java goes to `net.<modid>.ability`, outside the package that MCreator writes; run the script again if a regeneration drops the sounds.

**2. Say what starts it**, at the end of the settings file. The item or key needs no code of its own:

```java
public static final Map<String, BeamSettings> ON_RIGHT_CLICK = Map.of("mymod:staff", BEAM);   // the id the item is registered under
public static final Map<String, BeamSettings> ON_SNEAK_RIGHT_CLICK = Map.of();                 // the same while sneaking
public static final Map<String, BeamSettings> ON_KEY = Map.of("r", BEAM);                     // a key. Players find it under Controls
public static final Set<String> KEY_ITEMS = Set.of("mymod:staff");                            // the key only with this in the main hand
```

| Wanted on | Do |
|---|---|
| right click with an item, also a vanilla one (`minecraft:blaze_rod`) | `ON_RIGHT_CLICK`. What the item did on right click before is replaced |
| two abilities on one item | one in `ON_RIGHT_CLICK`, the other in `ON_SNEAK_RIGHT_CLICK` of its own file. The item then shows no cooldown, but each ability keeps its own |
| a key, always or with one item only | `ON_KEY`, `KEY_ITEMS` |
| and it burns, poisons, slows who it hits | `fireSeconds = 4`, `effects = {"minecraft:poison 5 1"}`: id, seconds, level. Undead and spiders are immune to poison: tell them, wither works on more |
| combos, a boss, a spell book, a kill | in the mod's server code: `Ability.cast(player, BeamSettings.BEAM)`. False: still cooling down, or in another cast. Any `LivingEntity` can cast. Cast from code, a charge loads fully and goes off by itself, and the item shows no cooldown |
| the same, and something else happens to each target | `Ability.cast(player, BeamSettings.BEAM, target -> { ... })`, for example from `use` of the item's class. That item must not stand in `ON_RIGHT_CLICK` too: the kit takes the click first |
| only with enough mana, XP, level, a skill | `Ability.allowed`, see below |
| hold to charge, then a beam, stronger the longer it is held | install `charge` and `beam`, put the charge on the item, and in `ChargeSettings`: `then = BeamSettings.LOADED`. See below |

**3. Set the colour**, build, and try it: `/ability beam`, with cheats on, casts at once and without a cooldown. `TEST_COMMAND = false` in `AbilityKits.java` before a release.
A charge from this command loads fully and goes off by itself. The command still asks `Ability.allowed`.

**Nothing happens?** The id in `ON_RIGHT_CLICK` is not the one the item is registered under (`F3` + `H` shows it). It is still cooling down: the item shows that. `Ability.allowed`
said no: the player gets no message for it. The other hand holds something that uses the click first. Friends, own pets, and players with PvP off are never hit.

## Change it

One colour is enough: `color`. Dark edge, light and hot shade are made from it, pages and shader-pack pictures too. The strengths further down in a file
(`RAY`, `DODGE`, `JAB`, `LOADED`) are made from the fields, so a change to a field reaches them as well, unless one has its own value. So first look what stands
between the `{{ }}` of the strength in question (`RAY` has its own damage, times, `power`, `volume`, `walk`), and change it there. And after a change for one item look at the other strengths in use: a beam that now burns makes `RAY` burn too. `float` fields need an `f` behind a decimal (`5.3f`), `double` fields do not. What they asked for "everything" also goes for an ability you install later; what they said of their eyes or stomach goes for all of them.

| They say | Change |
|---|---|
| red, blue, green, gold, purple | `color`: red `0xE0302A`, blue `0x3D7BFF`, green `0x43B649`, gold `0xF0A92E`, purple `0x9A4DF0`, ice `0x7CCBF2`, white `0xE8E8F0`. The beam comes blue, the dash green, the charge orange, the domain purple. Dark: the same colour at half its light (green `0x1F7A38`), in the domain also `night = 0.75f` |
| black, two colours, "not like that" | `shades`, exactly five, darkest first; `color` no longer counts then. Black with red: `{0x0A0608, 0x2A0A12, 0x5A0E1C, 0xD8283A, 0xFFE3DC}`. Black and white: `{0x0A0A0D, 0x2E2E33, 0x85858C, 0xDCDCE2, 0xFFFFFF}`, with `colorSplit = false` |
| stronger | `damage`, `lastDamage` times 1.3, "a bit" 1.15, "much" 2. If they mean how it feels: `power` times 1.3 and `lastPush` / `knockback` / `thrown` plus 0.3. Unclear: do both and say so |
| weaker, less extreme | damage times 0.7. `power` times 0.6 takes a good part of the noise off the screen |
| longer | beam: "a longer beam" is `length` times 1.5, up to 48 blocks; "fires longer" is `fireTicks` times 1.5, which also means more hits. Dash: `distance`, and `dashTicks` plus 1 for every 3 blocks. Domain: `lastsTicks`. Say which one you took |
| bigger, thicker | beam `width`, charge `width` and `reach`, dash `width`, times 1.4. Domain: `radius` 15, more looks empty |
| faster, no waiting | `windUpTicks` 6 for the beam, 1 for the dash. Under 6 the beam loses its weight: tell them |
| more often, less often | `cooldownTicks`, 20 = 1 second |
| ignores armor | `armor = false` |
| does not go through mobs | `pierce = false` (beam) |
| less shake | half of every field under "weight" that ends in `Degrees`, in each ability they use. If they also say dizzy, take the next row |
| I get dizzy, it makes me sick | `shake = false`, `fovKick = false`, `blur = false`, `colorSplit = false`, `shockwave = false`. `shake` covers leaning, rolling and rumbling as well. For one player: the game's own options Distortion Effects and FOV Effects |
| no flash, my eyes | `pages = false`, for the charge `pagesFrom = 4`. Then the star too: `flash = false`, and for the dash the bright lines: `rush = 0`. For one player: the game's option Hide Lightning Flashes takes the pages away |
| more lines, fewer lines | `lines` 1.6, 0.4, 0. During the dash itself: `rush` |
| no lines, cracks, sparks, reeds ... | the switches under "parts of the picture" |
| I cannot move | `walk` 1, for the beam also `turnDegrees` 20 and `recoil` 0 |
| quieter, louder | `volume` times 0.5, times 1.3 |
| another sound | the `sound...` field: any id, `""` for none |
| two items with the same ability in other colours | add a strength (below), one for each item |
| the same, but small and quick for another item | `RAY`, `DODGE` or `JAB` on that item, with its colour between their `{{ }}`. Per second they hurt about as much as the great ones; "weak" is `damage` times 0.6 more |
| the domain lets people out | `holdsIn = false` |

A strength of your own, beside the others in the same file. Its name must be new, also among the other abilities:

```java
public static final BeamSettings FIRE = add("fire", new BeamSettings() {{
    color = 0xFF6A1F;
    fireSeconds = 4;
    lastPush = 2.2;
}});
```

Then `ON_RIGHT_CLICK = Map.of("mymod:staff", BEAM, "mymod:fire_staff", FIRE)`.

**A charge that loads a beam:** `then = BeamSettings.LOADED`, and the same `color` in both files. `thenStrength` holds the factors for a tap, the middle stage and full: damage, push and thickness. Only
the charge's `cooldownTicks` counts then. It comes with 60, 3 seconds: little for a full beam, so ask or set 120 and say so.

**A cost or a condition:** once, in the constructor of the mod class. It is asked last, for every ability and every caster, mobs too:

```java
// imports: <package>.ability.Ability and .BeamSettings, net.minecraft.world.entity.player.Player, net.minecraft.network.chat.Component
Ability.allowed = (caster, ability) -> {
    if (!(ability instanceof BeamSettings) || !(caster instanceof Player player)) return true;
    if (Ability.payXp(player, 20)) return true;                      // points, not levels. Free in creative mode
    player.displayClientMessage(Component.translatable("message.mymod.no_xp"), true);
    return false;
};
```

For mana take it in there instead. Nothing is taken when the ability is still cooling down.

If a request fits no field, read `references/how-it-works.md` first, then change the kit's code, and say that the next run of `install.py` writes it anew. Put a new number into the settings file, not into the class that uses it. For a new
look of the domain, give it **its own idea in one sentence** first and then change `ability_sky.fsh` and `ability_water.fsh`. Do not rebuild a place, a move or a name from a series.

## Keep

- **Damage, pushes and cooldown stay on the server.** The client only shows what the server says.
- **At most one pair of pages a second**, and none under Hide Lightning Flashes. It is built in; do not work round it.
- One great ability on an item is enough. For what is used all the time take `RAY`, `DODGE` or `JAB`: they have no pages.
- With `minecraft-impact-frame` in the same mod: both can stay, but do not start both from one hit.
- The leads that `minecraft-ai-tells-audit` finds in the kit's own files (a sine, GL calls, shader lines) are meant to be there.

## What was tried

**Seen in the real game on 2026-12-30**, NeoForge 21.1.269 (1.21.1) and Forge 47.4.0 (1.20.1), in small mods that the installer had set up. Both compile, load all shaders and draw all four abilities the same way.
On NeoForge they were filmed from the caster's eyes and from outside, with the pictures for shader packs forced on, by a key, and cast by a mob at the player, which is what others see. On the game's own test server,
without a client, tests on both loaders check damage, cooldown, distance, a tap, a loaded beam, fire and effects, that nobody leaves the domain, and that a beam ends with its caster. A dash also hits when the client hangs in the middle of it, as with a slow connection.

**Not tried:** a real graphics card (it ran on a software renderer), a real shader pack, a second player on a network, left-handed players, uneven ground, night, a real MCreator workspace. Tell the user what applies to them.

**Fabric 1.21.1 has no ready wiring and nothing was tried there.** `kit/common` and the abilities should fit; camera, FOV, hand and bodies need mixins: `references/how-it-works.md`.

## Files

- `scripts/install.py`: puts abilities into a mod. `--dry-run` only says what it would do.
- `scripts/bake_sheets.py`: draws the pictures for shader packs again after a change to a shader. `scripts/make_sounds.py`: how the sounds were made.
- `kit/common`, `kit/beam`, `kit/dash`, `kit/charge`, `kit/domain`, `kit/forge-1.20.1`, `kit/neoforge-1.21.1`, `kit/assets`, `kit/parts.json`: the kit.
- `references/how-it-works.md`: the clock, the sync, the layers of each ability, the shader-pack way, installing by hand, a new ability, Fabric.

## See also

- `minecraft-effect-editor`: a window in the game with sliders for these settings files. `minecraft-self-test`: films the abilities in the running game. `minecraft-boss-kit`: a boss can cast them, `Ability.cast(boss, ...)` in `onStart` of an attack. Not played together yet: fit `warn` and the mark to the wind-up and length of the ability.
- `minecraft-impact-frame`: one heavy melee hit. `minecraft-slash-vfx`: sword slashes. `minecraft-shader-vfx`: single effects to build something else from.
- `minecraft-overlay-art`: what the caster sees on the whole screen while a domain or charge lasts.
- `minecraft-game-feel`, `minecraft-sound-design`: the rules behind the timing and the sounds.
