# Quad shapes

All code is in `../java/common/QuadShapes.java` and `DecalPatches.java`. Pictures: `../preview/shapes.png`.

Contents: shared rules, billboard, axis billboard, crossed planes, beam, broken beam, bolt, ribbon,
blade trail, flat quad, stamp arc, shell, ground decal.

## Shared rules

**Corners.** Four per quad: bottom-left, bottom-right, top-right, top-left, seen from the front. The game
splits a quad into triangles 0-1-2 and 2-3-0. Front = `x cross y`. With culling on, only the front is drawn.

**Space.** The camera is the origin. Subtract the camera from a world position as `double`, then cast to
`float`. Float world coordinates shake far from spawn.

**UV.** `u = texel / sheet width`, `v = texel / sheet height`, v grows downward. The size in blocks times 16
gives the texels. `rect` does this for rectangles. `measured` does it for any flat four-corner shape.

**Tiling.** An axis tiles only if the texture is its own PNG and the picture fills that whole axis. So a beam
that repeats in v keeps its frames side by side in u. A sprite on the block or particle atlas cannot tile.

**Frames.** A `.png.mcmeta` animation works on atlas sprites, not on a PNG bound directly. Pick the frame
yourself from the tick.

**Edges.** Leave one empty texel around each frame on a sheet.

## Billboard

- **For**: orbs, sparks, bursts, small smoke. Not for anything with a direction or a floor.
- **Vanilla relative**: every particle, the dragon fireball, experience orbs.
- **Axes**: x = screen right, y = screen up. `right = look cross up`.
- **Roll**: quarter turns only. A free angle turns the pixel grid and shimmers.
- **Uneven**: draw it off-centre. Loop frames in an order like 0, 1, 0, 2, 1.

```java
QuadShapes.billboard(out, new Sheet(48, 16), f.at(pos), f.right(), f.up(),
        QuadShapes.pick(seed, 0, 4), 16, 16, frame * 16, 0);
```

## Axis billboard

- **For**: pillars of light, geysers, speed lines, rain-like shards.
- **Vanilla relative**: particles with the `LOOKAT_Y` facing mode in 1.21.1.
- **Axes**: y = the fixed axis, x = `position cross axis`, normalised.
- **Weak spot**: from straight above there is nothing to see. The method returns false within about 3 degrees.
  Draw a ground sprite at the base in every case, so the pillar has a foot.
- **Uneven**: ragged sides, a core that is not in the middle, a top that ends in pieces.

```java
QuadShapes.axisBillboard(out, new Sheet(12, 48), f.at(base), new Vector3f(0, 1, 0), 12, 40, 0, 8);
```

## Crossed planes

- **For**: things that stay in the world: fire on the ground, crystals, thorn growth. They look right from the
  side and do not turn with the player.
- **Vanilla relative**: grass and flowers (`block/cross` model). The guardian beam is two crossed strips.
- **Needs**: a no-cull type.
- **Uneven**: a perfect X at 90 degrees is the tell. Use a 70 to 80 degree angle, other art on the second plane,
  yaw from the seed.

```java
QuadShapes.crossed(out, new Sheet(24, 16), f.at(base), QuadShapes.unit(seed, 0) * 6.28f, 1.25f, 12, 16, 0, 12, 0);
```

## Beam

- **For**: rays, tethers, drains with two known ends.
- **Vanilla relative**: beacon beam (four sides of a box and a larger faint box around it), guardian beam,
  end crystal beam, fishing line.
- **Corners**: `a - side`, `a + side`, `b + side`, `b - side`.
- **UV**: u across, v = length x 16. One quad is enough for any length, because v repeats.
- **Scroll**: whole texels, 1 or 2 per tick toward the target. Never by the partial tick.
- **Side vector**: taken at the point nearest to the camera. Taken at the middle, a 30 block beam next to
  your head turns edge-on.
- **Ends**: always cover both. A muzzle sprite at the hand, a 3-frame hit sprite at the target.
- **Open and close**: 2 ticks at 2 texels wide, then full width. Do not grow it smoothly.

```java
if (!QuadShapes.beam(out, new Sheet(16, 16), f.at(a), f.at(b), 8, 4, age)) drawEndSprite();
```

### Broken beam

The same strip cut into pieces of 5 to 11 texels. Each piece loses 2 or 4 edge texels, gains 2, or moves by one
texel. This is the default for magic. Use the plain beam for machines and lasers.

## Bolt

- **For**: lightning, chain spells, sparks between two poles.
- **Vanilla relative**: the lightning bolt, which is untextured layered boxes with jagged steps.
- **Joints**: 3 to 6, at uneven distances, pushed sideways up to 0.3-0.6 block.
- **Branches**: at most 2, from a joint past the first third, half as long, 2 texels wide. No branch on a branch.
- **Time**: 4 to 6 ticks in all. New seed every 2 ticks. Last 2 ticks: skip some pieces instead of fading.

```java
Vector3f[] nodes = QuadShapes.boltNodes(f.at(a), f.at(b), 5, 0.5f, seed + age / 2);
QuadShapes.bolt(out, new Sheet(8, 16), nodes, 4, 2, 0);
```

## Ribbon

- **For**: dash trails, projectile tails, a flying thing's path.
- **Vanilla relative**: none with a texture. The nearest are the lead and the fishing line.
- **Points**: one per client tick, at least 0.15 blocks apart, newest first. The head point is the interpolated
  position of this frame, so the ribbon touches its owner.
