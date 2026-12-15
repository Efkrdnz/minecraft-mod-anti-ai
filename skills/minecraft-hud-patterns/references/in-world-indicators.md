# In-world indicators: markers above entities and blocks

Anything *about* a thing in the world should be drawn at that thing, not in the
HUD with an arrow pointing at it. Vanilla does this with name tags, the "item
frame" name on hover, and the glowing outline (spectral arrow).

---

## Kinds

| Kind | Example | Pattern |
|---|---|---|
| Marker | a marked target, a quest giver, a boss weak point | small billboard sprite above the head, 2-frame bob |
| Small gauge | a mob's stagger meter, a machine's progress, a crop's growth | tiny bar or 3-5 pips above it, only while relevant |
| State icon | a stunned mob, a frozen mob, a charmed mob | 8x8 or 9x9 icon sprite, like a status icon |
| Floating number | damage dealt | usually *don't*; if the user asks, see the rules below |
| Outline | a tracked entity through walls | vanilla glowing outline (the Glowing effect, or client-only via a mixin on `Minecraft#shouldEntityAppearGlowing`; a team sets its color), not a custom shader |

## AI mistakes
- A health bar over every mob, always on, flat red and green fills, sized in
  blocks so it is huge up close and invisible far away.
- Text drawn with `drawInBatch` at full bright with a black background box over
  everything, through walls.
- Floating damage numbers in big fonts that scale and fly with easing, for every
  hit on every mob, in 6 colors.
- Markers that spin (`rotate` by time) or bob with `Mth.sin(time)`.
- `RenderLevelStageEvent` code that does not subtract the camera position, so the
  marker jitters or appears at the world origin.

## Hand-made
- **Billboard sprite** facing the camera, the same way name tags are drawn:
  translate to the entity's interpolated position plus its height plus ~0.5,
  rotate by the camera's orientation, scale by `-0.025` (1 texture pixel =
  1/40 block, about the size of a name tag letter). Sprite 7-16 px.
- **Bob by frames**: 2 frames offset by 1 pixel, swapped every 8-12 ticks
  (`examples/grids/target_marker.grid`). Not a sine on the Y position.
- **Who gets one**: only the entity the player is targeting, damaged recently
  (show for ~5 s after a hit), marked by an ability, or within a short range
  (8-16 blocks). Never every mob in render distance.
- **Through walls**: no, unless the ability is "see through walls". Then use
  the vanilla glowing outline, not a marker drawn with depth test off.
- **Light**: full-bright (`LightTexture.FULL_BRIGHT`) only for things that glow;
  otherwise use the packed light at the entity so it darkens at night like
  name tags do.
- **Over blocks**: for your own block, draw in the `BlockEntityRenderer` (it
  already has the pose at the block and the light). For other blocks, use the
  level-render event and subtract the camera position.
- **Hidden on F1** (`options.hideGui`), when the entity is invisible to the
  player, and when the player is the entity (first person).
- **Floating numbers** (only if asked): whole numbers, vanilla font, the
  `ChatFormatting` colors, move up by 1 pixel per tick for 10-15 ticks and vanish,
  no scaling, no fade, merge hits within 4 ticks into one number, cap to 3 on
  screen.

## Sizes that read
| Distance | 7x7 marker at scale -0.025 | Do |
|---|---|---|
| 2-4 blocks | big, about a name tag letter x2 | fine |
| 16 blocks | about 2-3 screen px | still a dot of color; OK for a marker |
| 32+ blocks | sub-pixel, shimmers | hide it, or switch to a fixed screen size (scale with distance) for important markers only |

Code for all three loaders is in `loader-code.md` section 4.
