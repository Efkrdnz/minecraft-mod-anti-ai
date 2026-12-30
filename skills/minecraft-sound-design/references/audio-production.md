# Making the files: format, loudness, envelope, layering

## Format

| Property | Value | Why |
|---|---|---|
| Container/codec | OGG Vorbis (`.ogg`) | the only format Minecraft loads. OGG **Opus** and MP3/WAV renamed to `.ogg` fail |
| Channels | **mono** for everything played at a position; stereo only for `MUSIC` | OpenAL only pans and fades mono sources. A stereo file plays at full volume at any distance |
| Sample rate | 44.1 or 48 kHz, same across the mod | |
| Quality | Vorbis q3-q5 | small jar, no audible loss at game volume |
| Length | UI/ticks < 0.4 s, hits/casts < 1.5 s, big impacts < 3 s, loops 5-30 s (stream), music any (stream) | |

## Loudness: sit with vanilla

AI-made files are usually mastered "for a trailer": limited to 0 dBFS, loud
throughout. In game they are 2-3 times louder than vanilla next to them.

1. Pick a vanilla reference with the same role (a ghast or blaze shot for a
   projectile, `block.stone.break` for a block, `ui.button.click` for UI). Listen
   to it from your own game install (`.minecraft/assets`) for comparison only,
   never copy it into the mod.
2. Measure both with ffmpeg and bring yours within ~2 dB of the reference:
   ```bash
   ffmpeg -hide_banner -i my_sound.ogg -af ebur128=peak=true -f null - 2>&1 | tail -12
   ```
   Compare "Integrated loudness" for longer sounds and the max "M" (momentary)
   value for short ones. Keep true peak below about -1 dBFS.
3. Final check in game: stand 4 blocks away from both sounds, game volume 100%.
   Yours should not jump out.

## Envelope

- **Attack**: the sound starts within the first ~10 ms. Leading silence makes the
  ability feel laggy. Trim it.
- **Body**: short. Most game sounds are decay after the hit.
- **Tail**: fade to silence, no click at the end (short fade-out, 10-50 ms).
- **No baked-in big reverb.** Vanilla sounds are dry. Players who use reverb mods
  (e.g. Sound Physics Remastered) get double reverb, and a long tail smears fast
  combat. A little room is fine; a cathedral is not.

## Frequency

- Vanilla sounds live in the mids: they are clear on laptop speakers and cheap
  headphones. Sub-bass "booms" vanish on most players' speakers and turn to mud
  on good ones.
- High-pass around 40-60 Hz on almost everything. Big impacts can keep some low
  end, but get weight from a *mid* thump (stone, wood, gravel), not from a sub drop.
- Gentle low-pass for anything that should feel old, soft or distant (rustic,
  nature). Keep harsh 3-6 kHz peaks out of sounds the player hears often.

## Layering (2-3 layers, not 8)

| Layer | Job | Sources |
|---|---|---|
| Transient | makes it read instantly | knock, click, snap, tick, a pick of a string, lever click |
| Body | says what material it is | foley of the material: gravel, wood, cloth, paper, glass, water, metal, fire |
| Color | ties it to the mod's style | a chime, a short synth tone, a filtered noise hiss, a vanilla event pitched |

Layers share one pitch randomization. If a layer can't be named ("whoosh
layer 3"), remove it.

### Silence just before a big hit

A gap of 2 or 3 ticks before the contact makes the same hit sound louder. Two ways:

1. **Leave room.** The wind-up sound ends early and has a short tail. Works everywhere and needs no code. Try this first.
2. **Turn the listener down.** `soundManager.updateSourceVolume(SoundSource.MASTER, own * 0.06F)`, and back to `own` at the contact.
   `own` is `options.getSoundSourceVolume(SoundSource.MASTER)`; the option itself is never written. Sounds that play go on and are
   there again afterwards. Never pass 0: that stops every sound for good.

For the second way, turn it back up on every way out: contact, a miss, pause, logout, another world. Only for the attacker, only when
something stands in the way, and only for the heaviest hit. Code: `ImpactSounds` in `minecraft-impact-frame`. Heard in a recording of the
running game, both loaders.

