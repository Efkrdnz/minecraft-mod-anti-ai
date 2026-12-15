# Proportions, texel density, Blockbench and faces

## 1. Vanilla scale reference

Model units are pixels: 16 px = 1 block. Cube sizes are width x height x depth.
Hitboxes are `EntityType.Builder.sized(width, height)` in blocks. Use these as a
ruler, never copy the models. If you build your mob in a vanilla Blockbench
template, check the numbers in your workspace; they are from memory of the
Mojang models and can drift between versions.

| Mob | Head | Body | Limbs | Hitbox w x h |
|---|---|---|---|---|
| Zombie / player | 8x8x8 | 8x12x4 | arms 4x12x4, legs 4x12x4 | zombie 0.6 x 1.95, player 0.6 x 1.8 |
| Creeper | 8x8x8 | 8x12x4 | 4 legs 4x6x4 | 0.6 x 1.7 |
| Enderman | 8x8x8 | 8x12x4 | arms and legs 2x30x2 | 0.6 x 2.9 |
| Pig | 8x8x8 | 10x16x8 (lying) | legs 4x6x4 | 0.9 x 0.9 |
| Cow | 8x8x6 | 12x18x10 (lying) | legs 4x12x4 | 0.9 x 1.4 |
| Chicken | 4x6x3 | 6x8x6 | legs 3x5x3 | 0.4 x 0.7 |
| Spider | 8x8x8 | neck 6x6x6, abdomen 10x8x12 | 8 legs 16x2x2 | 1.4 x 0.9 |
| Iron golem | 8x10x8 | 18x12x11 | arms 4x30x6, legs 6x16x5 | 1.4 x 2.7 |

What to take from it:
- **Heads are big.** A humanoid head is a quarter of its height. Animal heads are
  8x8 even on a 16 px long body. A 4x4 head on a 32 px body is the "realistic"
  tell.
- **Limbs are 2, 3, 4 or 6 px thick.** 1 px limbs only for insect legs and tails,
  2 px for spindly on purpose (enderman, spider).
- **Body sizes are even numbers** most of the time, so the face can center. Odd
  sizes for small heads with a 1 px nose or beak.
- **Hitbox covers the body, not the limbs.** Spider legs stick out of its box.
  Width over 1.0 cannot path through 1-block gaps; height over 2.0 cannot pass
  doors. Decide that on purpose.
- **Eye height** is where the face is (1.21: `.eyeHeight(...)` on the builder,
  1.20.1: override `getStandingEyeHeight`). Wrong eye height = the mob looks at
  your feet.

## 2. Texel density (the most common AI mistake)

- **1 texel = 1 model pixel** on every face of every cube. An 8x8x8 head uses an
  8x8 front face on the texture, no more.
- Texture sizes are powers of two and follow the model: 64x32, 64x64, 128x64,
  128x128. The size is whatever holds the unwrap, not "higher is better".
- **Never scale one cube** in code or with Blockbench "scale" to make it bigger;
  its texels grow and stop matching. Make the cube bigger instead.
- Scaling the **whole** entity (`poseStack.scale` in the renderer, like slimes
  and baby mobs) is fine: all texels grow together and players read it as
  "big version".
- **Inflate** (Blockbench) only for overlay layers 0.25-0.5 px outward, like the
  player's hat and jacket layer. Not to round off a body.
- No 0.5 px cubes. Smallest detail is 1 px, and those 1 px cubes should be rare
  (a tooth, a whisker pair, a lantern hook).

## 3. Blockbench workflow

1. New project: **Modded Entity** (exports a Java model class / LayerDefinition)
   or **GeckoLib Animated Model** (needs the GeckoLib plugin, exports
   `.geo.json` + `.animation.json`). Do not use Generic Model or meshes; they
   do not export to Java entity models.
2. Project settings: **Box UV on**, texture size set (64x32 to start), Java
   mappings (Mojang or Yarn) matching the mod.
3. Pivot points on joints (shoulder, hip, neck, jaw), not at cube centers,
   or the animation rotates wrong.
4. Rotations: keep most cubes axis-aligned. Use 22.5 or 45 degree steps for
   tilted horns and spikes. Odd angles everywhere look like a 3D sculpt.
5. Bone hierarchy: root > body > head / arms / legs / tail. Name bones in
   plain words (`head`, `left_leg`), the animation code uses them.
6. Use **Paint** mode or an external editor for the texture. Set a flat color
   per cube first ("color blocking"), look at it in game, then shade.
7. Export, then check the generated Java for leftover `CubeDeformation` and odd
   texture offsets before using it.

## 4. Box UV layout

For a cube of width w, height h, depth d placed at texture offset (u, v), Box UV
unwraps like this (vanilla's layout, all in texels):

```
          u        u+d      u+d+w    u+2d+w   u+2d+2w
v           +--------+--------+
            |  top   | bottom |
v+d +-------+--------+--------+--------+
    | right | front  |  left  |  back  |
v+d+h+------+--------+--------+--------+
```

"Right" is the mob's own right (left side of the image). An 8x8x8 head uses a
32x16 area. See `examples/grids/bog_lurker_head.grid` for a full head drawn in
this layout. Rules:
- Pack cubes so unwraps never overlap unless two cubes share art on purpose
  (mirrored legs share UV with `mirror`).
- Leave transparent gaps around unwraps; no texture bleeding into neighbors.
- Put the face on the **front** strip. AI unwraps often paint the face on the
  top or the back and it shows up on the wrong side in game.

## 5. Silhouette and face

- Test the silhouette: give every cube one flat dark color, screenshot from the
  side and the front at 10-16 blocks. If you cannot tell what it is, change the
  big shapes, not the texture.
- **One or two signature shapes**: a crooked horn, a shell, a lantern on a
  stalk, a hunched back, a snout. Not five.
- **Asymmetry in one place** (a broken horn, a missing tooth, one bigger eye)
  makes it feel drawn.
- Faces: eyes on row 3-5 of the 8x8 face, 1x1 or 2x1 px, with a darker socket
  or brow above. A mouth is 2-4 px or none. Vanilla mobs are expressive with
  6-10 face pixels.
- **Eyes that glow**: only creatures from dark or magic places (vanilla: spider,
  enderman, phantom). Use an eyes layer with only the eye pixels, full bright.
  Most mobs should have plain painted eyes.

## 6. Color identity

Two ramps (3-5 shades each, hue-shifted: shadows cooler, lights warmer) plus one
accent of 3-6 px. Starting points, adjust per mob:

| Origin | Body ramp | Second ramp | Accent |
|---|---|---|---|
| Swamp | muted olive green | peat brown | sickly yellow eye |
| Desert / badlands | sand, terracotta | faded teal cloth | bone white |
| Snowy / frozen | blue-grey fur | ice blue | warm amber eye |
| Jungle / lush | leaf green | mossy brown | flower pink or orange |
| Deep caves / deep dark | slate grey-blue | dark teal | cyan sculk dot |
| Nether | crimson red-brown | bone or basalt grey | ember orange |
| End | pale end-stone yellow | purpur purple | magenta eye |
| Illager-like faction | grey-green skin | dark cloth | faction banner color |

- Factions (cults, raiders, guards) share the **cloth/armor ramp and accent**;
  their skin or body ramp can differ. Players learn "blue cloth = this group".
- Avoid pure black and pure white in mobs; vanilla near-blacks are dark brown,
  dark blue or dark purple.
- Spawn egg: base color = the largest body color, spots = the accent or second
  ramp's mid color. Check it does not look like an existing vanilla egg.
