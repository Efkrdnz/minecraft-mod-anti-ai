<p align="center">
  <img src="docs/banner.png" alt="minecraft-mod-anti-ai: the generic AI HUD next to the same HUD drawn in six styles" width="100%">
</p>

<p align="center">
  <b>Claude Code skills that stop AI-made Minecraft mods from looking AI-made.</b><br>
  17 skills · 12 drawn art styles · before and after previews for every skill<br>
  Forge · NeoForge · Fabric · MCreator · 1.20.1, 1.21.x and others
</p>

<p align="center">
  <a href="#see-the-difference">See the difference</a> ·
  <a href="#install">Install</a> ·
  <a href="#all-skills">All skills</a> ·
  <a href="#tools">Tools</a>
</p>

---

Ask an AI for a mana bar and you get a black box with an orange border and an
orange fill. Ask for a spell and you get 1,000 dust particles in a perfect ring,
or a bloom shader that looks like a different game. Ask for an item and you get
"✦ Ethereal Blade of the Void ✦". These skills teach the model what hand-made
mods do instead: textured, nine-slice, vanilla-consistent UI; frame-animated
sprite particles; small hue-shifted pixel art; real timing and sound; plain
vanilla-style wording.

> **TR:** Yapay zekânın yaptığı Minecraft modlarını "yapay zekâ yapmış" gibi
> göstermeyen Claude Code skill seti. Siyah kutu + renkli çerçeve overlay'ler,
> 360 partikülden halkalar, her şeye shader ve "✦ Ethereal Blade ✦" isimler
> yerine: dokulu, vanilla tarzı GUI; elle çizilmiş sprite efektler; az renkli
> piksel art; sade isimler. 17 skill, 12 hazır sanat stili ve her skill için
> önce/sonra önizlemesi.

## See the difference

Every image below is a mockup drawn from the skill's own assets: left or top is
what AI usually makes, right or bottom is the same thing with the skill.

### 12 art styles, one kit

<img src="skills/minecraft-art-styles/preview/before_after.png" alt="12 art styles, one kit: before and after" width="100%">

Recoloring the AI panel is not a style. Each style has its own ramps, frames, gauge shape, icons and particles. Pick one that fits the mod. Skill: [`minecraft-art-styles`](skills/minecraft-art-styles/SKILL.md) · [full gallery](skills/minecraft-art-styles/gallery.png)

### GUI and HUD

#### HUD elements

<img src="skills/minecraft-hud-patterns/examples/preview/before_after.png" alt="HUD elements: before and after" width="100%">

Orb rows, cell gauges, cooldown slots, wheels and in-world markers, placed where vanilla leaves room. Skill: [`minecraft-hud-patterns`](skills/minecraft-hud-patterns/SKILL.md)

#### Screens and HUD basics

<img src="skills/minecraft-gui-hud/preview/before_after.png" alt="Screens and HUD basics: before and after" width="100%">

Nine-slice sprites, the vanilla GUI palette and HUD registration for each loader. Skill: [`minecraft-gui-hud`](skills/minecraft-gui-hud/SKILL.md)

#### Container screens

<img src="skills/minecraft-container-screens/examples/preview/before_after.png" alt="Container screens: before and after" width="100%">

Chests and machines on the 18 px slot grid, with drawn arrows, flames and gauges. Skill: [`minecraft-container-screens`](skills/minecraft-container-screens/SKILL.md)

#### Tooltips and guide books

<img src="skills/minecraft-books-tooltips/examples/before_after/before_after_mockup.png" alt="Tooltips and guide books: before and after" width="100%">

Short vanilla-style tooltips, and guide books that look like books. Skill: [`minecraft-books-tooltips`](skills/minecraft-books-tooltips/SKILL.md)

### Effects, feel and sound

#### Ability effects

<img src="skills/minecraft-ability-vfx/preview/before_after.gif" alt="Ability effects: before and after" width="100%">

