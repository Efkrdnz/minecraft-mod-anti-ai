# How each art style changes a mob

Palettes, frame and particle language for each style are defined in the
`minecraft-art-styles` skill. This file says what each style means for
**entities**. Proportion, texel density and animation rules from the other
references hold for every style.

## Vanilla-faithful
- Shapes: closest to vanilla cube sizes; 8-15 cubes; one signature feature.
- Texture: 3-4 shade ramps, flat-ish faces, a few darker pixels for wear.
- Eyes: painted, 1-2 px, no glow unless it lives underground or in the End.
- Animation: vanilla timing, cos-driven limbs, few keyframe animations.
- Boss flavor: Wither/Ravager-like: simple shapes, big head, vanilla boss bar.
- AI version: a vanilla mob recolored or with random spikes added.

## Rustic (wood, iron bands, cloth, farmhouse)
- Shapes: boxy, sturdy, slightly squat. Wooden or straw parts as separate cubes
  (a barrel body, a scarecrow pole).
- Texture: warm wood and leather ramps, iron bands as 1 px dark lines, plank
  seams every 4 px, patched cloth.
- Eyes: buttons, nail heads, carved holes; no glow.
- Animation: creaky, heavier; small overshoot on stops, wobble on loose parts.
- Boss flavor: a scarecrow giant, a haunted mill golem; bar color yellow or red.
- AI version: "medieval" mob with gold trim everywhere.

## Arcane / runic
- Shapes: floating parts with 1-2 px gaps (rings, shards, a hovering head),
  robed bodies, staffs as long 1-2 px cubes.
- Texture: cool stone or cloth ramp + one rune accent color; runes as 3x3 to 5x5
  glyphs, few of them.
- Eyes: may glow, as an eyes layer, matching the rune color.
- Animation: floating parts orbit in **steps** (keyframes every 5-10 ticks) or
  slow linear spin; casting has a clear 10-20 tick gather.
- Boss flavor: a rune golem with exposed core; bar blue or pink.
- AI version: purple everything, glowing everywhere, sine-pulsing runes.

## Tech / industrial
- Shapes: hard boxes, pistons, pipes as 2x2 cubes, treads or stubby legs, a
  readable "head" sensor.
- Texture: metal ramps with rivets (1 px, every 4-6 px), hazard stripes only as
  an accent, a little rust in clusters.
- Eyes: a lamp or lens, 2x2 px, may be emissive; screens as 3-4 px panels.
- Animation: mechanical: linear moves, hard stops, step rotations; a startup
  and shutdown animation; piston extensions in 2-3 ticks.
- Boss flavor: a drilling machine, a sentry; bar white or yellow; weak spot is a
  vent that opens in later phases.
- AI version: sci-fi chrome robot with cyan glowing lines.

## Nature / organic
- Shapes: rounded by stacking (not by tiny cubes): bodies of 2-3 boxes, leaf or
  moss overlays with inflate 0.25, roots and vines as 1-2 px cubes.
- Texture: green and bark ramps, moss patches in clusters, flowers 1-3 px accents.
- Eyes: dark knots, seeds, berry eyes; rarely glow (only fungal or
  bioluminescent mobs).
- Animation: sway and follow-through on leaves and vines; slow breathing;
  movement like animals (trot, hop), not robots.
- Boss flavor: an old treant or a swamp beast; bar green; phases shed bark or
  bloom.
- AI version: a tree with a face and particle leaves raining every tick.

## Dark / eldritch
- Shapes: off-balance, one oversized part (a hand, a mouth, an eye), thin
  2 px limbs used on purpose, tentacles as chains of 2-4 px cubes.
- Texture: very dark but not black: deep purple, blue-black, bone; one sickly
  accent (pale green, cold teal) used in 3-6 px.
- Eyes: many small eyes or one big one; emissive as an eyes layer, not on
  every mob of the mod.
- Animation: wrong rhythm on purpose: still, then a fast 2-3 tick twitch; slow
  crawl; head tilts in steps. Still built with keyframes, not random jitter.
- Boss flavor: a deep thing with an exposed eye weak spot; bar purple or red
  here is earned; heavy fog at most once.
- AI version: black mob with red glowing eyes and a purple smoke aura.

## Mixing styles
A mod has one main style. Factions may use a second style for their
equipment (a tech faction's guards in a vanilla-faithful world), but the
creatures' proportions and texel density stay the same across the mod.
