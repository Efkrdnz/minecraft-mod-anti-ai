---
name: minecraft-effect-editor
description: "Ready in-game editor for Minecraft mods: sliders for an effect's color, duration, shake with replay and save to the mod, and a screen where players draw their own sword slash."
---

# Effect editor

Two screens, one kit. Do not write them again: install the kit.

- **The sliders (K).** Every `<Something>Settings` class of the mod becomes a window: a line for each number, switch, colour and sound, a tab for each strength, Replay to
  see it at once on a husk, Save to write it into the Java file. `ImpactSettings` of `minecraft-impact-frame` works with no change to it. This is for whoever makes the mod.
- **The drawing screen (J).** The player draws a slash on a strip of 128 x 24 pixels, picks a body and an edge colour, sees it bent and turning beside the strip, sets arc,
  thickness, size and tilt, and puts it on the sword in the hand. From then on that sword cuts with it, and everybody sees it. This is for players.

`preview/effect_editor.png` and `preview/slash_drawing.png` show both in the running game. Forge 1.20.1 and NeoForge 1.21.1 (from about October 2024 on, tried with 21.1.269). No other mod is needed. Fabric: see the end.

## Add it

**1. Install.** The folder is the one with `build.gradle`:

```
python SKILL_FOLDER/scripts/install.py PATH_TO_MOD --only editor
```

| They asked for | Option |
|---|---|
| tuning their own effects | `--only editor` |
| players drawing slashes | `--only slash`. Also for a mod that is about to be released |
| both | neither |

The option sets the two switches in `EditorSetup.java` (`EDITOR`, `SLASH`); the files of both are copied. A screen they did not ask for stays off. The other one later: its switch in that file.

It copies the Java into `<mod package>/editor`, the texture, five ready slashes and the texts into the mod's assets, puts the mod id and package in, adds one line to the
constructor of the `@Mod` class and one block to `build.gradle` (the settings classes go into the jar as text too, for their comments). Run again, it keeps
`EditorSetup.java`, `SlashSettings.java`, the texture and the slashes that are there, and replaces every other Java file of the kit. Read what it prints: a line with
`DO BY HAND` is yours. Without Python: "By hand" in `references/how-it-works.md`.

**2. Is there something to tune?** The script ends with the settings classes it found.

| The mod has | Do |
|---|---|
| `ImpactSettings`, or another kit with a settings class | nothing, it is in the window |
| effects with the numbers in the code | the usual case: move them into a settings class, as below under "From numbers in the code" |
| no effect yet | make the effect first. For a heavy hit: `minecraft-impact-frame` |

**3. Build, then try it.** K in a single-player world. J with a sword in the hand; `To the weapon`, then a left click at a mob or in the air. The keys are in Controls, under the name of the mod.

**4. Tell the user**, for what is switched on:
- The key, and where Save writes ("Where Save writes", below).
- Replay plays the **real** effect around them: it hurts and pushes whoever stands there, also pets and villagers. With `Auto` ticked it plays after each change. A flat, empty world is best.
- A drawn slash **does damage**: with a charged swing everybody the painted part passes gets half the weapon's damage, out to at most 3 blocks. That takes the place of vanilla's
  sweep, Sweeping Edge included. Spared are pets, team mates, and players where PvP is off. Animals and villagers are not. Limits are in `SlashSettings`.
- The server and every player need the mod, in the same version.
- Before a release: `EDITOR = false` in `EditorSetup.java`. The window is a tool, not a menu for players. The saved values stay.

## A settings class

The window shows any public class whose name ends in `Settings`, in this shape:

```java
public class BeamSettings {
    // ================================================================ 1. the beam
    public int chargeTicks = 14;            // ticks before it fires. Under 8 nobody can react
    public float width = 0.6f;              // blocks. [0.1..3]
    public int core = 0xFFF6D8;             // the hot middle
    // ================================================================ 2. the kick
    public boolean shake = true;
    public float shakeDegrees = 3;
    public String sound = "minecraft:entity.warden.sonic_boom";

    public static final BeamSettings NORMAL = new BeamSettings();
    public static final BeamSettings SMALL = new BeamSettings() {{
        width *= 0.5f;
        chargeTicks = 8;
    }};
}
```

- A `// ====` line begins a section. The comment behind a field is its help text; without one it shows none.
- `[0.1..3]` in the comment sets the ends of the slider, also for typed numbers. Without it: 0 to about three times the value, and a typed number may be four times that. Give the tag to
  every number that can break something: counts, sizes, ticks.
