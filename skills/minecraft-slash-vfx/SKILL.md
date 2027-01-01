---
name: minecraft-slash-vfx
description: "Layered sword slash for Minecraft mods: sweep, erosion, hot edge, wind, sparks, impact line. Use for slashes, crits and claws."
---

# Layered sword slash

One ring, a few small textures and seven cheap layers make a cut that looks drawn: a brush stroke slides along an arc, tears
into scratches, and leaves air, sparks and one sharp line behind. The idea comes from real-time VFX with bloom and smooth
gradients. Here it is rebuilt for Minecraft: 16 texels per block, whole ticks, a 5-colour ramp, no glow.

Look first: `preview/slash.gif` (outside and first person, at game speed and then slowed down) and `preview/layers.png` (what each layer adds).

Targets: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 (Mojang names).

## 1. Is this the right slash?

| Wanted | Use |
|---|---|
| the main swing of a weapon, a combo, a crit, a claw | this skill |
| a small arc in front of the hand, one quad, many on screen | `slash_arc` in `minecraft-shader-vfx` |
| a cut that hangs in the air, then opens | `cut_line` in `minecraft-shader-vfx` |
| a ribbon that follows an animated blade exactly | `QuadShapes.bladeTrail` in `minecraft-client-vfx` |

## 2. The layers

| # | Layer | What it does | Where |
|---|---|---|---|
| 1 | Ring | an arc of 14 quads in the swing plane. The shader unrolls it to a square picture | `SlashShape.ring`, `slash_ring.glsl` |
| 2 | Sweep | the drawn stroke slides from behind the start to the end in 6 ticks | `HEAD` table, map 0 |
| 3 | Erosion | texels die in the order of a noise map: a few scratches at once, the rest in ticks 5 to 11 | `ERODE` table, map 2 |
| 4 | Hot edge | a second picture on the leading edge, in the brightest ramp colour | map 1, uniform `Hot` |
| 5 | Air | the same ring, 10 texels bigger, cut into thin grey streaks, on its own erosion table | `slash_wind.fsh`, map 3 |
| 6 | Sparks | start on the ring just before the edge arrives, leave along the tangent, slow down | `SlashShape.sparks`, drawn sheet |
| 7 | Impact line | one flat strip on the target, along the way the blade went, 5 ticks, only on a hit | `SlashEffect.Impact`, drawn sheet |

Why each one is there, tick tables, and what replaces bloom: `references/technique.md`.

## 3. Rules that keep it good

1. **Slide the picture, do not reveal it.** The wide head comes in first and the thin tail follows. A wipe looks like a progress bar.
2. **Snap, then unroll.** UVs are texels in the plane, not 0 to 1 along the arc. The other way round the pixels bend into wedges.
3. **Noise long along the swing**, 5 to 13 texels by 1 or 2, so holes read as scratches. Round noise reads as mould.
4. **The noise stays on the ring while the stroke moves over it.** If both move, nothing seems to move.
5. **Fast in, slow out.** 5 ticks in, 7 ticks coming apart. At even speed it looks like a wheel turning.
6. **The hot colour only on the edge** after tick 2. One dark texel row stays on the inside, for contrast on snow and sand.
7. **Two cuts are never mirror images.** Other size, other tilt, 1 or 2 ticks apart.
8. **Ring round the body, below the eyes.** In first person it then crosses the lower half of the screen and leaves the crosshair free.
9. **Damage on the tick the edge arrives**, not when the swing begins. `SlashTimeline.tickAt` gives the tick to both sides.
10. **The impact line means a hit.** Never play it on a miss.

## 4. Put it into a mod

This skill builds on `minecraft-client-vfx` (effect manager, packets) and `minecraft-shader-vfx` (`VfxShaders`, `attack_quad.vsh`,
`attack_frag.glsl` and the two includes that one imports). Bring those in first if the mod does not have them.

