# Playback, variation and timing

How a sound is triggered, repeated and lined up with the action.

Contents: variation set, round robin, weighted variation, pitch randomization,
pitch step, loop, loop seam and crossfade, start-loop-stop, parameter-driven sound,
sound accent, telegraph sound, layer sync, retrigger interval, instance cap, comb
filtering, predicted sound, entity-bound sound.

### Variation set
Turkish: varyasyon, ses çeşitlemesi · `general`
- **Meaning**: several different takes of the same sound, one chosen on each play.
- **What it changes**: removes the machine gun effect, the fake feel of one identical
  sample fired again and again.
- **Prompt line**: "6 takes for the step, 4 for the cast, 1 for the ultimate. Real
  separate takes, not one file at 6 pitches."
- **In Minecraft**: list the files in the event's `sounds` array. Vanilla uses 6 for
  copper and basalt steps, 6 for campfire crackle, 7 for the ghast's cry and 23 for cave ambience.
- **Overuse**: signals should stay the same. A coin, an alert or a "ready" tick works
  because it is recognized. One odd take among good ones also stands out: drop it.

### Round robin
Turkish: sıralı örnekleme, round robin · `general`
- **Meaning**: stepping through the takes, in order or shuffled, so none repeats back to back.
- **What it changes**: helps the fastest sounds, where even a random double is audible.
- **Prompt line**: "Shuffle the 5 swing sounds so the same one never plays twice in a row."
- **In Minecraft**: the engine does **not** do this. It picks at random every time, so
  doubles happen (1 in 6 with 6 equal takes). To forbid them, register one `SoundEvent`
  per take and shuffle in your code.
- **Overuse**: rarely worth the extra events. Add takes and pitch randomization first.

### Weighted variation
Turkish: ağırlıklı varyasyon · `minecraft`
- **Meaning**: some takes are common, others are rare.
- **What it changes**: a rare creak or voice surprises the player after an hour of
  play. Equal odds make every take ordinary.
- **Prompt line**: "Eight normal creaks at weight 6, two odd ones at weight 1."
- **In Minecraft**: `"weight"` on the entry, whole number, default 1. Vanilla's Nether
  additions mix weights and volumes: 29 entries for basalt deltas, 17 for crimson forest.
- **Overuse**: do not hide needed information in a rare variant.

### Pitch randomization
Turkish: rastgele perde · `general`
- **Meaning**: a small random pitch change on every play.
- **What it changes**: the cheapest fix for repetition once there are real takes.
- **Prompt line**: "Pitch 0.92 to 1.08 for metal, 0.8 to 1.2 for creatures."
- **In Minecraft**: the last float of `playSound`. Many vanilla mobs use 0.8 to 1.2,
  about 3 to 4 semitones each way. 0.95 to 1.05 is under 1 semitone each way.
- **Overuse**: bells, chimes and earcons sound out of tune. Keep tuned sounds fixed or
  use pitch steps. Layers of one sound must share the same random value.

### Pitch step, pitch ladder
Turkish: perde basamağı, yükselen perde · `general`
- **Meaning**: each success in a row plays one note higher in a scale.
- **What it changes**: the player hears progress without a counter. Peggle does this:
  peg hits climb a scale that fits the music.
- **Prompt line**: "Combo hits 1 to 5 climb a major pentatonic (0, 2, 4, 7, 9
  semitones). Reset after 40 ticks without a hit."
- **In Minecraft**: `pitch = (float) Math.pow(2.0, semitones / 12.0)`, the same formula
  note blocks use. The cap of 2.0 is 12 semitones above the file.
- **Overuse**: endless climbing gets shrill. Stop at five to eight steps. For chains
  and counters only, not normal attacks.

### Loop
Turkish: döngü, loop · `general`
- **Meaning**: a sound that repeats without a gap until it is told to stop.
- **What it changes**: one voice for a running machine or held beam, not twenty restarts a second.
- **Prompt line**: "One 8 s loop while channelling, started once, stopped by the ability."
- **In Minecraft**: `AbstractTickableSoundInstance` with `looping = true`, client side
  only. Server `playSound` cannot loop. If volume starts at 0, override
  `canStartSilent()` to return true or it never starts.
- **Overuse**: a loop per block in a big base. Cap how many run and prefer random
  one-shots for idle blocks.

### Loop seam and crossfade
Turkish: döngü ek yeri, çapraz geçiş · `general`
- **Meaning**: the seam is where the end meets the start. A crossfade overlaps the two
  so the join is not heard.
- **What it changes**: removes the click or jump that exposes a loop in seconds.
- **Prompt line**: "Cut at zero crossings, crossfade the last 500 ms into the start, no
  single event you could count."
- **In Minecraft**: works for `.ogg` loops as usual. Test in game, not only in the editor.
- **Overuse**: a crossfade cannot hide a loud, distinct event. Move it to a separate one-shot.

### Start, loop, stop
Turkish: başlangıç, döngü, bitiş · `general`
- **Meaning**: three files for one machine: spin-up, running, spin-down.
- **What it changes**: the machine has weight. A loop that appears and vanishes sounds like a switch.
- **Prompt line**: "Start 600 ms, loop 6 s, stop 800 ms. Fade the loop in over 10 ticks
  under the start sound."
