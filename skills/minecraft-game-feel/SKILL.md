---
name: minecraft-game-feel
description: "Make a Minecraft mod attack, weapon, leap or ability of your own feel weighty: wind-up, recovery, hit-stop, knockback, camera shake, FOV, player animations, cooldown feedback, keybinds, input buffer, sync."
---

# Game feel: timing, impact, animation and sync

`minecraft-ability-vfx` makes an ability *look* hand-made. This skill makes it
*feel* hand-made: when it starts, how hard it lands, how long you are committed,
how you know it is ready again, and that it works the same on a server with 150 ms
ping as in single player.

## How AI-made abilities feel

1. **Instant.** Key press → damage on the same tick. No wind-up, no recovery, so
   there is no weight and no way for anyone to read or dodge it.
2. **Shake everything.** Big random camera shake on every hit, cast and step. Or
   forced camera turns and FOV zooms of 30%.
3. **Floaty knockback.** `setDeltaMovement(0, 1.5, 0)` or a big upward push set
   every tick, enemies drifting like balloons. Or knockback that ignores
   knockback resistance and never reaches the client for players.
4. **Unreadable cooldowns.** "Ability on cooldown: 3.2s" in chat, or nothing at
   all: the key just silently does nothing.
5. **Client-only or server-only.** Damage done in a client key handler (works in
   single player, does nothing on a server), or camera/animation code called from
   server logic (crashes a dedicated server).
6. **No body.** The player model does not move. The ability comes out of a
   standing T-pose player holding the item still.
7. **Teleport dashes.** `setPos(x + look * 8)` through walls, into blocks, and
   then the player dies of fall damage or gets "moved too quickly" kicks.
8. **Keybind soup.** Six abilities on default R, G, V, Z, X, C that collide with
   vanilla and popular mods, no conflict context, no category.
9. **One beat, one channel.** Either only a particle, or sound + particle + shake +
   flash + chat message all at full strength on every use.

## The rules

### Must
- **Every action has three phases in ticks**: anticipation (wind-up), action
  (the hit), recovery (committed, cannot act). Damage and hitboxes run on the
  server on the action tick, never on the key-press tick. See
  `references/timing-and-impact.md` and the table below.
- **Predict on the client, decide on the server.** On press, the caster's client
  starts the wind-up animation and sound at once, and sends a request packet.
  The server checks cooldown and resources, runs the action tick, and tells
  nearby players to play the animation. If the server says no, the client cancels.
  See `references/networking-and-sync.md`.
- **Impact comes from layering, not strength.** One leading channel per beat:
  sound + sprite on every hit, add 2-3 ticks of hit-stop on heavy hits, add a
  small camera nudge only on the heaviest. HUD changes only when state changes.
- **For the one heaviest hit, install `minecraft-impact-frame`**: freeze frame, hit-stop, shake, FOV, sound and follow-through on one clock, tuned in one file. Do not pile those parts on the hit tick yourself. A beam, dash, charge or domain built the same way: `minecraft-ability-kits`.
- **Knockback is one impulse**, mostly horizontal, through `LivingEntity.knockback`
  (respects knockback resistance), with `hurtMarked = true` so players receive it.
- **Camera is borrowed, never taken.** Nudges ≤ 1.5°, ≤ 6 ticks, stepped decay,
  scaled by `options.screenEffectScale()`, only for the player at the center.
- **The body moves.** A held item uses a vanilla `UseAnim` or arm pose at minimum;
  signature abilities get a short PlayerAnimator (or GeckoLib for the item) clip
  with the same three phases. See `references/animation.md`.
- **Cooldowns are visible where the eye already is**: the item cooldown sweep,
  the vanilla attack indicator, a HUD slot from `minecraft-gui-hud`. When ready:
  one short sound and one sprite frame, never chat. See
  `references/input-and-feedback.md`.
- **Inputs are forgiving.** Buffer a press for 4-6 ticks during recovery; charge on
  hold, release on key up; one or two default keys at most, `IN_GAME` context,
  own category, the rest unbound.
- **Movement abilities move, they do not teleport.** Velocity through vanilla
  collision, fall distance reset, speeds the server movement check accepts.
  See `references/movement-abilities.md`.

### Must not
- No damage, entity spawning or health changes in client code.
- No `Minecraft`, `Camera`, `LocalPlayer` or renderer classes referenced from
  common or server code paths.
- No camera shake on every hit, cast, step or sustained beam. No forced camera
  rotation, no auto-aim, no perspective switch.
- No knockback set every tick, no Y > 0.45 unless the ability is a launcher.
- No hit-stop longer than 3 ticks seen live, no changing tick rate or sleeping threads.
- No cooldown stored in item NBT/components that makes the held item bob
  (re-equip animation) every tick.
- No chat or action bar text as the only feedback for "used", "not ready" or "ready".

## Procedure for a new ability

1. Write its timeline as a tick table: what happens on each tick for wind-up,
   action and recovery, in four columns: body, sound, sprite, camera/HUD. Start
   from the timing table below and `examples/ability-timelines.md`.