A few hand-drawn, frame-animated sprites instead of a 360-particle ring or a shader. Skill: [`minecraft-ability-vfx`](skills/minecraft-ability-vfx/SKILL.md) · [still frames](skills/minecraft-ability-vfx/preview/before_after.png)

#### Effect kits by style

<img src="skills/minecraft-vfx-style-kits/examples/before-after.png" alt="Effect kits by style: before and after" width="100%">

Finished effects per style, element and anime ability, with particle sheets ready to use. Skill: [`minecraft-vfx-style-kits`](skills/minecraft-vfx-style-kits/SKILL.md)

#### Game feel

<img src="skills/minecraft-game-feel/preview/slam_before_after.gif" alt="Game feel: before and after" width="100%">

Wind-up, hit-stop, knockback and camera timing, so an attack lands instead of just happening. Skill: [`minecraft-game-feel`](skills/minecraft-game-feel/SKILL.md) · [keyframes](skills/minecraft-game-feel/preview/slam_before_after_keyframes.png)

#### Sound

<img src="skills/minecraft-sound-design/preview/compare.png" alt="Sound: before and after" width="100%">

Short layered sounds that fit the game, not trailer whooshes. Skill: [`minecraft-sound-design`](skills/minecraft-sound-design/SKILL.md) · [listen to the before and after](skills/minecraft-sound-design/preview/listen/)

### Textures and models

#### Pixel art

<img src="skills/minecraft-pixel-art/preview/before_after.png" alt="Pixel art: before and after" width="100%">

Textures written as pixel grids with a small hue-shifted palette, checked by a lint. Skill: [`minecraft-pixel-art`](skills/minecraft-pixel-art/SKILL.md)

#### Items and blocks

<img src="skills/minecraft-item-block-textures/examples/before-after/compare.png" alt="Items and blocks: before and after" width="100%">

Material recipes, tool tiers, ores on vanilla stone and seamless tiling. Skill: [`minecraft-item-block-textures`](skills/minecraft-item-block-textures/SKILL.md)

#### Mobs

<img src="skills/minecraft-entity-design/examples/preview/before_after_preview.png" alt="Mobs: before and after" width="100%">

Vanilla proportions, readable textures, attack telegraphs and spawn eggs. Skill: [`minecraft-entity-design`](skills/minecraft-entity-design/SKILL.md)

#### Armor and wearables

<img src="skills/minecraft-armor-wearables/examples/preview/armor_before_after.png" alt="Armor and wearables: before and after" width="100%">

Armor layers, trims, tiers and Curios / Trinkets / Accessories items. Skill: [`minecraft-armor-wearables`](skills/minecraft-armor-wearables/SKILL.md)

### World and words

#### Structures and world generation

<img src="skills/minecraft-worldgen-structures/preview/before_after.png" alt="Structures and world generation: before and after" width="100%">

Structures that sit in the terrain, ores and features with vanilla-like spread, fair loot. Skill: [`minecraft-worldgen-structures`](skills/minecraft-worldgen-structures/SKILL.md)

#### Names and text

<img src="skills/minecraft-content-voice/preview/before_after.png" alt="Names and text: before and after" width="100%">

Plain vanilla-style names, tooltips and messages instead of epic-fantasy copy and emoji. Skill: [`minecraft-content-voice`](skills/minecraft-content-voice/SKILL.md)

#### The audit

<img src="skills/minecraft-ai-tells-audit/preview/before_after.png" alt="The audit: before and after" width="100%">

A review pass with a grep script and checklist before you call a feature done. Skill: [`minecraft-ai-tells-audit`](skills/minecraft-ai-tells-audit/SKILL.md)

#### The house style

<img src="skills/minecraft-anti-ai-style/preview/before_after.png" alt="The house style: before and after" width="100%">

The always-on rules and the 10 tells. It sends the model to the right skill. Skill: [`minecraft-anti-ai-style`](skills/minecraft-anti-ai-style/SKILL.md)

## Install

