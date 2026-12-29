# How vanilla puts an effect on a model

Read from the 1.20.1 and 1.21.1 shader files. What the Java side sets (blend, depth, culling) could not be read there and is
marked "verify".

## The normal entity pass (`rendertype_entity_cutout_no_cull`)

Vertex format `NEW_ENTITY`: Position, Color, UV0 (texture), UV1 (overlay), UV2 (light), Normal. The fragment shader does this,
in this order. Keep the order in your own shader or the mob changes colour when the effect starts:

1. sample the texture, discard below alpha 0.1
2. multiply by vertex colour (already holds the face shading) and `ColorModulator`
3. `mix(overlay.rgb, color, overlay.a)`: overlay alpha is how much of the texture is KEPT
4. multiply by the lightmap colour
5. fog

`Sampler1` is the overlay, `Sampler2` the lightmap. Both are read with `texelFetch` in the vertex shader, so a whole face has
one light value. That flat light is part of the vanilla look. Armor (`rendertype_armor_cutout_no_cull`) has no overlay: armor
does not turn red when the wearer is hit.

## Hurt and white overlay

The overlay is a 16x16 table. `OverlayTexture.pack(OverlayTexture.u(white), OverlayTexture.v(hurt))` picks a cell. The hurt rows
are red at about 30 percent, the others white, up to about 75 percent at u = 15 (percentages from memory of the class: verify).
Creepers pass their swell there through `getWhiteOverlayProgress`. A white flash is therefore free, shader-pack safe
and needs no texture. It flattens the drawing, which is what `entity_flash` fixes. See the last two columns of
`preview/models.png`.

## Entity eyes (`rendertype_eyes`)

Texture times vertex colour, no light, no overlay, no discard. Fades to nothing in fog instead of to the fog colour, because it is
added (verify). `spider_eyes.png` uses three hard reds and full transparency: no soft halo. Do the same.

## Charged creeper (`rendertype_energy_swirl`)

A slightly inflated copy of the model with one texture moved by `TextureMat`. `energySwirl(texture, u, v)` takes the offset.
Vanilla slides it smoothly. For a pixel look, move whole texels:

```java
float step = Math.floorMod(entity.tickCount / 2, 64) / 64.0F;      // one texel of a 64 wide texture, every 2 ticks
VertexConsumer out = buffers.getBuffer(RenderType.energySwirl(SHELL, step, Math.floorMod(entity.tickCount / 3, 32) / 32.0F));
```

Draw the shell texture as a few thick, broken arcs on transparent ground, not as even lightning noise.

## Enchantment glint (`rendertype_entity_glint`, `rendertype_glint`)

Only Position and UV0, a 128x128 texture with 117 colours, rotated and scaled by `TextureMat`, multiplied by the
`GlintAlpha` option. Because the matrix rotates and scales it, its texels never line up with the item's. It is the one vanilla effect
that is not on the pixel grid, so it is not a model to copy. `item_glint` works on the item's own texels.

A resource pack or mod can replace the glint TEXTURE for everything. There is no vanilla or loader hook for a glint per item in
these versions (none found in the Forge, NeoForge and Fabric sources read). For your own item return `false` from `isFoil` and
draw your own.

## Ender dragon death (`rendertype_entity_alpha`, then `rendertype_entity_decal`)

The best trick here, and it needs no custom shader:

1. The model is drawn with `dragonExplosionAlpha(mask)`. The shader compares the mask's alpha with the VERTEX colour's alpha
   and discards below it. Survivors write depth.
2. The model is drawn again with `entityDecal(texture)`, which tests for equal depth (verify), so the real texture lands on the
   survivors only.

Raising the vertex alpha from 0 to 1 eats the model along the mask. Vanilla's mask is a smooth 256x256 cloud with all 256 alpha
levels. A pixel version needs a mask with one value per texel of YOUR texture, in clumps: `bake_entity_sheets.py entity` writes it.
Iris has an entry for the first program with an alpha test against the vertex alpha (`ENTITIES_ALPHA`, `VERTEX_ALPHA`), so this survives shader packs.

## End portal and gateway (`rendertype_end_portal`)

Only Position. The texture coordinate is the SCREEN position, sampled 15 times (portal) or 16 times (gateway), each layer
scaled, rotated and moved. So the picture stays still while the surface moves, like a window. You can put
`RenderType.endPortal()` on any quad or model. Two cautions: the pattern is in screen pixels, not in texels, and with a shader pack
each pack draws it its own way. For a void with its own look see `references/zone.md`.

## Block breaking (`rendertype_crumbling`)

Ten drawn stages over the block's own quads. Drawn stages beat a computed crack shader in Minecraft. Copy that idea for
damage on a boss: three drawn crack textures with `entityCutoutNoCull`, chosen by health.

## Outline (glowing effect)

`createCompositeState(true)` lets a type take part in the outline. The types here pass `false`: the outline pass uses the texture's
own alpha and would draw the whole silhouette around a half-dissolved mob.
