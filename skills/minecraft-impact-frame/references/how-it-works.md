# How the impact frame works

Read this to change the kit's code, to install by hand, or for Fabric. For numbers only: `SKILL.md`.

## Who does what

| File | Side | Job |
|---|---|---|
| `ImpactSettings` | both | every number, colour, sound, switch, and what starts it |
| `ImpactFrame` | server | `swing`, `hit`; holds the target, pushes it at the release; vanilla crits |
| `ImpactPacket` | both | wind-up, hit, one more target |
| `ImpactClock` | client | one blow on one clock; pages, camera, FOV, walking, sounds, chips |
| `ImpactPose` | client | blade in the first person, attacker, target |
| `ImpactScreen` | client | still picture, pages, depth copies, blur, split, ring |
| `ImpactSounds` | client | plays the layers, turns the listener down and back |
| `ImpactLoader`, `ImpactLoaderClient`, `ImpactVersion` | per loader | packets, events, two calls that differ between versions |

## The clock

`t` counts from the call, `u` from the contact, `v` from the release. Numbers are those of `HEAVY`.

| Ticks | What | Who sees it |
|---|---|---|
| t 0 to 6 | **anticipation**: blade over the shoulder, body turns away and leans back. Quick at first, then it creeps | all |
| t 5 to 8 | **silence**, only when something stands in the way | attacker |
| t 6 to 8 | **the cut**, slow for a moment, then a snap (**speed ramp**), with thin dark copies of the blade (**smear**) | all |
| u 0 | contact. Damage, crack and thud | all |
| u 0 to 3 | **freeze frame** with two **high-contrast pages**, 1.5 ticks each | attacker |
| u 0 to 6 | **hit-stop**: neither fighter moves, the target is squashed | all |
| u 3 | the picture is live. **Shake**, **FOV kick**, **radial blur**, **colour split**, **ring** start, at full strength | attacker |
| u 6 | release: one push, target leans back and **stretches**, blade goes past the hit (**follow-through**) | all |
| u 6 to 20 | **secondary motion**: head, point of the blade, chips of the ground arrive late | all |

`ImpactFrame.hit` without a swing starts at u 0.

**What mattered most when it was filmed:**

1. Nothing starts under the still picture. Shake, blur and ring that begin at the contact are over before anyone can see them.
2. The first live tick is the strongest. What eases in feels soft.
3. It belongs to few hits.

Three things that are easily taken for one: hit-stop holds the two fighters, a freeze frame holds the picture, a speed ramp only bends the
curve of one swing. None of them may touch the server's tick rate or the client's timer: others play on.

The kit goes past three limits of `minecraft-game-feel` (hit-stop 3 ticks, shake 1.5°, FOV 10 percent), for this kind of hit only: half of the hit-stop is
behind the pages, the shake follows the blade and is scaled by Distortion Effects, the FOV by FOV Effects.

## The server

- The target's movement is set to zero at the start and the end of every tick until the release, so the push of the vanilla hit never shows. Then one
  `knockback`, which minds knockback resistance. What sprinting or an enchantment added to the vanilla push is added to it. A dying target is held and thrown too.
- Vanilla crits: the crit event only marks the hit, the damage event a moment later starts it. A crit that does no damage starts nothing.
- The attacker's client starts on the packet, not on the click, so the contact comes 8 ticks after the wind-up for everyone. If the hit is more
  than 1.5 ticks late, the swing goes on as a miss.
- After the release the target visibly moves about 2 ticks later, because the client eases what the server says. Seen in the game, it looks right; a ping comes on top.
- In PvP the target cannot act for 6 ticks, and a third player gets a free hit. Consider `LIGHT` there.

## The pages

Two flat tones and one accent. Bodies are cut out with masks, not by brightness, or the player melts into the background as soon as the
camera is outside. The masks come from four copies of the depth in the frame of the hit:

