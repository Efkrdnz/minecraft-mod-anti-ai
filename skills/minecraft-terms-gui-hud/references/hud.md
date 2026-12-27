# HUD terms

Ordered by how much they change the result. For which shape fits which value, and for
full code, use `minecraft-hud-patterns` and `minecraft-gui-hud`.

Contents: Pips, Anchoring, Contextual HUD, Sprite swap, Damage ghost, Cooldown sweep,
Segmented gauge, HUD layer, Glanceability, Low-state warning, Diegetic UI, Spatial UI,
Meta UI, Non-diegetic UI, Radial menu and dead zone, Crosshair-side indicator, Toast,
Direction indicator

### Pips — birim ikonları, tane göstergesi `general`
- **Meaning:** Small repeated marks, one per unit, that can be counted at a glance.
- **Changes:** The player sees "3 left", not "about a third". Replaces the smooth bar with a number on it.
- **Prompt:** "10 pips, 9x9 on an 8px pitch, sprites full/half/empty, 1 pip = 2 mana. No bar, no number."
- **In Minecraft:** Hearts, food, armor and air are all pip rows. Food fills from the right edge: `x = right - i * 8 - 9`. For 3 to 5 charges use 3x3 to 5x5 pips under the ability icon.
- **Overuse:** Above about 20 units nobody counts. Use a segmented gauge or a thin bar. Do not shrink pips to fit more.

### Anchoring — sabitleme, dayanak noktası `general`
- **Meaning:** Fixing an element's position relative to an edge, a center or another element, not to absolute coordinates.
- **Changes:** The element moves with the hotbar at every window size and GUI scale. Replaces `x = 10, y = 10` corner boxes.
- **Prompt:** "Anchor to the hotbar: right edge `guiWidth/2 + 91`, first free row above it. Move up when another row appears."
- **In Minecraft:** Hotbar is 182x22, bottom center. NeoForge 1.21.1 `Gui` and Forge 1.20.1 `ForgeGui` have public `leftHeight` and `rightHeight`, both reset to 39 each frame. Draw at `guiHeight - rightHeight`, then add 10. Fabric 1.21.1 has no such counter, so compute the rows.
- **Overuse:** Three mods all anchored to the same row is normal, so never assume you are alone there. The off-hand slot and the attack indicator swap sides for left-handed players.

### Contextual HUD (dynamic HUD) — duruma bağlı HUD `general`
- **Meaning:** An element that is visible only while it matters.
- **Changes:** A quiet screen, and each appearance means something. Replaces six permanent bars.
- **Prompt:** "Contextual: appear the tick stamina changes, stay while it is below full, hide 60 ticks after it is full. Appear and hide in one frame, no fade."
- **In Minecraft:** Air bubbles show only underwater or while air is below max. The armor row shows only with armor. Creative hides survival rows: check `gameMode.canHurtPlayer()`.
- **Overuse:** Hiding what the player plans with, such as an ammo count before a fight. Rows that appear and vanish every second and push others up and down.

### Sprite swap (frame-stepped flash) — sprite değiştirme, kare kare yanıp sönme `general`
- **Meaning:** Showing a change by switching to another drawn frame for a few ticks.
- **Changes:** Animation gets the vanilla rhythm. Replaces `Math.sin` alpha, glow and scale pulses.
- **Prompt:** "On change swap to the `_blink` sprite: 3 ticks on, 3 ticks off, 20 ticks in total. No alpha animation."
- **In Minecraft:** That is the heart rhythm: 20 ticks after damage, 10 after healing, switching every 3 ticks. Sprites such as `hud/heart/full_blinking` are separate files. Drive it from the tick count.
- **Overuse:** Two elements blinking together. Blinking for a state that lasts minutes.

### Damage ghost (damage chip, delayed bar) — hasar izi, gecikmeli can barı `general`
- **Meaning:** The part just lost stays visible for a moment in another color, then goes.
- **Changes:** The player sees how big the hit was. Replaces a bar that jumps with no trace, or a floating "-7".
- **Prompt:** "Damage ghost: keep the lost pips in a pale sprite for 20 ticks, then remove them in one step. A new hit restarts the 20 ticks. Healing makes no ghost."
- **In Minecraft:** Hearts already do it: Forge's `ForgeGui#renderHealth` keeps the old value in `displayHealth` for 1000 ms while the row blinks. Copy that for boss and shield bars. It is display only: death and logic use the real value.
- **Overuse:** On resources the player spends on purpose, such as mana. Use feedforward there (`ux-access.md`).

