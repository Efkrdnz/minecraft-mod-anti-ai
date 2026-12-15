---
name: minecraft-vfx-style-kits
description: Use when a Minecraft mod (Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, or any other loader/version) needs a complete ability or spell effect in a specific look - vanilla-faithful, rustic wood-and-iron, arcane/runic, tech/industrial, nature/organic, dark/eldritch - or for an element (fire, ice, lightning, void/shadow, holy/light, blood), or an anime-style ability (slashes, domains, dashes, shadow summons, charge-ups, beams). Gives ready kits: sprite list with sizes, frame counts and palettes, cast/travel/impact/aftermath recipe, sound pairing, density and lifetime numbers, loader code for custom particle types, and a checklist. Builds on minecraft-ability-vfx (rules) and minecraft-pixel-art (drawing).
---

# VFX style kits

`minecraft-ability-vfx` says *how* hand-made effects work (sprites, frames, few
particles, no shaders). This skill says *what to draw* for a given look, so that a
fire mod, a tech mod and a Solo Leveling mod don't all end up with the same
orange-ring-in-a-new-color.

A **kit** is a full effect language for one style: the sprites, the four phases of
an ability, the sound family, and the numbers. Pick a kit, then build each ability
from its parts.

## Which kit

| The mod / ability is... | Kit | File |
|---|---|---|
| Vanilla+ magic, enchanting, potions, "fits in survival" | Vanilla-faithful | `references/style-kits.md` |
| Medieval, dwarves, blacksmith, Create-adjacent rustic | Rustic wood-and-iron | `references/style-kits.md` |
| Wizards, runes, enchanting tables, spellbooks | Arcane / runic | `references/style-kits.md` |
| Machines, guns, steam, electricity, Mekanism-like | Tech / industrial | `references/style-kits.md` |
| Druids, plants, spirits, farming magic | Nature / organic | `references/style-kits.md` |
| Cults, horror, Lovecraft, deep dark, curses | Dark / eldritch | `references/style-kits.md` |
| Element abilities inside any of the above | Fire, ice, lightning, void/shadow, holy/light, blood | `references/element-kits.md` |
| Anime powers: slashes, dashes, domains, shadow army, auras, beams | Anime notes | `references/anime-abilities.md` |

An element kit layers on a style kit: "arcane fire" = arcane shapes (strokes,
glyphs) + the fire palette and motion. Never more than two kits per ability.

For the look of the whole mod (UI frames, icons, palettes per style), use
`minecraft-art-styles`. If it has a style that matches the kit, take its palette so
effects and HUD agree. These kits decide the effects; that skill decides the look.

## Every kit has the same four phases

| Phase | Ticks | What the player should read | Typical budget |
|---|---|---|---|
| **Cast / charge** | 2-20 | "something is coming, from here" | 1 sprite every 2-4 ticks at the hand, or 3-6 gathering motes |
| **Travel / trail** | while moving | "it goes that way" | 1 projectile sprite + 1 trail particle per 1-2 ticks |
| **Impact** | 1-6 | "it hit, this hard" | 1 hero sprite (16x16) + 4-10 small (8x8) + 1 sound |
| **Aftermath** | 10-60 | "this is what's left" | 2-6 lingering motes, smoke or a ground decal |

Small abilities skip phases: a melee buff is cast + aftermath, a hitscan zap is
impact only. Big ones hold the cast longer, never add more particles to it.

## Numbers that keep effects readable

Full table in `references/readability.md`. The short version:

- **Per event under ~30 particles. Sustained under ~5 per tick.** On screen at
  once for one ability: under ~40.
- **Lifetime 5-10 ticks** for sparks, **10-20** for motes and smoke, **40-100** for
  decals and zone markers. Always ±1-3 ticks random.
- **8x8 sprites at quadSize 0.10-0.25, 16x16 hero sprites at 0.5-1.0.**
- **3-6 colors per sprite**, one ramp plus at most one accent.
- **Shape comes from the drawing**, never from spawn math. A ring is one ring
  sprite. A zone edge is a line of tiles. A burst is random spread.

## Kit card format

Each kit in the reference files is written as a card with the same fields, so you
can copy one into a design doc for the user:

```
Kit: <name>         Fits: <mods>          Pairs with: <other kits>
Palette: dark → light hex, + accent
Shape language: what every sprite in this kit is made of
Sprites: name  size  frames  holds  light
Cast:      ...
Travel:    ...
Impact:    ...
Aftermath: ...
Sound:     vanilla SoundEvents + pitch
Budget:    counts / lifetimes
The AI version (don't): ...
```

## Procedure

1. Pick the kit (and element kit if any) from the table above. Read that card.
2. Write the ability as four one-line phases using the kit's sprites. Say the
   particle counts out loud. If a phase needs more than its budget, cut.
3. Draw the sprites with `minecraft-pixel-art` (`pixelgrid.py`). Start from the
   matching example in `examples/particles/` and redraw it for the ability, don't
   ship the example as is.
