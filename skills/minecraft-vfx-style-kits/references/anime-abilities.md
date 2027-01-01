# Anime-style abilities in pixel sprites

Anime fights read through **shape and timing**: a held wind-up, one-frame impact,
bold speed lines, a long silent aftermath. All of that is frame work, which is what
Minecraft does well. What breaks it is the AI version: a cloud of colored dust, a
bloom shader, a perfect particle circle for every "domain".

Draw generic shapes. Don't copy a show's character art, logos or signature symbols;
evoke the move (a cross cut, a shadow army) in your own sprites.

A beam, dash, charged blow or domain as a finished ability with damage and sound: `minecraft-ability-kits`.
The recipes below are the sprite versions.

Pick colors from an element kit (`element-kits.md`): Solo Leveling-style shadows use
the void ramp, cursed energy usually reads as void or a sick blue/black, flame
techniques use fire.

---

## Timing language

| Beat | Ticks | How |
|---|---|---|
| Wind-up hold | 4-10 | one pose frame / one sprite held, a single sound, nothing else moves |
| Release | 1 | the smear frame: one stretched, thin sprite |
| Impact frame | 1-3 | biggest sprite + hit-stop (see `../minecraft-ability-vfx/references/motion-and-timing.md`) |
| Break-up | 4-8 | sprite breaks into dashes/flecks by frames |
| Silence | 10-30 | aftermath only: drifting flecks, the decal, quiet |

Use holds like `{6, 1, 2, 1, 2, 3}`: long hold, snap, short break-up. Fast
everything with no hold is the AI version.

---

## Slashes

Sprite: `anime_cross_slash.grid` (16x16, 5 frames) for an X cut; single arcs like
`../minecraft-ability-vfx/examples/particles/slash_arc.grid`.

- **One particle per cut**, at the hit point, oriented to the swing. Orientation:
  a particle type with options carrying `yaw` and `roll` (see
  `loader-particles.md`, "Particles with options"), rendered as a camera-facing quad
  rolled to the swing angle, or as a fixed quad in world space for a "cut in the
  air" that stays where it was made.
- Draw the cut with **one warm-white edge** and a cool body. Unequal lengths. A
  perfect symmetric X looks like a UI icon.
- **Multi-slash flurry** (many cuts): 3-5 slash particles over 6-10 ticks at random
  rolls and small random offsets, not 20 at once. Each a few ticks apart reads as
  speed; all at once reads as a blob.
- **Flying slash** (a wave that travels): an entity with a 32x16 or 16x16 sprite, 2-3
  frame flicker, flat to its velocity; trail: 1 `anime_dash_lines` every 2 ticks;
  on hit, swap to the cross-slash particle.
- **Delayed cuts** ("the cut appears after"): spawn thin frame-1 slashes on the
  target, hold 6-10 ticks in silence, then all advance to the wide frame together
  with one sound and the damage. Send damage and visuals from the same server tick
  so they line up.
- Sound: `PLAYER_ATTACK_SWEEP` 1.3-1.6 per cut, a quiet `TRIDENT_THROW` 1.8 for the
  air cut, `ANVIL_LAND` vol 0.2 pitch 2.0 for the steel ring on the delayed hit.

## Dashes, blinks and afterimages

Sprite: `anime_dash_lines.grid` (16x8, 4 frames).

