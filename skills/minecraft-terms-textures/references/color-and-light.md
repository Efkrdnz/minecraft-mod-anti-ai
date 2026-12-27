# Color and light

Words that decide which colors go in the palette and where light falls.
Entry format: English term (Turkish wording) and scope, `general` or `minecraft`.
Every prompt line can be pasted as it is; change the hex codes and counts to fit.

## Contents
Value · Value contrast · Color ramp · Hue shifting · Midtone saturation peak ·
Limited palette · Shared colors · Accent color · Light source · Planes · Core shadow ·
Specular highlight · Reflected light · Occlusion shadow · Rim light

## Value (değer, açık-koyu değeri) `general`
- **Meaning**: how light or dark a color is, apart from its hue. The eye reads shape from value first and from hue second.
- **Changes**: shapes stay readable with the color removed. Replaces the AI habit of separating parts by hue only (red next to green, equally dark).
- **Prompt**: `Plan the values before the hues: 3 value groups (dark, mid, light). Convert the preview to grayscale; blade, guard and grip must still be three separate shapes.`
- **In Minecraft**: items sit on gray slots, dark tooltips and bright sky, so inner value separation matters more than hue. Hues are not equal: at the same HSV brightness blue looks darkest and yellow lightest.
- **Overuse**: forcing the full black-to-white range on wood, dirt or cloth makes them look like metal.

## Value contrast (değer kontrastı, açık-koyu farkı) `general`
- **Meaning**: the size of the value jump between neighbouring shades or areas.
- **Changes**: decides what stands out. Low on filler blocks, high on items, ores and focal blocks. Replaces one medium contrast used everywhere.
- **Prompt**: `Low contrast for the wall block: neighbouring shades about 15-25 apart in the strongest RGB channel, no pixel far from the average. High contrast for the ore: its mid shade at least 40 away from the stone.`
- **In Minecraft**: compare a 3x3 tile of the new block next to the vanilla block it will be built with. Steps of 12 or less get flagged as a gradient by `texture_lint.py` in `minecraft-pixel-art`.
- **Overuse**: high contrast on natural blocks turns a hillside into static.

## Color ramp (renk rampası, renk geçiş dizisi) `general`
- **Meaning**: the ordered set of shades of one material, dark to light. A palette is several ramps together.
- **Changes**: every pixel comes from a short planned list, so shading has clear steps. Replaces dozens of near-identical colors.
- **Prompt**: `Write the ramps first, dark to light, as hex: 4-5 shades for the main material, 3 for the handle, plus 1 accent. Use only these colors.`
- **In Minecraft**: 3-5 shades per material is a working guide at 16x16. Check a ramp with `ramp_check.py` in `minecraft-item-block-textures`.
- **Overuse**: 7 or more shades on a 16x16 item leaves about one pixel per shade, which is a gradient again.

## Hue shifting (renk tonu kaydırma) `general`
- **Meaning**: the hue moves as the ramp gets lighter, usually shadows toward blue or purple and lights toward yellow. A ramp that changes only brightness is a **straight ramp**.
- **Changes**: the biggest single color upgrade. Shadows look lit instead of dirty. Replaces multiplying the base color toward black and mixing it with white.
- **Prompt**: `Hue-shift the ramp: from the midtone, move the shadows 10-20 degrees per step toward blue/purple and the lights 10-20 degrees per step toward yellow. No straight ramps, no #000000, no #FFFFFF.`
- **In Minecraft**: works the same for items, blocks, armor layers and particles. Do not hue-shift textures that code will tint (grass, dyed leather); draw those in gray.
- **Overuse**: more than about 20 degrees per step reads as a rainbow. Under cool light (ice caves, moonlit sets) shadows may go warmer instead: the rule is relative, not fixed. Gray stone needs only a slight tint.

## Midtone saturation peak (orta tonda en yüksek doygunluk) `general`
- **Meaning**: the most vivid color sits near the middle of the ramp; the darkest and lightest shades are less saturated.
- **Changes**: color looks rich without neon. Replaces full saturation in every shade.
- **Prompt**: `Peak the saturation at the midtone (about 65-80% HSV), drop to 40-60% in the darkest shade and 15-35% in the lightest. Never pair maximum saturation with maximum brightness.`
- **In Minecraft**: saturated highlights next to vanilla blocks are what make a block look "modded".
- **Overuse**: draining the shadows completely gives gray mud. Vivid dark shades are right for lava, gems and stained glass.

## Limited palette (sınırlı palet) `general`
- **Meaning**: a deliberately small number of colors for the whole sprite.
- **Changes**: forces clear shapes and makes items look like one set. Replaces a new color for every detail.
- **Prompt**: `Whole item in 8 colors or fewer, including the outline. List the hex codes before drawing and count the colors in the finished PNG.`
- **In Minecraft**: 4-10 colors per item is the house guide in `minecraft-pixel-art`. A block may use a few more. In an image editor, indexed color mode enforces it.
- **Overuse**: two flat colors on a large block reads as plastic. Animated liquids need more.

## Shared colors (ortak renk, rampalar arası renk paylaşımı) `general`
- **Meaning**: ramps that borrow each other's shades, often the same darkest color or the same neutral midtone.
- **Changes**: parts look lit by the same light and the color count drops. Replaces separate, unrelated palettes glued together.
- **Prompt**: `Let the wood and metal ramps share their darkest shade, and reuse one warm gray as a midtone in both.`
- **In Minecraft**: pick one shared dark for the whole mod (for example a purple-brown `#2a1a24`) and use it in every item outline: the item tab becomes a family.
- **Overuse**: if gem and handle share their mid shades too, they merge.

