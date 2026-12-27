# Material words

These say what the surface is made of. "Make it look better" gives noise; "facets,
no dithering, one glint" gives a gem. Ready ramps and step-by-step recipes are in
`minecraft-item-block-textures`.

## Contents
Material read · Matte and specular · Facets · Wood grain · Strata · Weave and folds ·
Edge highlight · Edge wear · Patina · Seams and rivets · Bevel · Translucency cues

## Material read (malzeme okunurluğu) `general`
- **Meaning**: whether a viewer can name the material without the item's name.
- **Changes**: wood, metal and stone get different structure, not only different colors. AI shades every material the same way.
- **Prompt**: `Material read test: draw wood, iron, stone and cloth as four 16x16 swatches in the same gray ramp. If I can't tell them apart without color, change the structure, not the hue.`
- **In Minecraft**: do this once per mod before drawing blocks; the swatches become the house style.
- **Overuse**: tiny parts (a 2x2 buckle) can only show value and one highlight.

## Matte and specular (mat ve parlak yüzey) `general`
- **Meaning**: matte surfaces scatter light: low contrast, no glint. Specular ones reflect it: big value jumps and sharp highlights.
- **Changes**: contrast range per material becomes a decision. Replaces the same highlight on bread and steel.
- **Prompt**: `Matte leather: 3-4 near shades, no pixel in the lightest shade alone. Polished steel: skip a shade between dark and light, 1 px hard glint, dark plane right beside it.`
- **In Minecraft**: metal is never plain gray; tint it (blue steel, warm brass).
- **Overuse**: high-gloss building blocks tire the eye and flash when tiled.

## Facets (faset, kesim yüzeyleri) `general`
- **Meaning**: the flat cut faces of a gem, each with one shade.
- **Changes**: a gem looks cut and hard. Replaces the glowing radial-gradient ball.
- **Prompt**: `Gem with 5 facets: table in the light-mid shade, top-left facet lightest, bottom-right darkest, hard edges, 1 glint pixel, 1 reflected-light pixel bottom-right. No gradient, no halo, no star.`
- **In Minecraft**: give each gem in the mod its own cut (hexagon, shard, oval, rough), not one cut in many hues.
- **Overuse**: more than 6 facets at 16x16 is noise.

## Wood grain (ağaç damarı) `general`
- **Meaning**: streaks along the length of the wood, sometimes bending around a knot.
- **Changes**: planks get direction. Replaces brown speckle and evenly spaced stripes.
- **Prompt**: `Planks: 4 boards, 1 px dark seams, joints offset. Grain as 2-5 px runs one shade darker, along the board only, 3-5 runs per board, at most one 2x2 knot per texture.`
- **In Minecraft**: vertical on log sides, rings on log tops; a pillar block rotated on its side must still look right.
- **Overuse**: lines on every row look like corduroy.

## Strata (tabaka, katmanlı kaya) `general`
- **Meaning**: horizontal layers in rock.
- **Changes**: gives a custom stone a geological identity. Replaces "gray noise in another tint".
- **Prompt**: `Slate-like stone with strata: horizontal runs 4-9 px long, 1-2 px thick, 3 near shades, runs broken and shifted between rows. No vertical cracks through more than 2 layers.`
- **In Minecraft**: decide per stone: strata (deepslate-like), lumps (stone-like) or grains (granite-like). Horizontal layers do not survive x-rotation, so rotate around y only.
- **Overuse**: strong bands at the same height on each block stripe the whole cliff.

## Weave and folds (dokuma ve kıvrım) `general`
- **Meaning**: weave is the over-under thread pattern of cloth; folds are the soft ridges where it hangs.
- **Changes**: cloth stops looking like painted metal. Replaces flat fill with dots.
- **Prompt**: `Wool block: 4x2 weave in two neighbouring shades, contrast under 20. Cape: no weave, 2-3 long folds, each a 1 px dark line with a 1 px light line on its left.`
- **In Minecraft**: weave for blocks seen close, folds for capes, bags and robes. On worn armor use folds only.
- **Overuse**: a visible 1 px checker weave shimmers at a distance.

