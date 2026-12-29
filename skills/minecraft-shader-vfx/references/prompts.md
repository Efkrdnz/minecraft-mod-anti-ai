# Vague request to exact request

Find the family, copy the exact version, change the numbers. Do not drop them.

Contents: a shader in the mod, pixel look, uneven, attacks, zones, screen, mobs and items.

## A shader in the mod

| Term | One line |
|---|---|
| core shader | the json + vsh + fsh a mod registers itself |
| render type | the bundle of shader, texture, blend and depth settings for a batch of quads |
| vertex data / per-quad data | age and seed sent inside the vertices, not as a uniform |
| uniform | one value for the whole draw call |
| mask texture | drawn pixels that hold data: life, shade |
| fallback path | the sprite version that runs when a shader pack is on |
| shader pack | replaces all world shaders |
| texel | one pixel of the texture, the smallest unit allowed to change |
| stepped time | the picture changes every N ticks, not every frame |
| hot reload | reload shaders without a restart |

### 1. First shader in a mod

Vague: "Add a shader to my mod, make the ability effect look nice."

Precise:
> NeoForge 1.21.1, mod id `examplemod`. Register one core shader `examplemod:scar` in `RegisterShadersEvent` and build one
> `RenderType` with `NEW_ENTITY`, no blending, no cull, texture blur off. Draw a 2x2 block
> quad at the hit position in `RenderLevelStageEvent` `AFTER_BLOCK_ENTITIES`. 32x32 drawn mask, 4 colours, discard for holes, one
> change every 2 ticks, 20 ticks long. Send age step and seed in the vertex colour. When `IrisApi.isShaderPackInUse()` is true, draw the finished
> frames with `RenderType.entityTranslucent` and full-bright light instead. Add a client command to test it.

### 2. Shader pack problem

Vague: "My effect disappears when I turn on a shader pack, fix it."

Precise:
> Forge 1.20.1 with Oculus. My custom `ShaderInstance` is invisible while a pack is on, because Oculus turns off colour and
> depth writes for shaders it does not own. Do not try to bypass it. Add a fallback: same quads, same timing, vanilla
> `entityTranslucent` with a 6-frame strip made from the same mask. Check the pack state every frame, not at startup.

### 3. Only a texture is needed

Vague: "Write a shader for a glowing magic orb."

Precise:
> No shader. A 16x16 sprite with 4 hand-drawn frames, 3 ticks each, billboarded, full-bright, plus 3 to 5 small spark
> particles. The frames never differ per instance, so a shader would only cost compatibility.

### 4. MCreator

Vague: "Add a shader to my MCreator project."

Precise:
> MCreator 2025.x, Forge 1.20.1 generator, mod id `examplemod`. Put hand-written Java in `yourname.examplemod.vfx`, outside
> `net.mcreator.examplemod`. Use `@Mod.EventBusSubscriber(modid = "examplemod", value = Dist.CLIENT)` so no generated file changes.
> Shader files go to `src/main/resources/assets/examplemod/shaders/core/`. Then give me the one line for a custom code
> snippet in a client-side procedure.

### 5. Porting

Vague: "Move this to 1.21.5."

Precise:
> Port the `scar` effect from NeoForge 1.21.1 to 1.21.5. Delete the program JSON and build a `RenderPipeline`, registered in
> `RegisterRenderPipelinesEvent`. Keep mask, palette, step logic and quad positions unchanged. Replace the Iris fallback
> check with `IrisApi.assignPipeline(pipeline, IrisProgram.ENTITIES_TRANSLUCENT)` and keep the finished-frame texture for it.

### 6. Debugging

Vague: "The effect doesn't show up."

Precise:
> The quad is invisible with no shader pack installed. First draw the same vertices with `RenderType.entityTranslucent` and tell
> me whether that shows. If yes, reduce the fragment shader to one flat colour. If that also shows, output UV, step and seed
> as colours one at a time. Report which step failed before changing anything else.

## Pixel look

Use the words on the right. Each number can be changed, but do not drop it.

