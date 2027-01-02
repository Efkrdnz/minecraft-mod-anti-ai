---
name: minecraft-gui-art
description: "Make or restyle any GUI, HUD, menu or bar of a Minecraft mod: mana, skill tree, shop, quests, boss bar, machine or chest look. Own pixel art in several variants, never a box."
---

# GUI art: draw the thing, not the panel

A screen looks AI-made when it is **a rectangle with content in it**. Another colour, a fancier border or a better bevel does not help. Here a screen is a *thing* in the mod's world that happens to have places for items, numbers and buttons. A mana bar is not a bar: it is something that gets used up.

You invent and you draw, in Python, texel by texel, with `scripts/paint.py`. `SKILL` is this folder. Work in `MOD/design/gui/<name>/`. Full-screen layers (rage, domain, damage, charge) have their own skill, `minecraft-overlay-art`, which uses the same tools. Only when the user wants the plain vanilla look, or a config screen: `minecraft-gui-hud`.

**Spend little.** Three quick sketches, then one real drawing. One script per thing that you edit, not rewrite. One `look()` picture per round. About ten steps in all; do not read the scripts' code, every call is listed at the end of `references/drawing.md`.

## 1. Read
`MOD/design/dna.json` if it exists, else names, items and recipes of the mod, else the user's sentence. Write down what the screen must **hold** (slots, amounts, choices, text) and the one thing the player needs to see **first**.

## 2. Six directions, then throw away
Write down the three answers that everybody gives (icon row, framed bar, stone panel with runes, parchment, brass gears, blue hologram, star chart) and do not use them. Then write **six** directions, each from another question in `references/ideas.md`. One line each:

`what physical thing it is | how the amount or the choice shows in its SHAPE | its outline in five words | where it sits`

Strike out a direction when
- the amount only recolours or crops something that stays the same. Used mana must leave a mark: shorter, broken, burnt, asleep, gone
- a stranger would need an explanation. One second must be enough: what is it, how much is left, what can I press
- nobody would take a screenshot of it. Be bold: a beast, a blade, a hand, a whale. Quaint and correct is a fail
- the same thing would do in any other mod, or it is the most famous object of this mod stuck on as decoration
- a HUD that is always on needs more than 66 x 62 texels for it. Bold is a matter of outline, not of size

## 3. Three sketches, and the user picks
Read **`references/drawing.md`** now, and for a screen or a HUD its part of **`references/layout.md`**. Sketch the three best in **one** script, at real size and in the real place over a world: big masses with `form()`, a dark line round each, right colours, eyes and loud place in, **no texture, no wear, no states**. At most 30 lines each. One picture: `sheet([(image, 'A  name'), ...], 'sketches.png', 3)`, for a small HUD thing cut to its corner with `crop=`.

Look once, mend what cannot be recognised, and **show the user that picture and ask which one**, before any more drawing and before game code. Say that they are sketches. They must differ in outline, material and light, and in place where there is a choice. If the user wants no questions, or is not there, take the one that reads fastest, say so, and go on. Draw the others only when asked; keep the script.

## 4. Draw the one
In this order:

1. **Outline.** One big shape that could be named as a black cut-out. Let something leave the frame: a horn, an awning, a blade, a knife in the page.
2. **Masses.** Three values: dark ground, middle body, light place. The light falls on the thing that matters first.
3. **Places** for slots, nodes, buttons and text, shaped as parts of the thing: a tray, a tongue, a tag, a gem setting. Under text and items the ground is calm.
4. **Small things by hand**, in letters: eyes, teeth, nails, knots, icons. They decide whether it looks drawn.
5. **Wear and story**, two or three marks: a notch, a stain, a missing tooth. Not everywhere.

Everything is a function of its state, `draw(v)` or `draw(state)`: then empty, half and full, hover and pressed come out of the same drawing.

## 5. Look, and mean it
`look(draw, 'look.png', box)` from `scripts/scene.py` puts two worlds, a close view and, with `strip=[draw(0), draw(.15), ...]`, the other states into one picture. Two rounds are normal, a third only for something on this list:

- **Is it drawn?** Would a player believe that a pixel artist made this for a mod with a million downloads?
- **Does it read?** Look at the small picture for one second. What is it, how full, what first?
- **Anatomy and things:** count the fingers of every hand, four and a thumb, or fewer behind an edge; is the head joined to the neck; do the features fill the face; does the rope hang from something?
- **Is a box left?** A tooltip, a button or a slot tray that is still a dark rectangle with a coloured line. Those come last and get forgotten. (The player's 36 slots may be one calm tray, if its edge belongs to the thing: planks, cloth, stone.)
- **Text:** does any letter touch an edge, leave the screen, or stand on a busy ground?

If the idea is the trouble, go back to step 2 and do not polish. Then count what eyes forget, all in one command:

`python SKILL/scripts/check.py art X.png`, `check.py hud "bottom right" 2 0 X.png`, `check.py slots slots.json X.png`. Last, once, all window shapes: `windows(draw, 'sizes.png')`. A HUD that covers something at 320x240 gets smaller or moves; it does not stay.

## 6. States and movement
Decide for each: how it **opens** (the thing's own way: drops, unrolls, is drawn from a sheath; 4 to 7 ticks), **hover** (the thing itself answers: lifts, lights, turns; 1 tick), **press** (1 texel down, 3 ticks), **loss** (fast, and it leaves a mark), **gain** (slow), **nearly empty** (another pose, not a red blink), **full or unused** (goes away). Whole texels and whole frames, never a slow fade. `references/layout.md`, last part.

## 7. Into the game
`scripts/export.py` writes the sheets and prints the Java line that goes with each. `python SKILL/scripts/install.py MOD --only meter` (or `overlay`, `nodes`, `container`) copies the classes with the mod's package and id; do not type them out:

- `ArtSheet` (frames), `ArtMeter` (HUD amount that walks, drops and hides), `ArtNodeScreen` (one drawn thing with places to point at, mouse and arrow keys, cards), `ArtContainerScreen` (slots)
- `ArtClient`: registration on NeoForge 1.21.1 or Forge 1.20.1. Fabric: the common classes fit, the HUD callback is in `minecraft-gui-hud`

The server decides what is bought, learned or spent; the screen only asks. Names and texts go into `en_us.json` and are drawn by the game's font, never baked into a picture. Only a title in the mod's own letters may be art; `lettering.font_sheet` also makes a real font from a pen. MCreator: import the PNGs, set the GUI to the size of the art, switch off its own background.

The classes compile against stand-ins for the game's classes; they have not run in the game yet. Say so, or that it has run, when you have seen it.

## See also
- `minecraft-overlay-art`: full-screen layers.
- `minecraft-container-screens`: menus, quick move, syncing, recipe viewers. `minecraft-hud-patterns`: cooldowns, combos, wheels, markers, when to show what. `minecraft-gui-hud`: the vanilla look, widgets, config screens, registration code. `minecraft-books-tooltips`: text.
- `minecraft-art-styles`: palettes, if the mod already has one of those styles. Take its colours, not its panel.

`preview/for_people.png` shows results to people. Do not open it before you have your own six directions, and take nothing from it.
