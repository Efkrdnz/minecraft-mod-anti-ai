# Scripts

Check, preview and measure Minecraft core shaders (1.17 to 1.21.1 JSON programs) without the game. Plain Python 3.8 or later.
Ask the user before you install the three packages:

    python -m pip install moderngl numpy pillow

On Linux without a screen the tools start themselves under `xvfb-run`. Without any graphics, `shader_check.py DIR --no-gl` still does
the text checks. They were run on Linux only; Windows and macOS are not tried yet.

| Script | Use |
|---|---|
| `shader_check.py DIR` | compile and link for both versions; do JSON, GLSL and vertex elements agree; does it survive the switched-off fog of hand and GUI |
| `shader_preview.py DIR -o out/` | pictures and a GIF, by day and by night, next to a player |
| `style_lint.py DIR` | texel snap, colours, smooth ramps, haze, computed symmetry, sliding motion |
| `irregularity.py DIR` | how uneven the shape is, over several seeds |
| `make_ramp.py`, `make_ramps.py` | one hue-shifted ramp; the 12-row ramp texture of the attack shaders |
| `make_scar.py`, `mask_from_letters.py`, `draw_map.py` | masks and drawn maps, from the letter and stroke files in `art/` |
| `bake_attack_sheets.py`, `bake_entity_sheets.py`, `zone_scene.py --bake` | fallback sheets for shader packs |
| `mcglsl.py` | shared by the others. Copy it along |

`DIR` is an assets folder, a shader folder or one program `.json`. A lone `.fsh` works too. `#moj_import <fog.glsl>`, `light`, `matrix`
and `projection` are replaced by stand-ins with the same function names, because Mojang's files are not ours to ship.

## NAME.preview.json

Put it beside the program so everybody sees the same preview. All keys are optional.
A mod does not have to ship these files. For a program without one the tools take the file of the same name from this skill or a skill
beside it, with the mod's own textures where they exist. If there is none and nothing is drawn, `style_lint.py` says `skip`: that program was not checked.

```json
{
  "quad": [3, 3],
  "texels": 16,
  "ticks": 20,
  "mesh": "ground",
  "at": [0, 0.02, 0.5],
  "blend": "additive",
  "seed": 7,
  "still_tick": 12,
  "color": [1, 1, 1, 1],
  "textures": { "Sampler0": "../../textures/effect/slash.png" },
  "uniforms": { "Progress": "p", "Seed": "seed", "Grid": [48, 48], "Frame": "floor(t / 2)" },
  "lint_allow": { "symmetry": "one short reason why this effect may be mirrored" }
}
```

- `quad` is the size in blocks, `texels` counts per block. `"grid": [48, 48]` sets the texels of the whole
  quad instead.
- `mesh`: quad, billboard, wall, ground, beam (two crossed quads, V along the beam), cross, box,
  cylinder, sphere, ribbon (uneven arc, U along it), or a JSON file: a list of
  `{"pos": [4 points], "uv": [4 pairs]}`, corners top left, bottom left, bottom right, top right.
- Expressions: `t` tick, `p` 0 to 1 over the life, `T` life, `seed`, `pi`, and sin, cos, floor, ceil,
  abs, min, max, sqrt, round, clamp, step, mix, `steps(x, n)`.
- `uv` and `uv1` also take two corners, `[[u, v], [u, v]]`: top left and bottom right. `color_top` gives the upper edge its own data.
- Vertex data, all may be expressions: `color` (for example `[1, 1, 1, "1 - p"]` when alpha carries the
  age), `uv_scale` (`[3, 3]` when UV0 is in blocks), `uv1`, `uv2` (light), `normal`.
- `blend`: alpha, additive, additive_one, none. Without it the program JSON decides.
- The game's own uniforms (matrices, ColorModulator, GameTime, fog, ScreenSize) are filled in.
  Without settings the vertex colour is white, light is full, fog starts far away.

## Style limits

| Check | Warns above | Fails above |
|---|---|---|
| texels that are not one flat colour | 0.5% | 3% |
| colours over the whole life | 12 | 24 |
| alpha levels | 5 | 9 |
| colour changes that are tiny steps (smooth ramp) | 25% | 45% |
| share that is a faint glow | 35% | 60% |
| symmetry: mirror, half turn, quarter turn, perfect ring | 0.85 | 0.95 |
| equal arms: 3 to 16 spokes, spikes or petals at equal steps | 0.55 | 0.75 |
| slides on every rendered frame | warns only | |

The limits are this set's own starting values, set on the samples. A pass means no known
problem. It does not mean the effect looks good: open the pictures.

## What this does not prove

- Not the game. The first run in the game found three faults that every preview had passed: fog in the hand, an effect hidden in the body,
  and a blend that spilled into the vignette. The tools now look for the first and the last.
- One driver so far (Mesa llvmpipe). NVIDIA, AMD and macOS can reject or accept other things.
- The Java. `gradlew compileJava` in the mod is the check for that.
- Shader packs, sorting against water, and frame time.
