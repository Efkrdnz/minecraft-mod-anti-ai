---
name: minecraft-terms-animation
description: "Animation vocabulary for Minecraft mods: anticipation, overlap, holds, arcs, easing, idle, walk cycle, blending, Molang, GeckoLib, PlayerAnimator, vanilla keyframes. Use to prompt, make or fix a player, mob, item or block animation that looks stiff, floaty or robotic."
---

# Animation words that change the result

"Make a cool attack animation" gives every bone the same three evenly spaced keys and one
soft curve. An animator's words carry decisions: when, which part first, how far, how long
to wait. Use this skill in two ways:

- **Writing a prompt:** pick 4-7 terms, each with a number, in the pattern below.
- **Doing the work:** turn a vague request into that pattern yourself, show it in two or
  three lines, then animate from it.

This skill holds the words. The procedure is elsewhere: `minecraft-game-feel` (ability
timing, sync), `minecraft-entity-design` (mob models and clips). House style:
`minecraft-anti-ai-style`. That style says sprites and UI step in frames; bodies and
models are different, they interpolate.

## The 12 terms with the most effect

| Term | Turkish | Say it like this | Cures |
|---|---|---|---|
| **Overlapping action** | örtüşen hareket | "hips tick 0, torso +1, arm +2, weapon +3; no shared peaks" | robot: every bone keyed on the same tick |
| **Anticipation** | beklenti, hazırlık | "4 ticks back before the 2-tick strike" | hits with no force |
| **Timing contrast** | zamanlama farkı | "wind-up 4, strike 2, recovery 7 ticks" | even, sleepy motion |
| **Hold** | poz bekletme | "hold the wound-up pose 2 ticks, the end pose 3" | a blur nobody can read |
| **Follow-through, settle** | devamlılık, yerine oturma | "goes 25° past the hit, then rests" | dead stops |
| **Easing per phase** | faza göre ivme | "smooth, then linear strike, then smooth" | floaty: one curve everywhere |
| **Lead with the hips** | kalçadan başlatma | "4 bones or more take part, not only the arm" | puppet arms |
| **No twinning** | simetriyi kır | "left arm 40% of the right, 2 ticks later" | mirrored ±30° arms |
| **Speed-driven walk, no foot sliding** | hıza bağlı yürüyüş | "driven by distance; stride matches speed" | treadmill legs |
| **Breathing idle on the chest** | nefes alma | "chest 0.5 px and 1°, root and feet still" | the whole body bobbing |
| **Layering with a bone list** | katmanlama | "attack owns torso, head, arms; no keys on legs" | frozen legs, flicker |
| **Cross-fade in ticks** | yumuşak geçiş | "idle to walk 4, into attack 1, back 5" | poses that pop |

If there is room for one sentence only, use: *"Offset the bones in time, give it 4 ticks of
anticipation, a 2-tick linear strike, a 2-tick hold, and let the weapon settle last."*

## From vague to precise

Fill these slots. Leave out what does not apply.

1. **Who and how heavy:** "bear-sized, slow to start and to stop".
2. **Key poses in words:** ready, wound up, contact, recovered. Say what hips, torso, head and arms do.
3. **Tick budget:** wind-up / strike / hold / recovery. 20 ticks = 1 s. Name the hit tick.
4. **Order of parts:** who leads, who drags, by how many ticks.
5. **Curve per phase.**
6. **Bones it may touch,** what plays underneath, blend ticks in and out.
7. **System and version:** vanilla keyframes, GeckoLib 4, PlayerAnimator; loader and Minecraft version.
8. **What it must not do:** two or three named flaws: twinning, foot sliding, pops, whole-body sine.

Template:

> Animate [action] for [body, weight] in [system, version]. Key poses: [4 short poses].
> Ticks: [a] wind-up, [b] strike (hit on tick [n]), [c] hold, [d] recovery. [Bone] leads,
> then [bone] +1, [bone] +2; [loose part] drags 3 ticks. Curves: smooth, linear, step,
> smooth. Only bones [list]; blend in [x], out [y] ticks. No twinning, no foot sliding.

### Words that sound helpful but are not

| Instead of | Write |
|---|---|
| smooth | the easing per phase, or "Catmull-Rom on the idle only" |
| dynamic, epic, cool | line of action with torso angles, exaggeration in % |
| heavy | slow start in ticks, body drop in pixels, late settle |
| natural, realistic | overlapping action, weight shift, no twinning |
| snappy | strike length in ticks and a hard stop |
| more subtle | lower amplitude, same frequency |
| fluid transitions | blend ticks per pair of states |
| alive | breathing idle, 2 idle variations, look-at with lag |

## Engine facts that break generated animations

- **GeckoLib 4:** a later controller *replaces* the channels of an earlier one, it does not
  add. The transition length is 0 unless you pass it. Bedrock's
  `query.modified_distance_moved` is not on its query list.
- **Vanilla Java keyframes:** linear and Catmull-Rom only. No easing names, no step, no
  Molang, no cross-fade, no sound keys. Start and end clips in the rest pose.
- **PlayerAnimator:** the chest is `torso`; `body` moves the whole player. Without a
  first-person mode the caster does not see the clip in first person.
- **Molang** trigonometry uses degrees. A loop is clean when frequency × length is a multiple of 360.
- **Vanilla arms already sway** on humanoids. Do not add a second sway.
- **No knees or elbows** on the vanilla player: build poses from torso, head and whole-body offset.

## Check before calling it done

- [ ] List the key times per bone. Are they different between hips, torso, arm and weapon?
- [ ] Is the strike the shortest phase, and is there a hold you can point to?
- [ ] Are left and right values more than a flipped sign?
- [ ] Is the hit frame on a whole tick, the same number as the damage tick?
- [ ] At speed 0, are the legs still? At full speed, do planted feet stay on their block?
- [ ] Is there a blend for every state change, also when a clip is cut short?
- [ ] Watched at normal speed, from game distance, in third and first person?

Only someone looking at the game can judge the last point. If you could not run it, say so.

## Read next

- [references/poses-and-timing.md](references/poses-and-timing.md): single actions. Anticipation, holds, easing, spacing, weight, arcs, twinning, stepped style.
- [references/loops-and-locomotion.md](references/loops-and-locomotion.md): idle, walk, stride math, gait, landing, tails, look-at.
- [references/blending-and-states.md](references/blending-and-states.md): pops, cross-fade, state machine, layers, additive, triggers, events, IK, springs.
- [references/minecraft-tools.md](references/minecraft-tools.md): what vanilla keyframes, GeckoLib, Bedrock files and PlayerAnimator can do; partial ticks, Molang, first person, blocks, display entities.
- [references/prompts.md](references/prompts.md): vague prompt and rewritten prompt pairs.
- [references/sources.md](references/sources.md): sources and the open "verify" list.

Neighbours: hit-stop, camera, input buffering and lunges are in `minecraft-terms-combat-feel`;
smear and slash sprites in `minecraft-terms-vfx`; rigs and UV in
`minecraft-terms-models-rendering`; creature behaviour in `minecraft-terms-mobs-bosses`.

Numbers here are starting points, not standards. Too many terms also hurt: seven clear
instructions beat twenty, and a chicken needs three.
