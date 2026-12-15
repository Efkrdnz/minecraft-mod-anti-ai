# Licensing: what you may ship

A mod jar is distribution. Every `.ogg` in it needs a source you can name and a
license that allows redistribution inside a mod. This is not legal advice; when a
license is unclear, don't ship the file.

## Fine to ship

| Source | Notes |
|---|---|
| Your own recordings | best option; foley with a phone works (see `audio-production.md`) |
| Your own synthesis | sfxr/jsfxr, ChipTone, Audacity generators, Vital, Surge XT, ffmpeg: you own the output |
| CC0 / public domain | Kenney audio packs, CC0 files on Freesound and OpenGameArt; credit anyway, it costs nothing |
| CC-BY | allowed with credit: author, title, link, license, changes made |
| Royalty-free game audio bundles whose license explicitly allows use in games/mods | read the actual license text; some forbid redistributing the raw files, which a jar does |
| Vanilla sounds by **event id** | `"type": "event"` in `sounds.json`, or `SoundEvents.*` in code; the file stays in the player's own game |

## Risky or not allowed

| Source | Why |
|---|---|
| Re-saved, pitched or edited vanilla `.ogg` files | Mojang's assets; mods may not redistribute them. Reference the event instead |
| Anime, film, TV, other games (ripped or "fan" uploads) | copyrighted; voice lines and signature sounds are recognizable and get mods taken down |
| YouTube "free sound effects" / "no copyright" uploads | the uploader usually doesn't own them |
| CC-BY-NC | non-commercial only; treat as unsafe if the mod earns anything (ads, rewards programs, Patreon) |
| CC-BY-SA / CC-BY-ND | SA can pull license terms onto the derived file; ND forbids editing (and you will edit) |
| AI-generated audio | depends on the tool's terms; check that they allow redistribution, record the tool in CREDITS; also often sounds like stock trailer audio, which this skill avoids anyway |
| Music covers / remixes | need the composer's rights too |

## CREDITS file

Keep `CREDITS.md` (or a section in the README) and ship it in the jar or on the
mod page:

```
assets/mymod/sounds/ability/frost_lance1-3.ogg
  recorded by <author>, own work
assets/mymod/sounds/ambient/ash_fields/additions1-8.ogg
  based on "Crackling embers" by <author> (freesound.org/s/<id>), CC-BY 4.0,
  cut, pitched and layered
assets/mymod/sounds/ui/socket.ogg
  made with jsfxr, own work
```
The AI writes this list as it adds files, and marks anything with an unknown
source as **blocking** for release.
