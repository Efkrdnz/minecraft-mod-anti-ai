# Slash arc and draw-cut

Main weapon swing, combo, crit or claw: use `minecraft-slash-vfx`. It draws a ring round the body in several layers and hits on the tick
the edge arrives. `slash_arc` below is one quad: for small, quick or many slashes, and for projectiles shaped like a cut.

## Slash arc: `slash_arc`

**Reads as** one swing, gone in a third of a second. Preview: `preview/scene_slash.gif`.

| Layer | Quad | What |
|---|---|---|
| Blade | one plane, 56x36 texels (3.5 x 2.25 blocks), 1.1 blocks in front of the eye, 0.35 below it | `slash_arc` |
| Hit | billboard on the target, 24x24 | `impact_burst`, see `references/attack-impact.md` |
| Chips | 2-4 vanilla or sprite particles, only on a hit | block or element sprite |

The plane contains the look direction and is tipped 35 degrees, so the player who swings still sees the
face of the cut (`AttackGeometry.swing`). A quad facing the camera would look pasted on; a level plane
is a thin line in first person.

**Uniforms**: `Thickness` 0.42 (0.25 for a dagger, 0.6 for an axe), `Fray` 0.7 (0 clean steel, 1 torn energy).
**Ramp**: `frost`, `rose`, `steel`. Use a dull ramp for steel; colour means magic.

| Tick | Server | Client |
|---|---|---|
| -4 to -1 | wind-up starts, animation packet | arm goes back, no effect yet |
| 0 | swing goes active | the first 62 percent of the arc, nearly all hot |
| 1 | damage, knockback, hit packet | whole arc, belly at two thirds. Hit star tick 0 |
| 2-3 | | the thin tail goes first, the inside tears out in slivers |
| 4-5 | next combo input opens | the outer edge is the last thing left |

**Breaks the symmetry**: thin tail and blunt tip, the ellipse sits off centre, dark inside against hot
outside, seeded slivers. In a combo mirror every second swing and change the slant: 18, -26, 34, -9 degrees.
**Sound**: `PLAYER_ATTACK_SWEEP` at pitch 0.9 to 1.2, on tick 0; a second, duller hit sound on tick 1 only if it hit.
**Fallback**: `textures/vfx/fallback/slash_arc_<row>.png`. **Sprite is better** when the weapon has its own drawn slash,
such as petals or feathers.

**Following the blade exactly?** If the player model has a real attack animation, sample the hilt and tip each
tick and draw a blade ribbon (`minecraft-client-vfx` (its `quads.md`), `QuadShapes.bladeTrail`). It fits any motion but its texels bend
with the curve, so it looks less drawn. For a fixed set of swings the flat plane looks better.

## Draw-cut: `cut_line`

**Reads as** a sword drawn too fast to see: a line hangs in the air, then the world notices.
Preview: `preview/scene_cut.gif`. The pause is the effect, so nothing else may move during it.

| Layer | Quad | What |
|---|---|---|
| Line | plane facing the attacker, 96x14 texels (6 blocks), slanted 10 to 35 degrees | `cut_line` |
| Hits | one 24x24 star per target, one tick apart | `impact_burst`, dark tick on the last one only |

**Uniform**: `HoldTicks` 4. **Ramp**: `steel`, `void`, `gold`.

| Tick | Server | Client |
|---|---|---|
| 0 | caster is moved past the targets, targets are held still | a 2-texel line, 70 percent of the way |
| 1-4 | nothing | the full line hangs. No particles, no sound |
| 5 | damage to all targets | halves slide apart by unequal amounts |
| 6-9 | knockback | stars left to right, the line breaks into slivers |

**Breaks the symmetry**: the line bows by three texels, its back is thicker than its edge, the upper half
slides twice as fast as the lower. **Sound**: a quiet metal `PLAYER_ATTACK_SWEEP` at pitch 1.8 on tick 0,
silence, then `PLAYER_ATTACK_CRIT` on tick 5. **Fallback**: `textures/vfx/fallback/cut_line_<row>.png`.
**Sprite is better**: never by much; a line of fixed length is easy to draw in 6 frames.
