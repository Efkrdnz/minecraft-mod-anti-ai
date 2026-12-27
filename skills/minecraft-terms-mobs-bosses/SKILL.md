---
name: minecraft-terms-mobs-bosses
description: "Mob and boss vocabulary for Minecraft mods: telegraph, punish window, phases, adds, leash, attack tokens, goals or brain, spawn rules, silhouette. Use to prompt, plan or review a mob's design, AI, attacks or boss fight with exact tick and block values."
---

# Mob and boss terms

A model told "make a cool boss" gives a big mob with 500 HP, damage on contact and a
chat message. The same model told "20 tick telegraph, tracking stops 6 ticks before the
hit, 40 tick punish window" gives a fight. This skill holds those words: what each one
means, what it changes, a line to paste, and the real class or field behind it.

It supplies words, not procedure. How to model, texture, animate and register the mob is
in `minecraft-entity-design`; the house style is in `minecraft-anti-ai-style`.

## How to use it

1. Take the request and find what is missing in the five slots below.
2. Pick 4 to 8 terms. More than that and the model follows none of them well.
3. Read the entry for each term you pick, copy its prompt line and change the numbers to fit this mob.
4. Write the tables the terms ask for (goal table, attack table) **before** any code, and check them against the request.
5. After coding, test each term in game: every term here has something you can see or count.

If the user writes in Turkish, use the Turkish wording from the entry in the conversation
and keep the English term in code comments and prompts.

## The five slots of a mob request

| Slot | Question | Terms that fill it |
|---|---|---|
| Idea | Why does this mob exist? | hook, ecological niche, skill check |
| Look | How do I recognise it and its mood? | silhouette read, shape language, readable state, visual family |
| Mind | What does it do when I am far, near, hidden, gone? | goal selector or brain, aggro range, line of sight, leash, ambient behaviour |
| Fight | How do I see the hit coming, and when do I hit back? | telegraph, clean read, tracking, punish window, counterplay |
| Place | Where, how many, for which gear? | spawn weight, enemy role, encounter mix, difficulty curve, arena |

A boss adds: phase, phase transition, moveset coverage, adds or soft enrage, reset, death sequence.

## Highest-impact terms

Ranked by how much they change the result. Use these first.

| # | Term (TR) | Short prompt line | Stops this AI habit |
|---|---|---|---|
| 1 | **Telegraph** (saldırıyı önceden belli etme) | "15 to 25 tick wind-up pose plus a sound on its first tick, damage on the hit tick" | damage on contact |
| 2 | **Punish window** (vurma fırsatı) | "after each heavy attack, 30 to 50 ticks without turning, moving or attacking" | non-stop attacks, trading hits |
| 3 | **Hook** (ana fikir) | "one sentence; delete abilities that do not support it" | recoloured zombie with effects |
| 4 | **Phase** (faz) | "phase 2 removes one attack, adds one, changes the arena or movement" | "below 50%: Strength II" |
| 5 | **Tracking cut-off** (hedefe dönmenin kesilmesi) | "stops turning 6 ticks before the hit, aim point locked" | attacks that cannot be side-stepped |
| 6 | **Moveset coverage** (alan kapsaması) | "table: zone, range, safe spot for each attack" | four attacks that all hit in front |
| 7 | **Goal table / goal tick rate** (goal tablosu) | "priority, goal, flags, start, stop; timers in the entity tick, not in the goal" | velocity code in `tick()`, wind-ups twice too long |
| 8 | **Leash and reset** (takip sınırı, sıfırlama) | "home radius 24; full reset after 200 ticks with no player" | boss dragged away, left at 3% |
| 9 | **Silhouette read** (siluet okunurluğu) | "black shape at 16 blocks, not confused with any other mob" | humanoid with spikes |
| 10 | **Bullet sponge** (can küpü), as a ban | "3 to 5 minutes; show the damage maths, then set health" | 500 to 1000 HP |
| 11 | **Ambient behaviour** (boşta davranış) | "three idle behaviours, one every 10 to 30 seconds" | mob stands still until it attacks |
| 12 | **Cheese** (ucuz taktik) | "answer pillar, 1x2 hole, boat, lava, bow from outside" | boss beaten from a dirt pillar |