4. Lint: `python ../minecraft-pixel-art/scripts/texture_lint.py <assets>/textures/particle --strict`.
   Every texture must pass.
5. Register the particle types with `references/loader-particles.md` (simple types,
   types with options for color/direction, flat ground quads, client packets).
6. Spawn per the card, add the sound, test in day, night, on snow and in the nether
   (light and dark backgrounds), with particles on All and on Decreased.
7. Run `minecraft-ai-tells-audit` and the checklist below.

## Examples (all lint-clean, previews in `examples/previews/`)

| Kit | Grid | Size, frames |
|---|---|---|
| Vanilla-faithful | `vanilla_glint.grid` (greyscale, tinted in code) | 8x8, 4 |
| Rustic | `rustic_spark.grid` | 8x8, 4 |
| Arcane | `arcane_sigil.grid` | 8x8, 5 |
| Tech | `tech_steam.grid` | 8x8, 5 |
| Nature | `nature_spore.grid` | 8x8, 4 |
| Eldritch | `eldritch_eye.grid` | 8x8, 5 |
| Fire | `fire_lick.grid` | 8x8, 6 |
| Ice | `ice_shard.grid` | 8x8, 4 |
| Lightning | `lightning_fork.grid` | 16x16, 3 |
| Void / shadow | `void_tear.grid` | 8x8, 5 |
| Holy / light | `holy_glint.grid` | 8x8, 4 |
| Blood | `blood_drop.grid` | 8x8, 5 |
| Anime slash | `anime_cross_slash.grid` | 16x16, 5 |
| Anime dash | `anime_dash_lines.grid` | 16x8, 4 |
| Anime domain | `anime_domain_edge.grid` (tiling ground decal, loops) | 16x16, 4 |
| Anime summon | `anime_shadow_rise.grid` | 16x16, 6 |

Each grid's header comments give lifetime, frame holds, spawn count, motion,
render type, light and a sound hint. Render one:

```bash
python ../minecraft-pixel-art/scripts/pixelgrid.py examples/particles/fire_lick.grid \
  -o src/main/resources/assets/<modid>/textures/particle/fire_lick --preview 16
```
(then move the `_preview.png` out of the assets folder).

These are AI-drawn starting sprites. Tell the user so, and that a pass in Aseprite /
LibreSprite will make them better.

## Files

- `references/style-kits.md`: the six art-style kit cards.
- `references/element-kits.md`: fire, ice, lightning, void/shadow, holy/light, blood.
- `references/anime-abilities.md`: timing, slashes, dashes/afterimages, domains,
  shadow summons, auras, charge-ups, beams, critical impacts.
- `references/loader-particles.md`: options particles (tint, yaw/roll), flat ground
  quads, decals from client state, server-to-client payloads, limits; Forge 1.20.1,
  NeoForge 1.21.1, Fabric 1.21.1, MCreator.
- `references/readability.md`: budget table, contrast, AI tells and their fixes.
- `examples/particles/*.grid` (16) and `examples/previews/*.png` (16 enlarged
  previews, named without `_preview` because the repo's `.gitignore` drops that suffix).
- `examples/before-after.png`: typical AI particle code vs these kits for five
  abilities (fireball, dash + cross slash, lightning, domain edge, shadow summon).
  A mockup at game scale, redrawn by `examples/make_before_after.py`.

The sound hints here use vanilla `SoundEvents`; for custom `.ogg` work see
`minecraft-sound-design` if it is installed.

## Checklist (before calling an effect done)

- [ ] Kit chosen; every sprite of the ability belongs to that kit's shape language.
- [ ] Each phase written down with its particle count; event ≤ ~30, sustained ≤ ~5/tick.
- [ ] No `for` loop over angles as the visual. Rings, circles and zone edges are sprites or tiles.
- [ ] No vanilla `DUST`/`END_ROD`/`ENCHANT`/`WITCH`/`SOUL_FIRE_FLAME` as the main look.
- [ ] Every sprite 8x8 or 16x16 (32x32 only for one hero sprite), 3-6 colors, hard alpha, hue-shifted ramp, lint passes with `--strict`.
- [ ] Fades by frames (last frame 1-3 px), not by alpha or scale tweens.
- [ ] Bright sprites have a darker rim pixel or outline so they read on snow; dark sprites have a light rim so they read at night.
- [ ] Full-bright only on things that emit light (fire, lightning, holy, magic cores); blood, ice, smoke, steam are world-lit.
- [ ] One sound per phase at most, pitch-varied ±0.1, not one per particle.
- [ ] No shader, no bloom, no screen tint per cast; screen effects only for states or finishers, scaled by `screenEffectScale`.
- [ ] Decorative particles respect the particle setting (`overrideLimiter = false`, `force = false`); gameplay info (AoE edge) does not depend on particles.
- [ ] Tested on light and dark backgrounds and with particles on Decreased.
- [ ] Placeholder sprites are named as such to the user.