**As personal skills** (all projects):
```bash
git clone https://github.com/Efkrdnz/minecraft-mod-anti-ai.git
cp -r minecraft-mod-anti-ai/skills/* ~/.claude/skills/
```
On Windows: copy the folders in `skills\` to `%USERPROFILE%\.claude\skills\`.

**For one mod project**: copy `skills/*` into `<mod>/.claude/skills/`.

**As a Claude Code plugin**: this repo has a `.claude-plugin/plugin.json`, so you
can add it through a plugin marketplace that points at this repo.

Then just work as usual. Claude loads the matching skill when you ask for a GUI,
an ability, a texture or item names. You can also ask directly:
"run the minecraft-ai-tells-audit skill on this mod".

## All skills

Start with `minecraft-anti-ai-style` (always on) and `minecraft-art-styles` (pick the
mod's look). The rest load by themselves when the work matches.

| Skill | Use it for | Before / after |
|---|---|---|
| [`minecraft-anti-ai-style`](skills/minecraft-anti-ai-style/SKILL.md) | Always-on house style and the 10 main tells. Routes to the others. | [preview](skills/minecraft-anti-ai-style/preview/before_after.png) |
| [`minecraft-art-styles`](skills/minecraft-art-styles/SKILL.md) | 12 drawn styles (vanilla, rustic, arcane, tech, nature, eldritch, infernal, frost, celestial, steampunk, system, cozy) with palettes, frames, gauges, icons and particles, and how to pick one. | [preview](skills/minecraft-art-styles/preview/before_after.png), [gallery](skills/minecraft-art-styles/gallery.png) |
| [`minecraft-gui-hud`](skills/minecraft-gui-hud/SKILL.md) | Screens and HUD basics: vanilla palette, nine-slice, HUD registration per loader. | [preview](skills/minecraft-gui-hud/preview/before_after.png) |
| [`minecraft-hud-patterns`](skills/minecraft-hud-patterns/SKILL.md) | HUD element library: orb rows, cell gauges, cooldown slots, radial wheels, crosshair and in-world markers, placement. | [preview](skills/minecraft-hud-patterns/examples/preview/before_after.png) |
| [`minecraft-container-screens`](skills/minecraft-container-screens/SKILL.md) | Chests, machines, crafting stations: 18 px slot grid, progress arrows, fluid and energy gauges, tabs. | [preview](skills/minecraft-container-screens/examples/preview/before_after.png) |
| [`minecraft-books-tooltips`](skills/minecraft-books-tooltips/SKILL.md) | Tooltips, Patchouli-style guide books, scrolls, codex and advancement screens. | [preview](skills/minecraft-books-tooltips/examples/before_after/before_after_mockup.png) |
| [`minecraft-ability-vfx`](skills/minecraft-ability-vfx/SKILL.md) | Effect rules: sprite particles instead of math loops and shaders, effect archetypes, motion and timing. | [preview](skills/minecraft-ability-vfx/preview/before_after.png), [gif](skills/minecraft-ability-vfx/preview/before_after.gif) |
| [`minecraft-vfx-style-kits`](skills/minecraft-vfx-style-kits/SKILL.md) | Finished effects per style, element (fire, ice, lightning, void, holy, blood) and anime ability, with particle sheets. | [preview](skills/minecraft-vfx-style-kits/examples/before-after.png) |
| [`minecraft-game-feel`](skills/minecraft-game-feel/SKILL.md) | Wind-up, hit-stop, knockback, camera shake and FOV, player animations, cooldown feel. | [preview](skills/minecraft-game-feel/preview/slam_before_after_keyframes.png), [gif](skills/minecraft-game-feel/preview/slam_before_after.gif) |
| [`minecraft-sound-design`](skills/minecraft-sound-design/SKILL.md) | sounds.json, ability, block, mob and UI sounds, subtitles, layering vanilla sounds. | [preview](skills/minecraft-sound-design/preview/compare.png), [listen](skills/minecraft-sound-design/preview/listen/) |
| [`minecraft-pixel-art`](skills/minecraft-pixel-art/SKILL.md) | Every PNG: hand-placed pixel grids, hue-shifted ramps, lint for generated-looking textures. | [preview](skills/minecraft-pixel-art/preview/before_after.png) |
| [`minecraft-item-block-textures`](skills/minecraft-item-block-textures/SKILL.md) | Items, tools, ores, stone, planks, machines: material recipes, tiers, seamless tiling, models. | [preview](skills/minecraft-item-block-textures/examples/before-after/compare.png) |
| [`minecraft-entity-design`](skills/minecraft-entity-design/SKILL.md) | Mobs and bosses: proportions, Blockbench models, entity textures, animations, telegraphs, spawn eggs. | [preview](skills/minecraft-entity-design/examples/preview/before_after_preview.png) |
| [`minecraft-armor-wearables`](skills/minecraft-armor-wearables/SKILL.md) | Armor layers, trims, dyeable armor, 3D armor, Curios / Trinkets / Accessories items. | [preview](skills/minecraft-armor-wearables/examples/preview/armor_before_after.png) |
| [`minecraft-worldgen-structures`](skills/minecraft-worldgen-structures/SKILL.md) | Structures, jigsaw, ores and features, biome modifiers, biomes, dimensions, loot. | [preview](skills/minecraft-worldgen-structures/preview/before_after.png) |
| [`minecraft-content-voice`](skills/minecraft-content-voice/SKILL.md) | Names, lang files, tooltips, lore, chat/action bar, mod pages. | [preview](skills/minecraft-content-voice/preview/before_after.png) |
| [`minecraft-ai-tells-audit`](skills/minecraft-ai-tells-audit/SKILL.md) | Review pass before calling a feature done. Grep script + checklist. | [preview](skills/minecraft-ai-tells-audit/preview/before_after.png) |

## Tools

- `skills/minecraft-pixel-art/scripts/pixelgrid.py`: write pixel art as an ASCII grid
  with a palette, get PNG frames, sprite strips, `.png.mcmeta` and enlarged previews.
- `skills/minecraft-pixel-art/scripts/texture_lint.py`: flags textures with too many
  colors, gradients, soft alpha, pure-black outlines, or the flat "AI panel".
- `skills/minecraft-art-styles/scripts/render_gallery.py`: renders the style assets
  to PNGs, lints them and draws the gallery.
- `skills/minecraft-container-screens/scripts/compose_screen.py`: builds a container
  screen texture from drawn .grid parts placed by a small JSON layout.
- `skills/minecraft-item-block-textures/scripts/ramp_check.py` and `tile_check.py`:
  check a shading
  ramp's contrast and hue shift, and that a block texture tiles without seams.
- `skills/minecraft-sound-design/scripts/sound_lint.py`: checks sounds.json for
  missing subtitles and other common mistakes.
- `skills/minecraft-worldgen-structures/scripts/worldgen_lint.py`: checks structure
  NBT and worldgen JSON for common mistakes.
- `skills/minecraft-ai-tells-audit/scripts/find_tells.sh`: greps a mod's source and
  lang files for AI-look patterns (fill-only GUIs, sine pulsing, 360-degree
  particle loops, shaders, chat spam, hype words, emoji).

Python scripts need Pillow: `python -m pip install pillow`.

## Version facts

Loader and version API details were checked against primary sources; see
[VERIFIED_FACTS.md](VERIFIED_FACTS.md). Claims that could not be confirmed keep a
"verify" note in the skill file.

## Philosophy

- Minecraft is pixel art. Draw it, don't compute it.
- Copy vanilla's habits, not its assets.
- Fewer, drawn things beat many generated things.
- Defaults, not bans: if you want a shader or a modern UI, ask for it.
- Honest placeholders: the AI says which art still needs a human pass.

## Example

`skills/minecraft-pixel-art/examples/ember.grid` is a 4-frame 8x8 fire ember drawn
by hand in text:

```bash
python skills/minecraft-pixel-art/scripts/pixelgrid.py \
  skills/minecraft-pixel-art/examples/ember.grid -o out/ember --preview 16
```

## License

MIT, see [LICENSE](LICENSE).