### Cooldown sweep (swipe) — bekleme perdesi, dolum süpürmesi `general`
- **Meaning:** A shade over an icon that shrinks as the ability recovers.
- **Changes:** Time is read from a shape on the thing itself. Replaces `Fireball: 3.2s`.
- **Prompt:** "Cooldown sweep on the 16x16 icon: translucent overlay that shrinks from the top in whole pixels, 16 steps. When ready: 3-tick ready frame and one soft click."
- **In Minecraft:** Items get it for free with `player.getCooldowns().addCooldown(item, ticks)`, read back with `getCooldownPercent`. 1.21.2 adds the `use_cooldown` component with groups. For an ability, draw it over your icon. The vanilla color `0x7FFFFFFF` is unconfirmed here: verify.
- **Overuse:** Under about 10 ticks nobody can read it. Over 30 seconds add whole seconds in the item-count corner. A radial clock wipe is smooth by nature: draw it as 8 frames or skip it.

### Segmented gauge (notches, tick marks) — bölmeli gösterge, çentikli bar `general`
- **Meaning:** A bar divided by marks at equal or meaningful steps.
- **Changes:** Thresholds become visible: "the next phase is at that notch". Replaces a percentage label.
- **Prompt:** "Boss bar with notches at the 3 phase changes (75, 50, 25%). Notches drawn in the frame sprite, fill cropped in whole pixels."
- **In Minecraft:** Vanilla boss bars are 182x5 and come with 6, 10, 12 or 20 notches: `BossEvent.BossBarOverlay.NOTCHED_10`. Uneven thresholds need your own sprite.
- **Overuse:** Notches that mean nothing. If the player cannot act on a mark, remove it.

### HUD layer — HUD katmanı `minecraft`
- **Meaning:** A named drawing step in a fixed order that mods can insert into.
- **Changes:** Other mods can move or cancel your element, and it sits under chat and the F3 screen correctly. Replaces drawing at the end of a render event.
- **Prompt:** "Register one layer `mymod:stamina` directly above `FOOD_LEVEL`. One layer per element, not one for the whole HUD."
- **In Minecraft:** NeoForge 1.21.1 `RegisterGuiLayersEvent.registerAbove(VanillaGuiLayers.FOOD_LEVEL, id, layer)`. Forge 1.20.1 `RegisterGuiOverlaysEvent.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "stamina", overlay)`. Fabric 1.21.1 only has `HudRenderCallback`, 1.21.6+ has `HudElementRegistry`. On NeoForge 1.21.1 the F1 and survival checks wrap only the vanilla layers, so check `options.hideGui` and `canHurtPlayer()` yourself.
- **Overuse:** Splitting one widget into five layers.

### Glanceability (peripheral reading) — bir bakışta okunurluk `general`
- **Meaning:** Being readable in a fraction of a second, or without looking straight at it.
- **Changes:** Big brightness steps and simple shapes. Replaces small colored text and thin lines.
- **Prompt:** "Readable from the corner of the eye: full and empty differ in brightness, not only hue. No text. 4px of space around it."
- **In Minecraft:** Peripheral vision notices motion and light-dark change and is poor at color, text and small shapes. Combat info goes near the crosshair or hotbar, not in a corner.
- **Overuse:** Making every element loud. Only what is needed mid-fight has to pass this test.

### Low-state warning — kritik seviye uyarısı `general`
- **Meaning:** A change in the element itself when the value crosses a danger line.
- **Changes:** The warning is where the value is. Replaces "LOW MANA!" text and a red screen.
- **Prompt:** "At 2 pips or less, jitter the row by 1px up or down, a new offset each tick. No text, no color change, no sound loop."
- **In Minecraft:** The food row jitters by 1px when saturation is 0, more often as food drops: `tickCount % (food * 3 + 1) == 0`. Hearts do something similar at low health (threshold: verify).
- **Overuse:** Two warnings at once. A resource that is often empty in normal play should not warn at all.

### Diegetic UI — dünya içi (kurgu içi) arayüz `general`
- **Meaning:** Information that exists in the world, so the character could see it too.
- **Changes:** The player looks at the block or the item, not at a panel. Replaces a screen that shows one number.
- **Prompt:** "Diegetic: show the tank level as 5 fill stages on the block model and heat as an ember texture. No screen, no overlay."
- **In Minecraft:** Clock, compass, cauldron level, respawn anchor charges, cake slices, bow pull. Use blockstate properties for a few steps, a block entity renderer for a smooth level.
- **Overuse:** Exact numbers or 10 values at once. If the player must do math, give a tooltip or a comparator output as well.

