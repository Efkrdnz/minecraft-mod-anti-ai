# Render types and light

Read this when something is transparent, glowing, too dark, too bright, or flickers.

Contents: Solid, Cutout, Cutout mipped, Translucent, Translucency sorting, No-cull,
Neighbour face culling, Emissive, Emissive mask, Light level, Lightmap, Overlay coordinates,
Ambient occlusion, Directional face shading, Additive blending.

### Solid (solid, opak) `minecraft`
- **Meaning:** every pixel is drawn, alpha is ignored.
- **What it changes:** the cheapest path and no sorting errors. Replaces "translucent for
  everything, just in case".
- **Prompt line:** `Use the strictest render type that works: solid first, cutout if there are holes, translucent only for real see-through color.`
- **In Minecraft:** the fallback when nothing is set; `RenderType.solid()`, `entitySolid`.
- **Overuse:** a texture with holes shows black or garbage there.

### Cutout (cutout, delikli) `minecraft`
- **Meaning:** a pixel is either there or not.
- **What it changes:** hard pixel edges on grates, plants and glass. Replaces soft alpha
  edges, which look like a web PNG.
- **Prompt line:** `Render type cutout. Alpha is only 0 or 255 in the texture, no soft edge pixels.`
- **In Minecraft:** `"render_type": "minecraft:cutout"` in the model on Forge 1.20.1 and NeoForge
  1.21.1. Fabric 1.21.1: `BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout())`
  in the client initializer. The 1.21.1 shader drops pixels under 10% alpha and draws the
  others fully opaque in the world. Entities: `entityCutout`, `entityCutoutNoCull`.
- **Overuse:** a full cube without holes gains nothing from it.

### Cutout mipped (cutout mipped, uzakta küçültülen) `minecraft`
- **Meaning:** cutout with smaller texture copies for distance.
- **What it changes:** dense leaves and grass stop sparkling far away.
- **Prompt line:** `Leaves: cutout_mipped. Bars, rails and thin lines: plain cutout, so they do not vanish at distance.`
- **In Minecraft:** `minecraft:cutout_mipped`; here the cut is at 50% alpha, so thin parts can
  disappear in the small copies.
- **Overuse:** thin wires and one-pixel details.

### Translucent (yarı saydam, translucent) `minecraft`
- **Meaning:** pixels mix with what is behind them.
- **What it changes:** colored glass, slime, ice, ghosts. Replaces a faded solid.
- **Prompt line:** `Translucent only on the glass panes, with two alpha levels: 90 for the pane, 200 for the frame highlight. The frame is a separate cutout model.`
- **In Minecraft:** `minecraft:translucent`, `RenderType.translucent()`, `entityTranslucent(tex)`.
  It is the slowest block layer. NeoForge lets a composite model mix types.
- **Overuse:** whole machines at 80% alpha. Overlapping see-through layers sort badly.

### Translucency sorting (saydamlık sıralaması) `general`
- **Meaning:** see-through faces only look right when drawn from far to near.
- **What it changes:** explains why water, a shield and a ghost make each other vanish.
- **Prompt line:** `Avoid nested translucency: at most one translucent shell per object, inner parts cutout or solid, drawn before the shell.`
- **In Minecraft:** quads in a chunk section are sorted; separate entities and block entities
  can still be in the wrong order. Test in front of water, stained glass and in Fabulous.
- **Overuse:** no custom sorting code; reduce the number of layers instead.

### Backface culling, no-cull (arka yüz atma, çift taraflı) `general`
- **Meaning:** faces pointing away from the camera are skipped; no-cull draws both sides.
- **What it changes:** capes, wings and planes are visible from behind. Replaces a wing that
  disappears when the mob turns.
- **Prompt line:** `Wings are planes: entityCutoutNoCull. The closed body keeps normal culling.`
- **In Minecraft:** `entityCutout` culls, `entityCutoutNoCull` does not. In block JSON write two
  opposite faces instead.
- **Overuse:** no-cull on closed boxes with holes shows their inside.

### Neighbour face culling (komşu yüzü gizleme) `minecraft`
- **Meaning:** two touching blocks of the same kind hide the faces between them.
- **What it changes:** a glass wall looks like one pane. Replaces the grid of inner faces.
- **Prompt line:** `Adjacent blocks of this glass hide their shared faces.`
- **In Minecraft:** override `skipRendering(state, neighbour, direction)`. Extending the
  vanilla transparent block class gives this for free (class name differs by version).
  Drawn-over borders are "connected textures": see `minecraft-terms-textures`.
- **Overuse:** on leaves or grates it removes wanted depth.

### Emissive, fullbright (emissive, karanlıkta parlayan) `general`
- **Meaning:** pixels keep full brightness in the dark. They do not light the room.
- **What it changes:** a small ember or a status lamp reads at night. Replaces glow made of
  particles, bloom or a whole bright block.
- **Prompt line:** `Emissive only on the 4 rune pixels per face; the stone around them keeps normal light. No halo, no pulse.`
- **In Minecraft:**
  - Forge 1.20.1 block or item JSON: `"forge_data": {"block_light": 15, "sky_light": 15}` on
    the element or face. NeoForge 1.21.1: the same inside `neoforge_data`.
  - Vanilla JSON: `"light_emission": 15` per element, 1.21.2 and later only.
  - Fabric 1.21.1: renderer API material with `emissive(true)`.
  - Renderer code: `LightTexture.FULL_BRIGHT`. Whole block: `emissiveRendering(...)`.
  - Set `"shade": false` and AO off on that face too, or it is still darkened by direction.
