# Dash and afterimage

**Reads as** a body that was there a moment ago. Preview: `preview/scene_dash.gif`.

| Layer | Quad | What |
|---|---|---|
| Body copies | the player model in 2-3 stored poses | `afterimage` |
| Speed slivers | one ribbon from start to end at body centre, 28 texels high | `dash_streaks` |
| Kick-off | 3 dust sprites at the start, thrown backwards | sprite particle |

Use the copies **or** the slivers for a small dash, both for a signature move.

**afterimage**: takes the real skin and turns it into three ramp steps, so face and clothes stay readable as a
drawing. It then loses clumps of skin texels, feet first. `FeetFirst` 0.6. The holes sit on the model's own
texels, so they turn with the arms. `Afterimages.capture` stores the part poses right after the game draws
the player (`RenderPlayerEvent.Post` on Forge and NeoForge; on Fabric a mixin at the end of the player
renderer's `render`). Slim and wide models both work because the renderer's own model is stored.
**dash_streaks**: `Density` 0.62, the share of 3-texel rows with a sliver. The back end of each sliver
catches up with its front, each at its own pace.
**Ramp**: `void`, `steel`, `storm`. Copies use columns 1 to 3, never the hot one: they are the past.

| Tick | Server | Client |
|---|---|---|
| 0 | sets the velocity or moves the player, no damage for 6 ticks | dust and sound; copy 1 (life 8) |
| 2 | | copy 2 (life 10) |
| 3 | end of a blink dash | slivers appear in full |
| 4 | | copy 3 (life 12) |
| 5-14 | | copies and slivers fall apart, oldest first |

**Breaks the symmetry**: uneven spacing of the copies, different lives, each pose is a real pose from the
run, slivers of three weights. Three equal copies at equal steps look like a printing error.
**First person**: the caster should see almost nothing of this. Ghosts nearer than 0.8 blocks to the camera
are skipped. Give the caster a short FOV change (at most 10 percent, scaled by the FOV effect setting) instead.
**Sound**: `PHANTOM_FLAP` pitch 1.4 or `ENDER_DRAGON_FLAP` volume 0.3, pitch 1.8.
**Fallback**: `textures/vfx/fallback/dash_streaks_<row>.png`. The copies fall back to the
same stored pose on `RenderType.entityTranslucent(skin)`, with a tint per ramp row and alpha in three steps (160, 96, 48).
**Sprite is better** for a short everyday dodge: 4 dust puffs and nothing else.
