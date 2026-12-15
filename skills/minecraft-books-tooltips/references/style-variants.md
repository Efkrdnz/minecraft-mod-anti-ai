# Books, tooltips and trees per art style

The six styles below use the same ids as `minecraft-art-styles` (`vanilla`,
`rustic`, `arcane`, `tech`, `nature`, `eldritch`). When that skill has a style
file with its own palette, **its palette wins**; the colors here are a starting
point for the reading parts (paper, ink, tooltip border). If a style id there is
spelled differently, go by that skill.

Every style keeps the same base rules: vanilla font, ink without shadow on paper,
9px lines, drawn frames, short text. The style changes the frame, paper, ink,
accent, illustrations and sounds, never the amount of text.

Tooltip colors are ARGB ints for `RenderTooltipEvent.Color` (Forge 1.20.1,
NeoForge 1.21.1): background, border start (top), border end (bottom). Keep the
background alpha near `0xF0` and dark, like vanilla, so text stays readable.

## vanilla (vanilla-faithful)

- **Book**: brown leather cover with the vanilla-like bevel; cream paper. Or
  just Patchouli's brown book texture.
- **Ink**: `#000000` text, `#333333` headers, accent `#7A2A12` (a dark red, like
  a rubric) for links. Paper about `#F2E6C8`.
- **Illustrations**: few, small, drawn in ink shades on the paper.
- **Icons**: mod items. Category icons drawn with the vanilla item outline rule.
- **Tooltip**: vanilla defaults. Don't tint.
- **Advancements**: background tile = a drawn block from the mod (ore, planks,
  stone variant). Frames as vanilla.
- **Skill tree**: the advancement window shape and gray container palette;
  nodes from `skill_node.grid` as is.
- **Sound**: `BOOK_PAGE_TURN`.

## rustic (wood, leather, iron, farm and village mods)

- **Book**: worn leather with brass corner caps and a stitched border; slightly
  yellowed paper. Example: `examples/grids/book_frame_rustic.grid`.
- **Ink**: text `#3B2A1A` (dark brown), headers `#5A3A1E`, links `#8A3A14`.
  Paper `#ECDCB4`, page edge shade `#C8B48A`.
- **Illustrations**: tool-sketch style, brown ink, maybe one wash color.
- **Extras**: a red cloth bookmark ribbon sprite on the current entry; wooden
  page arrows (`examples/grids/page_arrow.grid`).
- **Tooltip**: background `0xF0201410`, border `0xFF8A5A2B` → `0xFF5C3A1E`.
- **Advancements**: background tile of planks or packed dirt drawn in the mod's
  wood ramp.
- **Skill tree**: frame of planks with iron brackets; nodes with a brass ring
  for unlocked.
- **Sound**: `BOOK_PAGE_TURN`; for a ledger, a pencil scratch on unlock.

## arcane (runic, magic, spellbooks)

- **Book**: deep violet or blue cover with a small inlaid rune (one, at the
  center, not a border of runes); parchment slightly cool.
- **Ink**: text `#2A1E3A`, headers `#4F2380`, links `#7A3FB0`. Paper `#E4DCC8`.
- **Drop caps**: a drawn 2-line-tall first letter (a sprite, not a scaled glyph)
  on the first page of each entry. Only there.
- **Illustrations**: spell diagrams drawn in 1-2 ink colors: circles drawn as
  pixel circles (hand-placed, not antialiased), runes from the mod's own rune
  set.
- **Glyph language**: if the mod has runes, make a bitmap font for them and use
  it for a few labels. Never use Unicode runes from Unifont.