## Turning a vague request into a precise one

Vague words hide a decision. Swap them:

| They say | Ask for |
|---|---|
| "smart", "akıllı" | line of sight, last known position, stimulus list, attack tokens. Not faster and not more accurate |
| "hard", "zor" | shorter reaction window, delayed attack, encounter mix. Not more health |
| "epic", "efsane" | build-up, intro, phase transition, death sequence. Not particles |
| "scary", "korkutucu" | stimulus, line of sight, sound before sight, long stillness. Not red eyes |
| "natural", "doğal" | niche, ambient behaviour, neutral mob, predator and prey |
| "unique", "farklı" | hook, silhouette read, "no reskin" |
| "balanced", "dengeli" | named gear level, hits to kill both ways, difficulty curve |
| "a boss", "bir boss" | skill check, 2 phases, attack table, arena, reset |

Then fill this frame. Leave a line out if it does not apply.

```
Mob: <name>. Hook: <one sentence>. For players in <gear level>.
Look: <scale reference>, <shape language>, focal point <where>. No reskin.
Mind: goals|brain. Aggro <n> blocks, needs line of sight. Leash <n>. Ambient: <3 behaviours>.
Attacks (table): name | zone and range | telegraph ticks | tracking stops at | active ticks | punish window | counterplay
Place: <biome tag or structure>, weight <n>, group <n>, persistent yes|no.
Boss only: phases <2>, change at <50%>, arena <size>, reset <rule>, death sequence <ticks>.
Do not: <two or three bans from the table above>.
```

Full worked pairs are in `references/prompts.md`.

## Numbers to start from

20 ticks = 1 second. Starting points to tune, not laws.

| Thing | Start value |
|---|---|
| Light attack: wind-up / active / recovery | 10-14 / 2-3 / 10-15 ticks |
| Heavy attack: wind-up / active / recovery | 20-30 / 2-4 / 30-50 ticks |
| Arena-wide attack wind-up | 40 ticks |
| Time between attacks of one mob | 20-60 ticks |
| Attackers at once on one player | 2 melee, 1 ranged |
| Aggro range, normal mob | 16 blocks |
| Phase transition | 40-60 ticks |
| Stun after a good block | 40 ticks, then 200 ticks immune |
| Boss fight length in expected gear | 3-5 minutes |

## When not to use a term

- **Simple mobs stay simple.** A frog needs a niche and two ambient behaviours, not tokens and phases.
- **Vanilla hordes are fine.** Zombies are fun because they are dumb. Do not add tactics to every monster.
- **Raid words from MMOs** (hard enrage, DPS check, threat table) mostly do not fit a game where gear and player count are unknown.
- **Terms do not replace testing.** A tick value that reads well in a table can feel wrong in game. Fight the mob yourself in the expected gear.
- If two terms conflict, the hook wins.

## Words that belong to other skills

- Hit-stop, i-frames, knockback, poise on the player side: `minecraft-terms-combat-feel`
- Anticipation, follow-through, easing, blend: `minecraft-terms-animation`
- Cube, pivot, UV, emissive layer: `minecraft-terms-models-rendering`
- Ground marker art, beams, bursts: `minecraft-terms-vfx`
- Attack cues, stingers, boss music: `minecraft-terms-sound`
- Boss bar art and screen effects: `minecraft-terms-gui-hud`
- Boss structure, dungeon layout: `minecraft-terms-worldgen-building`
- Loot, progression, state machine and data-driven code: `minecraft-terms-systems-code`

## References

- `references/creature-design.md`: hook, silhouette, shape language, niche, readable state, visual family, scale.
- `references/ai-behaviour.md`: goals, brain, memory, aggro, leash, tokens, ranges, pathfinding, ambient life.
- `references/combat-readability.md`: telegraph, clean read, tracking, punish window, stagger, hitbox parts, cheese.
- `references/boss-fights.md`: skill check, phases, transitions, adds, enrage, arena, boss bar, death, reset.
- `references/encounters-spawning.md`: roles, mixes, difficulty, pacing, player scaling, spawn weight, cost, cap, despawn.
- `references/prompts.md`: vague prompt to rewritten prompt, with the reason for each term.
- `references/sources.md`: where terms and numbers come from, and what is still to verify.
