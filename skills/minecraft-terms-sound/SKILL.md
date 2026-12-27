---
name: minecraft-terms-sound
description: "Sound vocabulary for Minecraft mods: transient, tail, foley, variation, attenuation, SoundSource, ambient bed, stinger, mix. Use when a sound request is vague (epic, magical, better) or to write exact specs for effects, ambience and music."
---

# Sound terms that change the result

A vague sound request gets the average answer: one loud stereo whoosh, the same every
time, equally loud near and far. The right term forces a decision the model
would otherwise skip. This skill supplies the words. `minecraft-sound-design` supplies
the procedure (sounds.json, registration, ffmpeg, linting): use it to build what the
words describe.

## How to use it

1. **Find what is missing in the request.** A sound spec answers seven questions:

   | Question | Terms that answer it |
   |---|---|
   | What is it made of? | foley, material, timbre, sound palette |
   | What shape does it have? | transient, body, tail, envelope, one-shot or loop |
   | How does it stay fresh? | variation, round robin, pitch randomization, weight |
   | Where is it? | mono, attenuation, audible range, listener-relative |
   | How important is it? | mix hierarchy, loudness match, SoundSource, voice limit |
   | When does it play? | telegraph, sound accent, layer sync, retrigger interval |
   | Who can read it? | subtitle, auditory icon, earcon |

2. **Pick 3 to 6 terms, not 20.** Take the ones whose question the request leaves open.
   Stacking terms gives a stacked sound.
3. **Give each term a value**: ticks, milliseconds, blocks, counts, semitones. "Short
   tail" is a mood. "Tail under 300 ms" is a spec.
4. **Say what to leave out.** Models add reverb, bass and glitter by default.
5. **Read the entry before using the term** when its numbers or API matter. Each entry
   has the meaning, the visible change, a prompt line, the Minecraft side and when the
   term backfires.

If the user only says "make it better", rewrite the request with this template, show it
in one or two lines, then build:

```
<Moment>: <material> foley, <transient>, body <ms>, tail <ms>, dry.
<N> separate takes, pitch +/-<x>.
Mono, heard to <blocks>, SoundSource.<X>, as loud as vanilla <event>.
Plays at tick <t> of <animation>. Subtitle "<Thing> <verb>s".
No <the default you expect the model to add>.
```

## The 14 terms with the biggest effect

Ranked by how much they change what a model produces.

| # | Term (Turkish) | Say it like this | Instead of |
|---|---|---|---|
| 1 | Foley, material (foley, malzeme sesi) | "foley of wet clay and gravel" | "a magic sound" |
| 2 | Variation set (varyasyon) | "5 separate takes, not one file at 5 pitches" | one file on repeat |
| 3 | Transient (vuruş anı) | "wooden click in the first 10 ms, no leading silence" | a soft whoosh that feels late |
| 4 | Dry, short tail (kuru, kısa kuyruk) | "dry, tail under 300 ms, no baked-in reverb" | a 2 s cathedral tail |
| 5 | Mono and attenuation (mono, mesafeyle azalma) | "mono, fades to silence at 16 blocks" | stereo, equally loud near and far |
| 6 | Audible range (duyulma menzili) | "heard to 48 blocks: volume 3.0 in code, loudness set in the file" | "volume 3 because it is powerful" |
| 7 | Loudness match (ses düzeyi eşleme) | "within 2 dB of `entity.blaze.shoot` at 4 blocks" | mastered like a trailer |
| 8 | Mix hierarchy (miks önceliği) | "warning over hit over cast over ambience" | everything loud |
| 9 | Pitch randomization (rastgele perde) | "pitch 0.9 to 1.1 on every play" | identical pitch |
| 10 | Telegraph sound (uyarı sesi) | "a rising inhale 20 ticks before the slam" | sound only on impact |
| 11 | Ambient bed plus additions (ortam yatağı ve ekler) | "quiet loop, 8 short one-shots at 0.0111 per tick" | a 2 minute dark ambience track |
| 12 | Silence (sessizlik) | "music waits 12000 to 24000 ticks between tracks" | nonstop looping music |
| 13 | Sound palette (ses paleti) | "every sound from oak, rope, iron and paper" | a new library for each item |
| 14 | Subtitle (altyazı) | "subtitle: Bellows wheeze" | none, or "Magic sound" |

