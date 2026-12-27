# Shape, value and color

What the effect looks like in a single frozen frame. If a screenshot of the peak frame
does not read, more particles will not fix it.

## Silhouette
**TR:** siluet · `general`
- **Meaning:** The outer outline of the effect, as if filled with one flat color.
- **What it changes:** Fire, ice and void become different at a glance, without color. AI effects are usually the same round cloud in a new hue.
- **Prompt line:** `Each ability must be recognizable from its peak-frame silhouette in one flat color at 24x24 pixels.`
- **In Minecraft:** Fill the peak frame of each sprite with one color and compare them side by side before writing any code.
- **Overuse:** Tiny filler sparks need no special outline. Spend it on the hero sprite.

## Shape language
**TR:** biçim dili · `general`
- **Meaning:** Using one family of shapes with a meaning: sharp for fast and hostile, round for soft and helpful, square for solid.
- **What it changes:** A whole ability kit looks designed together. Replaces "each spell picks random particles".
- **Prompt line:** `Shape language for this school: long thin triangles that point along the motion. No circles anywhere.`
- **In Minecraft:** Write it once in the design notes and hold every sprite to it. Mojang's team on Minecraft Dungeons reused flipbooks for a shared "language of shapes" and steered away from clean circles and spheres.
- **Overuse:** One rule is enough. Three rules per school and nobody can follow them.

## Value contrast
**TR:** açık-koyu kontrastı (ton değeri) · `general`
- **Meaning:** The difference in brightness between parts, ignoring hue.
- **What it changes:** The strongest tool for pulling the eye. Fixes effects that vanish on snow or look like one glowing blob.
- **Prompt line:** `Value contrast: core near-white, body mid tone, rim dark. The effect must read in grayscale on snow and in a cave.`
- **In Minecraft:** Take a screenshot at noon on snow and at night, remove saturation and check that core, body and rim are still separate.
- **Overuse:** High contrast everywhere is the same as none. Leftover smoke should be low contrast.

## Value range (no pure black, no pure white)
**TR:** ton aralığı · `general`
- **Meaning:** Keeping the body of the effect in the middle tones and saving the extremes for one moment.
- **What it changes:** Leaves room for the flash to be brighter than the rest. AI palettes start at `#FFFFFF` and `#000000`.
- **Prompt line:** `Body colors between 25% and 80% brightness. The lightest color appears on the hit frame only, at most 2-4 pixels.`
- **In Minecraft:** Full-bright particles show their exact texture color, so a white body really is white. Check it with a shader pack too, where bright pixels can bloom.
- **Overuse:** Void or holy styles may go closer to an extreme, but then the rim must carry the contrast.

## Primary and secondary elements
**TR:** ana ve yan öğeler · `general`
- **Meaning:** The primary element carries the gameplay message. Secondary ones (embers, mist) only add flavor.
- **What it changes:** Gives the agent permission to make things weaker. Without it every layer is equally loud.
- **Prompt line:** `Primary: the slash arc. Secondary: 4 sparks and 1 puff, half the size, darker, lower saturation, and never in front of the arc.`
- **In Minecraft:** Primary is one hero sprite or an entity. Secondary uses `overrideLimiter = false`, so low particle settings remove the flavor first.
- **Overuse:** If the secondary layer is needed to understand the ability, it is primary. Move it.

## Focal point
**TR:** odak noktası · `general`
- **Meaning:** The one spot the player should look at.
- **What it changes:** Puts the detail and the brightest pixels in one place. Replaces evenly spread glitter.
- **Prompt line:** `Focal point is the blade tip. Brightest pixels and smallest details only there, the rest is simple.`
- **In Minecraft:** Usually the hit location, the projectile head or the caster's hand. Never the center of the screen, because the crosshair is there.
- **Overuse:** One per effect.

## Leading edge
**TR:** ön kenar, öncü uç · `general`
- **Meaning:** The front of a moving shape, drawn sharpest and brightest, with a softer, darker back.
- **What it changes:** Shows direction even in a still frame. AI projectiles are symmetrical balls that could be flying any way.
- **Prompt line:** `Leading edge: 1-pixel near-white rim at the front, body gets darker toward the back, tail broken into 2-3 loose pixels.`
- **In Minecraft:** The sprite must then be turned along its velocity. See "Facing mode" in `rendering.md`.
- **Overuse:** Pointless on effects that do not travel.

## Visual hierarchy (scale of importance)
**TR:** görsel hiyerarşi · `general`
- **Meaning:** Loudness follows importance: damage, stun length, how hard it is to dodge.
- **What it changes:** Basic attacks get quieter, so the ultimate can feel big. AI makes every ability equally epic.
- **Prompt line:** `Hierarchy: basic attack 5 particles, no shake. Skill 15, no shake. Ultimate 35, one shake, one screen effect.`
- **In Minecraft:** Keep these budgets as constants in one class so new abilities are compared with the old ones.
- **Overuse:** A boss warning may be louder than its damage, because warning is its job.

