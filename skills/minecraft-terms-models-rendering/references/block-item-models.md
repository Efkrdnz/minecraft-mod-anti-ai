# Block and item models: JSON, blockstates, display

Read this when a block or item model file is written or looks wrong in game.

Contents: Parent model, Cullface, Particle texture, Occlusion shape, Outline shape,
Blockstate variants, Random variants, Multipart, uvlock, Crossed planes, Tint index,
Display transforms, GUI light, Separate GUI and hand model, Model override, Item layers.

### Parent model (üst model, parent) `minecraft`
- **Meaning:** a model file inherits shape and display settings from another one.
- **What it changes:** the item sits in the hand and slot exactly like vanilla. Replaces
  copied JSON with invented display numbers.
- **Prompt line:** `Use vanilla parents: cube_all / cube_column / orientable for blocks, item/handheld for tools, item/generated for the rest. Write elements only if no parent fits.`
- **In Minecraft:** `"parent": "minecraft:block/cube_column"`. Custom `elements` models start
  from `block/block`, which carries the standard display block. A block item's model simply
  parents the block model.
- **Overuse:** forcing `cube_all` on something with a clear front or top.

### Cullface (cullface, gizli yüz atma) `minecraft`
- **Meaning:** a face is skipped when a full block covers it from that side.
- **What it changes:** less hidden geometry, correct light on border faces, no holes.
  Replaces both extremes: none anywhere, or on every face.
- **Prompt line:** `Set cullface only on faces that lie exactly on the block boundary (0 or 16), pointing the same way as the face. Inset faces get none.`
- **In Minecraft:** `faces.down.cullface = "down"`. *Measured:* 893 of 994 unrotated vanilla
  faces on the boundary have it. The field also picks which side's light the face uses.
- **Overuse:** a cullface on an inset face makes it vanish when a neighbour is placed.

### Particle texture (kırılma parçacığı dokusu) `minecraft`
- **Meaning:** the texture used for breaking, running and landing particles.
- **What it changes:** no purple-black squares when the block breaks. A small sign that
  somebody tested it.
- **Prompt line:** `Add a "particle" texture that shows the block's main material, not its accent.`
- **In Minecraft:** `"textures": {"particle": "#side"}`; models for BER-only blocks and
  `builtin/entity` items need it too.
- **Overuse:** none.

### Occlusion shape, noOcclusion (örtme şekli) `minecraft`
- **Meaning:** what the game believes this block hides behind itself.
- **What it changes:** no see-through world under a custom model and no black shading around
  it. This is the usual first bug of any non-cube block.
- **Prompt line:** `The model is not a full cube: add noOcclusion() and return the real shape from getShape, so neighbours keep their faces and no black patches appear.`
- **In Minecraft:** `BlockBehaviour.Properties.noOcclusion()` (Yarn `nonOpaque()`), plus
  `getShape` / `getOcclusionShape`. Slab-like blocks also use `useShapeForLightOcclusion`.
- **Overuse:** on a real full cube it draws hidden faces for nothing.

### Outline shape, VoxelShape (seçim kutusu, VoxelShape) `minecraft`
- **Meaning:** the thin black selection box and the collision box.
- **What it changes:** the outline hugs the model. Replaces the full-cube outline around a
  thin pedestal, a sign of an unfinished block.
- **Prompt line:** `Build the VoxelShape from the same numbers as the 2-4 largest cuboids, rotated per facing, cached in a static map. Ignore details under 2 px.`
- **In Minecraft:** `Block.box(x1, y1, z1, x2, y2, z2)` in pixels, joined with `Shapes.or`.
  `getCollisionShape` can be simpler than `getShape`.
- **Overuse:** one box per detail makes a busy wireframe and slower collision.

### Blockstate variants (blockstate varyantları) `minecraft`
- **Meaning:** the model is chosen by the block's properties, such as `facing` or `lit`.
- **What it changes:** the state is visible in the world: on or off, open or closed.
  Replaces chat messages and particles as status.
- **Prompt line:** `Properties: facing (4) and lit (2). Lit swaps only the front texture and one element; the outline stays the same.`
- **In Minecraft:** `blockstates/<id>.json`, `variants`, with `x`/`y` in steps of 90.
- **Overuse:** counters with many values multiply states. Fast-changing values belong in a
  block entity.

### Random variants, weighted (rastgele varyant, ağırlıklı) `minecraft`
- Full entry: `../minecraft-terms-textures/references/blocks.md`. For models: rotate ground blocks 0/90/180/270 on y;
  never rotate directional textures (planks, bricks, top-lit stone).

### Multipart (multipart, parçalı model) `minecraft`
- **Meaning:** several models are added together depending on properties.
- **What it changes:** fences, pipes and cables connect properly from 2-3 small files.
  Replaces 64 generated variants.
- **Prompt line:** `Multipart: one core, one arm model rotated for six directions, one end cap for the unconnected side. Arms overlap the core by 0 px, with the hidden face removed.`
- **In Minecraft:** `multipart` with `when` and `apply`; 70 vanilla files use it. A block uses
  either `variants` or `multipart`, never both.
