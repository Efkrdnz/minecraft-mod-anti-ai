---
name: minecraft-anti-ai-style
description: "Read first for ANY Minecraft mod work (Forge, NeoForge, Fabric, MCreator) that changes what the player sees, hears or reads: GUI, abilities, particles, textures, mobs, names. House style against the AI-made look; routes to the other skills."
---

# Minecraft anti-AI style (read first)

AI-written mods are easy to spot. Not because the code is bad, but because every
AI makes the same visual and writing choices. This skill is the short list of those
choices and what a human modder does instead. The other skills in this set go deep:

| Working on | Load |
|---|---|
| Choosing the mod's look (palette, particle shapes, plain frames and gauges) | `minecraft-art-styles` (do this first for a new mod) |
| **Any GUI, HUD, menu, bar, boss bar, skill tree or shop that is to be made or look better** | `minecraft-gui-art` (first, and it says when it needs the next three) |
| A full-screen layer: rage, domain, charge, damage, finisher | `minecraft-overlay-art` |
| Vanilla-look UI, config screens, nine-slice, widgets, HUD registration per loader | `minecraft-gui-hud` |
| How HUD parts behave: cooldown slots, combos, wheels, in-world markers | `minecraft-hud-patterns` |
| Slots, menus and syncing of chests and machines | `minecraft-container-screens` |
| Tooltips, guide books, scrolls, codex and advancement screens | `minecraft-books-tooltips` |
| Abilities, spells, particles, projectiles, beams (the rules, sprite effects) | `minecraft-ability-vfx` |
| Effects drawn in the world by code: quads, trails, decals, packets, FPS | `minecraft-client-vfx` |
| A weapon slash, combo, crit or claw attack | `minecraft-slash-vfx` |
| An impact frame, a hit that should feel heavy, a finisher; or changing one | `minecraft-impact-frame` |
| A finished beam, dash, charged blow or domain on an item or key; or changing one | `minecraft-ability-kits` |
| A boss fight: attacks, ground warnings, phases, health bar, arena; or changing one | `minecraft-boss-kit` |
| Tuning effects in the game with sliders, or players drawing their own slash | `minecraft-effect-editor` |
| Custom shaders: beam, shield, rift, dissolve, screen effects | `minecraft-shader-vfx` |
| A finished effect in a given style, element or anime look | `minecraft-vfx-style-kits` |
| Timing, hit-stop, knockback, camera, animation of an action | `minecraft-game-feel` |
| Any sound, sounds.json, subtitles | `minecraft-sound-design` |
| Any PNG: how to draw it as a pixel grid, and the lint | `minecraft-pixel-art` |
| Items, blocks, ores, tools, tiling | `minecraft-item-block-textures` |
| Mobs, bosses, models, entity textures, animations | `minecraft-entity-design` |
| Armor, trims, Curios/Trinkets/Accessories items | `minecraft-armor-wearables` |
| Structures, ores, features, biomes, dimensions, loot | `minecraft-worldgen-structures` |
| Names, lang files, lore, chat/action bar messages | `minecraft-content-voice` |
| Reviewing a finished feature or a whole mod | `minecraft-ai-tells-audit` |
| Does it work? Playing the mod in the real game, finding and fixing errors | `minecraft-self-test` |
| Moving a mod from Forge 1.20.1 to NeoForge 1.21.1 | `minecraft-port-1201-1211` |

## Turn vague words into exact terms

"Epic", "cool", "polished" and "more detailed" pull every AI to the same look. Before you
build, swap them for professional terms with numbers. If the request is vague, read
`references/top-terms.md` (50 terms) or the vocabulary skill of the area, rewrite the
request in two or three lines, show it to the user once, and build from it. Do not quiz
the user term by term.

| Area | Vocabulary skill |
|---|---|
| Particles, projectiles, beams, impacts, screen effects | `minecraft-terms-vfx` |
| Pixel art, item, block and armor textures | `minecraft-terms-textures` |
| Player, mob, item and block animation | `minecraft-terms-animation` |
| Models, UV, render types, light, shaders | `minecraft-terms-models-rendering` |
| Screens, HUD, menus, tooltips, UX | `minecraft-terms-gui-hud` |
| Hits, timing, camera, dodges, movement | `minecraft-terms-combat-feel` |
| Effects, ambience, music, mixing | `minecraft-terms-sound` |
| Terrain, biomes, structures, building style | `minecraft-terms-worldgen-building` |
| Creature design, mob AI, boss fights | `minecraft-terms-mobs-bosses` |
| Balance, progression, content scope, code quality | `minecraft-terms-systems-code` |

