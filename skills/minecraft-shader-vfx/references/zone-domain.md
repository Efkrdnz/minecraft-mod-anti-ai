# Domain: a large closed space

Reads as: the ground turns first, then the sky falls shut, and you are somewhere else.
Preview: `preview/zones.png` and the lower right picture of `preview/zone_effects.gif`.

The design in the files is an original one: a torn, dripping sun beside the caster's view, broken posts
crowded under it, dark uneven slabs. Give each domain in a mod its **own idea in one sentence** before touching
colours, for example "a flooded court with one hanging bell". Do not rebuild a known domain from a series, its
name, its gate or its hand sign.

## Layers

| Layer | Who sees it | On what |
|---|---|---|
| floor (`domain_floor`) | everyone during the spread, then only inside | `ZoneMeshes.ground`, half size = radius, lift 0.03 |
| shell outside (`domain_shell`) | cameras outside | `ZoneMeshes.shell(radius, patches 10, dent 0.03, sink 0.5)` |
| sky inside (`domain_sky`) | cameras inside | the same mesh |
| 6 to 10 props | inside | block displays or your own models: posts, steps, one big thing. They sell the place more than the sky |
| 1 mote every 4 ticks | inside | particle, slow, all drifting one way |

Inside or outside is a question about the **camera**, not the player: `camera.distanceTo(centre) < radius * 0.97`. Draw
one of the two, never both.

## Bytes

- shell and sky: `r` = closed so far 0..255, `g` = seed, `b` = height (per corner), `a` = break step 0..15 per patch
- floor: `r` = spread 0..255, `g` = seed, `b` = radius in 1/8 blocks (so at most 31), `a` = break step 0..15
- `domain_sky` also has the uniform `Radius`. Set it before the batch ends:
  `VfxShaders.get("domain_sky").safeGetUniform("Radius").set(radius);`

Turn the mesh by the caster's yaw at cast time. Its +z side is where the caster looked, and the sun stands 13 to 27 degrees
beside that line.

**Ramp, one per layer, same family**: shell `15121C 2A2233 6B5160 E2C9A8`, sky `191522 3B2A40 B0544A F0C58C`,
floor `1A1720 2F2634 7D4B4A EEC08A`. The two dark steps must be close to each other. The place is calm because
of that, and mobs stand out.

A pale domain works too: sky `CFC6B4 B9AE9C 7A3B3A 2A2028`. The shaders do not care that the ramp then runs from light to dark.

## Timing

| Tick | What |
|---|---|
| -10 to 0 | the caster holds a pose. World sounds drop to 30 percent |
| 0 to 20 | floor spreads, further in some directions, bright thin front |
| 8 to 32 | the shell closes from the ground up in clumps. Inside, the sky appears in the same order |
| 32 | one low hit of sound. Nothing flashes |
| 32 to end | idle |
| break 0 to 6 | cracks on patches near the top |
| break 6 to 25 | patches drop out in random order, top first: `ZoneMeshes.collapse(seed, age)` with `perPatch` = true |
| break 6 to 21 | the floor breaks up in clumps, step 0 to 15 |

No white-out. It hides a cut in other games. Here the closing itself is the transition.

## Loop

Shreds of cloud move one texel every 6 ticks. Stars dim on 23 tick beats. One slab joint at a time catches light on
19 tick beats. The sun does not move, pulse or turn.

## What breaks the symmetry

One sun with two bites and drips on one side. Posts of very unequal height that thin out away from it. Slabs in rows of
unequal depth with their own cuts. A dented shell. Closing and breaking run in clumps.

There is one hidden seam where `u` starts over, at 135 degrees to the right behind the caster. Clouds stay
away from it by themselves. Do not put a feature there.

## From inside

- Radius 10 to 14. Below 8 the shell is felt as a wall, above 16 the texels in the distance are too small.
- Do not cover hills with floor quads. If the ground varies by more than 3 blocks, use a flat place, or
  move the fight to a prepared room in another dimension and use the sky there.
- Night and day still light the real blocks and mobs inside. Give the players inside a client-side fixed light, or accept it. `references/screen.md`
  and 09 own that.
- Vanilla clouds, sun and rain are hidden by the opaque shell. Weather **sound** is not: mute it.
- Other effects inside need lighter colours than the sky: use the third and fourth step.

## Fallback

Three baked pictures for radius 12 and seed 23, all from the shaders: `domain_sky_side_r12.png` (once around),
`domain_sky_top_r12.png` (the lid) and `domain_floor_r12.png`. The same two for `domain_shell`. Bake again for another radius.

```java
// from tick 8 on. ground: a GroundScan of radius 13
boolean closing = age < 32;
ZoneMeshes.ShellEvent gone = closing ? ZoneMeshes.collapse(23, (32 - age) * 2 / 3) : ZoneMeshes.collapse(23, breakAge);
int limit = closing ? 0 : 9;          // closing: patches with a step above 0 are not there yet
for (boolean lid : new boolean[] { false, true }) {
    ZoneFx.drawSheet(ZoneFx.sheet(lid ? "domain_sky_top_r12" : "domain_sky_side_r12"), stack, buffers, camera, centre, castYaw,
            out -> ZoneMeshes.shell(ZoneSheets.shell(out, 12f, lid, limit), 23, 12f, 10, 0.03f, 0.5f, 255, gone, true));
}
ZoneFx.drawSheet(ZoneFx.sheet("domain_floor_r12"), stack, buffers, camera, centre, 0f,
        out -> ZoneMeshes.ground(ZoneSheets.cells(out, "domain_floor_r12", 0), 12f, 0, 0, 0.03f, 255, 23, 96, 0,
                ZoneSheets.spreading(ground, 12f, spread, 23)));
```

`breakAge` is -1 or lower while nothing breaks. The floor sheet needs the origin on a block centre or corner, as above
(0, 0). The place then closes in square patches and not in clumps. It is rougher and still reads the same: see
`preview/zones_fallback.png`.

## Sprite is better when

The "domain" is only a buff area without its own sky. That is a zone: `references/zone-ground-marks.md`, part B.
