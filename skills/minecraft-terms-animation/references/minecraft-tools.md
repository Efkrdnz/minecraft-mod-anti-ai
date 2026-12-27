# Minecraft tools and engine terms

What each system can and cannot do. Name the system in the prompt: most broken AI
animations mix the rules of two of them.

## Which system knows what

| | Vanilla Java keyframes | GeckoLib 4 | Bedrock files | PlayerAnimator |
|---|---|---|---|---|
| Used for | your mobs | mobs, items, armor, blocks | Bedrock add-ons | the player body |
| Between keys | linear, Catmull-Rom | linear, step, Catmull-Rom, all easings.net curves | linear, Catmull-Rom | easings.net curves, linear, constant, step, Catmull-Rom |
| Molang | no | yes, own query list | yes | no (Player Animation Library: yes) |
| Cross-fade | none in the API | transition ticks, default 0 | `blend_transition` in seconds | fade modifier |
| Two clips, same bone | added (verify) | later controller replaces | added, unless `override_previous_animation` | higher layer decides |
| Sound and particle keys | no | yes | yes | no built-in handler found: verify |
| Time unit in the file | seconds | seconds | seconds | ticks or seconds, by format |

Versions: GeckoLib 4 is the line for Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1.
GeckoLib 5's first builds are for 1.21.5 and renames things (`AnimationState` became `AnimationTest`), so
check that a snippet matches your version. MCreator uses vanilla keyframes since 2024.4.