- **Overuse:** over about 5-10% of the surface it stops being an accent.

### Emissive mask, eyes layer (parlama maskesi, glowmask) `minecraft`
- **Meaning:** a second texture that holds only the glowing pixels.
- **What it changes:** precise glow on a mob or animated block, with no shader.
- **Prompt line:** `Add an emissive mask, same size as the texture, only the two 1x2 px eyes filled, everything else fully transparent.`
- **In Minecraft:** `RenderType.eyes(texture)` in an `EyesLayer`-style layer; its shader has no
  light and no hurt tint. `entityTranslucentEmissive` ignores the light level but keeps
  direction shading and hurt tint. GeckoLib 4: `AutoGlowingGeoLayer` with
  `<name>_glowmask.png`. Resource packs with OptiFine-style support use `_e.png`.
- **Overuse:** glowing eyes on every mob. Rules: `minecraft-entity-design`.

### Light level, block light (ışık seviyesi, blok ışığı) `minecraft`
- **Meaning:** the light a block gives to the world, 0-15.
- **What it changes:** surroundings really get brighter, and hostile spawning is affected.
  Replaces "glowing" as one vague wish: look (emissive) and light (level) are two choices.
- **Prompt line:** `Light level 7 when lit, 0 when off, through the lit property. Not 15.`
- **In Minecraft:** `Properties.lightLevel(state -> state.getValue(LIT) ? 7 : 0)`. Scale:
  brewing stand 1, enchanting table 7, crying obsidian 10, lit furnace 13, torch 14,
  beacon 15. Light falls by 1 per block. A block that emits light also loses AO by default.
- **Overuse:** 15 on decoration flattens a whole build. Changing it often forces light updates.

### Lightmap, packed light (ışık haritası, packedLight) `minecraft`
- **Meaning:** block light and sky light handed to a renderer as one number.
- **What it changes:** custom-rendered parts darken in caves and at night like everything
  else. Replaces an item on a pedestal that glows in the dark by accident.
- **Prompt line:** `Pass the packedLight given to render() to every part. Use FULL_BRIGHT only for the emissive mask.`
- **In Minecraft:** `LightTexture.pack(block, sky)`. For an object above the block, sample at
  that position with `LevelRenderer.getLightColor(level, pos.above())`.
- **Overuse:** none. Black renders usually mean the light was read inside a solid block.

### Overlay coordinates (overlay, hasar kızarması) `minecraft`
- **Meaning:** the value that adds the red hurt tint or the white creeper flash.
- **What it changes:** custom layers react to damage together with the body.
- **Prompt line:** `Extra layers use LivingEntityRenderer.getOverlayCoords(entity, 0) so the hurt tint covers them. Blocks and items use OverlayTexture.NO_OVERLAY.`
- **In Minecraft:** the `packedOverlay` argument. The wrong value tints a block red.
- **Overuse:** no painted red flash on top; the engine already has one.

### Ambient occlusion, smooth lighting (ortam gölgesi, AO) `general`
- **Meaning:** corners and creases get darker.
- **What it changes:** a block looks set into the world. Knowing the switch also fixes dirty
  dark patches on small models.
- **Prompt line:** `Keep ambient occlusion on for the full-cube body. Turn it off for the plants, thin planes and the emissive part.`
- **In Minecraft:** root field `"ambientocclusion": false`. On Forge and NeoForge also per face
  in the extra face data. Vanilla skips AO for blocks with light level above 0. NeoForge
  21.5.30-beta and later has an improved light pipeline for odd shapes.
- **Overuse:** AO painted into the texture as well gives double-dark edges that show the grid
  on a tiled wall. Turning it off on a stone block makes it look pasted in.

### Directional face shading (yöne göre yüz gölgesi, shade) `minecraft`
- **Meaning:** the game darkens faces by direction: top 100%, north and south 80%, east and
  west 60%, bottom 50%.
- **What it changes:** boxes read as 3D without any drawn shadow. Replaces side textures that
  were darkened by hand and end up almost black.
- **Prompt line:** `Do not darken the side textures: the engine already applies 100/80/60/50%. Same ramp on top and sides.`
- **In Minecraft:** element field `"shade": false` switches it off, for flames, plants and
  glowing parts. Entities use two light directions in the shader instead, with 40% ambient.
- **Overuse:** `shade: false` on solid blocks makes them flat and glowing.

### Additive blending (toplamalı karışım, additive) `general`
- **Meaning:** the pixel's color is added to the background, so black is invisible and
  overlaps get brighter.
- **What it changes:** the right choice for sparks, lightning and energy, at small size.
- **Prompt line:** `Additive only for the 2-3 frame spark; the smoke is normal translucent. Never stack more than 2 additive layers.`
- **In Minecraft:** `RenderType.lightning()`, `energySwirl`, and (verify per version) `eyes`.
  In daylight additive effects fade out against the sky.
- **Overuse:** the main source of the white-hot AI magic look. Details: `minecraft-terms-vfx`.