### Foley you can record with a phone

| Effect | Record |
|---|---|
| fire, embers | crumpling paper or cellophane, a lighter flick, a match strike |
| ice, frost | crunching ice cubes or frozen vegetables, breaking thin plastic, rubbing styrofoam |
| earth, stone | dropping gravel or rice on a tray, dragging a brick, cracking walnuts |
| wind, dash | quick hand or stick swipe close to the mic, a belt whipped in air, cloth snap |
| water, slime | wet sponge squeeze, hand in a bowl of water, peeling tape slowly |
| metal, mechanism | keys, a spoon on a pot, a door latch, a stapler, a ratchet wrench |
| magic, crystal | rubbing a wine glass rim, tapping glasses, wind chimes, a singing bowl |
| soul, dark | slow breath through teeth (pitched down), rubbing a balloon, dragging chains softly |

Record close, in a quiet room, several takes; each take becomes a variant.

### Simple synthesis

Fine for UI, tech and arcane sounds, and as a placeholder. Free tools: sfxr/jsfxr,
ChipTone, Audacity's generators, Vital or Surge XT. Keep it simple: one or two
oscillators, a fast envelope, a little noise. A plain square or triangle "blip"
with a pitch drop sits closer to Minecraft than a supersaw riser.

ffmpeg-only placeholder examples (mono, 48 kHz):
```bash
# soft UI tick: 30 ms triangle-ish tone with fast decay
ffmpeg -f lavfi -i "sine=frequency=1800:duration=0.03" -af "afade=t=out:st=0.005:d=0.025,volume=0.5" -ac 1 -ar 48000 -c:a libvorbis -q:a 4 tick.ogg
# noise puff (steam, dash): filtered white noise, 0.25 s
ffmpeg -f lavfi -i "anoisesrc=d=0.25:c=white:a=0.6" -af "highpass=f=800,lowpass=f=5000,afade=t=in:d=0.01,afade=t=out:st=0.05:d=0.2" -ac 1 -ar 48000 -c:a libvorbis -q:a 4 puff.ogg
```
Label generated placeholders as placeholders when you report to the user.

## Variants from one source

- separate takes (best);
- same take, different start point or a different transient layer;
- swap the color layer;
- fixed pitch offsets of a few percent per variant, *plus* the random pitch in code.

## ffmpeg recipes

```bash
# any file -> mono 48 kHz OGG Vorbis q4, with a 20 ms fade out
#   (reverse, fade in, reverse again = fade out of the last 20 ms, no duration math)
ffmpeg -i in.wav -ac 1 -ar 48000 -af "areverse,afade=t=in:d=0.02,areverse" -c:a libvorbis -q:a 4 out.ogg

# simple version without the fade
ffmpeg -i in.wav -ac 1 -ar 48000 -c:a libvorbis -q:a 4 out.ogg

# trim leading silence (below -50 dB)
ffmpeg -i in.wav -af "silenceremove=start_periods=1:start_threshold=-50dB" -ac 1 out_trimmed.wav

# high-pass 50 Hz + normalize to a target loudness (two-pass is better, one-pass is fine for SFX)
ffmpeg -i in.wav -af "highpass=f=50,loudnorm=I=-16:TP=-1.5:LRA=7" -ac 1 -ar 48000 -c:a libvorbis -q:a 4 out.ogg

# check channels, sample rate, codec, duration
ffprobe -v error -show_entries stream=codec_name,channels,sample_rate:format=duration -of default=nw=1 out.ogg
```
The `loudnorm` target above is a starting point only; the vanilla reference
comparison decides.

Audacity: Tracks > Mix > Mix Stereo Down to Mono; Effect > Fade Out; export as
OGG Vorbis, quality 4-5.

## Loops

- Loop length 5-30 s, `"stream": true`.
- Cut at zero crossings or crossfade the end into the start before export.
- No rhythmic event right at the seam; test the seam in game, streamed loops
  can have a tiny gap.
- Low, even texture (hum, crackle, wind). Put distinct events (a pop, a creak)
  in separate random one-shots instead of baking them into the loop, or the
  player learns the loop in a minute.
