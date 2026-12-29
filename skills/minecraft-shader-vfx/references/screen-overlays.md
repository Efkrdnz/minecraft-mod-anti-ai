# Overlays without a shader

First choice for anything that only covers the view. Works with every shader pack and every version.

## How vanilla does it, and one flaw to avoid

Vanilla draws one 256 x 256 picture over the whole window (`pumpkinblur`, `powder_snow_outline`,
`vignette`). On a 16:9 window its texels become 1.8 times as wide as tall, and the vignette files are
filtered smooth. For a drawn pixel edge that looks wrong. Two ways out:

1. **Corner sheet** (best): four different corners plus edge strips, one texel = one GUI pixel. Code:
   `java/client/EdgeOverlay.java`, sheet layout in its comment.
2. **Wide sheet:** draw at 480 x 270 and stretch. Texels stay square on 16:9 and close to square elsewhere.

Four different corners, not one corner mirrored four times. Mirroring is what makes it look generated.

## Where to register

| Loader | Call | Position |
|---|---|---|
| Forge 1.20.1 | `RegisterGuiOverlaysEvent.registerBelowAll("frost", overlay)` | below the HUD. Check `options.hideGui` yourself |
| NeoForge 1.21.1 | `RegisterGuiLayersEvent.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, id, layer)` | with vanilla's own overlays, below crosshair and hotbar |
| Fabric 1.21.1 | mixin at the end of `Gui.renderCameraOverlays` | the same. `HudRenderCallback` runs after the HUD and would cover the hotbar |

## Frost

- Three sheets, not one with changing alpha: thin rim, short shards, long shards. Swap at 1/3 and 2/3 of the
  freeze. 4 colours, each shard with a light and a dark side.
- Hold each sheet at least 10 ticks. When it thaws go back down the sheets, and drop 2 or 3 pieces as
  particles.
- Vanilla already shows powder snow frost. Hide yours while `player.getTicksFrozen() > 0`, or both stack.

## Hit marker

- 64 x 64 sprite at one screen edge, toward the attacker, 3 frames, holds 1-2-2. Two variants, picked by seed.
- Warm dull red `#A8423A`, `#7A2A2C`, one lighter tone. Not pure red.
- Not for every hit: only when the attacker is outside the view.

## State tint

- If a tint is really needed: a 16 x 16 tiling pattern at 2 alpha levels, like vanilla's underwater overlay,
  not a flat `fill()`. Middle of the screen at 15 percent or less.
- Better: put the state on the hand, the held item or the hotbar slot.

## Scope or mask

- Drawn frame, square texels, opaque outside. Vanilla fills the rest of the window with black bars next to
  the spyglass picture; do the same instead of stretching.
