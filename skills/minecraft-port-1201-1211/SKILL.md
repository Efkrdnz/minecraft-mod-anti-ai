---
name: minecraft-port-1201-1211
description: "Port a Minecraft mod from Forge 1.20.1 to NeoForge 1.21.1: scripts change what is certain, guides cover the rest, then build it and compare its content with the old mod in the real game."
---

# Port a mod: Forge 1.20.1 to NeoForge 1.21.1

A port is done when it compiles, starts, and everything in it works in the game as before. Compiling alone proves little: an old folder
name, a missing capability registration or a tool without its numbers give no error at all. So this skill counts what the old mod has,
and holds the port against that list.

The old folder is only read. The port is a new folder next to it. `SKILL` below is the folder of this file.

**First look.** `*.mcreator` or `elements/` in the folder: an MCreator workspace, read `references/mcreator.md` before anything else.
Fabric, another version, or no source code: this skill does not fit, say so.

## 1. List what the old mod has

In a copy, because this adds a test class:

```
cp -r OLD OLD-check
python SKILL/scripts/portcheck.py add OLD-check
cd OLD-check && ./gradlew runPortcheckGameTest        # needs JDK 17. Windows: gradlew.bat
```

It starts the game without a window, writes down every item with its numbers, block, drop, recipe, entity, tag and enchantment that the
mod adds, uses each once and stops. Keep `run/portcheck-inventory.txt` as `old.txt`. `portcheck-problems.txt` holds what was broken
before: do not mend that in the port unasked, tell the user.

The list knows items, blocks and data, not what the mod *does*. Write that into `PortProbe.java`, next to the `PortCheck.java` that was
added: one line for each ability, listener, mixin, own enchantment and timer (how much the hit takes, how high the jump is, what the
machine makes). Keep the file: the same goes into the port in step 5. This finds the faults that compile and look right.

`Could not find net.minecraftforge:fmlcore` in a project with the plugin `legacyforge`: add `maven { url = 'https://maven.minecraftforge.net' }` to
`repositories` in the copy.

If the old mod does not build here (JDK, a dependency that is gone), go on without the list and say in the end that it is missing.

## 2. Run the port

```
python SKILL/scripts/port.py OLD NEW
```

It writes the project for NeoForge into `NEW`, changes Java, JSON, Gradle files and folder names where the answer is certain, and writes
`NEW/PORT-NOTES.md`. It never guesses: a line where the old code compiles but would do something else is left alone and noted.

Mod libraries it depends on (GeckoLib, Curios, JEI ...) need their own 1.21.1 build. The notes list them. Look each up on its page, use a
version that is really there, and take changes of its API from its own documentation.

**A kit of this set is in the mod** (folders `impact`, `ability`, `boss`, `editor` beside the mod class): do not port its Java by hand. Run the
kit's own installer on `NEW`. It writes the NeoForge files over the ported ones and keeps every settings file:

```
python ../minecraft-impact-frame/scripts/install.py NEW
python ../minecraft-ability-kits/scripts/install.py NEW beam dash      # the abilities the mod has
python ../minecraft-boss-kit/scripts/install.py NEW                    # without --boss
python ../minecraft-effect-editor/scripts/install.py NEW
```

The notes for these folders are then done. Yours to look at are `Bosses.java` and `BossesClient.java`, and whatever had been changed by hand in a kit's own files.
This way was tried on files and compared with a fresh NeoForge install (the same but for imports), not built.

## 3. Work through the notes

Part 1 of `PORT-NOTES.md` is the work. Take it page by page, not line by line: open the guide it names, then do all lines of that page.

