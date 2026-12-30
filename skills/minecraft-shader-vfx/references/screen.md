# Screen effects: full-screen, overlay and distortion

Targets: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1. Code uses Mojang names. Style rules come from `minecraft-anti-ai-style`; the words for screen effects
and the flash limit are in `minecraft-terms-vfx`. This guide only adds how to build them.

## 1. Decide first

Go down the list and stop at the first line that fits.

| The effect | Build it as | Shader? |
|---|---|---|
| Colour or picture on top of the view: frost, blood, cracks, scope, tint, hit marker | drawn PNG in a HUD layer, 3 strength sheets | no |
| One flat colour for 1 to 3 ticks | HUD layer with a PNG that is empty in the middle, stepped alpha | no |
| Something at a place in the world that does not bend the view | sprite, decal or quad (`references/attack.md`, `references/zone.md`) | no scene copy |
| An edge that grows by any amount, follows a direction, or darkens the scene in steps | `screen_edge` | yes |
| The view bends at one place in the world | `world_ripple`, `world_rift` on a quad | yes |
| The view bends around a point for the whole screen | `screen_shockwave` | yes |
| The whole world changes palette | `screen_palette` | yes |
| The scene becomes a drawing for 2 ticks | `screen_impact` | yes |
| The one heavy hit of a fight: still picture, two flat pages, then the blow | `screen_contrast`, `screen_blow`: `references/screen-heavy-hit.md` | yes |
| The scene gets big pixels | `screen_lowres` or the post chain `low_res` | yes |

The test: **does the effect have to read the finished picture?** If not, a texture does the job,
looks more like vanilla and cannot break with a shader pack.

Do not use a screen effect for a basic attack, a cooldown, a level-up or anything another player
did. One screen-wide effect per fight phase is plenty. If it is unclear who triggered it, put it
in the world instead.

## 2. Pick the way to run it

| Way | Use it for | Limits |
|---|---|---|
| **HUD layer + PNG** | everything that only covers | cannot change the scene |
| **Core shader + scene copy** (default for the shaders here) | one-pass effects with values that change | you copy the picture yourself, code is in `java/client/ScreenFx.java` |
| **Vanilla post chain** | fixed looks, several passes, looks that resource packs may edit | vector uniforms need an accessor, no `#moj_import`, namespaced programs do not load on plain Fabric |
| `GameRenderer.loadEffect` | never for abilities | one slot, shared with the creeper, spider and enderman views and other mods |

Why the core shader is the default: it takes any uniform each frame, uses `#moj_import`, accepts
your namespace on all three loaders, and reloads with resource packs through the normal shader event.
Post chains are in `references/screen-post-chain.md`.

## 3. Order of one frame

1. Level is drawn. Main target holds colour and **world depth**.
2. `renderWorld()`: copy colour and depth, draw distortion quads. Hook: `RenderLevelStageEvent`
   `AFTER_LEVEL` (Forge, NeoForge), `WorldRenderEvents.END` (Fabric).
3. The game **clears depth** and draws the hand. Right after that the depth buffer only holds the hand. Before the HUD it is cleared again.
4. `renderScreen()`: for each active effect copy colour, then draw a full-screen quad. Hook:
   `RenderGuiEvent.Pre`, or the mixin in `java/fabric-1.21.1/GameRendererMixin.java` (needed on Fabric, and it also
   works with the HUD hidden by F1).
5. HUD, then the open screen.

So: anything that needs world depth runs in step 2. Anything that must also change the hand runs in
step 4. The HUD stays readable in both. Details and reasons: `references/screen-scene-copy.md`.

## 4. Rules for the look

- **One big-pixel grid.** `PixelSize = max(2, windowHeight / 240)`: 3 at 720p, 4 at 1080p, 6 at 1440p.
  That is the size the automatic GUI scale gives, so effect and HUD match. Do not tie it to the
  player's GUI scale: at scale 1 the effect would turn smooth.
- **World quads use world texels**, 16 per block, not the screen grid.
- **Move whole pixels.** Offsets are rounded to whole big pixels. Read with `texelFetch`, never `texture()`.
  A half-pixel offset is what makes a distortion look like glass.
- **Step the time.** Uniforms get the age in whole ticks. Only the screen position of a world point
  is updated every frame, or it lags behind the camera.
- **No perfect ring.** Uneven wedges, own radius per wedge, about one in five missing, 16 push directions.
- **Never fade a full-screen effect in or out with alpha.** Grow it from the edge, spread it as a broken
  front, or cut. Three strength steps look better than a slider.
- **Flat tones.** At most 5 ramp colours for a palette, 3 for an impact frame. No blur, bloom, chromatic
  aberration, film grain, scan lines or lens dirt. One exception: `screen_blow`, for 7 ticks after a heavy hit.
- **Dither off by default.** A screen-locked dither crawls over the world when the camera moves. If the
  steps are too hard, use 0.25, not 1.
