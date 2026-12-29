# Shield

## A. Personal shield: loose plates (`ward_plate`)

Reads as: broken slabs of thick glass that hang around the player and catch a blow.
Preview: `preview/zones.png`.

**Layers**

| Layer | On what | Notes |
|---|---|---|
| 11 plates | upright quads, 0.6 to 1.1 blocks across, 0.72 to 1.14 blocks from the body axis | `ZoneMeshes.plates`, numbers in `PLATES` |
| cracks and burnt clumps | same quads, hit step | no extra geometry |
| 3 falling shards | normal 8x8 particles with gravity | on a hit, and one per plate when it closes |

**Bytes**: `r` = open 0..15 + hit step * 16, `g` = seed, `b` = half width in texels (+128 = edge only),
`a` = half height in texels.

**Ramp**: `2F4A63 4F8296 8FC7C0 F2F3D6`. Others that work: ember `4A2030 8E3A38 DB7A3E FBDF9A`,
bone `3B3440 6F6470 B9AA98 F4EAD2`, moss `24402F 4B7A48 9DB95E F1F0BE`.

**Timing in ticks**

| Tick | What |
|---|---|
| 0 to 6 | plates start one by one, each draws itself in over 5 ticks from a lower corner |
| 11 on | idle. The mesh follows the body yaw with 4 ticks of lag, so turning feels heavy |
| hit 0 to 1 | the plate on that side is pushed in 2 texels, clumps go bright, short cracks |
| hit 2 to 4 | cracks at full length, push gone |
| hit 5 to 11 | cracks darken and break up |
| close 0 to 11 | the draw-in runs backwards, plates leave in a different order |

Which plate: the one whose yaw is nearest to the attacker, `ZoneMeshes.plateToward(laggedYaw, atan2(-dx, dz) in degrees)`.

**Loop**: only a two-texel glint crosses a plate now and then. Plates do not orbit and do not bob.

**What breaks the symmetry**: hand-set sizes and angles, more plates left and in front, an open gap at the
right back, four different corner cuts per plate, a small window broken out of some, light from the upper left and a heavy dark lower edge, which is what separates them from grass.

**First person**: pass `viewYaw`. Plates within 22 degrees at eye height are left out, plates within 60 degrees
show their edge only.

**Fallback**: `textures/vfx/fallback/ward_plate.png`, 11 cells of 32x32 in one column, mesh seed 0.
Hit: the plate still jumps in by 2 texels, because that is geometry. Add 3 shard particles for the cracks.

**Sprite is better when** the shield is up for less than a second or blocks one hit. Use "Shield block" from
`minecraft-ability-vfx`.

**Draw call** (Mojang names, inside the drawing you give to `ZoneEffects.start`, both paths):

```java
int[] ramp = { 0x2F4A63, 0x4F8296, 0x8FC7C0, 0xF2F3D6 };
boolean mine = player == Minecraft.getInstance().getCameraEntity()
        && Minecraft.getInstance().options.getCameraType().isFirstPerson();
float view = mine ? player.getYRot() : Float.NaN;
if (ZoneFx.usable("ward_plate")) {
    ZoneFx.draw("ward_plate", ZoneFx.standing("ward_plate"), stack, buffers, camera, feet, 0f, ramp,
            out -> ZoneMeshes.plates(out, seed, laggedYaw, age, closing, hitPlate, hitAge, view));
} else {
    ZoneFx.drawSheet(ZoneFx.sheet("ward_plate"), stack, buffers, camera, feet, 0f,
            out -> ZoneMeshes.plates(ZoneSheets.cells(out, "ward_plate", 0), 0, laggedYaw, age, closing,
                    hitPlate, hitAge, view));
}
```

`feet` is the interpolated position of the player (`player.getPosition(partialTick)`), all other numbers are
whole ticks.

## B. Standing barrier: dented dome (`ward_dome`)

Reads as: almost nothing until you come near or something hits it. The idea is the world border's: a barrier
may be close to invisible while nobody touches it.
Preview: `preview/zones.png`.

**Layers**

| Layer | On what |
|---|---|
| broken strokes on slanted rows | low-poly shell, `ZoneMeshes.shell(radius, patches 6, dent 0.04, sink 0.1)` |
| foot, 1 to 4 texels, with gaps | the lowest texels of the same shell |
| hit clumps | the same shell, strength per corner from `ZoneMeshes.dent(...)` |

The shell is the upper half of a cube blown up to a sphere. That keeps texels nearly square and has no
pole where everything runs together. Corners are moved in or out by up to 4 percent.

**Bytes**: `r` = open 0..255, `g` = seed, `b` = height (differs per corner), `a` = hit strength (differs per corner).

**Ramp**: `2C4A5C 4A8A94 86C9BA EEF5D2`.

**Timing**: open 14 ticks from the ground up, one side ahead of the other with a thin bright front. Hit: swells 3
ticks, gone after 10. Close: play the opening backwards in 10 ticks. Only the newest three hits are drawn.

**Loop**: rows 6 texels apart move by minus 1, 0 or 1 texel every 3 or 4 ticks. Stroke length is 5 to 19 texels and
differs per row.

**What breaks the symmetry**: bare areas of about 40 texels, strokes thin out towards the top, the dented outline.

**From inside**: strokes get denser within 5 blocks of the camera and stay sparse further away. The sky stays open.

**Fallback**: `ward_dome_side_r4.png` and `ward_dome_top_r4.png` on the same shell (`ZoneSheets.shell`, radius 4, seed 23).
The strokes stand still there, which hardly shows. For a hit add one 16x16 pulse sprite and 4 shards at the hit point.

**Sprite is better when** the dome lasts under 3 seconds.