- **Tooltip**: background `0xF0120A1E`, border `0xFF8A4FC4` → `0xFF4F2380`
  (close to vanilla's own purple tooltip, which already reads as "magic").
- **Advancements**: background tile of dark carved stone
  (`examples/grids/adv_tile_runic.grid`).
- **Skill tree**: dark stone frame, nodes as rune-stone frames; unlocked nodes
  get a teal or violet inlay, drawn, not glowing.
- **Sound**: `BOOK_PAGE_TURN`, plus `ENCHANTMENT_TABLE_USE` at low volume when
  an entry unlocks, once.

## tech (industrial, machines, electricity)

- **Book**: a manual or a clipboard: off-white printed pages in a gray metal or
  card binder with rivets. Or a handheld terminal, if the mod is high-tech.
- **Ink (manual)**: text `#1E2A30`, headers `#3A4A55`, links `#2F5D7A`. Paper
  `#E8E8E0`.
- **Ink (terminal)**: screen `#0E1A14`, text `#7CC26A`, headers `#B8E07A`.
  Draw the screen frame and maybe 2-3 scanline rows as pixels; no shader, no
  flicker loop, no neon cyan.
- **Illustrations**: exploded-view sketches, cable diagrams, in 2-3 grays plus
  one signal color (copper or a status green).
- **Tooltip**: background `0xF0141A1E`, border `0xFF8A8F9E` → `0xFF4E5363`.
- **Advancements**: background tile of steel plate with rivets or a machine
  casing block from the mod.
- **Skill tree**: a circuit-board look: nodes as chips, links as 2px traces with
  right angles. Unlocked traces in copper.
- **Sound**: a short paper rustle for a manual, `UI_BUTTON_CLICK` for a
  terminal page change.

## nature (druid, farming, forest, spirits)

- **Book**: bark or dried-leaf cover, a vine on one edge (drawn, tiling), pages
  with a faint green tint.
- **Ink**: text `#2A3A1A`, headers `#2E5220`, links `#4A7D2C`. Paper `#E6E2C4`.
- **Illustrations**: herbarium style: a pressed leaf or flower drawn flat on the
  page with a tiny label. Plants the player can find in the mod.
- **Tooltip**: background `0xF0141E10`, border `0xFF7CAE3A` → `0xFF2E5220`.
- **Advancements**: background tile of moss or rooted dirt.
- **Skill tree**: a tree, literally: nodes on branches drawn into the
  background, links as root-like lines (still straight segments).
- **Sound**: `BOOK_PAGE_TURN`, or `AZALEA_LEAVES_STEP` / leaf sounds at low pitch
  for a leaf-bound journal.

## eldritch (dark, horror, void, blood)

- **Book**: dark hide, bone clasps, stained yellowed paper. Less is scarier:
  plain pages, a few stains drawn as flat 2-shade blots near the edges.
- **Ink**: text `#3A0A12` (dried blood) or `#1A1420`, headers `#74122E`, links
  `#5A1A3A`. Paper `#D8CDB0`.
- **Text**: shorter than any other style. Fragments are fine ("It hears the
  bell."). Obfuscated `$(k)` / `§k` text only for one word on a page about
  something unknowable, and only in a few places in the whole book.
- **Illustrations**: silhouettes and partial sketches in dark ink. Never gore
  renders or pasted images.
- **Tooltip**: background `0xF0100808`, border `0xFF74122E` → `0xFF3A0A1E`.
- **Advancements**: background tile of blackstone-like or flesh-like block
  from the mod; challenges hidden until done.
- **Skill tree**: dark, sparse; most nodes hidden until adjacent. Links drawn
  as cracks (straight jagged segments).
- **Sound**: `BOOK_PAGE_TURN` at low pitch (0.7-0.8), `SCULK_CLICKING` or a soft
  custom whisper for unlocks, rarely.

## What stays the same in every style

- Font, line height, no text shadow on paper.
- Ink readable on paper: check the contrast by eye at GUI scale 2.
- At most one accent color in text (links), plus header color.
- Frames, arrows, icons and illustrations are drawn pixel art and pass
  `texture_lint.py`.
- Sounds: one per action, no fanfare on unlocks.