| Copy | Forge 1.20.1, NeoForge 1.21.1 |
|---|---|
| `WORLD`: blocks, no entities | stage `AFTER_CUTOUT_BLOCKS` |
| `BODY`: and entities, before effects | stage `AFTER_ENTITIES`, first listener |
| `LEVEL`: all of it | stage `AFTER_LEVEL` |
| `HAND`: the hand alone | in `RenderHandEvent`, right after the blade was drawn and its batch ended |

Nearer in `LEVEL` than in `BODY`: an effect, it gets the accent. Nearer in `BODY` than in `WORLD`: a body. Anything in `HAND`: the hand. The rest is page. The
game clears the depth before the hand and again before the HUD, so later is too late for the hand. An empty hand is not cut out.

With a shader pack the copies mean nothing. The page then goes by brightness. It is worse, but still a page.

A line at every texel edge turns a pixel texture into a grid: 0.21 of brightness for a line worked, 0.13 did not. The speed lines keep two big pixels away
from every body, and there are more of them along the way of the blade, or it is a sunburst.

Without pages (`pages = false`, Hide Lightning Flashes, or a second blow within `flashGapTicks`) the still picture keeps its colours and only the trail of the blade gets the accent.

`impact_blow` is the one pass in the whole skill set with blur and colour split. It works because it is drawn in big pixels, in 47 uneven wedges, for 7 ticks.
Held for longer it is the usual AI look.

## Small traps

- `ParticleTypes.BLOCK` ignores the speed that `addParticle` or `sendParticles` pass on. Make the particle with `particleEngine.createParticle` and call `setParticleSpeed`.
- `ViewportEvent.ComputeFov` also fires for the hand: only change it when `usedConfiguredFov()`.
- On Forge 1.20.1 the pose stack at `AFTER_LEVEL` is not the camera's. The kit keeps the one of `AFTER_WEATHER`.
- The volume goes down to 6 percent, never to 0: 0 stops running sounds for good.

## By hand

1. Copy `kit/common` and the folder of the loader into `src/main/java/<your package>/impact`. Replace `com.example.examplemod` and `examplemod` in them.
2. Copy `kit/assets/examplemod` into `src/main/resources/assets/<modid>` without the `.preview.json` files. Replace `examplemod` in the shader `.json` files and
   `sounds.json`. If the mod has a `sounds.json`, add the six entries to it.
3. In the constructor of the `@Mod` class: `ImpactLoader.init(modBus);` with the mod's `IEventBus`. It hooks up the client side as well.

## Fabric 1.21.1: not tried, not ready

`kit/common` uses no loader class except the names `ImpactLoader` and `ImpactVersion`; take `ImpactVersion` from `kit/neoforge-1.21.1`. The rest is yours to write:

| Needed | Where |
|---|---|
| `ImpactLoader.send` and the packet | `PayloadTypeRegistry.playS2C`, `ServerPlayNetworking`, `PlayerLookup.tracking`, plus the player |
| `ImpactFrame.startTick`, `endTick`, `clear`, `command` | `ServerTickEvents`, `ServerLifecycleEvents`, `CommandRegistrationCallback` |
| `ImpactFrame.onDamage` | `ServerLivingEntityEvents.AFTER_DAMAGE`; for `onCrit` a mixin in `Player.attack` |
| shaders | `CoreShaderRegistrationCallback` |
| `ImpactClock.tick`, `frame` | `ClientTickEvents.END_CLIENT_TICK`, a mixin at the head of `GameRenderer.render` |
| `ImpactScreen.stage`, `matrices` | `WorldRenderEvents.BEFORE_ENTITIES`, `AFTER_ENTITIES`, `END` |
| `ImpactScreen.render` | a mixin after the hand and before the HUD |
| camera, FOV, walking, hand, bodies | mixins in `Camera.setup`, `GameRenderer.getFov`, `KeyboardInput.tick`, `ItemInHandRenderer.renderArmWithItem`, `LivingEntityRenderer.render` |

If someone asks for it on Fabric, say first that this part is new work and untested.