- **Leave the middle alone.** Edge effects stay out of the middle 60 percent of the screen.

## 5. Rules for the code

- Read the scene from a **copy**. Sampling the target you draw into is undefined in OpenGL.
- Keep one copy target and one manager for the whole mod. Several effects run in a fixed order:
  shockwave, low resolution, palette, edge, impact. One effect per slot; a new one replaces the old one.
- Compare the copy's size with the main target every frame and resize when they differ. This covers
  window resize, fullscreen and mods that change the render size.
- End effects by comparing `mc.level` and `mc.player` with the objects they started on. A new level object
  means dimension change or logout, a new player object means respawn. Also clear while the player is
  dead. No loader event is needed, and none can be missed.
- Count life in client ticks and stop counting while the game is paused. The first tick after the start does not count: a packet arrives
  between two ticks, and a 2-tick frame would stand for 1 tick on some hits and 2 on others.
- A state without an end (domain, frost) is owned by the server: it sends start and stop, and the client
  also ends it when its source entity is gone.
- After drawing, restore depth mask, depth test, cull and the default blend function, and bind the
  main target again.
- Keep the shader field null-safe: if a program failed to load, skip the effect.

## 6. Shader packs

With Iris or Oculus and a pack **in use**:

- Mod core shaders drawn while the level is still rendering are skipped or drawn into the pack's own
  buffers. Drawing after the level is finished works on paper: that is why the hooks above are
  `AFTER_LEVEL` and `END`, not `AFTER_PARTICLES` and `LAST`.
- The pack draws the hand together with the level, so world quads can end up over the hand.
- The pack may already have its own colour grading and vignette. A palette shift on top is usually fine,
  a second vignette is not.

Do this: full-screen effects stay on (they only need the finished picture). World distortion quads are
replaced by a drawn sprite when `IrisApi.getInstance().isShaderPackInUse()` is true. Offer the player a
config switch, because no rule fits every pack. Not tested with a pack; see `references/sources.md`.

## 7. Comfort: do not ship without it

- **Off switch** for all screen effects and a separate one for flashes in the mod config.
- Multiply every push by `options.screenEffectScale()` ("Distortion Effects"). At 0 nothing may bend.
- Skip impact frames when `options.hideLightningFlash()` is on. Show the sprite hit instead.
- At most one brightness change of the whole screen per second (the manager enforces 20 ticks).
- An ability must stay understandable with everything here switched off.

Numbers and reasons: `references/screen-comfort.md`.

## 8. Cost

Each full-screen effect is one copy plus one pass over every pixel, and it is paid even if the effect
looks small. Two or three at once are fine on a normal graphics card; at 4K on integrated graphics each
one hurts. Cut it down in this order: run fewer at once, put the effect on a world quad so only its
pixels are paid, or replace it with a texture. Only `screen_blow` loops, over 8 samples.
Not measured on a real graphics card.

## 9. What breaks after 1.21.1

| Version | Change |
|---|---|
| 1.21.2 | post files move to `assets/<ns>/post_effect/`, passes use `program`, `inputs`, `output`, samplers are called `InSampler`; programs live under `assets/examplemod/shaders/post/` |
| 1.21.5 | shader JSON files are gone, passes name `vertex_shader` and `fragment_shader`; core shaders need a pipeline object in code |
| 1.21.6 | post uniforms are grouped in blocks (`BitsConfig`), values are written as `value` |

The GLSL bodies survive with small edits. The Java here does not. Checked by comparing the
vanilla `creeper.json` of 1.21.1, 1.21.2, 1.21.4, 1.21.5, 1.21.6 and 1.21.11.

## Files

| File | Content |
|---|---|
| `references/screen-effects.md` | the seven shader effects: uniforms, palette, ticks, what breaks the symmetry, fallback |
| `references/screen-heavy-hit.md` | the pages and the blow of a heavy hit: masks from depth, hooks, values per tick |
| `references/screen-overlays.md` | frost, hit marker and tint without a shader |
| `references/screen-scene-copy.md` | hooks per loader, copying colour and depth, world quads, traps |
| `references/screen-post-chain.md` | vanilla post JSON, running your own chain, what Fabric needs |
| `references/screen-comfort.md` | flash limits, vanilla settings, config |
| `assets/examplemod/shaders/core/` | seven `screen_` and two `world_` programs |
| `assets/examplemod/shaders/post/`, `assets/examplemod/shaders/program/` | post chain versions `low_res` and `dark_world` |
| `java/client/ScreenFx.java`, `java/client/ScreenShaders.java` | manager, one method per effect. `VfxShaderEvents` hooks them up |
| `java/client/HeavyScreen.java` | still picture, pages, depth copies and the blow. You hook it up yourself |
| `preview/screens.png`, `preview/heavy_hit.png` | how they look. The second one is from the running game |

The core shaders import `drawn_shape.glsl` and `pixel_look.glsl`: copy both along.
