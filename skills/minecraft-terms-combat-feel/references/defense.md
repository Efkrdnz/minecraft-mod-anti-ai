# Hit detection, defence and survival terms

## Contents
Hitbox and hurtbox · Swept hitbox · Hit arc · Reach · Hurt immunity · I-frames ·
Super armor · Poise · Stagger · Parry window · Guard break · Punish window · Tracking ·
Time to kill

### Hitbox and hurtbox
`general` · TR: vuruş kutusu, hasar alma kutusu
- **Meaning:** The hitbox is the area that deals damage, the hurtbox the area that can be hurt.
- **Changes:** Two shapes, two sizes, chosen on purpose. Agents use one big
  `inflate(5)` cube for everything, which also hits things behind the player.
- **Prompt:** `The slash hitbox is a 100° arc, 3.2 blocks long, 1.2 high, in front of the player. Hurtboxes stay the vanilla entity boxes. Draw it with a debug toggle.`
- **In Minecraft:** The hurtbox is the entity's `AABB`, which players see with F3+B. Large mobs
  can use parts (`PartEntity` on Forge and NeoForge).
- **Overuse:** Pixel-exact shapes. Slightly generous for players, slightly small for enemies.

### Swept hitbox
`general` · TR: taranan vuruş alanı
- **Meaning:** The check covers the path between two ticks, not just the end points.
- **Changes:** Fast dashes and projectiles no longer pass through targets.
- **Prompt:** `During the dash, test the box from last tick's position to this one's each tick. Each target can be hit once per dash.`
- **In Minecraft:** `getBoundingBox().expandTowards(delta)` for the search, then a
  `clip` per target. Keep an `IntSet` of hit entity ids. At 1.2 blocks per tick a player
  crosses a zombie in one tick.
- **Overuse:** For slow or standing attacks a single check is enough.

### Hit arc (cleave angle)
`general` · TR: vuruş yayı
- **Meaning:** The angle in front of the attacker that a swing covers.
- **Changes:** Weapon identity: wide and weak, or narrow and strong.
- **Prompt:** `Axe 60° and one target, greatsword 140° and up to 4 targets with -15% damage per extra target, spear 25° and long.`
- **In Minecraft:** Compare the look vector with the direction to the target: hit if the
  dot product is at least `cos(angle / 2)`. In Better Combat it is the `angle` field with
  `HORIZONTAL_PLANE`, `VERTICAL_PLANE` or `FORWARD_BOX`.
- **Overuse:** 360° on normal attacks removes positioning.

### Reach
`minecraft` · TR: erişim mesafesi
- **Meaning:** How far a player can hit. Vanilla survival value: 3 blocks.
- **Changes:** Uses the attribute, so other mods, the server check and the crosshair agree.
- **Prompt:** `The spear adds +1.0 entity reach through the vanilla attribute on the item. Do not write a custom raycast.`
- **In Minecraft:** 1.21.1: `Attributes.ENTITY_INTERACTION_RANGE`. Forge 1.20.1:
  `ForgeMod.ENTITY_REACH`, with `BLOCK_REACH` separate.
- **Overuse:** Above about 4.5 mobs cannot fight back and PvP breaks.

### Hurt immunity (damage cooldown)
`minecraft` · TR: hasar dokunulmazlığı
- **Meaning:** After a hit, a vanilla entity ignores equal or weaker damage for 10 ticks.
  Stronger damage only deals the difference.
- **Changes:** Explains most "my combo only hits once" bugs. Fast multi-hits must be
  designed around it.
- **Prompt:** `The flurry is one damage event of 9 on the last tick, with 4 visual hits before it. Do not reset the target's immunity.`
- **In Minecraft:** `invulnerableTime` is set to 20 and blocks while above 10. Ways past it:
  damage types in the `minecraft:bypasses_cooldown` tag, or on NeoForge 1.21.1
  `DamageContainer#setPostAttackInvulnerabilityTicks`. Better Combat does this for player
  attacks (`allow_fast_attacks`, default on).
- **Overuse:** Setting `invulnerableTime = 0` everywhere multiplies the damage of every
  other source on that target too.