## Edge highlight (kenar parlatması) `general`
- **Meaning**: a lighter line on the edges that face the light.
- **Changes**: a hard object gets a crisp shape. Replaces a white glow in the middle.
- **Prompt**: `Edge highlight on the top-left edges only: 1 px, light shade, broken into 2-3 runs so it covers about 60% of the edge.`
- **In Minecraft**: use it on plates, bricks, crates, armor rims. Full unbroken lines on every brick look machine-made.
- **Overuse**: on all four sides it is a bevel or a frame, not a highlight.

## Edge wear (kenar aşınması) `general`
- **Meaning**: chips, scratches and rubbed spots where hands, feet or blows touch the object.
- **Changes**: tells how the object is used. Replaces evenly scattered scratches.
- **Prompt**: `Wear only where it is touched: 2 rubbed light pixels on the grip, 1 chip on the blade edge, 1 bent corner. Nowhere else. Say who used it and how.`
- **In Minecraft**: on tiling blocks put wear in a rare random variant, not in the base texture.
- **Overuse**: everything battered means nothing is. New, royal or machine-made things should be clean.

## Patina (patina, oksitlenme) `general`
- **Meaning**: the surface change of old metal: green on copper, dark on silver, rust on iron.
- **Changes**: age shown with a second ramp that starts in the corners. Replaces an orange noise overlay.
- **Prompt**: `Oxidation in 3 stages as separate textures: stage 1 has 10% green clusters in seams and lower corners, stage 2 50%, stage 3 90% with copper left only on raised edges. Same base drawing in all.`
- **In Minecraft**: players know vanilla copper's four stages, so keep the reading direction: from metal color to patina color.
- **Overuse**: rust on everything turns a tech mod orange.

## Seams, rivets, panel lines (ek yeri, perçin, panel çizgisi) `general`
- **Meaning**: the marks of how a thing was put together.
- **Changes**: machines and armor look built. Replaces glowing lines and random greebles.
- **Prompt**: `Show the construction: 2 plates, one 1 px dark seam between them with a light pixel row under it, 4 rivets (1 light pixel plus 1 dark pixel below-right each) at the plate corners.`
- **In Minecraft**: put seams where a real plate would end, and carry them round the corner to the next face.
- **Overuse**: rivets every 2 px are a dotted pattern. 4 per face is a lot.

## Bevel (pah, kabartma kenar) `general`
- **Meaning**: a slanted edge drawn as light on the top and left and dark on the bottom and right.
- **Changes**: framed blocks and panels look raised. Replaces a one-color border.
- **Prompt**: `Framed block: 1 px bevel, light top and left, dark bottom and right, mid-shade corner pixels at top-right and bottom-left. Swap light and dark for a sunken panel.`
- **In Minecraft**: right for storage blocks, machines, chiseled blocks and buttons. Wrong for natural blocks. GUI bevels belong to `minecraft-terms-gui-hud`.
- **Overuse**: a bevel on every block makes a wall look like bathroom tile.

## Translucency cues (yarı saydamlık ipuçları) `general`
- **Meaning**: tricks that make something look see-through while the pixels stay opaque: light on the far side, a visible back edge, content seen inside.
- **Changes**: potions and crystals look clear without alpha trouble. Replaces 50% alpha over the whole item.
- **Prompt**: `Opaque pixels only. Make the vial look clear: light entering top-left, a lighter patch at the bottom-right inside, the back rim visible as a 1 px mid line, liquid level with 1 light row on top.`
- **In Minecraft**: avoids the need for a translucent render type and its sorting problems on blocks. Real glass can stay cutout with 1-3 diagonal streaks.
- **Overuse**: stained glass and ice in the world do need real transparency.