- **UV**: v is pinned to the distance travelled, stored with each point. The marks stay where they were left.
- **Width**: whole texels per point, in uneven steps (`TrailBuffer.widths`). Thin parts crop the texture.
- **Bends**: corners are shared between pieces. Above about 78 degrees they are left cut.
- **Life**: 6 to 12 ticks. End it by dropping the oldest points and by 2 or 3 torn frames.
- **Teleports**: `TrailBuffer` starts again after a step of more than 8 blocks.

```java
var pts = trail.points(head, f.camera(), tick);
QuadShapes.ribbon(out, new Sheet(8, 16), pts, TrailBuffer.widths(pts.size(), 8, seed), 4);
```

## Blade trail

- **For**: swords, claws, scythes: a surface swept between hilt and tip.
- **Points**: store hilt and tip in world space, 2 to 4 samples per tick while swinging, because a swing covers
  100 degrees in 3 ticks. Compute them from the swing angle, not from the rendered hand.
- **UV**: measured from the tip. The bright 2-texel edge stays on the tip path and the inner side is cropped.
- **Sheet height**: as long as the longest swing. A 2.3 block reach over 110 degrees is about 70 texels, so use 80.
  A shorter sheet starts again in the middle of the swing.
- **Inner edge**: do not run to the hand. Stop at 40 to 60 percent of the blade.
- **When a sprite wins**: a normal sword hit. Vanilla's sweep is one 8-frame particle and reads better.

```java
QuadShapes.bladeTrail(out, new Sheet(28, 80), hilts, tips, 28);
```

## Flat quad

- **For**: one drawn ring, rune or puddle on flat ground, up to about 3 blocks.
- **Vanilla relative**: the shriek particle lies at a fixed angle in the same way.
- **Axes**: x = east, y = north, front = up.
- **Growth**: change the drawn frame, not the quad size. A 48 texel sheet cell holds a ring of 16, 30 and 44.

```java
QuadShapes.flat(out, new Sheet(144, 48), f.at(centre), QuadShapes.pick(seed, 1, 4), 48, 48, frame * 48, 0);
```

## Stamp arc

- **For**: rings and slashes wider than about 3 blocks, where one texture would be huge.
- **How**: rigid stamps of 6 to 10 texels along the curve. The count comes from the length of the arc, so a
  growing ring gets more stamps and the pixels keep their size.
- **Art**: 3 stamps side by side. The top row is the outer edge and always shows. The lower rows are ragged.
- **Uneven**: neighbours vanish in runs of 3, so gaps look torn off. Radius shifts by one texel. Heights follow a
  profile whose peak is at 0.6-0.75, not in the middle.
- **On the ground**: pass `patches::heightAt`. Each stamp then stands on its own block, and holes get none.
- **Speed**: big first steps, small last ones. In texels: 10, 17, 22, 25, 27, one step every 2 ticks.

```java
QuadShapes.stampArc(out, new Sheet(27, 8), f.at(centre), east, north, radius, startAngle, 6.2832f, 8,
        t -> 6, 0.8f, 3, 0, 0, patches::heightAt, seed);
```

## Shell

- **For**: shields, barriers, cages, a short dome.
- **Vanilla relative**: the charged creeper and wither armour draw the model again, slightly larger. The beacon
  uses plain box sides. Neither is a smooth sphere.
- **Shape**: 6 to 10 upright panels plus one leaning tier. Leave the top open.
- **Uneven**: 10 to 20 percent of the panels missing, 3 panel drawings, yaw from the seed. A hit lights the
  2 or 3 panels nearest to it for 4 ticks. The rest stay still.
- **Two passes**: far side first with darker art (`inside = true`), then the near side. Both need a culling
  type such as `RenderType.entityCutout`. Without culling the two sides lie on top of each other and flicker.
- **First person**: draw only the inside, or only when hit. A shell around the camera hides the fight.

```java
QuadShapes.shell(dark, sheet, foot, 1.45f, 24, 17, 8, yaw, 0.16f, 20, 3, true, seed);
QuadShapes.shell(lit, sheet, foot, 1.45f, 24, 17, 8, yaw, 0.16f, 20, 3, false, seed);
```

## Ground decal

- **For**: cracks, scorch marks, warning zones, summoning marks.
- **Vanilla relative**: the entity shadow. It also looks at each block under the entity and draws one quad per top face.
- **Scan once**: when the effect starts, and again every 10 ticks if blocks can change. Never per frame.
- **Which surfaces**: every top face of the collision shape: slabs, stairs, carpets. Grass and flowers have
  no collision, so they are skipped. Snow layers use their outline shape, because they look taller than
  they collide. A fence or lantern does not stop the scan, so the ground under it is marked too.
- **Projection**: straight down. The picture lines up across steps and leaves vertical faces empty. That is right
  for marks on the floor. For a wall, use one quad on the hit face.
- **Height**: 1/64 block above the face, plus the polygon offset in `VfxRenderTypes.decal`.
- **Light**: one value per block, so the mark is dark where the floor is dark. Full-bright only for a rune that
  gives light in the story.
- **Limits**: 5x5 blocks is about 30 quads. Above 9x9, use a coarser effect.
- **Turning**: quarter turns from the seed.

```java
DecalPatches patches = DecalScanner.scan(level, centre, 48, 2, 3);        // once
Vector3f c = f.at(centre);
patches.emit(out, new Sheet(144, 48), c.x, c.y, c.z, 1 / 64f, frame * 48, 0, QuadShapes.pick(seed, 1, 4));
```