Contents: [Partial tick](#partial-tick-minecraft) · [Tick grid](#tick-grid-snapping-minecraft) ·
[Catmull-Rom](#catmull-rom-smooth-general) · [Step, linear, bezier](#step-linear-bezier-general) ·
[AnimationDefinition](#animationdefinition-and-keyframeanimations-minecraft) · [AnimationState](#animationstate-minecraft) ·
[Molang](#molang-minecraft) · [GeckoLib](#geckolib-rawanimation-and-default-names-minecraft) ·
[PlayerAnimator](#playeranimator-and-player-animation-library-minecraft) ·
[First-person mode](#first-person-mode-minecraft) · [Hand transform](#hand-transform-viewmodel-animation-general) ·
[Arm pose](#arm-pose-minecraft) · [Swing](#swing-minecraft) · [Re-equip](#re-equip-animation-minecraft) ·
[Pivot](#pivot-point-general) · [Root and helper bones](#root-bone-and-helper-bone-general) ·
[Texture animation](#texture-animation-frametime-minecraft) · [Block entity renderer](#block-entity-animation-minecraft) ·
[Display entities](#display-entity-interpolation-minecraft)

### Partial tick `minecraft`
- **Turkish:** kısmi tick, tick arası ara değer
- **Meaning:** how far we are between two game ticks, 0 to 1. Logic runs 20 times a second, drawing far more often.
- **What it changes:** code-driven motion is smooth at any frame rate. Replaces stutter at 20 steps per second.
- **Prompt line:** "Keep `openness` and `openness0`. Update them once per client tick, render with `Mth.lerp(partialTick, openness0, openness)`. Angles use `Mth.rotLerp`."
- **In Minecraft:** passed to renderers; from `DeltaTracker.getGameTimeDeltaPartialTick(...)` in 1.21.1 (Yarn `getTickDelta`). Vanilla's `ChestLidController` is the model to copy: `openness`, `oOpenness`, `tickLid()`, `getOpenness(partialTick)`.
  Do not use `System.currentTimeMillis()`: it keeps running while the game is paused.
- **Overuse:** sprite frames and pixel UI should not be smoothed. They step.

### Tick grid (snapping) `minecraft`
- **Turkish:** tick ızgarası, 20 fps'e oturtma
- **Meaning:** keyframes sit on multiples of 0.05 s, one game tick.
- **What it changes:** the hit frame in the clip and the damage tick in code can be the same number. Replaces keys at 0.33 s and 0.4167 s that match no tick.
- **Prompt line:** "Snapping 20. Every key is a multiple of 0.05 s. Give the hit frame both as seconds and as a tick: 0.40 s = tick 8."
- **In Minecraft:** the `snapping` property of the animation in Blockbench (snaps per second).
- **Overuse:** settling keys and drag offsets may sit between ticks. Only gameplay frames must be on the grid.

### Catmull-Rom (smooth) `general`
- **Turkish:** yumuşak eğri (smooth) ara değerleme
- **Meaning:** a curve that passes through every key and rounds the corners, using the neighbours on both sides.
- **What it changes:** good for breathing, tails, swimming, flying. Replaces zigzag loops.
- **Prompt line:** "Catmull-Rom only on idle, tail and flight. Linear on the strike and on every hold."
- **In Minecraft:** `AnimationChannel.Interpolations.CATMULLROM`, `"lerp_mode": "catmullrom"`, "Smooth" in Blockbench.
- **Overuse:** on everything it is the "floaty" look. The curve can swing past your keys, so feet sink into the floor and holds drift.

### Step, linear, bezier `general`
- **Turkish:** kademeli, doğrusal, bezier ara değerleme
- **Meaning:** step holds until the next key, linear moves at constant speed, bezier follows handles you drag.
- **What it changes:** one word per phase replaces "make it smooth".
- **Prompt line:** "Per segment: wind-up smooth, strike linear, hold step, recovery smooth. Write the mode next to each key."
- **In Minecraft:** all four exist in Blockbench, but not in every target. Vanilla Java has linear and Catmull-Rom only, so bake bezier and step into extra keys before the export.
- **Overuse:** bezier handles in a file meant for a game format that ignores them.

### AnimationDefinition and KeyframeAnimations `minecraft`
- **Turkish:** vanilla keyframe animasyonu
- **Meaning:** Mojang's own keyframe system in Java code, used by the Warden, Frog, Camel, Sniffer, Breeze, Armadillo and (since 1.20.3) the Bat.
- **What it changes:** real keyframes with no library. Replaces 60 lines of `sin` in `setupAnim`, or GeckoLib for one idle clip.
- **Prompt line:** "Vanilla keyframes, no library: `AnimationDefinition.Builder.withLength(3.0F).looping()`, one `AnimationChannel` per bone and target, `KeyframeAnimations.degreeVec` for rotation, `posVec` for pixels."
- **In Minecraft:** the model extends `HierarchicalModel` (Yarn `SinglePartEntityModel`) in 1.20.1 and 1.21.1 and calls `animate(state, DEFINITION, ageInTicks)`. Newer versions bake the definition first and work from render states. In Blockbench use the Modded Entity format: it exports plain model animation only, without Molang, hold-on-last or effect keys. Bone names must match the model parts.
- **Overuse:** many layered attacks with sounds and easing. That is GeckoLib's job.

### AnimationState `minecraft`
- **Turkish:** animasyon durumu (vanilla sayaç)
- **Meaning:** a small stopwatch on the entity that says whether a vanilla clip runs and since when.
- **What it changes:** clips start once and at the right moment. Replaces restarts on every tick.
- **Prompt line:** "One `AnimationState` per clip. Idle: `animateWhen(!moving, tickCount)`. Attack: `start(tickCount)` on the entity event, `stop()` when the timer ends."
- **In Minecraft:** `start`, `startIfStopped`, `animateWhen`, `stop`, `isStarted` in 1.20.1 and 1.21.1 (Yarn `startIfNotRunning`, `setRunning`, `isRunning`). Only the client's copy matters for drawing. GeckoLib 4 has a different class with the same name: watch the import.
- **Overuse:** calling `start` every tick freezes the clip on its first frame.

### Molang `minecraft`
- **Turkish:** Molang ifadesi
- **Meaning:** a small formula language inside the animation file.
- **What it changes:** endless loops and reactions without extra keys. Replaces 30 hand-made keys for a sine.
- **Prompt line:** "Tail yaw is one Molang key: `math.sin(query.anim_time * 180) * 6`. Degrees, not radians. 2-second loop."
- **In Minecraft:** Bedrock and GeckoLib. GeckoLib 4 documents its own list (`query.ground_speed`, `query.is_on_ground`, `query.head_y_rotation`, ...) and has custom queries through `MolangQueries.setActorVariable`. An unsupported query gives 0. In Blockbench, expressions do not work well with smooth or bezier keys; keep those keys linear.
- **Overuse:** attacks written as formulas. No one can retime them.

### GeckoLib RawAnimation and default names `minecraft`
- **Turkish:** GeckoLib animasyon zinciri ve standart adlar
- **Meaning:** the list of clips a controller plays in order, and the naming scheme GeckoLib's helpers expect.
- **What it changes:** intro, loop and outro are chained instead of being timed by hand.
- **Prompt line:** "`RawAnimation.begin().thenPlay(\"attack.charge\").thenLoop(\"attack.charge_hold\")`. Name clips `misc.idle`, `move.walk`, `move.run`, `attack.slam`, `misc.die`."
- **In Minecraft:** also `thenPlayAndHold`, `thenWait(ticks)`, `thenPlayXTimes`. `DefaultAnimations.genericWalkRunIdleController(this)` and friends give a sane base. Items and replaced entities must call `SingletonGeoAnimatable.registerSyncedAnimatable(this)` or triggers do nothing.
- **Overuse:** GeckoLib for a static sword.

### PlayerAnimator and Player Animation Library `minecraft`
- **Turkish:** oyuncu animasyon kütüphaneleri
- **Meaning:** two libraries that play keyframe clips on the vanilla player without replacing its model.
- **What it changes:** the caster's whole body acts. Replaces particles from a player who stands still.
- **Prompt line:** "Use PlayerAnimator (Forge 1.20.1). `ModifierLayer` registered once, clips in `assets/<modid>/player_animation/`, faded in over 2 ticks. Bones: `torso` for the chest, `body` for the whole player."
- **In Minecraft:** PlayerAnimator (KosmX) covers Forge, NeoForge and Fabric on 1.20.1 and 1.21.1. Player Animation Library covers Fabric and NeoForge on 1.21.1 and newer, not Forge 1.20.1; it adds Molang and custom pivot bones and uses the folder `player_animations`. Its docs say PlayerAnimator moved to that folder name later as well, so check the version you use. Six parts, no elbows or knees unless bendy-lib is installed.
- **Overuse:** a 40-tick showpiece for a move used every 2 seconds. When you bundle the library use Jar-in-Jar or `include`; its README forbids shading.

### First-person mode `minecraft`
- **Turkish:** birinci şahıs görünümü
- **Meaning:** what the player sees of their own clip in first person.
- **What it changes:** the caster sees the cast. Replaces abilities that only look good on other players.
- **Prompt line:** "Set the first-person mode to `THIRD_PERSON_MODEL`, both arms visible, and check at FOV 70 and 90 that nothing covers the crosshair."
- **In Minecraft:** PlayerAnimator's `FirstPersonMode`: `NONE` (the clip does not affect first person), `VANILLA` (its own docs call it mostly broken), `THIRD_PERSON_MODEL`, `DISABLED`.
- **Overuse:** full body spins in first person. Give first person a calmer arm version.

### Hand transform (viewmodel animation) `general`
- **Turkish:** birinci şahıs el ve eşya animasyonu
- **Meaning:** moving the held item and arm on the player's own screen.
- **What it changes:** the item answers in the hand it is held in. Replaces a glued-on item with a particle on top.
- **Prompt line:** "Wind-up: item moves 0.08 back and 0.05 down, pitch +12°, 3 ticks. Release: 0.12 forward in 1 tick. Settle over 5 ticks."
- **In Minecraft:** Forge and NeoForge: `IClientItemExtensions.applyForgeHandTransform(...)` gives `partialTick`, `equipProcess`, `swingProcess`; return true to skip vanilla's transform. Fabric needs a mixin into the held item renderer. Vanilla already lags the hand behind the camera (`LocalPlayer.xBob`, `yBob`), so do not add sway twice.
- **Overuse:** motion over the screen center. Stay in the lower right and under about 30°.

### Arm pose `minecraft`
- **Turkish:** kol duruşu
- **Meaning:** how a humanoid holds its arms with a given item, for as long as it is held or used.
- **What it changes:** the item looks held. Replaces two-handed hammers carried like a stick.
- **Prompt line:** "Two-handed arm pose: right arm pitch -50°, left arm crosses to the handle, both follow the head's pitch at 50%."
- **In Minecraft:** `HumanoidModel.ArmPose` has ITEM, BLOCK, BOW_AND_ARROW, THROW_SPEAR, CROSSBOW_CHARGE, CROSSBOW_HOLD, SPYGLASS, TOOT_HORN, BRUSH. Own poses: `ArmPose.create(name, twoHanded, transformer)` plus `getArmPose` on Forge 1.20.1; on NeoForge 1.21.1 through the enum extension file. Try a vanilla pose first.
- **Overuse:** a new pose for every item. Five weapon families need five poses at most.

### Swing `minecraft`
- **Turkish:** kol sallama
- **Meaning:** vanilla's basic hit animation, 6 ticks long.
- **What it changes:** cheap, familiar feedback that every player reads. Replaces nothing at all, or a full custom clip for a tiny act.
- **Prompt line:** "On use, `swing(hand, true)` on the server side. For the custom attack, suppress the vanilla swing so the two do not mix."
- **In Minecraft:** `LivingEntity.swing`, `swingTime`, `attackAnim`; Haste and Mining Fatigue change the length (verify). Which `InteractionResult` you return decides whether use swings the arm.
- **Overuse:** the vanilla chop on a spear thrust or a spell.

### Re-equip animation `minecraft`
- **Turkish:** eşyanın elde inip kalkması
- **Meaning:** the item dips and rises when the game thinks you hold something new.
- **What it changes:** a steady hand. Replaces the item that bobs nonstop because its data changes every tick.
- **Prompt line:** "Charge is stored on the player, not on the stack. The held item must not re-equip while charging."
- **In Minecraft:** `shouldCauseReequipAnimation` on Forge and NeoForge, `allowComponentsUpdateAnimation` on Fabric 1.21.1 (`allowNbtUpdateAnimation` in 1.20.1). More in `minecraft-game-feel`.
- **Overuse:** turning it off when the item really changes, such as a mode switch, where the dip is good feedback.

### Pivot point `general`
- **Turkish:** dönme noktası, eklem
- **Meaning:** the point a bone turns around: shoulder, hip, hinge.
- **What it changes:** limbs swing from the joint. Replaces arms that spin around their middle.
- **Prompt line:** "Pivots before animation: shoulder 2 px below the top of the arm, knee at the seam, lid at the back edge. Test each with a 45° turn; no gap over 1 px."
- **In Minecraft:** the Pivot tool in Blockbench (P). Moving a pivot after animating shifts every clip.
- **Overuse:** none, but do not fix a wrong pivot with position keys.

### Root bone and helper bone `general`
- **Turkish:** kök kemik ve yardımcı kemik
- **Meaning:** one parent for the whole model, and empty bones that exist only to be animated.
- **What it changes:** breathing, body bob and attack each get their own bone and stop fighting. Replaces one body bone that three clips write to.
- **Prompt line:** "Hierarchy: root > hips > chest_breathe > chest > head, arm_right > hand_right > weapon. Idle keys only `chest_breathe`, attacks only `chest`."
- **In Minecraft:** groups in Blockbench; only groups can be animated. It is also the way to get an additive look in GeckoLib 4.
- **Overuse:** 40 bones on a rat.

### Texture animation (frametime) `minecraft`
- **Turkish:** doku animasyonu
- **Meaning:** the block or item texture itself has frames, listed in a `.mcmeta` file.
- **What it changes:** machines, portals and lava live without any code. Replaces a block entity renderer for a blinking lamp.
- **Prompt line:** "4 frames, `frametime` 6, custom order 0,1,2,3,2,1, `interpolate` false."
- **In Minecraft:** `animation` with `frames`, `frametime` (ticks, default 1), `interpolate` (default false). All blocks with that texture run in sync. Drawing the frames belongs to `minecraft-terms-textures`.
- **Overuse:** `interpolate` true on pixel art smears it into a crossfade. It suits slow fluids and glows.

### Block entity animation `minecraft`
- **Turkish:** blok animasyonu (kapak, piston, çark)
- **Meaning:** moving parts of a block, drawn by a renderer because a baked model cannot move.
- **What it changes:** a press goes slowly down, hits, waits, returns. Replaces an endless constant spin.
- **Prompt line:** "The press idles still. When working: 10 ticks down with ease-in, 2-tick hold with dust, 14 ticks up. Speeds up over 20 ticks when power arrives, does not start at full speed."
- **In Minecraft:** one renderer is shared by all blocks of that type, so keep the timer in the block entity, never in the renderer. Tick it on the client, use partial ticks, and leave the still parts in the normal block model. GeckoLib's `GeoBlockEntity` for complex ones.
- **Overuse:** a renderer on a decoration block that people place 500 times.

### Display entity interpolation `minecraft`
- **Turkish:** display entity ara değerleme
- **Meaning:** item, block and text display entities can glide to a new transformation by themselves.
- **What it changes:** smooth props, circles and cutscene pieces without a client mod. Replaces teleporting an armor stand every tick.
- **Prompt line:** "Set `start_interpolation` 0 and `interpolation_duration` 8 together with the new `transformation`; next key 8 ticks later. For movement, `teleport_duration` 3."
- **In Minecraft:** display entities since 1.19.4, `teleport_duration` (0-59 ticks) since 1.20.2, so not on 1.20.1. Interpolation runs at a constant speed: build easing from several short steps.
- **Overuse:** a 40-part boss from display entities in a mod that could ship a real model.
