---
name: minecraft-entity-design
description: "Minecraft mobs, creatures, bosses, mounts and pets: Blockbench model, texture and UV, proportions, hitbox, keyframe or GeckoLib animations, emissive eyes, attack telegraphs, spawn egg, renderer."
---

# Mobs and bosses that look hand-made

## Why AI mobs look AI-made

Ask a model for "a swamp monster" and you usually get one of these:

1. **Realistic proportions.** Long thin limbs, small head, anatomy from a 3D
   sculpt. Vanilla mobs have big heads (8x8x8 on a 32 px tall body), thick
   limbs (4 px), chunky bodies. Small heads and spindly legs read as "imported".
2. **Mixed texel density.** A 128x128 texture on a zombie-sized mob, a 2x2 px
   cube carrying a 16x16 face, or one cube scaled up in code so its pixels are
   bigger than the rest. Next to a vanilla mob it looks blurry or noisy.
3. **Tiny-detail meshes.** 0.5 px cubes for teeth and fingers, 40 cubes of
   spikes, cubes rotated to 17.3 degrees to fake curves, "mesh" faces. At 10
   blocks it is a fuzzy blob.
4. **Random cubes.** Bosses built by stacking boxes until it is "big", no
   silhouette, no idea of where the head is.
5. **Generic glowing eyes.** Every mob has 2 red or purple emissive eyes and a
   pulsing glow, whatever it is.
6. **Stiff or floaty animation.** No animation at all (a sliding statue), or a
   whole-body sine bob, legs looping at the same speed whether walking or
   standing, attacks that deal damage before the swing lands.
7. **Boss = mob with 500 HP.** No telegraphs, no phases, a purple boss bar, a
   chat message "The Void King has awakened!".
8. **No feedback.** No hurt sound, custom red flashes painted over vanilla's,
   death that explodes into 200 particles, a spawn egg in two random colors.

## The core rules

- **Same grid as vanilla.** 16 model pixels = 1 block. 1 texel = 1 model pixel
  on every face. Box UV. Texture 64x32 or 64x64 for mob-sized things, 128x128
  only for golem/ravager-sized ones. Details in `references/proportions-and-texels.md`.
- **Silhouette first.** The mob must be recognizable as a flat black shape from
  the side and the front. Head big and clear, 1-2 features that nobody else has
  (a shell, a lantern, a crooked horn). 8-25 cubes for a normal mob.
- **A face that reads at 16 blocks.** Eyes 1x1 or 2x1 px on the front of the
  head, with a contrasting socket or brow pixel. Most vanilla eyes do not glow.
- **Color identity, not one accent.** Two hue-shifted ramps from where it lives
  or whom it serves, plus one accent (3-6 px). See the biome and faction table
  in `references/proportions-and-texels.md`.
- **Animate with weight.** Leg swing driven by movement speed, idle loops of
  2-4 seconds, attacks with wind-up, hit frame and recovery, damage on the hit
  frame. See `references/animation-timing.md`.
- **Bosses are fights, not HP pools.** Vanilla boss bar (color and notches that
  match phases), readable telegraphs, 2-3 phases with a visible change, arena
  awareness. See `references/bosses.md`.
- **Use vanilla feedback.** The engine already does the red hurt tint, the
  knockback, the tip-over death and the poof. Add a hurt and death sound of your
  own, not a new flash.

## Procedure for a new mob

1. **Write it in 5 lines** before modeling: where it lives, size compared to a
   vanilla mob ("cow-sized, low"), silhouette idea, its two ramps and accent,
   how it moves (scuttle, lumber, hop, float).
2. **Block it out in Blockbench** (Modded Entity or GeckoLib project, Box UV,
   texture 64x32/64x64). Start from the vanilla mob closest in size and use its
   cube sizes as a scale reference. Big shapes only, then 2-6 detail cubes.
3. **Check scale in game early** with a flat-color texture: stand next to a
   zombie, a cow, a door. Fix size and hitbox now (`EntityType.Builder.sized`).
4. **Texture** with `minecraft-pixel-art` rules: head front first, then the
   rest. Hand-write the face as a grid with `pixelgrid.py` when you, the AI,
   have to make it. Example: `examples/grids/bog_lurker_head.grid`.
5. **Emissive only if it makes sense** (cave, nether, end, magic). Separate
   eyes texture with only the glowing pixels (`examples/grids/bog_lurker_eyes.grid`),
   rendered with an eyes render type, not a shader.
