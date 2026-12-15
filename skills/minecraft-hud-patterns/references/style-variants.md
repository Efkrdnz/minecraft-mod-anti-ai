# Every pattern, per art style

The pattern decides the *shape and behavior*; the style decides the *frame,
ramp, ornament and motion*. Palettes, frame construction and icon rules for each
style live in `minecraft-art-styles` (one file per style); this file only says
how each HUD pattern looks in that style. Pick one style per mod and stay in it.

Patterns in each table: icon row, segmented gauge, thin bar, vial/signature,
cooldown slot, charge/combo, radial wheel, crosshair-side, in-world marker, status.

---

## Vanilla-faithful
Looks like Mojang shipped it. Gray bevels, `#C6C6C6` faces, 3-5 shade sprites.

| Pattern | Variant |
|---|---|
| Icon row | A new silhouette (drop, star, bolt) with the heart/hunger shading recipe: own-ramp outline, base, light, 1 white pixel |
| Segmented | Cells like the boss-bar notch overlay; gray sunken sockets `#373737/#8B8B8B/#FFFFFF` |
| Thin bar | 182x5 or 81x5 with the XP-bar construction: dark edge, base, light top row |
| Vial | Glass bottle in the potion style (vanilla potion silhouette is *not* copied, only its construction) |
| Cooldown | Vanilla slot sprite + the item-cooldown overlay; or the hourglass (`examples/grids/cooldown_hourglass.grid`) |
| Charge / combo | Stage frames like the bow pull; 3x3 pips in gold or the resource color |
| Wheel | Gray beveled sectors, white outline when selected (`minecraft-gui-hud` wheel example) |
| Crosshair | White sprite with the crosshair's inverted blend, or gray pills (`examples/grids/crosshair_pills.grid`) |
| Marker | Small chevron in a `ChatFormatting`-like color (`examples/grids/target_marker.grid`) |
| Status | 18x18 icons in the effect-icon style |
| Motion | Only frame swaps, 2-4 ticks for flashes |

## Rustic (wood and iron)
Medieval, farming, blacksmith, early-tech mods. Warm wood, dark iron, rivets.

| Pattern | Variant |
|---|---|
| Icon row | Small casks, horseshoes, bread loaves, lanterns; iron or dark-wood outline |
| Segmented | Iron-banded cells with rivets (`examples/grids/gauge_cell_rustic.grid`); empty = dark wood socket |
| Thin bar | A plank frame with iron end caps; fill = lamp oil, embers or grain |
| Vial | A stoppered clay jug or a lantern whose flame grows in 3-4 frames |
| Cooldown | Slot as an iron-cornered wooden frame; overlay darkens; ready = a single "clank" frame + anvil-ish sound at low volume |
| Charge / combo | Notches burned into a plank, or nails driven in one by one |
| Wheel | Wooden sectors with iron rim plates; selected = brass-colored rim |
| Crosshair | Two small iron brackets, dark outline, no inverted blend |
| Marker | Hanging wooden sign or a bent nail; bob = sign swings 1 px |
| Status | Stamped-tin icons, 2-3 colors + rust accent |
| Motion | Embers flicker by frame swap; no glow |

## Arcane / runic
Magic, wizard, rune, enchanting-adjacent mods. Stone or deep-blue bases, glowing runes as the only bright pixels.

| Pattern | Variant |
|---|---|
| Icon row | Rune stones or mana crystals; unlit = carved, lit = 2-3 glowing pixels |
| Segmented | Rune tablets side by side; each lights by sprite swap |
| Thin bar | Carved stone channel; fill = light running through a groove, with a drawn "head" frame at the end |
| Vial | A crystal or a floating orb with 2-3 inner frames |
| Cooldown | Rune circle drawn in 8 frames (each eighth relights in turn), not a computed pie |
| Charge / combo | Pips as runes (`examples/grids/combo_pip_arcane.grid`); full charge = all runes plus a center glyph |
| Wheel | Stone ring sectors, each with its rune; selected sector's rune lit |
| Crosshair | Four tiny rune dots at the corners that light in sequence by stage |
| Marker | A floating glyph above the head, 2-frame shimmer (swap 1-2 lit pixels) |
| Status | Glyph icons; same frame, different rune |
| Motion | Lit pixels move along a path frame by frame; never rotate the ring |

