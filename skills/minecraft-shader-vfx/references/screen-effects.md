# Shader effects

All sizes are in big pixels (`PixelSize`, see `references/screen.md`) unless a line says texels. All times are ticks.
`Seed` is one whole number per cast, sent by the server, so everyone sees the same breaks.
Screen effects need `SceneSampler`; world effects also `SceneDepthSampler` and `ViewProj`.
Start calls are in `java/client/ScreenShaders.java`. Pictures: `preview/screens.png`.

## Pixelated shockwave: `screen_shockwave`

For one big hit per fight phase: a finisher, a boss landing. Quad: full screen, after the hand.

| Uniform | Value | |
|---|---|---|
| `Center` | projected hit point | update every frame |
| `Radius` | 0, 34, 60, 82, 100, 114, 124 | one value per tick, fast then slow |
| `Push` | 6, from tick 4 on 3 | times the distortion slider, rounded |
| `Width` | 20, from tick 4 on 12 | |
| `Chunk` | 3 | the scene moves in 3 x 3 tiles |

- **Reads as:** a dent that runs through the picture and leaves nothing behind.
- **Palette:** none. The scene in three values: 1.35 at the front row, 1.12, then 0.82.
- **Asymmetry:** 13 uneven wedges, own radius (75 to 120 percent) and width each, one in five missing,
  tile-sized chips in the edge. Mirror overlap in the preview is at most 0.38 of 1.
- **Do not:** add a second ring, loop it, or start it on tick 0. Let the hit frame show first.
- **Without shader:** `shockwave_ring` sprite from `minecraft-ability-vfx`, flat on the ground.

## Shockwave in the world: `world_ripple`

Same idea on a quad, so it is hidden by walls and shrinks with distance. Prefer it to the screen version
when other players see it. Quad: 8 x 8 blocks, `Texels` 128 x 128, facing the camera or flat on the ground.

| Uniform | Value |
|---|---|
| `Radius` | 14, 34, 48, 58, 64 texels |
| `Width`, `Push` | 15 and 7 texels, halve the push from the fourth tick on |

- **Asymmetry:** 11 uneven wedges, as above. The largest radius is the quad's half size, so nothing is cut off.
- **Weak on plain ground.** Moving grass over grass shows little. Add 6 to 10 block particles.
- **Without shader / with a shader pack:** ring sprite on the same quad.

## Rift: `world_rift`

A tear for portals, a cut in space, a summon. Quad: 2 x 3 blocks, upright, `Texels` 32 x 48. Turn it once
when it opens; a rift that follows the camera looks like a sticker.

| Uniform | Value |
|---|---|
| `Open` | age for the first 8 ticks, then 8, last 8 ticks back down |
| `Frame` | +1 every 3 ticks, the inside creeps upward by whole texels |
| `Ramp0..3` | `#0D0817 #211233 #6B387A #DBA8D6` |

- **Reads as:** a jagged dark cut, one lit rim, the background pulled in at the edge.
- **Asymmetry:** bent centre line in 5-row pieces, widest point below the middle, left and right width drawn
  separately, strong rim on the left, weak and broken rim on the right.
- **Distance:** the inside has no fog. Beyond about 48 blocks skip it or mix in the fog colour in two steps.
- **Without shader:** a 32 x 48 sheet with 4 opening frames and 2 idle frames. For a rift that never bends
  the view, that is the better choice anyway.

## Palette shift for a domain or dark world: `screen_palette`

| Uniform | Value |
|---|---|
| `Center` | the caster, projected |
| `Progress` | 0.2, 0.4, 0.6, 0.8, 1.0, two ticks each. Backwards to end |
| `Ramp0..4` | `#0E0B1A #291A3D #54305C #945C70 #DBB39E` (dark plum to dull peach) |
| `Gain` | 1 by day, 2 to 3 at night and in caves, else only the two darkest colours are left |
| `Keep` | one colour that survives, for example blood `#C72921` with a = 1 |
| `Dither` | 0. Use 0.25 if large flat areas look too hard |

- **Reads as:** another place, not a tinted screen. Brightness picks the colour, so shapes stay readable.
- **Asymmetry:** the front spreads in 16-pixel blocks with random delay, with a few lit blocks at the edge.
- **Ramp rule:** hue moves along the ramp (cold dark, warm light), saturation is highest in the middle.
  One hue in five brightnesses looks like a colour filter.