## Saturation range
**TR:** doygunluk aralığı · `general`
- **Meaning:** Effects may be more saturated than the world, but only at their peak.
- **What it changes:** Color becomes an event. Replaces neon everything, all the time.
- **Prompt line:** `Saturation peaks on the climax frames, drops about a third in the last frames.`
- **In Minecraft:** Compare with the block palette next to it. If wool looks gray beside your spark, it is too much.
- **Overuse:** Washed-out effects look like a bug. Keep the peak strong.

## Dominant color and accent
**TR:** baskın renk ve vurgu rengi · `general`
- **Meaning:** One color family covers most of the effect, a second appears in small amounts.
- **What it changes:** Replaces both the single-hue effect and the rainbow.
- **Prompt line:** `Dominant: rust orange ramp, about 85% of pixels. Accent: desaturated teal, only in 2 sparks.`
- **In Minecraft:** Players already read green as healing, light blue as frost, red-orange as fire. Break that only on purpose.
- **Overuse:** Two accents compete with each other.

## Color ramp over life
**TR:** ömür boyunca renk rampası · `general`
- **Meaning:** The colors a piece passes through as it cools, dries or dies.
- **What it changes:** Fire goes near-white, yellow, orange, dark red, soot. AI keeps one color and lowers the alpha.
- **Prompt line:** `Ramp by frame: #FFF1C2, #FFB13D, #D9541E, #7A2618, #3A2A28. Stepped, one color set per frame.`
- **In Minecraft:** Paint it into the frames. For tinted grayscale sprites, call `setColor` in steps inside `tick()`. Ramp building: `minecraft-terms-textures`.
- **Overuse:** Not for magic that should feel constant, like a ward or a status mark.

## Asymmetry
**TR:** asimetri · `general`
- **Meaning:** Left and right, or opposite spokes, are deliberately different.
- **What it changes:** One of the fastest fixes for the generated look. Effects artists also avoid parallel lines and evenly repeated marks for the same reason.
- **Prompt line:** `Asymmetric burst: 7 spikes with different lengths (3 to 8 px) and uneven gaps, one side clearly heavier.`
- **In Minecraft:** Draw it into the sprite. Two or three variants plus a random mirrored quad hide repeats.
- **Overuse:** Runes, machines and holy seals may be symmetrical. Break one or two pixels instead.

## Big, medium, small
**TR:** büyük, orta, küçük · `general`
- **Meaning:** Three clearly different sizes in one effect, with unequal counts.
- **What it changes:** Depth and scale. Replaces 40 particles of the same size.
- **Prompt line:** `1 big (quadSize 0.9), 3 medium (0.3), 7 small (0.1).`
- **In Minecraft:** Use separate sprites for each size. Stretching one 8x8 sprite to all three breaks pixel density.
- **Overuse:** A tiny effect such as a pickup glint needs only one or two sizes.

## Negative space
**TR:** boşluk (negatif alan) · `general`
- **Meaning:** The empty area inside and around the shapes.
- **What it changes:** The target stays visible and the force direction is easier to read. AI fills the whole volume.
- **Prompt line:** `Keep at least half of the effect's area empty. The hit mob's face and body must stay visible at the peak.`
- **In Minecraft:** Spawn on a ring or a side of the target instead of inside its body, and leave holes in the sprite with full transparency.
- **Overuse:** Too thin and it disappears at 15 blocks. Test at that range.

## Pixel density (texel density)
**TR:** piksel yoğunluğu · `general`
- **Meaning:** How many texture pixels cover one block.
- **What it changes:** The effect belongs to the world. Mojang's Dungeons team matched effect pixels to the environment for this reason. AI mixes a 128x128 glow with 16x16 blocks.
- **Prompt line:** `Pixel density 16 px per block: a 1-block ring is 16x16, a 2-block ring is 32x32. No scaling that makes pixels bigger or smaller than block pixels by more than half.`
- **In Minecraft:** A particle quad is about `2 * quadSize` blocks wide, so 16x16 at `quadSize` 0.5 matches blocks exactly.
- **Overuse:** Small sparks break this rule in vanilla too (8x8 at 0.1-0.2). It matters for hero sprites, decals and beams.

## Visual noise
**TR:** görsel gürültü · `general`
- **Meaning:** Fine detail or overlapping pieces that carry no information.
- **What it changes:** Naming it makes the agent remove things. Riot's effect updates include taking unneeded fine texture detail out.
- **Prompt line:** `Noise pass: remove every particle type whose absence nobody would notice. No single stray pixels inside the sprite.`
- **In Minecraft:** Turn particle types off one by one with a debug flag. If the ability still reads, delete that type.
- **Overuse:** A completely clean effect can feel like UI. Keep one organic layer.
