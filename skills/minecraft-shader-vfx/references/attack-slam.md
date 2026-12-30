# Ground slam and crack

**Reads as** weight reaching the floor, and the floor giving way. Preview: `preview/scene_slam.gif`.

| Layer | Quad | What |
|---|---|---|
| Crack | flat on the ground, 64x64 or 96x96 texels, 0.02 above it | `ground_crack` |
| Dust front | flat, 96x96 (6 blocks), 0.05 above the ground | `slam_wave`, ramp `dust` |
| Debris | 10 to 14 block particles of the block that was hit, upwards | `BlockParticleOption`, thrown as in `../minecraft-impact-frame/references/how-it-works.md` |
| Big star | only for a heavy slam, billboard 40x40 at the fist | `impact_burst` |

The dust front is lit by the world and the crack is too once it has cooled. Only fresh cracks glow, and only
for magic: set `HotTicks` to 0 for a plain stone slam.

**Uniforms**: crack `Arms` 5, `HotTicks` 14; wave `Pieces` 13, `Missing` 0.25.

| Tick | Server | Client |
|---|---|---|
| -5 to 0 | leap or raised arm; decide the centre | body animation, 2 dust motes under the target spot |
| 0 | damage in the radius, upward knockback, sends centre, ramp row, seed | crack at 36 percent, dust starts, heavy sound, debris |
| 1 | | crack at 82 percent |
| 2 | | crack complete: everything after this only cools |
| 0-7 | | the dust front runs out fast, then slows: 24, 48, 66, 78, 86, 92, 96, 98 percent |
| 14 | | last glow gone, dark cracks stay |
| 40-60 | | thin ends close first, then the middle |

**Uneven ground.** One quad only works on a flat floor. Otherwise scan the block tops and give every top face its
own piece: `minecraft-client-vfx` (its `quads.md`) has `DecalScanner.scan` and `DecalPatches.emit`. Pass `new QuadShapes.Sheet(1, 1)` so the
UVs come out in texels, as this shader wants. Scan once at the cast, not every frame.

**Breaks the symmetry**: the centre is off by 1 to 3 texels, one arm is far longer, arms zigzag by uneven amounts, some
fork, some neighbours are joined into a plate; a quarter of the dust pieces is missing and the rest run at
their own speeds.
**Sound**: `GENERIC_EXPLODE` at volume 0.5, pitch 0.6 (a Holder in 1.21) with `ANVIL_LAND` at volume 0.25,
pitch 0.5, and `STONE_BREAK` or the floor's own break sound on tick 1.
**Fallback**: `textures/vfx/fallback/ground_crack_<row>.png` and `textures/vfx/fallback/slam_wave_dust.png`.
**Sprite is better** for the crack in most mods: a drawn 64x64 crack in 3 frames costs nothing and can be
prettier. The shader earns its place when slams happen often, in several colours or in several sizes.
