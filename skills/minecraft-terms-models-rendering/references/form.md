# Form: what the shape says before any texture

Read this for the shape of a block, item, mob or prop. Numbers marked *measured* come
from the vanilla 1.21.1 block models (method in `sources.md`).

Contents: Silhouette, Blockout, Primary / secondary / tertiary forms, Element count,
Painted detail, Areas of rest, Focal point, Shape language, Chunky proportions, Scale
reference, Inset and overhang, Negative space, Controlled asymmetry, Visual weight,
22.5 degree step, Greeble.

### Silhouette (siluet) `general`
- **Meaning:** the outline of the object when it is filled with one flat color.
- **What it changes:** the thing is recognised at 16 blocks and as a hotbar icon. Replaces
  the AI habit of a plain box that only its texture or its glow identifies.
- **Prompt line:** `Design the silhouette first: filled in solid black, it must be recognisable from the front, the side and the 30/225 GUI angle. Give it exactly one feature that breaks the box outline.`
- **In Minecraft:** Blockbench Solid view (press Z) hides the texture. The default block
  GUI view is `"rotation": [30, 225, 0]` at scale 0.625 in `block/block`.
- **Overuse:** pushing it adds horns and spikes to everything. Building blocks (bricks,
  planks) should stay full cubes; their job is to tile.

### Blockout (kaba model, blockout) `general`
- **Meaning:** a rough version from a few big boxes, used to judge size and shape before detail.
- **What it changes:** proportion errors get fixed while they are cheap. Replaces the
  one-pass AI model that is detailed and wrongly sized.
- **Prompt line:** `Start with a blockout of 3-5 cuboids in one flat color. Stop and list each cuboid's from/to. Add detail only after the proportions are accepted.`
- **In Minecraft:** use whole-pixel sizes; put it in the world beside a door, a fence and a player.
- **Overuse:** pointless for a full-cube block or a flat `item/generated` item.

### Primary, secondary, tertiary forms (ana, ikincil, üçüncül formlar) `general`
- **Meaning:** primary forms make the outline, secondary forms split it into medium
  chunks, tertiary forms are the small accents.
- **What it changes:** gives a clear big-medium-small rhythm. Replaces many same-sized
  boxes that read as noise.
- **Prompt line:** `Use 1-2 primary cuboids for the mass, 2-3 secondary cuboids at about a third of that size, and at most 2 tertiary details, both on the focal side.`
- **In Minecraft:** tertiary detail is mostly texture pixels. The vanilla anvil is four
  cuboids: base, step, neck and top.
- **Overuse:** forcing three levels on a small prop. A lantern needs a body, a cap and a handle.

### Element count, cube count (küp sayısı, küp bütçesi) `minecraft`
- **Meaning:** how many cuboids the model may use. Other games call this a polygon budget.
- **What it changes:** a hard ceiling stops the biggest tell in generated models: 40 small
  boxes doing the work of one texture. *Measured:* vanilla block models that define their
  own elements have a median of 2; among models with more than one element the median is 4
  and 90% have 8 or fewer; the maximum is 16 (four sea pickles).
- **Prompt line:** `Budget: at most 6 elements. If you need more, turn the smallest ones into texture pixels.`
- **In Minecraft:** entries in `elements`; Blockbench calls them cubes. Reference points:
  slab 1, stairs 2, lectern 3, anvil 4, hopper 7, campfire 7, cauldron 13. For mobs use the
  counts in `minecraft-entity-design`.
- **Overuse:** a budget of 1-2 on a machine that has to show moving parts makes a crate.

### Painted detail (dokuya çizilmiş detay) `general`
- **Meaning:** rivets, seams, panel lines and bevels are drawn in the texture, not built.
- **What it changes:** crisp pixels in place of sub-pixel cubes, and less z-fighting. The
  Blockbench style guide states the same rule: most detail belongs in the texture.
- **Prompt line:** `Model only what changes the outline. Draw bolts, planks, seams and the 1 px edge highlight in the texture.`
- **In Minecraft:** a fake bevel is one lighter pixel row on the top edge and one darker on
  the bottom. Drawing rules: `minecraft-item-block-textures`.
- **Overuse:** painting deep holes or thick handles that clearly should have depth.

### Areas of rest (dinlenme alanı, sade yüzey) `general`
- **Meaning:** large calm surfaces left without detail on purpose.
- **What it changes:** the detailed spot becomes visible. Replaces even detail everywhere,
  which is how a generator fills space.
- **Prompt line:** `Keep about two thirds of the visible surface plain. Put all small detail on the front face, around the opening.`
- **In Minecraft:** applies to geometry and texture together: no extra cuboid and no
  high-contrast pixel in the rest area.
- **Overuse:** a calm face still needs its material grain; one flat fill color looks unfinished.

### Focal point (odak noktası) `general`
- **Meaning:** the one place the eye should land first.
- **What it changes:** tells the player which side to use and where the function is.
  Replaces four identical decorated sides.
- **Prompt line:** `One focal point: the 6x6 px hopper mouth on the north face. It gets the strongest contrast and the only accent color. The other sides are quieter.`
- **In Minecraft:** pair it with a horizontal `facing` property so the front turns to the player.
- **Overuse:** two or three glowing accents cancel each other.

### Shape language (şekil dili) `general`
- **Meaning:** one repeated basic shape carries a feeling: square is stable, triangle is
  dangerous, round is friendly.
