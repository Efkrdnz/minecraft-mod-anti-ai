---
name: minecraft-terms-worldgen-building
description: "Worldgen and building vocabulary for Minecraft: terrain, features, biomes, structures, dungeons, palettes, ruins, landmarks, loot placement. Use to prompt or plan structures, biomes, dimensions or builds, or when a place looks random, flat, boxy or AI-made."
---

# Worldgen and building terms

This skill supplies the words. A precise term with a number changes the result;
"make it look natural" does not. The procedure, JSON recipes and lint are in the
skill `minecraft-worldgen-structures`. The house style is in
`minecraft-anti-ai-style`.

## How to use it

1. **Find what is vague.** Words like natural, detailed, epic, ancient, big, random.
2. **Fill five slots**, one or two terms each:
   - **Place**: why it stands here and how often (siting, spacing, biome tag)
   - **Ground**: how it meets the land (terrain adaptation, foundation, desire path)
   - **Form**: its shape (massing, footprint, silhouette, relief)
   - **Surface**: what it is made of and how it aged (palette ratio, clusters, weathering)
   - **Discovery**: how it is found and what it tells (landmark, reveal, story, themed loot)
3. **Put a number or a block on every term.** "Relief" alone is a wish. "Posts one block in front of the infill" can be checked.
4. **Stop at 5 to 8 terms.** More terms fight each other. Take the ones that fix the weakest slot.
5. **Add one limit** from the term's "Overuse" line, such as "no more than 3 detail block types per wall".
6. **Say how to check it**: slope test, black silhouette, two copies side by side.

For terrain, features or biomes without a building, use four slots instead:
shape, ground cover, scatter, border.

When the user writes a vague request, do steps 1 to 5 yourself, show the
rewritten request in a few lines, then build from it. Ask only if the choice
changes what gets built. Users who write Turkish: keep the English term and put
the Turkish wording from the entry beside it the first time.

## The terms that change the most

| Term (TR) | Fixes | Paste this |
|---|---|---|
| Terrain adaptation (araziye uyum) | floating or cratered buildings | `terrain_adaptation: beard_thin`; test on a 6-block slope and a river bank |
| Structure void (yapı boşluğu) | a cube of air cut into the hill | structure void outside the walls, air only inside rooms |
| Massing (kütle düzeni) | one hollow box | 3 volumes of different height; the side wing about half the hall |
| Relief (derinlik) | flat walls | posts 1 block in front of the wall; any wall over 5 wide has 2 depth layers |
| Cluster versus splatter (öbekli / serpme doku) | every third block random | variants in uneven groups of 3 to 7 at base, corners and openings; large areas clean |
| Height-graded decay (yüksekliğe göre yıpranma) | even noise on ruins | `axis_aligned_linear_pos` on y: chance 0.02 at 3 blocks rising to 0.5 at 14 |
| Ruin logic (yıkım mantığı) | random holes, no rubble | roof gone first, walls step down 6 to 1, corners highest, rubble slope inside |
| Spacing and separation (aralık, en az mesafe) | a structure on every hill | 36 / 12 chunks, own salt; vanilla villages use 34 / 8 |
| Clumping (öbeklenme) | carpet of trees or flowers | noise-driven count: 8 per chunk in groves, 0 to 1 in clearings 40+ blocks wide |
| Ecotone (geçiş kuşağı) | hard biome lines | 16 to 32 blocks where both grounds mix and trees thin to a third |
| Stone depth and steep faces (toprak katmanı, çıplak yamaç) | grass stacked up a cliff | 1 topsoil, 3 to 4 subsoil, then stone; bare rock on steep faces |
| Landmark (nirengi noktası) | places only found with /locate | one odd shape 20+ blocks above the canopy, seen from 150 blocks |
| Environmental storytelling (çevreyle hikâye) | lore books, "Ancient Temple" | 3 past events in order, 2 objects for each, no text |
| Negative space (boş alan) | detail everywhere | half of each wall plain; detail only at openings, corners, base |
| Vernacular style (yöresel mimari) | the same medieval house in every biome | name the local block each part uses |

## Look up the full entry

Each entry has meaning, what it changes, a prompt line, the real field or class,
version differences and when it hurts. Read only the file you need.

| Working on | Read |
|---|---|
| Jigsaw, pools, processors, rarity, fit with the ground | `references/structure-terms.md` |
| Noise, height, caves, cliffs, surface blocks | `references/terrain-terms.md` |
| Trees, plants, rocks, ore, biomes, borders | `references/feature-biome-terms.md` |
| Shape, walls, roofs, palette, wear, interiors, paths | `references/building-style-terms.md` |
| Landmarks, views, dungeon layout, story, loot placement | `references/level-design-terms.md` |
| Before and after prompts | `references/prompts.md` |
| Where facts come from, what is unconfirmed | `references/sources.md` |

## Example

Vague: "Add an ancient ruined tower to the forest."

Precise: "Add a **ruined signal tower** as a jigsaw structure in taiga and
windswept forest. **Siting**: it watched a road. **Spacing** 40 / 14, own salt.
`beard_thin`, foundation 4 deep, **structure void** outside. **Massing**: round
tower 9 wide, low guard room half its height. **Ruin logic**: roof and one side
gone, corners highest, rubble slope inside; build intact, half and collapsed
variants. **Clusters** of mossy and cracked stone at the base only.
**Landmark**: the broken beacon frame stands above the trees. Story in objects:
the last fire was lit and nobody came. No text, no enchanted loot. Check on a
slope and with two copies side by side."

More pairs with the reason for each term: `references/prompts.md`.

## Words that make it worse

Avoid them, or replace them at once with a term from the tables: ancient,
mystical, epic, majestic, highly detailed, realistic, random variation, natural
looking, lots of, everywhere. They push the output to symmetric temples, noise
on every wall and glowing blocks.

## Version notes that change the wording

- `encapsulate`, `liquid_settings` and `pool_aliases` do not exist in 1.20.1.
- Jigsaw `size` goes to 7 in 1.20.1 and to 20 in 1.21.1.
- Structure and loot folders are plural in 1.20.1 and singular in 1.21.1.
- Biome changes: `forge/biome_modifier` JSON (Forge 1.20.1), `neoforge/biome_modifier` JSON (NeoForge 1.21.1), `BiomeModifications` code (Fabric).
- State the loader and version in every prompt. Copy vanilla JSON of that version as the base.

## Terms that live in other skills

Block texture words: `minecraft-terms-textures`. Particles and beams:
`minecraft-terms-vfx`. Ambience and music: `minecraft-terms-sound`. Who lives in
the place: `minecraft-terms-mobs-bosses`. Drop rates and progression:
`minecraft-terms-systems-code`. If one is not installed, carry on without it.

## Quick check before you send the prompt

- [ ] Loader and version are named.
- [ ] 5 to 8 terms, each with a number, a block or a field.
- [ ] Place, ground, form, surface and discovery each have at least one line.
- [ ] One limit and one test are written down.
- [ ] No word from "Words that make it worse" is left.
