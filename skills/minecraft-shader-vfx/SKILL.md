---
name: minecraft-shader-vfx
description: "GLSL shaders for Minecraft mods in pixelated vanilla style: shield, aura, rift, beam, screen effects, dissolve, glint. Use when an effect needs or has a custom shader, or a shader looks smooth, symmetric or AI-made."
---

# Pixelated shaders for abilities

A shader is a way to draw changing pixels, not a way to escape them. Everything here ends as a few flat colours on a
grid of 16 texels per block, changes on whole ticks, and is lopsided on purpose. Nobody should be able to tell it from
a drawn sprite sheet, except that no two casts are the same.

Targets: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1. Later versions need changes: `references/pipeline-versions.md`.

## 1. Shader or drawn sheet?

| The effect | Use |
|---|---|
| looks the same every time (a spark, a small hit, a glowing orb) | drawn frames, `minecraft-ability-vfx`. No shader |
| only needs a quad in the right place (ribbon, decal, beam strip) | drawn texture on a quad, `minecraft-client-vfx`. No shader |
| must differ per cast, grow to any length, react to a hit, or dissolve a mob in its own texels | a shader from this skill |
| has depth behind a surface, or bends what is behind it | a shader from this skill |
| the user asked for a shader | a shader from this skill |

## 2. Rules that hold for every shader here

1. **Snap first.** The first line after reading the UV puts it on the texel grid. Every shape, noise and distance is computed
   from the snapped value. Square texels, 16 per block, worked out from the quad's size in blocks.
2. **One brightness value, 4 or 5 shades, a drawn ramp.** The colours come from a ramp texture or a short list. Hue shifts
   along it. No mix, no gradient.
3. **Hard edges.** A texel is there or `discard`. No `smoothstep` at the rim, no half alpha, no bloom, no additive halo.
4. **Whole ticks.** A picture holds 2 ticks or more, then changes at once. Movement is whole texels per step. No sine, no pulse.
5. **Uneven in at least three ways.** One heavy side, one part 1.5 times larger, 10 to 25 percent missing, a focus off the
   middle, unequal steps. Say in one line what breaks the symmetry.
6. **A seed per cast** from the server, so all players see the same shape and no two casts look alike.
7. **It ends by losing pieces**, from one side, in clumps of 3 to 6 texels. It does not fade.
8. **It sits in the world.** Dark shades take world light, only the top one or two shades are full-bright, fog comes last.
9. **It has a second path.** With an Iris or Oculus shader pack on, a mod's own core shader draws **nothing** in the world and
   logs nothing. Same quad, same ticks, a baked sheet on a vanilla render type. `VfxShaders.usable(name)` picks per frame.
10. **Vertex `Color` is data**: `r` time or progress, `g` seed, `b` and `a` whatever the family needs. So hundreds of quads go in
    one draw call.

## 3. Pick the family

| Wanted | Read | Programs |
|---|---|---|
| The main swing of a weapon, a combo, a crit, a claw | the skill `minecraft-slash-vfx` | `slash_stroke`, `slash_wind`, there |
| A whole beam, dash, charge or domain ability, working at once | the skill `minecraft-ability-kits` | its own, installed by script |
| Small one-quad slash, draw-cut, projectile and trail, beam, lightning, dash, impact, ground slam | `references/attack.md`, then the `attack-` file | `slash_arc`, `cut_line`, `orb_core`, `trail`, `beam`, `bolt`, `dash_streaks`, `afterimage`, `impact_burst`, `ground_crack`, `slam_wave` |
| Shield, aura, rift, void pool, magic circle, danger zone, domain, charge-up, summon | `references/zone.md`, then the `zone-` file | `ward_plate`, `ward_dome`, `aura_flame`, `void_rift`, `void_pool`, `ground_sigil`, `zone_rim`, `zone_wall`, `domain_shell`, `domain_sky`, `domain_floor`, `charge_core`, `summon_curtain` |
| Shockwave, small impact accent, palette shift, frost edge, low resolution, bent space | `references/screen.md` | `screen_shockwave`, `screen_impact`, `screen_palette`, `screen_edge`, `screen_lowres`, `world_ripple`, `world_rift` |
| Mob dissolve, hit flash, frost, burning, shadow takeover, item shine, charged blade, glowing block, cooldown icon | `references/model.md` | `entity_dissolve`, `entity_flash`, `entity_frost`, `entity_burn`, `entity_shadow`, `item_glint`, `item_charge`, `block_veins`, `gui_cooldown` |
| A small first example | `references/pipeline.md` | `scar` |
| Your own shape from building blocks | `references/uneven.md` | `broken_ring`, `ragged_burst`, `leaning_orb`, `shard_scatter`, `mask_erosion` |

Look at `preview/all_shaders.png` first. The recipes are starting points: change the shape, the ramp and the
heavy side for the ability, or every mod made with this skill will look alike.

## 4. Steps

1. **Say it in numbers.** Quad size in texels, life in ticks, ramp, what the ticks show, what is uneven. If the request is vague,
   take the nearest pair from `references/prompts.md`.
2. **Copy** the program (`.json`, `.fsh`), its vertex shader and the includes it imports from `assets/examplemod/shaders/` into
   `assets/<modid>/shaders/`. Replace `examplemod` in the files. Copy the ramp and the fallback sheets.
3. **Copy the Java** for your loader, listed below. It needs the effect manager and `ShaderPacks` of `minecraft-client-vfx`.
4. **Change the look.** Keep the snap, the ramp and the step logic. `references/pixel-look.md` and `references/uneven.md`
   explain each function.