### I-frames (invincibility frames)
`general` · TR: dokunulmazlık kareleri
- **Meaning:** A short part of a dodge during which nothing can hurt you.
- **Changes:** Dodging is about timing. Not the same as hurt immunity, which comes after damage.
- **Prompt:** `Roll: 10 ticks long, i-frames on ticks 1-4 only, ticks 5-10 are vulnerable recovery. Melee and projectiles only; fall, void and fire still hurt.`
- **In Minecraft:** Server-side check: Forge 1.20.1 `LivingAttackEvent`, NeoForge 1.21.1
  `LivingIncomingDamageEvent`, Fabric `ServerLivingEntityEvents.ALLOW_DAMAGE`. The Combat Roll
  mod uses an 8-tick roll and ships with 0 i-frame ticks, leaving distance to do the work.
- **Overuse:** I-frames for the whole dash, with no recovery and a short cooldown, mean the
  player is never in danger.

### Super armor (hyper armor)
`general` · TR: süper zırh, bölünmeme
- **Meaning:** During part of an attack hits still hurt but do not interrupt.
- **Changes:** Slow weapons become usable against groups.
- **Prompt:** `Heavy slam has super armor from startup tick 4 to the active tick: full damage taken, no knockback, no stun. Show it with a held pose, not an aura.`
- **In Minecraft:** Cancel `LivingKnockBackEvent` while the flag is set, or add a temporary
  `KNOCKBACK_RESISTANCE` modifier.
- **Overuse:** On bosses all the time, player hits feel like nothing. Limit it to named attacks.

### Poise
`general` · TR: denge, sarsılmazlık
- **Meaning:** A hidden meter that heavy hits drain. While it holds, the target does not flinch.
- **Changes:** Replaces both extremes: enemies stunned by every hit, or by none.
- **Prompt:** `Ogre poise 40. Light hits remove 5, heavy 15. At 0 it staggers for 40 ticks and refills. It starts to refill 100 ticks after the last hit.`
- **In Minecraft:** Nothing in vanilla. Store a float on the mob: data attachment (NeoForge),
  capability (Forge), Fabric's attachment API. Epic Fight has `impact` against `stun armor`.
- **Overuse:** On ordinary mobs that die in three hits. Keep it for elites and bosses.

### Stagger (poise break)
`general` · TR: sendeleme, dengenin kırılması
- The long, clear opening after poise runs out. Full entry: `../minecraft-terms-mobs-bosses/references/combat-readability.md`.
  Poise must not drop again until the target stands up.

### Parry window
`general` · TR: savuşturma aralığı
- **Meaning:** The few ticks in which a block turns into a parry.
- **Changes:** A defensive move with timing and a cost for guessing.
- **Prompt:** `Parry window is the first 4 ticks of blocking. Success: no damage, attacker staggers 15 ticks, 2-tick hit-stop. Each extra press within 30 ticks cuts the window by 1 tick.`
- **In Minecraft:** Vanilla shields only start blocking after 5 ticks of use, so a parry at
  ticks 0-4 needs its own damage check. Events: Forge `ShieldBlockEvent`, NeoForge 1.21.1
  `LivingShieldBlockEvent`. Sekiro's window is reported as 0.2 s (4 ticks), shrinking when spammed.
- **Overuse:** Under 3 ticks is unfair online. Tell the user what ping the window assumes.

### Guard break
`general` · TR: savunma kırma
- **Meaning:** An attack or limit that beats blocking.
- **Changes:** Blocking stops being the answer to everything.
- **Prompt:** `Only the charged axe breaks guard: shield disabled 60 ticks and a distinct wood crack. Normal hits never do.`
- **In Minecraft:** Vanilla: axes disable a shield for 100 ticks through `disableShield()`. On
  NeoForge override `canDisableShield` in the item. Reuse the vanilla sound and cooldown sweep.
- **Overuse:** If most enemies break guard, shields are useless.

### Punish window
`general` · TR: karşı saldırı fırsatı
- The time after an attack in which the attacker is open. Full entry, with tick values for
  bosses: `../minecraft-terms-mobs-bosses/references/combat-readability.md`. For a player's own heavy attack the same idea is
  recovery with no cancel: see `timing.md`.

### Tracking
`general` · TR: hedefi takip etme
- How long an attack keeps turning toward the target. Full entry: `../minecraft-terms-mobs-bosses/references/combat-readability.md`.
  Lock the direction for at least the last 6 ticks of the wind-up and build the hitbox from it.

### Time to kill (TTK)
`general` · TR: öldürme süresi
- How long a normal fight against one target lasts. Full entry: `../minecraft-terms-systems-code/references/design-balance.md`.
  Decide it first, then derive health from it. Never raise health to make a fight harder.

