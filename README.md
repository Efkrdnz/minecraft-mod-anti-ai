<p align="center">
  <img src="docs/banner.png" alt="minecraft-mod-anti-ai: the generic AI HUD next to a burning boss banner, a katana and a serpent as mana HUDs and a kiln beast as a machine screen" width="100%">
</p>

<p align="center">
  <b>Claude Code and Codex skills that stop AI-made Minecraft mods from looking AI-made.</b><br>
  38 skills · 781 modding terms with ready prompt lines · 12 drawn art styles<br>
  Forge · NeoForge · Fabric · MCreator · 1.20.1, 1.21.x and others
</p>

<p align="center">
  <a href="#see-the-difference">See the difference</a> ·
  <a href="#the-right-words">The right words</a> ·
  <a href="#install">Install</a> ·
  <a href="#all-skills">All skills</a> ·
  <a href="#tools">Tools</a>
</p>

---

Ask an AI for a mana bar and you get a black box with an orange border and an
orange fill. Ask for a spell and you get 1,000 dust particles in a perfect ring,
or a bloom shader that looks like a different game. Ask for an item and you get
"✦ Ethereal Blade of the Void ✦". These skills teach the model what hand-made
mods do instead: GUIs and overlays drawn for one mod instead of a box with a bar; frame-animated
sprite particles; pixelated, uneven shaders; small hue-shifted pixel art; real timing and sound; plain
vanilla-style wording.

## See the difference