- **`Keep` compares hue only.** It also keeps dirt, bricks and wood when the key is a red-orange. Test it in
  the biome where it is used, or leave it off.
- **Gameplay:** enemies, telegraphs and health must stay visible. Give telegraphs Ramp4 brightness.
- **Domains are places.** Combine with sky and fog colour from the zone (`references/zone.md`) and end it when the
  player leaves the zone.
- **Without shader:** change fog and sky colour and draw a dark edge overlay. Works with every pack.

## Uneven vignette and frost: `screen_edge`

| Uniform | Vignette (`Mode` 0) | Frost (`Mode` 1) | Hit from the left (`Mode` 0) |
|---|---|---|---|
| `Sides` left, right, bottom, top | 26, 22, 20, 14 | 14, 11, 13, 8 times step 1 to 3 | 44, 0, 0, 0 |
| `Edge0..2` outer to inner | multipliers `0.80 0.76 0.80`, `0.58 0.52 0.60`, `0.36 0.31 0.42` | `#A8D4E6 #CCEBF2 #EBF7FA` | `0.95 0.72 0.66`, `0.86 0.45 0.40`, `0.66 0.24 0.24` |
| Timing | hold as long as the state lasts, change `Sides` every 5 ticks | +1 step every 20 ticks of freezing | 44, 44, 30, 16, off |

- **Reads as:** three flat bands with a torn edge, or ice shards of different length.
- **Asymmetry:** four depths, uneven shard width, off-centre tips, thick and thin stretches, one side of each
  shard darker.
- **Direction:** for a hit, turn the vector to the attacker into left, right, bottom (behind) and give only
  that side a depth.
- **Without shader:** for frost the drawn overlay is at least as good (`references/screen-overlays.md`). The shader is worth it
  when the amount changes freely or when the scene has to be darkened, not covered.

## Hit flash

No shader. Use `screen_edge` for a direction, or the hit marker overlay in `references/screen-overlays.md`. A full white or red
screen is the most typical AI choice here and also the one with the highest flash risk.

## Impact frame: `screen_impact`

| Uniform | Value |
|---|---|
| `Ink`, `Mid`, `Paper` | `#17141F #705C61 #CCBFA8` |
| `Low`, `High` | 0.28 and 0.55 by day, 0.10 and 0.30 at night |
| `Paper` at night | `#7A706B`, or the frame becomes a real flash |
| `Clear` | 40: no wedges near the hit |
| Life | 2 ticks, once, then cut back to the normal picture |

**An accent for a good hit, not for the heaviest one.** In the game it was too weak for that: `references/screen-heavy-hit.md`.

- **Reads as:** a drawn panel: three tones, ink lines at strong edges, some wedges pointing at the hit.
- **Asymmetry:** 67 uneven wedges, about a quarter of them drawn, own start distance, some ink, some paper.
- **Lines:** ink where the brightness jumps by more than 0.16. Lower than that and every texel edge of the grass gets a line.
- **Timing:** hit on tick 0, impact frame on ticks 1 and 2 (it stands for 2 ticks and up to one more, never less), then `screen_shockwave` or nothing. Together
  with hit-stop (`minecraft-game-feel`) it replaces a flash.
- **Limits:** once per second at most, only for the caster and the target, off with "Hide Lightning Flashes".
- **Without shader:** skip it and hold the hero sprite of the hit 2 ticks longer.

## Low-resolution pass: `screen_lowres`, or chain `low_res`

| Uniform | Value |
|---|---|
| `PixelSize` | default grid; for a "memory" or "glitch" moment 2x, never more than 3x |
| `Levels` | 8 steps per channel, 6 for a harsher look |
| `Dither` | 0, or 0.25 |

- **Use:** a short state: stunned, inside a memory, a broken machine. Step in with 1x, 2x over 4 ticks.
- **Do not** leave it on for normal play. Small text on signs, distant mobs and thin blocks disappear.
- **Asymmetry** does not apply; the grid is the point.
- Nametags and signs are part of the scene and get unreadable. The HUD does not.
