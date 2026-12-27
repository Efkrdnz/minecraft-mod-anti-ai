# Blockbench geometry, UV and texels

Read this when building or fixing a model file. Item and block JSON fields are in
`block-item-models.md`. Mob sizes and texture sheet sizes are in `minecraft-entity-design`.

Contents: Texel density, Mixels, Whole-pixel grid, Pivot, Bone hierarchy, Box UV, Per-face
UV, UV stretching, Mirrored UV, Inflate, Overlay layer, Cutout plane, Z-fighting, Model gaps,
Flat shading.

### Texel density (texel yoğunluğu, piksel yoğunluğu) `general`
- **Meaning:** how many texture pixels cover one unit of the model.
- **What it changes:** every pixel on the object has the same size as the pixels of the
  world around it. Replaces the 128x128 texture on a small prop, one of the clearest tells.
- **Prompt line:** `Texel density 1:1. One texture pixel per model pixel on every face, 16 px per block. No face uses a larger or smaller scale.`
- **In Minecraft:** a face 6 px wide gets a UV 6 units wide. *Measured:* 91% of vanilla block
  model faces are 1:1. The JSON UV range is always 0-16, so on a 32x32 texture the numbers stay
  the same and the pixels get finer.
- **Overuse:** a mod that chose 32x for everything is consistent too. The error is mixing, not 32x.

### Mixels (mixel, karışık piksel boyutu) `general`
- Same word, full entry in `../minecraft-terms-textures/references/pixel-craft.md`. In models the usual cause is
  `poseStack.scale` on one part of a mob, a cube under 1 px, or an item sprite pasted on a block face.

### Whole-pixel grid (tam piksel ızgarası) `minecraft`
- **Meaning:** cuboid corners sit on whole model pixels.
- **What it changes:** edges line up with texture pixels. Replaces positions like 3.27.
- **Prompt line:** `All from/to values are whole numbers. Allowed exceptions: 0.5 to center an odd width, and a tiny offset to stop z-fighting.`
- **In Minecraft:** Blockbench snaps to 1 px; a modifier key gives finer steps. *Measured:* 303
  vanilla elements use a fraction, and 270 of those are thin planes (0.8 on plants). Only 33 are
  solid cuboids, such as the lectern's.
- **Overuse:** forcing whole numbers on a 3 px part leaves it half a pixel off center; use .5 there.

### Pivot, origin (pivot noktası, dönme merkezi) `general`
- **Meaning:** the point a part turns around.
- **What it changes:** doors swing on hinges and arms from shoulders. Replaces parts that
  orbit around the model's center or slide while rotating.
- **Prompt line:** `Put each pivot at the joint: lid pivot on the back hinge edge at y=10, z=15; arm pivot 2 px below the shoulder top. List every pivot.`
- **In Minecraft:** element `rotation.origin` in JSON (always write it; NeoForge's docs give
  `[0,0,0]` as the fallback), `PartPose.offset` in Java entity models, group pivot in GeckoLib.
- **Overuse:** static parts do not need designed pivots.

### Bone hierarchy (kemik hiyerarşisi, grup yapısı) `general`
- **Meaning:** parts are nested so that a child moves with its parent.
- **What it changes:** the hand follows the arm. Also makes a model editable. Replaces a flat
  list of `cube_1` to `cube_37`.
- **Prompt line:** `Bones: root > body > head, body > arm_left > hand_left. Named by function, lower_snake_case, one bone per moving part.`
- **In Minecraft:** groups in Blockbench, `PartDefinition#addOrReplaceChild` in Java,
  bones in GeckoLib. Animation words belong to `minecraft-terms-animation`.
- **Overuse:** a bone per cube on a static prop.

### Box UV (box UV, kutu UV) `minecraft`
- **Meaning:** all six faces of a cube are unwrapped as one fixed cross from a single offset.
- **What it changes:** mob textures get the vanilla layout and automatic 1:1 texels.
  Replaces scattered islands nobody can paint.
- **Prompt line:** `Entity model with Box UV, texture 64x64, no overlapping islands except mirrored limbs. List texOffs for each cube.`
- **In Minecraft:** `CubeListBuilder.texOffs(u, v).addBox(...)`. Needs whole-number cube sizes: a side
  under 1 px gets a 0 px wide face and draws broken.
- **Overuse:** on blocks it wastes the 16x16 sheet; use per-face UV there.

### Per-face UV (yüz başına UV) `minecraft`
- **Meaning:** each face picks its own rectangle in the texture.
- **What it changes:** blocks can reuse one 16x16 texture for many cuboids and still tile
  with neighbours. Replaces one new texture sheet per block.
- **Prompt line:** `Per-face UV. Each face samples the texture at its own position in the block, so grain continues from one cuboid to the next.`
- **In Minecraft:** `faces.north.uv = [u1, v1, u2, v2]` in 0-16. If `uv` is left out, the
  game derives it from the element position, which gives exactly this continuity.
- **Overuse:** every face on the same corner of the texture shows obvious repeats.