The pictures under [Ready kits and tools](#ready-kits-and-tools) are from the running game. The others are mockups drawn from the skill's own
assets: left or top is what AI usually makes, right or bottom is the same thing with the skill.

### 12 art styles, one kit

<img src="skills/minecraft-art-styles/preview/before_after.png" alt="12 art styles, one kit: before and after" width="100%">

Recoloring the AI panel is not a style. Each style has its own ramps, frames, gauge shape, icons and particles. Pick one that fits the mod. Skill: [`minecraft-art-styles`](skills/minecraft-art-styles/SKILL.md) · [full gallery](skills/minecraft-art-styles/gallery.png)

### GUI and HUD

#### GUIs, HUDs and overlays that belong to one mod

<img src="skills/minecraft-gui-art/preview/for_people.png" alt="Six requests, each with the safe answer and three different drawn directions" width="100%">

Ask for a GUI, a HUD or an overlay and you first get three quick sketches of really different ideas. You pick one, and only that one is drawn in full, with its states and the code for Forge 1.20.1 or NeoForge 1.21.1. The pictures show what can come out; they are not presets. Drawn outside the game at real GUI size. The code has not run in the game yet, so try it in a test world first. Skills: [`minecraft-gui-art`](skills/minecraft-gui-art/SKILL.md), [`minecraft-overlay-art`](skills/minecraft-overlay-art/SKILL.md)

The three below keep the vanilla look, for mods that should feel like part of the base game.

#### Vanilla-look HUD elements

<img src="skills/minecraft-hud-patterns/examples/preview/before_after.png" alt="HUD elements: before and after" width="100%">

Orb rows, cell gauges, cooldown slots, wheels and in-world markers, placed where vanilla leaves room. Skill: [`minecraft-hud-patterns`](skills/minecraft-hud-patterns/SKILL.md)

#### Vanilla-look screens, and the code under every GUI

<img src="skills/minecraft-gui-hud/preview/before_after.png" alt="Screens and HUD basics: before and after" width="100%">

Nine-slice sprites, the vanilla GUI palette and HUD registration for each loader. Skill: [`minecraft-gui-hud`](skills/minecraft-gui-hud/SKILL.md)

#### Vanilla-look container screens

<img src="skills/minecraft-container-screens/examples/preview/before_after.png" alt="Container screens: before and after" width="100%">

Chests and machines on the 18 px slot grid, with drawn arrows, flames and gauges. Skill: [`minecraft-container-screens`](skills/minecraft-container-screens/SKILL.md)

#### Tooltips and guide books

<img src="skills/minecraft-books-tooltips/examples/before_after/before_after_mockup.png" alt="Tooltips and guide books: before and after" width="100%">

Short vanilla-style tooltips, and guide books that look like books. Skill: [`minecraft-books-tooltips`](skills/minecraft-books-tooltips/SKILL.md)

### Effects, feel and sound

#### Ability effects

<img src="skills/minecraft-ability-vfx/preview/before_after.gif" alt="Ability effects: before and after" width="100%">

A few hand-drawn, frame-animated sprites instead of a 360-particle ring or a smooth glow. Skill: [`minecraft-ability-vfx`](skills/minecraft-ability-vfx/SKILL.md) · [still frames](skills/minecraft-ability-vfx/preview/before_after.png)

#### Shaders for abilities

<img src="skills/minecraft-shader-vfx/preview/before_after.gif" alt="Shaders for abilities: before and after" width="100%">

Pixelated, uneven, few colours, stepped in ticks: 46 core shaders for slashes, beams, shields, rifts, domains, screens, mobs and items, each with a drawn fallback for shader packs. Skill: [`minecraft-shader-vfx`](skills/minecraft-shader-vfx/SKILL.md) · [still](skills/minecraft-shader-vfx/preview/before_after.png) · [all of them](skills/minecraft-shader-vfx/preview/all_shaders.png)

<p>
  <img src="skills/minecraft-shader-vfx/preview/scene_slash.gif" alt="slash" width="32%">
  <img src="skills/minecraft-shader-vfx/preview/scene_beam.gif" alt="beam" width="32%">
  <img src="skills/minecraft-shader-vfx/preview/scene_slam.gif" alt="ground slam" width="32%">
</p>
<img src="skills/minecraft-shader-vfx/preview/zone_effects.gif" alt="shield, aura, rift, void pool, danger zone, domain" width="100%">

These pictures are drawn outside the game, in a small test scene. The effects of this skill, the slashes and the quads also ran in the real game on
29 December 2026, in a test mod for NeoForge 1.21.1 and Forge 1.20.1. Not tried yet: Fabric, shader packs (Iris, Oculus), a real
graphics card (the test used a software renderer) and multiplayer.

#### Weapon slashes

<img src="skills/minecraft-slash-vfx/preview/slash.gif" alt="Layered slash, crit and claw, from outside and in first person" width="100%">

A drawn stroke that sweeps, tears into scratches and leaves air, sparks and one impact line, in seven cheap layers. The server hits each target on the tick the edge reaches it. Sword, combo, crit and claw looks. Skill: [`minecraft-slash-vfx`](skills/minecraft-slash-vfx/SKILL.md) · [layer by layer](skills/minecraft-slash-vfx/preview/layers.png)

#### Effects on quads

<img src="skills/minecraft-client-vfx/preview/before_after.png" alt="Effects on quads: before and after" width="100%">

Trails, beams and ground cracks as a few textured quads at 16 texels per block, with one effect manager and one small packet instead of hundreds of particles. Skill: [`minecraft-client-vfx`](skills/minecraft-client-vfx/SKILL.md) · [moving](skills/minecraft-client-vfx/preview/ground_slam.gif)

#### Effect kits by style

<img src="skills/minecraft-vfx-style-kits/examples/before-after.png" alt="Effect kits by style: before and after" width="100%">

Finished effects per style, element and anime ability, with particle sheets ready to use. Skill: [`minecraft-vfx-style-kits`](skills/minecraft-vfx-style-kits/SKILL.md)

#### Game feel

<img src="skills/minecraft-game-feel/preview/slam_before_after.gif" alt="Game feel: before and after" width="100%">

Wind-up, hit-stop, knockback and camera timing, so an attack lands instead of just happening. Skill: [`minecraft-game-feel`](skills/minecraft-game-feel/SKILL.md) · [keyframes](skills/minecraft-game-feel/preview/slam_before_after_keyframes.png)

#### Sound

<img src="skills/minecraft-sound-design/preview/compare.png" alt="Sound: before and after" width="100%">

Short layered sounds that fit the game, not trailer whooshes. Skill: [`minecraft-sound-design`](skills/minecraft-sound-design/SKILL.md) · [listen to the before and after](skills/minecraft-sound-design/preview/listen/)

### Ready kits and tools

A script puts a kit into a Forge 1.20.1 or NeoForge 1.21.1 mod, and one file holds its numbers. You ask in plain words, for the first time or for a change.
All of it ran in the real game at the end of December 2026 and on 1 January 2027, on GitHub's machines. Not tried with any of them: a real graphics card (the
test used a software renderer), a shader pack, several people playing on one server, a real MCreator workspace. Each kit ran in a mod of its own; all four in one mod
were only checked on files. Fabric has no ready wiring.