| Vague | Precise |
|---|---|
| "make the shader pixelated" | "snap to a texel grid of 16 per block, worked out from the quad's size in blocks" |
| "the pixels look stretched" | "square texels: grid = size in blocks x 16 on each axis" |
| "use fewer colours" | "one brightness value, 5 shades, colours from a drawn ramp texture" |
| "better colours" | "hue-shifted ramp, 10 to 20 degrees per shade, no pure black or white" |
| "make it choppy like vanilla" | "held frames, 2 ticks each, scroll by whole texels" |
| "it looks blurry" | "cutout alpha, no smoothstep on the edge, no blur on the texture" |
| "it flickers far away" | "halve the grid once a texel is smaller than a screen pixel" |
| "it swims when I move" | "anchor the grid to the effect's origin, not to the camera or the screen" |
| "it looks pasted on" | "world light on the dark shades, only the top 2 shades glow, world fog last" |
| "add dithering" | "2x2 ordered dither on one dark seam only, in texel space, width 0.3" |

### Full examples

**Before:** "Make a cool fire slash shader."

**After:** "Fire slash on a 3 x 2 block quad, 16 texels per block. Use `pixel_look.glsl` in its step
order. 5-shade ramp texture from dark plum to pale yellow, uneven cuts, brightest shade on about 10% of
the texels. Cutout only. 7 frames of 2 ticks: the edge scrolls 1 to 2 whole texels per frame, and the
slash ends by losing pieces from its weak end, not by fading. Top 2 shades full-bright, the rest lit by
the world, fog last. Thick on one end, torn on the other, different on each cast."

**Before:** "Make a nice shader for the portal."

**After:** "Portal quad of 2 x 3 blocks, 16 texels per block. Use the `pixel_look.glsl` steps in order.
5-shade ramp texture from navy to pale violet, uneven cuts. 4 ticks per frame, the scroll moves 1 whole
texel per frame. A 2x2 dither is allowed between the two darkest shades and nowhere else. Hard cut edge,
broken in a few places. Only the brightest shade glows, the rest takes world light, fog last."

### Say what to leave out

`No bloom, no additive glow, no smooth gradient, no per-frame motion, no fwidth anti-aliasing on the
edge, no gl_FragCoord pixelation.`

## Uneven

### Words

| Say | Means here |
|---|---|
| asymmetric, lopsided | one side 1.6 to 2.4 times heavier |
| hero spike, hero shard | one element clearly bigger than the rest |
| big, medium, small | 1 big, 3 medium, 5 small |
| broken edge, chipped | bites of 1 to 3 texels |
| gaps, open ring | 10 to 20 percent missing, unequal |
| off-centre focus | brightest point 0.3 of the radius toward the aim |
| domain warping | shape read 1 texel beside itself |
| value noise, blob size | blobs of 3 to 6 texels |
| alpha erosion, dissolve | texels vanish in clumps, none half transparent |
| directed erosion | starts at one side |
| per-cast seed | each cast looks different, all players see the same |
| staggered timing | parts start 0 to 2 ticks apart |
| mask | hand-drawn PNG that carries shape and order |
| static, television noise | too much, too fine: the mistake on the other side |

### Rewrites

**"Make a cool shockwave shader"**
> Ground quad 3 x 3 blocks, 48 texels, cutout, 4 dust colours, 12 ticks. Ring radius by table 7, 12, 16,
> 18, 19, 20 texels. Twice as thick toward the caster's aim as behind. Radius wanders 7 percent with 5
> bumps, 7 unequal pieces with 16 percent missing, rim chips 1.5 texels deep. From tick 3 it erodes in
> 5-texel clumps, back side first, the next clumps one step darker. Seed per cast from the server.
> World-lit. No glow, no fade, no second ring.

**"The shockwave looks fake, make it more natural"**
> The ring is a perfect circle now. Make it twice as thick toward the aim (asymmetric), leave 16 percent of
> the rim open in unequal gaps, let the radius wander 7 percent. It does not fade: it erodes from back to
> front in 5-texel clumps (directed erosion). A different seed per cast. 48 texels, 4 colours, 12 ticks. No glow.

**"The explosion looks like a star icon"**
> Nine pieces of unequal width around the burst. One hero spike at full length, the other eight at 25 to
> 75 percent, each tip off its own middle. Body 2 texels behind the hit point, hot core a third of the
> radius toward the aim. Peak on tick 2, one palette step cooler on tick 3, tips erode first until tick 7.

**"Projectile is just a glowing ball"**
> 16-texel orb, 4 flat tones, no glow. Hot spot a third of the radius toward flight, torn tail behind it
> with 3-texel holes. A new drawing every 3 ticks from seed plus frame number. Quad stays upright, the
> flight direction goes to the shader.

