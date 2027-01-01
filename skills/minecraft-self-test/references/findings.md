# From a finding to its cause

The report gives each finding an id. This page: what usually is behind it. `where` in the report is the last line of the mod's own code in the stack.

## A machine finds these alone

| id begins with | Usual cause |
|---|---|
| `compile/`, `build` | the build. Nothing else was tried |
| `folder/` | a data folder with the other version's name. 1.20.1: `recipes`, `loot_tables`, `advancements`, `tags/items`, `tags/blocks`. 1.21.1: `recipe`, `loot_table`, `advancement`, `tags/item`, `tags/block`. The game never complains |
| `texture/`, `model/`, `item-texture/`, `block-texture/`, `blockstate/` | a path in JSON that does not fit the file: `items/` for `item/`, a capital letter, `textures/` or `.png` written into the path, a state that no variant names |
| `entity-texture/` | the path in the renderer. There it is the full one, `textures/entity/x.png` |
| `name/`, `tooltip/` | a key without a line in `en_us.json`. Also found while playing: every key the game asks for in vain |
| `sound/`, `sound-file/` | not in `sounds.json`, or the `.ogg` it names is not there |
| `loot/`, `tool/` | the block drops nothing: no loot table, or it wants the right tool and is in no `mineable` tag |
| `recipe/`, `advancement/` | has a file and was not loaded: broken, or an item it names does not exist. `result` is `{"item": ...}` in 1.20.1 and `{"id": ...}` in 1.21.1 |
| `renderer/`, `attributes/` | entity registered, renderer or attributes not |
| `screen/` | menu registered, screen not |
| `tab/` | empty tab; items that are in none |
| `exception/`, `crash/` | the stack is in the report. `null` from something that is not always there: no target in sight, no tag on the stack, no owner after a reload |
| `hang/` | a loop that does not end, or a wait for the other thread |
| `client-class/`, `exception/server/` | code for both sides touches `net.minecraft.client`. Move the lines into a class that only the client loads, or send a packet |
| `shader`, `gl-error` | the lines below it name file and line |
| `expect/` | a scene promised something that did not happen |
| `jar/` | the released file itself |

One cause can make several findings. Start with crashes, then models and textures, then the rest.

## Hints, to be looked at

| id begins with | What to decide |
|---|---|
| `nothing/` | the item, block or key has its own code and nothing could be measured. Broken, or does it need a condition? Then write a scene that meets it |
| `immortal/` | takes no damage: a boss phase, or `hurt` returns false by mistake |
| `invisible/` | placed or summoned and nothing changed in the picture |
| `purple/` | the color of the missing texture somewhere in the picture. Purple effects trigger it, too |
| `flat/` | almost the whole picture in one color: a screen effect, or the camera inside something |
| `key-clash/` | a default key that vanilla uses. It fires both |
| `client-import/` | only a suspicion. If the server check ran and is silent, `look` it as ok |
| `log/` | a line in the log that names the mod, or an error of unknown origin |

## Only eyes find these

Open the picture and answer for each one:

1. Is it there at all, and is it what the name says?
2. Does it stand right: feet on the ground, not floating, not sunk in, not upside down, not sideways, turned to where it goes?
3. Does it start where it should: at the hand, the blade, the target, not at the feet or in the head?
4. HUD: is a text or bar on top of the crosshair, hearts, hunger, XP number, item name or boss bar? Cut off? Outside the picture?
5. Is anything black, white, see-through or fully bright that should not be? A square around a particle or a cutout?
6. First frame, last frame: does it pop in or out, does something stay behind after the end? Compare with the tile BEFORE.
7. Strong enough to be seen in one glance at game speed? In the film a tick is short: what stands in one tile only is 0.05 seconds.
8. Icons page: names cut off, two items that look alike, one in another style or pixel size?

For looks beyond right and wrong use the other skills of this set, first `minecraft-ai-tells-audit`.
