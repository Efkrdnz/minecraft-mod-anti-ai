# Shields, auras, rifts, ground marks, zones, domains, charge-ups, summons

For a coding agent. These effects stay on screen, so every flaw has time to be seen, and they are
the ones that most often come out as a glowing ball or a spinning ring. This folder holds 13 small
shaders, the geometry for them, and one recipe per effect.

Look at `preview/zone_effects.gif` first, then at `preview/zones.png`.

**In code:** `java/client/ZoneRecipes.java` has one method per recipe with its timing, the ground lookup (`GroundScan`) and both draw
paths. Start there: `ZoneRecipes.rift(key, 0, 200, middle, across, seed);` on the client when the packet arrives. The code pieces in the
`zone-` files show the calls inside those methods.

| Method | Recipe |
|---|---|
| `plates`, `dome` | shield. A hit: keep the `ZoneRecipes.Blow` and call `land(from)` |
| `aura` | aura |
| `rift`, `pool` | rift and pool |
| `sigil`, `danger` | ground marks |
| `domain` | domain, radius 12 |
| `charge`, `summon` | charge-up, summon |

Sizes that have a baked sheet are fixed in the code (dome 4, danger zone 4.25, domain 12). Another size needs its own sheet.

## 1. Pick the recipe

| The request says | Recipe | Shaders |
|---|---|---|
| shield, ward, guard, barrier around me (kalkan, bariyer) | `references/zone-shield.md`, part A | `ward_plate` |
| dome, bubble, protected area (kubbe, koruma alani) | `references/zone-shield.md`, part B | `ward_dome` |
| aura, power-up, awakening, transformation (aura, guc patlamasi) | `references/zone-aura.md` | `aura_flame` |
| portal, rift, tear, void gate (portal, yarik, bosluk) | `references/zone-rift-and-pool.md` | `void_rift`, `void_pool` |
| magic circle, seal, cast mark (buyu cemberi, muhur) | `references/zone-ground-marks.md`, part A | `ground_sigil` |
| danger zone, slow field, buff area (alan, tehlike bolgesi) | `references/zone-ground-marks.md`, part B | `zone_rim`, `zone_wall` |
| domain, own world, arena (domain, alan genisletme) | `references/zone-domain.md` | `domain_shell`, `domain_sky`, `domain_floor` |
| charge-up, gathering energy (sarj, guc toplama) | `references/zone-charge-and-summon.md`, part A | `charge_core` |
| summon, shadow soldier, arrival (cagirma, golge asker) | `references/zone-charge-and-summon.md`, part B | `void_pool` or `ground_sigil`, `summon_curtain` |

## 2. Shader or sprite

| Effect | Better as |
|---|---|
| shield that flashes only when hit | **sprite**: see "Shield block" in `minecraft-ability-vfx`. No shader |
| shield that stays up and takes hits at different spots | shader |
| light buff aura (speed, regeneration) | **sprite**: 1 mote every 4 to 8 ticks. No shader |
| hero aura, seen for 5 seconds or more | shader, or the baked sheet in `textures/vfx/fallback/` |
| ground mark that always looks the same | **animated texture** with 6 to 8 frames |
| ground mark that is drawn stroke by stroke and wears off differently each time | shader |
| zone with one fixed radius | **texture** per radius (`textures/vfx/fallback/zone_rim_r4.png`) |
| zone whose radius or warning level changes | shader |
| rift nobody can walk around | texture |
| rift or pool with depth behind it | shader. Depth is the one thing here a texture cannot do |
| domain | shader for the sky and the spread; the baked panorama for shader packs |
| charge-up in the hand | **item-model stages** first. The shader only for the big, slow one |

Half of this list says sprite. Tell the user when theirs is one of those.

## 3. Why these effects come out round, and what to do instead

The cause is always the same: the shape is a formula of the distance from the centre. `length(uv)`
gives rings and balls, `atan` times a whole number gives a flower.

1. **Replace the primitive, do not decorate it.** Noise on a sphere is still a sphere.

   | Instead of | Use |
   |---|---|
   | sphere shield | 11 loose plates, placed by hand, with a hole at the back |
   | sphere dome | low-poly shell with dented corners, drawn as broken strokes |
   | aura cylinder | 4 cards of different size behind the body, 2 low ones in front |
   | round portal | a tear along a crooked line |
   | circle on the ground | a drawn map with a stroke order |
   | ring around a zone | the edge of the **blocks** that belong to the zone |
   | light column for a summon | 5 torn strips with their own delays |
   | charge ball | a faceted lump that changes outline every 4 ticks |