1. Copy `assets/examplemod/` (and from `minecraft-shader-vfx` `attack_quad.vsh`, `attack_frag.glsl`, `pixel_look.glsl`, `drawn_shape.glsl`) into `assets/<modid>/` and replace `examplemod` in the `.json` and `#moj_import` lines. Leave out `*.preview.json`.
2. Copy `java/common`, `java/both-sides`, `java/client` and the one `java/mc-*` folder of your version into the effect package.
3. Add the lines of `references/hookup.md` to `VfxShaders`, `VfxKind`, `VfxEffects` and the server events of your loader.
4. Start a swing on the server, when the wind-up is over:

```java
SlashAttack.swing(player, SlashLook.LEVEL, 7.0f);      // picture, timing, hit test, impact line
```

Only the picture, with your own hit test: `ServerVfx.attach(player, VfxKind.SLASH_LEVEL)`.

Left click as the attack, on each loader: `references/hookup.md`. Aiming, first person, combos, packets and latency: `references/aim-and-server.md`.

## 5. Make it fit the weapon

Do not ship the default cut for every sword. Change it in this order, `references/tuning.md` has the numbers:

1. **A line in `SlashLook`**: radius, width, angle, tilt, delay, life, colours. A dagger is small and over in 8 ticks, a greatsword wide and slow.
2. **A ramp row** in `slash_ramps.png`. Crits change only the colours: the air and the impact line stay pale.
3. **The stroke map**, redrawn by hand. A new outline makes a new weapon: petals, teeth, ink, chain links.

Ready looks: `LEVEL`, `BACKHAND`, `RISING` (use them in turn for a combo), `CRIT`, `CLAW` (two that cross), `RAKE` (three marks of one paw).
Ready ramps: iron, gold, claw, frost, void, venom, wind, soot.

The compile and style checks are `shader_check.py` and `style_lint.py` of `minecraft-shader-vfx`. Run them on the mod's own assets folder, where
the shared files are in place: `python ../minecraft-shader-vfx/scripts/shader_check.py <mod>/src/main/resources/assets`.

After every change to a look, a map, a ramp or a shader, bake the sheets for shader packs again and look at the result:

```
python scripts/slash_scene.py bake
python scripts/slash_scene.py shots out/
python scripts/slash_scene.py fallback out/
```

They need java, javac and `pip install moderngl numpy pillow`. Ask before you install anything on the user's computer.

## 6. With a shader pack on

Iris and Oculus do not run a mod's own core shader. `VfxManager` asks every frame, and the same arc is then drawn with a baked
12-frame sheet on a vanilla render type. Sparks and impact line are drawn sheets at all times. A missing sheet shows as magenta.

## 7. What goes wrong

| You see | Cause |
|---|---|
| wedge-shaped pixels, big outside and small inside | UVs along the arc instead of planar texels |
| the stroke is cut off at the end of the swing | `SlashLook` and `VfxKind` disagree about the life |
| a full circle | span over 280, or a combo that draws two cuts at once |
| grey planks across the screen in first person | air inside the inner radius. Keep `airInner` above `inner` |
| flicker between stroke and air | both in one plane. The air sits 0.02 blocks behind |
| all casts look the same | the seed of the packet is not passed on |
| a line across a target that was not hit | the line was started on the client. It is the server's word |

## Tested so far

**Ran in the real game on 2026-12-29:** a test mod made of this skill and its two sisters was built and started on NeoForge 21.1.269 (1.21.1) and
Forge 47.4.0 (1.20.1). Real sword swings on dummies were filmed from outside and in first person: the layers, the hit order and the impact
lines came out as in the preview, which itself is drawn off screen.

**Not tried:** Fabric, a shader pack (Iris, Oculus), a real graphics card (it ran on a software renderer), two players or a dedicated
server, night, uneven ground, frame time. Say that to the user and give them the
check list at the end of `references/hookup.md`.

## See also

- `minecraft-effect-editor`: players draw the slash of their own sword in the game. On one weapon take that or this skill, not both, or it cuts twice.
- `minecraft-impact-frame`: impact frame, hit-stop and sound for the crit or the last swing of a combo.
- `minecraft-game-feel`: wind-up, hit-stop, shake and input buffering for the same swing.
- `minecraft-sound-design`: the swing on tick 0, the hit on the tick of the impact line.
- `minecraft-vfx-style-kits`: shapes and colours per element and anime style.
- `minecraft-pixel-art`: drawing the stroke map and a ramp.
