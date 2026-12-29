# Drawing effects on quads in the world

Use this when an effect needs its own geometry: a beam, a trail, a slash, a ring, a shield,
a ground mark. A quad with a small drawn texture is the normal answer. A shader is an extra
that runs on the same quad (`minecraft-shader-vfx` (its `pipeline.md`), `minecraft-shader-vfx` (its `pixel-look.md`)).

Targets: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, Mojang names.

## Decide in this order

1. **Can one particle do it?** A spark, puff or hit burst is a sprite particle. Stop here and use
   `minecraft-ability-vfx`. Particles can be switched off by the player, so never use one for a danger zone.
2. **Pick the quad type** from the table below.
3. **Pick the place to draw**: entity renderer, block entity renderer, or a level render hook
   (`references/quad-drawing.md`).
4. **Pick the render type**: cutout first. Decal type on the ground. Additive for one small core only.
5. **Say what breaks the symmetry** before you write code: drawn shape, seed, uneven timing, missing pieces.

## Choice table

| Ability | Quad type | Method in `java/common/QuadShapes.java` | Usual size in texels | What makes it uneven |
|---|---|---|---|---|
| Orb, fireball, thrown magic | camera-facing billboard | `billboard` | 8x8 to 16x16 | lopsided drawing, uneven frame loop |
| Hit burst, muzzle flash | billboard, 1 to 3 frames | `billboard` | 16x16 to 24x24 | quarter turn from the seed |
| Light pillar, geyser, tall flame | upright billboard | `axisBillboard` | 8-16 wide, 32-80 high | ragged edge, off-centre core |
| Speed lines, falling shards | billboard along the velocity | `axisBillboard` with axis = velocity | 2x8 to 4x24 | different lengths |
| Standing fire, crystals, vines | crossed planes | `crossed` | 12x16 to 16x32 | other art on plane two, cross angle 70-80 degrees |
| Laser, drain, tether | beam strip | `beam`, `brokenBeam` | 4-10 wide | pieces of 5-11 texels, shifted by 1 |
| Lightning, chain spell | jagged beam | `boltNodes` + `bolt` | 3-5 wide | uneven joints, new seed every 2 ticks |
| Dash, projectile trail | camera-facing ribbon | `ribbon` + `TrailBuffer` | 4-10 wide | whole-texel width steps, torn end |
| Sword or claw trail | ribbon between hilt and tip | `bladeTrail` | 12-28 wide | bright edge at the tip only, rags at the old end |
| Slash up to 3 blocks wide | **one** quad with a drawn crescent | `billboard` or `rect` | 32x32 to 48x48 | the drawing |
| Slash wider than that, big ring | stamps along an arc | `stampArc` | stamps of 6-10 | peak at 0.6-0.75, missing runs |
| Shockwave on the ground | stamps along a circle, each on its own block height | `stampArc` with `ground` | stamps 6-9, 5-8 high | 2 to 4 parts, height by seed |
| Crack, scorch, rune, warning zone | ground decal over uneven blocks | `DecalScanner` + `DecalPatches` | 32x32 to 80x80 | drawn art, quarter turn from the seed |
| Shield, barrier, cage | faceted shell | `shell` | panels of 16-24 | missing panels, 3 panel drawings, odd yaw |
| Aura on a body | a second pass over the entity model | see `minecraft-shader-vfx` (its `model.md`) | - | - |
| Portal, rift | one upright quad, fixed in the world | `rect` | 24x40 to 32x48 | torn drawn outline, not an ellipse |

If two rows fit, take the one with fewer quads.

## Four rules that make quads look like Minecraft

1. **Measure UVs, never stretch them.** 1 block = 16 texels, on every shape, at every size. A thin
   piece shows fewer texels. A growing ring gets more stamps, or a bigger drawn frame. It never gets
   bigger pixels. `preview/shapes.png` (bottom row) shows both versions of the same taper: stretching 0..1
   over a tapered quad also bends the art along the diagonal, because the quad is drawn as two triangles.