2. **One heavy side.** Plates are denser on the left front, the sun stands beside the view line, the
   blade of the sigil is off the middle.
3. **Different sizes from a table, not from a formula.** `PLATES`, `AURA` and `CURTAIN` in
   `ZoneMeshes.java` are lists of hand-set numbers. Change numbers there first, GLSL last.
4. **Unequal gaps.** A third of a rim is missing, and the missing parts have different lengths.
5. **Parts start at different ticks.** 0 to 6 ticks of delay per part. Nothing pops in as a whole.

A hit area may still have to be exact. Then the **outer edge** is exact and everything inside it is
loose. See the block edge in `references/zone-ground-marks.md`.

## 4. The contract all 13 shaders share

- Vertex format `POSITION_TEX_COLOR`, one shared `zone.vsh`.
- **`UV0` is in blocks, not 0 to 1.** 1.0 is always 16 texels, so texels stay square at every size and
  no size uniform is needed.
- **`Color` holds four data bytes, not a tint**: usually `r` = progress, `g` = seed, `b` and `a` = size.
  All corners of a quad carry the same bytes, and the vertex shader passes them on with `flat`. So 40
  plates with different states go into one batch. The header comment of each `.fsh` lists its bytes.
- **Progress comes from Java** in whole steps, counted from the effect's own start tick. `GameTime` is used
  only for idle movement, where the starting point does not matter.
- **Four colours** `Ramp0` to `Ramp3`, darkest first, as uniforms. `Ramp3` goes on few texels.
- **Every texel is there or it is not.** Holes use `discard`, there is no soft alpha. So the quads can write
  depth, need no sorting, and draw early (after block entities) with water on top of them.
- Far away, `z_density()` halves the texel grid step by step. That stops the sparkle.

Includes, in this order, in `assets/examplemod/shaders/include/`:
`pixel_look.glsl`, `pixel_look_frag.glsl`, `drawn_shape.glsl`, then `zone_fx.glsl`.

## 5. Idle loops that nobody notices

A loop is seen when everything returns to the start together. Nothing here does.

- Every part has its own beat: `asy_flicker(ticks, part, hold, seed)` with holds of 7, 9, 11, 14, 17, 19
  and 23 ticks in different effects.
- When a trip ends, the next one gets a new direction: the seed includes the number of the trip
  (`charge_core`, shards).
- Layers drift at unrelated speeds: 3/31, 2/47 and 1/83 texels per tick inside the void.
- **Rows move by 1, 0 or minus 1 texel**, not all the same way (`ward_dome`).
- Long pauses. The glint on a plate comes in under half of its cycles, and cycles last 53 to 97 ticks.
- Nothing pulses. No sine on size, alpha or brightness.

## 6. Seen from inside and in first person

The caster looks at their own effect all the time. Test this view before any other.

| Rule | How |
|---|---|
| Keep a clear lane of 22 degrees left and right of the view at eye height | `plates(...)` skips those plates |
| Near things show their edge only | bit 7 of `b` in `ward_plate`, short cards in `aura_flame` |
| Your own aura stays below the gaze | cards at most 17 texels high, about 1.1 blocks ahead of the feet |
| A dome is densest near the viewer, open further off | distance term in `ward_dome` |
| In a domain the floor and sky stay darker than any mob | three dark steps, one bright one on under 3 percent |
| Never fill the screen with one bright colour | hits fill clumps, for 3 ticks |

Other players see the full version. Pass `viewYaw = NaN` for them.

## 7. Size and number limits

| | Limit |
|---|---|
| Quads per shield, aura, summon | 11, 6, 5 |
| Quads per dome (6 patches) and domain shell (10 patches) | 108 and 300 |
| Ground quads | one per block: 81 for radius 4, 576 for radius 12 |
| Effects drawn at once | skip beyond 64 blocks. Shields and auras: the 12 nearest |
| Particles beside the shader | 4 to 8 at start and end, 1 every 5 ticks between |

