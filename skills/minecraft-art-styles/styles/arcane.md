# Runic arcane  (id: `arcane`)

Carved indigo stone with gold inlay, cut gems and runes: a wizard's lectern or the cover of a spellbook. Rich and ordered, never neon.

## Fits
- Wizards, spellbooks, enchanting, rune magic, mana systems.
- Libraries, towers, magic schools, "codex" screens.
- Gem and crystal content (amethyst, focus crystals).
- Does NOT fit: nature or blood magic (use `nature` or `eldritch`).
- Does NOT fit: anything meant to look poor or rough; arcane is precious.

## Palette
Stone is blue-violet, gold leans orange in the shadow and yellow-cream in the light, the gem is cyan; the resource is amethyst.

| Ramp | Colors | Used for |
|---|---|---|
| Stone | `#110b22 #251d4a #3b2f70 #5b4ba0` | outline, shadow and joints, stone, lit rim (top/left only) |
| Face | `#1a173a #2c2858` | velvet face, hollow-diamond damask |
| Gold | `#7a5420 #c9a040 #f4dc84` | inlay shadow, inlay, lit inlay |
| Accent | gem `#1c5c80 #3ab8d0 #b8f4ff`; amethyst `#3a1a6e #6a2fb0 #a45ae0 #e2b8ff` | corner gems, runes (1-3 px); resource fill |

Text on the dark face: `0xF4DC84` (gold) or `0xE8D8A0`, with shadow. Never gray text on violet.

## Frame construction (panels, slots, buttons)
- Outline: 1 px `#110b22`, solid, square corners.
- Moulding profile from outside in: outline, lit rim (top/left) or shadow rim (bottom/right), stone, gold inlay line, gold shadow, stone, shadow, inner outline. 8 px exactly.
- Stone joints (1 px shadow) every 16 px above and below the gold line, so it reads as cut blocks.
- Corners: the gold lines meet in a diamond setting holding a 5 px cyan gem (highlight top-left). Edges: a gold lozenge with a 1 px cyan dot every 16 px (tiles at 16).
- Face: dark velvet `#1a173a` with a sparse hollow-diamond damask (two motifs per 16x16, period 16). Calm enough to put text on.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`; 1.20.1: `blitNineSliced` with 8.
- Slots: gold rim (lit top-left `#f4dc84`, shadow bottom-right `#7a5420`) on velvet, small damask diamonds in two corners.
- Buttons: stone face with a gold 1 px rim on the top and left only; hover turns the rim `#f4dc84`, pressed reverses the bevel.
- Book/codex screens: the face can be parchment instead of velvet; keep the stone moulding and gold line around it.

## Gauges and HUD language
- Default: a chain of six diamond-cut amethysts set in gold between two gem-tipped caps (48x7), or a row of 9x9 amethyst shards spaced 8 px.
- Empty = dark sockets (shadow top-left); full = lit gems (glint top-left, dark bottom-right). Cropping fills gem by gem.
- Half shard = left facet lit only. Low: the last gem swaps to a "cracked" sprite. Regen: one gem at a time gets a 2-tick white glint sprite, moving left to right on tick count.
- Sits as a row above hunger, or under the XP bar for a big mana pool.
- Cooldown: the gem in the slot goes dark and refills facet by facet in 4 sprite steps.

## Icon language
- Books, staffs, crystals, rune-stones. Front or 3/4 view, compact.
- Engraved runes: one bright pixel line with a dark pixel below-right (cut into the surface), not a glowing stroke.
- Gold corner caps and bands for "valuable". Outline in the darkest violet. 8-11 colors.
- Spell icons share one frame language: a rune on a stone tablet, or a gem in a gold setting, so a spell bar looks like a set.

## Particle and effect language
- Rune sparks: an 8x8 rune that appears, holds, splits into its strokes, fades (4 frames). Cyan or gold, full-bright.
- Crystal shards for impacts (2-3 frames, fall with gravity), small gold flecks.
- 1-4 runes per cast, placed at hand height or on the target, not in rings. Lifetime 8-12 ticks.
- Sounds: `block.enchantment_table.use` (1.0-1.3) for casting, `item.book.page_turn` for opening screens, `block.amethyst_block.chime` / `block.amethyst_cluster.break` (1.2-1.6) for gem gain and impact, `entity.illusioner.cast_spell` or `entity.evoker.prepare_summon` (0.8-1.0) for big spells, `block.respawn_anchor.charge` for a full mana pool.
- For beams, use a drawn 16x8 beam segment sprite repeated along the path, with a 3-frame cap at the end; no line strip with additive blending.

## Words
- Short rune and craft words; one proper noun at most.
- Good: "Ward Rune", "Focus Crystal", "Scribe's Lectern".
- Bad (AI-ish): "Arcane Nexus of Eternal Wisdom", "✦ Mystic Overcharge ✦".

## Do / Don't
- Do: use gold as a line and a setting, not a fill.
- Do: keep cyan to tiny points (gems, runes); amethyst for the resource.
- Do: carve, inlay and set things; arcane UI is made by a craftsman.
- Don't: black box with a purple glowing border and a purple gradient bar.
- Don't: spinning rune circles drawn with `cos/sin`, bloom, fresnel shaders.
- Don't: stars and sparkles scattered over everything.

## Assets in `assets/arcane/`
`panel.grid` (carved stone, gold inlay, corner gems, nine-slice 8), `bar.grid` (gem chain), `resource_icon.grid` (amethyst shard), `slot.grid` (gold rim / cyan rim), `ability_icon.grid` (Ward Rune: spellbook with engraved rune), `particle.grid` (rune spark).
(rendered previews in `assets/arcane/png/`, see gallery)