5. **Check outside the game**, then look at the pictures yourself:

```
python scripts/shader_check.py  src/main/resources/assets
python scripts/style_lint.py    src/main/resources/assets
python scripts/shader_preview.py src/main/resources/assets/<modid>/shaders/core/my_effect.json -o out/
```

6. **Bake the fallback sheet** from the finished shader (`references/zone.md`, `references/attack.md`, `references/model.md` name the script).
7. **Check in the game** (`minecraft-self-test` plays and films it): day, night, water in front, first person, a second client, F3+T, and a shader pack. If you cannot run the
   game, say so and give the user that list.

## 5. Java

| Folder | What |
|---|---|
| `java/common/` | corner maths and timelines, no Minecraft classes |
| `java/client/` | `VfxShaders` (the list), render types, one class per family |
| `java/mc-1.20.1/`, `java/mc-1.21.1/` | the vertex and model calls that differ. Take one |
| `java/geckolib-1.20.1/`, `java/geckolib-1.21.1/` | dissolve and overlays on GeckoLib mobs. **Only if the mod depends on GeckoLib**, they do not compile without it |
| `java/samples/` | `SampleShapes`, to try the five shapes of `references/uneven.md`. Not for a finished mod |
| `java/forge-1.20.1/`, `java/neoforge-1.21.1/`, `java/fabric-1.21.1/` | registration and hooks. Take one |

All in package `com.example.examplemod.vfx`, Mojang names. Delete from `VfxShaders` what you do not ship: a listed program with
no file is logged as an error at every start. Loading, render types, shader packs, errors, MCreator: `references/pipeline.md` links the
details (`references/pipeline-loading.md`, `references/pipeline-render-types.md`, `references/pipeline-shader-packs.md`,
`references/pipeline-errors.md`, `references/pipeline-mcreator.md`).

## 6. Scripts

Plain Python 3 on Windows, macOS and Linux. The three checks need `pip install numpy pillow moderngl` and an OpenGL 3.3 driver.
Ask before you install anything on the user's computer. Details and the preview settings file: `scripts/README.md`.

| Script | Says |
|---|---|
| `scripts/shader_check.py` | does it compile and link for 1.20.1 and 1.21.1, do JSON and GLSL agree, is it right without fog (hand, GUI) |
| `scripts/shader_preview.py` | PNG frames, a tick sheet and a GIF on grass, stone or night |
| `scripts/style_lint.py` | smooth gradients, too many colours, no texel snap, mirror or wheel symmetry, sliding motion |
| `scripts/irregularity.py` | how uneven, over several seeds |
| `scripts/make_ramp.py` | a hue-shifted ramp strip |

A pass means nothing obvious is wrong. It does not mean the effect is good: look at it on grass, at game size.

## 7. Mistakes that come back

| You wrote | Write |
|---|---|
| `fract(gl_FragCoord.xy / 4.0)` to pixelate | snap the quad's own UV, or the pixels swim when the camera moves |
| `floor()` on the finished colour | snap the **input**, then compute |
| `sin(time * 6.0)` glow | a table of held values, one per step |
| ring = `abs(length(p) - r)` with even width | `asy_` functions: heavy side, gaps, wandering radius |
| noise with four octaves scrolling | one noise with 5-texel clumps, moved by whole texels |
| `additive`, bloom, white core | the brightest ramp shade on 5 to 10 percent of the texels |
| uniforms set per effect in one batch | vertex colour: a batch draws with the last uniform |
| `blend` only in the JSON | set it in the render type; 1.21.1 ignores the JSON value |
| `blend` one/zero in a core JSON | `srcalpha`, `1-srcalpha` and alpha 1; on 1.20.1 one/zero spills into the next thing drawn |
| `smoothstep(FogStart, FogEnd, d)` | `px_fog_amount`, or test `d <= FogStart` first: in the hand and the GUI FogStart is 3.4e38 |

## Tested so far

**Ran in the real game on 2026-12-29:** a test mod made of this skill and its two sisters was built and started on NeoForge 21.1.269 (1.21.1) and
Forge 47.4.0 (1.20.1). All core programs loaded, and every effect was drawn, once with its shader and once with its baked sheet.

**Not tried:** the post chain and GeckoLib classes, Fabric, a shader pack (Iris, Oculus), a real graphics card (it ran on a software renderer), two players or a dedicated
server, night, uneven ground, frame time. Say that to the user when you use it. Sources and the open list:
`references/sources.md`.

## See also

- `minecraft-ability-kits`: beam, dash, charged blow and domain as finished abilities. This skill is for single effects and for what those four do not cover.
- `minecraft-slash-vfx`: a layered weapon slash built on this skill.
- `minecraft-client-vfx`: the effect manager, quads, packets and performance this skill builds on.
- `minecraft-ability-vfx`: the rules, and drawn sprite effects, which are still the first choice.
- `minecraft-vfx-style-kits`: shapes, ramps and beats per style and element.
- `minecraft-impact-frame`: the impact frame of a heavy hit, ready to install. Use it for "add an impact frame", not `screen_impact`.
- `minecraft-overlay-art`: drawn full-screen layers (rage, domain, damage). `EdgeOverlay` here is only the plain edge; a screen shader lies under such a drawing.
- `minecraft-game-feel`: wind-up, hit-stop and shake for the same attack.
- `minecraft-pixel-art`: drawing the masks and ramps.
