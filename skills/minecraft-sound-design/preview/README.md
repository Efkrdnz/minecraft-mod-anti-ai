# Before / after preview: minecraft-sound-design

> **TR:** Aynı ateş büyüsü sesi, skill olmadan (yapay zekânın her zaman yaptığı
> stereo fragman "whoosh"u) ve skill ile (kısa, mono, 4 varyantlı çıtırtı).
> `listen/` klasöründeki dosyaları dinle, `compare.png` dalga şekillerini gösterir.
> Sesler sentezlendi; gerçek kayıt değil, oyun içinden alınmadı.

![before / after](compare.png)

**Honest note:** every sound here is synthesized with numpy (noise and tones) by
`make_preview.py`. Nothing is recorded, and nothing was captured in game: this
environment can't run Minecraft. The distance demo applies Minecraft's rule by
hand (mono sources fade linearly to silence at 16 blocks, stereo sources don't
fade). A real "after" would use recorded foley (crumpled cellophane, a lighter
flick); the synthesized one shows the shape, length, loudness and variation.

## Listen (`listen/`)

| File | What you hear |
|---|---|
| `1_before_one_cast.ogg` | AI version: 150 ms of nothing, then riser, braam, sub drop and a 2 s hall tail, at full volume |
| `1_after_one_cast.ogg` | Skill version: click, crackle, short flame puff, 0.55 s, starts at once |
| `2_before_four_casts.ogg` | Casting 4 times in 4 s: the same 3.2 s file overlaps into one wall of noise |
| `2_after_four_casts.ogg` | 4 casts: 4 different variants with random pitch, each one separate |
| `3_before_distance_2_6_10_14_blocks.ogg` | Cast at 2, 6, 10, 14 blocks: stereo file, same volume every time |
| `3_after_distance_2_6_10_14_blocks.ogg` | Same distances: mono file gets quieter, almost gone at 14 blocks |

## As mod files

`before_mod/` and `after_mod/` are the same spell as they would sit in a mod's
`assets/` folder. `scripts/sound_lint.py` on each:

```
$ python ../scripts/sound_lint.py before_mod --deep
ERROR   [subtitle] aimod:fireball: no subtitle - players with subtitles on get nothing
ERROR   [stereo] .../fireball.ogg: 2 channels for a positional sound - stereo files don't fade or pan with distance
WARNING [variants] aimod:fireball: only one variant - add 3+ for sounds heard often, and randomize pitch in code
WARNING [deep] .../fireball.ogg: peak 2.1 dBFS - mastered to the ceiling
WARNING [deep] .../fireball.ogg: RMS -8.9 dBFS over 3.2 s - loud for its whole length (trailer-style limiting)
WARNING [deep] .../fireball.ogg: 150 ms of silence at the start - trim it, the sound will feel late
1 sounds.json, 1 events: 2 error(s), 4 warning(s)

$ python ../scripts/sound_lint.py after_mod --deep
1 sounds.json, 1 events: 0 error(s), 0 warning(s)
```

| | Before (AI default) | After (skill) |
|---|---|---|
| Files | 1 | 4 variants |
| Channels | stereo | mono |
| Length | 3.2 s | 0.55 s |
| Start | 150 ms late | first millisecond |
| Peak | at the ceiling (clips after encoding) | about -4 dBFS |
| Low end | sub drop at 35-60 Hz | cut below 70 Hz |
| Reverb | 2 s hall baked in | dry |
| Subtitle | none | "Ember Bolt crackles" |
| Distance | full volume at any distance | fades out by 16 blocks |

## Rebuild

```bash
python make_preview.py     # needs numpy, Pillow, ffmpeg
```
