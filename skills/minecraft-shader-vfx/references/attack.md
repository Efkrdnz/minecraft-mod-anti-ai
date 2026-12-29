# Attack effects with shaders on quads

Seven attack recipes and four anime-style kits, built from 11 small pixel shaders. Each effect is a
drawn-looking shape on one flat quad: 16 texels per block, one 5-step ramp, one new picture per tick,
opaque pixels only. No bloom, no additive blend, no smooth fade.

## Decide first: sprite or shader

A drawn sprite is the default (`minecraft-ability-vfx`). Take a shader when at least one is true:

| The effect... | Why the shader wins | Shader |
|---|---|---|
| changes length every cast | a stretched sprite has stretched pixels | `beam`, `bolt`, `trail`, `dash_streaks` |
| is seen many times a minute | a new seed gives a new drawing, no repeated picture | `impact_burst`, `slash_arc` |
| must redraw its own path | lightning in one quad with square pixels at any angle | `bolt` |
| comes in 6 or more elements | one ramp row per element instead of a sheet per element | all |
| recolours a model | the model's own texels are the pixel grid | `afterimage` |

Take the sprite when the shape has a **subject** (a claw, a flower, a face, a crest), when it is used by
one ability in one colour, or when nobody can test the shader in game. A hand-drawn 5-frame slash
beats `slash_arc` whenever someone can really draw it.

## The one contract all attack shaders share

`assets/examplemod/shaders/core/attack_quad.vsh` is the only vertex shader. Per-effect data rides in the vertices of
`DefaultVertexFormat.NEW_ENTITY`, not in uniforms, so 50 effects of one kind draw in one batch:

| Element | Holds |
|---|---|
| Position | relative to the camera |
| Color (4 bytes) | age in ticks, seed 0-255, life in ticks, ramp row |
| UV0 | **texel** coordinates: 0 to width, 0 to height. x runs along the action, y up |
| UV1 | quad size in texels (the overlay slot) |
| UV2 | packed light |
| Normal | x = `knob`, a free value from -1 to 1. Set it raw, without the pose |

- Quad size in blocks is always texels / 16. To make an effect bigger, give it more texels. Never scale the pose.
- Age is a whole tick. Do not add the partial tick: the 20 pictures per second are the style.
- Everything else is a uniform with its default in the shader's JSON (`Thickness`, `Arms`, `FlowTexels` ...).
  Change the JSON and press F3+T to tune it. A mod never has to set these from Java.
- Colours come from `textures/vfx/ramps.png`: 8 columns, one row per element. Columns 0 rim, 1 shade,
  2 body, 3 light, 4 hot, 5 accent. `scripts/make_ramps.py` writes it.

## Why the quads are opaque

Every fragment is either drawn at full alpha or discarded. That buys four things: the vanilla cutout
look, no sorting, no glow haze, and correct drawing behind water and glass, because the effects are
drawn **right after entities, before translucent blocks**, and write depth. If you need see-through,
remove texels; do not lower alpha.

## Files

| Shader | Quad (texels) | Life | Placement | Recipe |
|---|---|---|---|---|
| `slash_arc` | 56x36 | 6 | plane of the swing | `references/attack-slash.md` |
| `cut_line` | 96x14 | 10 | plane facing the attacker | `references/attack-slash.md` |
| `orb_core` | 20x16 | any | billboard, x along the flight | `references/attack-projectile.md` |
| `trail` | path x 10 | any | ribbon through past positions | `references/attack-projectile.md` |
| `beam` | length x 12 to 32 | hold + 7 | camera-facing ribbon | `references/attack-beam.md` |
| `bolt` | length x 28 | 6 | camera-facing ribbon, one per hop | `references/attack-lightning.md` |
| `dash_streaks` | length x 28 | 8 | camera-facing ribbon at body height | `references/attack-dash.md` |
| `afterimage` | the player model | 8-12 | stored poses | `references/attack-dash.md` |
| `impact_burst` | 24x24 or 40x40 | 6-8 | billboard, x along the blow | `references/attack-impact.md` |
| `ground_crack` | 64x64 or 96x96 | 60 | on the ground | `references/attack-slam.md` |
| `slam_wave` | 96x96 | 8 | on the ground | `references/attack-slam.md` |

- `references/attack-anime-kits.md`: four original abilities that chain these together, tick by tick.
- `java/common/`: `AttackFx` (one effect), `AttackGeometry` (corner maths), `AttackRecipes` (the timelines).
- `java/client/`: `AttackEffects` (tick and draw), `ProjectileVisual` (body and trail), `Afterimages`, `AttackTypes`.
- `java/mc-1.20.1/` and `java/mc-1.21.1/`: `AttackVertices` and `GhostModel`, the vertex calls that differ.
- `assets/examplemod/textures/vfx/fallback/`: baked sheets of the same shapes, 10 kinds in all 12 ramp rows. After changing a
  shader or a ramp run `python scripts/bake_attack_sheets.py fallback`, or name what you use: `fallback slash_arc=frost,rose`.
