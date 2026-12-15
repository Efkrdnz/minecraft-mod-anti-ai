---
name: minecraft-art-styles
description: Use at the start of any Minecraft mod's visual work, or when the user asks for a theme, look, art direction or "style" for GUIs, HUD, icons, items, particles or effects (any loader or version). Picks one of 12 named, hand-made pixel-art styles (vanilla, rustic, arcane, tech, nature, eldritch, infernal, frost, celestial, steampunk, system, cozy) that fits the mod's theme, and gives its palette, frame construction, gauge, icon, particle, sound and naming rules plus ready drawn assets, so a mod gets a coherent look instead of the one generic AI look.
---

# Art styles: pick one look and follow it everywhere

Changing the color of the generic AI panel does not make a style. A style is a
set of decisions that every asset follows: which ramps, how frames are built,
what corners look like, how a gauge reads, what shapes the particles have, what
things sound like and how they are named. This skill holds 12 of them, each
written out and drawn.

| id | Feels like | Fits |
|---|---|---|
| [`vanilla`](styles/vanilla.md) | the inventory: gray, beveled, plain | any mod that should feel like part of the base game; the safe default |
| [`rustic`](styles/rustic.md) | oak beams, iron straps, rivets, honey | farming, villages, medieval, survival, tools |
| [`arcane`](styles/arcane.md) | indigo stone, gold inlay, cut gems | wizards, spellbooks, enchanting, mana systems |
| [`tech`](styles/tech.md) | chamfered steel, screws, hazard stripes, LED cells | machines, energy, factories, guns |
| [`nature`](styles/nature.md) | bark, vines, leaves, moss | druids, plants, spirits, animals |
| [`eldritch`](styles/eldritch.md) | obsidian, bone, eyes, ichor | horror, void, curses, cults |
| [`infernal`](styles/infernal.md) | blackstone bricks with magma seams | fire magic, demons, the Nether |
| [`frost`](styles/frost.md) | packed ice, snow caps, pale steel | ice magic, winter, northern biomes |
| [`celestial`](styles/celestial.md) | marble, gold filigree, stars | light magic, paladins, angels, astronomy |
| [`steampunk`](styles/steampunk.md) | brass pipes, copper flanges, pressure tubes | contraptions, airships, copper-era tech |
| [`system`](styles/system.md) | crisp status window with drawn brackets | LitRPG / anime "system" mods (leveling, quests, stat windows) |
| [`cozy`](styles/cozy.md) | quilted cloth, cream paper, pastel buttons | cooking, farming-sim, pets, cute decor |

See them side by side: [`gallery.png`](gallery.png) and
[`preview/before_after.png`](preview/before_after.png).

## Choosing

1. **Read the mod's theme from the user**: what the player does, the source
   material, the mood. Ask only if it changes the pick.
2. **Pick one primary style.** Use the table. For an anime mod, use the source's
   own look: a leveling-system mod → `system`; a cursed-energy mod → `eldritch`
   or `arcane`; a fire-user → `infernal`.
3. **Optionally pick one secondary style for one sub-system** (e.g. `tech` mod
   with `steampunk` for the early tier). Never more than two in one mod.
4. **When unsure, use `vanilla`.** It never looks wrong next to the game.
5. **Write the choice down** in the mod (a comment in the client setup class or
   a `STYLE.md`), so every later session keeps to it.
6. Say the choice to the user in one line, with the reason.

## Applying a style

- Every new sprite starts from the style's ramps and frame rules in
  `styles/<id>.md`. Copy its `assets/<id>/*.grid` files as starting points and
  edit them with `minecraft-pixel-art`'s `pixelgrid.py`, instead of drawing
  from scratch.
- Panels and frames: nine-slice with border 8 (`minecraft-gui-hud`).
- HUD: use the style's default gauge (orbs, cells, tube, vine, spine...) from
  its "Gauges and HUD language" section, placed with `minecraft-hud-patterns`.
- Container screens: `minecraft-container-screens` with the style's panel and slots.
- Effects: the style's particle language plus `minecraft-vfx-style-kits` and
  `minecraft-ability-vfx`.
- Items and blocks: style ramps through `minecraft-item-block-textures`.
- Sounds and names: the style's sound families (`minecraft-sound-design`) and
  naming flavor (`minecraft-content-voice`).

## Making a new style

Copy `styles/_TEMPLATE.md`, fill every section, draw the 6 assets in
`assets/<new-id>/` to `assets/ASSET_SPEC.md`, then run
`python scripts/render_gallery.py --styles <new-id> --lint`. A new style must
differ from the others in **shape language** (corners, edges, gauge form, icon
silhouette), not only in color.

## Don't
- Don't mix more than two styles in one mod.
- Don't recolor one style and call it another.
- Don't treat a style as permission to add glow, gradients or shaders. Every
  style here is flat pixel art with hard edges.
- Don't use `system` as an excuse for the generic AI panel: its file shows how
  that genre is drawn by hand.

## Files
- `styles/<id>.md`: the 12 style guides; `styles/_TEMPLATE.md` for new ones.
- `assets/<id>/*.grid`: panel, bar, resource icon, slot, ability icon, particle
  for each style; `assets/ASSET_SPEC.md` for sizes.
- `scripts/render_gallery.py`: renders the assets, checks them with
  `texture_lint.py`, writes `gallery.png`.
- `preview/before_after.png`: one recolored AI panel vs the 12 styles.
