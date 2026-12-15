# Eldritch void  (id: `eldritch`)

Obsidian shards, a jaw of bone teeth biting into a void, eyes that watch from the corners: something old and wrong. Dark, but drawn, never just "black with purple glow".

## Fits
- Horror, curses, the void, deep dark and sculk content, cults.
- Bosses and dimensions that should feel hostile.
- Blood or soul resources (corruption, sanity, ichor).
- Does NOT fit: friendly or cozy mods.
- Does NOT fit: screens with lots of text; the dark face tires the eye. Keep text short.

## Palette
Obsidian is violet-black; bone leans brown in the shadow and cream in the light; magenta is the one accent (iris, ichor, tendrils).

| Ramp | Colors | Used for |
|---|---|---|
| Obsidian | `#0c0612 #241334 #36204a #54307a` | outline, dark obsidian, obsidian, facet glint |
| Void face | `#160d20 #3a1236` | face, the single vein |
| Bone | `#4a4034 #8a7c5e #c8bc94 #ece2c0` | tooth shadow, bone, bone light, sclera and tooth highlight |
| Accent | `#5a1440 #b02a7a #f05ab0` | lids, tendrils, ichor; the bright one 1-3 px only |

Text on the void face: `0xECE2C0` (bone) with shadow; warnings in `0xFF55FF`. Never pure white on pure black.

## Frame construction (panels, slots, buttons)
- Outline: 1 px `#0c0612`; obsidian shards (1-2 px) break the outer edge outward at irregular spacing, so the silhouette is jagged.
- Obsidian band 3-4 px, mostly flat with rare 2 px facet glints (no noise). Bottom and right bands darker.
- Inner edge: a bone gum line and a row of teeth pointing into the face, one long tooth (3 rows) and one short (2 rows), period 8. This jaw is the style's signature.
- Corners: an open eye in each top corner (bone sclera, magenta iris, dark pupil), a shut eye with lashes in each bottom corner.
- Face: `#160d20` with one dark-magenta vein crossing each 16x16 tile (tiles). Leave room around text.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`; 1.20.1: `blitNineSliced` with 8.
- Slots: sunken obsidian ring (dark top-left, violet bottom-right), bone tooth pixel in each corner, void face with a vein.
- Buttons: obsidian face with one facet glint; hover opens a 1 px eye-slit on the button's left; pressed reverses the bevel.
- Tooltips: this style is the one place where a dark floating panel fits; reuse the bone jaw on the top edge only.

## Gauges and HUD language
- Default: a spine (48x7): vertebrae every 6 px with knobs above and below and dark joints in the bone rails; the channel between them fills with magenta ichor (lit streaks on top, clots). Or a row of 9x9 eyes (open / left half open / shut socket).
- Low: the last eye swaps to a "twitch" frame (iris shifted 1 px) every 15-30 ticks at random, not on a sine. Drain: clots move left one frame at a time.
- Corruption-type resources fill from the right if they are bad for the player; say so in the tooltip once.
- Sits in a vanilla HUD stack; for a "sanity" meter, also darken screen corners with a drawn vignette sprite, not a shader.
- Cooldown: the eye in the slot is shut, opens over 4 sprite steps; ready when the iris shows.

## Icon language
- Asymmetric, hooked and curling shapes: tendrils, claws, eyes, teeth, shards.
- Outline `#0c0612`, flesh lit on the left edge with the bright magenta, suckers and teeth in bone. 7-9 colors.
- One focal point (an eye, a tip); avoid busy all-over detail.
- Curse and status icons: an eye, a tooth or a hand on the void, each with the same magenta accent pixel in a different place.

## Particle and effect language
- Eyes that open, bleed and fall apart; drips that fall and splat; shard fragments; slow void motes that drift toward the caster.
- Eyes and drips full-bright; motes not. 1-3 eyes per event, held 10-20 ticks. Few, slow, deliberate.
- Sounds: `entity.warden.heartbeat` (0.8-1.0) for low resource, `block.sculk_sensor.clicking` and `block.sculk.spread` for casting, `entity.enderman.stare` for being watched, `entity.elder_guardian.curse` (1.2) for applying a curse, `block.respawn_anchor.deplete` for draining, `block.sculk_shrieker.shriek` only for a boss event, `ambient.cave` for screen open.
- Screen effects: a drawn vignette texture of tendrils at the screen corners, shown in 3 sprite stages; no post-processing shader.

## Words
- Short, physical, unsettling words; no grand titles.
- Good: "Grasp", "Lidless Eye", "Hollow Ichor".
- Bad (AI-ish): "Abyssal Void Lord's Dark Ascension", "⛧ Shadow Overload ⛧".

## Do / Don't
- Do: make the dark readable with bone and one magenta.
- Do: break the outline (shards, teeth) so the frame feels alive.
- Do: animate by swapping frames at uneven tick intervals (twitch, blink), which feels uncanny.
- Don't: black translucent box with a purple glowing border and a purple bar.
- Don't: full-screen shaders, chromatic aberration, smoke made of 500 `SQUID_INK` particles.
- Don't: a skull on everything; eyes and teeth carry it.

## Assets in `assets/eldritch/`
`panel.grid` (obsidian with shards, bone jaw, corner eyes, void face, nine-slice 8), `bar.grid` (spine / ichor), `resource_icon.grid` (eye open/half/shut), `slot.grid` (obsidian / magenta rim), `ability_icon.grid` (Grasp: tendril from a void pool), `particle.grid` (eye that opens and falls apart).
(rendered previews in `assets/eldritch/png/`, see gallery)
