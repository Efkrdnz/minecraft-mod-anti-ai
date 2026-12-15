# Tuning feel per art style

The art styles are defined in `minecraft-art-styles`. Visual language (palettes,
frames, particles) lives there; this file is how each style should **move and hit**.
Same ability, different style: change the holds, sounds and impact channel, not
the rules (three phases, server decides, small camera).

## Summary table

| Style | Wind-up | Action | Recovery | Hit-stop | Camera | Knockback | Sound family |
|---|---|---|---|---|---|---|---|
| vanilla-faithful | vanilla-short (2-4) | 1 | vanilla (swing 6) | 0-1 | none except slam | vanilla 0.4-0.9 | vanilla sounds, pitch ±10% |
| rustic | long, heavy (4-8) | 1 | long (8-12) | 2-3 on heavy | 1° pitch dip on heavy | low arc, mostly horizontal | wood thunks, anvil, chain, grindstone |
| arcane / runic | staged charge (8-20, 2-3 stages) | 1-2 | medium | 1 | none; small FOV pull at full charge | light push, no lift | amethyst chimes, enchant, bell, pitched up per stage |
| tech / industrial | short spin-up (2-5) with stepped pips | 1, rapid repeats | short, with "vent" | 0-1 | recoil kick 0.5-1° pitch up | short, stiff | pistons, dispenser, iron door, redstone clicks |
| nature / organic | soft (4-6, uneven holds) | 2 | medium, drifting | 0 | none | push, Y ~0.1, slower slide | grass, leaves, azalea, bee, water |
| dark / eldritch | long and uneven (8-15), with a still pause | 1, sudden | long, lingering | 2-3 | slight FOV pull-in, no shake | pull toward caster or drag | sculk, warden heartbeat, soul sand, low pitch 0.5-0.7 |

## vanilla-faithful
- Copy vanilla timings exactly: sword swing 6 ticks, attack strength recharge,
  bow 20-tick draw, crossbow 25. A mod ability should feel like a new enchant or
  a new mob attack, not a fighting game.
- Use `resetAttackStrengthTicker()` and the item cooldown sweep for readability;
  no custom HUD unless needed.
- Camera only for a ground slam, and only as much as a nearby TNT would make you feel.
- Arm poses from vanilla `UseAnim` first; PlayerAnimator clips subtle (≤ 30° swings).

## rustic (wood, iron, leather, hand tools)
- Weight is the theme: longer wind-ups with a visible lift, a 2-tick hold at the
  top, then the drop. Missing costs a lot of recovery.
- Heavy hits get 2-3 hit-stop and a short pitch dip; light hits get nothing.
- Knockback is a shove, not a launch: horizontal 0.6-0.8, Y ≤ 0.25.
- Charging is stepped by "creaks" (bow string, chain links): 2 stages max.
- Cooldowns read as physical: tool durability-style bar, a grindstone sound when ready.

## arcane / runic
- The wind-up is the show: a stage per rune, each a pitch step up (0.8 → 1.0 →
  1.25), each with a glyph sprite. The release is quick and clean.
- No camera shake at all; at full charge a tiny FOV pull-in (2-3%) signals "ready".
- Knockback is a clean push without lift; summons rise over 10-20 ticks.
- Cast poses: both hands forward or up (`TOOT_HORN`/`BOW`-like or a PlayerAnimator
  clip); keep the arms still while channeling, motion comes from sprites.
- "Ready" cue: a soft chime and the rune icon lights up (sprite swap).

## tech / industrial
- Feels mechanical: timings are regular and stepped (spin-up pips at 2-tick
  intervals, heat bar segments). This is the one style where even holds fit.
- Recoil instead of shake: pitch kicks up 0.5-1°, returns in 2-3 ticks. The
  player's aim recovers like a real weapon.
- Rapid fire: action 1 tick, 3-5 ticks between shots, heat instead of cooldown;
  overheat gives a long "vent" recovery with a steam sprite and a hiss.
- Sounds layered: click (wind-up), bang/zap (action), servo or piston (recovery).
- Dash = thruster: short wind-up, FOV +8%, a hard stop at the end (higher friction).

## nature / organic
- Soft and alive: uneven holds (3-2-4), no hard snaps, actions 2 ticks.
- Knockback is a gust or vine push: low lift, longer slide (apply once, let
  friction work), never a launch.
- Healing and growth abilities: long wind-up is fine because they are not attacks;
  the payoff appears in 2-3 stepped bursts.
- No hit-stop, no camera. The leaves and the sound do the talking.
- Summons sprout: hidden for 4 ticks, then rise over 10-15 ticks before acting.

## dark / eldritch
- Unease from timing: a long wind-up with a dead-still pause (3-5 ticks of nothing
  but a low heartbeat), then a sudden 1-tick action. Uneven, never rhythmic.
- Hit-stop 2-3 on heavy hits, paired with a low thud and a short darkness-style
  overlay frame (respect `screenEffectScale`). No random shake.
- Pull, not push: drag targets toward the caster a little, or root them
  (slowness for 10-20 ticks) instead of knocking them back.
- Lingering recovery: aftermath sprites (soot, sculk motes) stay 20-40 ticks.
- Use the vanilla darkness/warden sounds sparingly; pitch everything down.

## Mixing styles
A mod usually has one main style. If abilities come from different "schools",
give each school its timing profile from this table and keep the rules shared.
Players learn a school by its rhythm.
