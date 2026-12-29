# Shaders on something else: entities, armor, items, blocks, icons

For a coding agent working on Forge 1.20.1, NeoForge 1.21.1 or Fabric 1.21.1. Loading, registering and
`RenderType` basics are in `references/pipeline.md`. This folder covers what changes when the shader does not sit on
its own quad but on a model that already has a texture, light, a hurt tint and other layers.

Look at `preview/models.png` before you start. It shows what "done" looks like.

## 1. First ask vanilla

Most of these looks need no custom shader. Take the first row that fits.

| Wanted | Do this first | Custom shader only if |
|---|---|---|
| Glowing eyes, runes on a mob | drawn emissive layer: `RenderType.eyes(tex)`, GeckoLib `AutoGlowingGeoLayer` | the lit part has to grow or run |
| Mob falls apart into pixels | the ender dragon's two passes: `dragonExplosionAlpha(mask)` + `entityDecal(tex)` | you want a hot edge or a new pattern per mob |
| Red hurt tint, white swell | overlay coordinates: `OverlayTexture.pack(u, v)` | the flash must keep the drawing readable or break up |
| Energy shell on a charged mob | `RenderType.energySwirl(tex, u, v)` with your own drawn texture | never |
| Starry void surface | `RenderType.endPortal()` | you want your own void (see `references/zone.md`) |
| Glowing gem on an item | second model layer, or an animated texture (`.png.mcmeta`) | it reacts to charge, or fills up |
| Machine that is on | second block texture with `lit=true`, animated texture | the light travels from a source or fills to a level |
| Enchanted look | vanilla glint | the item needs its own identity |
| Cooldown on an icon | vanilla top-down cover | the cover has to look drawn, not computed |

## 2. The six rules

1. **Work in the texture's own texels.** `cell = floor(uv * textureSize(Sampler0, 0))`. Every decision is made
   per cell, so nothing slides over the model or blurs. Never use screen position (`gl_FragCoord`) or
   world position as the pattern's coordinate on a model: the pattern swims when the mob walks.
2. **Data travels in the vertices, not in uniforms.** Twenty zombies can share one draw call, and a uniform has
   one value per draw call. Here the vertex colour carries it: r = progress, g = seed, b = palette or size,
   a = 255, the same order as in every shader of this set. `UV1` is the hurt overlay on an entity, so it is taken.
3. **Recolour the drawing, do not cover it.** Read the brightness of the mob's own texel, turn it into one of four
   tones, and take that tone from the effect's palette. Eyes, belt and folds stay readable.
4. **One seed per limb.** Left and right limbs often use the same texels, so one pattern gives a mirrored mob.
   `FxParts` and `GeoDissolvingRenderer` change the seed per part.
5. **Hold every frame.** Progress in steps of 2 ticks, embers 4, wisps 5. Never pass `partialTick` into an effect value.
6. **Every effect has a second path on a vanilla render type.** With an Iris or Oculus pack on, a custom core shader
   draws nothing in the world and logs nothing. `scripts/bake_entity_sheets.py` bakes the same pattern, hash for hash, and
   `Fx.usableInWorld()` picks the path every frame. GUI and HUD are not affected.

## 3. Replace or cover

| | Replace the pass | Cover it with a second pass |
|---|---|---|
| Used by | dissolve, item charge, item glint | flash, frost, burn, shadow, block veins |
| Holes possible | yes | no, the base shows through |
| Cost | none | the model is drawn twice |
| Needs | control over the renderer | only the texture, works on any mob through a layer |
| Trap | the base must really not be drawn | must not be drawn before the base |

A cover pass uses the same matrices and the default depth test (less or equal), so it lands exactly on the base.
That works because `gl_Position` is the same expression as in vanilla: `ProjMat * ModelViewMat * vec4(Position, 1.0)`.
Do not "improve" it. If you still see flicker on some GPU, use `FxRenderTypes.armor`, which nudges the pass forward.