#### Impact frame

<img src="skills/minecraft-impact-frame/preview/impact_frame.png" alt="An impact frame in the running game: wind-up, dark page, light page, hit-stop, release" width="100%">

From the running game. Wind-up, silence, freeze frame with two contrast pages, hit-stop, shake, follow-through and layered sound on one clock. One script puts it into a Forge 1.20.1 or NeoForge 1.21.1 mod, one file holds every number. Ask for "an impact frame on my sword's crits", then for "harder", "red" or "no flash". Seen in the real game on both loaders on 30 December 2026, one player, software renderer; not tried with a real graphics card, a shader pack, a second player or on Fabric, which has no ready wiring. The orange slash in the picture is not part of it. Skill: [`minecraft-impact-frame`](skills/minecraft-impact-frame/SKILL.md)

#### Abilities

<img src="skills/minecraft-ability-kits/preview/abilities.png" alt="Beam, dash, charged blow and domain in the running game" width="100%">

Beam, dash, charged blow, domain. Each with wind-up, release and aftermath, damage and cooldown on the server, its own sounds, and a drawn version for shader packs. One colour is enough, the other shades are made from it. Ask for "a blue beam on my staff", then for "longer", "red" or "less shaking". Skill: [`minecraft-ability-kits`](skills/minecraft-ability-kits/SKILL.md)

#### Boss fights

<img src="skills/minecraft-boss-kit/preview/boss_kit.png" alt="A boss fight in the running game: ground mark, spikes, ring, arena" width="100%">

Phases, attack choice, stun, health bar, an arena that gives its blocks back, reset and saving. The area painted on the ground is exactly the area that hurts. You say what the boss is, and choose its body, attacks and numbers. Vanilla or GeckoLib model. The frost giant in the picture is the example, not the boss every mod should have. Skill: [`minecraft-boss-kit`](skills/minecraft-boss-kit/SKILL.md)

#### Effect editor

<img src="skills/minecraft-effect-editor/preview/effect_editor.png" alt="Sliders for an effect in the running game, and the effect in its new colour" width="100%">
<img src="skills/minecraft-effect-editor/preview/slash_drawing.png" alt="A slash drawn by hand, and a sword that cuts with it" width="100%">

Sliders in the game for every number and colour of an effect, with replay, and a Save that writes into the Java file. And a screen where players draw the slash of their own sword. Skill: [`minecraft-effect-editor`](skills/minecraft-effect-editor/SKILL.md)

#### Self-test

<img src="skills/minecraft-self-test/preview/before-after.jpg" alt="Bugs found by playing the mod, and the same scenes after the fix" width="100%">

"Test my mod": builds it, starts the real game, tries every item, block, mob and key, films it, reads the log, looks at the pictures, fixes what is wrong and plays again. In two test mods with 24 planted bugs it found all of them. It has not run on a Windows PC yet. Skill: [`minecraft-self-test`](skills/minecraft-self-test/SKILL.md)

#### Port from Forge 1.20.1 to NeoForge 1.21.1

<img src="skills/minecraft-port-1201-1211/preview/port.png" alt="The same scenes in the old mod and in its port" width="70%">

