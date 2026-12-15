# Tick-by-tick timelines

Tick 0 = the tick the client sees the key press. "S" = server, "C" = caster's
client, "O" = other players' clients. Server ticks are shifted by about half the
ping; that is fine, because only cosmetics run on C before the server answers.
Base style: vanilla-faithful. See `references/style-tuning.md` for the others.

## 1. Slash (melee skill, cooldown 15)

| Tick | Body | Sound | Sprite | Camera / HUD |
|---|---|---|---|---|
| 0 | C: clip starts, arm pulls back (wind-up), request sent | C: quiet whoosh-in, pitch 1.3 | - | - |
| 1-2 | arm held back, torso turned | - | 1 glint on blade (2-frame) | - |
| 3 | S: action tick → swept box in front, damage, knockback 0.5 | S (others): `PLAYER_ATTACK_SWEEP` 0.9-1.1 | slash sprite (6 frames, holds 1-1-1-1-2-2) | HUD slot starts cooldown sweep |
| 4 | strike pose held | on hit: hit sound per target | per target: 3 small hit sparks | on crit: hit-stop 2 (C pauses clip), 0.5° roll |
| 5-9 | recovery, arm returns | - | slash sprite fades by frames | attack indicator refills (`resetAttackStrengthTicker`) |
| 10 | free to act; buffered press fires here | - | - | - |
| 18 | cooldown ends | quiet ready click | - | slot "ready" frame 4 ticks |

## 2. Dash (cooldown 40)

| Tick | Body | Sound | Sprite | Camera / HUD |
|---|---|---|---|---|
| 0 | C: lean forward pose; request sent | C: short whoosh | 2 dust puffs at feet | - |
| 1 | S: allow → cooldown, `resetFallDistance()`, anim to O | S (others): whoosh | - | FOV +6% |
| 1-4 | C: velocity = input dir × 1.0 each tick | - | 1 afterimage/streak sprite per tick (≤ 4 total) | FOV held |
| 5-9 | slide-out by friction, no new dash | landing scuff if on ground | 2 dust puffs on stop | FOV back over 3 ticks |
| 41 | ready | quiet click | - | slot ready frame |

## 3. Ground slam (cooldown 160)

| Tick | Body | Sound | Sprite | Camera / HUD |
|---|---|---|---|---|
| 0 | C: crouch, weapon raised (wind-up), request | C: low inhale/charge | gather sprite at feet | - |
| 0-5 | crouch held, slight shake of the arms in the clip (not the camera) | - | 2-3 debris bits rise | - |
| 6 | C: leap impulse up 0.7 + forward 0.5; S: slam flag on, fall reset | S: jump whoosh | - | - |
| 6-~16 | arc in air, weapon overhead | - | - | - |
| land | S: action → radial damage r=4, knockback 0.8 × falloff, Y 0.4 | S: `GENERIC_EXPLODE` 0.4 vol pitch 1.2 + `ANVIL_LAND` 0.3 vol pitch 0.6 | crack decal + shockwave ring sprite (one particle) + 8 block-debris | C: hit-stop 3, pitch dip 1.5° → 1 → 1 → 0.5 → 0 |
| land+1..+12 | recovery: weapon stuck in ground, pull out | rumble tail | debris falls, 3 smoke puffs | HUD cooldown starts |

## 4. Beam (charge, sustain, cooldown 140)

| Tick | Body | Sound | Sprite | Camera / HUD |
|---|---|---|---|---|
| 0 | C: both hands forward (`BOW`-like pose or clip); walking slowed | C: charge loop start, pitch 0.8 | gather sprite at hands | charge pip 1 |
| 5 | stage 2 | pitch 1.0 | bigger gather frame | pip 2 |
| 10 | stage 3 (full) | pitch 1.25 + click | glint | pip 3; FOV -2% (arcane only) |
| release | S: beam starts (textured quad), damage pulse every 10 ticks | S: beam start crack + loop | impact sprite at hit point each pulse | C: 0.5° kick on first tick only |
| +1..+40 | arms held, small recoil in clip each pulse | loop | 1 spark per pulse at hit point | resource bar drains in steps |
| end | recovery 8 ticks, arms lower | loop stops with a tail | beam shrinks over 3 frames | cooldown starts |

Pulse damage every 10 ticks lines up with vanilla hurt immunity. Faster pulses
need `target.invulnerableTime = 0` before `hurt` and should stay ≥ 5 ticks apart.

## 5. Summon (cooldown 400)

| Tick | Body | Sound | Sprite | Camera / HUD |
|---|---|---|---|---|
| 0 | C: hand raised / staff planted (wind-up) | C: low hum start | circle sprite on ground at target spot (visible to all from S) | - |
| 0-19 | hold; circle frames step every 4 ticks | hum rises in 2 steps | 1 mote per 4 ticks | - |
| 20 | S: action → entity spawned, AI disabled, pushed nearby mobs 0.3 | S: burst sound | burst sprite + 5 motes | - |
| 21-35 | caster recovery (hand lowers); summon "rises" (its own spawn anim / sinking-in model) | - | circle fades | cooldown starts |
| 36 | summon AI enabled | summon's own ambient | - | - |

A summon that acts on the tick it appears reads as a glitch. Give it 10-20 ticks
of arrival, during which it can't attack (and ideally can't be damaged either).
