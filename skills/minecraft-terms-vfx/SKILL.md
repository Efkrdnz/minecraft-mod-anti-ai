---
name: minecraft-terms-vfx
description: "VFX vocabulary for Minecraft mods: particles, projectiles, beams, trails, auras, impacts, telegraphs, screen effects. Use when an effect request is vague (cool, epic, better) or an effect looks AI-made, to rewrite it with exact terms."
---

# Minecraft VFX vocabulary

One exact word changes an effect more than ten adjectives. "Make it epic" gives a particle
ring. "Anticipation 4 ticks, one hero sprite, strong drag, world-lit smoke" gives something
that looks made by a person.

This skill supplies the **words**. `minecraft-ability-vfx` supplies the build procedure and
`minecraft-vfx-style-kits` supplies finished looks. House rules are in `minecraft-anti-ai-style`.

## How to use it

1. Read the request and find the vague words (cool, nice, epic, magical, güzel, havalı).
2. Name the **part**: projectile kit, beam, hit spark, aura, decal, telegraph.
3. Replace each vague word using the table below. Add a number to every term.
4. Fill the brief below. Choose sensible values yourself and tell the user which ones you chose. Ask only if the answer changes gameplay.
5. Take 6 to 10 terms per effect. More than that and they start to fight.
6. Build it, then check the finished effect against the same words.

If the user writes in Turkish, answer in Turkish and keep the English term in brackets the first time.

## The 12 terms that change the most

| Term | Turkish | Without it, AI does this | Say this |
|---|---|---|---|
| Anticipation | hazırlık | everything on the key-press tick | `4 ticks, 3 motes pull into the palm` |
| Climax | doruk | same density from start to end | `one 16x16 hero sprite on tick 5, all else smaller and darker` |
| Dissipation | dağılma | alpha fades to 0 all at once | `breaks into 4 chunks over 12 ticks` |
| Primary and secondary | ana ve yan öğe | every layer equally loud | `primary: the arc. secondary: 4 sparks, half size, darker` |
| Silhouette | siluet | round cloud in a new color | `recognizable in one flat color at 24x24` |
| Value contrast | açık-koyu kontrastı | glowing blob, invisible on snow | `near-white core, mid body, dark rim` |
| Drag | hava sürtünmesi | particles drift forever | `fast start, friction 0.6, stops after 1.2 blocks` |
| Burst and rate | patlama, sürekli yayma | constant spray | `impact: burst of 8. state: 1 per 5 ticks` |
| Emissive and world-lit | kendinden parlak, dünya ışıklı | full-bright smoke | `only core and sparks glow` |
| Cutout | sert kenarlı saydamlık | additive neon | `cutout only, no additive` |
| Facing mode | yönelim modu | all quads face the camera | `ring flat on the ground, sparks along velocity` |
| Random variance | rastgele sapma | 30 particles vanish on one tick | `lifetime 8-13, size ±15%, random start frame` |

Evidence for two of these: of Mojang's 194 official Bedrock effect files, 167 use cutout and
none use additive, and 140 are lit by the world. More in `references/vanilla-numbers.md`.

## Vague word to real terms

| User says | Usually means | Terms to use |
|---|---|---|
| epic, havalı | more contrast between small and big | climax, hierarchy, anticipation |
| powerful, güçlü | weight and consequence | drag, debris, decal, material response, shake with falloff |
| smooth, akıcı | better spacing, not more tweening | ease-out, frame hold, inherited velocity |
| magical, büyülü | a shape with its own rules | shape language, attractor, lingering effect |
| natural, doğal | not uniform, tied to the world | variance, asymmetry, world-lit, gravity |
| clean, temiz | fewer things | noise, negative space, primary and secondary |
| like vanilla | drawn, few, hard-edged | flipbook, cutout, pixel density, material response |
| like anime | contrast in time | anticipation, hit frame, leading edge, afterimage |
| looks AI-made | all layers equal, round and glowing | noise, silhouette, timing, world-lit, cutout |
| laggy, kasıyor | count or stacked transparency | particle budget, overdraw, lifetime |
| can't see the fight | too loud for its importance | clarity, hierarchy, first-person clutter |

## Effect brief (fill this before coding)

```
Part and purpose:   <hit spark / beam / aura ...>, tells the player <what>
Shape language:     <one sentence>, silhouette <one sentence>
Timing (ticks):     anticipation <n>, climax on <n>, dissipation <n>, frame holds <a-b-c-d>
Primary:            <sprite, size in px, frames>
Secondary:          <list with counts>, weaker than the primary
Motion:             <burst or rate>, start speed <n>, friction <n>, gravity <n>, facing <mode>
Color:              ramp <4-5 hex>, dominant <...>, accent <... or none>
Light and blend:    full-bright <which parts>, rest world-lit, cutout
Budget:             <n> per event, <n> per tick, <n> alive
Contact with world: <block particles / decal / none>
Must stay visible on Minimal: <telegraph or none>
```

Example, rewritten from "make a frost spell hit look better":

```
Frost hit spark. Shape language: thin shards pointing away from the blow, no circles.
2-tick hit frame at the contact point, then 5 shards (3 sprite variants) in a 60-degree cone,
start speed 0.4 blocks per tick, friction 0.7, gravity 0.6, one bounce, lifetime 12-18.
Ramp #EAF7FA, #A9D8E6, #5E9DBE, #2F5877. Only the hit frame is full-bright.
Break up by erosion, no alpha fade. Budget 12. Target stays visible.
```

## Where the full entries are

Each entry holds the meaning, what it changes, a prompt line to paste, the Minecraft side for
Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1, and when it does harm. Read only the file you need.

| Need | Read |
|---|---|
| Phases, frame holds, ease-out, stagger, rhythm, block-in | `references/timing.md` |
| Silhouette, contrast, hierarchy, color, asymmetry, pixel density, noise | `references/shape-and-color.md` |
| Burst, rate, variance, drag, gravity, cones, attractors, sub-emitters, budget | `references/emitters-and-motion.md` |
| Flipbook, facing, cutout or additive, emissive, erosion, overdraw, culling, limiter | `references/rendering.md` |
| Projectile kit, trail, beam, hit spark, shockwave, debris, decal, telegraph, aura, afterimage | `references/ability-parts.md` |
| Overlays, flash, shake, clarity, first person, accessibility | `references/screen-and-readability.md` |
| How many and how long in official effects | `references/vanilla-numbers.md` |
| Eight vague prompts rewritten, one of them in Turkish | `references/prompts.md` |
| Where facts come from and what is unconfirmed | `references/sources.md` |

## Using the words well

- **A term without a number is still vague.** Write ticks, pixels, counts or blocks beside it.
- **Say what to leave out.** `No orbiting, no additive, no alpha fade` prevents the default answer.
- **Remove before you add.** If an effect is weak, retime it and delete layers first.
- **Do not name-drop.** Fresnel, bloom, volumetric and HDR pull the result toward a different game.
- **Numbers are starting points.** Watch the effect in game at normal speed, then at `/tick rate 5` (1.20.3 and later).

## Neighbor skills

- Hit-stop, recovery, combo timing, camera feel: `minecraft-terms-combat-feel`
- Smear frames, squash and stretch, keyframes: `minecraft-terms-animation`
- Drawing the sprite, ramps, dithering: `minecraft-terms-textures`
- Render types, light and shaders in depth: `minecraft-terms-models-rendering`
- Code for quads and trails: `minecraft-client-vfx`; pixelated shaders: `minecraft-shader-vfx`
- The sound that belongs to each phase: `minecraft-terms-sound`
- Boss attack patterns and warnings: `minecraft-terms-mobs-bosses`