Scripts change what is certain, guides cover the rest. Then the content of both versions is listed inside the game and compared: numbers, drops, recipes, tags. Tried on four mods of our own, not on a large one. Skill: [`minecraft-port-1201-1211`](skills/minecraft-port-1201-1211/SKILL.md)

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

## The right words

Ten of the skills are vocabularies. An AI asked for something "epic" gives everyone the
same thing. The word a professional would use, with a number behind it, gives a decision.

| Instead of | Say |
|---|---|
| "Make the hammer smash more impactful." | "8 ticks **startup**, 1 **active**, 12 **recovery**. On hit: 2 ticks of **hit-stop** for attacker and target, one **radial falloff** knockback, Y at most 0.35. On a miss: ground thud only." |
| "Make a cool void sword texture." | "**Silhouette** first. Dark metal in 3 **planes**, **hue-shifted** ramp, **selective outline**, one 3 px **accent** in the guard. No **pillow shading**, no halo." |
| "Add a natural looking ruin." | "**Massing** in 2 volumes, `beard_thin`, **ruin logic**: roof gone first, walls step down 6 to 1, rubble slope inside. Mossy blocks in **clusters** of 3 to 7 at the base." |

Every entry has the meaning, what changes on screen, a prompt line to paste, the real class
or JSON field per loader, and when the term makes things worse.
Start with [the 50 terms that change the most](skills/minecraft-anti-ai-style/references/top-terms.md)
or look through [all 781 terms](docs/TERMS.md). You can paste the lines into any AI, or
let the skills rewrite your request for you.

## Install

