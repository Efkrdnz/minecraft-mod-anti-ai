---
name: minecraft-terms-combat-feel
description: "Combat and game-feel vocabulary for Minecraft mods: hit-stop, startup, recovery, cancel window, input buffer, i-frames, poise, knockback, screen shake, dash, parry. Use to prompt or build attacks and abilities, or when a hit feels weak, floaty, spammy or laggy."
---

# Combat feel terms

"Make the attack feel better" gives the default AI result: damage on key press, big
random shake, an upward launch, particles everywhere. The words here name the exact
thing to change, in units Minecraft runs on. Use them in a prompt, or translate a
vague request into them before writing code.

This skill supplies the words. `minecraft-game-feel` supplies the procedure, the
timing table and the code. Load both when you build something.

## How to use it

1. **Find the complaint** in the table below and take 1-3 terms from it.
2. **Read those entries** in `references/`. Each has a prompt line with numbers, the
   real Minecraft class or field, and when the term makes things worse.
3. **Write the request as: subject + term + number + limit.**
   "Heavy axe slam (subject), 8-tick startup and 12-tick recovery (terms, numbers),
   camera kick only for the attacker, max 1.5° (limit)."
4. **State what stays off.** Feel comes from contrast. If a light hit gets no
   hit-stop and no camera, say so, or the agent adds them to everything.
5. **Build it** with `minecraft-game-feel`, then check with two clients on a
   dedicated server.

Three to six terms per ability is plenty. A prompt with fifteen of them produces an
ability with fifteen effects.

## Say ticks, not frames

Most of these words come from fighting games that count frames at 60 per second.
Minecraft logic runs at 20 ticks per second.

| 60 fps frames | Ticks | Milliseconds |
|---|---|---|
| 3 | 1 | 50 |
| 6 | 2 | 100 |
| 9-10 | 3 | 150-167 |
| 12 | 4 | 200 |
| 30 | 10 | 500 |

An agent that copies "10 frames of hit-stop" as 10 ticks makes the game freeze for
half a second. Always write the unit. Nothing in game logic can be shorter than 1 tick;
only rendering can (with partial ticks).

## The ten terms that change the most

| Term (Turkish) | Say it like this | What it replaces |
|---|---|---|
| **Startup / active / recovery** (hazırlık / etkin / toparlanma) | "4 ticks startup, 1 active, 6 recovery; damage only on the active tick" | damage on the key-press tick |
| **Hit-stop** (vuruş donması) | "2 ticks of hit-stop on the heavy hit only, attacker and target, never the world" | every hit the same, or a global freeze |
| **Knockback curve** (geri itme eğrisi) | "one impulse of 0.6, mostly horizontal, Y at most 0.3, friction does the rest" | floating upward launches, velocity set every tick |
| **Telegraph** (saldırı işareti) | "12-tick wind-up with its own pose and sound before the slam can hurt" | unavoidable damage |
| **Commitment** (geri dönüşsüzlük) | "no jump, turn or item swap during recovery, except the dodge" | spam with no cost |
| **Input buffer** (girdi tamponu) | "remember a press for 5 ticks during recovery, newest press wins" | swallowed key presses |
| **Cancel window** (iptal aralığı) | "recovery can be cancelled into dash from tick 3 after a hit, never on a miss" | either stuck or fully spammable |
| **Hurt immunity** (hasar dokunulmazlığı) | "space multi-hits 10 ticks apart, or send one summed hit" | five-hit combos that deal one hit |
| **Client prediction** (istemci tahmini) | "wind-up plays on the caster's client on the press tick; server decides damage" | 100+ ms of dead air online |
| **Feedback hierarchy** (geri bildirim sıralaması) | "light = sound + 1 sprite; heavy adds hit-stop and a 1° kick" | everything at full strength |

## From complaint to term