| Guide | When |
|---|---|
| `references/setup.md` | Gradle, toml, dependencies, access transformers, mixins, data generators |
| `references/events.md` | main class, listeners, ticks, damage events, client and server side |
| `references/registries.md` | `DeferredRegister`, tags in code, particles, data registries |
| `references/item-data.md` | NBT on stacks, components |
| `references/items.md` | tools, armor, food, attributes, discs, tooltips |
| `references/blocks.md` | use, codecs, block entities, plants, fluids |
| `references/capabilities.md` | inventories, tanks, data on players |
| `references/networking.md` | packets |
| `references/recipes.md` | own recipe types, brewing, trades, conditions |
| `references/enchantments.md` | they are JSON now |
| `references/entities.md` | size, spawn, mob type, dimensions, saved data |
| `references/screens.md` | menus, HUD, widgets |
| `references/rendering.md` | vertices, shaders, level stage, item renderers |
| `references/resources.md` | data files, tags, models, loot |

Enchantments: `python SKILL/scripts/portcheck.py enchantments old.txt NEW` writes their files from the list of step 1.

Rules for this step:

- Keep what the player knows: same ids, same numbers, same keys, same look. A port is not a rewrite. No new features, no renaming.
- Not sure that a method exists? `python SKILL/scripts/api.py NEW ItemStack hurt` shows what this version has. Do not write from
  memory: most code in memory is for another version. Nothing in the guide: `references/sources.md` says where to look.
- Never make an error go away by deleting what the line did. If something has no counterpart, keep it as a `// PORT:` comment with one
  sentence, and put it into the notes.
- Tick each box in the notes and write a line under it when you decided something the player could feel.

## 4. Build until it is clean

```
python SKILL/scripts/check_build.py NEW               # needs JDK 21
```

It builds and prints each error once, by file, with the page of the guide in brackets. Mend the file at the top, run it again. Do not go on
with warnings about things marked for removal.

## 5. Hold it against the list

```
python SKILL/scripts/portcheck.py add NEW             # then put your PortProbe.java into it, with the new names
cd NEW && ./gradlew runPortcheckGameTest
python SKILL/scripts/portcheck.py compare old.txt NEW/run/portcheck-inventory.txt
```

- `MISSING`, `DIFFERENT`: go back and find out why, also when it looks harmless. A sword that did 7 and does 1, a recipe that did not
  load, a tooltip with a raw key all show up here. `enchants`: the item is not in its tag (`references/items.md`, Tags).
- `probe`: the mod does something else. Find the moment that changed before you touch a number.
- `NEW` is normal for armor materials and attachments.
- `portcheck-problems.txt` must be empty, and `run/logs/latest.log` without errors that name the mod.

Then `python SKILL/scripts/portcheck.py remove NEW`.

## 6. See it in the game

The list does not see pictures, sounds, keys, screens or fights. Start `./gradlew runClient` if there is a screen, and go through part 3 of
the notes with the old mod's pictures or the user's description next to it: every HUD, screen, key, particle, renderer and ability once.
`minecraft-self-test` plays both versions and takes the pictures. Then a dedicated server once (`./gradlew runServer`): a client class
in common code only shows there. The server asks to accept Minecraft's EULA in `run/eula.txt`; that is the user's to do, not yours.

Without a screen, say so. "It compiles and the content list is equal, nobody has looked at it" is an honest end. "It works" is not.

## 7. Tell the user

Short, in this order: where the port is and that the old folder is as it was. What was checked (built, list compared, seen in the game),
with the numbers. What behaves differently now, or what you decided. What is left out, with the reason. What only a person can judge:
part 3 of the notes, only the lines about things that this mod has. Old worlds: data on items moves by itself, except what stood in a
`BlockEntityTag`; data that Forge kept on players (capabilities) does not move.

## What was tested

Four of our own mods went this way on 30 Dec 2026 (Forge 47.4.0 to NeoForge 21.1.269) and ran in the real game: one with a machine, a
menu, recipes, trades, brewing, an enchantment, an entity, packets and player data; one with ForgeGradle, two mixins, an access
transformer, armor, a disc, saved data and an item screen; one with 53 visual effects and shaders; and an impact frame kit (content
check only, not looked at). Not tested: own dimensions, fluids or world generation in the game (the scripts and guides cover them from
the sources), data generators, other mods' APIs, large mods, a real MCreator workspace.

## See also

- `minecraft-self-test`: plays the port in the real game. `minecraft-ai-tells-audit`: a look at the style, after the port and not during it.