### UV stretching (UV esnemesi) `general`
- **Meaning:** a texture area that does not have the same proportions as its face.
- **What it changes:** square pixels stay square. Replaces smeared planks on thin sides.
- **Prompt line:** `No UV stretching: UV width and height equal the face width and height in pixels. A 16x2 face gets a 16x2 UV.`
- **In Minecraft:** check by eye on thin edges first; Auto UV in Blockbench fixes per-face maps.
- **Overuse:** a face with one flat color can sample any area; no need to fix it.

### Mirrored UV (aynalı UV) `general`
- **Meaning:** a face or limb uses the same pixels flipped.
- **What it changes:** left and right limbs match with half the texture work.
- **Prompt line:** `Mirror the left arm and leg UV from the right side. Keep the chest and the back unmirrored so the strap crosses once.`
- **In Minecraft:** `.mirror()` in Java models, Mirror UV in Box UV, swapped `u1`/`u2` in JSON.
- **Overuse:** mirrored writing, badges, or a light side that ends up on the wrong side.

### Inflate, CubeDeformation (şişirme, inflate) `minecraft`
- **Meaning:** a cube grows evenly on all sides while its UV stays the same.
- **What it changes:** armor, sleeves and hats sit just outside the body with no new texture
  size. Replaces a slightly larger cube with broken UV, or two cubes that flicker.
- **Prompt line:** `Hat layer: same 8x8x8 cube, inflate 0.5, own UV. No other cube is inflated.`
- **In Minecraft:** `new CubeDeformation(0.5F)` or `CubeDeformation.extend`; Inflate slider in Blockbench.
  Java block/item JSON has no inflate field: Blockbench writes the grown `from`/`to`.
- **Overuse:** large inflation visibly stretches pixels, so 1.0 is a sensible ceiling.

### Overlay layer, second layer (ikinci katman) `minecraft`
- **Meaning:** a slightly larger shell with transparent pixels, like the skin hat layer.
- **What it changes:** hair, moss, straps and torn cloth get depth without new shapes.
- **Prompt line:** `Add one overlay layer on the head and torso only (inflate 0.25-0.5), at least half of its pixels fully transparent.`
- **In Minecraft:** drawn with a cutout entity type such as `entityCutoutNoCull`.
- **Overuse:** a full opaque second shell just makes the mob fatter.

### Cutout plane (saydam pikselli düzlem) `minecraft`
- **Meaning:** a zero-thickness face whose shape comes from transparent pixels.
- **What it changes:** chains, leaves, blades and fringe get a drawn edge. Replaces 20 tiny
  cubes. *Measured:* 398 of 1017 vanilla block elements have zero thickness.
- **Prompt line:** `Make the chain and the saw teeth from single flat planes with cutout pixels, both faces textured.`
- **In Minecraft:** same `from` and `to` on one axis plus two opposite faces. The stonecutter
  is one cuboid and one plane. Needs a cutout render type.
- **Overuse:** seen edge-on a plane disappears. Do not use it for handles or anything held close.

### Z-fighting (z-fighting, yüz titremesi) `general`
- **Meaning:** two faces at almost the same depth flicker through each other.
- **What it changes:** naming it as an acceptance test removes a bug players notice at once.
- **Prompt line:** `No z-fighting: no two visible faces share a plane. Delete the hidden face, or separate them by at least 0.01 px in the model.`
- **In Minecraft:** first choice is removing the covered face. Vanilla uses offsets of 0.1 px
  (glow lichen) and 0.002 (powder snow). In a renderer, lift decals about 0.005-0.02
  blocks (a working value, check it from 30 blocks away) or use a polygon-offset type.
- **Overuse:** offsets of 0.2 px or more show as a visible gap.

### Model gaps, texture bleeding (model boşlukları, doku sızması) `minecraft`
- **Meaning:** hairline gaps between parts, or a stray color line from the neighbouring
  texture in the atlas.
- **What it changes:** tells apart a modelling error from a game limit, so the AI does not
  "fix" it by scaling cubes.
- **Prompt line:** `If hairlines appear between flush parts, do not scale the cubes. Check UV edges first, then report it as the known vanilla gap (MC-73186).`
- **In Minecraft:** vanilla shrinks UVs slightly to avoid bleeding, which causes the gaps.
  Players use the Model Gap Fix mod.
- **Overuse:** do not blame this for real 1 px holes in a model.

### Flat shading, face normals (düz gölgeleme, yüz normalleri) `general`
- **Meaning:** each face has one light value, instead of a gradient across rounded edges.
- **What it changes:** hard readable planes. Replaces the soft, plastic look of imported meshes.
- **Prompt line:** `Cuboids only, flat shaded, one normal per face. No smooth shading, no OBJ mesh.`
- **In Minecraft:** the default for JSON and `ModelPart`. It can go wrong with OBJ loaders and
  custom vertices with wrong normals.
- **Overuse:** none for normal content; an OBJ is fair for a shape cuboids truly cannot make.