2. **Rigid pieces, not bent ones.** Build curves from small flat rectangles that each keep a straight pixel
   grid. The corners between them are part of the look.
3. **Move smoothly, change shape in steps.** Positions use the partial tick. Frame, seed, width and radius
   change on whole ticks, every 2 or 3 ticks. Texture scroll moves by whole texels.
4. **Ask the seed, not `Math.random()`.** The server sends one `long` with the effect. Every client then
   draws the same cracks, and a frame does not flicker 60 times a second.

## Minimum recipe

```java
// inside VfxEffect#emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod): a drain beam from a hand to a target
// the type given to the constructor: VfxRenderTypes.cutout(TEXTURE), a 48x16 PNG with three 16x16 columns
BufferSink sink = new BufferSink(f.pose(), out, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
int step = age / 2;
QuadShapes.brokenBeam(sink, new QuadShapes.Sheet(48, 16), f.relative(from), f.relative(to),
        8,                          // strip width in texels
        (step % 3) * 16 + 8,        // middle of this frame's column
        age,                        // scroll: 1 texel per tick toward the target
        start.seed() + step);       // new breaks every 2 ticks
```

`java/client/GroundSlam.java` is a full effect: a decal over steps plus a broken dust ring, 24 ticks.
`java/client/OrbRenderer.java` shows the same shapes inside an entity renderer.

## When something is wrong

| You see | Cause | Fix |
|---|---|---|
| Nothing from one side | culling, corner order reversed | order is bottom-left, bottom-right, top-right, top-left from the front; or a no-cull type |
| Effect turns with the head (1.21.1) | model-view matrix applied twice | use the event's PoseStack as it is |
| Billboard shows its back or is mirrored after porting to 1.21 | `camera.rotation()` changed meaning | build right and up from `getLookVector()` and `getUpVector()` |
| Pixels are long, wide or slanted | UVs 0..1 over any size | `rect` or `measured` |
| Trail texture slides along with the player | v counted from the head | pin v to the distance travelled (`TrailPoint.dist`) |
| Beam flips or spins when you look along it | side vector is almost zero | `beam` returns false: draw a 1-quad end sprite |
| Ground mark flickers | same height as the block | decal render type plus 1/64 block |
| Ground mark floats at the edge or cuts into a step | one flat quad on uneven ground | `DecalScanner` |
| Effect vanishes behind water or glass | drawn after the water | cutout in the block-entity stage |
| Shield or beam disappears at the screen edge | culled by the small bounding box | widen the render bounds (`references/quad-drawing.md`) |
| Crash "Not building" or missing quads | two buffers of one source open at once | finish one render type before you ask for the next |
| Neighbour frame shows as a thin line | texture tiles across a sheet axis | frames side by side in u, tiling only in v |

## Style limits

- At most 3 see-through quads over the same pixel. Cutout quads do not count.
- 3 to 5 colours per texture, alpha 0 or 255. Do not fade: lose pieces by frames.
- One bright core per effect. If it is additive, put a darker cutout quad behind it, or it vanishes against
  the sky and snow.
- No ring that is a single circle of equal segments. No beam that is one glowing cylinder.
- A drawn sprite beats geometry whenever the shape fits in 48x48 texels and does not need two moving ends.

## Shader packs

Quads drawn with vanilla entity render types keep working with Iris and Oculus, because packs replace those shaders with
their own. A mod's own core shader on the same quad draws **nothing** in the world while a pack is on. So let the texture carry
the look, and keep the same quad with `VfxRenderTypes.cutout` as the fallback. Not tested with a pack here.

## Files

- `references/quad-shapes.md`: every shape: when, the vanilla relative, corners, UVs, code, sprite alternative.
- `references/quad-drawing.md`: stages, PoseStack, blending, depth, culling, sorting, light, partial ticks, bounds.
- `references/quad-versions.md`: 1.20.1 to 1.21.1 API table, and what breaks from 1.21.2 on.
- `java/`: the code, see `references/manager.md` for the folders.
- `preview/shapes.png`, `preview/ground_slam.gif`: the shape code drawn to pictures.
