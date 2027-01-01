# How the ability kits work

Read this before you change the kit's code, wire it by hand, add an ability of your own, or port it. For numbers, colours and sounds the settings files are enough.

## Who does what

| File | Side | Job |
|---|---|---|
| `BeamSettings` and the like | both | every number. Several strengths per file; an anonymous subclass is one strength |
| `Ability` | server | starts casts, cooldowns, who can be hit, hurting, holding (hit-stop), keys, items, `/ability` |
| `AbilityCast` | server | one running cast. `Beam`, `Dash`, `Charge`, `Domain` extend it: `tick()` once per tick, `hit(...)`, `tell(...)`, `end()` |
| `AbilityPacket` | both | the only packet to the clients: START, EVENT, HIT, END |
| `AbilityClock` | client | one clock for all running views; adds up camera, FOV and walking |
| `AbilityView` | client | one running picture. `BeamView` and the like extend it |
| `AbilityDraw`, `AbilitySheets` | client | quads in the world, with the kit's shaders or, under a shader pack, with baked pictures |
| `AbilityScreen` | client | what happens to the finished picture: pages, freeze, blur, split, ring, dark edge, speed lines |
| `AbilityPose` | client | the hand in the first person, the caster's body, bodies that were hit |
| `AbilitySounds` | client | sounds, loops, the short silence |
| `AbilityLoader`, `AbilityLoaderClient`, `AbilityVersion` | per loader | events, packets, and the few calls that differ between 1.20.1 and 1.21.1 |
| `AbilityKits`, `AbilityKitsClient` | written by `install.py` | which abilities are in this mod |

## The clock and the sync

The server starts a cast and sends START to every player within 96 blocks: which strength, which caster, a random number, how old it is. From then on both sides count ticks by
themselves. The beam is not sent again and again: both sides turn it after the caster's view with the same `Beam.follow` and cut it off with the same `Beam.reach`. Every 20 ticks the server looks
for players who have come near since, and introduces the cast to them with its age, so they join in the middle.

EVENT is for what only the server knows: the leap of a dash and whom it passed, the release of a charge and its stage, which ground boils in a domain. HIT comes for each target that was
really hurt, and carries the hold in ticks and the throw: from this the client leans, trembles and stretches the body. END closes, also when the caster dies.

Two kinds of time in a view: `age`, whole ticks, for everything drawn, so that shapes change in held frames; `time()`, with the part of the tick, for places, camera and FOV, so that those move smoothly.

A player moves on their own client in Minecraft. So the dash of a player is pushed there (`DashView.tick`) and the server only watches whom the body passes. A mob is pushed by the server.

## The layers

**Beam.** 0 to 16: lump at the hand in four stages, grit pulled up, the edge of the view darkens, the view narrows and leans back, three ticks of silence. Release: two pages under a still picture,
kick, blur, split, ring, flash, three rings of pressure at unequal distances, cracks under the feet. 40 ticks of ray: flow, sparks, rings that run along, a burst where it ends, a crack that follows it over the
ground. End: a last blow, it narrows in five ticks and breaks up, smoke, the cracks cool for three seconds.

**Dash.** 3 ticks crouch. 4 ticks leap: speed lines, streaks, up to four poses that stay behind and fall apart feet first, a ring and a crack where it began. Stop: the view dips, the body leans back. Who was passed is held, with a
cut hanging across. 6 ticks of near silence. Then all cuts open in the same tick, with the pages. In the caster's own eyes the targets lie behind, so one long cut runs across the view.

**Charge.** Stages at 10, 26 and 46 ticks: at each a ring closes in, dust jumps, a sound locks in one step higher, the view narrows by a jolt. From letting go 2 ticks to the blow. At stage 3 it waits for the pages first. The wall runs 1.25 blocks a tick in three leaves, tears chips
and cracks out of the ground, and hurts who it reaches in the tick it gets there. Pages only at stage 3.

**Domain.** 18 ticks pose. The water spreads in tongues, the sky falls shut from the ground up in clumps. Shut: silence, one heavy sound, pages for the caster. Then it is calm, and that is what makes the strikes strong: every 30 ticks
the water boils under each enemy for 9 ticks and shoots up. At the end patches of the sky crack and fall out, the ones near the top first, and the water dries up in clumps.
Whoever looks from outside sees a dark shell. Which of the two is drawn is a question about the camera, not about the player.

## The look

