# Poses and timing

Words for a single action: a swing, a cast, a jump, a door opening. 20 ticks = 1 second.
Numbers are starting points to tune in game, not standards.

Contents: [Anticipation](#anticipation-general) · [Strike / action](#fast-action-few-frames-general) ·
[Follow-through](#follow-through-general) · [Overlapping action](#overlapping-action-general) ·
[Drag](#drag-general) · [Overshoot and settle](#overshoot-and-settle-general) ·
[Key pose](#key-pose-general) · [Pose to pose](#pose-to-pose-and-blocking-general) ·
[Breakdown](#breakdown-pose-general) · [Hold](#hold-general) · [Moving hold](#moving-hold-general) ·
[Easing](#easing-slow-in-slow-out-general) · [Spacing](#spacing-general) · [Weight](#weight-general) ·
[Weight shift](#weight-shift-center-of-mass-general) · [Lead with the hips](#lead-with-the-hips-general) ·
[Line of action](#line-of-action-general) · [Silhouette](#silhouette-general) ·
[Twinning](#twinning-general) · [Arcs](#arcs-general) ·
[Squash and stretch](#squash-and-stretch-general) · [Secondary action](#secondary-action-general) ·
[Exaggeration](#exaggeration-general) · [Stepped animation](#stepped-animation-on-twos-general)

### Anticipation `general`
- **Turkish:** beklenti, hazırlık hareketi (wind-up, "kurulma")
- **Meaning:** a small move in the opposite direction that prepares the main action. The knees bend before a jump; the arm pulls back before a swing.
- **What it changes:** the viewer sees the action coming, so it has force. Replaces the AI habit of a pose that jumps from idle straight to the strike.
- **Prompt line:** "Give the slash 4 ticks of anticipation: torso twists 20° away from the target, sword arm pulls back 35°, head stays on the target."
- **In Minecraft:** keyframes before the hit frame. Player abilities stay short (2-4 ticks, start the pose on the key press); mobs and bosses get longer ones (8-25) because the player has to read them. Ability timing tables are in `minecraft-game-feel`.
- **Overuse:** long wind-ups on player moves feel like input lag. Jumps and dodges want 0-1 ticks; put the crouch into the first moving frame instead.

### Fast action, few frames `general`
- **Turkish:** vuruş karesi, ana hareket
- **Meaning:** the main move takes the fewest frames of the whole clip. The long parts are before and after it.
- **What it changes:** speed comes from contrast. Replaces evenly timed clips (5 ticks up, 5 ticks down, 5 ticks back) where nothing hits.
- **Prompt line:** "Timing ratio 4 / 2 / 7 ticks: wind-up, strike, recovery. The strike covers at least 70% of the total rotation in 2 ticks."
- **In Minecraft:** Better Combat's animation guide splits an attack into 0-50% upswing, 50-60% to the peak, 60-70% end of hit, 70-100% return, on a clip about 20 ticks long. The game scales it to the weapon's cooldown. A good default for weapon mods.
- **Overuse:** if every bone finishes in one tick it reads as a teleport. Keep at least one pose in between on the big bones.

### Follow-through `general`
- **Turkish:** devamlılık, hareketin devamı
- **Meaning:** the body does not stop where the hit happens. It carries on past it, then comes back.
- **What it changes:** adds mass after the hit. Replaces swings that freeze at the contact pose or snap back to idle.
- **Prompt line:** "After the hit frame the sword travels 25° further over 2 ticks, holds 2 ticks, then returns to idle over 6 ticks."
- **In Minecraft:** last third of the clip. Let new input or movement interrupt it, so that the player never waits for it.
- **Overuse:** long follow-through with input locked makes combat feel stuck.

### Overlapping action `general`
- **Turkish:** örtüşen hareket, parçaların farklı zamanda hareket etmesi
- **Meaning:** body parts start and stop at different times. Hips first, then torso, then arm, then weapon.
- **What it changes:** the single biggest cure for robotic motion. Replaces the classic AI clip where every bone has keyframes on the same timestamps.
- **Prompt line:** "Offset the keys: hips at tick 0, torso +1, upper arm +2, weapon and cape +3. No two of these bones may peak on the same tick."
- **In Minecraft:** shift the keyframes of child bones 1-3 ticks later in Blockbench, GeckoLib or PlayerAnimator. Check: list the timestamps per bone; if the lists are identical, it is not overlapping.
- **Overuse:** more than about 4 ticks between hips and hand on a fast attack looks like a noodle. Rigid machines and golems need less.

### Drag `general`
- **Turkish:** gecikme, arkadan sürüklenme
- **Meaning:** loose parts trail behind the part that pulls them: tail, ears, cape, chain, hanging lantern.
- **What it changes:** soft parts look attached and heavy. Replaces tails that wag on their own sine wave, unrelated to the body.
- **Prompt line:** "Tail has 3 bones. Each copies the body's yaw 2 ticks after the bone before it, 60% of its size."
- **In Minecraft:** a chain of nested bones with the same curve, each later and smaller. In Molang: the same `math.sin` with a phase offset per bone.
- **Overuse:** drag on everything (hat, belt, pouch, hair) turns the model into jelly. Two loose parts are enough.

### Overshoot and settle `general`
- **Turkish:** hedefi aşma ve yerine oturma
- **Meaning:** a part goes slightly past its final pose, then comes back and rests.
- **What it changes:** a stop feels physical. Replaces movement that ends dead on the final value.
- **Prompt line:** "Lid opens to 95°, comes back to 88°, rests at 90°: 5 + 2 + 2 ticks. Parts settle on different ticks."
- **In Minecraft:** an extra keyframe, or GeckoLib's `easeOutBack` (its argument scales the overshoot). Vanilla Java keyframes have no easing names, so add the overshoot key by hand.
- **Overuse:** elastic and bounce curves on a stone door or a UI-like object look like a web page. One overshoot of 3-10% of the move; no second bounce.

### Key pose `general`
- **Turkish:** anahtar poz, ana poz
- **Meaning:** one of the few poses that tell the story of the move. If you saw only these stills, you would still understand it.
- **What it changes:** forces the agent to design poses before it writes numbers. Replaces a pile of unrelated bone rotations.
- **Prompt line:** "First describe 4 key poses in words (ready, wound up, contact, recovered), with what the hips, torso, head and both arms do in each. Then write the keyframes."
- **In Minecraft:** all bones keyed on the same tick for the blocking pass only; offset them afterwards (see overlapping action).
- **Overuse:** 10 "key" poses in a 15-tick clip means none of them is key.

### Pose to pose and blocking `general`
- **Turkish:** pozdan poza, kaba geçiş (blocking)
- **Meaning:** set the main poses with no smoothing, check the timing, and only then fill in between.
- **What it changes:** gives a checkable first pass. Replaces one-shot generation that is wrong in ways nobody can point at.
- **Prompt line:** "Work in passes: 1) blocking with step interpolation, 2) breakdowns, 3) offsets and arcs, 4) easing. Show me the tick table after pass 1."
- **In Minecraft:** set keyframes to Step in Blockbench for blocking. Vanilla Java clips know only linear and Catmull-Rom, so convert before export.
- **Overuse:** for a breathing loop or a spinning gear it is wasted work.

### Breakdown pose `general`
- **Turkish:** ara poz, geçiş pozu
- **Meaning:** the pose between two key poses that decides which path the move takes and which end it stays closer to.
- **What it changes:** a computer in-between is the plain average of both poses; a breakdown is a choice. Replaces straight, evenly spaced motion.
- **Prompt line:** "Add one breakdown between wind-up and strike: elbow leads, the weapon still points back, body already 70% of the way."
- **In Minecraft:** one extra keyframe on the main bones, not at the mathematical middle.
- **Overuse:** three breakdowns inside a 2-tick strike are never seen.

### Hold `general`
- **Turkish:** poz bekletme, duraklama
- **Meaning:** the pose stays for a few frames so the eye can read it.
- **What it changes:** poses become visible at 20 ticks per second. Replaces clips that never rest and read as a blur.
- **Prompt line:** "Hold the wound-up pose for 2 ticks and the end-of-swing pose for 3 ticks."
- **In Minecraft:** two keyframes with the same value. With Catmull-Rom the curve can still bulge between them, so set both to linear or step.
- **Overuse:** a dead hold longer than about 6 ticks looks frozen. Switch to a moving hold.

### Moving hold `general`
- **Turkish:** canlı duruş, hafif hareketli bekleme
- **Meaning:** a pose that is held but still drifts a little, so the character does not look switched off.
- **What it changes:** charging, blocking and aiming poses stay alive. Replaces both the statue and the busy wobble.
- **Prompt line:** "While charging, keep the pose but let the torso drift 1.5° deeper over 20 ticks and the hands rise 0.3 px."
- **In Minecraft:** two keys 1-2° apart, or a tiny looping layer on top. Works well for `UseAnim`-style charge poses.
- **Overuse:** visible shaking. If you notice the hold moving, halve it.

### Easing (slow in, slow out) `general`
- **Turkish:** yavaş giriş ve yavaş çıkış, ivmelenme eğrisi
- **Meaning:** how speed changes inside a move. Ease-in starts slowly; ease-out ends slowly.
- **What it changes:** naming the curve per phase gives snap and rest in the right places. Replaces one soft ease-in-out on every key, the main source of "floaty".
- **Prompt line:** "Wind-up ease-out, strike ease-in then hard stop, recovery ease-in-out. Never the same easing on all three."
- **In Minecraft:** GeckoLib accepts the easings.net names (`easeOutCubic`, `easeInOutSine`), stored per keyframe in the JSON. PlayerAnimator accepts them too, without arguments. Vanilla Java keyframes have none: you place extra keys closer together where it should be slow.
- **Overuse:** easing on a part that hits something. An impact has no slow end.

### Spacing `general`
- **Turkish:** kareler arası mesafe
- **Meaning:** how far a part travels on each frame. Timing is how long the move takes; spacing is where it is on each frame.
- **What it changes:** a precise way to ask for acceleration when no easing exists. Replaces equal steps.
- **Prompt line:** "Same 6 ticks, but uneven spacing: the arm is at 5, 15, 35, 80, 95, 100% of its rotation on ticks 1 to 6."
- **In Minecraft:** the right tool for vanilla `AnimationDefinition` clips and for code-driven `setupAnim` poses.
- **Overuse:** a key on every tick for every bone is unreadable and cannot be edited later.

### Weight `general`
- **Turkish:** ağırlık hissi
- **Meaning:** how heavy something looks, shown by how long it takes to start and stop. "Add weight" alone is vague, so say what the mass does.
- **What it changes:** a golem and a goblin stop sharing the same timing. Replaces one timing for all sizes.
- **Prompt line:** "Make it read as 2 tons: starts slowly over 8 ticks, body drops 1.5 px on every footfall, needs 6 ticks to stop, head arrives last."
- **In Minecraft:** longer wind-up and recovery, a small body drop on contact, a step sound on the same tick. Impact shake belongs to `minecraft-terms-combat-feel`.
- **Overuse:** heavy timing on the player's own basic attack makes the game feel slow.

### Weight shift, center of mass `general`
- **Turkish:** ağırlık aktarma, ağırlık merkezi
- **Meaning:** before a foot can lift, the body moves over the other foot. The center of mass stays above what supports it.
- **What it changes:** kicks, stomps and steps look possible. Replaces legs that lift while the body stays centered.
- **Prompt line:** "Before the left leg lifts, shift the whole body 1.5 px to the right and tilt the torso 4° right."
- **In Minecraft:** move the root or body bone. In PlayerAnimator the `body` bone moves the whole player and the chest is `torso`; mixing them up is a common mistake.
- **Overuse:** shifting 3 px or more on every step makes a waddle. Keep that for ducks and penguins.

### Lead with the hips `general`
- **Turkish:** hareketi kalçadan başlatmak
- **Meaning:** power starts at the pelvis and travels out: hips, chest, shoulder, hand.
- **What it changes:** the whole body attacks. Replaces "puppet arms", where only the arm bone has keys.
- **Prompt line:** "Hips turn first by 15°, torso follows 1 tick later by 25°, the arm last. At least 4 bones take part."
- **In Minecraft:** vanilla players have one torso box and no hip bone, so use the `body` bone plus counter-rotated legs, or a custom pivot bone in Player Animation Library. Give your own mobs a hip bone from the start.
- **Overuse:** small gestures (pressing a button, eating) do not need the hips.

### Line of action `general`
- **Turkish:** hareket çizgisi, hareket hattı
- **Meaning:** one imaginary curve through the whole body that shows where the force goes.
- **What it changes:** poses lean and point at something. Replaces upright poses with only the arms moved.
- **Prompt line:** "Wind-up is a curve bent backward (torso -12°, head +8°), strike is a curve bent forward (torso +22°, back leg stretched). The curve flips between them."
- **In Minecraft:** boxes cannot curve, so build the line from torso pitch, head pitch, leg spread and body offset. Elbows and knees need bendy-lib or extra bones.
- **Overuse:** extreme leans detach limbs from the torso box. Look for gaps at the shoulders and hips past about 30°.

### Silhouette `general`
- **Turkish:** siluet
- **Meaning:** the outline of the pose, filled with one color.
- **What it changes:** the action reads at 16 blocks and from behind. Replaces poses where the arm is hidden in front of the chest.
- **Prompt line:** "Check each key pose as a black shape from the front, the side and behind the player: the weapon must stick out of the body in at least two views."
- **In Minecraft:** third person mostly shows the player's back. Mob design silhouettes belong to `minecraft-entity-design`.
- **Overuse:** pushing every limb outward in every pose ends in a permanent star shape.

### Twinning `general`
- **Turkish:** ikizleme, simetrik poz hatası
- **Meaning:** both sides of the body doing the same thing at the same time. Usually a flaw, so ask to avoid it.
- **What it changes:** poses look lived-in. Replaces both arms at exactly ±30°, which agents write by copying a line and flipping the sign.
- **Prompt line:** "No twinning: left arm 40% of the right arm's rotation and 2 ticks later. Feet staggered by 3 px."
- **In Minecraft:** search the clip for left/right values that differ only in sign.
- **Overuse:** real symmetry is correct for a ground slam with both fists, a roar or wings. Say so when you want it.

### Arcs `general`
- **Turkish:** yay hareketi, kavisli yol
- **Meaning:** living limbs travel along curves, not straight lines.
- **What it changes:** swings and head turns look organic. Replaces one-axis moves.
- **Prompt line:** "Head turns on an arc: pitch dips 6° in the middle of the yaw turn. The sword tip draws a curve, not a line: animate X and Z rotation together."
- **In Minecraft:** key at least two axes, or use Catmull-Rom on the path. Blockbench motion trails show the path of a bone.
- **Overuse:** pistons, turrets, doors and golems should move straight. A strike with a perfect arc and soft ends turns floaty.

### Squash and stretch `general`
- **Turkish:** esneme ve sıkışma
- **Meaning:** a soft thing flattens on impact and lengthens when it moves fast, keeping its volume.
- **What it changes:** slimes, bouncing items and small creatures gain life. Replaces plain uniform scale pulsing.
- **Prompt line:** "On landing scale Y 0.85 and X/Z 1.08 for 2 ticks, back to 1.0 over 3 ticks."
- **In Minecraft:** vanilla does it on slimes (`Slime.squish`, `targetSquish`). Use scale channels on a root bone.
- **Overuse:** scaling breaks the pixel grid, so stay within about 15% and a few ticks. On armored or stone mobs fake it with poses: knees bend, body drops.

### Secondary action `general`
- **Turkish:** ikincil hareket
- **Meaning:** a small extra action that supports the main one: sniffing while walking, a hand on the hilt while waiting.
- **What it changes:** gives character. Replaces a second main action that fights for attention.
- **Prompt line:** "While it walks, it glances left once every 3 loops. Small: head yaw 12°, 10 ticks."
- **In Minecraft:** a separate clip or controller that owns only the head or one arm.
- **Overuse:** during an attack it hides the telegraph. Keep it to idle and walk.

### Exaggeration `general`
- **Turkish:** abartı
- **Meaning:** push the pose further than real life so that it survives distance and low detail.
- **What it changes:** a 12-pixel arm needs bigger angles than a realistic model. Replaces timid 5-10° moves nobody sees.
- **Prompt line:** "Push the strike pose 30% past what looks right in the editor, then hold it for 2 ticks."
- **In Minecraft:** judge at game distance, in third person, at 70 FOV, not zoomed in on the editor.
- **Overuse:** keep one level across the mod. One cartoon mob among vanilla ones looks like a different game.

### Stepped animation, "on twos" `general`
- **Turkish:** kademeli animasyon, kare atlamalı stil
- **Meaning:** poses change without in-betweens, each held for 2 or more frames, like hand-drawn animation. Arc System Works built Guilty Gear Xrd's anime look on held poses.
- **What it changes:** an anime or stop-motion look, on purpose. Replaces the smooth default when the mod is anime-styled.
- **Prompt line:** "Animate the attack stepped, a new pose every 2 ticks, no interpolation. Walk and idle stay smooth."
- **In Minecraft:** Step keys in Blockbench, `step` easing in GeckoLib, `CONSTANT` ease in PlayerAnimator. Vanilla Java clips have only linear and Catmull-Rom: fake a step with two linear keys 0.01 s apart (0.01 s is our value, test it).
- **Overuse:** next to smooth vanilla mobs a stepped walk looks like lag. Use it for attacks, clones, glitches or puppets, and keep the camera smooth.