## Accent color (vurgu rengi) `general`
- **Meaning**: one contrasting color used in very little area to mark the most important spot.
- **Changes**: gives the eye a place to land. Replaces two or three bright colors spread over the item.
- **Prompt**: `One accent hue only, 2-6 pixels on the whole 16x16 item, placed on the gem. Everything else stays in the two muted ramps.`
- **In Minecraft**: keep the accent in the same spot on every item of a set. On armor, the same few pixels on all four pieces.
- **Overuse**: an accent on every item of the mod is no longer an accent. Vanilla stone, dirt and sticks have none.

## Light source, top-left (ışık yönü, sol üstten ışık) `general`
- **Meaning**: one chosen direction the light comes from. Item art in the vanilla style uses the top-left.
- **Changes**: all items look lit by the same lamp. Replaces pillow shading and highlights placed at random.
- **Prompt**: `Light from the top-left only. Lightest shade on top and left edges, darkest on bottom and right edges, the same on every texture of the set.`
- **In Minecraft**: entity and armor textures differ: tops and fronts lighter, bottoms and backs darker, because the model turns. The game also darkens block sides by face direction on its own (model field `shade`), so do not paint a strong top-to-bottom shadow across a block side.
- **Overuse**: strong directional light on a block that gets random rotation makes the light jump from block to block.

## Planes (yüzeyler, düzlemler) `general`
- **Meaning**: the flat sides an object is made of; each side gets one main shade depending on how it faces the light.
- **Changes**: objects look solid. Replaces **pancake shading** (light on one side, dark on the other, whatever the shape) and smooth gradients.
- **Prompt**: `Break the ingot into planes: top face light, front face mid, right end dark, one flat shade each, hard edges between them. No shading inside a plane except 1-2 wear pixels.`
- **In Minecraft**: 3 planes are enough for most 16x16 items. Flat planes match a game made of cubes.
- **Overuse**: round things (apple, orb, coin rim) need a curved light and shadow edge, not three facets.

## Core shadow and terminator (öz gölge, ışık-gölge sınırı) `general`
- **Meaning**: the core shadow is the object's own dark side; the terminator is the line where light turns to shadow.
- **Changes**: a clear terminator that follows the form gives volume with 3 shades. Replaces a soft blend across the whole shape.
- **Prompt**: `Shade the orb with a hard, curved terminator from top-right to bottom-left. Light side 2 shades, core shadow 1-2 shades, no in-between rows.`
- **In Minecraft**: useful on fruit, orbs, slimes, potion bodies, helmets.
- **Overuse**: on flat plates and paper it invents a curve that is not there.

## Specular highlight (parlak nokta, yansıma noktası) `general`
- **Meaning**: the small, brightest spot where a shiny surface reflects the light.
- **Changes**: tells polished from matte in one or two pixels. Replaces white streaks and glows over the whole surface.
- **Prompt**: `One specular highlight: 1-2 pixels of the lightest ramp shade on the edge facing top-left, next to the light shade. Matte parts (wood, cloth, stone) get none.`
- **In Minecraft**: one of the few good uses of a single isolated pixel. Never put one on a tiling block: it repeats every 16 px as a dotted grid.
- **Overuse**: a sparkle on bread, stone or leather makes it look wet or plastic.

## Reflected light, bounce light (yansıyan ışık, sekme ışığı) `general`
- **Meaning**: a weak lighter area inside the shadow side, from light bouncing off the surroundings.
- **Changes**: dark sides stop looking like holes; gems look see-through without alpha. Replaces a black lower-right half.
- **Prompt**: `Add reflected light: 2-3 pixels, one step lighter than the core shadow, just inside the bottom-right outline. It must stay darker than the lit side.`
- **In Minecraft**: worth its pixels on gems, metal balls, bottles and large 32x items. On a 16x16 ingot skip it.
- **Overuse**: as bright as the lit side, it kills the light direction and becomes pillow shading reversed.

## Occlusion shadow, contact shadow (temas gölgesi) `general`
- **Meaning**: the thin dark line where two parts touch or overlap and little light gets in.
- **Changes**: parts sit on each other instead of floating. Replaces a full black outline around every part.
- **Prompt**: `Where the guard crosses the blade and where the band crosses the grip, put a 1 px occlusion shadow in the darker part's darkest shade, on the lower side only.`
- **In Minecraft**: good for straps on armor, bricks over mortar, bolts on a plate. The game adds its own ambient occlusion in block corners, so do not paint a dark ring around the block edge.
- **Overuse**: painted on all sides it is an inner outline.

## Rim light (kenar ışığı, kontur ışığı) `general`
- **Meaning**: a thin bright edge from a second light behind the object.
- **Changes**: separates dark objects from dark backgrounds. Replaces a colored glow halo around "void" items.
- **Prompt**: `Void dagger: near-black body, with a 1 px broken rim light in #6a4a9c on the top-left edge only, 5-7 pixels in total. No halo, no semi-transparent pixels.`
- **In Minecraft**: solves the "black item vanishes in the dark tooltip" problem.
- **Overuse**: on every item it is a recognisable AI look. Keep it for one dark material.
