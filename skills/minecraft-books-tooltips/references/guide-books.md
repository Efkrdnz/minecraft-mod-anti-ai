# Guide books, scrolls, journals and codex screens

## Pick the container

| Option | When | Loaders (check the mod page for your exact version) |
|---|---|---|
| **Patchouli** | Most mods. Data-driven pages, recipes, multiblocks, advancement locks. Players know it. | Forge and Fabric on 1.20.1; NeoForge and Fabric on 1.21.1 |
| **Modonomicon** | You want a node map of entries (like a skill tree) instead of a list. | Forge 1.20.1, NeoForge 1.21.1, Fabric builds exist for some versions |
| **GuideME** | Markdown pages, used by AE2. Good for tech mods with many recipes. | NeoForge 1.21.1 |
| **Lavender** (owo-lib) | Fabric mods that already use owo. Markdown pages. | Fabric |
| **Vanilla written book** | A few pages of story or a letter. Zero dependencies. | all |
| **Own screen** | The book is part of the gameplay (a spell journal that fills in, a scroll you unroll, a codex you scan creatures into). | all |

A required dependency for a one-page manual is overkill; a 60-entry manual written
as an own screen is a waste of weeks. Patchouli is a soft dependency in most mods:
the book item only exists when Patchouli is installed.

## Writing pages (any container)

- **One idea per page.** Title it with the idea ("Charging the Altar"), not the
  category ("Information").
- **Short entries.** 1-4 pages. An entry of one sentence should be folded into
  another entry; an entry of 12 pages should be split.
- **Second person, present tense, plain verbs**: "Place the altar on stone.
  Right-click it with a crystal to charge it." Not "The Altar of Eternity is an
  ancient structure that harnesses the latent energies of..."
- **Landing text: two sentences.** What the mod adds and where to start. No
  "Welcome, traveler!".
- **Highlight sparingly.** Item names in the item highlight, links to other
  entries, one key bind. Not every noun.
- **Show, then tell.** A recipe page or spotlight page with one line under it
  beats a paragraph describing the recipe.
- **No lists of numbers** unless the page is a reference table the player will
  come back to (a fuel table). Then make it a table that fits the page width.
- Turkish and other languages: same page count. If a translation overflows, cut
  words; never shrink text.

## Patchouli specifics

Folder layout (resource-pack books, the supported way on 1.20+):
```
data/<modid>/patchouli_books/<book>/book.json
assets/<modid>/patchouli_books/<book>/en_us/categories/<category>.json
assets/<modid>/patchouli_books/<book>/en_us/entries/<category>/<entry>.json
assets/<modid>/patchouli_books/<book>/tr_tr/...         (same structure, translated)
```
See `examples/patchouli/` for a small working set.

`book.json` choices that change the look:
- `book_texture`: Patchouli ships a few colored books (brown, blue, green, gray,
  purple, red). Pick one that fits, or draw your own with the **same size and UV
  layout** as Patchouli's built-in book texture (open its PNG and redraw over
  it). Don't stretch a screenshot onto it.
- `text_color`, `header_color`, `nameplate_color`, `link_color`,
  `link_hover_color`: set them all to the ink colors of your style
  (`style-variants.md`). Link color especially: a web-link blue makes the page
  read like a browser. Use a dark accent of the ink.
- `model`: the item model of the book. Draw your own book item texture.
- `show_progress`: keep it on if entries unlock; players like seeing it fill.
- `landing_text`: two sentences.
- `use_blocky_font`: off unless the whole mod uses a pixel display font.

Page types to prefer:
- `patchouli:spotlight` with one item and one line, for introducing an item.
- `patchouli:crafting` / `patchouli:smelting` with a short line under it.
- `patchouli:multiblock` for structures the player builds. It renders the real
  blocks, which is the honest way to show them.
- `patchouli:entity` for mobs. It renders the real model.
- `patchouli:image` for drawn illustrations only (see below). Patchouli expects a
  256x256 image of which only part is shown; check the Patchouli docs for the
  exact visible area of your version before drawing.
- `patchouli:text` for the rest, kept short.

