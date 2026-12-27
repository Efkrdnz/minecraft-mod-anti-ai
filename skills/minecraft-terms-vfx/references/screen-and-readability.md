# Screen effects and readability

Effects that touch the whole view, and the words for "can people still play while this happens".

## Screen overlay (vignette)
**TR:** ekran kaplaması, kenar karartması · `general`
- **Meaning:** A texture over the whole view, usually only at the edges.
- **What it changes:** Shows a state the player is in. AI tints the full screen with a `fill()` on every cast.
- **Prompt line:** `Frost overlay: one pixel-art PNG, edges only, center 60% of the screen empty, 3 steps of strength as the freeze builds.`
- **In Minecraft:** Same idea as vanilla's powder snow outline and pumpkin blur. Forge 1.20.1 `RegisterGuiOverlaysEvent`, NeoForge 1.21.1 `RegisterGuiLayersEvent`, Fabric 1.21.1 `HudRenderCallback`. Drawing and layering: `minecraft-terms-gui-hud`.
- **Overuse:** Only for states and finishers. One overlay at a time.

## Screen flash
**TR:** ekran parlaması · `general`
- **Meaning:** The whole view changes color for a moment.
- **What it changes:** Marks one rare event. AI uses white flashes for teleports, crits and level-ups alike.
- **Prompt line:** `Screen flash only on the ultimate: 2 ticks, 30% strength, warm off-white, off when the accessibility setting is off.`
- **In Minecraft:** An overlay with a stepped alpha. Respect `options.hideLightningFlash()` and your own config toggle.
- **Overuse:** Almost always replaceable with a brighter hit frame in the world.

## Flash threshold (photosensitivity)
**TR:** ışığa duyarlılık sınırı · `general`
- **Meaning:** The limit above which flashing can trigger seizures.
- **What it changes:** Makes rapid effects safe. AI strobes happily at 10 flashes per second.
- **Prompt line:** `No more than 3 flashes in any second, and no flashing area larger than 20% of the screen. No saturated red flashes.`
- **In Minecraft:** At 20 ticks per second, a texture swapping every 2 ticks is already 5 flashes per second. Hold bright and dark frames at least 4 ticks each when the effect is large.
- **Overuse:** Not a reason to remove a single hit frame.

## Screen shake with falloff
**TR:** mesafeyle azalan ekran sarsıntısı · `general`
- Full entry: `../minecraft-terms-combat-feel/references/camera.md` (Screen shake, Trauma, Distance falloff). Count it as part of the effect's budget: only for the few biggest events, weaker with distance, multiplied by `options.screenEffectScale()`, never on basic attacks.

## Gameplay clarity (readability)
**TR:** okunabilirlik, oynanış netliği · `general`
- **Meaning:** A player can tell what happened, who did it and what to do next.
- **What it changes:** Gives a test the agent can apply. Riot ranks it above theme and beauty.
- **Prompt line:** `Clarity test: in a 1-second clip with 3 players casting, can a stranger say who was hit and where it is unsafe? If not, remove layers.`
- **In Minecraft:** Test at 5, 15 and 30 blocks, with Particles on Minimal, and with a shader pack.
- **Overuse:** It rules gameplay effects. A rare ritual or a boss death may be a show.

## Clutter in first person
**TR:** birinci şahısta görüşü kapatma · `general`
- **Meaning:** Effects that cover the crosshair or the player's own view.
- **What it changes:** Your own abilities become comfortable to use. AI only imagines the third-person view.
- **Prompt line:** `First person: nothing within 0.7 blocks of the camera, own aura hidden, own slash drawn in the lower third.`
- **In Minecraft:** Check `Minecraft.getInstance().options.getCameraType().isFirstPerson()` and whether the source is the local player.
- **Overuse:** Do not remove everything. A small effect at the hand keeps the feedback.

## Background test
**TR:** zemin testi · `general`
- **Meaning:** Looking at one effect against the brightest and darkest places it will be used in.
- **What it changes:** Finds effects that only work on a black preview.
- **Prompt line:** `Background test: snow at noon, a dark cave, the nether, the end. One screenshot each, same frame.`
- **In Minecraft:** `/time set noon`, a snow biome, then a cave without torches. Riot tests on every map for the same reason.
- **Overuse:** Skip it for effects tied to one dimension.

## In-world and overlay feedback (diegetic, non-diegetic)
**TR:** oyun dünyasında olan ve sadece oyuncuya gösterilen · `general`
- Full entries: `../minecraft-terms-gui-hud/references/hud.md` (Diegetic UI, Non-diegetic UI). As an effect: `Show charge on the item: the blade texture has 3 heat stages and drips 1 ember at full. No bar, no text.`

## Effect vocabulary (consistent codes)
**TR:** tutarlı efekt dili · `general`
- **Meaning:** The same look always means the same thing across the mod.
- **What it changes:** Players learn your mod without a guide. AI invents a new look for each request.
- **Prompt line:** `Code list for the whole mod: stun = yellow stars, slow = blue drips, unsafe ground = broken red edge. Reuse these, never redraw them.`
- **In Minecraft:** Keep the list in the repo and reuse the same particle types.
- **Overuse:** Do not claim a vanilla sign for something else. Hearts mean love or healing.
