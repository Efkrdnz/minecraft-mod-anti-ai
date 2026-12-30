# All terms

781 terms in 10 areas, with a short meaning. The link opens the file with the
full entry: what the term changes, a ready prompt line with numbers, the
Minecraft side per loader, and when the term makes things worse.

Made by `tools/make_term_index.py` from the skills. Edit the entries, not this file.

- [Visual effects](#visual-effects) (75)
- [Textures and pixel art](#textures-and-pixel-art) (80)
- [Animation](#animation) (75)
- [Models, light and rendering](#models-light-and-rendering) (71)
- [GUI and HUD](#gui-and-hud) (67)
- [Combat and game feel](#combat-and-game-feel) (73)
- [Sound](#sound) (80)
- [World generation and building](#world-generation-and-building) (106)
- [Mobs and bosses](#mobs-and-bosses) (78)
- [Game systems and code](#game-systems-and-code) (76)

## Visual effects

Skill: [`minecraft-terms-vfx`](../skills/minecraft-terms-vfx/SKILL.md)

| Term | Meaning |
|---|---|
| [Projectile kit (cast, projectile, hit)](../skills/minecraft-terms-vfx/references/ability-parts.md) | A ranged ability is three effects: one at the hand, one in the air, one on contact. |
| [Muzzle flash (cast flash)](../skills/minecraft-terms-vfx/references/ability-parts.md) | A flash of 1-3 ticks where the shot leaves. |
| [Trail (ribbon)](../skills/minecraft-terms-vfx/references/ability-parts.md) | What a moving thing leaves behind. |
| [Tracer](../skills/minecraft-terms-vfx/references/ability-parts.md) | A thin, very short streak that shows the path of something too fast to see. |
| [Beam (start cap, body, end cap)](../skills/minecraft-terms-vfx/references/ability-parts.md) | A connected strip between two points, with its own art at each end. |
| [Hit spark](../skills/minecraft-terms-vfx/references/ability-parts.md) | The small sharp burst at the exact contact point of a melee or projectile hit. |
| [Shockwave](../skills/minecraft-terms-vfx/references/ability-parts.md) | A thin ring that races outward from a blast and shows its reach. |
| [Debris](../skills/minecraft-terms-vfx/references/ability-parts.md) | Solid pieces thrown out by an impact. |
| [Decal (scorch, crack, stain)](../skills/minecraft-terms-vfx/references/ability-parts.md) | A flat mark left on a surface after the event. |
| [Telegraph (danger indicator)](../skills/minecraft-terms-vfx/references/ability-parts.md) | A signal of where and when an attack will land. |
| [Hitbox-accurate effect](../skills/minecraft-terms-vfx/references/ability-parts.md) | The visible edge of the effect is the edge of the damage. |
| [Aura (sustained effect)](../skills/minecraft-terms-vfx/references/ability-parts.md) | A quiet effect that shows a state for as long as it lasts, with a clear start and end. |
| [Afterimage](../skills/minecraft-terms-vfx/references/ability-parts.md) | Fading copies of the body left along a fast path. |
| [Lingering effect](../skills/minecraft-terms-vfx/references/ability-parts.md) | A small part that outlives the event, such as embers or thin smoke. |
| [Burst and spawn rate](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | A burst releases a set number at once. |
| [Emitter shape](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | The area where particles are born: point, box, disc, ring edge or the entity's own box. |
| [Attach point (socket)](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | The exact place on a model an effect is tied to, such as the blade tip or palm. |
| [Random variance](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Small random differences in lifetime, size, speed and start frame. |
| [Sprite variants](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Several drawings of the same thing, one picked at random per particle. |
| [Particle lifetime](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | How many ticks a particle lives. |
| [Drag (air resistance)](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Speed lost every tick, so fast things stop quickly. |
| [Gravity and buoyancy](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Constant pull down for heavy things, gentle push up for hot or light things. |
| [Directional emission](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Particles leave inside a cone around a direction instead of in all directions. |
| [Inherited velocity](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Particles start with part of the speed of the thing that made them. |
| [Attractor (converging motion)](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | A point that pulls particles in. |
| [Sub-emitter (secondary particles)](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | A particle or projectile that releases smaller particles of its own. |
| [Bounce and collision](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Particles hit blocks and lose energy on each bounce (coefficient of restitution). |
| [Local space and world space](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | Local particles move with their owner. |
| [Material response (block particles)](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | The effect uses the block that was hit: dirt gives dirt, planks give splinters. |
| [Particle budget](../skills/minecraft-terms-vfx/references/emitters-and-motion.md) | A fixed limit per event and per tick, agreed before building. |
| [Flipbook (sprite sheet animation)](../skills/minecraft-terms-vfx/references/rendering.md) | A short sequence of drawn frames played over the particle's life. |
| [Billboard](../skills/minecraft-terms-vfx/references/rendering.md) | A flat quad that always turns toward the camera. |
| [Facing mode (velocity-aligned, vertical, flat)](../skills/minecraft-terms-vfx/references/rendering.md) | The rule for how the quad is turned: to the camera, around the vertical axis only, along its own motion, or flat on a surface. |
| [Cutout, translucent, additive](../skills/minecraft-terms-vfx/references/rendering.md) | Three ways to draw transparent pixels: fully on or off, mixed with the background, or added to it as light. |
| [Emissive (full-bright) and world-lit](../skills/minecraft-terms-vfx/references/rendering.md) | Emissive pixels ignore darkness. |
| [Alpha erosion (dissolve)](../skills/minecraft-terms-vfx/references/rendering.md) | The shape is eaten away from thin parts to thick parts instead of turning see-through. |
| [Scrolling texture (UV scroll)](../skills/minecraft-terms-vfx/references/rendering.md) | The picture slides along a still surface. |
| [Overdraw (fill rate)](../skills/minecraft-terms-vfx/references/rendering.md) | The same screen pixel painted many times by stacked transparent quads. |
| [Sorting](../skills/minecraft-terms-vfx/references/rendering.md) | The order in which transparent things are drawn. |
| [Culling bounds](../skills/minecraft-terms-vfx/references/rendering.md) | The box the game uses to decide whether something is on screen. |
| [Particle limiter](../skills/minecraft-terms-vfx/references/rendering.md) | The flag that decides whether a particle ignores the player's Particles setting (All, Decreased, Minimal) and the usual distance limit. |
| [Screen overlay (vignette)](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | A texture over the whole view, usually only at the edges. |
| [Screen flash](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | The whole view changes color for a moment. |
| [Flash threshold (photosensitivity)](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | The limit above which flashing can trigger seizures. |
| [Gameplay clarity (readability)](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | A player can tell what happened, who did it and what to do next. |
| [Clutter in first person](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | Effects that cover the crosshair or the player's own view. |
| [Background test](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | Looking at one effect against the brightest and darkest places it will be used in. |
| [Effect vocabulary (consistent codes)](../skills/minecraft-terms-vfx/references/screen-and-readability.md) | The same look always means the same thing across the mod. |
| [Silhouette](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The outer outline of the effect, as if filled with one flat color. |
| [Shape language](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Using one family of shapes with a meaning: sharp for fast and hostile, round for soft and helpful, square for solid. |
| [Value contrast](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The difference in brightness between parts, ignoring hue. |
| [Value range (no pure black, no pure white)](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Keeping the body of the effect in the middle tones and saving the extremes for one moment. |
| [Primary and secondary elements](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The primary element carries the gameplay message. |
| [Focal point](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The one spot the player should look at. |
| [Leading edge](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The front of a moving shape, drawn sharpest and brightest, with a softer, darker back. |
| [Visual hierarchy (scale of importance)](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Loudness follows importance: damage, stun length, how hard it is to dodge. |
| [Saturation range](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Effects may be more saturated than the world, but only at their peak. |
| [Dominant color and accent](../skills/minecraft-terms-vfx/references/shape-and-color.md) | One color family covers most of the effect, a second appears in small amounts. |
| [Color ramp over life](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The colors a piece passes through as it cools, dries or dies. |
| [Asymmetry](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Left and right, or opposite spokes, are deliberately different. |
| [Big, medium, small](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Three clearly different sizes in one effect, with unequal counts. |
| [Negative space](../skills/minecraft-terms-vfx/references/shape-and-color.md) | The empty area inside and around the shapes. |
| [Pixel density (texel density)](../skills/minecraft-terms-vfx/references/shape-and-color.md) | How many texture pixels cover one block. |
| [Visual noise](../skills/minecraft-terms-vfx/references/shape-and-color.md) | Fine detail or overlapping pieces that carry no information. |
| [Anticipation (wind-up)](../skills/minecraft-terms-vfx/references/timing.md) | The short build-up before the main event that tells the eye where to look. |
| [Climax (impact, pop)](../skills/minecraft-terms-vfx/references/timing.md) | The one moment where the effect is at its biggest, brightest and most contrasting. |
| [Dissipation (fall-off, follow-through)](../skills/minecraft-terms-vfx/references/timing.md) | How the effect breaks up and leaves after the peak. |
| [Hit frame](../skills/minecraft-terms-vfx/references/timing.md) | A very fast flash that confirms contact, around 0.1 s. |
| [Frame hold (exposure)](../skills/minecraft-terms-vfx/references/timing.md) | Showing some frames longer than others. |
| [Fast in, slow out (ease-out)](../skills/minecraft-terms-vfx/references/timing.md) | Most of the change happens at the start, then it slows into its final state. |
| [Stepped animation (on twos)](../skills/minecraft-terms-vfx/references/timing.md) | The picture changes only every second tick or so, with no in-between blending. |
| [Staggered start (offset timing)](../skills/minecraft-terms-vfx/references/timing.md) | Parts of the effect start a few ticks apart instead of together. |
| [Rhythm (three sizes, three speeds, three rhythms)](../skills/minecraft-terms-vfx/references/timing.md) | Mixing short, medium and long pulses instead of one steady beat. |
| [Motion tiling](../skills/minecraft-terms-vfx/references/timing.md) | The fault where a short loop repeats so clearly that you notice the loop, not the effect. |
| [Block-in (blockout pass)](../skills/minecraft-terms-vfx/references/timing.md) | Building the effect with plain shapes first, to settle timing and size before drawing. |

## Textures and pixel art

Skill: [`minecraft-terms-textures`](../skills/minecraft-terms-textures/SKILL.md)

| Term | Meaning |
|---|---|
| [Box UV continuity](../skills/minecraft-terms-textures/references/armor-and-animation.md) | lines painted on one side of a cube go on at the same height on the next side. |
| [Value blocks, squint test](../skills/minecraft-terms-textures/references/armor-and-animation.md) | the big light and dark areas left when you squint or view from far away. |
| [Trim-friendly area](../skills/minecraft-terms-textures/references/armor-and-animation.md) | quiet parts of the armor where a vanilla trim pattern can be seen. |
| [Palette swap](../skills/minecraft-terms-textures/references/armor-and-animation.md) | exchanging each color of a finished drawing for one from another palette, shade by shade. |
| [Paletted permutations](../skills/minecraft-terms-textures/references/armor-and-animation.md) | the game builds sprites itself from one key-colored texture plus small palette images. |
| [Dyeable layer](../skills/minecraft-terms-textures/references/armor-and-animation.md) | the light-gray part of armor that takes the dye color, with a second layer for parts that keep theirs. |
| [Flipbook animation, .mcmeta](../skills/minecraft-terms-textures/references/armor-and-animation.md) | frames stacked in one PNG, played by an `animation` block in `<name>.png.mcmeta`. |
| [Frame hold and ping-pong loop](../skills/minecraft-terms-textures/references/armor-and-animation.md) | some frames stay longer than others; ping-pong plays the frames forward and then back (0, 1, 2, 1). |
| [Interpolation](../skills/minecraft-terms-textures/references/armor-and-animation.md) | the game blends from one frame to the next. |
| [Placeholder art, programmer art](../skills/minecraft-terms-textures/references/armor-and-animation.md) | art made only so the game can be tested. |
| [Seamless tiling](../skills/minecraft-terms-textures/references/blocks.md) | column 15 continues in column 0 and row 15 in row 0, with no visible join (**seam**). |
| [Tiling artifact, repeat](../skills/minecraft-terms-textures/references/blocks.md) | a feature that stands out, so its repeat shows as a pattern even though the edges fit. |
| [Visual hierarchy: filler, trim, hero](../skills/minecraft-terms-textures/references/blocks.md) | filler blocks cover area, trim blocks edge it, hero blocks are placed once. |
| [Random variants, weighted](../skills/minecraft-terms-textures/references/blocks.md) | several models for one block state; the game picks one by position, using weights. |
| [Random rotation and mirroring](../skills/minecraft-terms-textures/references/blocks.md) | the same texture turned by 90 or 180 degrees, or flipped, as free variants. |
| [Running bond](../skills/minecraft-terms-textures/references/blocks.md) | brick courses in which each row is offset by half a brick. |
| [Face roles](../skills/minecraft-terms-textures/references/blocks.md) | each side of the block has its own job: top is worked on, front faces the player, sides show construction. |
| [Host rock match](../skills/minecraft-terms-textures/references/blocks.md) | the ore's background has the same value, contrast and structure as the rock around it. |
| [Connected textures, CTM](../skills/minecraft-terms-textures/references/blocks.md) | a block changes its texture depending on equal neighbours, so frames run around the whole group. |
| [Continuous texture](../skills/minecraft-terms-textures/references/blocks.md) | one larger picture spread over a grid of blocks, for example 2x2. |
| [Overlay and transition](../skills/minecraft-terms-textures/references/blocks.md) | a partly transparent texture laid over the base, so one material grows over another. |
| [Biome tint](../skills/minecraft-terms-textures/references/blocks.md) | a gray texture multiplied by the biome's grass or foliage color. |
| [Mipmaps and alpha bleed](../skills/minecraft-terms-textures/references/blocks.md) | mipmaps are smaller copies used at a distance. |
| [Random offset](../skills/minecraft-terms-textures/references/blocks.md) | the game shifts each plant a little inside its block. |
| [Value](../skills/minecraft-terms-textures/references/color-and-light.md) | how light or dark a color is, apart from its hue. |
| [Value contrast](../skills/minecraft-terms-textures/references/color-and-light.md) | the size of the value jump between neighbouring shades or areas. |
| [Color ramp](../skills/minecraft-terms-textures/references/color-and-light.md) | the ordered set of shades of one material, dark to light. |
| [Hue shifting](../skills/minecraft-terms-textures/references/color-and-light.md) | the hue moves as the ramp gets lighter, usually shadows toward blue or purple and lights toward yellow. |
| [Midtone saturation peak](../skills/minecraft-terms-textures/references/color-and-light.md) | the most vivid color sits near the middle of the ramp; the darkest and lightest shades are less saturated. |
| [Limited palette](../skills/minecraft-terms-textures/references/color-and-light.md) | a deliberately small number of colors for the whole sprite. |
| [Shared colors](../skills/minecraft-terms-textures/references/color-and-light.md) | ramps that borrow each other's shades, often the same darkest color or the same neutral midtone. |
| [Accent color](../skills/minecraft-terms-textures/references/color-and-light.md) | one contrasting color used in very little area to mark the most important spot. |
| [Light source, top-left](../skills/minecraft-terms-textures/references/color-and-light.md) | one chosen direction the light comes from. |
| [Planes](../skills/minecraft-terms-textures/references/color-and-light.md) | the flat sides an object is made of; each side gets one main shade depending on how it faces the light. |
| [Core shadow and terminator](../skills/minecraft-terms-textures/references/color-and-light.md) | the core shadow is the object's own dark side; the terminator is the line where light turns to shadow. |
| [Specular highlight](../skills/minecraft-terms-textures/references/color-and-light.md) | the small, brightest spot where a shiny surface reflects the light. |
| [Reflected light, bounce light](../skills/minecraft-terms-textures/references/color-and-light.md) | a weak lighter area inside the shadow side, from light bouncing off the surroundings. |
| [Occlusion shadow, contact shadow](../skills/minecraft-terms-textures/references/color-and-light.md) | the thin dark line where two parts touch or overlap and little light gets in. |
| [Rim light](../skills/minecraft-terms-textures/references/color-and-light.md) | a thin bright edge from a second light behind the object. |
| [Silhouette](../skills/minecraft-terms-textures/references/items.md) | the item's outer shape filled with one color. |
| [Readability at 1x](../skills/minecraft-terms-textures/references/items.md) | how fast the item is recognised at real size, not zoomed in. |
| [Diagonal composition](../skills/minecraft-terms-textures/references/items.md) | long items run from bottom-left (handle) to top-right (head or tip). |
| [Visual weight](../skills/minecraft-terms-textures/references/items.md) | how heavy an item or one of its sides feels, from its area and darkness. |
| [Exaggeration](../skills/minecraft-terms-textures/references/items.md) | drawing the important part larger than real life. |
| [Focal point](../skills/minecraft-terms-textures/references/items.md) | the one place with the highest contrast and most detail. |
| [Shared skeleton, base sprite](../skills/minecraft-terms-textures/references/items.md) | one base drawing used by a whole family, with the same angle, length, grip and guard position. |
| [Material tier progression](../skills/minecraft-terms-textures/references/items.md) | each tier looks more valuable through value, contrast and small shape upgrades. |
| [Design motif](../skills/minecraft-terms-textures/references/items.md) | one small repeated element (a notch, stripe, rivet pair, leaf) that marks everything in a set or mod. |
| [Tint layer, grayscale layer](../skills/minecraft-terms-textures/references/items.md) | a gray texture that the game multiplies by a color set in code. |
| [State variants](../skills/minecraft-terms-textures/references/items.md) | small changes to the drawing for each state of the item: charged, empty, pulling, broken. |
| [Material read](../skills/minecraft-terms-textures/references/materials.md) | whether a viewer can name the material without the item's name. |
| [Matte and specular](../skills/minecraft-terms-textures/references/materials.md) | matte surfaces scatter light: low contrast, no glint. |
| [Facets](../skills/minecraft-terms-textures/references/materials.md) | the flat cut faces of a gem, each with one shade. |
| [Wood grain](../skills/minecraft-terms-textures/references/materials.md) | streaks along the length of the wood, sometimes bending around a knot. |
| [Strata](../skills/minecraft-terms-textures/references/materials.md) | horizontal layers in rock. |
| [Weave and folds](../skills/minecraft-terms-textures/references/materials.md) | weave is the over-under thread pattern of cloth; folds are the soft ridges where it hangs. |
| [Edge highlight](../skills/minecraft-terms-textures/references/materials.md) | a lighter line on the edges that face the light. |
| [Edge wear](../skills/minecraft-terms-textures/references/materials.md) | chips, scratches and rubbed spots where hands, feet or blows touch the object. |
| [Patina](../skills/minecraft-terms-textures/references/materials.md) | the surface change of old metal: green on copper, dark on silver, rust on iron. |
| [Seams, rivets, panel lines](../skills/minecraft-terms-textures/references/materials.md) | the marks of how a thing was put together. |
| [Bevel](../skills/minecraft-terms-textures/references/materials.md) | a slanted edge drawn as light on the top and left and dark on the bottom and right. |
| [Translucency cues](../skills/minecraft-terms-textures/references/materials.md) | tricks that make something look see-through while the pixels stay opaque: light on the far side, a visible back edge, content seen inside. |
| [Pixel cluster](../skills/minecraft-terms-textures/references/pixel-craft.md) | a group of touching pixels of one color that forms a small flat shape. |
| [Orphan pixel](../skills/minecraft-terms-textures/references/pixel-craft.md) | a single pixel with no neighbour of its own color. |
| [Noise](../skills/minecraft-terms-textures/references/pixel-craft.md) | pixels that carry no information, usually random light and dark specks. |
| [Pixel-perfect line](../skills/minecraft-terms-textures/references/pixel-craft.md) | a 1 px line with even steps and no extra corner pixels. |
| [Jaggies](../skills/minecraft-terms-textures/references/pixel-craft.md) | stair steps that break the flow of a line or curve because one run is too long, too short or out of place. |
| [Doubles](../skills/minecraft-terms-textures/references/pixel-craft.md) | extra pixels at the corners of a line that make it 2 px thick there. |
| [Banding](../skills/minecraft-terms-textures/references/pixel-craft.md) | rows of shades that line up along each other, so the same step runs beside an edge again and again and the pixel grid shows. |
| [Pillow shading](../skills/minecraft-terms-textures/references/pixel-craft.md) | dark all around the edge and light in the middle, with no light direction. |
| [Anti-aliasing, manual](../skills/minecraft-terms-textures/references/pixel-craft.md) | placing a few in-between pixels by hand to soften a step inside the sprite. |
| [Colored outline](../skills/minecraft-terms-textures/references/pixel-craft.md) | the outline uses the darkest shade of the material beside it instead of black. |
| [Selective outlining, selout](../skills/minecraft-terms-textures/references/pixel-craft.md) | the outline changes along the edge. |
| [Broken outline, lost edge](../skills/minecraft-terms-textures/references/pixel-craft.md) | the outline stops for a pixel or two where the light is strongest or two parts merge. |
| [Dithering](../skills/minecraft-terms-textures/references/pixel-craft.md) | mixing two colors in a pattern to suggest a third. |
| [Directional dithering](../skills/minecraft-terms-textures/references/pixel-craft.md) | a rough border made of short runs in one direction instead of a checkerboard. |
| [Negative space, rest area](../skills/minecraft-terms-textures/references/pixel-craft.md) | parts left flat on purpose so the detailed parts can be seen. |
| [False lines, tangents](../skills/minecraft-terms-textures/references/pixel-craft.md) | separate edges that happen to line up and read as one long line. |
| [Mixels](../skills/minecraft-terms-textures/references/pixel-craft.md) | pixels of different sizes in one picture or one scene. |
| [Hard alpha](../skills/minecraft-terms-textures/references/pixel-craft.md) | every pixel is fully opaque or fully transparent. |

## Animation

Skill: [`minecraft-terms-animation`](../skills/minecraft-terms-animation/SKILL.md)

| Term | Meaning |
|---|---|
| [Animation pop](../skills/minecraft-terms-animation/references/blending-and-states.md) | a visible jump between two poses because nothing blends them. |
| [Cross-fade (blend time)](../skills/minecraft-terms-animation/references/blending-and-states.md) | one animation fades out while the next fades in. |
| [Animation state machine](../skills/minecraft-terms-animation/references/blending-and-states.md) | a list of states (idle, walk, attack, hurt) and rules for moving between them. |
| [Animation controller](../skills/minecraft-terms-animation/references/blending-and-states.md) | the object that plays one clip at a time on a model. |
| [Priority](../skills/minecraft-terms-animation/references/blending-and-states.md) | which animation wins when two want the same bone. |
| [Layering and bone mask](../skills/minecraft-terms-animation/references/blending-and-states.md) | different clips play on different body parts. |
| [Additive animation](../skills/minecraft-terms-animation/references/blending-and-states.md) | the clip is added on top of the current pose instead of replacing it: breathing over aiming, a flinch over walking. |
| [One-shot and trigger](../skills/minecraft-terms-animation/references/blending-and-states.md) | a clip that plays once because something happened, then gives control back. |
| [Hold on last frame](../skills/minecraft-terms-animation/references/blending-and-states.md) | the clip ends and its last pose stays until something else plays. |
| [Rest pose (bind pose)](../skills/minecraft-terms-animation/references/blending-and-states.md) | the model with no animation. |
| [In-place and root motion](../skills/minecraft-terms-animation/references/blending-and-states.md) | in-place: the clip stays on the spot and code moves the entity. |
| [Animation event keyframe](../skills/minecraft-terms-animation/references/blending-and-states.md) | a marker on the timeline that fires a sound, particle or code at that exact frame. |
| [Interruptible recovery](../skills/minecraft-terms-animation/references/blending-and-states.md) | a marked tick from which new input or movement may cut the clip. |
| [Procedural animation](../skills/minecraft-terms-animation/references/blending-and-states.md) | code computes the pose from what is happening now: speed, target, slope, health. |
| [Spring (damped follow)](../skills/minecraft-terms-animation/references/blending-and-states.md) | a value chases a target with some speed of its own, may pass it, and calms down. |
| [Inverse kinematics (IK)](../skills/minecraft-terms-animation/references/blending-and-states.md) | you give the position of the hand or foot, and the joints above it are solved. |
| [Mirroring](../skills/minecraft-terms-animation/references/blending-and-states.md) | play the clip with left and right swapped. |
| [Breathing idle](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the smallest loop that shows a creature is alive while it does nothing. |
| [Idle variation (idle break)](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | a short extra clip that plays now and then on top of the base idle: ear flick, scratch, look around. |
| [Seamless loop](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the end runs into the start with no jump in pose or in speed. |
| [Phase offset](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the same wave, started later on another part or another entity. |
| [Contact, down, passing, up](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the four poses of half a walk cycle. |
| [Foot sliding](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | a planted foot that moves over the ground. |
| [Stride length](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the ground covered by one full cycle. |
| [Speed-driven walk](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | playback position and size come from how the entity moves, so the walk fades in, speeds up and stops with it. |
| [Gait](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the order in which the feet land. |
| [Counter-rotation](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | one part turns against another to keep balance: shoulders against hips, head against torso. |
| [Lean and banking](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the body tilts into acceleration and into turns. |
| [Take-off and landing](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the poses that link ground and air: push off, stretch, reach for the ground, absorb. |
| [Look-at with lag](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | the eyes or head arrive first, the body follows later. |
| [Follow-the-leader chain](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | each segment repeats what the one before it did, a little later. |
| [Amplitude and frequency](../skills/minecraft-terms-animation/references/loops-and-locomotion.md) | how far a wave moves, and how often per second. |
| [Partial tick](../skills/minecraft-terms-animation/references/minecraft-tools.md) | how far we are between two game ticks, 0 to 1. |
| [Tick grid (snapping)](../skills/minecraft-terms-animation/references/minecraft-tools.md) | keyframes sit on multiples of 0.05 s, one game tick. |
| [Catmull-Rom (smooth)](../skills/minecraft-terms-animation/references/minecraft-tools.md) | a curve that passes through every key and rounds the corners, using the neighbours on both sides. |
| [Step, linear, bezier](../skills/minecraft-terms-animation/references/minecraft-tools.md) | step holds until the next key, linear moves at constant speed, bezier follows handles you drag. |
| [AnimationDefinition and KeyframeAnimations](../skills/minecraft-terms-animation/references/minecraft-tools.md) | Mojang's own keyframe system in Java code, used by the Warden, Frog, Camel, Sniffer, Breeze, Armadillo and (since 1.20.3) the Bat. |
| [AnimationState](../skills/minecraft-terms-animation/references/minecraft-tools.md) | a small stopwatch on the entity that says whether a vanilla clip runs and since when. |
| [Molang](../skills/minecraft-terms-animation/references/minecraft-tools.md) | a small formula language inside the animation file. |
| [GeckoLib RawAnimation and default names](../skills/minecraft-terms-animation/references/minecraft-tools.md) | the list of clips a controller plays in order, and the naming scheme GeckoLib's helpers expect. |
| [PlayerAnimator and Player Animation Library](../skills/minecraft-terms-animation/references/minecraft-tools.md) | two libraries that play keyframe clips on the vanilla player without replacing its model. |
| [First-person mode](../skills/minecraft-terms-animation/references/minecraft-tools.md) | what the player sees of their own clip in first person. |
| [Hand transform (viewmodel animation)](../skills/minecraft-terms-animation/references/minecraft-tools.md) | moving the held item and arm on the player's own screen. |
| [Arm pose](../skills/minecraft-terms-animation/references/minecraft-tools.md) | how a humanoid holds its arms with a given item, for as long as it is held or used. |
| [Swing](../skills/minecraft-terms-animation/references/minecraft-tools.md) | vanilla's basic hit animation, 6 ticks long. |
| [Re-equip animation](../skills/minecraft-terms-animation/references/minecraft-tools.md) | the item dips and rises when the game thinks you hold something new. |
| [Pivot point](../skills/minecraft-terms-animation/references/minecraft-tools.md) | the point a bone turns around: shoulder, hip, hinge. |
| [Root bone and helper bone](../skills/minecraft-terms-animation/references/minecraft-tools.md) | one parent for the whole model, and empty bones that exist only to be animated. |
| [Texture animation (frametime)](../skills/minecraft-terms-animation/references/minecraft-tools.md) | the block or item texture itself has frames, listed in a `.mcmeta` file. |
| [Block entity animation](../skills/minecraft-terms-animation/references/minecraft-tools.md) | moving parts of a block, drawn by a renderer because a baked model cannot move. |
| [Display entity interpolation](../skills/minecraft-terms-animation/references/minecraft-tools.md) | item, block and text display entities can glide to a new transformation by themselves. |
| [Anticipation](../skills/minecraft-terms-animation/references/poses-and-timing.md) | a small move in the opposite direction that prepares the main action. |
| [Fast action, few frames](../skills/minecraft-terms-animation/references/poses-and-timing.md) | the main move takes the fewest frames of the whole clip. |
| [Follow-through](../skills/minecraft-terms-animation/references/poses-and-timing.md) | the body does not stop where the hit happens. |
| [Overlapping action](../skills/minecraft-terms-animation/references/poses-and-timing.md) | body parts start and stop at different times. |
| [Drag](../skills/minecraft-terms-animation/references/poses-and-timing.md) | loose parts trail behind the part that pulls them: tail, ears, cape, chain, hanging lantern. |
| [Overshoot and settle](../skills/minecraft-terms-animation/references/poses-and-timing.md) | a part goes slightly past its final pose, then comes back and rests. |
| [Key pose](../skills/minecraft-terms-animation/references/poses-and-timing.md) | one of the few poses that tell the story of the move. |
| [Pose to pose and blocking](../skills/minecraft-terms-animation/references/poses-and-timing.md) | set the main poses with no smoothing, check the timing, and only then fill in between. |
| [Breakdown pose](../skills/minecraft-terms-animation/references/poses-and-timing.md) | the pose between two key poses that decides which path the move takes and which end it stays closer to. |
| [Hold](../skills/minecraft-terms-animation/references/poses-and-timing.md) | the pose stays for a few frames so the eye can read it. |
| [Moving hold](../skills/minecraft-terms-animation/references/poses-and-timing.md) | a pose that is held but still drifts a little, so the character does not look switched off. |
| [Easing (slow in, slow out)](../skills/minecraft-terms-animation/references/poses-and-timing.md) | how speed changes inside a move. |
| [Spacing](../skills/minecraft-terms-animation/references/poses-and-timing.md) | how far a part travels on each frame. |
| [Weight](../skills/minecraft-terms-animation/references/poses-and-timing.md) | how heavy something looks, shown by how long it takes to start and stop. |
| [Weight shift, center of mass](../skills/minecraft-terms-animation/references/poses-and-timing.md) | before a foot can lift, the body moves over the other foot. |
| [Lead with the hips](../skills/minecraft-terms-animation/references/poses-and-timing.md) | power starts at the pelvis and travels out: hips, chest, shoulder, hand. |
| [Line of action](../skills/minecraft-terms-animation/references/poses-and-timing.md) | one imaginary curve through the whole body that shows where the force goes. |
| [Silhouette](../skills/minecraft-terms-animation/references/poses-and-timing.md) | the outline of the pose, filled with one color. |
| [Twinning](../skills/minecraft-terms-animation/references/poses-and-timing.md) | both sides of the body doing the same thing at the same time. |
| [Arcs](../skills/minecraft-terms-animation/references/poses-and-timing.md) | living limbs travel along curves, not straight lines. |
| [Squash and stretch](../skills/minecraft-terms-animation/references/poses-and-timing.md) | a soft thing flattens on impact and lengthens when it moves fast, keeping its volume. |
| [Secondary action](../skills/minecraft-terms-animation/references/poses-and-timing.md) | a small extra action that supports the main one: sniffing while walking, a hand on the hilt while waiting. |
| [Exaggeration](../skills/minecraft-terms-animation/references/poses-and-timing.md) | push the pose further than real life so that it survives distance and low detail. |
| [Stepped animation, "on twos"](../skills/minecraft-terms-animation/references/poses-and-timing.md) | poses change without in-betweens, each held for 2 or more frames, like hand-drawn animation. |

## Models, light and rendering

Skill: [`minecraft-terms-models-rendering`](../skills/minecraft-terms-models-rendering/SKILL.md)

| Term | Meaning |
|---|---|
| [Parent model](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | a model file inherits shape and display settings from another one. |
| [Cullface](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | a face is skipped when a full block covers it from that side. |
| [Particle texture](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | the texture used for breaking, running and landing particles. |
| [Occlusion shape, noOcclusion](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | what the game believes this block hides behind itself. |
| [Outline shape, VoxelShape](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | the thin black selection box and the collision box. |
| [Blockstate variants](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | the model is chosen by the block's properties, such as `facing` or `lit`. |
| [Multipart](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | several models are added together depending on properties. |
| [uvlock](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | textures keep their world direction while the model is rotated. |
| [Crossed planes](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | two flat textures in an X, seen from above. |
| [Display transforms, perspectives](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | separate position, rotation and size for hand, GUI, ground, frame and head. |
| [GUI light](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | whether an item icon is lit flat from the front or from the side like a block. |
| [Separate GUI and hand model](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | a drawn 16x16 icon in slots and a 3D model in the hand. |
| [Model override, item property](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | an item swaps its model when a value passes a threshold. |
| [Item layers](../skills/minecraft-terms-models-rendering/references/block-item-models.md) | flat item textures stacked on each other. |
| [Texel density](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | how many texture pixels cover one unit of the model. |
| [Whole-pixel grid](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | cuboid corners sit on whole model pixels. |
| [Pivot, origin](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | the point a part turns around. |
| [Bone hierarchy](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | parts are nested so that a child moves with its parent. |
| [Box UV](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | all six faces of a cube are unwrapped as one fixed cross from a single offset. |
| [Per-face UV](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | each face picks its own rectangle in the texture. |
| [UV stretching](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | a texture area that does not have the same proportions as its face. |
| [Mirrored UV](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | a face or limb uses the same pixels flipped. |
| [Inflate, CubeDeformation](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | a cube grows evenly on all sides while its UV stays the same. |
| [Overlay layer, second layer](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | a slightly larger shell with transparent pixels, like the skin hat layer. |
| [Cutout plane](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | a zero-thickness face whose shape comes from transparent pixels. |
| [Z-fighting](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | two faces at almost the same depth flicker through each other. |
| [Model gaps, texture bleeding](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | hairline gaps between parts, or a stray color line from the neighbouring texture in the atlas. |
| [Flat shading, face normals](../skills/minecraft-terms-models-rendering/references/blockbench-and-uv.md) | each face has one light value, instead of a gradient across rounded edges. |
| [Silhouette](../skills/minecraft-terms-models-rendering/references/form.md) | the outline of the object when it is filled with one flat color. |
| [Blockout](../skills/minecraft-terms-models-rendering/references/form.md) | a rough version from a few big boxes, used to judge size and shape before detail. |
| [Primary, secondary, tertiary forms](../skills/minecraft-terms-models-rendering/references/form.md) | primary forms make the outline, secondary forms split it into medium chunks, tertiary forms are the small accents. |
| [Element count, cube count](../skills/minecraft-terms-models-rendering/references/form.md) | how many cuboids the model may use. |
| [Painted detail](../skills/minecraft-terms-models-rendering/references/form.md) | rivets, seams, panel lines and bevels are drawn in the texture, not built. |
| [Areas of rest](../skills/minecraft-terms-models-rendering/references/form.md) | large calm surfaces left without detail on purpose. |
| [Focal point](../skills/minecraft-terms-models-rendering/references/form.md) | the one place the eye should land first. |
| [Shape language](../skills/minecraft-terms-models-rendering/references/form.md) | one repeated basic shape carries a feeling: square is stable, triangle is dangerous, round is friendly. |
| [Chunky, exaggerated proportions](../skills/minecraft-terms-models-rendering/references/form.md) | important parts are made thicker and larger than in real life. |
| [Scale reference](../skills/minecraft-terms-models-rendering/references/form.md) | a known object used to judge size. |
| [Inset and overhang](../skills/minecraft-terms-models-rendering/references/form.md) | a part sits back behind, or sticks out past, the surface next to it. |
| [Negative space](../skills/minecraft-terms-models-rendering/references/form.md) | the empty gaps that belong to the design. |
| [Controlled asymmetry](../skills/minecraft-terms-models-rendering/references/form.md) | a balanced object with one or two deliberate breaks in its mirror symmetry. |
| [Visual weight, grounded](../skills/minecraft-terms-models-rendering/references/form.md) | the mass looks supported: wide and dark below, lighter above. |
| [22.5 degree step](../skills/minecraft-terms-models-rendering/references/form.md) | Java block and item elements rotate only in fixed steps, on one axis. |
| [Greeble](../skills/minecraft-terms-models-rendering/references/form.md) | small random parts added to make a surface look complex. |
| [Baked model](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | a model turned into quads once and built into the chunk mesh. |
| [Block entity renderer, BER](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | code that draws a block every frame. |
| [Static / dynamic split](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | the body is baked, only the moving part is drawn by the renderer. |
| [Draw call, batching](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | each separate order to the graphics card costs time, whatever its size. |
| [Instancing](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | one model is drawn many times in one order, with a list of positions. |
| [Frustum culling, render bounding box](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | things outside the camera view are skipped, judged by a box around them. |
| [Render distance of a renderer](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | how far away a block entity is still drawn. |
| [Core shader](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | a GPU program that replaces how one render type colors its pixels. |
| [Post-processing](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | an effect on the finished picture of the whole screen. |
| [Shader pack compatibility, Iris / Oculus](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | the mod still looks right when the player uses a shader pack. |
| [Fallback path](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | a simpler version that is used when the fancy one cannot run. |
| [PBR maps, labPBR](../skills/minecraft-terms-models-rendering/references/performance-and-shaders.md) | extra textures for roughness, metal and bumps, read only by shader packs. |
| [Solid](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | every pixel is drawn, alpha is ignored. |
| [Cutout](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | a pixel is either there or not. |
| [Cutout mipped](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | cutout with smaller texture copies for distance. |
| [Translucent](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | pixels mix with what is behind them. |
| [Translucency sorting](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | see-through faces only look right when drawn from far to near. |
| [Backface culling, no-cull](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | faces pointing away from the camera are skipped; no-cull draws both sides. |
| [Neighbour face culling](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | two touching blocks of the same kind hide the faces between them. |
| [Emissive, fullbright](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | pixels keep full brightness in the dark. |
| [Emissive mask, eyes layer](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | a second texture that holds only the glowing pixels. |
| [Light level, block light](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | the light a block gives to the world, 0-15. |
| [Lightmap, packed light](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | block light and sky light handed to a renderer as one number. |
| [Overlay coordinates](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | the value that adds the red hurt tint or the white creeper flash. |
| [Ambient occlusion, smooth lighting](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | corners and creases get darker. |
| [Directional face shading](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | the game darkens faces by direction: top 100%, north and south 80%, east and west 60%, bottom 50%. |
| [Additive blending](../skills/minecraft-terms-models-rendering/references/render-types-and-light.md) | the pixel's color is added to the background, so black is invisible and overlaps get brighter. |

## GUI and HUD

Skill: [`minecraft-terms-gui-hud`](../skills/minecraft-terms-gui-hud/SKILL.md)

| Term | Meaning |
|---|---|
| [Pips](../skills/minecraft-terms-gui-hud/references/hud.md) | Small repeated marks, one per unit, that can be counted at a glance. |
| [Anchoring](../skills/minecraft-terms-gui-hud/references/hud.md) | Fixing an element's position relative to an edge, a center or another element, not to absolute coordinates. |
| [Contextual HUD (dynamic HUD)](../skills/minecraft-terms-gui-hud/references/hud.md) | An element that is visible only while it matters. |
| [Sprite swap (frame-stepped flash)](../skills/minecraft-terms-gui-hud/references/hud.md) | Showing a change by switching to another drawn frame for a few ticks. |
| [Damage ghost (damage chip, delayed bar)](../skills/minecraft-terms-gui-hud/references/hud.md) | The part just lost stays visible for a moment in another color, then goes. |
| [Cooldown sweep (swipe)](../skills/minecraft-terms-gui-hud/references/hud.md) | A shade over an icon that shrinks as the ability recovers. |
| [Segmented gauge (notches, tick marks)](../skills/minecraft-terms-gui-hud/references/hud.md) | A bar divided by marks at equal or meaningful steps. |
| [HUD layer](../skills/minecraft-terms-gui-hud/references/hud.md) | A named drawing step in a fixed order that mods can insert into. |
| [Glanceability (peripheral reading)](../skills/minecraft-terms-gui-hud/references/hud.md) | Being readable in a fraction of a second, or without looking straight at it. |
| [Low-state warning](../skills/minecraft-terms-gui-hud/references/hud.md) | A change in the element itself when the value crosses a danger line. |
| [Diegetic UI](../skills/minecraft-terms-gui-hud/references/hud.md) | Information that exists in the world, so the character could see it too. |
| [Spatial UI](../skills/minecraft-terms-gui-hud/references/hud.md) | Interface drawn inside the 3D world that the character is not meant to see. |
| [Meta UI](../skills/minecraft-terms-gui-hud/references/hud.md) | An effect on the screen surface that stands for something the character feels. |
| [Non-diegetic UI](../skills/minecraft-terms-gui-hud/references/hud.md) | Plain interface on the screen, outside the world. |
| [Radial menu and dead zone](../skills/minecraft-terms-gui-hud/references/hud.md) | Choices placed around a center and picked by direction. |
| [Crosshair-side indicator (reticle UI)](../skills/minecraft-terms-gui-hud/references/hud.md) | A tiny helper beside or under the crosshair, where the eyes already are. |
| [Toast](../skills/minecraft-terms-gui-hud/references/hud.md) | A small card that slides in at the top right, then leaves by itself. |
| [Direction indicator (off-screen marker)](../skills/minecraft-terms-gui-hud/references/hud.md) | A mark that shows which way something lies when it is not in view. |
| [Nine-slice (nine-patch)](../skills/minecraft-terms-gui-hud/references/look.md) | A small texture cut into 4 corners, 4 edges and a center. |
| [Bevel (raised) and inset (sunken)](../skills/minecraft-terms-gui-hud/references/look.md) | Two edge colors that fake depth from a top-left light. |
| [Slot grid (18px pitch)](../skills/minecraft-terms-gui-hud/references/look.md) | Slots are 18x18 frames placed every 18px, with the 16x16 item 1px inside. |
| [GUI scale and integer scaling](../skills/minecraft-terms-gui-hud/references/look.md) | One GUI pixel becomes n x n screen pixels, with n a whole number, so every pixel stays square. |
| [Pixel snapping](../skills/minecraft-terms-gui-hud/references/look.md) | Rounding positions and sizes to whole pixels before drawing. |
| [Limited palette](../skills/minecraft-terms-gui-hud/references/look.md) | A small fixed set of colors per sprite, reused across the set. |
| [Visual hierarchy](../skills/minecraft-terms-gui-hud/references/look.md) | Arranging size, contrast and grouping so the eye goes to the most important thing first. |
| [Negative space](../skills/minecraft-terms-gui-hud/references/look.md) | Empty area left on purpose so parts separate without lines. |
| [Proximity and common region](../skills/minecraft-terms-gui-hud/references/look.md) | Things that sit close, or inside one shared area, are read as one group. |
| [Figure and ground](../skills/minecraft-terms-gui-hud/references/look.md) | Whether an element separates from whatever is behind it. |
| [Silhouette](../skills/minecraft-terms-gui-hud/references/look.md) | The outer shape of an icon with its inside filled in one color. |
| [Skeuomorphism (material UI)](../skills/minecraft-terms-gui-hud/references/look.md) | An interface that borrows the look or behaviour of a real object. |
| [Chrome (frame versus content)](../skills/minecraft-terms-gui-hud/references/look.md) | The parts that surround the content: frames, title bars, tabs, dividers. |
| [Optical alignment](../skills/minecraft-terms-gui-hud/references/look.md) | Placing something where it looks centered, even when the numbers say otherwise. |
| [Widget states](../skills/minecraft-terms-gui-hud/references/screens.md) | The set of looks one control has: normal, hovered or focused, disabled, selected. |
| [Blocked state with a reason](../skills/minecraft-terms-gui-hud/references/screens.md) | Showing that something cannot be done and why, at the place where it fails. |
| [Empty-slot silhouette](../skills/minecraft-terms-gui-hud/references/screens.md) | A faint shape inside an empty slot that shows what goes in. |
| [Progress fill (cropped sprite)](../skills/minecraft-terms-gui-hud/references/screens.md) | An empty sprite with a full copy on top, cropped to the current amount in whole pixels. |
| [Affordance and signifier](../skills/minecraft-terms-gui-hud/references/screens.md) | An affordance is what you can do with a thing. |
| [Focus and keyboard navigation](../skills/minecraft-terms-gui-hud/references/screens.md) | One control is current, visibly marked, and keys move that mark in a sensible order. |
| [Ghost item (filter slot)](../skills/minecraft-terms-gui-hud/references/screens.md) | A slot that shows an item as a setting. |
| [Quick-move (shift-click)](../skills/minecraft-terms-gui-hud/references/screens.md) | Shift-click sends a stack to the place it belongs. |
| [Hit target (Fitts's law)](../skills/minecraft-terms-gui-hud/references/screens.md) | Bigger and nearer targets are faster to hit. |
| [Layout containers](../skills/minecraft-terms-gui-hud/references/screens.md) | Vanilla classes that place widgets in rows, columns, grids, or a header, body and footer. |
| [Scissor (clipping)](../skills/minecraft-terms-gui-hud/references/screens.md) | A rectangle outside which nothing is drawn. |
| [Exclusion area](../skills/minecraft-terms-gui-hud/references/screens.md) | A rectangle you report so recipe viewers keep their item list out of it. |
| [Paper doll](../skills/minecraft-terms-gui-hud/references/screens.md) | The picture of the character in the equipment screen, dressed in what they wear. |
| [Empty state](../skills/minecraft-terms-gui-hud/references/screens.md) | What a list or page shows when there is nothing in it yet. |
| [Confirmation (confirm dialog, hold to confirm)](../skills/minecraft-terms-gui-hud/references/screens.md) | An extra step before something that cannot be undone. |
| [Live preview](../skills/minecraft-terms-gui-hud/references/screens.md) | The effect of a setting is visible while it is being changed. |
| [Background blur and dim](../skills/minecraft-terms-gui-hud/references/screens.md) | What the game draws between the world and your screen. |
| [Progressive disclosure](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | Show the essentials first and the rest when asked. |
| [Tooltip component (image in a tooltip)](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | A drawn row inside a tooltip, next to the text rows. |
| [Information scent](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | How well a label lets you guess what is behind it. |
| [Attribute lines](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | The game's own "When in Main Hand: +7 Attack Damage" block. |
| [Item bar](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | The small bar under an item icon. |
| [Keybind component](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | Text that shows the key the player really has bound. |
| [Text expansion](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | Translations are longer than English, so layouts need slack. |
| [Tooltip style](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | A custom frame and background for one item's tooltip. |
| [Rarity color](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | The color of the item name. |
| [Narration](../skills/minecraft-terms-gui-hud/references/tooltips-text.md) | The text the narrator speaks for a control. |
| [Feedforward (cost and result preview)](../skills/minecraft-terms-gui-hud/references/ux-access.md) | Showing what an action will do before it is done. |
| [Feedback and response time](../skills/minecraft-terms-gui-hud/references/ux-access.md) | The visible or audible answer to an action. |
| [Redundant coding (not color alone)](../skills/minecraft-terms-gui-hud/references/ux-access.md) | Giving one piece of information in two ways, such as color and shape. |
| [Contrast ratio](../skills/minecraft-terms-gui-hud/references/ux-access.md) | A number for how far apart two colors are in brightness, from 1:1 to 21:1. |
| [Recognition over recall](../skills/minecraft-terms-gui-hud/references/ux-access.md) | Let people see their options instead of having to remember them. |
| [External consistency](../skills/minecraft-terms-gui-hud/references/ux-access.md) | Doing things the way the rest of the platform does, here vanilla. |
| [Clutter (signal and noise)](../skills/minecraft-terms-gui-hud/references/ux-access.md) | Everything on screen that does not help the current decision. |
| [Mode](../skills/minecraft-terms-gui-hud/references/ux-access.md) | A state in which the same input does something else. |

## Combat and game feel

Skill: [`minecraft-terms-combat-feel`](../skills/minecraft-terms-combat-feel/SKILL.md)

| Term | Meaning |
|---|---|
| [Screen shake](../skills/minecraft-terms-combat-feel/references/camera.md) | The view moves briefly to signal a big event. |
| [Trauma](../skills/minecraft-terms-combat-feel/references/camera.md) | A value from 0 to 1 that events add to and time drains. |
| [Smooth noise (Perlin shake)](../skills/minecraft-terms-combat-feel/references/camera.md) | Shake offsets come from continuous noise, not a new random number each frame. |
| [Camera kick (directional nudge)](../skills/minecraft-terms-combat-feel/references/camera.md) | One push of the view in the direction of the force, then back. |
| [Damage tilt](../skills/minecraft-terms-combat-feel/references/camera.md) | Vanilla's own camera roll when you are hurt. |
| [FOV kick (FOV punch)](../skills/minecraft-terms-combat-feel/references/camera.md) | The field of view widens or narrows for a moment. |
| [Distance falloff](../skills/minecraft-terms-combat-feel/references/camera.md) | Camera effects fade with distance from the event. |
| [Camera comfort (motion settings)](../skills/minecraft-terms-combat-feel/references/camera.md) | Motion effects follow the player's accessibility settings. |
| [Lock-on (hard lock, soft lock)](../skills/minecraft-terms-combat-feel/references/camera.md) | Hard lock turns camera and character to a chosen target. |
| [Hitbox and hurtbox](../skills/minecraft-terms-combat-feel/references/defense.md) | The hitbox is the area that deals damage, the hurtbox the area that can be hurt. |
| [Swept hitbox](../skills/minecraft-terms-combat-feel/references/defense.md) | The check covers the path between two ticks, not just the end points. |
| [Hit arc (cleave angle)](../skills/minecraft-terms-combat-feel/references/defense.md) | The angle in front of the attacker that a swing covers. |
| [Reach](../skills/minecraft-terms-combat-feel/references/defense.md) | How far a player can hit. Vanilla survival value: 3 blocks. |
| [Hurt immunity (damage cooldown)](../skills/minecraft-terms-combat-feel/references/defense.md) | After a hit, a vanilla entity ignores equal or weaker damage for 10 ticks. |
| [I-frames (invincibility frames)](../skills/minecraft-terms-combat-feel/references/defense.md) | A short part of a dodge during which nothing can hurt you. |
| [Super armor (hyper armor)](../skills/minecraft-terms-combat-feel/references/defense.md) | During part of an attack hits still hurt but do not interrupt. |
| [Poise](../skills/minecraft-terms-combat-feel/references/defense.md) | A hidden meter that heavy hits drain. |
| [Parry window](../skills/minecraft-terms-combat-feel/references/defense.md) | The few ticks in which a block turns into a parry. |
| [Guard break](../skills/minecraft-terms-combat-feel/references/defense.md) | An attack or limit that beats blocking. |
| [Hit-stop (hit pause, hitlag)](../skills/minecraft-terms-combat-feel/references/impact.md) | Attacker and target freeze for a moment when a strong hit lands. |
| [Freeze frame (impact frame)](../skills/minecraft-terms-combat-feel/references/impact.md) | The picture on the attacker's screen stands still for a moment, often as a drawing in two tones. |
| [Hit shake (damage vibration)](../skills/minecraft-terms-combat-feel/references/impact.md) | During hit-stop the target's model vibrates while its hurtbox stays put. |
| [Hit reaction (flinch)](../skills/minecraft-terms-combat-feel/references/impact.md) | The target visibly changes pose because it was hit. |
| [Hitstun](../skills/minecraft-terms-combat-feel/references/impact.md) | The time a target cannot act after being hit. |
| [Hit flash](../skills/minecraft-terms-combat-feel/references/impact.md) | The target is tinted for an instant when hit. |
| [Knockback curve](../skills/minecraft-terms-combat-feel/references/impact.md) | How push speed changes over time: a strong start that friction eats, or a steady slide. |
| [Launch angle, launcher](../skills/minecraft-terms-combat-feel/references/impact.md) | The direction of the push. |
| [Radial falloff](../skills/minecraft-terms-combat-feel/references/impact.md) | Area effects get weaker toward the edge. |
| [Knockback resistance](../skills/minecraft-terms-combat-feel/references/impact.md) | Attribute from 0 to 1 that shrinks incoming knockback. |
| [Recoil, self-knockback](../skills/minecraft-terms-combat-feel/references/impact.md) | The attacker is pushed or kicked back by their own action. |
| [Feedback hierarchy](../skills/minecraft-terms-combat-feel/references/impact.md) | Stronger events get more channels, weaker ones get fewer. |
| [Juice](../skills/minecraft-terms-combat-feel/references/impact.md) | Extra feedback that makes an action more satisfying without changing its rules. |
| [Weight (heft)](../skills/minecraft-terms-combat-feel/references/impact.md) | The sense of mass. It comes from slow start, fast middle, and slow stop. |
| [Permanence (aftermath)](../skills/minecraft-terms-combat-feel/references/impact.md) | The world keeps a trace of the hit for a while. |
| [Kill confirm](../skills/minecraft-terms-combat-feel/references/impact.md) | A distinct cue that the target is dead. |
| [Response time (responsiveness)](../skills/minecraft-terms-combat-feel/references/input.md) | The time from key press to the first visible or audible answer. |
| [Input buffer](../skills/minecraft-terms-combat-feel/references/input.md) | A press that comes slightly too early is remembered and used as soon as it is allowed. |
| [Denied cue](../skills/minecraft-terms-combat-feel/references/input.md) | A small, dull answer when an action is not available. |
| [Hold and release (negative edge)](../skills/minecraft-terms-combat-feel/references/input.md) | The action fires when the key goes up. |
| [Charge stages](../skills/minecraft-terms-combat-feel/references/input.md) | Charging has clear steps, not a smooth percentage. |
| [Tap and hold](../skills/minecraft-terms-combat-feel/references/input.md) | One key does a quick action on tap and a strong one on hold. |
| [Aim assist](../skills/minecraft-terms-combat-feel/references/input.md) | The game quietly helps a near miss become a hit. |
| [Lunge (melee magnetism)](../skills/minecraft-terms-combat-feel/references/input.md) | A short step toward the target during startup, so the hit connects. |
| [Input forgiveness](../skills/minecraft-terms-combat-feel/references/input.md) | Rules bend a few ticks or pixels in the player's favour. |
| [Edge and level trigger](../skills/minecraft-terms-combat-feel/references/input.md) | Edge fires once when the key changes. |
| [Dash curve](../skills/minecraft-terms-combat-feel/references/movement.md) | Speed over time in a dash: instant peak, short hold, quick decay. |
| [Momentum carry](../skills/minecraft-terms-combat-feel/references/movement.md) | Speed from one move goes into the next. |
| [Coyote time](../skills/minecraft-terms-combat-feel/references/movement.md) | You can still jump for a moment after running off an edge. |
| [Jump buffer](../skills/minecraft-terms-combat-feel/references/movement.md) | A jump pressed just before landing happens on landing. |
| [Hang time](../skills/minecraft-terms-combat-feel/references/movement.md) | Falling is softer near the top of a jump. |
| [Fast fall (plunge)](../skills/minecraft-terms-combat-feel/references/movement.md) | The way down is faster than the way up. |
| [Air control](../skills/minecraft-terms-combat-feel/references/movement.md) | How much you can steer in the air. |
| [Landing recovery (landing lag)](../skills/minecraft-terms-combat-feel/references/movement.md) | A short pause after touching the ground. |
| [Corner correction (ledge forgiveness)](../skills/minecraft-terms-combat-feel/references/movement.md) | The game moves you slightly when you clip an edge. |
| [Client prediction](../skills/minecraft-terms-combat-feel/references/netcode.md) | The client shows the likely result at once, without waiting for the server. |
| [Reconciliation (rollback of a prediction)](../skills/minecraft-terms-combat-feel/references/netcode.md) | What the client does when the server disagrees. |
| [Grace window (lag tolerance)](../skills/minecraft-terms-combat-feel/references/netcode.md) | The server accepts inputs that are slightly early, late or out of range. |
| [Lag compensation](../skills/minecraft-terms-combat-feel/references/netcode.md) | The server checks a shot against where targets were when the shooter saw them. |
| [Interpolation delay](../skills/minecraft-terms-combat-feel/references/netcode.md) | Other entities are drawn slightly in the past so they move smoothly. |
| [Broadcast to trackers](../skills/minecraft-terms-combat-feel/references/netcode.md) | Sending an effect to every player who can see the entity. |
| [Startup, active, recovery](../skills/minecraft-terms-combat-feel/references/timing.md) | The three parts of any attack: before it can hit, while it can hit, and after, when the attacker still cannot act. |
| [Speed ramp (time remapping)](../skills/minecraft-terms-combat-feel/references/timing.md) | The swing does not run at one speed. |
| [Telegraph (tell)](../skills/minecraft-terms-combat-feel/references/timing.md) | A clear signal that a specific attack is coming, and what kind. |
| [Commitment](../skills/minecraft-terms-combat-feel/references/timing.md) | Once you start, you accept the risk until it ends. |
| [Animation lock](../skills/minecraft-terms-combat-feel/references/timing.md) | The time a playing animation blocks other actions. |
| [Cancel window](../skills/minecraft-terms-combat-feel/references/timing.md) | A span of ticks in which one action may be cut short by another. |
| [Hit confirm](../skills/minecraft-terms-combat-feel/references/timing.md) | Seeing that a hit landed before committing to the follow-up. |
| [Whiff and whiff punish](../skills/minecraft-terms-combat-feel/references/timing.md) | An attack that hits nothing, and the opening it gives the other side. |
| [Combo string](../skills/minecraft-terms-combat-feel/references/timing.md) | A fixed set of attacks that follow each other on repeated presses. |
| [Finisher](../skills/minecraft-terms-combat-feel/references/timing.md) | The last, heaviest hit of a string. |
| [Attack strength scale](../skills/minecraft-terms-combat-feel/references/timing.md) | Vanilla's melee recharge. Base damage is multiplied by `0.2 + 0.8 × s²`, where `s` goes from 0 to 1. |
| [Upswing](../skills/minecraft-terms-combat-feel/references/timing.md) | Better Combat's word for startup: the share of the weapon cooldown that passes before damage. |
| [Cooldown vs recovery](../skills/minecraft-terms-combat-feel/references/timing.md) | Recovery locks the body for a moment. |

## Sound

Skill: [`minecraft-terms-sound`](../skills/minecraft-terms-sound/SKILL.md)

| Term | Meaning |
|---|---|
| [Ambient bed](../skills/minecraft-terms-sound/references/ambience-and-music.md) | the quiet, even background loop of a place. |
| [Additions](../skills/minecraft-terms-sound/references/ambience-and-music.md) | short random one-shots over the bed: a crackle, a far creak. |
| [Mood sound](../skills/minecraft-terms-sound/references/ambience-and-music.md) | a rare unsettling sound driven by darkness, as in vanilla caves. |
| [Spot emitter](../skills/minecraft-terms-sound/references/ambience-and-music.md) | ambience from a visible object: a drip, a torch, a nest. |
| [Silence](../skills/minecraft-terms-sound/references/ambience-and-music.md) | planned time with no sound from you. |
| [Diegetic and non-diegetic sound](../skills/minecraft-terms-sound/references/ambience-and-music.md) | diegetic sound exists in the world and characters could hear it. |
| [Drone](../skills/minecraft-terms-sound/references/ambience-and-music.md) | one long, low, nearly unchanging tone. |
| [Music delay](../skills/minecraft-terms-sound/references/ambience-and-music.md) | the waiting time between tracks. |
| [Leitmotif](../skills/minecraft-terms-sound/references/ambience-and-music.md) | a short musical phrase tied to a character, place or idea, varied but recognizable. |
| [Stinger](../skills/minecraft-terms-sound/references/ambience-and-music.md) | a very short musical phrase on one event. |
| [Vertical layering](../skills/minecraft-terms-sound/references/ambience-and-music.md) | several tracks of one piece run in sync, and the game turns each up or down. |
| [Horizontal resequencing](../skills/minecraft-terms-sound/references/ambience-and-music.md) | the piece is cut into sections and the game picks the next one. |
| [Music fade-out](../skills/minecraft-terms-sound/references/ambience-and-music.md) | the music leaves over seconds, not in one tick. |
| [Music disc](../skills/minecraft-terms-sound/references/ambience-and-music.md) | a piece played by a jukebox in the world. |
| [Transient](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | the sharp first moment of a sound, before you can tell its pitch. |
| [Body](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | the middle part that says what the thing is and how big it is. |
| [Tail](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | what is left after the body: ringing, dust, air, room. |
| [Envelope, ADSR](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | how loudness moves over time: attack, decay, sustain, release. |
| [One-shot](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | a sound that plays once and ends by itself. |
| [Layering](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | several short sounds played as one, each with its own job. |
| [Foley](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | sounds performed with real objects to match an action. |
| [Material](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | the substance the ear identifies: oak, wet clay, thin copper. |
| [Debris](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | the small pieces that fall after a break: grit, splinters, shards. |
| [Sweetener](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | a quiet extra layer that adds weight or character you miss only when it is gone. |
| [Mid-range thump](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | weight carried by roughly 100 to 400 Hz (wood, stone, a fist on a crate) in place of deep sub-bass. |
| [Noise burst](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | a short piece of filtered noise: steam, air, sand, fire breath. |
| [Timbre](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | the character that separates two sounds of the same pitch and loudness. |
| [Pitch shift and formant](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | pitch shift moves the whole sound up or down. |
| [Sound palette, sonic identity](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | the small set of sources every sound in the mod is built from. |
| [Auditory icon](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | an interface or status sound taken from everyday life, so nobody has to learn it. |
| [Earcon](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | a short made-up tone pattern with a learned meaning. |
| [High-pass and low-pass](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | a high-pass removes what is below a frequency, a low-pass what is above. |
| [Dry and wet](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | dry is the unprocessed sound, wet has reverb or other effects. |
| [Bitcrush](../skills/minecraft-terms-sound/references/anatomy-and-layers.md) | lowering bit depth or sample rate so the sound turns grainy or metallic. |
| [SoundEvent](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | a named moment ("the bellows blow"), not a file. |
| [Event alias](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | a `sounds.json` entry that points to another event, not to a file. |
| [SoundType](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | the set of five sounds a block has: break, step, place, hit, fall. |
| [Hit sound](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | the quiet tick repeated while a block is mined, separate from the break. |
| [Subtitle](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | the short text shown for a sound, with an arrow to its direction. |
| [Mob voice set](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | idle, hurt, death, step and attack or warning sounds from one creature. |
| [Voice pitch](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | per-mob pitch, higher for babies. |
| [Equip sound](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | the sound of putting on armor or a trinket. |
| [UI sound](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | a non-positional sound for menus. |
| [Iconic sound](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | a sound players already link to one specific thing. |
| [Vibration, game event](../skills/minecraft-terms-sound/references/minecraft-sound-words.md) | what sculk sensors and wardens react to. |
| [Variation set](../skills/minecraft-terms-sound/references/playback-and-variation.md) | several different takes of the same sound, one chosen on each play. |
| [Round robin](../skills/minecraft-terms-sound/references/playback-and-variation.md) | stepping through the takes, in order or shuffled, so none repeats back to back. |
| [Weighted variation](../skills/minecraft-terms-sound/references/playback-and-variation.md) | some takes are common, others are rare. |
| [Pitch randomization](../skills/minecraft-terms-sound/references/playback-and-variation.md) | a small random pitch change on every play. |
| [Pitch step, pitch ladder](../skills/minecraft-terms-sound/references/playback-and-variation.md) | each success in a row plays one note higher in a scale. |
| [Loop](../skills/minecraft-terms-sound/references/playback-and-variation.md) | a sound that repeats without a gap until it is told to stop. |
| [Loop seam and crossfade](../skills/minecraft-terms-sound/references/playback-and-variation.md) | the seam is where the end meets the start. |
| [Start, loop, stop](../skills/minecraft-terms-sound/references/playback-and-variation.md) | three files for one machine: spin-up, running, spin-down. |
| [Parameter-driven sound](../skills/minecraft-terms-sound/references/playback-and-variation.md) | pitch or volume follows a game value such as speed, heat or charge. |
| [Sound accent](../skills/minecraft-terms-sound/references/playback-and-variation.md) | a short sound tied to one frame of an animation, on top of a quiet loop. |
| [Telegraph sound](../skills/minecraft-terms-sound/references/playback-and-variation.md) | a sound that comes before danger and can be told apart from every other one. |
| [Layer sync](../skills/minecraft-terms-sound/references/playback-and-variation.md) | the layers, the particles and the hit line up on purpose. |
| [Retrigger interval](../skills/minecraft-terms-sound/references/playback-and-variation.md) | the shortest time before the same sound may play again. |
| [Instance cap, sound aggregation](../skills/minecraft-terms-sound/references/playback-and-variation.md) | a limit on copies of one sound. |
| [Comb filtering](../skills/minecraft-terms-sound/references/playback-and-variation.md) | the hollow, thin sound of two copies of one sound playing almost together. |
| [Predicted sound](../skills/minecraft-terms-sound/references/playback-and-variation.md) | the acting player's client plays at once, the server tells everybody else. |
| [Entity-bound sound](../skills/minecraft-terms-sound/references/playback-and-variation.md) | a one-shot that moves with the entity while it plays. |
| [Mono and stereo](../skills/minecraft-terms-sound/references/space-and-mix.md) | one channel or two. Only mono can be placed at a point in the world. |
| [Attenuation, falloff](../skills/minecraft-terms-sound/references/space-and-mix.md) | how loudness drops as you move away. |
| [Audible range](../skills/minecraft-terms-sound/references/space-and-mix.md) | how many blocks away a player still gets the sound. |
| [Distant layer](../skills/minecraft-terms-sound/references/space-and-mix.md) | a second version for far away: no transient, dull, longer. |
| [Distance delay](../skills/minecraft-terms-sound/references/space-and-mix.md) | far sounds arrive later than the flash. |
| [Listener-relative sound, 2D sound](../skills/minecraft-terms-sound/references/space-and-mix.md) | a sound with no place in the world, played "in the head". |
| [Reverb](../skills/minecraft-terms-sound/references/space-and-mix.md) | the build-up of reflections that tells you the size of the room. |
| [Occlusion](../skills/minecraft-terms-sound/references/space-and-mix.md) | a sound behind a wall is duller and quieter. |
| [SoundSource, sound category](../skills/minecraft-terms-sound/references/space-and-mix.md) | the volume slider a sound belongs to. |
| [Mix hierarchy](../skills/minecraft-terms-sound/references/space-and-mix.md) | a ranked list of what must be heard first. |
| [Loudness match, reference level](../skills/minecraft-terms-sound/references/space-and-mix.md) | setting a sound against a known one with the same role. |
| [Headroom](../skills/minecraft-terms-sound/references/space-and-mix.md) | space left between the loudest peak and the point of distortion. |
| [Dynamic range, crest factor](../skills/minecraft-terms-sound/references/space-and-mix.md) | the gap between peaks and average level. |
| [Frequency masking](../skills/minecraft-terms-sound/references/space-and-mix.md) | two sounds in the same frequency range hide each other. |
| [Ducking, sidechain](../skills/minecraft-terms-sound/references/space-and-mix.md) | background gets quieter while something important plays. |
| [Voice limit](../skills/minecraft-terms-sound/references/space-and-mix.md) | how many sounds can play at once. |
| [Ear fatigue](../skills/minecraft-terms-sound/references/space-and-mix.md) | tiredness from long, loud or harsh sound. |
| [Contrast](../skills/minecraft-terms-sound/references/space-and-mix.md) | a sound seems big because of what came before. |

## World generation and building

Skill: [`minecraft-terms-worldgen-building`](../skills/minecraft-terms-worldgen-building/SKILL.md)

| Term | Meaning |
|---|---|
| [Massing](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the big volumes of a building before any detail. |
| [Silhouette](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the outline seen against the sky. |
| [Footprint](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the outline on the ground. |
| [Hierarchy and focal point](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | one part matters most and gets the most contrast, height or light. |
| [Blockout](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a quick version in plain blocks to test size, view and route before decorating. |
| [Human scale](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | sizes that fit the people who use the place. |
| [Relief (depth)](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | parts of a wall sit forward or back, so they cast shadows. |
| [Reveal](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the inner side of an opening, showing how thick the wall is. |
| [Bay rhythm](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a wall divided by posts into repeating sections. |
| [Plinth and foundation](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the heavier base a building stands on. |
| [String course and cornice](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a thin horizontal band between floors, and a stronger one under the roof. |
| [Buttress and corbel](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a buttress props a wall from outside. |
| [Eaves (roof overhang)](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the part of the roof that sticks out past the wall. |
| [Roof pitch and dormer](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | how steep the roof is; a dormer is a small roofed window in it. |
| [Palette ratio (60/30/10)](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | main material about 60%, second 30%, accent 10%. |
| [Value (squint test)](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | how light or dark a block is, whatever its colour. |
| [Gradient](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | an ordered row of blocks from light to dark, used step by step. |
| [Cluster versus splatter](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a cluster is an uneven group of the same variant. |
| [Weathering](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | wear that follows water, wind and use. |
| [Ruin logic (collapse and rubble)](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a building falls in an order: roof first, then upper walls, corners last. |
| [Asymmetry](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | the two sides differ but still balance. |
| [Rule of odds](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | odd counts and widths give a real centre and look less stiff than pairs. |
| [Negative space (rest area)](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | plain surface left empty on purpose. |
| [Overdetail](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | so many shapes that none can be read. |
| [Vernacular style](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | ordinary buildings made from what is nearby, shaped by weather and custom. |
| [Functional interior](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | each room has a user and a task, and the furniture shows it. |
| [Motivated light](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | all light comes from something that would be there: hearth, lantern, window, lava. |
| [Seven-block rule](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a builders' habit: in natural shapes never run more than 7 blocks in a straight line. |
| [Desire path](../skills/minecraft-terms-worldgen-building/references/building-style-terms.md) | a trail worn by people taking the easiest way. |
| [Configured feature and placed feature](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | the configured feature says what is built (this boulder). |
| [Placement modifier](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | a step in a chain that copies, moves or removes positions. |
| [Count and rarity filter](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | count is tries per chunk. Rarity filter is one try in N chunks. |
| [Clumping (noise-driven count)](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | many here, none there, following a smooth noise. |
| [Minimum distance (Poisson disk, jittered grid)](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | random, but never closer than a set distance. |
| [Vegetation patch](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | a blob of changed ground with plants on it, placed as one unit. |
| [State provider](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | decides which block is placed: fixed, weighted random, or chosen by noise. |
| [Random selector (variants)](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | a feature that picks one of several others. |
| [Vegetation layers (canopy, understory, herb, moss)](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | real forests have plants at several heights: tall trees, young trees and shrubs, herbs, ground moss. |
| [Environment scan](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | walks up or down from a point until it finds a wanted block. |
| [Generation step](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | the 11 fixed phases in which features and structures are placed. |
| [Feature order cycle](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | a crash when two biomes list the same two features in opposite order in one step. |
| [Biome modifier](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | adds or removes features, spawns and carvers in existing biomes without replacing them. |
| [Triangular height distribution](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | most veins near one height, fewer above and below. |
| [Discard on air exposure](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | the chance that an ore block touching air is not placed. |
| [Host rock](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | the rock an ore sits in. Vanilla large veins mark copper with granite and iron with tuff. |
| [Biome identity](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | the few things that let a player name the place at a glance: a ground, a tree shape, a light colour, one sound, one creature. |
| [Sub-biome](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | a small variant inside a larger biome, like a clearing, a burned patch or an old-growth core. |
| [Ecotone (transition zone)](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | the strip where two plant communities overlap. |
| [Region weight](../skills/minecraft-terms-worldgen-building/references/feature-biome-terms.md) | in TerraBlender, how much of the world uses your biome layout compared with vanilla and other mods. |
| [Landmark (weenie)](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a tall or odd shape that pulls people toward it. |
| [Sightline](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | the straight view from where the player stands to what matters. |
| [Occlusion and reveal](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a hill or wall hides a thing, then shows it as the player moves. |
| [Reward and denial](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | show the goal, take it out of view, show it again up close. |
| [Breadcrumbs](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a chain of small similar signs along a route. |
| [Siting](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | the reason a place stands exactly there: water, view, trade, defence. |
| [Arrival](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | how the player first enters the place. |
| [Discovery interval](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | how long a player travels between interesting things. |
| [Node, edge, district](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | parts of a mental map, from city planner Kevin Lynch, together with paths and landmarks. |
| [Prospect and refuge](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | open space with a view, against covered space you can look out from. |
| [Choke point](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a narrow place everyone must pass. |
| [Circulation and loops](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | circulation is how one walks through a building. |
| [Pacing room](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a calm space between hard ones. |
| [Environmental storytelling](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | objects placed so that players work out what happened. |
| [Vignette](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | one tiny scene, 3 to 6 objects. |
| [Hero piece](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a unique, detailed piece used once per site. |
| [Kit and art fatigue](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | a kit is a set of pieces that fit together on a grid. |
| [Risk-reward placement](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | better loot where it is harder, farther or cleverer to reach. |
| [Loot pool roles](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | each pool in a table has one job: supplies, trade goods, signature item. |
| [Themed loot](../skills/minecraft-terms-worldgen-building/references/level-design-terms.md) | the contents tell who lived there. |
| [Terrain adaptation](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the game adds or removes ground around the structure while the terrain is being shaped. |
| [Structure void](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a marker block that means "leave whatever the world has here". |
| [Start height and heightmap projection](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a heightmap stores the top block of each column. |
| [Rigid and terrain-matching projection](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a rigid piece keeps its shape. |
| [Jigsaw structure](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a structure put together at generation time from small saved pieces that join at jigsaw blocks. |
| [Template pool and weight](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the list of pieces that can fill one connector, each with a relative chance. |
| [Fallback pool and terminator](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the pool used when the chain has reached full depth or nothing fits. |
| [Empty pool element](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a weighted "nothing" in a pool. |
| [Pool alias](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | one choice made per structure that redirects a pool name everywhere inside it. |
| [Processor list](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | rules that change blocks while a piece is being placed. |
| [Degradation](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the name vanilla uses for processors that age a structure, split by part. |
| [Position predicate (height-graded decay)](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a rule whose chance changes with distance from the structure start, along one axis or in all directions. |
| [Capped processor](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | applies another processor to at most N random blocks in the piece. |
| [Block rot and integrity](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | drops random blocks. Integrity is the share that stays. |
| [Overlay piece](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a second template placed over the first in the same slot, usually with heavy rot, so only scraps of it remain. |
| [Spacing and separation](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the world is a grid of squares `spacing` chunks wide with one try in each. |
| [Salt](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | a number that shifts the random positions of one structure set. |
| [Frequency](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the chance that a grid try really runs. |
| [Exclusion zone](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | keeps a structure set away from another one. |
| [Biome tag for a structure](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | the list of biomes where the structure may appear, kept as a tag. |
| [Spawn override](../skills/minecraft-terms-worldgen-building/references/structure-terms.md) | replaces the natural mob list inside the structure. |
| [Density function](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | a formula that gives a number for each position. |
| [Final density and noise router](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | the router names which function does what job. |
| [Continentalness, erosion, peaks and valleys](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | three large maps. Continentalness: how far inland. |
| [Spline](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | a curve that turns a noise value into a height, with flat parts and steep parts where you want them. |
| [3D noise and overhangs](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | noise that also changes with height, so land can curl over itself. |
| [Octaves (fractal noise, fBm)](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | several noises added together, each finer and weaker. |
| [Domain warping](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | shifting the coordinates with one noise before reading another. |
| [Ridged noise](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | the absolute value of a noise turned upside down, which gives sharp lines. |
| [Surface rule](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | the ordered list that decides which block covers the stone: grass, sand, gravel, bare rock. |
| [Stone depth (soil layers)](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | how many blocks below the surface a rule still applies. |
| [Noise threshold patches](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | use block A where a noise lies between two values, block B elsewhere. |
| [Steep slope exposure](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | soil cannot stay on steep faces, so rock shows. |
| [Vertical gradient](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | a random mix between two heights, from always A to always B. |
| [Strata](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | visible layers of different rock. |
| [Scree (talus)](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | broken rock gathered at the foot of a cliff. |
| [Noise caves and carvers](../skills/minecraft-terms-worldgen-building/references/terrain-terms.md) | noise caves come from the density itself: "cheese" (big rooms), "spaghetti" (long tunnels), "noodle" (thin tunnels). |

## Mobs and bosses

Skill: [`minecraft-terms-mobs-bosses`](../skills/minecraft-terms-mobs-bosses/SKILL.md)

| Term | Meaning |
|---|---|
| [Goal selector and priority](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The classic mob AI: a list of goals with a priority number. |
| [Brain: memories, sensors, activities](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The newer AI. Sensors write memories, memories allow behaviours, activities group behaviours into modes such as idle, fight or avoid. |
| [Memory with expiry](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | A stored fact that deletes itself after N ticks. |
| [Goal tick rate](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | Goals tick every other tick unless they ask for every tick. |
| [Aggro range](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | How close you must be before it picks a fight. |
| [Leash](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The farthest it will follow you from home before it gives up and goes back. |
| [Line of sight](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | It can only act on you if nothing solid is between you. |
| [Last known position](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | When it loses you, it goes where it last saw or heard you and searches there. |
| [Stimulus](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The event it reacts to: sound, sight, damage, light, an item. |
| [Neutral mob](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | Leaves you alone until you provoke it. |
| [Alert others](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | One member's fight becomes the group's fight. |
| [Attack token](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | Only the enemies holding a token may attack; the rest wait, circle or taunt. |
| [Preferred range](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The distance the mob tries to keep, by role. |
| [Kiting and gap closer](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | Kiting is hitting while staying out of reach. |
| [Pathfinding malus](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | A cost per block type for this mob's paths. |
| [Navigation](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The path system for its way of moving: ground, water, flying, climbing, amphibious. |
| [Ambient behaviour](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | Small things it does when no player matters: scratch, dig, sniff, sun itself. |
| [Daily schedule](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | What it does depends on the time of day. |
| [Predator and prey](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | Mobs have relations with each other, not only with the player. |
| [Flee threshold](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The health or loss at which it stops fighting and runs. |
| [Weighted attack selection](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The next attack is picked by weights that depend on distance, phase and what it just did. |
| [Input reading](../skills/minecraft-terms-mobs-bosses/references/ai-behaviour.md) | The enemy reacts to what the player starts doing, such as eating or drawing a bow. |
| [Skill check](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The boss tests something the player already learned on the way. |
| [Bullet sponge](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | An enemy whose only difficulty is how long it takes to die. |
| [Moveset coverage](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | Each attack owns a different zone: front, sides, back, near, far, above. |
| [Phase](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | A part of the fight with its own rules, usually started by a health threshold. |
| [Phase transition](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The short scene between two phases. |
| [Phase skip](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | Strong players do so much damage that a phase never happens. |
| [Escalation](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | It starts simple and adds one thing at a time. |
| [Intermission](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | A break between phases with a different task: survive, destroy, chase. |
| [Adds](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | Extra enemies that join a boss fight. |
| [Soft enrage](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The fight gets steadily harder to survive if it drags on. |
| [Hard enrage](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | A timer after which you lose. |
| [Arena](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The room is part of the boss: size, floor, cover, height, exits. |
| [Area denial](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | Making ground unsafe for a while, to move the player. |
| [Build-up](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | Signs of the boss before you meet it, and a small version of its trick. |
| [Intro](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The first seconds, when it shows itself. |
| [Boss bar](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The vanilla bar on top of the screen. |
| [Death sequence](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | The beat between the last hit and the reward. |
| [Reset](../skills/minecraft-terms-mobs-bosses/references/boss-fights.md) | What happens when everyone died or left. |
| [Telegraph](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | The enemy shows what it is about to do, early enough to act on it. |
| [Clean read](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | Each attack has its own start pose, so two attacks are never mixed up. |
| [Reaction window](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | The time between the first readable sign and the hit. |
| [Punish window](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | The recovery after an attack in which the enemy is open. |
| [Tracking](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | How much the attack still turns toward you during the wind-up. |
| [Attack string](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | Two to four attacks in fixed order, with its own rhythm. |
| [Delayed attack](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | The wind-up holds longer than the player expects. |
| [Counterplay](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | There is something the player can do about it: block, side-step, break line of sight, jump, interrupt. |
| [Stagger](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | A short state where the enemy is knocked out of its action. |
| [Weak point](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | A part that takes more damage, or the only part that takes any. |
| [Hitbox parts](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | One entity with several boxes: head, body, tail. |
| [Attack hitbox](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | The area and ticks in which the attack hurts. |
| [Off-screen attack](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | An attack from where the player is not looking. |
| [Fair damage](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | No unavoidable hits, no surprise one-hit kills, damage that matches how clear the warning was. |
| [Cheese](../skills/minecraft-terms-mobs-bosses/references/combat-readability.md) | A cheap trick that skips the fight: pillar up, dig a 1x2 hole, shoot from a boat trap. |
| [Hook](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | The one gameplay idea that makes this mob worth meeting. |
| [Silhouette read](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | You know what it is from the black outline alone. |
| [Shape language](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | Round forms feel safe, square forms feel heavy and stable, pointed forms feel dangerous. |
| [Read hierarchy](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | The order in which the eye gets the facts: friend or foe, then which one, then what it is about to do. |
| [Focal point](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | The one spot the eye goes to first, usually the head or the weak point. |
| [Ecological niche](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | Where it lives, what it eats, what it fears, when it is awake. |
| [Form follows function](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | Each body part is there because the creature uses it. |
| [Readable state](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | Calm, alert, attacking and hurt look different at a glance. |
| [Damage state](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | The body shows how hurt it is. |
| [Visual family](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | Members of a group share shapes, materials and an accent colour. |
| [Reskin](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | An existing mob with a new texture and higher numbers. |
| [Scale reference](../skills/minecraft-terms-mobs-bosses/references/creature-design.md) | Naming a known thing it is as big as. |
| [Enemy role](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | The job in a fight. Mike Stout's four extremes: swarmer (weak, close), near (tough, close, low damage), far (fragile, ranged, hurts), heavy (tough, ranged, hurts). |
| [Encounter mix](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | Which roles appear together, and on what terrain. |
| [Difficulty curve](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | How the challenge rises over time, with rests. |
| [Pacing](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | Build up, peak, rest, repeat. |
| [Player scaling](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | Adjusting the encounter to how many players are there. |
| [Opt-in danger](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | The player decides to start the hard fight, knowing it. |
| [Spawn weight and group size](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | The chance to be picked against the other mobs of that biome and category, and how many come together. |
| [Spawn cost](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | A budget that spreads a mob out: each one has a charge, and new ones need room in the energy budget. |
| [Mob cap and category](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | Each category has a limit on natural spawns: monsters 70, creatures 10, ambient 15. |
| [Spawn placement](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | The rule for the exact spot: on ground, in water, light level, block below. |
| [Despawn and persistence](../skills/minecraft-terms-mobs-bosses/references/encounters-spawning.md) | Hostile mobs vanish away from players. |

## Game systems and code

Skill: [`minecraft-terms-systems-code`](../skills/minecraft-terms-systems-code/SKILL.md)

| Term | Meaning |
|---|---|
| [Server-authoritative (never trust the client)](../skills/minecraft-terms-systems-code/references/code-architecture.md) | The server decides what happened. |
| [Logical side and physical side](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Physical: which program runs. |
| [Data-driven](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Content and numbers live in data files, the code only reads them. |
| [Tag and common tag](../skills/minecraft-terms-systems-code/references/code-architecture.md) | A named list of items, blocks, entities and so on, kept in JSON. |
| [Data components and NBT](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Since 1.20.5 item stack data is typed components instead of a free NBT tag. |
| [Data attachment and capability](../skills/minecraft-terms-systems-code/references/code-architecture.md) | An attachment stores extra data on an entity, chunk or block entity. |
| [SavedData](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Data saved with a dimension, in its own file. |
| [Datagen (data generation)](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Java code that writes the JSON files at build time. |
| [Event before mixin](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Use the loader's event for a hook if there is one. |
| [Mixin discipline (smallest injection)](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Change as little vanilla code as possible, in a way other mods can also use. |
| [Registry object and singleton](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Each block, item or effect type is registered once and shared by the whole game. |
| [Codec and StreamCodec](../skills/minecraft-terms-systems-code/references/code-architecture.md) | One definition that reads and writes a value. |
| [Payload](../skills/minecraft-terms-systems-code/references/code-architecture.md) | A small typed message between client and server. |
| [Datapack registry and data map](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Datapack registry: your own content type loaded from JSON with the world. |
| [Global loot modifier](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Adds to loot tables without replacing them. |
| [Attribute modifier](../skills/minecraft-terms-systems-code/references/code-architecture.md) | A named change to a vanilla stat such as speed, armor or damage. |
| [Damage type](../skills/minecraft-terms-systems-code/references/code-architecture.md) | A JSON entry that says what kind of damage it is, with a death message and tags. |
| [Config type](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Which side owns a setting and whether the server sends it to players. |
| [Game rule](../skills/minecraft-terms-systems-code/references/code-architecture.md) | A per-world switch changed with `/gamerule`. |
| [Soft dependency (optional integration)](../skills/minecraft-terms-systems-code/references/code-architecture.md) | The mod uses another mod if it is there and runs without it. |
| [Access transformer and access widener](../skills/minecraft-terms-systems-code/references/code-architecture.md) | A file that makes a private vanilla member reachable. |
| [Common module (multiloader)](../skills/minecraft-terms-systems-code/references/code-architecture.md) | Shared code in one module that knows only vanilla, with a thin module per loader. |
| [Tick budget](../skills/minecraft-terms-systems-code/references/code-quality.md) | The server has 50 ms for each tick, shared by the world and every mod. |
| [Dedicated server test](../skills/minecraft-terms-systems-code/references/code-quality.md) | Start the mod on a real server jar and join it. |
| [Game test](../skills/minecraft-terms-systems-code/references/code-quality.md) | A test that runs in a small real world and passes or fails. |
| [Definition of done (acceptance criteria)](../skills/minecraft-terms-systems-code/references/code-quality.md) | A list of checks agreed before work starts. |
| [Duplicate code (DRY)](../skills/minecraft-terms-systems-code/references/code-quality.md) | The same logic written in several places. |
| [God class](../skills/minecraft-terms-systems-code/references/code-quality.md) | One class that does far too much. |
| [YAGNI (speculative generality)](../skills/minecraft-terms-systems-code/references/code-quality.md) | Do not build for a future nobody asked for. |
| [Magic number](../skills/minecraft-terms-systems-code/references/code-quality.md) | A bare number with no name. |
| [Single source of truth](../skills/minecraft-terms-systems-code/references/code-quality.md) | Each value is stored in one place, everything else reads it. |
| [Throttling and staggering](../skills/minecraft-terms-systems-code/references/code-quality.md) | Do heavy work every N ticks, and not on the same tick for everyone. |
| [Cache](../skills/minecraft-terms-systems-code/references/code-quality.md) | Keep a result until its input changes. |
| [Dirty flag](../skills/minecraft-terms-systems-code/references/code-quality.md) | Marking data as changed so it gets saved or synced. |
| [Memory leak through static state](../skills/minecraft-terms-systems-code/references/code-quality.md) | Objects that stay referenced forever, such as players in a static map. |
| [Thread safety](../skills/minecraft-terms-systems-code/references/code-quality.md) | Game objects are changed only on the main thread. |
| [Dead code](../skills/minecraft-terms-systems-code/references/code-quality.md) | Code, files and assets nothing uses. |
| [Fail fast and useful logging](../skills/minecraft-terms-systems-code/references/code-quality.md) | Stop on bad input with a clear message. |
| [Backward compatibility and migration](../skills/minecraft-terms-systems-code/references/code-quality.md) | Old worlds and configs still work after an update. |
| [Semantic versioning and changelog](../skills/minecraft-terms-systems-code/references/code-quality.md) | `major.minor.patch`: breaking, new feature, fix. |
| [Procedure and locked element (MCreator)](../skills/minecraft-terms-systems-code/references/code-quality.md) | MCreator turns block-style procedures into Java. |
| [Vanilla baseline](../skills/minecraft-terms-systems-code/references/design-balance.md) | Use a vanilla item, mob or recipe as the measuring stick for every new number. |
| [Sidegrade](../skills/minecraft-terms-systems-code/references/design-balance.md) | An option that gives something and takes something, so it is different and not simply better. |
| [Progression gate (hard gate, soft gate)](../skills/minecraft-terms-systems-code/references/design-balance.md) | The thing a player must reach before the next content opens. |
| [Dominant strategy](../skills/minecraft-terms-systems-code/references/design-balance.md) | One option that beats the others in every situation, which makes the other options pointless. |
| [Power curve (cost curve)](../skills/minecraft-terms-systems-code/references/design-balance.md) | How power grows against cost or against progress. |
| [Hits to kill, time to kill (TTK)](../skills/minecraft-terms-systems-code/references/design-balance.md) | Balance by how many hits or seconds a fight takes, not by the size of the damage number. |
| [Core loop](../skills/minecraft-terms-systems-code/references/design-balance.md) | The actions a player repeats, where each one leads to the next and ends in progress. |
| [Meaningful choice (trade-off, opportunity cost)](../skills/minecraft-terms-systems-code/references/design-balance.md) | A choice where picking one thing gives up another, and the right answer depends on the situation. |
| [Risk versus reward](../skills/minecraft-terms-systems-code/references/design-balance.md) | Better rewards need more danger, effort or commitment. |
| [Power creep](../skills/minecraft-terms-systems-code/references/design-balance.md) | New content is slightly stronger each time until the old content is useless. |
| [Diminishing returns (soft cap)](../skills/minecraft-terms-systems-code/references/design-balance.md) | Each extra point of the same bonus is worth less than the previous one. |
| [Effective health](../skills/minecraft-terms-systems-code/references/design-balance.md) | Health and damage reduction combined: how much raw damage it takes to kill. |
| [Orthogonal design (distinct function)](../skills/minecraft-terms-systems-code/references/design-balance.md) | Options differ in what they do (range, area, mobility, timing), not only in numbers. |
| [Feedback loop (snowballing)](../skills/minecraft-terms-systems-code/references/design-balance.md) | Positive: success makes the next success easier. |
| [Endgame](../skills/minecraft-terms-systems-code/references/design-balance.md) | What there is to do once the main progress is finished. |
| [Double or halve](../skills/minecraft-terms-systems-code/references/design-balance.md) | When a number feels wrong, change it by a factor of two first, then refine. |
| [Softlock](../skills/minecraft-terms-systems-code/references/design-balance.md) | The game still runs but the player can no longer progress. |
| [Vanilla-plus](../skills/minecraft-terms-systems-code/references/design-content.md) | Content that could be added to the base game without changing its style. |
| [Emergent gameplay](../skills/minecraft-terms-systems-code/references/design-content.md) | Simple rules combine into situations nobody scripted. |
| [Signature feature through design pillars](../skills/minecraft-terms-systems-code/references/design-content.md) | Three to five things the mod is about. |
| [Feature creep](../skills/minecraft-terms-systems-code/references/design-content.md) | Features keep being added past what the thing is for. |
| [Vertical slice](../skills/minecraft-terms-systems-code/references/design-content.md) | One small feature finished through every layer to near-final quality. |
| [Sink and faucet](../skills/minecraft-terms-systems-code/references/design-content.md) | Faucets create a resource, sinks remove it. |
| [Renewable resource](../skills/minecraft-terms-systems-code/references/design-content.md) | Can be obtained forever in Survival without glitches or commands. |
| [Loot pool, weight, rolls](../skills/minecraft-terms-systems-code/references/design-content.md) | A loot table has pools. Each roll of a pool draws one entry, and chance is weight divided by the pool's total. |
| [Bad luck protection (pity)](../skills/minecraft-terms-systems-code/references/design-content.md) | Something that limits very long dry streaks. |
| [Multi-purpose item](../skills/minecraft-terms-systems-code/references/design-content.md) | Mojang's design booklet asks for items with broad use, because inventories are already full. |
| [Depth versus complexity](../skills/minecraft-terms-systems-code/references/design-content.md) | Complexity is what the player must learn and track. |
| [Onboarding](../skills/minecraft-terms-systems-code/references/design-content.md) | How a new player learns the mod in the first minutes. |
| [Discoverability](../skills/minecraft-terms-systems-code/references/design-content.md) | The player can find out that a feature exists and how to reach it. |
| [Advancement](../skills/minecraft-terms-systems-code/references/design-content.md) | The vanilla goal tree, driven by criteria and triggers in JSON. |
| [Recipe viewer support](../skills/minecraft-terms-systems-code/references/design-content.md) | Custom recipes appear in JEI, EMI or REI. |
| [Grind](../skills/minecraft-terms-systems-code/references/design-content.md) | Repeating a task for reward after it stopped being interesting. |
| [Degenerate strategy (exploit)](../skills/minecraft-terms-systems-code/references/design-content.md) | Players find the most efficient way, even if it ruins their own fun. |
| [Naming convention](../skills/minecraft-terms-systems-code/references/design-content.md) | One pattern for all names, for players and in code. |