## Words that make sound worse

These pull the model toward stock trailer audio. Replace them unless the user really
wants that style.

| Word | What you get | Say |
|---|---|---|
| epic, cinematic | sub drop, braam, long reverb | a heavy material, a mid-range thump, a distant layer |
| magical, ethereal | shimmer, choir pad, sparkle | tapped glass, a page rustle, one bell partial |
| powerful | louder, clipped | sharper transient, more debris, silence just before |
| satisfying | a jingle on everything | short transient, fast decay, pitch step per combo |
| whoosh, riser | the same library swish | cloth snap, air burst, rope creak |
| immersive | constant noise | bed plus additions plus pauses |
| dark, scary | horror drone, whispers | low creak, breath, a sound that stops |
| 8-bit, retro | chiptune beeps | light bitcrush on a real recording, short decay |

## Facts models get wrong

Sources are in `references/sources.md`.

- `volume` above 1.0 never plays louder. It widens the range: 16 blocks times volume.
  Vanilla uses this for ghasts (volume 5 to 10).
- A larger `attenuation_distance` alone does not reach farther for a sound the server
  plays. The server only sends it to players within 16 blocks times volume.
- Before 1.21.9, volume above 1.0 also weakens the player's volume slider. Use it only
  for sounds that must carry.
- Stereo files ignore distance completely.
- Pitch also changes length. Final pitch is limited to 0.5 to 2.0.
- About 247 static and 8 streamed sounds can play at once.
- Vanilla has no reverb, occlusion or ducking. Mods such as Sound Physics Remastered add
  reverb, so a baked-in tail doubles.
- A sound does not trigger sculk sensors. A game event does.

## References

| File | Terms |
|---|---|
| [references/anatomy-and-layers.md](references/anatomy-and-layers.md) | transient, body, tail, envelope, layering, foley, sweetener, debris, timbre, formant, palette, filters, bitcrush |
| [references/playback-and-variation.md](references/playback-and-variation.md) | variation, round robin, weight, pitch steps, loops, crossfade, accents, telegraph, layer sync, instance limits |
| [references/space-and-mix.md](references/space-and-mix.md) | mono, attenuation, range, distant layer, reverb, occlusion, SoundSource, loudness, headroom, masking, ducking, fatigue |
| [references/ambience-and-music.md](references/ambience-and-music.md) | bed, mood, additions, emitters, diegetic, silence, leitmotif, stinger, layered music, music disc |
| [references/minecraft-sound-words.md](references/minecraft-sound-words.md) | SoundEvent, SoundType, subtitle, mob voice set, equip sound, UI sound, vibration |
| [references/prompts.md](references/prompts.md) | vague request to precise request, with the reason for each term |
| [references/sources.md](references/sources.md) | where each fact comes from and what is not confirmed |

Each term is marked `general` (audio and game audio) or `minecraft`.

## Neighbouring skills

- Building, registering and checking the files: `minecraft-sound-design`.
- When a hit, shake or freeze lands: `minecraft-terms-combat-feel`.
- Particles that go with the sound: `minecraft-terms-vfx`.
- Mob behaviour behind a cry or a warning: `minecraft-terms-mobs-bosses`.
- The biome around the ambience: `minecraft-terms-worldgen-building`.
- Overall style rules: `minecraft-anti-ai-style`.

## Before you call it done

- Every chosen term shows up as something you can hear or check, not only in the prompt.
- Ten plays in a row do not sound like a machine.
- The sound works next to a vanilla one at the same distance.
- With the sound muted, the subtitle still tells the player what happened.
- You told the user which files are placeholders. You cannot hear the result, so ask
  them to listen in game.
