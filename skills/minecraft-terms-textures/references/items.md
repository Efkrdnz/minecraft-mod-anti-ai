# Item sprites

Words for the shape and job of a 16x16 item. For the drawing steps, use
`minecraft-item-block-textures`.

## Contents
Silhouette · Readability at 1x · Diagonal composition · Visual weight ·
Exaggeration · Focal point · Shared skeleton · Material tier progression ·
Design motif · Tint layer · State variants

## Silhouette (siluet) `general`
- **Meaning**: the item's outer shape filled with one color.
- **Changes**: the item is recognised before any shading. Replaces the AI habit of adding detail inside a vague blob.
- **Prompt**: `Show me the silhouette first: one flat color on a 16x16 grid, no shading. I should be able to name the item from it. Offer 3 different silhouettes.`
- **In Minecraft**: test the silhouette against its neighbours in the mod: two potions with the same bottle will be mixed up in a chest.
- **Overuse**: raw materials (dust, ingot, nugget) share simple shapes on purpose; making each one unique breaks the family.

## Readability at 1x (gerçek boyutta okunabilirlik) `general`
- **Meaning**: how fast the item is recognised at real size, not zoomed in.
- **Changes**: details that only work in the enlarged preview get cut. AI only ever looks at the enlarged version.
- **Prompt**: `Judge at 1x and 2x, not at 16x zoom. Preview on slot gray #8b8b8b, on near-black and on white. Remove any detail you can't see at 2x.`
- **In Minecraft**: at GUI scale 2, a 16x16 item is 32 screen pixels wide. The slot gray above is the usual value; pick it from your own screenshot if it must be exact (verify).
- **Overuse**: a big showpiece model held in the hand may carry detail that the slot can't show.

## Diagonal composition (çapraz duruş) `minecraft`
- **Meaning**: long items run from bottom-left (handle) to top-right (head or tip).
- **Changes**: more length in the same 16x16 and correct holding in the hand. Replaces the upright, centred sword.
- **Prompt**: `Tool pose: handle end at bottom-left, head at top-right, 45 degree axis, 1 px free margin at the corners. Use parent minecraft:item/handheld.`
- **In Minecraft**: `item/handheld` turns the sprite for a diagonal tool; on `item/generated` the same art is held flat.
- **Overuse**: ingots, food and gems are not tools. Give them a low, resting pose or a slight tilt.

## Visual weight (görsel ağırlık) `general`
- **Meaning**: how heavy an item or one of its sides feels, from its area and darkness.
- **Changes**: items in a set look the same size in a chest. Replaces a mix of tiny and slot-filling icons.
- **Prompt**: `Match visual weight across the set: each main item fills about 90-130 of 256 pixels, small drops 30-60. Mass sits slightly low, not floating in the centre.`
- **In Minecraft**: nuggets and seeds are small on purpose, so the slot itself shows value. The counts above are a starting guide, not a vanilla rule.
- **Overuse**: equalising everything hides the difference between nugget and ingot.

## Exaggeration (abartma) `general`
- **Meaning**: drawing the important part larger than real life.
- **Changes**: a hammer reads as a hammer. Replaces correct but unreadable proportions.
- **Prompt**: `Exaggerate the identifying part: the hammer head is 9x6 px and the handle only 2 px wide. Drop the rivets if they don't fit.`
- **In Minecraft**: axe heads, keys, needles, mushroom caps and gems on staffs all need it.
- **Overuse**: every part oversized means nothing is important, and weapons turn into toys.

## Focal point (odak noktası) `general`
- **Meaning**: the one place with the highest contrast and most detail.
- **Changes**: the eye lands somewhere. Replaces equal detail everywhere.
- **Prompt**: `One focal point: the gem in the guard. The strongest light-dark jump and the accent color appear only there; the blade stays in 3 calm shades.`
- **In Minecraft**: also helps on machine blocks: the front face has it, side faces do not.
- **Overuse**: materials you carry by the stack (dust, planks) don't need one.

## Shared skeleton, base sprite (ortak iskelet, temel sprite) `general`
- **Meaning**: one base drawing used by a whole family, with the same angle, length, grip and guard position.
- **Changes**: tools look like they come from one smith. Replaces five swords with five angles.
- **Prompt**: `Make one sword skeleton grid. All tiers keep its angle, tip, grip and pommel positions; only the material ramp and 1-4 upgrade pixels change.`
- **In Minecraft**: do it per tool type for the whole mod. The same handle ramp and width on sword, pickaxe, axe, shovel and hoe.
- **Overuse**: boss weapons and artifacts deserve their own shape.

## Material tier progression (kademe ilerleyişi) `general`
- **Meaning**: each tier looks more valuable through value, contrast and small shape upgrades.
- **Changes**: tier 1 and tier 4 are told apart in the hotbar without the tooltip. Replaces hue-rotated copies.
- **Prompt**: `Tier plan: T1 dull, 1 highlight pixel; T2 more contrast, 2 highlights and a longer guard; T3 saturated midtone, 3 highlights and a 1 px gem. Compare all tiers in grayscale: they must still differ.`
- **In Minecraft**: applies to armor icons and worn layers together.
- **Overuse**: if every tier adds spikes, the last one is unreadable. Mostly swap, rarely add.

## Design motif (ortak motif, imza detay) `general`
- **Meaning**: one small repeated element (a notch, stripe, rivet pair, leaf) that marks everything in a set or mod.
- **Changes**: gives the mod an identity. Replaces decoration invented anew for every item.
- **Prompt**: `Set motif: a 2 px diagonal notch in brass #c98f3a. It appears once on every tool, armor piece and machine of this set, at the same angle.`
- **In Minecraft**: it must survive at 16x16: 2-4 pixels is the right size. Worn armor and its icon carry the same motif.
- **Overuse**: on raw materials and food it becomes a logo.

## Tint layer, grayscale layer (renklendirme katmanı, gri tonlu katman) `minecraft`
- **Meaning**: a gray texture that the game multiplies by a color set in code.
- **Changes**: 16 dye variants share one good drawing. Replaces 16 hand-shifted PNGs, or a tint over an already colored sprite, which goes muddy.
- **Prompt**: `Draw layer0 as the tinted part in 4 light grays (#7a7a7a to #f0f0f0) and layer1 as the untinted parts (cork, buckle, metal) in full color.`
- **In Minecraft**: in `item/generated`, `layer0` has tint index 0, `layer1` index 1. Register with `RegisterColorHandlersEvent.Item` (Forge, NeoForge) or `ColorProviderRegistry.ITEM` (Fabric). Block faces need `tintindex`. In 1.21.4+ item tints moved into the item model definition.
- **Overuse**: tinting one gray gem into eight "different" ores is the recolor tell in code form.

## State variants (durum varyantları) `minecraft`
- **Meaning**: small changes to the drawing for each state of the item: charged, empty, pulling, broken.
- **Changes**: the player reads the state from the icon. Replaces a tooltip line or a color overlay.
- **Prompt**: `Draw 3 states on the same skeleton: empty, half, full. Change only the 6 pixels of the vial, nothing else. Give me the model overrides too.`
- **In Minecraft**: 1.20.1 and 1.21.1 use `overrides` with predicates in the item model and `ItemProperties.register`; the last matching entry wins, so list low thresholds first. 1.21.4+ uses item model definitions instead.
- **Overuse**: ten steps nobody can tell apart. 3-4 states are plenty.
