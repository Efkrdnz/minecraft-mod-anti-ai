---
name: minecraft-self-test
description: "Test a Minecraft mod by playing it: builds it, starts the real game, tries every item, block, mob and key, films, reads the log, fixes what is wrong, repeats. Use for \"test my mod\"."
---

# Self-test

"Test my mod" means: play it, find what is broken, fix it, play it again, until a whole round is clean. Then show the film. Compiling is not testing: most mistakes in a mod only show in the running game.

`scripts/selftest.py` does the playing (Python 3.8 or newer; on Windows `py` where `python` is unknown). You do what it cannot: write the scenes, look at the pictures, fix the code. Forge 1.20.1 and NeoForge 1.21.1, MCreator workspaces included. No other mod, no package, nothing is added to the mod itself. `SKILL` below is this skill's folder, `MOD` the folder with `build.gradle`.

## First: where can the game run?

- **On this machine** (the user's own computer, with internet access and a JDK): go on with the loop. Tell the user once that a game window will open, plays by itself, and should be left alone, clicks included.
- **Not here** (a cloud machine, or `run` says that a download server cannot be reached): `references/github-actions.md`. Needs the user's yes, because it pushes to their repository and uses their Actions minutes.

## The loop

**1. Files.** `python SKILL/scripts/selftest.py files MOD` takes seconds. Fix what it finds before the first start.

**2. Scenes.** Read the mod's code and write down what each feature promises. The tour tries everything once: right click, sneaking into empty air, a hit, placing, breaking, summoning, each key. It does not know that a skill needs mana, that the third hit is special, or that a ritual needs four blocks. For that write `MOD/selftest/scenes.txt`, one short scene for each main feature, with `film` and `expect`. The language: `references/scenes.md`. No scene for what the tour covers anyway.

**3. Play.** `python SKILL/scripts/selftest.py run MOD`. The first start downloads the game and can take 10 minutes or more; run it so that it is not cut off. It ends by itself.

**4. Read** `MOD/build/selftest/round-NN/report.md`, all of it.

**5. Look at every picture it lists**, one after the other, with the eight questions at the end of `references/findings.md`. This step is yours: a mob that floats, a bar across the crosshair, an effect that starts at the feet are errors no log will ever name. Write down what you see, not what the code should do:

`python SKILL/scripts/selftest.py look MOD item_fire_staff ok "flame leaves the tip, husk burns"`
`python SKILL/scripts/selftest.py look MOD entity_imp bad "stands half a block above the ground"`

Many at once: a file with one such line each, `look MOD marks.txt`. The same command settles a hint of the report by its id. In a round that is not the last, marking the bad ones is enough. If a tile is too small to tell: `frames MOD scene:dash 4 5 6` gives these ticks in full size. The tour never shows the HUD of a survival player: write one scene with `survival` and `picture hud` if the mod draws one.

**6. Fix** the cause in the mod, not the sign of it: no `try` around a crash, no `expect` made weaker, no test deleted. A bug you only read in the code gets a scene that shows it first; then you know that it is one, and later that it is gone. What a finding usually means: `references/findings.md`. Something that may be meant that way, or that needs a decision about the design, is a question for the user, not a fix.

**7. Again.** After a fix, first only what was touched, which is much faster: `run MOD --only "item:mymod:fire_staff|scene:fire"`. When nothing is left, one whole `run MOD` without `--only`. Fixes break other things: a key that moved to a free letter still has to do its work.

**Done** is when a whole round says **Clean**: 0 errors, 0 hints open, every picture looked at. If an error stays after three honest tries, stop and tell the user what you know about it.

**8. Show it.** `python SKILL/scripts/selftest.py film MOD` puts the scenes together, MP4 where ffmpeg is installed, else AVI. Look at a few frames of it first. Then tell the user, short: what was broken and is fixed, what is still open or needs their decision, what was not tested (the end of the report, in plain words), and where the film and the jar are (`MOD/build/libs`, a copy in the round's `jar/`).

## Rules

- Never say that something works because the code looks right. Say what was seen in the game, and what was not.
- Change only what a finding asks for. Other ideas go into the report to the user.
- The driver stays out of `src` and out of the jar. `run` checks the jar each time.
- The mod may be under version control with work that is not saved: look at `git status` before the first fix, and do not commit unasked.
- Minecraft's EULA for Forge's server check, a push to GitHub, and the Actions minutes are the user's decisions. Without them the rest still runs, and the report says what is missing.

## What it finds, and what not

| A machine alone | Your eyes, on the pictures | Nobody here |
|---|---|---|
| does not compile, does not load, crashes, hangs | floating, sunken, upside down, mirrored | two players, real delay |
| missing texture, model, name, sound, recipe, drop, renderer, screen | effect at the wrong place, too weak, stays behind | a shader pack, other mods beside it |
| data folders of the wrong version | HUD over other HUD, cut off texts | how it feels in the hand, how it sounds |
| broken shader, OpenGL errors | wrong or ugly picture that loads fine | balance, fun |
| a dedicated server that crashes on client code | | the graphics card, when it ran on GitHub |
| a click, key or scene that does nothing | | buttons and slots inside a screen, unless a scene clicks them |

## Useful words

`run`: `--only REGEX`, `--no-tour` (scenes only), `--no-server`, `--minutes N`, `--eula` (after the user's yes). `--only` names: `item:ID`, `block:ID`, `entity:ID`, `effect:ID`, `key:NAME`, `scene:NAME`, `icons:`, `inventory`, `server`. `frames MOD UNIT TICK...` single frames. `report MOD` writes the report again.

## Files

- `scripts/selftest.py`: all commands. `scripts/files.py`, `logs.py`, `film.py`: its parts.
- `driver/`: the code that plays, added to the mod for one start only. `ci/selftest.yml`: the workflow for GitHub.
- `references/scenes.md`, `references/findings.md`, `references/github-actions.md`; `references/how-it-works.md` for unusual projects and when a round itself fails.

## See also

- `minecraft-ai-tells-audit`: does it look hand-made? Run it after the mod works. `minecraft-game-feel`, `minecraft-shader-vfx`, `minecraft-client-vfx`: when a picture shows that an effect is right but weak.
- With a kit of this set in the mod (`minecraft-impact-frame`, `minecraft-ability-kits`, `minecraft-boss-kit`): write one scene for each thing that starts it, a crit, the item or key, the boss.
