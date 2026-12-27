# Prompt pairs: vague to precise

The rewritten prompts are ready to paste. Change numbers, names and versions to fit.
Each ends with why the terms are there.

## 1. Sword slash (player)
**Vague:** "Make a cool sword slash animation."

**Rewritten:**
> PlayerAnimator clip for Forge 1.20.1, 15 ticks, right-handed horizontal slash.
> Key poses: ready; wound up (torso -25° yaw, right arm back 40°, weight on the back foot, head on the target); contact (torso +20°); end of swing (torso +40°, arm across the body).
> Ticks: 4 wind-up, 2 strike (hit on tick 5), 2 hold, 7 recovery. `body` leads, `torso` +1, `rightArm` +2. The left arm does 40% of the right, 2 ticks later: no twinning.
> Curves: ease-out, linear, hold, ease-in-out. No keys on the legs, so vanilla walking stays. Fade in 1, out 4 ticks. First-person mode shows both arms.

**Why:** the tick split gives force, the order of bones removes the robot look, the missing leg keys let the player run and slash, the first-person line makes the caster see it.

## 2. Mob idle
**Vague:** "Add an idle animation so it looks alive."

**Rewritten:**
> GeckoLib 4 clip `misc.idle`, 60-tick seamless loop for a cow-sized swamp beast.
> Breathing on the `chest` bone only: +0.5 px and 1° pitch. Shoulders follow 4 ticks later, the head counter-pitches 0.5°, the tail drags with 6 ticks of phase offset. Root and feet do not move.
> Plus 2 idle variations (ear flick 12 ticks, slow look around 40 ticks), one at random every 200-400 ticks while standing. Each entity starts at a random time.

**Why:** "chest only" stops the bobbing statue, phase offset links the parts, variations and random start stop a herd from moving in sync.

## 3. Walk that slides
**Vague:** "The walk looks weird, fix it."

**Rewritten:**
> The feet slide. Legs are 10 px and swing ±28°, so one cycle covers about 19 px (1.2 blocks). Measure the mob's real speed in blocks per tick and set the cycle to 1.2 ÷ speed ticks.
> Drive the clip by limbSwing and limbSwingAmount, not by age: at speed 0 the pose equals idle. Body lowest just after each footfall (-1 px), two dips per cycle.

**Why:** "foot sliding" names the flaw, the stride length turns it into arithmetic, speed-driven playback also fixes the start and stop.

## 4. Heavy boss slam
**Vague:** "Epic boss ground slam, make it heavy."

**Rewritten:**
> Two-fisted ground slam for a 4-block golem, GeckoLib 4, one-shot trigger `attack.slam`, 50 ticks.
> 18 wind-up (weight shifts back, fists rise, 4-tick moving hold at the top that drifts 2° further), 2 strike (hit on tick 20), 6 hold with the fists down and the body 2 px lower, 24 recovery: hips rise first, torso +3, arms +6, head last.
> Symmetry is wanted here. Curves: slow ease-in up, linear down, no bounce. Dust and sound keyframes on tick 20; damage from the server on tick 20.

**Why:** the moving hold is the player's cue to dodge, the late order in recovery shows mass, "symmetry is wanted" overrides the usual no-twinning rule.

## 5. Spell cast while moving
**Vague:** "Casting animation for my mage, should work when running."

**Rewritten:**
> Upper-body layer: keys only on torso, head and both arms, no leg keys at all, not even zeros.
> Three clips: raise (5 ticks, once), channel (loop, moving hold with 1.5° drift), release (2 ticks forward, 6 back). A new spell cuts release from tick 3 on.
> Priority above walk, below stagger. Blend in 2, out 5 ticks.

**Why:** the bone list is the mask, three clips handle any channel length, priority says what a hit does to it.

## 6. Dragon or snake
**Vague:** "Animate the tail and the wings nicely."

**Rewritten:**
> Tail: 6 nested bones, follow-the-leader yaw wave, 3 ticks later per bone, 4° at the base to 12° at the tip.
> Wings: 24-tick cycle, down-stroke 9 ticks, up-stroke 15 with the wing folded; the tip bone drags 3 ticks; the body rises 2 px during the down-stroke. Bank up to 20° into turns, smoothed over 5 ticks. Glide with only a moving hold when descending.

**Why:** unequal strokes and body reaction sell lift; without them wings are two flapping planks.

## 7. Machine block
**Vague:** "Add an animation to my press block."

**Rewritten:**
> Block entity renderer for the piston part only; the frame stays in the block model.
> Cycle 40 ticks: 12 down (accelerating), 2 hold, 16 up at constant speed, 10 rest. Starting up it reaches full speed over 20 ticks; without power it finishes the stroke and stops at the top.
> Timer in the block entity, old and new value, partial-tick lerp. Straight lines, no arcs, no overshoot.

**Why:** machines need contrast and a rest too, but not the organic terms.

## 8. Gun or staff in first person
**Vague:** "Make the staff feel better when I use it."

**Rewritten:**
> First-person hand transform (NeoForge 1.21.1, `applyForgeHandTransform`): 3 ticks back 0.08 and pitch +12°, 1 tick forward 0.12, settle over 5 ticks with one small overshoot. Lower right of the screen only, never over the crosshair.
> Interpolate with partialTick. No re-equip dip while charging. Leave out idle sway, vanilla has it.

**Why:** most of the feel is in the hand; the last two lines remove the two usual bugs.

## 9. Everything looks floaty
**Vague:** "Make it less floaty."

**Rewritten:**
> Keep the poses, change the curves. Catmull-Rom stays on breathing and tail. Strike keys become linear, holds become step or two equal linear keys, contact frames stop hard.
> Then move hips, torso, arm and weapon apart by 1 tick each, and cut the strike to 2 ticks.

**Why:** "floaty" is nearly always one soft curve plus too-even timing.

## 10. Anime look on purpose
**Vague:** "Anime style attack."

**Rewritten:**
> Stepped animation: 6 strong poses, each held 2 ticks, no in-betweens; the end pose holds 5 ticks. Exaggerate torso and leg angles by 30%. The fast part is one smear sprite (see the VFX terms), not a blurred model. Walking and idle stay smooth.

**Why:** held poses are the style; smoothing them would remove it.
