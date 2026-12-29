# Lightning and chain bolt

**Reads as** a jagged stroke that jumps from body to body. Preview: `preview/scene_chain.gif`.

| Layer | Quad | What |
|---|---|---|
| Hop | one ribbon per hop, 28 texels wide, from body centre to body centre | `bolt` |
| Contact | 24x24 star on each target | `impact_burst`, no dark tick except on the last target |
| Rest | 1-2 falling spark sprites per target | sprite particle |

The path is worked out inside the quad, not from tilted segments, so the pixels stay square at any angle
and the corners have no gaps. The ribbon only has to be wide enough for the kinks.

**Uniforms**: `NodeTexels` 8 (6 for nervous sparks, 12 for a sky strike), `RedrawTicks` 2.
**Ramp**: `storm`, `gold`, `venom`.

| Tick | Server | Client |
|---|---|---|
| 0 | picks all targets, damages the first, sends caster id, target ids and one seed | hop 1 appears complete |
| 1 | | star on target 1 |
| 2 | damages target 2 | hop 1 is redrawn thinner; hop 2 appears |
| 4 | damages target 3 | hop 1 breaks into slivers; hop 3 appears |
| 6 | | hop 1 gone |

Lightning never grows along its path: it is there, or it is not. The travel comes from the hops being
two ticks apart. Read both ends from the entities every frame while they live, so a hop sticks to moving
targets. If a target dies, keep its last position.

**Breaks the symmetry**: kinks come in pairs, a long stroke and a short one that cuts back; the whole path
wanders off the straight line; pressure changes along it; one kink in three throws a forked twig.
**Sound**: `TRIDENT_THUNDER` at volume 0.25, pitch 1.6 on the first hop only (a Holder in 1.21, `.value()`),
then `FIRECHARGE_USE` at volume 0.2, pitch 2.0 per hop.
**Flash limit**: two redraws in six ticks are fine on a thin line. Do not light up the screen or the sky per hop.
**Fallback**: `textures/vfx/fallback/bolt_<row>.png`, three different bolts 6 blocks long. Longer hops repeat it (both ends sit on the middle line, so it joins), shorter ones crop it.
**Sprite is better** for a fixed strike from the sky or a small spark on a block: draw 3 bolts, show each 2 ticks.