| They say (Turkish) | Terms to use | Read |
|---|---|---|
| "It feels weak" (vuruş hissi zayıf) | hit-stop, hit reaction, transient and tail, feedback hierarchy | `references/impact.md` |
| "Floaty" (havada süzülüyor) | knockback curve, launch angle, hang time, fast fall | `references/impact.md`, `references/movement.md` |
| "Spammy" (spam gibi) | recovery, commitment, whiff, attack strength scale | `references/timing.md` |
| "Clunky, stuck" (kütük gibi, takılıyor) | cancel window, input buffer, animation lock | `references/timing.md`, `references/input.md` |
| "It ignores my key" (tuşu yutuyor) | input buffer, denied cue, response time | `references/input.md` |
| "Unfair, no warning" (haksız, ne olduğunu anlamadım) | telegraph, reaction window, tracking, hurtbox | `references/timing.md`, `references/defense.md` |
| "Hits don't register" (vurmuyor) | hitbox, reach, swept hitbox, hurt immunity | `references/defense.md`, `references/netcode.md` |
| "Laggy online" (sunucuda gecikiyor) | client prediction, server authority, grace window | `references/netcode.md` |
| "Makes me sick" (mide bulandırıyor) | trauma, camera kick, falloff, effect scale | `references/camera.md` |
| "The combo is boring" (kombo sıkıcı) | combo string, finisher, hit confirm, delayed attack | `references/timing.md` |
| "The dash feels like a teleport" (dash ışınlanma gibi) | dash curve, momentum carry, FOV kick | `references/movement.md` |
| "Enemies are damage sponges" (düşmanlar sünger) | time to kill, poise break, punish window | `references/defense.md` |

## Turning a vague request into a precise one

Vague: *"Add a cool hammer smash ability with great impact."*

Ask five questions. Answer from context if you can, and pick a default if you cannot.

1. **Weight class?** Light, medium or heavy. This sets every other number.
2. **What warns the target?** Startup length, pose, sound.
3. **What does a miss cost?** Recovery, and whether anything cancels it.
4. **What proves the hit?** One leading channel, at most two supporters.
5. **Who sees and feels it?** Attacker, target, bystanders. Camera is only for the
   attacker and people very close.

Precise: *"Hammer smash, heavy. 8 ticks startup (arms raised, low creak), 1 active
tick, 12 ticks recovery with no cancel. On hit: 2-tick hit-stop on attacker and
target, one radial knockback impulse of 0.7 falling to 0 at 4 blocks, Y 0.35. Camera:
1.5° pitch dip over 4 ticks for players within 8 blocks, scaled by the vanilla effect
sliders. On a miss: ground thud only, no hit-stop, no camera. Damage on the server;
startup pose and sound predicted on the caster's client."*

More pairs, with the reason for every term: `references/prompts.md`.

## Rules when combining terms

- **Pair every power term with a limit.** Hit-stop with a tick cap, shake with a
  degree cap, i-frames with a recovery, buffer with a window.
- **Pick one answer to spam.** Long recovery, a cooldown, a resource or weaker rapid
  hits. All four together feel like punishment.
- **Do not import a whole genre.** Poise, posture, parry and stamina are a system.
  Added to a vanilla-style mod one by one they fight vanilla armor, shields and
  hurt immunity. Choose one and say what it replaces.
- **Vanilla already does some of it.** Attack strength, sweep, crit, sprint
  knockback, hurt tilt, shield delay and hurt immunity exist. Say "extend" or
  "replace", or the agent builds a second copy on top.
- **Numbers here are starting points**, except the ones an entry gives as vanilla or
  as a mod's default. Tune in game.

## References

- `references/timing.md`: startup, active, recovery, telegraph, cancels, combos, whiff.
- `references/impact.md`: hit-stop, reactions, knockback, launchers, sound layers, juice.
- `references/camera.md`: trauma, kick, recoil, FOV, falloff, comfort.
- `references/input.md`: buffering, hold and release, charge, response time, aim help.
- `references/defense.md`: hitbox, reach, i-frames, hurt immunity, poise, parry, time to kill.
- `references/movement.md`: dash, momentum, coyote time, air control, landing.
- `references/netcode.md`: prediction, authority, grace window, broadcast.
- `references/prompts.md`: vague prompt to precise prompt, term by term.
- `references/sources.md`: where each fact comes from, and what is unconfirmed.

## Neighbours

- `minecraft-game-feel`: phases, timing table, networking code, camera code. Its
  limits win if a number here differs.
- `minecraft-ability-vfx`: what the hit looks like.
- `minecraft-terms-animation`: anticipation, follow-through, easing, smear frames.
- `minecraft-terms-vfx`: impact frames, trails, particle words.
- `minecraft-terms-sound`: mixing and layering words.
- `minecraft-terms-mobs-bosses`: phases, aggro, arena and boss patterns.
- `minecraft-terms-systems-code`: damage scaling, balance, cooldown economy.