**"Every cast looks the same"**
> Send an int seed with the cast packet. Use it for the gap positions, the hero spike and the erosion order,
> not only for flicker. Put it in the vertex colour, so that several casts in one batch keep their own.

**"Make the slash look hand-drawn"**
> The shader does not compute the shape. Draw a 32 x 16 mask by hand: red channel is the shade (3 steps),
> green channel is the order of appearing. The shader only colours it, opens it from end to end in 3 ticks,
> and from tick 3 erodes it from where the swing began. No half transparent texel.

**"Magic circle, but not so perfect"**
> Keep the geometry exact: it is a drawn seal. Break the state instead. Runes light up in uneven order, 0 to
> 2 ticks apart, one stays dark, one line segment is worn away by 3 texels. Outer edge equals the hit area.

**"Add more noise to it"** (usually the wrong request)
> Do not add layers. One noise with 5-texel blobs, used once for the edge and once for erosion. If it still
> looks computed, change the direction, the hierarchy or the gaps first.

## Attacks

Words used below: slash arc, draw-cut, trail, beam, bolt, chain hop, afterimage, speed slivers, impact star,
dark tick (a frame in reversed colours), crack, dust front, ramp, seed, texel, wind-up, hold, sliver.

| Vague | Exact |
|---|---|
| "make a cool sword slash" | "`slash_arc` on one plane tipped 35 degrees, 56x36 texels, ramp `frost`, life 6 ticks. Tick 0 shows 62 percent of the arc, tick 1 all of it, then the inside tears out in slivers and the outer edge goes last. Mirror every second swing, slants 18, -26, 34, -9. No glow, no particles along the arc." |
| "anime style one hit kill cut" | "`cut_line` 96x14 texels, slant 17 degrees, hangs 4 ticks with nothing else moving. Tick 5: all damage, halves slide apart by unequal amounts, one 24x24 star per target a tick apart, dark tick on the last only." |
| "fireball with a nice trail" | "Entity with an `orb_core` billboard, 20x16 texels, redrawn every 2 ticks, mass forward, and a 10-texel `trail` ribbon, 56 texels long, whose marks stay in the world. On hit: 40x40 star along the flight, the trail burns off in 6 ticks." |
| "big energy beam like in anime" | "5 ticks of a growing core, then one camera-facing `beam` ribbon, 30 texels wide, ramp `gold`. Opens thread, two thirds, overshoot, 86 percent. Marks flow 3 whole texels per tick. Closes in 4 ticks into threads. No outer glow ribbon." |
| "chain lightning" | "One `bolt` ribbon per hop, 28 texels wide, hops 2 ticks apart, life 6, redrawn every 2 ticks, long stroke and short cut-back in pairs, a twig on one kink in three. Server sends target ids and one seed. 24x24 star per target." |
| "dash with shadow clones" | "Three stored poses at ticks 0, 2 and 4, lives 8, 10 and 12, `afterimage` with ramp `void`, columns 1 to 3 only, dissolving feet first in 5x2 clumps of skin texels. `dash_streaks` once at tick 3. Nothing within 0.8 blocks of the camera." |
| "make hits feel stronger" | "Keep the star at 24x24. Finisher only: 40x40, life 8, dark tick, target held 3 ticks, knockback after the hold, 4-tick shake for the attacker. All other hits lose their shake and tint." |
| "ground pound that breaks the floor" | "`ground_crack` 96x96 texels laid over the block tops: 36, 82, 100 percent on ticks 0, 1, 2, one arm twice as long, glow gone by tick 14, thin ends close from tick 40. `slam_wave` in `dust`, 13 pieces, a quarter missing. 12 particles of the floor block." |
| "it looks too AI / too symmetric" | "Name the hero part and make it 1.5 times longer. Remove a quarter of the pieces. Give the two edges different step lengths. Move the core 2 texels off centre. Then run `scripts/irregularity.py`." |
| "it looks too smooth" | "Snap to 16 texels per block before any maths, 5 ramp colours, whole ticks, discard instead of alpha, no additive blend." |

## Zones

