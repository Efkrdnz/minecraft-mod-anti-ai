---
name: minecraft-terms-gui-hud
description: "GUI and HUD vocabulary for Minecraft mods: nine-slice, bevel, pips, damage ghost, cooldown sweep, diegetic UI, widget states, tooltips. Use to turn a vague request for a screen, HUD, menu or tooltip into exact terms with pixel and tick values."
---

# GUI and HUD terms

"Make a cool mana bar" gets a dark box with a neon border. "Ten 9x9 pips on the right
stack, full/half/empty sprites, contextual, 3-tick blink" gets a HUD element that looks
like it shipped with the game. The words do the work, so pick them before the code.

This skill supplies the **words and values**. The procedure lives elsewhere:
`minecraft-gui-hud` (rendering and palette), `minecraft-hud-patterns` (which HUD shape),
`minecraft-container-screens` (slot screens), `minecraft-books-tooltips` (text screens),
`minecraft-art-styles` (the look), `minecraft-ai-tells-audit` (final check).

## How to use it

1. **Name the job**: what must the player know or do, and when?
2. **Pick 3 to 6 terms**: one for shape, one for placement, one for behaviour, one for
   the art, one for feedback or access. More than 8 and they start to fight.
3. **Give each term a number**: pixels, ticks, counts, a hex color, a sprite name.
   A term without a value is decoration in the prompt.
4. **Say what it replaces** if the AI habit is strong ("pips, not a bar").
5. **Read the entry** for each term you use. The "Overuse" line matters as much as the
   prompt line.
6. After building, check every term you named against the result. A term that cannot be
   seen or tested in game was the wrong term.

If the user wrote a vague request, do this rewrite yourself, show the rewritten line
once, and build from it. Do not quiz them term by term.

## The terms that change the most

| Term | Turkish | Kills this AI habit | Say it like this |
|---|---|---|---|
| Nine-slice | dokuz dilim | stretched or `fill()` panels | "nine-slice panel, 32x32 source, 4px border, tiled center" |
| Bevel / inset | kabartma / çökük kenar | flat box with a 1px neon outline | "raised panel, light top-left, dark bottom-right; slots inset" |
| Pips | birim ikonları | one smooth bar with `73/100` on it | "10 pips, 9x9 on an 8px pitch, full/half/empty" |
| Anchoring | sabitleme | floating box in a corner | "anchor to the hotbar's right edge, `guiWidth/2 + 91`" |
| Contextual HUD | duruma bağlı HUD | everything visible all the time | "hide 60 ticks after full, show the tick it changes" |
| Sprite swap | sprite değiştirme | sine pulse, fading alpha | "swap to `_blink` sprite, 3 ticks on, 3 off, 20 ticks total" |
| Damage ghost | hasar izi | bar that jumps with no trace | "keep the lost part in a pale sprite for 20 ticks, then drop it" |
| Cooldown sweep | bekleme perdesi | `Dash: 3.2s` text | "overlay on the 16x16 icon that shrinks 1px at a time" |
| Feedforward | ön gösterim | player learns the cost by paying it | "blink the 3 pips this spell would spend while it is selected" |
| Widget states | bileşen durumları | one button sprite tinted by code | "3 sprites: normal, highlighted, disabled. No runtime tint" |
| Blocked state with a reason | nedenli engel | grayed button, no clue why | "blocked arrow sprite plus one tooltip line with the reason" |
| Visual hierarchy | görsel hiyerarşi | every element equally loud | "one loud element: the output slot. Rest stays panel gray" |
| Progressive disclosure | kademeli bilgi | 9-line tooltip | "1 gray line; 2 more behind Shift" |
| Diegetic UI | dünya içi arayüz | a screen for one number | "show fuel as embers on the block model, no screen" |

## From vague to precise

Fill the slots you need, in this order. Drop the ones that do not apply.

```
[what] as [shape term + size], anchored to [vanilla element + offset],
[art terms + palette], states: [list of sprites],
changes by [sprite swap / whole-pixel crop, ticks],
visible when [condition], feedback: [sound or flash, within 2 ticks],
in [loader + version]. Not: [the AI habit].
```

Example:

- Before: "Add a stamina bar that looks good."
- After: "Stamina as 10 pips (9x9, 8px pitch, full/half/empty) on the right stack above
  food. 4-color ramp, 1px dark outline, no box behind. Swap to a `_blink` set for 3 ticks
  on, 3 off, 20 ticks after a spend. Hide 60 ticks after it is full. NeoForge 1.21.1
  layer above `VanillaGuiLayers.FOOD_LEVEL`, adding 10 to `rightHeight`. No number, no bar."

More pairs, each with the reason for every term: `references/prompts.md`.

## Words that make results worse

These pull a model straight to the generic look. Replace them.

| Avoid | Because it returns | Say instead |
|---|---|---|
| modern, clean, sleek, minimal | flat dark cards, thin lines, big padding | "vanilla-faithful" plus nine-slice and bevel |
| futuristic, sci-fi, cyberpunk | cyan outline on black | a material: "riveted steel plate, 3-color ramp" |
| glowing, neon, vibrant | stacked alpha outlines | "one step lighter ramp color on the top-left edge" |
| smooth, animated, dynamic | sine pulse, eased slides | "sprite swap every 3 ticks" or "crop in whole pixels" |
| epic, premium, beautiful | gradients, gold frames, symbols | name the one element that should stand out |
| responsive | web layout | "integer GUI scale 1 to 4, anchored to the hotbar" |
| polished, juicy | shake and scale on everything | name the event and one feedback: "ready: 3-tick flash + click" |

## Which file to read

| Working on | Read |
|---|---|
| Panel art, pixel rules, spacing, icons | `references/look.md` |
| HUD bars, pips, cooldowns, wheels, markers, in-world UI | `references/hud.md` |
| Buttons, slots, focus, tabs, lists, dialogs, machine screens | `references/screens.md` |
| Tooltips, hints, labels, key names, narration | `references/tooltips-text.md` |
| Feedback speed, contrast, color blindness, clutter | `references/ux-access.md` |
| Ready-made rewrites to copy | `references/prompts.md` |
| Where each claim comes from, and what is unverified | `references/sources.md` |

Each entry has: **Meaning**, **Changes** (what you will see, and the habit it replaces),
**Prompt** (paste it), **In Minecraft** (class, field or file) and **Overuse**.
`general` marks a game or design term, `minecraft` one from modding itself.
Class names are Mojang names unless marked Yarn. "Verify" means no primary source was
reached: check it in the workspace first.

## Terms that belong to a sibling skill

One line here, the detail there. Combat feedback (hit marker, damage numbers, screen
shake): `minecraft-terms-combat-feel`. UI sounds and mixing: `minecraft-terms-sound`.
Dithering, hue shift, ramps for items: `minecraft-terms-textures`. Screen overlays drawn
as effects: `minecraft-terms-vfx`. Menu sync and packets: `minecraft-terms-systems-code`.

## Check before saying it is done

- [ ] Every term in the final prompt has a value and can be pointed at on screen.
- [ ] Nothing uses a term from the "avoid" table as its only description.
- [ ] Read at GUI scale 1, 2, 3 and Auto, on snow and in a dark cave.
- [ ] F1 hides it. On NeoForge 1.21.1 a mod layer must check `options.hideGui` itself.
- [ ] Squint at a screenshot: the one thing that matters is what you still see.
- [ ] Color is never the only signal for a state.
- [ ] `minecraft-ai-tells-audit` was run on the result.