- **Dash**: 2-3 `dash_lines` along the path (at start, middle, end), each a flat
  camera-facing quad rolled to the dash direction, lifetime 6-8 ticks. Plus 2-3
  dust puffs at the take-off feet (vanilla `POOF` is fine, or your kit's puff).
- **Never** a continuous ribbon of particles every 0.2 blocks along the path.
- **Afterimage**: if you want one, 1-2 copies of the player model at past positions,
  rendered with `RenderType.entityTranslucent` at **fixed alpha steps** (e.g. 0.5
  then 0.25, each held 2 ticks), tinted with the element's dark color. More than 3
  copies, or smoothly fading alpha, is the AI look. Many good mods use no
  afterimage at all and just the speed lines.
- **Blink/teleport**: a sprite at the start (e.g. `void_tear` or `rift`), one at the
  end, nothing between. The gap is the effect.
- Sound: `PHANTOM_FLAP` 1.4, `BREEZE_WIND_CHARGE_BURST` (1.21+, a Holder: `.value()`) 1.2, `ENDER_PEARL_THROW` 1.6.

## Domains, zones and barriers

Sprite: `anime_domain_edge.grid` (16x16, 4 frames, tiling, loops).

The AI version: 360 particles in a perfect circle at three heights, plus a dome
of `END_ROD`. Don't.

- **Edge on the ground**: lay `domain_edge` tiles along the zone boundary, **one tile
  per block**, as flat ground quads 0.01 above the block top. A square zone is four
  lines of tiles (corners: two overlapping tiles). A "round" zone is the
  **block-grid ring**: the blocks whose centers are at distance r ± 0.5, which is a
  stepped circle like everything in Minecraft. All tiles share the same frame so
  the shimmer runs along the line as one current.
- Render the edge from **client-side state** (the server syncs zone center, radius,
  owner, start tick), not as server-spawned particles. Particles get culled by the
  particle setting and distance; a gameplay boundary must always show.
- **Wall**: a vertical textured quad per boundary block, 2-4 blocks tall, 16x32
  texture, 2-4 frame loop, `entityTranslucent` with an alpha of 2-3 levels drawn in
  the texture. Or real blocks (a barrier made of a custom translucent block placed
  and removed) which also blocks movement for free.
- **Inside**: change the world, not the screen: a ground decal tile set for the
  interior (cracked floor, glyph floor) or real block swaps that revert, plus a
  full-screen overlay PNG with dark edges for players inside (2 frames, alpha
  from config, scaled by `screenEffectScale`). Optional sky darkening via fog color
  events (Forge/NeoForge `ViewportEvent.ComputeFogColor`), stepped, not lerped.
- **Expansion**: the boundary grows in **steps of 1 block per 1-2 ticks** (ring r=1,
  r=2, ...), each step one sound tick. Smooth radius scaling looks like a shader.
- Sound: `BEACON_ACTIVATE` 0.5 at open, `WARDEN_SONIC_CHARGE` vol 0.3 for the
  expansion, `BEACON_DEACTIVATE` 0.6 at close.

## Shadow summons ("arise")

Sprite: `anime_shadow_rise.grid` (16x16, 6 frames).

- Spawn the rise sprite as a **vertical quad that turns only around Y** (like a
  sign facing the viewer horizontally) at the summon point; frame 1 (the puddle)
  can also be a ground decal under it.
- At the frame where the figure stands, spawn the real mob entity in the same spot
  and let the sprite play its last frame (puddle remnant). The swap hides in the
  frame change. Use the mob's own model from then on.
- The summoned mob's glowing eyes are an **emissive layer** (`RenderType.eyes`), not
  a full-bright body.
- For a group summon: rises staggered by 2-4 ticks per soldier, at random points in
  a rough cluster in front of the caster, not in a perfect line or circle.
- On the extraction / corpse: 3-5 dark `void_wisp` rise from the corpse over 10
  ticks (gravity -0.01), then the rise sprite. No black particle tornado.
- Sound: `SCULK_SHRIEKER_SHRIEK` vol 0.2 pitch 1.6 (call), `WARDEN_EMERGE`
  vol 0.3 pitch 1.4 (rise), `SOUL_ESCAPE` 0.6.

## Auras and power-ups (energy, cursed energy, mana)

- A sustained aura is **1-2 particles per tick** at random points on the body
  hitbox, rising (gravity -0.01 to -0.03), lifetime 8-14, using the kit's lick or
  wisp sprite. That's it. The silhouette reads because the flames come off it,
  not because it is wrapped in a shell.
- **Power-up moment**: 1 hero burst at the feet, 6-10 licks/wisps fast upward, a
  ground decal crack, one sound, maybe a 4-tick screen shake for the user only.
  Then back to the 1-2 per tick aura.
- Never: a cylinder or sphere of dust around the player, a glowing outline shader,
  hair recolor via shader.
- Sound: `FIRECHARGE_USE` 0.6 (whoosh), `BEACON_POWER_SELECT` 0.8, `RESPAWN_ANCHOR_CHARGE` 0.9.

## Charge-ups and beams

- **Charge**: 3-6 motes spawn at random points 1-1.5 blocks away and move **toward**
  the hand (velocity toward it, friction 0.8). Every 4-5 ticks, a new small batch.
  At the hand, one 8x8 core sprite with a 2-3 frame loop that steps to a bigger
  drawn frame each charge level (draw the levels, don't scale the quad smoothly).
  Sound: a short sound per level with rising pitch (0.8, 1.0, 1.2, 1.4).
- **Beam**: a textured quad (or two crossed quads, like the beacon beam) from the
  hand to the hit point, texture 16x64 scrolling **1 texel per tick**, plus a start
  cap sprite at the hand and an end cap/impact sprite at the hit. 2-4 frames of
  width pulse drawn into the texture. Not a line of particles, not a shader.
- **Big release / finisher**: optionally a 1-tick **impact frame**: a full-screen
  PNG overlay of 2 flat colors for 1-2 ticks (the classic inverted impact frame),
  only for the user's own finisher, off by default or behind a config option, and
  scaled by `screenEffectScale`. Warn about flashing in the config comment.

## Black-flash / critical impacts

- Hit-stop 2-3 ticks (see motion-and-timing), 1 hero 16x16 burst drawn with
  **dark** jagged spikes and 2-4 bright accent pixels (dark-on-bright reads as
  stronger than bright-on-bright), 4-6 small `arc_spark` style flecks.
- One distinct sound: two vanilla sounds layered at once (e.g. `GENERIC_EXPLODE`
  vol 0.3 pitch 1.8 + `PLAYER_ATTACK_CRIT` 0.6).