| Vague | Say this |
|---|---|
| "Make a cool shield" | Personal ward: 11 loose glass plates of different sizes, 0.7 to 1.1 blocks from the body, gap at the right back. Plates arrive 0 to 6 ticks apart. On a hit only the plate on that side is pushed in 2 texels and cracks from an off-centre point. 4 colours, 16 texels per block. No sphere, no edge glow |
| "A bubble around me" | Standing dome, radius 4, almost empty: broken slanted strokes, dense near the ground and near the viewer, bare areas of 2 to 3 blocks. Uneven foot of 1 to 4 texels. Hit: clumps that swell 3 ticks and are gone after 10 |
| "Anime power aura" | Power aura: 4 flat flame cards behind the body, 47, 34, 27 and 21 texels high, plus 2 low outlines in front. Hot band on the left side of each tongue only. Climbs 2 or 3 whole texels every 2nd tick. The body is never covered. In first person only flames near the feet |
| "Explode when powering up" | Onset: strength 0 to 1 in 6 ticks, tall cards first, 6 dust pieces of the block below, one heavy sound on tick 0. No screen flash, no ring |
| "Open a portal" | Rift: a tear along a crooked spine, 2 x 3.5 blocks. Hairline runs to full length in 5 ticks, then it is pulled apart in 8. One bright lip, one dark lip, 3 or 4 side cracks. Inside: three star layers with real depth, no spiral |
| "Magic circle" | Ground sigil as a drawn stroke map, 64x64 for 4 blocks: one long blade off the middle, a hook around one side only, 4 different small notes, a third of the outside open. Drawn stroke by stroke in 18 ticks, never spins |
| "Show the danger area" | Zone rim around a lopsided patch of blocks, reach 4.25 from a block centre, one big lobe with a thick rim, far side thin and broken, barbs leaning one way. Last 24 ticks: hatching creeps from the edge to the middle in 15 steps. Same block test for the damage |
| "Make a domain expansion" | Domain, radius 12. One idea in one sentence first, own design. Floor spreads 20 ticks, shell closes from the ground up from tick 8 to 32, inside sky with **one** off-centre landmark, two close dark steps and one bright accent under 3 percent. Breaks patch by patch, top first. No white flash |
| "Gather energy" | Charge-up in 4 stages at ticks 0, 12, 26 and 44: shards arrive one by one, 70 percent from below, the core is a faceted lump with 6 or 7 unequal flat facets. Size jumps with the stage. No ball, no beam |
| "Summon a shadow soldier" | Summon: lopsided shadow pool in 10 ticks, 5 torn strips of different height rise 0 to 4 ticks apart, creature visible at tick 18 behind them, strips tear from the ground up at tick 22 |
| "Make it look less AI" | Name what repeats: equal gaps, equal sizes, everything starting together. Then: one part 1.5 times larger, one third missing, delays of 0 to 6 ticks, no rotation, no pulse |
| "Too bright" | Brightest colour on under 5 percent of the texels, first person lane of 22 degrees empty, hits last 3 ticks |
| "I can see the loop" | Give every part its own beat (7, 11, 17 ticks), change the seed per trip, add pauses. No common period |
| "Invisible with a shader pack" | Fallback path: same mesh, baked sheet, `entityCutoutNoCull`, chosen each frame by `ShaderPacks.active()` |

### A complete request

> Personal ward for an ice mage: `ward_plate` recipe, ramp `2A4460 5B8FB0 A6D6DE F4F8EC`, same radius, 9 plates
> (leave out the top one and the right back one). On a hit the crack stays bright for 4 ticks. In first person only
> the edges. With a shader pack on, the `ward_plate` sheet baked again with the same ramp.

## Screen

Vague request, then the version to build from.