Quads carry 16 texels per block. Shaders work on whole texels and whole ticks: a texel is there or it is not, no soft edges, no additive glow. Five shades, made in `AbilityColor` from one colour: dark leans to blue, light to yellow or
cyan. Nothing is an even ring or an even row: `asy_sector` cuts a circle into unequal pieces, `asy_order` lets things disappear in clumps.

## With a shader pack

Iris and Oculus draw nothing for a mod's own world shaders. `AbilityDraw.packActive()` asks them (by reflection, no dependency). Then the same quads get a baked picture from `textures/ability` on
the game's own cutout render type, coloured at run time from the same five shades. `kit/parts.json` says which ticks are baked. Missing there: the texel by texel growth, and the shapes come from two or three seeds. The pages have
no figure-ground masks then and go by brightness.
Look at it without a pack: `AbilityDraw.alwaysSheets = true`. After a change to a `.fsh` file run `scripts/bake_sheets.py` and copy `kit/assets/.../textures/ability` into the mod.

## A new ability from the same parts

Four things: `XSettings extends AbilitySettings` (fields, `add(...)`, the four "what starts it" fields, `cast`, `cooldown`), `X extends AbilityCast<XSettings>`, `XView extends AbilityView<XSettings>`, and an entry under `abilities` in `kit/parts.json`
with the shader programs it draws. Then `install.py` treats it like the others. Copy the smallest one that is close: `Dash` for a move, `Charge` for something that runs ahead, `Domain` for a place.
In a mod that has the kit already, without the installer: put the three classes beside the others and add one line each in `AbilityKits` and `AbilityKitsClient`, and the installer will drop them on the next run, so write that down.

## Small traps

- `Ability.hurt` clears the invulnerable time of the target, or a beam would lose every second hit. So several beams on one target add up.
- The server counts the cooldown in game time. Leaving the world forgets it.
- `F1` on 1.20.1 hides the screen effects together with the HUD: the game sends no event then.
- An item with a use animation (bow, food) keeps it only if it is not in `ON_RIGHT_CLICK`.
- Settings are read by both sides. A server with other numbers than the client still hurts by its own, but the picture would end too early or too late.
- A player moves on their own client, so in a dash the server cannot count ticks: it waits up to 26 ticks (`Dash.LATE`) until the player has come through, and only then opens the cuts. Anything you add that depends on where a dashing player is, asks `there()` the same way.
- The dash goes where the caster looks, not where they walk.
- The pictures for shader packs of the domain are drawn for a radius of 12: with another radius their pixels are stretched. Change the cells in `kit/parts.json` and bake them again if it matters.
- Domain on a slope: the water lies on every block column up to 2 blocks above and 3 below the middle. Beyond that it leaves a hole.

## By hand

1. `kit/common`, the folders of the wanted abilities and one of `kit/forge-1.20.1`, `kit/neoforge-1.21.1` into `<package>/ability`; `kit/assets/examplemod` into your assets.
2. Replace `com.example.examplemod` with your package and `examplemod` with your mod id, in Java, shaders, `.json` and `sounds.json`.
3. Write `AbilityKits` (`Ability.triggers(BeamSettings.ON_RIGHT_CLICK, BeamSettings.ON_SNEAK_RIGHT_CLICK, BeamSettings.ON_KEY, BeamSettings.KEY_ITEMS);` for each ability, then `AbilitySettings.order();`, and `static final boolean TEST_COMMAND`) and `AbilityKitsClient`
   (`AbilityClock.view(BeamSettings.class, BeamView::new);`, `AbilityDraw.programs(...)` with `AbilityScreen.PAGES`, `AbilityScreen.BLOW` and the names from `parts.json`, one `AbilitySheets.add(...)` for each picture). `install.py`, function `lists`, shows both word for word.
4. Merge `sounds.json`; subtitles from `parts.json` and `key.categories.<modid>.ability` into `en_us.json`.
5. In the constructor of the mod class: `AbilityLoader.init(modBus);`.

## Fabric 1.21.1: not tried, not ready

`kit/common` and the abilities use no loader class except `AbilityLoader` and `AbilityVersion`. Needed: `AbilityLoader` with `PayloadTypeRegistry`, `ServerTickEvents`, `UseItemCallback`, `ServerLivingEntityEvents.ALLOW_DAMAGE`; the client file with
`CoreShaderRegistrationCallback`, `ClientTickEvents`, `WorldRenderEvents.AFTER_ENTITIES`, `KeyBindingHelper`; and mixins for camera angles, FOV, movement input, the hand, `LivingEntityRenderer.render` and the moment before the HUD.
`AbilityVersion` of NeoForge fits nearly as it is. Say that it is new ground before you begin.
