# Charge-up and summon

## A. Charge-up (`charge_core`)

Reads as: pieces come in from below and lock into a lump. Four clear stages, so the player can time it.
Preview: `preview/zones.png`.

**Layers**: one camera-facing quad of 3 x 3 blocks at the hand, plus the item model of the stage. No ground ring and no beam upwards.

**Mesh**: `ZoneMeshes.facing(out, 1.5f, 1.5f, cameraRight, cameraUp, stage, seed, 0, release)`.

**Bytes**: `r` = stage 0..3, `g` = seed, `a` = release step (0 while charging, then 1..10).

**Ramp**: `1F4A6B 3F8FB0 93D8CF FBF7D4`. Others: ember `5A2038 B03A35 EE8A3C FFE29A`, void `2A1A44 6A3C8C B878B8 F6D8E4`.

**Timing**

| Tick | Stage | What |
|---|---|---|
| 0 | 0 | 4 shards, a 3 texel spark. Sound pitch 0.8 |
| 12 | 1 | 6 shards, small lump. Pitch 1.0 |
| 26 | 2 | 8 shards, lump with 3 chips. Pitch 1.2 |
| 44 | 3 | 10 shards, full lump, 4 chips. One short "ready" sound, then quiet |
| release 1 to 2 | | lump at 1.6 times its size, shards gone |
| release 3 to 10 | | it breaks up in clumps while the attack leaves |

Stages get longer: 12, 14, 18 ticks. The size jumps with the stage and does not grow in between.

**Loop**: each shard has its own trip of 9 to 16 ticks and comes from a new direction every time. The lump has 4
outlines and picks one at random every 4 ticks.

**What breaks the symmetry**: 70 percent of the shards come from below or the sides, the lump has 6 or 7 unequal facets with one
flat colour each, a square hot spot off its middle, chips at uneven distances.

**On others**: at the right hand, half a body width plus 0.35 blocks ahead. In the middle of the body the model hides the lump and only
shards are seen.

**First person**: place it 0.35 blocks right and 0.35 down from the view line, 0.9 ahead, and draw it at stage size minus one.
Shards that cross the middle of the screen are the first thing to remove.

**Fallback**: `textures/vfx/fallback/charge_core.png`, 4 frames across, 4 stages down, cells 48x48,
`ZoneSheets.cells(out, "charge_core", age / 4)`. Release: draw nothing and let the attack start.

**Sprite is better when** the charge takes under 15 ticks, or it is a bow, gun or staff: item-model stages plus one glint are clearer
(`minecraft-ability-vfx`, "Charge-up").

## B. Summon (`void_pool` or `ground_sigil`, then `summon_curtain`)

Reads as: the ground opens, torn cloth rises, and when it falls apart somebody stands there.
Preview: `preview/zones.png`.

**Layers**

| Layer | On what |
|---|---|
| floor | `void_pool` radius 1.6 for a shadow, `ground_sigil` for a ritual. One of them, not both |
| curtain | 5 upright strips, `ZoneMeshes.curtain(out, seed, yaw, scale, risenTicks, tornTicks)` |
| the creature | your entity, starts invisible |
| 4 scraps | 8x8 particles, thrown up and falling, at the tear |

**Bytes, curtain**: `r` = risen 0..15 + torn 0..15 * 16, `g` = seed, `b` = half width, `a` = height, in texels.

**Ramp**: `1A1426 3A2A57 7F58A8 E3C2EA`. For bone or gold use the same four steps of the summoner's aura.

**Timing**

| Tick | What |
|---|---|
| 0 to 10 | the pool spreads |
| 10 to 17 | strips shoot up, each 0 to 4 ticks late, bright upper edge |
| 18 | the creature becomes visible, hidden behind the strips. Main sound here |
| 18 to 21 | hold. Nothing moves except the cloth |
| 22 to 33 | strips tear from the ground upwards |
| 40 to 50 | the pool closes, one step after the creature moved for the first time |

Scale: 1.0 for a zombie. For a wolf 0.7, for a golem 1.6 with **7 strips** instead of bigger texels. Add rows to
`CURTAIN` for that.

**Many at once** (a shadow army): give the curtain to the first three and the leader. The others get a pool of radius 0.8 and rise out of
it, 0 to 12 ticks apart. Forty curtains are a wall.

**What breaks the symmetry**: strip sizes 10, 8, 14, 9 and 6, one of them clearly the largest and behind the creature, uneven angles
and delays, holes stretched upwards, a light edge on one side.

**First person**: the summoner stands beside it and sees everything. If the summoner is inside, skip the strips within 1 block of the camera.

**Fallback**: `textures/vfx/fallback/summon_curtain.png`, 5 phases across (rise, rise, full, tear, tear), 5 strips down, cells
32x64, mesh seed 0, `ZoneSheets.curtainColumn(risen, torn)`. The floor is the `void_pool` or `ground_sigil` sheet.

**Sprite is better when** small mobs appear often: "Summon circle" in `minecraft-ability-vfx`.