The skills use the open [Agent Skills](https://agentskills.io/specification) format, so
the same folders work in Claude Code and in Codex. Only the folder you copy them to differs.

| | All your projects | One mod project |
|---|---|---|
| **Claude Code** | `~/.claude/skills/` | `<mod>/.claude/skills/` |
| **Codex** | `~/.agents/skills/` | `<mod>/.agents/skills/` |

On Windows, `~` is your user folder (`%USERPROFILE%`). Copy all the skill folders, since
they use each other's scripts and references.

### Claude Code

```bash
git clone https://github.com/Efkrdnz/minecraft-mod-anti-ai.git
mkdir -p ~/.claude/skills
cp -r minecraft-mod-anti-ai/skills/* ~/.claude/skills/
```

Windows PowerShell:

```powershell
git clone https://github.com/Efkrdnz/minecraft-mod-anti-ai.git
New-Item -ItemType Directory -Force "$HOME\.claude\skills" | Out-Null
Copy-Item -Recurse -Force minecraft-mod-anti-ai\skills\* "$HOME\.claude\skills\"
```

The repo also has a `.claude-plugin/plugin.json`, so a plugin marketplace can list it.

### Codex

```bash
git clone https://github.com/Efkrdnz/minecraft-mod-anti-ai.git
mkdir -p ~/.agents/skills
cp -r minecraft-mod-anti-ai/skills/* ~/.agents/skills/
```

Windows PowerShell:

```powershell
git clone https://github.com/Efkrdnz/minecraft-mod-anti-ai.git
New-Item -ItemType Directory -Force "$HOME\.agents\skills" | Out-Null
Copy-Item -Recurse -Force minecraft-mod-anti-ai\skills\* "$HOME\.agents\skills\"
```

Run `/skills` to see them. If they are missing, restart Codex.

Since version 0.176.0 the Codex CLI starts with only the skill names, not the
descriptions, so it can miss a skill that fits. Do one of these:

- Put this line in your mod's `AGENTS.md` (works in every version):
  `For any Minecraft mod work, use the minecraft-anti-ai-style skill first and follow its table.`
- Or turn the descriptions back on in `~/.codex/config.toml`, then restart Codex:

  ```toml
  [features]
  omit_skill_descriptions = false
  ```

Checked on 1 January 2027: Codex CLI 0.180.0 and Claude Code 2.1.358 both listed the
36 skills of that day from these folders. `minecraft-gui-art` and `minecraft-overlay-art` came
after that, in the same format.

Sources: [Codex skills](https://learn.chatgpt.com/docs/build-skills),
[Claude Code skills](https://code.claude.com/docs/en/skills).

### Using them

Work as usual. The matching skill loads when you ask for a GUI, an ability, a texture or
item names. To pick one yourself, type `/minecraft-ai-tells-audit` in Claude Code or
`$minecraft-ai-tells-audit` in Codex, or just ask: "use the minecraft-ai-tells-audit
skill on this mod".

## All skills

Start with `minecraft-anti-ai-style` (always on) and `minecraft-art-styles` (pick the
mod's look). The rest load by themselves when the work matches.

### Making things

| Skill | Use it for | Before / after |
|---|---|---|
| [`minecraft-anti-ai-style`](skills/minecraft-anti-ai-style/SKILL.md) | Always-on house style and the 10 main tells. Routes to the others. | [preview](skills/minecraft-anti-ai-style/preview/before_after.png) |
| [`minecraft-art-styles`](skills/minecraft-art-styles/SKILL.md) | 12 drawn styles (vanilla, rustic, arcane, tech, nature, eldritch, infernal, frost, celestial, steampunk, system, cozy) with palettes, frames, gauges, icons and particles, and how to pick one. | [preview](skills/minecraft-art-styles/preview/before_after.png), [gallery](skills/minecraft-art-styles/gallery.png) |
| [`minecraft-gui-art`](skills/minecraft-gui-art/SKILL.md) | Any GUI, menu or HUD with its own look: three sketches first, then the picked one drawn in full with states and loader code. | [picture](skills/minecraft-gui-art/preview/for_people.png) |
| [`minecraft-overlay-art`](skills/minecraft-overlay-art/SKILL.md) | Full-screen layers: rage, curse, domain, low health, charge. Uses the edges, keeps the view free. | [picture](skills/minecraft-gui-art/preview/for_people.png) |
| [`minecraft-gui-hud`](skills/minecraft-gui-hud/SKILL.md) | Vanilla-look screens, and the code under every GUI: vanilla palette, nine-slice, HUD registration per loader. | [preview](skills/minecraft-gui-hud/preview/before_after.png) |
| [`minecraft-hud-patterns`](skills/minecraft-hud-patterns/SKILL.md) | Vanilla-look HUD elements, and where they fit: orb rows, cell gauges, cooldown slots, radial wheels, crosshair and in-world markers, placement. | [preview](skills/minecraft-hud-patterns/examples/preview/before_after.png) |
| [`minecraft-container-screens`](skills/minecraft-container-screens/SKILL.md) | Vanilla-look chests, machines, crafting stations: 18 px slot grid, progress arrows, fluid and energy gauges, tabs. | [preview](skills/minecraft-container-screens/examples/preview/before_after.png) |
| [`minecraft-books-tooltips`](skills/minecraft-books-tooltips/SKILL.md) | Tooltips, Patchouli-style guide books, scrolls, codex and advancement screens. | [preview](skills/minecraft-books-tooltips/examples/before_after/before_after_mockup.png) |
| [`minecraft-ability-vfx`](skills/minecraft-ability-vfx/SKILL.md) | Effect rules: sprite particles instead of math loops and smooth glow, when a shader is right, effect archetypes, motion and timing. | [preview](skills/minecraft-ability-vfx/preview/before_after.png), [gif](skills/minecraft-ability-vfx/preview/before_after.gif) |
| [`minecraft-client-vfx`](skills/minecraft-client-vfx/SKILL.md) | Effects drawn in the world by code: quads, billboards, trails, beams, decals, effect manager, packets, performance, libraries. Java for Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1. | [preview](skills/minecraft-client-vfx/preview/before_after.png), [gif](skills/minecraft-client-vfx/preview/ground_slam.gif) |
| [`minecraft-shader-vfx`](skills/minecraft-shader-vfx/SKILL.md) | Pixelated, uneven core shaders for attacks, zones, screens, mobs, items and icons, with fallback sheets, a preview tool and a style lint. | [preview](skills/minecraft-shader-vfx/preview/before_after.png), [gif](skills/minecraft-shader-vfx/preview/before_after.gif) |
| [`minecraft-slash-vfx`](skills/minecraft-slash-vfx/SKILL.md) | Weapon slashes, combos, crits and claws in layers: sweep, erosion, hot edge, wind, sparks, impact line, with the server hit test. | [gif](skills/minecraft-slash-vfx/preview/slash.gif), [layers](skills/minecraft-slash-vfx/preview/layers.png) |
| [`minecraft-impact-frame`](skills/minecraft-impact-frame/SKILL.md) | Impact frame for a heavy hit, crit or finisher, ready to install in Forge 1.20.1 and NeoForge 1.21.1, tuned in one file. | [picture](skills/minecraft-impact-frame/preview/impact_frame.png) |
| [`minecraft-ability-kits`](skills/minecraft-ability-kits/SKILL.md) | Beam, dash, charged blow and domain as finished abilities, ready to install in Forge 1.20.1 and NeoForge 1.21.1. | [picture](skills/minecraft-ability-kits/preview/abilities.png) |
| [`minecraft-boss-kit`](skills/minecraft-boss-kit/SKILL.md) | A boss fight, ready to install: attacks with honest ground marks, phases, health bar, arena, reset. | [picture](skills/minecraft-boss-kit/preview/boss_kit.png) |
| [`minecraft-effect-editor`](skills/minecraft-effect-editor/SKILL.md) | Sliders in the game for your effects, and a screen where players draw their own slash. | [sliders](skills/minecraft-effect-editor/preview/effect_editor.png), [drawing](skills/minecraft-effect-editor/preview/slash_drawing.png) |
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

### Testing and porting

| Skill | Use it for | Picture |
|---|---|---|
| [`minecraft-self-test`](skills/minecraft-self-test/SKILL.md) | Playing the mod in the real game, finding what is broken, fixing it, until a round is clean. Forge 1.20.1 and NeoForge 1.21.1. | [picture](skills/minecraft-self-test/preview/before-after.jpg) |
| [`minecraft-port-1201-1211`](skills/minecraft-port-1201-1211/SKILL.md) | Moving a mod from Forge 1.20.1 to NeoForge 1.21.1 and comparing both in the game. | [picture](skills/minecraft-port-1201-1211/preview/port.png) |

### Finding the words

| Skill | Terms for |
|---|---|
| [`minecraft-terms-vfx`](skills/minecraft-terms-vfx/SKILL.md) | Particles, projectiles, beams, trails, auras, impacts, screen effects. |
| [`minecraft-terms-textures`](skills/minecraft-terms-textures/SKILL.md) | Pixel art, color, light, materials, items, blocks, armor, `.mcmeta`. |
| [`minecraft-terms-animation`](skills/minecraft-terms-animation/SKILL.md) | Poses, timing, walk cycles, blending, GeckoLib, PlayerAnimator, vanilla keyframes. |
| [`minecraft-terms-models-rendering`](skills/minecraft-terms-models-rendering/SKILL.md) | Model form, Blockbench, UV, render types, light, block entity renderers, shaders. |
| [`minecraft-terms-gui-hud`](skills/minecraft-terms-gui-hud/SKILL.md) | Panels, HUD elements, screens, tooltips, usability. |
| [`minecraft-terms-combat-feel`](skills/minecraft-terms-combat-feel/SKILL.md) | Hit feedback, timing, camera, input, defense, movement, networking of abilities. |
| [`minecraft-terms-sound`](skills/minecraft-terms-sound/SKILL.md) | Sound layers, variation, range, mixing, ambience, music. |
| [`minecraft-terms-worldgen-building`](skills/minecraft-terms-worldgen-building/SKILL.md) | Terrain, biomes, structures, building style, level design. |
| [`minecraft-terms-mobs-bosses`](skills/minecraft-terms-mobs-bosses/SKILL.md) | Creature design, mob AI, readable attacks, boss fights, spawning. |
| [`minecraft-terms-systems-code`](skills/minecraft-terms-systems-code/SKILL.md) | Balance, progression, economy, mod architecture, code quality. |

## Tools

- `skills/minecraft-pixel-art/scripts/pixelgrid.py`: write pixel art as an ASCII grid
  with a palette, get PNG frames, sprite strips, `.png.mcmeta` and enlarged previews.
- `skills/minecraft-pixel-art/scripts/texture_lint.py`: flags textures with too many
  colors, gradients, soft alpha, pure-black outlines, or the flat "AI panel".
- `skills/minecraft-art-styles/scripts/render_gallery.py`: renders the style assets
  to PNGs, lints them and draws the gallery.
- `skills/minecraft-gui-art/scripts/`: `paint.py` and `lettering.py` draw shapes, materials and
  titles at GUI pixels, `scene.py` shows them over a stand-in world in five window shapes,
  `export.py` writes the sprites, `check.py` tests size, slots and reading, `install.py` puts the
  Java into a mod. The drawing scripts need numpy and Pillow.
- `skills/minecraft-container-screens/scripts/compose_screen.py`: builds a container
  screen texture from drawn .grid parts placed by a small JSON layout.
- `skills/minecraft-item-block-textures/scripts/ramp_check.py` and `tile_check.py`:
  check a shading
  ramp's contrast and hue shift, and that a block texture tiles without seams.
- `skills/minecraft-sound-design/scripts/sound_lint.py`: checks sounds.json for
  missing subtitles and other common mistakes.
- `skills/minecraft-worldgen-structures/scripts/worldgen_lint.py`: checks structure
  NBT and worldgen JSON for common mistakes.
- `skills/minecraft-ai-tells-audit/scripts/find_tells.py`: searches a mod's source and
  lang files for AI-look patterns (fill-only GUIs, sine pulsing, 360-degree
  particle loops, smooth shader maths, chat spam, hype words, emoji).
- `skills/minecraft-shader-vfx/scripts/`: `shader_check.py` compiles core shaders without the game,
  `shader_preview.py` draws them to PNG and GIF, `style_lint.py` flags smooth gradients, missing texel snap,
  too many colours and computed symmetry. These three also need numpy and moderngl.

- `scripts/install.py` in `minecraft-impact-frame`, `minecraft-ability-kits`, `minecraft-boss-kit` and `minecraft-effect-editor`: put the kit into a mod.
  They keep your settings files, so they can run again after an update.
- `skills/minecraft-self-test/scripts/selftest.py`: plays a mod and writes the report.
- `skills/minecraft-port-1201-1211/scripts/port.py`: writes the port into a new folder, with notes for what is left.

- `tools/check_skills.py`: checks every skill against the shared Agent Skills format
  (names, descriptions, links, sizes), for anyone who edits or adds a skill.
- `tools/make_term_index.py`: rebuilds [docs/TERMS.md](docs/TERMS.md) from the term entries.

The image scripts need Pillow, the boss model script also numpy: `python -m pip install pillow numpy`. The installers, the self-test and the port
need nothing but Python 3.8.

## Version facts

Loader and version API details were checked against primary sources; see
[VERIFIED_FACTS.md](VERIFIED_FACTS.md). Each `minecraft-terms-` skill lists its own sources
and open points in `references/sources.md`. Claims that could not be confirmed keep a
"verify" note. Numbers in the prompt lines are starting points to tune in game.

## Philosophy

- Minecraft is pixel art. Draw it, don't compute it.
- Copy vanilla's habits, not its assets.
- Fewer, drawn things beat many generated things.
- A shader is fine when it looks drawn: whole texels, few colours, uneven, stepped.
- Defaults, not bans: if you want a smooth look or a modern UI, ask for it.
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