- **In Minecraft**: start and stop as one-shots, the loop as a ticking instance that
  fades before it calls `stop()`. The Fabric docs build exactly this with starting,
  running and ending states.
- **Overuse**: not needed for quick on and off blocks such as levers.

### Parameter-driven sound
Turkish: parametreye bağlı ses · `general`
- **Meaning**: pitch or volume follows a game value such as speed, heat or charge.
- **What it changes**: the player hears the state. The warden is the vanilla model: its
  heartbeat goes from 30 to 120 beats a minute as anger rises.
- **Prompt line**: "Loop pitch 0.8 to 1.3 with charge 0 to 100 percent, smoothed over 5 ticks."
- **In Minecraft**: change `this.pitch` and `this.volume` in `tick()`. The client must
  know the value, so sync it.
- **Overuse**: pitch jumping each tick wobbles. Smooth it, and tie one sound to one value.

### Sound accent
Turkish: ses vurgusu · `general`
- **Meaning**: a short sound tied to one frame of an animation, on top of a quiet loop.
- **What it changes**: moving parts sound attached to what you see. Factorio's foundry
  runs one main sound plus twelve accents.
- **Prompt line**: "Quiet hum loop. Clank at the piston's lowest frame, hiss 4 ticks later."
- **In Minecraft**: GeckoLib 4 sound keyframes: `AutoPlayingSoundKeyframeHandler` plays
  `namespace:id|volume|pitch` from the animation file. Otherwise a client check on the tick.
- **Overuse**: accents on every frame turn into a rattle. Two or three per cycle.

### Telegraph sound
Turkish: uyarı sesi, saldırı habercisi · `general`
- **Meaning**: a sound that comes before danger and can be told apart from every other one.
- **What it changes**: attacks feel fair. AI mobs sound only on impact.
- **Prompt line**: "20 ticks before the slam: a rising stone groan heard to 32 blocks.
  A different sound for each attack."
- **In Minecraft**: `entity.ghast.warn` sounds before the fireball. The warden's sonic
  boom charges for 1.7 s with its own sound.
- **Overuse**: warning before weak attacks trains players to ignore warnings. Timing of
  the attack itself: `minecraft-terms-combat-feel`.

### Layer sync
Turkish: katman eşzamanı · `general`
- **Meaning**: the layers, the particles and the hit line up on purpose.
- **What it changes**: a hit reads as one event. A few ticks of drift reads as two.
- **Prompt line**: "Transient on the damage tick. Debris 2 ticks later. Tail last."
- **In Minecraft**: one tick is 50 ms, so finer offsets belong inside the audio file.
- **Overuse**: everything on the same tick can also hide the details. Offset on purpose.

### Retrigger interval
Turkish: yeniden tetikleme aralığı · `general`
- **Meaning**: the shortest time before the same sound may play again.
- **What it changes**: fast attacks and area damage stay readable.
- **Prompt line**: "Impact at most once every 3 ticks per player. Extra hits are silent."
- **In Minecraft**: keep the last play tick yourself, the engine has no such field.
- **Overuse**: too long, and real hits seem to miss.

### Instance cap, sound aggregation
Turkish: örnek sınırı, seslerin birleştirilmesi · `general`
- **Meaning**: a limit on copies of one sound. Extra copies are skipped or made quieter.
- **What it changes**: twenty machines hum like a room, not like twenty machines.
- **Prompt line**: "Play the hum for the 4 nearest machines only. Stop the rest."
- **In Minecraft**: a client manager that sorts active sources by distance. Vanilla only
  has the global limit, where any sound can be the one that is lost.
- **Overuse**: a cap of one makes sounds jump between machines as the player walks. Fade the swap.

### Comb filtering
Turkish: tarak filtre etkisi · `general`
- **Meaning**: the hollow, thin sound of two copies of one sound playing almost together.
- **What it changes**: explains why a sound played on both client and server is loud and
  odd. In perfect time, two copies add 6 dB.
- **Prompt line**: "Each hit plays once. For an area hit, one sound at the centre, not one per mob."
- **In Minecraft**: the classic cause is `playSound(null, ...)` on the server plus a local copy.
- **Overuse**: a bug word, not a goal.

### Predicted sound
Turkish: istemci tahminli ses · `minecraft`
- **Meaning**: the acting player's client plays at once, the server tells everybody else.
- **What it changes**: your own action has no network delay, and you do not hear it twice.
- **Prompt line**: "Play on both sides with the player as first argument, so the server
  skips them."
- **In Minecraft**: `level.playSound(player, pos, ...)`. The client plays it for that
  player, the server for the others. With `null`, only the server call plays, for everyone.
- **Overuse**: if the server may refuse the action, predicting gives a sound for nothing.

### Entity-bound sound
Turkish: varlığa bağlı ses · `minecraft`
- **Meaning**: a one-shot that moves with the entity while it plays.
- **What it changes**: a dash or a flying projectile no longer leaves its sound behind.
- **Prompt line**: "Bind the 1.2 s dash sound to the player, don't leave it at the start point."
- **In Minecraft**: `level.playSound(null, entity, sound, source, volume, pitch)`. The
  client uses `EntityBoundSoundInstance`.
- **Overuse**: impacts belong to the place. Leave them at a position.