2. Pick the input: tap, hold-to-charge or toggle. Pick the default key (or none).
3. Build the server side first: request packet, cooldown/resource check, a tick
   state machine (`examples/AbilityTimeline.java`), damage on the action tick,
   delayed knockback for hit-stop.
4. Build the client side: key handler with buffer, predicted animation and sound,
   broadcast handler for other players, camera nudge (`examples/CameraNudge.java`).
5. Tune per art style (`references/style-tuning.md`, styles from
   `minecraft-art-styles`), visuals from `minecraft-ability-vfx`.
6. Test with two clients on a dedicated server (`runServer` + two `runClient`),
   and once with simulated lag if you can. Then run `minecraft-ai-tells-audit`.

## Timing table for common abilities (20 ticks = 1 s)

| Ability | Wind-up | Action | Recovery | Cooldown | Hit-stop | Camera | Knockback |
|---|---|---|---|---|---|---|---|
| Slash (melee skill) | 3-4 | 2 (hit on 1st) | 5-6 | 10-20 | 1-2 on hit | none, or 0.5° roll on crit | 0.4-0.6, Y ≤ 0.3 |
| Dash | 1-2 | 3-5 at 0.8-1.2 b/t | 4-6, reduced control | 30-60 | none | FOV +5-8% during action | none (or 0.3 on contact) |
| Ground slam | 6-10 (leap/raise) | 1 impact | 10-14 | 100-200 | 2-3 | 1.5° pitch dip, 4 ticks, falloff 8 b | 0.6-0.9 radial, Y 0.3-0.45, less with distance |
| Beam | 8-15 charge | sustain ≤ 40-60, pulse every 10 | 6-10 | 100-200 | 1 on first hit only | 0.5° recoil at start only | 0-0.1 per pulse |
| Summon | 15-30 (circle) | 1-2 appear | 10-20 | 200-600 | none | none | small push 0.3 around spawn point |
| Charged shot | hold 5-20 (3 stages) | 1 release | 4-6 | 20-60 | 1 on hit | 0.5-1° kick up | 0.3-0.8 by stage |
| Parry / block | 0-1 | window 4-6 | 8-10 on whiff | 20-40 | 2 on success | none | attacker 0.5 |

Recovery is the commitment that makes the ability readable; cut it only for
movement or defensive skills. Exact tick-by-tick versions: `examples/ability-timelines.md`.

## Checklist before calling it done
- [ ] Wind-up ≥ 1 tick and visible (pose, sound, or a sprite) for every attack.
- [ ] Damage runs on the server on the action tick; the server checks cooldown.
- [ ] Another player sees the caster's animation and hears the sound.
- [ ] Caster hears their own sound once (server sound excludes the caster).
- [ ] Knockback through `knockback()`, mostly horizontal, reaches players.
- [ ] Hit-stop only on heavy hits, ≤ 3 ticks seen live, nothing global.
- [ ] Camera nudge only for big events, ≤ 1.5° (more only in `minecraft-impact-frame` and `minecraft-ability-kits`), stepped, scaled by the vanilla slider, 0 = off.
- [ ] Cooldown readable without chat; a "ready" cue exists; held item does not bob.
- [ ] Press during recovery is buffered, not lost; charge releases on key up.
- [ ] Default keys don't collide with vanilla; `IN_GAME` context; own category.
- [ ] Dash stops at walls, no suffocation, no fall damage after it, no kick.
- [ ] Works on a dedicated server with two clients; no client classes on the server.

## Files
- `references/timing-and-impact.md`: three phases, hit-stop, knockback numbers,
  camera, feedback layering.
- `references/animation.md`: PlayerAnimator, GeckoLib items, vanilla arm poses,
  `UseAnim`, swing, first person, re-equip bob.
- `references/input-and-feedback.md`: keybinds, buffering, charge, cooldown and
  ready feedback.
- `references/movement-abilities.md`: dash, blink, leap, collisions, fall damage,
  server movement checks.
- `references/networking-and-sync.md`: prediction model and code sketches for
  Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1 (packets, client/server ticks).
- `references/style-tuning.md`: how timing, impact and sound change per art style.
- `examples/ability-timelines.md`: tick-by-tick timelines for 5 abilities.
- `examples/before-after.md`: AI versions vs hand-made versions.
- `examples/AbilityTimeline.java`, `examples/CameraNudge.java`,
  `examples/DashAbility.java`: loader-neutral
  code (Mojang mappings).

## See also

- `minecraft-effect-editor`: move the numbers of an effect with sliders while the game runs.
- `minecraft-slash-vfx`: a weapon slash whose damage lands on the tick the edge arrives.
- `minecraft-impact-frame`: the heaviest hit of a fight as a finished kit.
- `minecraft-shader-vfx` and `minecraft-client-vfx`: slashes, impacts and afterimages for the same ticks.
- `minecraft-terms-combat-feel` and `minecraft-terms-animation`: exact words for hits, timing, camera and motion.