- `preview/attacks.png`: tick sheets. `preview/scene_slash.gif` and the other `scene_` files (half speed): a small 3D scene.

## Wiring it up

1. Copy the shaders you use, `textures/vfx/ramps.png` and the fallback sheets of the rows you use into `assets/<modid>/`.
   Replace `examplemod` in the JSON files and the `#moj_import` lines, and set `VfxIds.MOD_ID`.
2. `VfxShaders` lists every kind, `VfxShaderEvents` registers the list and adds `AttackEffects.BATCH`, `ProjectileVisual.BATCH` and
   `Afterimages.BATCH` to `VfxManager`. The manager ticks, draws and empties them; add no events of your own.
3. Give each ability a `VfxKind` and start the recipe from `VfxEffects`, where the server's packet arrives:

```java
case FROST_SLASH -> {
    Vec3 look = Vec3.directionFromRotation(s.pitch(), s.yaw());
    AttackRecipes.slash(AttackEffects::add, new Vector3d(s.pos().x, s.pos().y, s.pos().z),
            new Vector3f((float) look.x, (float) look.y, (float) look.z), s.seed() & 3, AttackRecipes.FROST, s.seed());
    yield List.of();            // the batch owns the quads, so there is no VfxEffect
}
```

**Server and client.** The server decides who is hit and when. It sends one packet per cast with the
recipe, positions or entity ids, a seed byte and the ramp row, to players who track the caster. All
frames, colours and jitter come from the seed on the client, so everyone sees the same drawing.
Never send one packet per tick for a visual. The damage tick and the first `impact_burst` tick must be
the same tick.

**Shader packs.** While an Iris or Oculus pack is on, a mod's core shader draws nothing in the world and logs
nothing. Every recipe therefore has a second path in the code, on vanilla render types. `AttackTypes.ready` asks every frame:

| Effect | With a pack on |
|---|---|
| all planes, billboards and ribbons | the baked sheet on `RenderType.entityCutoutNoCull`, same quad, same ticks, 3 seeds |
| long beams and bolts | the sheet cut into pieces (`AttackGeometry.emitSheet`): muzzle, repeated middle, torn end |
| projectile | body and the last 60 texels of trail from their sheets (`ProjectileVisual`) |
| afterimage | the stored pose with the plain skin, a tint and three alpha steps on `entityTranslucent` |

**Blending.** The render type sets it (`NO_TRANSPARENCY`). The `blend` block in the JSON is not used on 1.21.1
and changes nothing on 1.20.1, because every pixel is opaque.

**Later versions.** 1.21.2 to 1.21.4 replace `ShaderInstance` registration and rename the classes; the
GLSL still fits. From 1.21.5 there is no program JSON: turn each JSON uniform into a `const float`, and
build a `RenderPipeline`. Entity rendering uses render states from 1.21.2, which changes `Afterimages`.

## Rules for writing another attack shader here

1. Snap first: `vec2 p = floor(texel) + 0.5;`. Do all shape maths on `p`, in texels.
2. Write the life as a small table of whole stages (`HEAD[6]`, `HOLE[6]`), not as a curve.
   Common shape: 1 tick partly out, 1 tick at full size, then twice that long coming apart.
3. Give it a direction: a leading edge that is hot and hard, a back that is dark and torn.
4. Break it on purpose, in at least three of these ways: uneven thickness, a missing piece, different
   rhythms on the two edges, a hero part that is longer than the rest, an off-centre core.
5. End by losing pieces. Slivers follow the motion for cuts and beams, clumps for bursts and dust.
6. Move marks by whole texels per tick (`floor(FlowTexels)`), never by a fraction.
7. Render the tick sheet, look at it on grass, night and sand, then run `scripts/shader_check.py`,
   `scripts/style_lint.py` and `scripts/irregularity.py`.

## What goes wrong

| You see | Cause |
|---|---|
| a perfect fan, wheel or laurel wreath | equal angle steps. Use `asy_sector` and one longer part |
| lightning that looks like a sine wave | equal node spacing. Pair a long stroke with a short one that cuts back |
| a crack that looks like a spider or a tentacle | arms that curve one way and start fat. Zigzag about a fixed aim, 2 texels at most at the root |
| smeared or slanted pixels | a scaled pose, or UVs that are not texels |
| all effects show the same tick | uniforms set per effect while the batch draws once. Use the vertex data |
| colours or ages off by one | colour floats cut to bytes. Send `(n + 0.5) / 255` or whole ints |
| effect vanishes behind glass | drawn after translucent blocks |
| flicker where two effects cross | two quads in one plane. Move one 0.02 blocks towards the camera |
| strobing in a fast combo | the dark tick on every hit. `knob` 1 only on the finisher, never more than 3 flashes in a second |

Cost: `ground_crack` tests about 35 line segments per pixel and `bolt` about 18, the others almost nothing.
Keep one or two cracks alive near the player. `AttackEffects` skips everything beyond 48 blocks, where texels get
smaller than screen pixels and start to shimmer.