**Order trap:** the item sheets (`Sheets.*`) and glint types are fixed buffers and are flushed late, while your type uses the
shared buffer and is flushed early. A cover pass on an item can therefore be drawn first and vanish under the item. That is why
items here REPLACE the pass. On NeoForge `RegisterRenderBuffersEvent` can also give your type a fixed buffer.

## 4. The effects

| Shader | On | Life | What keeps it uneven |
|---|---|---|---|
| `entity_dissolve` | body, armor, held item | 20 ticks, step 2 | 5-texel clumps, seed per limb, bright texels go last |
| `entity_flash` | any mob | 4 ticks | full for 1 tick, then breaks off in clumps, no fade |
| `entity_frost` | any mob | grows, then holds at 0.45 to 0.7 | clumps, crossing cracks, snow only on faces that look up |
| `entity_burn` | any mob | grows | ember clumps on their own beats, front of 1 to 2 texels |
| `entity_shadow` | any mob | grows, then holds at 1.0 | wisps climb a texel every 5 ticks, wobbling border |
| `item_glint` | item | 1 s sweep, 3.5 s rest | torn band, width changes per sweep, outline stays dark |
| `item_charge` | item | follows the charge, 16 steps | torn front, random spits only at full charge |
| `block_veins` | block face | fills, then pulses | the channels are DRAWN; two unevenly spaced pulses |
| `gui_cooldown` | icon | follows the cooldown | edge torn by whole texels |

Each has its code, palette, timing and fallback in `references/model-recipes.md`.

## 5. Order of work

1. Get the vanilla fallback on screen (`bake_entity_sheets.py`, then the layer with the shader path switched off).
2. Copy the shaders you use, their vertex shader and the three includes `pixel_look`, `drawn_shape` and `entity_fx` into
   `assets/<modid>/shaders/`. Replace `examplemod` in them.
3. Copy the Java: `java/client/`, the `mc-` folder of your version and the loader folder. Delete the rows of `Fx` you do not ship.
4. Compile outside the game with `shader_check.py`, then load it in the game. F3+T reloads GLSL.
5. Fit the tones: `efx_tone(color, 0.08, 0.62)` expects a fairly dark mob. For a snow golem use about `0.35, 0.95`. All
   four tones should appear on the model.
6. Test the list in section 6.

## 6. Test list

Two mobs side by side at different stages (catches uniforms). A baby and an armored mob. Invisible and glowing
(spectral arrow). Day, night, inside fog. Hurt while frozen. Item in first person, third person, off hand, inventory, on the
ground, in a frame. Block with a solid neighbour. A shader pack switched on and off while the effect runs.

## 7. Do not

- No fresnel rim, no `pow(1 - dot(N, V), n)`, no smooth glow falloff, no scrolling cloud texture over a skin.
- No additive white over the whole mob: it hides the drawing and washes out in daylight.
- No perfect wipe line through the model. If it must have a direction, start the limbs at different ticks.
- No alpha below 255 on the body. Half-see-through mobs sort badly and look modern. Discard whole texels.
- No glint on every item. One rare item with its own sweep reads as special, ten read as a mistake.

## 8. Later versions

The GLSL ideas carry over, the plumbing does not. 1.21.2 gives renderers a render state object (layers get
`S state, float, float` in place of the entity) and replaces `ShaderInstance`; compute seed and progress in
`extractRenderState`. 1.21.4 removes `BlockEntityWithoutLevelRenderer` for data-driven item models with special renderers.
1.21.5 removes the program JSON and moves state into `RenderPipeline`. Vertex data matters even more there. Table in
`references/pipeline-versions.md`. (The renderer changes in this paragraph: verify on the exact version.)

## 9. Files

| File | Read it when |
|---|---|
| `references/model-recipes.md` | building one of the nine effects |
| `references/model-vanilla.md` | choosing a vanilla type, or copying a vanilla look |
| `references/model-hookup.md` | registering, access widening, item renderers, GeckoLib, Yarn names |
| `scripts/bake_entity_sheets.py` | making the shader pack fallback textures |
| `scripts/mask_from_letters.py` | turning a letter drawing into a channel mask |