- **What it changes:** a whole mod looks like one family. Replaces items that each follow a
  different idea.
- **Prompt line:** `Shape language for this set: squat rectangles with one stepped corner. Repeat that stepped corner on the machine, the pipe and the wrench.`
- **In Minecraft:** round shapes are normally one cuboid with rounding in the texture
  (barrel, log), not a ring of rotated cubes.
- **Overuse:** the motif on every face becomes wallpaper. Once or twice per object is enough.

### Chunky, exaggerated proportions (tombul, abartılı oranlar) `general`
- **Meaning:** important parts are made thicker and larger than in real life.
- **What it changes:** handles, legs and heads survive at distance. Replaces realistic thin
  parts that shimmer or vanish.
- **Prompt line:** `Chunky proportions: no part thinner than 2 px, the handle 2x2 px, the head of the tool about a third of the total length.`
- **In Minecraft:** the player model is bulkier than a person, so objects made for the hand
  need bulk too. 2 px is the most common cuboid dimension in vanilla block models (*measured*).
- **Overuse:** everything thick means nothing stands out; keep one thin element for contrast.

### Scale reference (ölçek referansı) `general`
- **Meaning:** a known object used to judge size.
- **What it changes:** stops tables at chest height and altars the size of a crate.
- **Prompt line:** `Scale reference: the player is 1.8 blocks tall. The work surface sits at 12-14 px, the whole block fits in 16x16x16.`
- **In Minecraft:** 16 px = 1 block = 1 m. The enchanting table is 12 px high, a slab and a
  sculk sensor base 8, the stonecutter base 9.
- **Overuse:** real-world sizes copied exactly make small objects unreadable; enlarge those.

### Inset and overhang (girinti ve çıkıntı) `general`
- **Meaning:** a part sits back behind, or sticks out past, the surface next to it.
- **What it changes:** real depth and shading steps from very few cuboids. Replaces a flat
  crate with a drawn-on front.
- **Prompt line:** `Inset the body 1 px behind the frame on all four sides, and let the top slab overhang by 1 px.`
- **In Minecraft:** go inward before going outside 0-16. The anvil top (10x16 px) over a
  4x8 px neck is the vanilla model of this idea. Inset faces must not have a `cullface`.
- **Overuse:** more than two depth steps on one side reads as layered cake.

### Negative space (negatif alan, boşluk) `general`
- **Meaning:** the empty gaps that belong to the design.
- **What it changes:** legs, arches and handles make the outline readable. Replaces the
  solid lump.
- **Prompt line:** `Leave negative space: four 2x2 px legs with a clear 8 px gap under the top, no cross braces.`
- **In Minecraft:** the block needs `noOcclusion()` and a matching `VoxelShape`; see
  "Occlusion shape" in `block-item-models.md`.
- **Overuse:** gaps under 2 px close up at distance and only cause flicker.

### Controlled asymmetry (kontrollü asimetri) `general`
- **Meaning:** a balanced object with one or two deliberate breaks in its mirror symmetry.
- **What it changes:** it looks used and made. Replaces the perfectly mirrored result.
- **Prompt line:** `Symmetric body, one asymmetric detail: a side lever on the east face only, plus one replaced plank.`
- **In Minecraft:** Blockbench mirror modelling and Mirror Painting create the symmetry;
  turn them off for the last pass.
- **Overuse:** random offsets on every part look like mistakes. Blocks that must join
  neighbours need matching edges.

### Visual weight, grounded (görsel ağırlık, yere oturma) `general`
- **Meaning:** the mass looks supported: wide and dark below, lighter above.
- **What it changes:** the object sits on the floor. Replaces floating pedestals and
  hovering rings.
- **Prompt line:** `Ground it: a 12x12x4 px base touching y=0, narrower neck, top wider than the neck. Nothing floats.`
- **In Minecraft:** the lowest element starts at `y = 0`, and its down face has `"cullface": "down"`.
- **Overuse:** magic objects may float if one part is still anchored, like the enchanting
  table under its book.

### 22.5 degree step (22,5 derece adımı) `minecraft`
- **Meaning:** Java block and item elements rotate only in fixed steps, on one axis.
- **What it changes:** clean slants that load in game. Replaces 17.3 degree angles and rings
  of rotated cubes. *Measured:* of 236 rotated vanilla elements, 180 use 45 and 56 use 22.5.
- **Prompt line:** `Rotate at most one element group, by 22.5 or 45 degrees on a single axis. No stepped or segmented curves.`
- **In Minecraft:** `rotation.angle` is -45, -22.5, 0, 22.5 or 45 with one `axis` on 1.20.1
  and 1.21.1. The multiples rule was dropped in the 1.21.6 cycle; multi-axis came in 1.21.11.
  Entity and GeckoLib models have no such limit, but the look still prefers few angles.
- **Overuse:** tilting parts "for interest". Rotate when the real object slants: a lever, a lectern top.

### Greeble (greeble, dolgu detay) `general`
- **Meaning:** small random parts added to make a surface look complex.
- **What it changes:** useful as a word to forbid. It names the pipes, vents and studs a
  generator scatters.
- **Prompt line:** `No greebles. Every extra part must have a job I can name: hinge, latch, pipe input.`
- **In Minecraft:** the same goes for noise pixels and stray studs in textures.
- **Overuse:** industrial mods can carry some; group them in one panel and leave the rest calm.