- `int` with a `0x` value is a colour, also one whose name has `color`, `tint`, `accent` or `ink` in it. `float[]`, `double[]`, `int[]` with their numbers in the file: one bar each.
- `String` is a text field. With `sound` in its name it gets a button to hear it.
- Every `public static final` instance is a tab. A tab that only multiplies (`width *= 0.5f`) keeps following the first one, also in the window.
- **One effect without strengths:** `public static float width = 0.6f;`, static and **not final**. A `static final` number is built into the code that uses it and cannot be tuned.
- The code must read the field **each time** (`BeamSettings.NORMAL.width`), not copy it into a constant or into a field at start.
- Not shown: collections, objects, records, private fields, and fields called `name` or `id`. They stay in the file as they are.

### From numbers in the code

A staff with `4`, `48` and a colour in its `use` method becomes this. The numbers stay the same, so it feels the same until somebody moves a slider:

```java
public class FrostStaffSettings {
    // ================================================================ 1. the ring
    public static double radius = 4;        // blocks. [1..12]
    public static int points = 48;          // spots of frost in the ring. [4..200]
    public static int color = 0x8CD9FF;
    public static String sound = "minecraft:block.glass.break";
    // ================================================================ 2. the use
    public static int cooldownTicks = 60;   // Replay does not wait for it. [0..600]
}
```

The effect goes into a method of its own, so that the item and a command can both call it, and the cooldown stays in the item:

```java
static void cast(ServerLevel level, Player player) {
    var dust = new DustParticleOptions(Vec3.fromRGB24(FrostStaffSettings.color).toVector3f(), 1.6f);     // a colour for vanilla's dust
    for (int i = 0; i < FrostStaffSettings.points; i++) { ... }
    ResourceLocation id = ResourceLocation.tryParse(FrostStaffSettings.sound);                           // null for bad text. new ResourceLocation(...) would throw
    if (id != null) level.playSound(null, player.blockPosition(), SoundEvent.createVariableRangeEvent(id), SoundSource.PLAYERS, 0.8f, 0.7f);
}
```

### Replay needs a command

The window finds it by itself in two forms: one word for each tab, like `/impactframe heavy`, or for a class with static fields the name of the class without `Settings`, in
small letters: `/froststaff`. Register it on the **game** bus, `MinecraftForge.EVENT_BUS` or `NeoForge.EVENT_BUS`, in the constructor of the mod class:

```java
if (EditorSetup.EDITOR) MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(
        Commands.literal("froststaff").requires(s -> s.hasPermission(2)).executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            FrostStaffItem.cast(player.serverLevel(), player);
            return 1;
        })));
```

A command of another form: `REPLAY = Map.of("BeamSettings", "beam test %s")` in `EditorSetup`: the simple class name, no slash, `%s` for the tab or left out. In front of the player,
2.4 blocks away, stands a husk to hit while the window is open. Without a command Replay stays grey, and the user tries the effect by hand.

## Where Save writes

