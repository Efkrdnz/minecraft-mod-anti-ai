# lint-fixture: a deliberately bad mod

Made-up mod (`badmod`) with the sound mistakes AI code usually makes: no
subtitle, a stereo trailer whoosh mastered to the ceiling, an Opus file named
`.ogg`, a 12 s loop without `stream`, volume 3.0, an uppercase event id, a
"variant" that is the same file twice, a missing file, a subtitle key missing
from the lang file, and a Java registration whose id doesn't match sounds.json.
The audio is generated noise and tones, made only for this test.

```bash
python ../../scripts/sound_lint.py . --deep --info
```