Text formatting: `$(item)Name$()` for item names, `$(l:category/entry)text$(/l)`
for links, `$(k:use)` for a key bind (prints the player's own key), `$(br2)` for a
paragraph break. Use these instead of raw color codes; colors then come from
`book.json`.

## Own book, scroll, journal or codex screen

Base it on how vanilla's `BookViewScreen` and `LecternScreen` work:
- A **fixed-size frame texture** (vanilla book: 192x192) or a **nine-slice frame**
  around a paper face when the size varies (scrolls that unroll, a codex that
  fills the screen). Example frame: `examples/grids/book_frame_rustic.grid`.
- Text area on whole pixels, lines on a 9px pitch, measured with `Font#width` /
  `Font#split`. Wrap per word at the real width.
- Ink: black or a dark hue of the style, **no shadow** (`drawString(..., false)`).
  White text with shadow on paper is the AI look.
- Page arrows: 23x13 sprites with a hover variant
  (`examples/grids/page_arrow.grid`), placed at the bottom corners like vanilla.
  Page number as small ink text ("2 / 5" or the vanilla "Page %s of %s" key).
- Sound: `SoundEvents.BOOK_PAGE_TURN` on page change. A scroll can use a paper or
  cloth sound instead. One sound, no "magical chime".
- Opening: the screen just appears, like vanilla. No fade, slide or scale-in.
  A scroll may unroll in 3-4 sprite frames.
- Keep the game paused or not, like vanilla books (`isPauseScreen` true).

Variants:
- **Scroll**: two wooden or bone rods as sprites at the top and bottom, a
  nine-slice paper strip between them that tiles vertically. Good for a single
  spell or a quest note.
- **Journal**: a two-page spread that fills in as the player discovers things.
  Unfilled entries are blank lines or a faint sketch outline, not "???".
- **Codex / bestiary**: one page per creature with the creature's real model
  (`InventoryScreen.renderEntityInInventoryFollowsMouse` or an equivalent fixed
  pose), a few lines of what the player has learned, and a drawn frame.

## Illustrations

- **Draw them as pixel art at book scale**: 1 texture pixel = 1 GUI pixel, same
  as the font. A 48x32 sketch of the altar on the page matches the letters; a
  512x512 Blockbench render scaled down does not.
- Limited palette that sits on the paper: the ink color plus 2-3 shades of it,
  maybe one accent. Think of a field-notes sketch, not a painting.
- Use `pixelgrid.py` for small ones; anything bigger than about 64x64 should be
  drawn by the user in Aseprite / LibreSprite / Pixelorama. Ship a clear
  placeholder and say so.
- For blocks, items and mobs, prefer the guide mod's own live render
  (spotlight, multiblock, entity pages) over a picture of them.
- Never paste: screenshots, AI-generated images, photos, upscaled or downscaled
  renders with soft edges. Run `texture_lint.py` on every illustration.

## Entry and category icons

- First choice: **the mod's own item** that best stands for the category.
- Second: a drawn 16x16 icon in the same style and palette as the mod's items
  (`examples/grids/category_icons.grid`). Same light direction, same outline rule.
- No generic icons: a gear for "Settings", a question mark for "Basics", a
  lightning bolt for "Power". Pick the thing from the mod the player will hold.
- Locked or unread entries: Patchouli marks unread entries itself. For own
  screens, a locked entry is either hidden, or its icon drawn as a darkened
  silhouette (frame 3 of `category_icons.grid`) with no title. No padlock emoji,
  no "LOCKED" text, no red X.

## Unlock progression

- Gate entries on what the player has done, not on time: an advancement, a
  discovered item, a visited structure. Patchouli: `advancement` on an entry or
  category, `secret: true` to hide it until unlocked, `flag` for config toggles.
- The first category is open from the start and tells the player where to begin.
- Unlocking is quiet: Patchouli shows its own toast if enabled; an own book can
  mark the entry as new (a small drawn ribbon or dot sprite on the icon). No chat
  message, no title screen text, no sound fanfare.
- Don't gate things the player needs to get started. Gate the surprises.