6. **Animate**: idle, walk (speed-driven), attack, plus hurt or special only if
   needed. Sync damage to the hit frame on the server.
7. **Sounds**: ambient, hurt, death, step. Pitch variation. Never silent.
8. **Spawn egg** from the mob's own dominant and accent colors
   (`examples/grids/spawn_egg_swatch.grid` to compare candidates).
9. **Lint** the textures (`../minecraft-pixel-art/scripts/texture_lint.py`) and
   run the checklist below.

## Art style variants

Pick the style the mod already uses (`minecraft-art-styles` defines the
palettes and frame language). How each style changes a mob is in
`references/style-variants.md`: vanilla-faithful, rustic, arcane/runic,
tech/industrial, nature/organic, dark/eldritch.

## Loader notes

Model layer and renderer registration, attributes, spawn eggs, boss bars and
GeckoLib setup for **Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1** are in
`references/loader-apis.md`. MCreator: import the Blockbench Java model as a
"Java model" and keep its texture size; GeckoLib needs a plugin there.

## When the user wants something else

If they ask for a high-detail, "HD" or realistic creature, do it, but say once
that it will stand out next to vanilla mobs and needs Entity Model Features or a
resource pack mindset. These are defaults, not bans.

## Be honest

Say which models and textures are AI-made placeholders. Blockbench work by a
person (especially the face and the boss silhouette) is the biggest quality
jump a mod can get.

## Checklist (before calling an entity done)

- [ ] Model on the 16 px grid, Box UV, 1 texel = 1 model pixel everywhere; no
      cube under 1 px; no single cube scaled in code.
- [ ] Texture 64x32 / 64x64 (128x128 only for very large mobs), lints clean.
- [ ] Head size and limb thickness comparable to the nearest vanilla mob.
- [ ] Silhouette readable from front and side as a black shape.
- [ ] Two ramps + one accent tied to biome or faction; outline/shadow not pure black.
- [ ] Eyes are 1-2 px, glow only if justified, glow done with an eyes layer.
- [ ] Walk speed follows movement; idle 2-4 s loop; attack has wind-up, hit
      frame, recovery; server damage on the hit frame.
- [ ] Hitbox matches the body (not the limbs); fits through the gaps it should.
- [ ] Ambient, hurt, death and step sounds; no chat messages.
- [ ] Vanilla hurt tint and death tip-over kept (or replaced on purpose).
- [ ] Boss: vanilla boss bar with notches = phases, each attack telegraphed,
      each phase visibly different, no arena-breaking hitbox.
- [ ] Spawn egg colors are the mob's own two colors, readable against vanilla eggs.
- [ ] Placeholders named as placeholders to the user.

## Files

- `references/proportions-and-texels.md`: vanilla cube sizes and hitboxes, texel
  density, Blockbench workflow, UV layout, silhouettes, faces, color identity.
- `references/animation-timing.md`: idle, walk, attack, hurt, death timing; vanilla
  keyframe animations and GeckoLib controllers.
- `references/bosses.md`: boss bars, phases, telegraphs, arena, feedback.
- `references/style-variants.md`: what each art style changes on a mob.
- `references/loader-apis.md`: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 code.
- `examples/before-after.md`: AI version vs hand-made version, in code and words.
- `examples/grids/*.grid`: head UV unwrap, emissive eyes layer, spawn egg
  swatches, boss slam telegraph decal. Rendered PNGs in `examples/png/`.
- `examples/preview/before_after_preview.png`: front-view mockup of the same
  mob without and with this skill (`make_preview.py` redraws it; a mockup, not
  an in-game screenshot).

Re-render and lint the examples:
```bash
python ../minecraft-pixel-art/scripts/pixelgrid.py examples/grids/bog_lurker_head.grid -o examples/png/bog_lurker_head --preview 12
python ../minecraft-pixel-art/scripts/texture_lint.py examples/png --strict
```

## See also

- `minecraft-boss-kit`: the fight of a boss, ready to install: attacks, ground warnings, phases, health bar, arena, reset. This skill is for its body.
- `minecraft-shader-vfx`: dissolve, hit flash, frost and burning in the mob's own texels.
- `minecraft-terms-mobs-bosses`, `minecraft-terms-animation` and `minecraft-terms-models-rendering`: exact words for behaviour, fights, motion and form.
