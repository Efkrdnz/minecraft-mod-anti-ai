# Reading the scene: hooks, copies, depth, world quads

The full code is in `java/`. This file says why it is written that way.

## Hooks

| | After the level, before the hand | After the hand, before the HUD |
|---|---|---|
| Forge 1.20.1 | `RenderLevelStageEvent`, stage `AFTER_LEVEL` | `RenderGuiEvent.Pre` |
| NeoForge 1.21.1 | `RenderLevelStageEvent`, stage `AFTER_LEVEL` | `RenderGuiEvent.Pre` |
| Fabric 1.21.1 | `WorldRenderEvents.END` | mixin after `LevelRenderer.doEntityOutline()` in `GameRenderer.render` |

- **Fabric has no HUD event that fires early enough.** In 1.21.1 `HudRenderCallback` fires at the end of
  the HUD, so a full-screen pass there also bends the hotbar.
- **F1.** `RenderGuiEvent.Pre` belongs to the HUD. On NeoForge 1.21.1 it still fires with the HUD hidden (seen in the game). On Forge
  1.20.1 it may not, and the effect disappears with the HUD (verify). The mixin does not have this problem.
- **Forge 1.20.1 trap.** At `AFTER_LEVEL` Forge passes the pose stack that was used to build the
  *projection*, not the camera pose. `getPoseStack()` from there puts quads in the wrong place. Remember
  the pose from `AFTER_WEATHER` and use it at `AFTER_LEVEL` (`java/forge-1.20.1/VfxShaderEvents.java`).
- **NeoForge 1.21.1:** `getPoseStack()` is empty at this stage; use `getModelViewMatrix()`.
- **Fabric 1.21.1:** `context.positionMatrix()` is the camera rotation.

## Colour copy

```java
GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, copy.frameBufferId);
GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
main.bindWrite(true);   // always bind main again, or the HUD draws into your copy
```

One `TextureTarget(width, height, true, Minecraft.ON_OSX)` for the whole mod, made on first use on the
render thread. Bind it with `shader.setSampler("SceneSampler", copy.getColorTextureId())` and list the
sampler in the JSON. Do not call it `Sampler0`: the game overwrites `Sampler0` to `Sampler11` with
its own textures at every draw.

## Depth copy

`copy.copyDepthFrom(main)` is vanilla. Three things to know:

1. **Do it before the hand.** The game clears depth right before it draws the hand, and once more before the HUD. So at
   `RenderGuiEvent.Pre` the depth is empty, without the hand too. Only right after the hand, where the Fabric mixin sits, does it hold
   the hand and nothing else. To know what is hand, copy it there: `../minecraft-impact-frame/references/how-it-works.md`.
2. **Formats must be equal.** On Forge and NeoForge another mod can call `enableStencil()` on the main
   target, which changes its depth format. Then the copy needs `enableStencil()` too.
3. **`copyDepthFrom` leaves no target bound.** Bind main again.

Distance in blocks, if an effect needs it:

```glsl
// Near and Far: 0.05 and GameRenderer.getDepthFar() in vanilla. Or take them from the projection matrix.
float blocks(float depth, float near, float far) {
    float z = depth * 2.0 - 1.0;
    return 2.0 * near * far / (far + near - z * (far - near));
}
```

Round the result to whole blocks before using it, or distance bands turn into a smooth fog.
In Fabulous graphics main depth holds solid things only; water and particles are not in it.

## Distortion on a world quad

What the two `world_*` shaders do, step by step:

1. The quad is drawn at `AFTER_LEVEL` with depth test on and depth write off. Terrain in front hides it
   for free, and the hand is drawn over it later.
2. `ViewProj` is an own uniform (`projection * camera rotation`), corners are camera-relative. This avoids
   touching `RenderSystem` matrices, whose types changed between 1.20.1 and 1.21.1.
3. The cell on the quad is `floor(quadUv * Texels)`, 16 per block. Shape and push are decided per cell.
4. A push of whole **world** texels becomes screen pixels through the derivatives:
   `inverse(mat2(dFdx(t), dFdy(t))) * push`. So the effect shrinks with distance like a texture. Take the
   derivatives from the raw `quadUv * Texels`, never from the floored cell.
5. The scene is read at `gl_FragCoord.xy + push`, clamped to the screen.
6. If the depth there is nearer than the quad, the unmoved pixel is used. Without this check a mob in front
   of the rift smears into it.
7. Everything else is `discard`. Output alpha is 1, there is no blending.

Limits: the copy holds what was on screen, so nothing hidden can appear in it, and two overlapping
distortion quads do not bend each other. Both are fine at this scale.

## Blend state: 1.20.1 and 1.21.1 differ

In 1.20.1 the `"blend"` entry of a core shader JSON is applied when the shader is bound and wins over
`RenderSystem` calls. In 1.21.1 core shaders no longer read it. So do both: write alpha 1 with the blend of
the vanilla programs in the JSON (`srcalpha`, `1-srcalpha`) **and** call `RenderSystem.disableBlend()`.

Do not write one/zero in the JSON, although the picture is opaque. 1.20.1 remembers the blend of the last core shader and changes it again when
the next shader is bound. What is drawn right after `RenderGuiEvent.Pre` is the vignette: it then lost its own blend and covered the
screen in black. Seen in the game on Forge 1.20.1. `shader_check.py` warns about it.

## Several effects

Each slot copies the picture again, so the next effect sees the result of the last one. Order matters:
distortion first (it moves real pixels), low resolution next, then the palette (it hides both), then the
edge, then the impact frame, which replaces the picture. Edge after palette keeps its own colours. If the
edge should obey the domain palette, swap the two.

## Removal

`ScreenFx.bind()` compares the level and player objects at every tick and at every start:

| Event | What changes |
|---|---|
| logout, kick, server switch | `mc.level` becomes null or a new object |
| dimension change | new level object |
| respawn | new player object |
| death screen | `player.isDeadOrDying()` |
| resource reload (F3+T) | the shader event runs again and replaces the instances in `VfxShaders` |
| config switched off | next tick clears |

A resize needs nothing: sizes are compared before each copy.