| Vague | Precise |
|---|---|
| Add a cool shockwave to the ultimate | Pixelated shockwave on the finisher only: `screen_shockwave`, 7 ticks, radius fast then slow, 3 x 3 pixel chunks, push 6 whole big pixels, 13 uneven wedges with gaps, no blur, no second ring. Scaled by Distortion Effects |
| Make the domain look epic | Palette shift: five-colour ramp dark plum to dull peach, spreads from the caster in blocks over 10 ticks, no dither, enemies and telegraphs stay readable, ends when the player leaves the zone |
| Add a red flash when hit | Directional hit edge: only the side of the attacker, depth 44-44-30-16 big pixels, dull red multiplier in three bands, no full-screen fill, only if the attacker is off screen |
| Freeze effect on screen | Frost edge: drawn overlay, three sheets, four different corners, square texels, middle 60 percent empty, step up every 20 ticks, no alpha fade |
| Anime impact | Impact frame: 2 ticks, three flat tones, ink lines, about a quarter of 67 uneven wedges, clear area around the hit, once per second at most, off with Hide Lightning Flashes |
| A portal that bends space | Rift: upright 2 x 3 block quad, 16 texels per block, jagged outline, widest below the middle, one strong rim, background pulled in by 3 and 1 whole texels, depth check so mobs in front do not smear |
| Retro filter | Low-resolution pass: 240-line grid, 8 steps per channel, nearest sampling, for 40 ticks while stunned, HUD stays sharp |
| Dark vignette for low health | Uneven vignette: three multiplier bands, depths 26-22-20-14, torn edge from the seed, depth changes every 5 ticks in two steps, no sine pulse |
| Add chromatic aberration and bloom | Neither fits a pixel game. For impact use the impact frame; for heat or magic push whole pixels with `world_ripple` |

### Block to add to any screen effect request

```
Reads the scene: yes / no. If no, use a drawn overlay, no shader.
Grid: 240 lines (screen) or 16 texels per block (world). Whole-pixel offsets, texelFetch only.
Time: whole ticks, listed value per tick. No sine, no alpha fade.
Asymmetry: uneven wedges or columns, gaps, own depth per side, seed from the server.
Colours: listed ramp, at most 5.
Hook: after the level before the hand (world), after the hand before the HUD (screen).
Off switch, Distortion Effects slider, one full-screen brightness change per second.
Ends on death, logout and dimension change.
Fallback without shader: <sprite or overlay>.
```

## Mobs, items, blocks, GUI

Each pair: what people type, what to build from.

**"make the mob die in a cool way"**
> Pixel dissolve in the mob's own 64x64 texels, 20 ticks, one step every 2 ticks, 5-texel clumps,
> a different seed per limb, eyes last. Ember edge, 2 colours, 1 to 2 texels wide. No fade, no particles
> ring. It stays upright: `getFlipDegrees` 0. Shader pack fallback: the ender dragon's two passes with a baked mask.

**"make it flash when hit"**
> Hit flash, 4 ticks: tick 1 the whole mob in 4 cream tones that follow its own shading,
> then it breaks off in clumps. No white overlay over everything, no fade out.

**"frozen effect"**
> Frost overlay that grows in 12 steps to 60 percent, 4-tone ice ramp by the texture's own brightness, pale
> creeping rim of 1 texel, snow only on faces that look up. The face must stay recognisable.

**"burning but not realistic"**
> Charring: texels turn to 4 charcoal tones from the seed outward, burning front 1 to 2 texels, full-bright, leftover
> embers in 3-texel clumps that change every 4 ticks, each on its own beat. No fire sprites on the body, no orange glow, no smoke column.

**"possessed, shadow version"**
> Shadow takeover: the mob's own drawing in 4 blue-black tones, never pure black, wisps that climb one texel every
> 5 ticks, and drawn eyes as a separate `eyes` layer in one warm colour. No smoke particles, no purple.

**"a glint that is not purple"**
> Own item shine: a torn band, 2 to 3 texels, runs from hilt to tip in whole texels, 1 second,
> then 3.5 seconds of rest. Gilt colours. Outline stays dark. `isFoil` returns false.

**"charged sword, energy filling up"**
> Charge ramp from hilt to tip in 16 steps, 4-tone forge palette laid over the sword's own shading, front brighter, torn
> by 3-texel clumps. At full charge about one texel in ten spits every 3 ticks. No aura around the item.

**"block glows when active"**
> Light runs through drawn channels on two faces: 16x16 mask drawn as letters, order from the source,
> one pulse of 3 texels and a smaller one close behind, a step every 3 ticks. Unlit channels stay visible as
> dark grooves. Light sampled from the neighbour block.

**"nicer cooldown"**
> The icon returns from the bottom, row by row in its own 16 texels, edge torn by one texel, spent part in 4 cold
> greys that follow the icon's shading. One bright row at the edge. No see-through black square, no smooth pie.

### Words that pull the look the wrong way

| Avoid | Say instead |
|---|---|
| glow | which texels are full-bright, how many tones |
| smooth dissolve | stepped, clumps of N texels |
| energy | what it is made of: embers, sparks, frost, light in grooves |
| aura around the item | what changes on the item itself |
| transparent, ghostly | which texels are missing |
