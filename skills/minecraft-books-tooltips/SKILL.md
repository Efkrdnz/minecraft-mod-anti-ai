---
name: minecraft-books-tooltips
description: Use when a Minecraft mod (Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, or any other loader/version) needs text the player reads in a screen - item tooltips and shift-for-more lines, Patchouli (or Modonomicon, GuideME, Lavender) guide books, custom book / scroll / journal / codex screens, entry and category icons, page illustrations, unlock progression, advancement trees, JEI / EMI / REI info pages, and skill-tree or ability-menu screens for RPG and anime mods. Replaces wall-of-text tooltips, emoji, rainbow formatting codes, "Unleash the power" copy and flat modern UI cards with vanilla-sized, hand-drawn, plainly written pages.
---

# Books, guides, tooltips and skill trees that don't read as AI

Text screens are where an AI-made mod is easiest to spot: the model writes too much,
decorates every line, and lays it out like a web page. Vanilla does the opposite.
A tooltip is one gray line. A book page is black ink on paper in the 8px font. An
advancement title is two playful words. This skill is the long version of the
text rules in `minecraft-content-voice`, plus the layout and art of the screens
that hold the text.

| Working on | Read |
|---|---|
| Item tooltips, shift-for-more, tooltip colors and borders | `references/tooltips.md` |
| Patchouli / other guide-book mods, custom book, scroll, journal or codex screens, illustrations, unlocks | `references/guide-books.md` |
| Advancement trees, JEI / EMI / REI info pages | `references/advancements-and-recipe-viewers.md` |
| Skill trees, ability menus, "system" windows for RPG and anime mods | `references/skill-tree-screens.md` |
| The same things per art style (vanilla, rustic, arcane, tech, nature, eldritch) | `references/style-variants.md` |
| Event names and signatures per loader | `references/loader-notes.md` |
| Side-by-side bad and good text | `examples/before-after.md` |

Related skills: `minecraft-content-voice` (naming and wording rules),
`minecraft-gui-hud` (nine-slice, sprites, palette), `minecraft-pixel-art` (drawing
every PNG), `minecraft-art-styles` (full palettes per style; its palette wins over
the short ones here), `minecraft-ai-tells-audit` (review pass).

## The tells

1. **Wall-of-text tooltips**: 6-12 lines, a stat block, lore, usage, and a
   "Tip:" under every item. Vanilla items show the name and maybe one line.
2. **Symbols and emoji**: ✦ ⚔ ⚡ ★ ➤ • ❤ 🔥 in tooltips, book text, titles. Most of
   them are not in the vanilla bitmap font, so they render from the Unifont
   fallback at a different size and weight. They look pasted in because they are.
3. **Rainbow formatting**: a different `§` color per line, gold headers, aqua
   values, light-purple lore, `§k` obfuscated "mystery" text, bold everywhere.
4. **Generic hype copy**: "Unleash the power of the void", "Welcome, brave
   adventurer, to the Ancient Codex of Infinite Knowledge!", "Master the arcane
   arts and become unstoppable."
5. **Modern flat UI cards**: rounded dark cards with a colored left stripe, pill
   badges, progress bars as thin colored lines, a "header bar" with the mod name,
   drawn with `fill()`. It looks like a phone app inside Minecraft.
6. **Pasted art**: screenshots, Blockbench renders, AI images or upscaled photos
   dropped onto book pages and skill nodes at a different resolution from the font.
7. **Everything visible at once**: every entry unlocked from the start, every
   skill node shown with full text, a 40-entry book with one sentence each.
8. **Text sized by hand**: `pose().scale(0.75f)` to fit more words, centered text
   that wraps mid-word, custom TTF fonts.

## What hand-made mods do instead

- **Tooltips**: one short gray line that says what the player can't see. Stats as
  vanilla attribute lines. Details behind Shift, in dark gray, two lines at most.
  Plain words, lang keys only, no symbols. See `references/tooltips.md`.
- **Books**: a drawn cover and page frame (nine-slice or a fixed 2-page texture),
  black or dark-brown ink in the vanilla font, one idea per page, short entries,
  a few hand-drawn illustrations at book scale, real recipes through the guide
  mod's own recipe pages. See `references/guide-books.md`.
- **Icons**: entry and category icons are the mod's own items where possible;
  otherwise a 16x16 drawn icon in the same style as the items.
- **Unlocks**: entries open as the player gets there (advancement or flag gated);
  locked entries are hidden or shown as a darkened icon with no text, never a
  "LOCKED" banner with a padlock emoji.
