# Vague prompt to precise prompt

Each pair shows the request as people write it, the rewrite, and what each term is there for.
Numbers fit the example. Change them for your mob.

## 1. A normal hostile mob

**Vague:** "Add a swamp monster that attacks players."

**Rewritten:**
> Add a hostile mob, the bog lurker. **Hook:** it hides under water with only its eyes out and drags players in. **Scale reference:** cow-sized and low; **silhouette read** at 16 blocks must not match spider or drowned. **Niche:** swamp and mangrove, dusk to dawn, eats fish.
> Use the **goal selector**; show me the goal table first. **Aggro range** 8 blocks from water, **line of sight** needed, **leash** 12 blocks from water.
> One attack, lunge: **telegraph** 18 ticks (eyes sink, bubbles, low gurgle on tick 0), **tracking** stops at tick 12, active 3 ticks, **punish window** 35 ticks lying on land. **Counterplay:** side-step or shield. **Ambient behaviour:** sinks and resurfaces, snaps at fish.
> **Spawn weight** 8, group 1. No reskin, no potion effects, no glowing eyes.

**Why:** the hook decides the goals, the leash keeps it a water threat, the punish window rewards standing on land. The bans remove the three defaults a model reaches for.

## 2. "Make the AI smarter"

**Vague:** "The bandits are dumb, make their AI better."

**Rewritten:**
> Do not change health, damage or speed. Add to the bandits: **attack tokens** (2 melee, 1 archer per player; the rest circle at 4 to 6 blocks), **preferred range** for archers 8 to 12 blocks, **last known position** search for 40 ticks when they lose sight, **alert others** within 10 blocks after a 20 tick shout, and a **flee threshold** at 25% when the captain is dead. Every decision needs a visible or audible sign.

**Why:** "smart" is what players can see. Halo's team found that players must be able to read intent, and that is what the last sentence asks for.

## 3. A peaceful animal

**Vague:** "Add a cute animal to the forest."

**Rewritten:**
> Add a hedgehog-like animal. **Shape language:** round, one block long, half a block high. **Niche:** forest floor, active at night, eats beetles under leaves, sleeps under bushes by day (**daily schedule**). **Readable states:** walking, sniffing, curled up. **Stimulus:** a sprinting player or a wolf within 5 blocks makes it curl for 60 ticks. **Ambient behaviours:** sniff, dig in leaves, scratch. **Neutral mob**: a curled one hurts whoever touches it for half a heart. Category CREATURE, weight 6, group 1 to 2.

**Why:** three states and one stimulus give it a life. Without them you get a small pig.

## 4. A boss

**Vague:** "Create an epic boss with multiple phases and cool attacks."

**Rewritten:**
> Design a boss, the furnace warden, for players in enchanted diamond. **Skill check:** shield timing and leaving marked ground. Not a **bullet sponge**: 3 to 5 minutes, show the damage maths.
> **Arena** first: round, 27 blocks, 4 breakable pillars. Then an attack table with **moveset coverage** (front, sides, all round, far), **telegraph**, **tracking** cut-off, **punish window** and **counterplay** for 5 attacks. **Clean reads:** no two attacks start with the same body part and direction.
> Two **phases**, change at 50%, **transition** 50 ticks (armour plates fall off, no damage either way). Phase 2 loses the shield bash, gains a furnace breath that leaves **area denial** for 160 ticks.
> **Reset** after 200 ticks without players. **Death sequence** 80 ticks. Vanilla **boss bar**, NOTCHED_10, plain name, no chat message.
> Give me the tables and wait. Code after I agree.

**Why:** arena before moveset, because ranges depend on the room. Tables before code, because a wrong table costs a minute and a wrong boss costs a day.

## 5. "The boss is too easy"

**Vague:** "Players kill my boss too fast, double the HP."

**Rewritten:**
> Before touching health, check in this order: 1) **cheese**: can it be hit from a pillar, a hole or outside the arena? 2) **phase skip**: does burst damage jump over the 50% line? 3) **moveset coverage**: is there a spot that is safe from everything? 4) **punish windows**: are they longer than 50 ticks or too frequent? Tell me which one it is with numbers. Then fix that one. Raise health only if the fight is under 2 minutes with none of these problems.

**Why:** more health makes an easy fight long, not hard.

## 6. "The boss is unfair"

**Vague:** "People complain the boss is unfair, nerf it."

**Rewritten:**
> List every attack with **reaction window** in ticks, **tracking** cut-off, **attack hitbox** size against the visible weapon, and whether it can start **off-screen**. Flag: windows under 10 ticks, tracking in the last 6 ticks, hitboxes larger than the weapon, off-screen attacks without a sound, two attacks with the same first pose. Fix the flags. Do not lower the damage yet.

**Why:** "unfair" is nearly always a reading problem.

## 7. Summoned helpers

**Vague:** "The boss should spawn minions."

**Rewritten:**
> **Adds** with a job: 2 bell ringers at 70% and 40%. While one rings, the boss takes half damage; the bell is audible across the arena. 12 HP, 30 tick rise from a marked grave, never within 5 blocks of a player. Max 2 alive, gone when the boss dies or **resets**, no loot. During adds the boss uses only its slow attacks.

**Why:** the last line matters most. Adds on top of full pressure are noise.

## 8. A mob set for a dungeon

**Vague:** "Make 4 enemies for my crypt dungeon."

**Rewritten:**
> Four mobs of one **visual family** (grey linen, one verdigris accent). One **enemy role** each: swarmer, near, far, heavy; one sentence on what the player does differently for each. **Encounter mixes** for 5 rooms, at most 3 types per room, with positions. **Pacing:** mark two rest rooms. **Difficulty curve:** each mob is met alone first. The heavy uses the same ground marker as the final boss (**build-up**).

**Why:** the set is designed as a set. Asking four times for one enemy gives four soldiers.

## 9. The same in Turkish

**Belirsiz:** "Mağaraya korkutucu bir yaratık ekle."

**Net:**
> Derin mağaraya bir yaratık ekle. **Hook (ana fikir):** kör, sese gelir; ışık onu yavaşlatır. **Stimulus (uyaran):** 12 blok içinde blok kırma, koşma ve kapı sesi. Ses gelince 20 tick donup kafasını çevirir, sonra **last known position**'a (sesin geldiği yere) yürür. **Silhouette read (siluet):** uzun ve dar, kollar yere değiyor, zombiyle karışmasın. Gözü yok, parlayan yeri yok.
> Saldırı: **telegraph** 22 tick (geri çekilir, nefes sesi), son 6 tick **tracking** yok, **punish window** 40 tick. Üç blok içinde meşale varsa yarı hızda yürür. **Leash** 32 blok. Sohbet mesajı ve efekt yağmuru yok.

**Neden:** Korku; sessizlik, beklemek ve sebebi anlaşılan tepkiden gelir. Terimler İngilizce kalabilir, model onları daha net tanır; açıklamayı Türkçe yazmak sorun olmaz.

## Quick add-ons

Paste one of these at the end of any mob prompt.

- "Show the goal table and the attack table before writing code."
- "For each attack: what does the player see, what does the player hear, what can the player do?"
- "No reskin, no bullet sponge, no damage on contact, no chat messages, no random triggers in combat."
- "All attack timers on the server, in the entity tick; sync the attack id and its start tick once."
- "Tell me which values you guessed, so I can tune them in game."
