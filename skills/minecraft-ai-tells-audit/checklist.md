# AI-tells checklist

Mark each: PASS / FIX / WAIVED (the user wants it this way).

## GUI and HUD
- [ ] No translucent black box with a bright 1px border as a panel.
- [ ] Panels, frames and bars are textures (nine-slice where they resize).
- [ ] Bevels: light top-left, dark bottom-right; no flat single-color outlines.
- [ ] Container screens use the vanilla gray palette or a drawn theme, slots on an 18px grid.
- [ ] Labels `0x404040` no shadow in containers; HUD text white with shadow.
- [ ] Resource bars sit in the vanilla HUD stack (icon rows or a 5px bar), not in a corner box.
- [ ] No numbers the player doesn't need ("17/20", "3.2s").
- [ ] No sine pulsing, glow outlines, smooth slide-ins; flashes are 2-sprite swaps on ticks.
- [ ] Integer coordinates; no fractional `scale()` on sprites or text; crisp at GUI scale 2/3/4.
- [ ] Vanilla widgets and vanilla tooltips used where they fit.
- [ ] Colors come from the element, not one accent color for the whole UI.

## Effects
- [ ] Each signature ability has its own hand-drawn sprite or sprite sheet.
- [ ] Animation is frame-based (`setSpriteFromAge`, `.mcmeta`), not smooth lerps.
- [ ] No 360-degree / helix / sphere particle loops as the main visual.
- [ ] No dust-particle lines for beams; beams are textured quads.
- [ ] Particle count per event under ~30, sustained under ~5 per tick.
- [ ] Randomized lifetimes, offsets and sizes; spread from `sendParticles` count/spread.
- [ ] Not the same vanilla particle (END_ROD, ENCHANT, WITCH...) reused for every ability.
- [ ] Every ability has a sound.
- [ ] A custom shader only where a drawn sheet cannot do it, or the user wants one. Then: UV snapped to 16 texels per block first, 4-5 flat colours, hard edge, whole ticks, uneven, no bloom/fresnel.
- [ ] Every world shader has a fallback on a vanilla render type, picked per frame by `isShaderPackInUse()`, not by the mod list.
- [ ] `style_lint.py` of `minecraft-shader-vfx` passes, and the preview was looked at.
- [ ] World effects run through one manager and end when the owner dies, leaves or changes dimension.
- [ ] Screen overlays are PNG overlays; a screen shader only when the picture itself must change, short, with an off switch.

## Textures
- [ ] Items/blocks 16x16, particles 8x8 (or 16x16), consistent texel density.
- [ ] 4-10 colors per item, ramps with hue shifting.
- [ ] Outline is a dark shade of the object's color, not pure black everywhere.
- [ ] No noise, gradients, airbrush, bilinear scaling, or semi-transparent edges.
- [ ] Not a recolored vanilla texture.
- [ ] `texture_lint.py` passes or each warning is explained.
- [ ] Placeholders are named and reported to the user.

## Text
- [ ] Names are 1-3 plain words; no "Ethereal/Arcane/Celestial of the Void".
- [ ] No emoji/symbols in names, tooltips, chat.
- [ ] Lore only on a few unique items.
- [ ] Feedback via sound/HUD/action bar; no `[ModName]` chat spam.
- [ ] Stats via attribute modifiers, not hand-written stat walls.
- [ ] All strings in lang files with vanilla-style keys.
- [ ] Mod page text is plain, no hype words or emoji bullets.

## Code habits that leak into visuals
- [ ] Animation timing uses ticks (`tickCount`, `age`), not `System.currentTimeMillis()`.
- [ ] Client-only rendering code stays on the client (no crashes on dedicated servers).
- [ ] No giant "Utils" render helper that draws everything with rectangles.