- **Advancements**: a small tree that follows the mod's progression, mod items as
  icons, task / goal / challenge frames used for what they mean, short playful
  titles, one-sentence descriptions. See `references/advancements-and-recipe-viewers.md`.
- **Skill trees**: nodes are drawn frames (see `minecraft-gui-hud/examples/grids/skill_node.grid`),
  links are 1-3px lines like the advancement screen, node info lives in a tooltip,
  states are sprite swaps. See `references/skill-tree-screens.md`.

## Page and text grid (memorize these)

- Vanilla font: 8px tall glyphs, **9px line height**, most letters 5px + 1px
  spacing. Measure with `Font#width`, never guess, never scale.
- Vanilla book (`textures/gui/book.png`): 192x192 image, text area **114x128**
  starting at (36, 30) from the image corner: **14 lines** of about 20-24
  characters. Text color `0x000000`, no shadow. Page arrows are 23x13 sprites.
- Patchouli book (272x180): two pages side by side, each **116 x 156 px** (9 px lines) with room
  for roughly 13-14 lines on a text page (fewer under a title or spotlight).
  Check against your Patchouli version before laying out by hand.
- Container labels `0x404040` no shadow; HUD and button text white with shadow.
- Write so a line breaks between words at the real width. If a sentence wraps to
  a widow of one word, rewrite the sentence, don't shrink the font.

## Procedure

1. Write the words first, in the lang file, by the rules in `minecraft-content-voice`
   and the tooltip and book rules here. Cut every line by a third.
2. Pick the container: vanilla-style book, Patchouli, a scroll, a journal, a
   codex, a skill tree screen. Match the mod's art style (`references/style-variants.md`).
3. Draw the frame, page, arrows, icons and illustrations with `minecraft-pixel-art`
   (`.grid` files + `pixelgrid.py`), at vanilla scale, and lint them.
4. Wire it up with the loader notes (`references/loader-notes.md`).
5. Look at it at GUI scale 2, 3 and 4. Count lines per page and tooltip width.
6. Run `minecraft-ai-tells-audit` on the result, then the checklist below.

## Checklist

- [ ] Every tooltip: at most 1 gray line by default, details behind Shift, no
      stat walls, no symbols, no more than one accent color.
- [ ] All text from lang keys; no `§` codes in code or lang, styles via `ChatFormatting`/`Style`.
- [ ] No emoji or glyphs outside the vanilla bitmap font (check `ascii.png` range).
- [ ] No "unleash, ancient, ultimate, arcane secrets, brave adventurer" copy.
- [ ] Book pages: real line count fits; no scaled text; ink color readable on the paper.
- [ ] Book frame, arrows, icons and illustrations are drawn pixel art at 1x scale,
      not screenshots, renders or AI images; all pass `texture_lint.py`.
- [ ] Guide-book link color changed from any default web-like blue to an ink accent.
- [ ] Entries unlock with progress; locked ones are hidden or a dark silhouette.
- [ ] Advancement tree: mod items as icons, frames match difficulty, titles short,
      one-sentence descriptions, own 16x16 background tile.
- [ ] JEI / EMI info text: 1-3 short sentences on how to get or use the thing.
- [ ] Skill tree: drawn node frames, sprite-swap states, links like the
      advancement screen, info in tooltips, no flat cards or glow.
- [ ] Say which art is a placeholder you made and would look better redrawn by hand.

## Files

- `references/tooltips.md`: tooltip length, colors, shift-for-more, custom
  borders and image tooltips.
- `references/guide-books.md`: Patchouli and alternatives, custom book screens,
  page writing, illustrations, icons, unlock progression.
- `references/advancements-and-recipe-viewers.md`: advancement trees, JEI / EMI /
  REI info pages.
- `references/skill-tree-screens.md`: skill trees, ability menus, franchise
  "system" windows.
- `references/style-variants.md`: the six art styles applied to books, tooltips,
  advancements and skill trees.
- `references/loader-notes.md`: code per loader for Forge 1.20.1, NeoForge 1.21.1,
  Fabric 1.21.1.
- `examples/before-after.md`: AI text next to hand-made text.
- `examples/patchouli/`: a small Patchouli book (book.json, one category, one entry).
- `examples/grids/`: book frame (nine-slice), page arrows, category and locked
  icons, an advancement background tile, all as `.grid` files.
- `examples/render_examples.sh`: renders the grids with `pixelgrid.py` and lints them
  (all pass `texture_lint.py --strict`).
- `examples/books_tooltips_preview.png`: the rendered examples, enlarged 12x.
- `examples/before_after/before_after_mockup.png`: tooltip and guide book without
  and with this skill (a mockup at GUI scale 3, redrawn by `make_mockup.py`).
