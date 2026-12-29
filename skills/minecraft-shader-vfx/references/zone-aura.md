# Power aura (`aura_flame`)

Reads as: something burns behind the fighter and leans with them. It is a silhouette, not a light.
Preview: `preview/zones.png`.

**Layers**

| Layer | On what | Size |
|---|---|---|
| back flames | 4 upright cards behind the body, seen from the camera | 47, 34, 27 and 21 texels high |
| front licks | 2 low cards in front, outline only | 14 and 10 texels |
| ember motes | 6x6 or 8x8 particles, full bright | 1 every 5 ticks, random shoulder or foot |
| ground dust | `BlockParticleOption` of the block below | 6 at the start, none later |

**Mesh**: `ZoneMeshes.aura(out, seed, bodyYaw, strength, toCameraYaw)`. The cards stand on the side away from the
camera, so the body is never covered. Compute `toCameraYaw` from the wearer to the camera and **round it to steps
of 15 degrees**, or the flames slide around the body when somebody walks past.

**Bytes**: `r` = strength 0..15, `g` = seed, `b` = half width in texels, `a` = height in texels. Cards under 18 texels are
drawn as an outline.

**Ramp**: ember `5A2038 B03A35 EE8A3C FFE29A`. Others: storm `1E2F5C 3563A8 6FB6DA F0F7D8`, venom
`24382C 3F7040 93B84A F3F0A0`, void `1B1430 4A2C74 9A58B0 F2C9E0`, bone `39313D 75676F C4B49C F8EED2`.
Pick one per character. The brightest step stays warm or slightly yellow, never pure white.

**Timing**

| Tick | What |
|---|---|
| 0 to 5 | strength 0 to 1 in 15 steps, tall cards first. One heavy sound on tick 0, not a rising one |
| 6 on | flames climb 2 or 3 texels every 2nd tick |
| hit taken or skill used | strength drops to 0.6 for 4 ticks, then returns |
| end, 8 ticks | strength falls to 0. The low part stays longest |

**Loop**: the climb is endless noise, so no frame returns. Cards climb at different speeds. The lean of each card
changes by a little every 9 ticks.

**What breaks the symmetry**: card sizes 15, 9, 8 and 6 texels wide on uneven angles, a lean per card, a hot band on the
**left** side of each tongue only, long dark licks inside.

**First person**: pass `NaN` for `toCameraYaw`. Flames of at most 17 texels stand about 1.1 blocks ahead of your feet, so they are in view
only when you look down. Do not add a screen tint. If the player must know that the mode is on, use a HUD icon.

**Several stages of a transformation**: keep the shader and change strength 0.5, 0.75, 1.0 and the ramp once. A
second and third aura on top of the first only makes a blob.

**Fallback**: `textures/vfx/fallback/aura_flame.png`, 6 frames across (3 ticks each, `ZoneSheets.auraColumn(age)` plays them
0 2 1 4 3 5 so that no climb is obvious) and 6 cards down, cells 32x48, mesh seed 0. Strength is not in the sheet: start and
end by drawing it only while strength is above 0.5, with 6 puffs on that tick.

**Sprite is better when** it is a potion-like buff: use "Buff aura" in `minecraft-ability-vfx`.

```java
float toCam = Math.round(yawFromTo(feet, camera) / 15f) * 15f;
float dir = mine ? Float.NaN : toCam;
if (ZoneFx.usable("aura_flame")) {
    ZoneFx.draw("aura_flame", ZoneFx.standing("aura_flame"), stack, buffers, camera, feet, 0f, ramp,
            out -> ZoneMeshes.aura(out, seed, player.yBodyRot, strength, dir));
} else if (strength > 0.5f) {
    ZoneFx.drawSheet(ZoneFx.sheet("aura_flame"), stack, buffers, camera, feet, 0f,
            out -> ZoneMeshes.aura(ZoneSheets.cells(out, "aura_flame", ZoneSheets.auraColumn(age)), 0,
                    player.yBodyRot, 1f, dir));
}
// yawFromTo(a, b) = degrees(atan2(-(b.x - a.x), b.z - a.z)), Minecraft's yaw
```