A full-screen domain costs the most, because its shader runs on every pixel. It uses up to 9 noise
lookups per pixel. Measure it on the weakest machine you support.

## 8. Build order

1. Copy `ZoneMeshes`, `ZoneSheets`, `ZoneFx`, `ZoneEffects`, `ZoneRecipes`, `GroundScan` and the two sinks of your version.
2. Copy the shaders you use and their four includes into `assets/<modid>/shaders/`. Replace `examplemod` in them.
3. `VfxShaders` already lists `ZoneFx.NAMES`. Delete the names you do not ship.
4. Draw `void_rift` first: one quad, easy to see.
5. Then your effect. Then the fallback path (section 9), in the same task.
6. Look from outside, from inside, at noon, at night, on snow and with a shader pack on.

## 9. The fallback is half of the effect

With an Iris or Oculus shader pack on, a mod's own core shader **draws nothing in the world, and nothing is logged**
(`references/pipeline.md`). So every effect here has a second path that uses the same mesh, the same timing and a
baked sheet on vanilla's `entityCutoutNoCull`. `preview/zones_fallback.png` shows them.

```java
// client, when the packet arrives. seed, middle, right, up and ramp come from the packet and the recipe.
ZoneEffects.start(key, startAge, 200, 12, (stack, buffers, camera, partialTick, age, closing) -> {
    int open = closing < 0 ? Math.min(15, age * 15 / 12) : 15 - closing * 15 / 12;
    if (ZoneFx.usable("void_rift")) {
        ZoneFx.draw("void_rift", ZoneFx.standing("void_rift"), stack, buffers, camera, middle, 0f, ramp,
                out -> ZoneMeshes.facing(out, 1f, 1.75f, right, up, open, seed, 16, 28));
    } else if (ZoneSheets.voidColumn(open, age) >= 0) {
        ZoneFx.drawSheet(ZoneFx.sheet("void_rift"), stack, buffers, camera, middle, 0f,
                out -> ZoneMeshes.facing(ZoneSheets.cells(out, "void_rift", ZoneSheets.voidColumn(open, age)),
                        1f, 1.75f, right, up, open, seed, 16, 28));
    }
});
```

- `ZoneEffects` is the list of running zones. `VfxManager` clocks and draws it; `ZoneEffects.stop(key)` starts the closing.
- `ZoneFx.usable` asks for a shader pack every frame, so an effect survives a pack being switched on.
- The sheets in `textures/vfx/fallback/` are pictures taken from the shaders, one pixel per texel.
- **Changed a ramp, a size or a map? Bake again**: `python scripts/zone_scene.py --bake SHADERS_DIR OUT_DIR`. For other
  colours, change the ramp values in the `.json` first.
- Lost without the shader: depth in the void, cracks in a plate, free choice of colour and radius, clumps when it
  opens. Kept: position, size, timing, silhouette, palette.
- If nobody would miss these, ship only the sheets. That is a complete effect and less to maintain.

## 10. Files

| Path | What |
|---|---|
| `assets/examplemod/shaders/core/` | 13 programs and `zone.vsh`. 1.17 to 1.21.1 JSON format |
| `assets/examplemod/shaders/include/zone_fx.glsl` | texels from block uv, depth behind a surface, the void |
| `java/common/ZoneMeshes.java`, `java/common/ZoneSheets.java` | all geometry, and the baked-sheet path. No Minecraft classes |
| `java/client/ZoneFx.java`, `java/client/ZoneEffects.java` | render types and both draw paths; the running zones |
| `java/client/ZoneRecipes.java`, `java/client/GroundScan.java` | every recipe as a method; heights of the ground |
| `scripts/art/sigil_hook.strokes`, `scripts/draw_map.py` | the drawn map and the tool that builds it |
| `scripts/zone_scene.py` | block scene previews, GIF, and `--bake` for the sheets |
| `preview/zones.png`, `preview/zone_effects.gif` | how they look |
| `references/zone-vanilla-lessons.md` | what the world border, end portal, conduit and others teach |

Versions: works as written on 1.20.1 and 1.21.1. From 1.21.2 the registration changes, from 1.21.5 the
program JSON is gone, and from 1.21.6 loose uniforms are gone too: move the ramp into vertex data or a uniform
block (`references/pipeline-versions.md`). The GLSL bodies stay the same.