- **Overuse:** for a block with only facing, `variants` is clearer.

### uvlock (uvlock, doku kilidi) `minecraft`
- **Meaning:** textures keep their world direction while the model is rotated.
- **What it changes:** wood grain and bricks run on across rotated parts. Replaces stairs
  whose planks turn with every facing.
- **Prompt line:** `uvlock: true on the rotated side pieces, so the plank lines continue into neighbouring blocks.`
- **In Minecraft:** beside `x`/`y` in the blockstate file; vanilla fence sides use it.
- **Overuse:** on machines with a drawn front it turns the picture the wrong way.

### Crossed planes (çapraz düzlem, cross model) `minecraft`
- **Meaning:** two flat textures in an X, seen from above.
- **What it changes:** plants and crystals look native. Replaces modelled stems and leaves.
- **Prompt line:** `Use the block/cross parent with one hand-drawn 16x16 plant, hard alpha, darker at the stem.`
- **In Minecraft:** `block/cross` is rotated 45 degrees with `shade: false` and
  `ambientocclusion: false`, so both planes have equal brightness. `block/crop` uses four planes.
- **Overuse:** solid objects such as posts and lamps look like cardboard this way.

### Tint index (renk indeksi, tintindex) `minecraft`
- A face marked so that code multiplies its color. Full entries: **Biome tint** in
  `../minecraft-terms-textures/references/blocks.md` and **Tint layer** in `../minecraft-terms-textures/references/items.md`.
  Mark only the faces that change (`"tintindex": 0`); bark and metal stay untinted.

### Display transforms, perspectives (display ayarları) `minecraft`
- **Meaning:** separate position, rotation and size for hand, GUI, ground, frame and head.
- **What it changes:** a 3D item is held by the grip and fits its slot. Replaces a sword that
  floats beside the hand or covers half the screen.
- **Prompt line:** `Set all 8 display slots. Start from the numbers of the nearest vanilla model, then adjust: grip inside the fist, GUI icon inside the 16x16 slot, ground scale about 0.25-0.5.`
- **In Minecraft:** slots `gui`, `ground`, `fixed`, `head`, and first and third person for
  each hand. Handheld tools use first person `rotation [0, -90, 25]`, scale 0.68.
  Translation is clamped to 80 and scale to 4. Preview in Blockbench Display mode.
- **Overuse:** custom numbers on a flat `item/handheld` item; the parent is already right.

### GUI light (GUI ışığı, gui_light) `minecraft`
- **Meaning:** whether an item icon is lit flat from the front or from the side like a block.
- **What it changes:** a 3D item in a slot has planes that match the blocks beside it, and a
  flat item does not turn dark.
- **Prompt line:** `gui_light "side" for the 3D block item, "front" for the flat or thin item.`
- **In Minecraft:** root field `gui_light`; `block/block` is `side`, `item/generated` is `front`.
- **Overuse:** none; it is a two-way choice.

### Separate GUI and hand model (envanterde 2D, elde 3D) `minecraft`
- **Meaning:** a drawn 16x16 icon in slots and a 3D model in the hand.
- **What it changes:** a clean icon plus depth in the hand. Replaces shrunken 3D models that
  become mush in the hotbar. Vanilla does this with the spyglass and the trident.
- **Prompt line:** `Slots, ground and item frames use the flat 16x16 sprite; both hands use the 3D model, at most 8 elements.`
- **In Minecraft:** loader `neoforge:separate_transforms` or `forge:separate_transforms`
  with `base` and `perspectives`. Plain Fabric 1.21.1 has no JSON field for it, so it takes
  code. From 1.21.4 item definitions can `select` on `display_context`.
- **Overuse:** every ingot in 3D. Keep it for a few signature tools.

### Model override, item property (model override, item özelliği) `minecraft`
- **Meaning:** an item swaps its model when a value passes a threshold.
- **What it changes:** the item itself shows charge, ammo or mode. Replaces a number in chat.
- **Prompt line:** `Three drawn stages for the charge: from 0, from 0.65 and from 0.9, like the bow. No smooth fade.`
- **In Minecraft:** `overrides` with `predicate` plus `ItemProperties.register`, up to and
  including 1.21.3. 1.21.4 replaced it with files in `assets/<ns>/items/`. The last match wins, so list
  thresholds in rising order.
- **Overuse:** ten stages nobody can tell apart in a 16 px slot.

### Item layers (item katmanları, layer0 / layer1) `minecraft`
- **Meaning:** flat item textures stacked on each other.
- **What it changes:** a dyed or glowing part is its own image, with crisp edges.
- **Prompt line:** `layer0 the bottle, layer1 the liquid in gray with a tint. The cork is on layer0.`
- **In Minecraft:** up to five layers in vanilla (`layer0`-`layer4`). `neoforge:item_layers` /
  `forge:item_layers` add per-layer light and render type.
- **Overuse:** splitting an item into layers that never change.