### Spatial UI — uzamsal arayüz `general`
- **Meaning:** Interface drawn inside the 3D world that the character is not meant to see.
- **Changes:** The marker sits on its target. Replaces a HUD line such as "Target: Zombie, 12 m".
- **Prompt:** "Spatial marker: 7x7 sprite billboarded 0.5 blocks above the target, 2 frames of 10 ticks, hidden past 24 blocks and on F1."
- **In Minecraft:** Name tags, the block outline and block placement previews. Create's value boxes set a number on the face of the block itself. Draw it in a world render stage, not in a HUD layer.
- **Overuse:** Markers through walls on everything. More than 5 visible at once is clutter.

### Meta UI — meta arayüz, ekran üstü durum etkisi `general`
- **Meaning:** An effect on the screen surface that stands for something the character feels.
- **Changes:** Cold, poison or a visor is felt before it is read. Replaces a colored full-screen tint.
- **Prompt:** "Meta overlay for frostbite: drawn ice at the screen edges only, 4 stages, center 60% stays clear."
- **In Minecraft:** Powder snow frost, the pumpkin blur, the spyglass and the vignette all live in `CAMERA_OVERLAYS`. Scale strength with `options.screenEffectScale`. The art itself: `minecraft-terms-vfx`.
- **Overuse:** Anything that covers the center or stays for minutes.

### Non-diegetic UI — kurgu dışı arayüz (klasik HUD) `general`
- **Meaning:** Plain interface on the screen, outside the world.
- **Changes:** Saying it on purpose stops forced immersion where speed matters.
- **Prompt:** "Keep health and charges non-diegetic and vanilla-styled. Only fuel and heat are diegetic."
- **In Minecraft:** The hotbar, hearts, XP bar.
- **Overuse:** Using it for everything because it is the easy one.

### Radial menu and dead zone — dairesel menü, ölü bölge `general`
- **Meaning:** Choices placed around a center and picked by direction. The dead zone is the middle area where nothing is selected.
- **Changes:** Picking becomes a flick that hands learn. Replaces a scrolling text list or nine hotkeys.
- **Prompt:** "Radial menu: hold R, 4 or 8 sprite sectors, fixed positions, 12px dead zone = cancel, release to pick. Name of the pick in the center only."
- **In Minecraft:** `KeyMapping#isDown` for hold. Draw it as a HUD layer if the player must keep walking: a `Screen` takes over the keys. 1.21.x blurs behind screens, so a wheel made as a `Screen` should skip that.
- **Overuse:** More than 8 choices, or a second ring. Studies of marking menus found errors rise clearly past 8 items and 2 levels. Never reorder sectors by recent use.

### Crosshair-side indicator (reticle UI) — nişangâh yanı göstergesi `general`
- **Meaning:** A tiny helper beside or under the crosshair, where the eyes already are.
- **Changes:** Charge or reload is read without moving the eyes. Replaces a centered progress bar.
- **Prompt:** "16x4 charge indicator, 4 sprites, below the crosshair at the attack indicator's size. Visible only while charging. Hide in third person."
- **In Minecraft:** The crosshair is 15x15, the attack indicator 16x4. The player can set the attack indicator to crosshair, hotbar or off, so leave room for it.
- **Overuse:** More than one at a time. Never cover the crosshair itself.

### Toast — bildirim kartı `minecraft` / `general`
- **Meaning:** A small card that slides in at the top right, then leaves by itself.
- **Changes:** Rare news gets a place. Replaces chat lines and big titles.
- **Prompt:** "One toast the first time an ability unlocks: 160x32, item icon, title and one short line. Never for repeat events."
- **In Minecraft:** `minecraft.getToasts().addToast(...)`, `SystemToast.add` for plain text. Display time follows the player's Notification Time setting. Recipe and advancement toasts come free with data files.
- **Overuse:** Combat events, pickups and anything the player must act on in 2 seconds.

### Direction indicator (off-screen marker) — yön göstergesi, ekran dışı işaret `general`
- **Meaning:** A mark that shows which way something lies when it is not in view.
- **Changes:** The player turns the right way. Replaces coordinates in text.
- **Prompt:** "Direction strip above the XP bar: 5px dots for allies within 120 degrees, up/down arrow if they are higher or lower. No distance numbers."
- **In Minecraft:** 1.21.6 added the locator bar in the XP bar's place, with a 120 degree view, up/down arrows, and icon style by distance. On 1.21.6+ use waypoints and a `waypoint_style` file rather than a second strip.
- **Overuse:** A minimap, a compass and markers for the same target.