These hold the words. The skills in the first table hold the procedure: use both.

If a skill in the tables did not load by itself, read `../<skill-name>/SKILL.md`. Paths in
these skills start at the skill's own folder, not at the mod project. Where `python` is
not found, use `python3` (macOS, Linux) or `py` (Windows).

## The core rule

**Minecraft is a pixel-art game. Everything the player sees should look like it was
drawn on a pixel grid by a person, at the same resolution and in the same style as
vanilla.** If you are about to draw something with `fill()`, `Math.sin()`, a gradient,
a loop of 360 particles, or a smooth GLSL shader, stop and ask: "Would Mojang have shipped a
texture here?" The answer is almost always yes. If only a shader can do it, make it look
like a drawn texture: `minecraft-shader-vfx`.

## The ten tells (never ship these by default)

1. **The "AI panel"**: black or near-black translucent rectangle, 1px bright colored
   border, a same-colored fill bar inside it. Every AI overlay looks like this.
2. **UI drawn only with `fill()`/`fillGradient()`** instead of textures, nine-slice
   sprites, or vanilla widgets.
3. **Smooth, sub-pixel, sine-wave everything**: pulsing alpha, glowing outlines,
   eased slide-ins, rotating rings. Vanilla animates in frames, not curves.
4. **Math-shape particles**: perfect rings, helixes, spirals and spheres made by
   looping `cos/sin` over hundreds of `DustParticleOptions`/`END_ROD`/`ENCHANT`.
5. **Smooth shaders**: fresnel, bloom, noise-scrolled "energy", hyper-real glow, perfect
   rings. They clash with the art style, and vanish when a shader pack is on.
6. **No custom textures at all**: abilities reuse vanilla particles only; items have
   placeholder or recolored textures; GUI has no PNG.
7. **One accent color for everything** (usually orange, cyan or purple) at full
   saturation, plus pure black and pure white.
8. **Epic-fantasy names and lore**: "Ethereal Blade of the Void", "Unleash the power
   of...", gray italic lore on every item, ✦ ⚡ ★ symbols.
9. **Chat spam feedback**: `§6[ModName]§r Ability activated!`, "Cooldown: 3.2s".
10. **Centered, symmetric, evenly padded layouts** with round-number sizes
    (200x150, padding 10). A rectangle with content in it, however well drawn, is still this.

## What to do instead (summary)

- Pick one style from `minecraft-art-styles` and keep every asset in it.
- A GUI or HUD is a drawn thing of the mod's world, in variants to pick from (see
  `minecraft-gui-art`). Vanilla widgets and nine-slice panels for config screens
  (see `minecraft-gui-hud`).
- Make effects out of a few hand-drawn, frame-animated sprite particles, plus one
  sound and maybe a short screen texture (see `minecraft-ability-vfx`). When that is not
  enough, a pixelated, uneven shader with a fallback sheet (see `minecraft-shader-vfx`).
- When you, the AI, must produce the art, write it as an explicit pixel grid with a
  small palette using `pixelgrid.py` from `minecraft-pixel-art`, never generate it with noise or
  gradients. (Large GUI and overlay art: `paint.py` from `minecraft-gui-art`, whose fields only
  shade shapes that you drew.) If it should really be drawn by the user, ship a clearly marked
  placeholder and say so (see `minecraft-pixel-art`).
- Keep words plain and short, like vanilla (see `minecraft-content-voice`).
- Before saying a feature is done, run the audit (`minecraft-ai-tells-audit`).

## How to talk about it with the user

- Say plainly when an asset is a placeholder you made and would look better drawn
  by hand. Do not pretend a script-generated texture is final art.
- If the user explicitly asks for a smooth shader, gradient or modern UI, do it. These are
  defaults, not bans. But mention the trade-off once.