| The game was started from | Save writes to |
|---|---|
| the project (Gradle, IDE, MCreator's Run) | the Java file itself. Only the numbers change; comments, order and the factors of the other tabs stay. Active at once, and in the next build. The file as it was is in `run/effect_editor_backup` |
| an installed jar | `config/<mod id>/effect_editor.txt`, read again at the next start. To bring it into the mod: `java <mod package>/editor/SettingsSource.java PATH_TO_MOD PATH_TO_effect_editor.txt` |

If the user has the Java file open in an editor, it must load it anew after a save, or its next save puts the old numbers back. After they say "I saved it in the game", read the file again before you change it.
Tune in single player. On a dedicated server the sliders change only what this client draws; whatever the server does (damage, pushes, its particles and sounds) stays as in its jar.

## What they say

| They say | Do |
|---|---|
| tune it in the game, sliders, a menu for my effect | step 1 with `--only editor`, then 2 to 4 |
| players should not see the sliders | `EDITOR = false` |
| no drawing screen, only my effects | `SLASH = false` |
| only some players may draw | `SlashSettings.playersMayDraw = false`: then only operators |
| draw on axes too | `SlashSettings.axes = true`. An axe then cuts in a fight, not with a blow at a block |
| draw on my staff | ship a slash for it, next rows: an item that has one can be drawn on. `anyItem = true` opens everything, food and blocks too |
| only for looks | `hurtsOthers = false`, and `noVanillaSweep = false` if swords should keep their own sweep |
| too strong against groups, unfair in PvP | `othersDamage` 0.25; `mostReach` 36 and `mostArc` 180 limit what players can draw |
| another key | `EDITOR_KEY`, `SLASH_KEY` in `EditorSetup` |
| my sword should have its own slash from the start | draw it in the game and press **To mod** (there while `EDITOR` is on and the game was started from the project), or write the file, below. Players can draw over it. Taking their drawing off brings it back |
| my boss, my ability should cut with a drawn slash | `DrawnSlash.swing(entity, damage)` in server code: takes the slash of the item in its main hand, false if that item has none |
| it should cut on right click, not on each hit | `SlashSettings` has no switch for that: `references/how-it-works.md`, "When it starts" |
| the window should look different | `textures/gui/effect_editor.png`, one sheet, same places |

### A slash as a file

`src/main/resources/assets/<mod id>/drawn_slash/<namespace>.<item>.txt`, with the namespace of the item: `minecraft.diamond_sword.txt` for vanilla's. Copy one of the five in that folder
(`blade`, `teeth`, `petals`, `ink`, `twin`) and change it:

| Line | Values |
|---|---|
| `arc` | 110 to 270 degrees |
| `thickness` | 6 to 34, 16 is one block |
| `size` | the reach, 24 to 48, 16 is one block |
| `tilt` | -60 to 60 degrees |
| `ticks` | 7 to 18 |
| `body`, `edge` | two colours, `A3948F` |
| `drawing` | then 24 lines of 128 characters. Left the tail of the swing, right its front, top the outer edge. `.` nothing, `1` dark, `2` body, `3` light, `4` hot edge |

**Look at it before you hand it over:** `python SKILL_FOLDER/scripts/preview_slash.py FILE.txt -o out.png` shows it flat, bent and at five moments of the swing. What looks jagged flat can look smooth when bent. What works:
- Uneven along its length: thin at the tail, heavy at the front, holes and loose bits toward the tail. No pattern that repeats evenly.
- A strong colour is mostly `2`. `3` and `4` are pale, and the first ticks turn the outer half to `4` anyway: a hot edge of 1 to 3 pixels is enough.
- Jagged: bites of 3 to 6 pixels in the outer edge, shards on the inside with a slanted back and a steep front, thickness about 30.

## Keep

- **The server decides.** It checks every drawing that comes in: size, format, number of pixels, who may, how often, `mostReach` and `mostArc`. Only the painted part hurts. Never let a client send damage, targets or an item.
- **A drawing stays small**, at most 1700 bytes on the item. Do not raise the strip to a picture of any size: it travels with the item to everybody near.
- **Replay waits 1.5 seconds** between two flashes. Leave it.
- The slash is drawn with a vanilla render type and baked to a texture, so that a shader pack treats it like any entity. Do not swap in a shader of your own.

## What was tried

**Seen in the real game on 2026-12-30**, NeoForge 21.1.269 (1.21.1) and Forge 47.4.0 (1.20.1), in small mods that the installer had set up: both screens at GUI sizes from 320 x 240 to
960 x 540; a colour and a number pulled, replayed, saved into `ImpactSettings.java` and then seen in a real crit; a slash drawn by mouse, painted, put on an iron sword, three targets cut.
On NeoForge also: a dedicated server where a second player saw the drawn slash, and a game folder outside the project, whose saved values were back at the next start.
A staff with its numbers in the code was turned into a settings class with this page alone, on Forge.

**Not tried:** a shader pack, a real graphics card (it ran on a software renderer), the sound, a server on Forge, a real MCreator workspace. Tell the user what applies to them.

**Fabric 1.21.1 has no ready wiring and nothing was tried there:** `references/how-it-works.md` lists what is missing.

## Files

- `scripts/install.py`: puts the kit into a mod. `--dry-run` only says what it would do. `scripts/preview_slash.py`: a picture of a slash file, needs a JDK.
- `kit/common`, `kit/forge-1.20.1`, `kit/neoforge-1.21.1`, `kit/assets`: the kit.
- `references/how-it-works.md`: how the parts fit, the wiring, installing by hand, Fabric, when the slash starts, limits of the parser.

## See also

- `minecraft-impact-frame`: the effect this was made for. `minecraft-ability-kits`: `BeamSettings`, `DashSettings` and the others are in the window too, Replay uses `/ability`. `minecraft-boss-kit`: the plain fields of `BossSettings` only, its attacks stay in the file.
- `minecraft-slash-vfx`: slashes with a shader, made by whoever makes the mod, and how a good one is built. Take one of the two for a weapon, or it cuts twice.
- `minecraft-gui-hud`: other screens in the same look.
