# Blending, layers and states

Words for how clips start, stop, mix and take turns. This is where good clips still look bad in game.

Contents: [Animation pop](#animation-pop-general) · [Cross-fade](#cross-fade-blend-time-general) ·
[State machine](#animation-state-machine-general) · [Animation controller](#animation-controller-minecraft) ·
[Priority](#priority-general) · [Layering and mask](#layering-and-bone-mask-general) ·
[Additive](#additive-animation-general) · [One-shot trigger](#one-shot-and-trigger-general) ·
[Hold on last frame](#hold-on-last-frame-minecraft) · [Rest pose](#rest-pose-bind-pose-general) ·
[In-place and root motion](#in-place-and-root-motion-general) · [Animation event](#animation-event-keyframe-general) ·
[Interruptible recovery](#interruptible-recovery-general) · [Procedural animation](#procedural-animation-general) ·
[Spring](#spring-damped-follow-general) · [Inverse kinematics](#inverse-kinematics-ik-general) ·
[Mirroring](#mirroring-general)

### Animation pop `general`
- **Turkish:** poz sıçraması, animasyonun "zıplaması"
- **Meaning:** a visible jump between two poses because nothing blends them.
- **What it changes:** gives a name to the bug, so the agent looks at transitions and not at the clip. Replaces "it looks glitchy".
- **Prompt line:** "No pops: list every transition (idle to walk, walk to attack, attack to idle, clip cut short) and say what blends it and over how many ticks."
- **In Minecraft:** usual causes: a GeckoLib 4 controller made without a transition length (its default is 0 ticks), a PlayerAnimator `setAnimation` without a fade, or a vanilla clip that does not start and end in the rest pose.
- **Overuse:** a hit reaction or glitch effect may pop on purpose.

### Cross-fade (blend time) `general`
- **Turkish:** yumuşak geçiş, harmanlama (blend) süresi
- **Meaning:** one animation fades out while the next fades in.
- **What it changes:** states join up. Replaces hard cuts, and also the opposite: one long blend for everything, which eats the wind-up.
- **Prompt line:** "Blend times: idle to walk 4 ticks, into an attack 1-2, attack back to idle 5, death 0."
- **In Minecraft:** GeckoLib 4: third constructor argument in ticks, or `transitionLength(ticks)`. PlayerAnimator: `replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(3, Ease.INOUTSINE), anim)`. Bedrock: `blend_transition` in seconds. Vanilla Java keyframes offer no cross-fade, so end each clip in the rest pose.
- **Overuse:** 10 ticks into an attack hides a 4-tick wind-up completely.

### Animation state machine `general`
- **Turkish:** animasyon durum makinesi
- **Meaning:** a list of states (idle, walk, attack, hurt) and rules for moving between them. Exactly one is active per layer.
- **What it changes:** no more arms flickering between two clips. Replaces nested `if` checks that disagree from frame to frame.
- **Prompt line:** "Write the state table first: state, clip, enter condition, exit condition, blend ticks, can be interrupted by. Then the code."
- **In Minecraft:** the handler of a GeckoLib controller, a Bedrock controller's `states` and `transitions`, or `AnimationState` fields in vanilla. Decide from synced data, since the client plays the animation and the server knows the reason.
- **Overuse:** 12 states for a mob with 3 clips.

### Animation controller `minecraft`
- **Turkish:** animasyon denetleyicisi (controller)
- **Meaning:** the object that plays one clip at a time on a model. More controllers mean more clips at once.
- **What it changes:** the agent plans which bones belong to which controller. Replaces one controller with every clip in it, or five that fight over the same bone.
- **Prompt line:** "Two controllers: `move` (idle, walk; legs, hips, tail) registered first, `action` (attack, roar; torso, arms, head) registered second. List the bones of each."
- **In Minecraft:** GeckoLib 4 runs controllers in the order you register them, and a later one replaces the channels it animates. Broad clips first, specific ones last. The handler runs every render frame: describe the state there, start nothing. Keep each `RawAnimation` in a `static final` field.
- **Overuse:** one controller per bone.

### Priority `general`
- **Turkish:** öncelik sırası
- **Meaning:** which animation wins when two want the same bone.
- **What it changes:** a stagger beats an attack beats a walk, every time. Replaces accidental order.
- **Prompt line:** "Priority high to low: death, stagger, attack, use item, walk, idle. A lower one never overrides a higher one."
- **In Minecraft:** GeckoLib: registration order. PlayerAnimator and Player Animation Library: a number per layer. The latter's docs suggest 0-10 for idle poses, 1000 for emotes, 1500 and up for gameplay.
- **Overuse:** giving your mod the highest number so it always wins breaks other mods.

### Layering and bone mask `general`
- **Turkish:** katmanlama ve kemik maskesi
- **Meaning:** different clips play on different body parts. The mask is the list of bones a clip may touch.
- **What it changes:** the player can run and cast at once. Replaces attack clips that freeze the legs mid-run.
- **Prompt line:** "The cast owns only torso, head and both arms. Legs stay with vanilla walking. Do not write any key for the leg bones, not even zeros."
- **In Minecraft:** the mask is simply which bones have keys. A key of 0 still counts as a claim on the bone in override systems.
- **Overuse:** upper body only on a big slam: the feet must help there, so root the player for those ticks instead.

### Additive animation `general`
- **Turkish:** üstüne eklenen (additive) animasyon
- **Meaning:** the clip is added on top of the current pose instead of replacing it: breathing over aiming, a flinch over walking.
- **What it changes:** small layers work with any base clip. Replaces exporting "walk with breathing" and "aim with breathing" by hand.
- **Prompt line:** "The flinch is additive: +8° torso pitch at the peak, 5 ticks, zero at both ends, over whatever plays."
- **In Minecraft:** differs per system, so say which one. Bedrock sums clips by default. Vanilla Java offsets the current part pose (`ModelPart.offsetRotation`; that two clips add up is our reading, verify in game). GeckoLib 4 does **not** add between controllers: the later one replaces. There, put breathing on a parent bone and the action on its child, so both rotations show. GeckoLib 5 has `additiveAnimations()` on the controller.
- **Overuse:** three additive layers push arms through the chest. Keep each under about 10°.

### One-shot and trigger `general`
- **Turkish:** tek seferlik animasyon, tetikleme
- **Meaning:** a clip that plays once because something happened, then gives control back.
- **What it changes:** every attack plays, for everyone. Replaces attacks started by a boolean that is missed, or that restarts each tick.
- **Prompt line:** "Attack is a one-shot, triggered once from the server, seen by all nearby players, and it returns to the locomotion state by itself."
- **In Minecraft:** GeckoLib 4: `.triggerableAnim("slam", SLAM)` and `triggerAnim("action", "slam")` on the server. Vanilla: an entity event or synced pose, then `AnimationState.start(tickCount)` on the client. Player clips: your own packet.
- **Overuse:** triggering loops. GeckoLib advises non-looping clips for triggers.

### Hold on last frame `minecraft`
- **Turkish:** son karede kalma
- **Meaning:** the clip ends and its last pose stays until something else plays.
- **What it changes:** sitting, sleeping, dead and open poses stay put. Replaces a chest that opens and snaps shut.
- **Prompt line:** "Split it into three clips: `sit_down` (once), `sit` (loop, breathing), `stand_up` (once). Or hold the last frame of `open`."
- **In Minecraft:** Bedrock `"loop": "hold_on_last_frame"`, Blockbench loop mode Hold, GeckoLib `thenPlayAndHold("open")`. Blockbench lists no hold-on-last for the Modded Entity format; vanilla ships a separate `CAMEL_SIT_POSE` clip and `applyStatic` for fixed poses.
- **Overuse:** a long held pose with no breathing is a statue. Loop a quiet clip instead.

### Rest pose (bind pose) `general`
- **Turkish:** başlangıç pozu, model duruşu
- **Meaning:** the model with no animation. Keyframes are offsets from it.
- **What it changes:** clips combine and reset cleanly. Replaces models built in an action pose, where every clip must first undo the pose.
- **Prompt line:** "Model stands neutral: arms down, legs straight, all bone rotations 0. Clips start and end within 1° of it."
- **In Minecraft:** vanilla `resetPose()` before animating, or rotations pile up each frame. GeckoLib 4 eases unanimated bones back over 5 ticks by default (`getBoneResetTime`).
- **Overuse:** a creature that is always hunched can be modeled hunched. Just keep limb pivots straight.

### In-place and root motion `general`
- **Turkish:** yerinde animasyon ve kök hareketi (root motion)
- **Meaning:** in-place: the clip stays on the spot and code moves the entity. Root motion: the clip itself carries the character.
- **What it changes:** model and hitbox stay together. Replaces lunges where the model leaves its hitbox and snaps back.
- **Prompt line:** "All clips are in-place: the root ends where it started. The lunge distance comes from server velocity on the same ticks as the strike."
- **In Minecraft:** entities, collisions and hitboxes move through code, so in-place is the default. Small root offsets (up to about 4 px) for leaning in are fine. Lunge movement belongs to `minecraft-terms-combat-feel`.
- **Overuse:** real root motion needs a custom system and server checks. Only worth it for a full combat overhaul.

### Animation event keyframe `general`
- **Turkish:** animasyon olayı, ses ve parçacık karesi
- **Meaning:** a marker on the timeline that fires a sound, particle or code at that exact frame.
- **What it changes:** footsteps land on footfalls. Replaces sounds played when the attack is requested.
- **Prompt line:** "Whoosh on the first strike tick, impact dust on the contact tick, footstep on each contact pose. Damage stays on a server timer with the same tick number."
- **In Minecraft:** Blockbench "Animate Effects", then `setSoundKeyframeHandler`, `setParticleKeyframeHandler` or `setCustomInstructionKeyframeHandler` in GeckoLib. Client side, for looks only. Never deal damage from it. Not available in the Modded Entity format.
- **Overuse:** a sound on every small move.

### Interruptible recovery `general`
- **Turkish:** yarıda kesilebilen toparlanma
- **Meaning:** a marked tick from which new input or movement may cut the clip.
- **What it changes:** long, pretty endings without lost control. Replaces a choice between stubby and sticky animations.
- **Prompt line:** "From tick 9 of 16 any movement or attack blends out over 3 ticks. Before tick 9 nothing does."
- **In Minecraft:** store the tick in the ability data. Input buffering and cancel rules belong to `minecraft-terms-combat-feel` and `minecraft-game-feel`.
- **Overuse:** cancel from tick 1 and nobody ever sees the animation.

### Procedural animation `general`
- **Turkish:** kodla üretilen (prosedürel) animasyon
- **Meaning:** code computes the pose from what is happening now: speed, target, slope, health.
- **What it changes:** reacts to the world, with few keyframes. Replaces ten clips for ten angles.
- **Prompt line:** "Clip for the shape, code for the context: head look, lean from speed and tail drag are procedural and added after the clip. The attack stays keyframed."
- **In Minecraft:** after the clip in `setupAnim`, or `setCustomAnimations` in a GeckoLib 4 `GeoModel`. Smooth every input before you use it.
- **Overuse:** the AI reflex is to build everything from `sin(age)`. Procedural means driven by a cause, not by a wave.

### Spring (damped follow) `general`
- **Turkish:** yay-sönüm takibi
- **Meaning:** a value chases a target with some speed of its own, may pass it, and calms down.
- **What it changes:** capes, tails and lanterns react to real movement. Replaces the same canned sway in every situation.
- **Prompt line:** "Lantern angle is a damped spring driven by the change in body speed: one visible overshoot, at rest within 12 ticks, clamped to ±35°."
- **In Minecraft:** step it in the entity's client tick, store old and new value, and interpolate when rendering. Stepping it in the render call makes it depend on the frame rate.
- **Overuse:** weak damping: a lantern that still swings after 3 seconds pulls the eye.

### Inverse kinematics (IK) `general`
- **Turkish:** ters kinematik
- **Meaning:** you give the position of the hand or foot, and the joints above it are solved.
- **What it changes:** spider and mech feet stay on uneven ground. Replaces legs that hang over block edges.
- **Prompt line:** "Two-bone IK per leg. A foot stays planted until it is 0.8 blocks from its home spot, then steps there in 4 ticks with a 5 px lift. Neighbouring legs never step together."
- **In Minecraft:** no vanilla support; you solve it in code on the client. Blockbench has IK as an authoring aid, so poses can be made with it and saved as normal keys.
- **Overuse:** anything smaller than a horse. Blocks are 1 m steps and players rarely look at chicken feet.

### Mirroring `general`
- **Turkish:** aynalama, solak desteği
- **Meaning:** play the clip with left and right swapped.
- **What it changes:** left-handed players and off-hand attacks work, and combos alternate. Replaces a second, hand-copied clip.
- **Prompt line:** "Mirror the slash when the acting arm is the left one. Second hit of the combo is mirrored and 1 tick faster."
- **In Minecraft:** `MirrorModifier` in PlayerAnimator; Player Animation Library adds `MirrorIfLeftHandModifier`. By hand: swap left and right bones, negate Y and Z rotation and X position.
- **Overuse:** a mirrored copy as the whole combo looks cheap. Change the timing or the height too.
