# Timing and impact

Everything here is in game ticks (20 per second, 50 ms each). Logic runs on ticks,
so timing designed in ticks is what players actually get, on any machine.

## 1. Anticipation, action, recovery

| Phase | What it is for | What happens | Can be cancelled? |
|---|---|---|---|
| Anticipation (wind-up) | tells everyone what is coming; gives weight | pose builds, a gather sound or glint, maybe slowed movement | by the caster (fake-out) or by being hit, if the design allows |
| Action | the hit | 1-2 ticks: damage, impact sprite, impact sound, knockback | no |
| Recovery | commitment; lets the target answer | pose returns, aftermath sprites, no new action (buffer inputs) | only by a dodge/dash skill, if at all |

Rules of thumb:
- **Wind-up length = how much it hurts.** 1-2 ticks for a jab, 3-4 for a slash,
  6-10 for a slam, 15-30 for a summon or ultimate. A big hit with no wind-up feels
  cheap and is unfair in PvP.
- **Action is short.** 1-2 ticks. Long actions are sustained abilities (beams,
  auras) and pulse damage instead.
- **Recovery ≥ wind-up for big hits.** Missing a slam should cost you.
- **Uneven holds.** 3 ticks of wind-up then 1 tick of action reads as a snap.
  Equal phases (3-3-3) read as a metronome.
- **Vanilla reference:** sword swing animation is 6 ticks
  (`LivingEntity#getCurrentSwingDuration`); attack strength recharge for a sword is
  ~12.5 ticks (1.6 attack speed); entity hurt immunity is 10 ticks
  (`invulnerableTime` 20, hits blocked while > 10); bow full draw is 20 ticks;
  crossbow quick-charge-free load is 25 ticks; trident riptide needs 10 ticks of use.

### Use the vanilla attack indicator for free
After a melee ability, call `player.resetAttackStrengthTicker()` (Yarn
`resetLastAttackedTicks()`) on both sides. The vanilla crosshair/hotbar attack
indicator then shows recovery, and the next normal hit is weak, which is honest.

## 2. Hit-stop

The pause on a strong hit that sells weight. In Minecraft it has to be local and
tiny, because the world keeps running for everyone else.

| Hit | Hit-stop |
|---|---|
| normal attack, slash, beam pulse | 0 (a held impact sprite frame is enough) |
| crit, finisher, parry success | 1-2 |
| ground slam, heavy charged hit | 2-3 |
| anything | never > 3 seen live |

How (details in `../minecraft-ability-vfx/references/motion-and-timing.md`):
- **Server**: store the knockback vector, zero the target's motion now, apply it
  after N ticks if the target is still alive and in range.
- **Caster's client** (from a hit-confirm packet): pause your own ability
  animation layer for N ticks (PlayerAnimator `SpeedModifier` at 0, or hold the
  current GeckoLib keyframe), hold the impact sprite's first frame for N ticks.
- **Victim's client**: nothing special; the vanilla hurt flash already plays.

Hit-stop holds the fighters, a freeze frame holds the picture, a speed ramp bends the time of the swing.
All three, and all the rest, in one order and ready to install: `minecraft-impact-frame`.

## 3. Knockback

Vanilla numbers (strength passed to `LivingEntity#knockback`):

| Source | Strength | Notes |
|---|---|---|
| any hurt with a direction (base) | 0.4 | applied in `hurt` |
| sprint hit / Knockback I | +0.5 each level | player attack adds `level * 0.5` |
| `knockback()` Y on ground | min(0.4, vy/2 + strength) | vanilla caps the hop at 0.4 |

Rules:
- Call `target.knockback(strength, dirX, dirZ)` where `(dirX, dirZ)` points **from
  the target toward the attacker** (vanilla passes `sin(yaw), -cos(yaw)`); it
  scales by `1 - KNOCKBACK_RESISTANCE`, so iron golems and netherite wearers stay put.
- Need extra lift for a launcher? Add it after: `target.push(0, 0.2, 0)`. Keep
  total Y ≤ 0.45 unless being launched is the whole point.
- **Players**: knockback on a `ServerPlayer` only reaches their client if you set
  `target.hurtMarked = true` (Yarn `velocityModified`). `hurt()` does this for you;
  if you push without damage, set it yourself.
- **Never set velocity every tick** for a push. One impulse, then vanilla
  friction and gravity do the rest. That is what makes it feel solid.
- Radial (slam): direction from center to target, strength falls off with
  distance (`s * (1 - d / radius)`), skip targets behind full blocks
  (`level.clip` from center to eye).
- Pull (hook, vortex): one impulse toward the caster, capped so they land just in
  front, not inside you.

## 4. Camera

The player's eyes belong to the player.

| Allowed | Size | When |
|---|---|---|
| roll or pitch nudge | ≤ 1.5° start, stepped decay to 0 over ≤ 6 ticks | own heavy hit, slam, nearby explosion |
| recoil kick (pitch up) | 0.5-1°, back in 2-3 ticks | firing a gun/charged shot (tech style) |
| FOV change | ≤ 10% like sprint/bow | dash action ticks, full charge |
| full-screen overlay PNG | per state | frozen, cursed, burning (while it lasts) |

Scale every nudge by `options.screenEffectScale().get()` and FOV by
`options.fovEffectScale().get()` (Yarn `getDistortionEffectScale()`,
`getFovEffectScale()`), plus a mod config toggle. At 0, nothing moves.
Vanilla's own hurt tilt (`GameRenderer#bobHurt`, Yarn `tiltViewWhenHurt`) already
plays when the player is damaged; don't add a second shake on top for being hit.
Larger values, for the heaviest hit only: `minecraft-impact-frame`.

Hooks: Forge 1.20.1 / NeoForge 1.21.1 `ViewportEvent.ComputeCameraAngles` and
`ComputeFovModifierEvent`; Fabric 1.21.1 a mixin into `Camera#setup` (Yarn
`Camera#update`) at TAIL, or `GameRenderer#bobHurt` for roll. Code:
`examples/CameraNudge.java`.

## 5. Feedback layering

Five channels. Each beat gets one leader and at most two supporters.

| Channel | Leads on | Notes |
|---|---|---|
| Body (player/item animation) | wind-up, recovery | the first thing other players read |
| Sound | wind-up start, action | the first thing the caster reads; pitch ±10% random |
| Sprite particles | action, aftermath | `minecraft-ability-vfx` |
| Camera / hit-stop | heavy action only | rarest channel; its rarity is the point |
| HUD | state changes only | cooldown start, charge stage, ready |

Budget per use:

| Weight | Layers on the action tick |
|---|---|
| light (jab, small cast) | sound + 1 sprite |
| medium (slash, shot) | sound + sprites + body |
| heavy (slam, finisher) | sound (2 layered) + sprites + body + hit-stop + camera |

If everything is heavy, nothing is. A mod with 8 abilities should have 1-2 heavy ones.

### Sounds, concretely
- Two sounds per big action: a transient (hit, crack, thud) and a tail
  (rumble, ring, whoosh) at lower volume, often a vanilla sound pitched down.
- Wind-up gets its own quiet sound so the attack can be heard coming.
- Server: `level.playSound(caster, x, y, z, sound, source, vol, pitch)`. With a
  player as the first argument the server sends it to everyone nearby **except**
  that player. The caster's client played it already as a prediction. Passing
  `null` makes the caster hear it twice (once predicted, once late).
- `SoundSource.PLAYERS` for player abilities, `HOSTILE` for mob attacks, so the
  volume sliders work.
