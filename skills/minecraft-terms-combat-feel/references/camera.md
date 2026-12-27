# Camera feel terms

The camera belongs to the player. Everything here is small, short, and can be turned
off. Hard limits and code: `minecraft-game-feel` (max 1.5°, max 6 ticks, FOV max 10%).

## Contents
Screen shake · Trauma · Smooth noise · Camera kick · Damage tilt · FOV kick ·
Distance falloff · Camera comfort · Lock-on

### Screen shake
`general` · TR: ekran sarsıntısı
- **Meaning:** The view moves briefly to signal a big event.
- **Changes:** On its own the word makes output worse: agents add random yaw and pitch
  to every hit. Use it with a trigger, a size, a length and an audience.
- **Prompt:** `Screen shake only for the slam landing: 1.5° at the center, 5 ticks, 0 beyond 8 blocks, only pitch and roll, never yaw. No other ability shakes the screen.`
- **In Minecraft:** `ViewportEvent.ComputeCameraAngles` (Forge, NeoForge); a `Camera#setup`
  mixin on Fabric. Vanilla's 1.21.1 `Camera` has no roll; NeoForge adds one.
- **Overuse:** Shake that moves yaw changes where the player aims. A developer who
  analysed God of War (2018) notes its shake is strongly reduced; sound and animation carry the hits.

### Trauma
`general` · TR: sarsıntı birikimi
- **Meaning:** A value from 0 to 1 that events add to and time drains. Shake strength is
  trauma squared (or cubed). From Squirrel Eiserloh's GDC camera talk.
- **Changes:** Several events blend into one shake with a cap. Small ones stay almost
  invisible. Replaces each event starting its own overlapping shake.
- **Prompt:** `Use a trauma model: light 0, heavy 0.6, slam 1.0, clamp at 1. Shake = trauma² × 1.5°. Drain 0.2 per tick so everything is over in 5 ticks.`
- **In Minecraft:** One client-side float, updated in the client tick, read with partial
  ticks in the camera hook.
- **Overuse:** For a mod with one shaking ability a fixed kick is simpler and looks better.

### Smooth noise (Perlin shake)
`general` · TR: yumuşak gürültü ile sarsıntı
- **Meaning:** Shake offsets come from continuous noise, not a new random number each frame.
- **Changes:** The view sways instead of teleporting. It also looks the same at 60 and 240 fps.
- **Prompt:** `Sample smooth noise by game time (tick + partial tick), a different offset per axis. No Math.random() in the render event.`
- **In Minecraft:** `SimplexNoise` or `ImprovedNoise` from
  `net.minecraft.world.level.levelgen.synth`, or random targets per tick with
  interpolation between them.
- **Overuse:** For events under 4 ticks nobody can tell. Use a directional kick.

### Camera kick (directional nudge)
`general` · TR: kamera tepmesi
- **Meaning:** One push of the view in the direction of the force, then back.
- **Changes:** Says which way the force went. Usually better than shake for a single hit.
- **Prompt:** `Overhead slam: pitch dips 1.5° down on the active tick, back to 0 in 4 ticks in steps 1.0, 0.66, 0.33, 0. Right slash: 0.5° roll to the left instead.`
- **In Minecraft:** `CameraNudge.java` in `minecraft-game-feel` does exactly this.
- **Overuse:** On weapons that hit more than twice a second.

### Damage tilt
`minecraft` · TR: Hasar Sarsıntısı
- **Meaning:** Vanilla's own camera roll when you are hurt. Since 1.19.4 it leans by the
  direction of the damage and has its own accessibility slider.
- **Changes:** Naming it stops the agent from adding a second shake on top of it.
- **Prompt:** `Being hurt uses only the vanilla damage tilt. Our damage source must pass the attacker so the tilt has a direction.`
- **In Minecraft:** `GameRenderer#bobHurt`, slider `options.damageTiltStrength()` (Yarn
  `getDamageTiltStrength()`). NeoForge 1.21.1: put a damage type in the `neoforge:no_flinch`
  tag to skip the tilt, useful for poison-like ticks.
- **Overuse:** Damage over time that tilts every 10 ticks makes people sick.

### FOV kick (FOV punch)
`general` · TR: görüş açısı darbesi
- **Meaning:** The field of view widens or narrows for a moment.
- **Changes:** Reads as speed (wider) or focus (narrower) without moving the aim.
- **Prompt:** `Dash: FOV +7% on the first action tick, back to normal over 3 ticks. Full charge: -3% held until release. Scale both by the FOV Effects slider.`
- **In Minecraft:** `ComputeFovModifierEvent#setNewFovModifier` (Forge, NeoForge). Start from
  `getNewFovModifier()`, which already has vanilla's slider applied, and scale only your
  own part by `options.fovEffectScale()`. Fabric: mixin on the player's FOV multiplier.
- **Overuse:** Above 10%, or on every attack. It must not fight the bow or spyglass zoom.

### Distance falloff
`general` · TR: uzaklığa göre azalma
- **Meaning:** Camera effects fade with distance from the event.
- **Changes:** People across the arena are not shaken by someone else's skill.
- **Prompt:** `Camera strength × (1 - distance / 8), 0 beyond 8 blocks. The caster gets full strength, bystanders at most half.`
- **In Minecraft:** Send position and strength; each client works out its own distance.
- **Overuse:** Large radii on servers with many players shake the screen all the time.

### Camera comfort (motion settings)
`general` · TR: kamera konforu, hareket ayarları
- **Meaning:** Motion effects follow the player's accessibility settings.
- **Changes:** Nobody has to uninstall the mod over nausea. Agents nearly always forget it.
- **Prompt:** `Every camera and FOV effect multiplies by the matching vanilla slider and by a config value from 0 to 1. At 0 nothing moves and the ability is still readable from pose and sound.`
- **In Minecraft:** `options.screenEffectScale()` (Distortion Effects),
  `options.fovEffectScale()` (FOV Effects), `options.damageTiltStrength()` (Damage Tilt),
  `options.bobView()` (View Bobbing). `minecraft-game-feel` scales nudges by the first.
- **Overuse:** None. Do not add a second options screen for it; one config value is enough.

### Lock-on (hard lock, soft lock)
`general` · TR: hedefe kilitlenme
- **Meaning:** Hard lock turns camera and character to a chosen target. Soft lock only
  bends the attack toward a nearby target.
- **Changes:** The two are often mixed up. Hard lock takes the camera, which first-person
  Minecraft players dislike.
- **Prompt:** `Soft lock only: if a living target is within 15° of the crosshair and inside reach, the lunge steps toward it. Never rotate the player's camera.`
- **In Minecraft:** The client picks a candidate, the server checks range and line of sight.
- **Overuse:** Soft lock in PvP reads as an aim cheat. Make it mobs only or a server option.