## Tech / industrial
Machines, power, guns, sci-fi-in-Minecraft. Steel casing, rivet-less panels, one fluid or energy color.

| Pattern | Variant |
|---|---|
| Icon row | Battery cells, fuel canisters, bolts; hard-edged, 1 px highlight |
| Segmented | Rectangular cells in a casing with ribs (`examples/grids/tube_tech.grid`) |
| Thin bar | Glass tube in a steel casing; fill = energy color; tick marks every 8 px |
| Vial | Vertical tank with a gauge needle that steps through 5-7 drawn positions |
| Cooldown | Slot with a steel bezel; overlay = scanline-like shade cropped per pixel row; ready = a green lamp pixel lights |
| Charge / combo | LED pips; full charge = all LEDs change to the "ready" color frame |
| Wheel | Octagonal panel sectors; selected = lit edge strip |
| Crosshair | Corner brackets (4 small Ls) that close in by 1 px per stage |
| Marker | Small diamond reticle above the target; 2-frame blink of the center pixel |
| Status | Warning-plate icons (triangle, square) with a symbol |
| Motion | Blinks at fixed periods (10 or 20 ticks); no smooth fill motion |

## Nature / organic
Druid, plants, animals, seasons. Leaf greens, bark browns, soft clusters, no straight steel lines.

| Pattern | Variant |
|---|---|
| Icon row | Leaves, seeds, flowers that open (full) or wilt (empty) |
| Segmented | Seed pods or buds on a vine; the vine is drawn once under them |
| Thin bar | A vine or root that grows along the bar; fill = sap |
| Vial | Corked vial with sap and bubbles (`examples/grids/vial_nature.grid`) |
| Cooldown | A sprout that grows in 4-6 frames in the slot corner; ready = flower opens |
| Charge / combo | Petals that appear around a center one by one |
| Wheel | Leaf-shaped sectors around a seed hub |
| Crosshair | Two tiny leaves either side that unfurl by stage |
| Marker | A floating leaf or thorn, sways 1 px by frame |
| Status | Plant and animal glyphs in leaf/bark ramps |
| Motion | Sway and grow by frames; no rigid blinking |

## Dark / eldritch
Horror, void, curse, soul mods. Near-black purples, one sick accent color, uneven shapes.

| Pattern | Variant |
|---|---|
| Icon row | Orbs with eyes, skulls, hearts with stitches (`examples/grids/orb_row_eldritch.grid`) |
| Segmented | Teeth, claws or cracked cells; empty ones are broken shapes, not just dark |
| Thin bar | A ragged edge that is not symmetric; fill = a vein that pulses by 2 frames |
| Vial | A jar with something inside that moves 1 px per frame |
| Cooldown | The icon is "covered" by a drawn shroud cropped downward; ready = an eye opens (2 frames) |
| Charge / combo | Eyes opening one by one; full = all eyes look at the crosshair (frame change) |
| Wheel | Uneven sectors of bone or stone, slightly different from each other; selected = the accent color edge |
| Crosshair | A thin slit that opens wider by stage |
| Marker | An eye or a sigil above the cursed mob; blinks by frames at random tick intervals |
| Status | Symbols with the accent color only on the "dangerous" ones |
| Motion | Irregular timing (random interval between frame swaps), still frame-based |

---

## Mixing
- HUD art follows the style of the mod's *GUI*, not of each ability. A fire spell
  in a rustic mod still gets a rustic slot; its *icon* is fiery.
- If a mod has two clear factions (light / dark magic), keep one frame style and
  change only the fill ramp and icon silhouette per faction.
