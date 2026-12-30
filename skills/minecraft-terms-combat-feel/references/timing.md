# Timing and commitment terms

Ticks are 50 ms. Fighting-game frame numbers divide by 3.
Tags: `general` = game design word used everywhere, `minecraft` = vanilla or modding word.

## Contents
Startup, active, recovery · Speed ramp · Telegraph · Reaction window · Commitment · Animation lock ·
Cancel window · Hit confirm · Whiff and whiff punish · Combo string · Finisher ·
Delayed attack · Attack strength scale · Upswing · Cooldown vs recovery

### Startup, active, recovery
`general`
- **Meaning:** The three parts of any attack: before it can hit, while it can hit, and
  after, when the attacker still cannot act.
- **Changes:** The attack gains weight and can be read and answered. Replaces the AI
  habit of dealing damage in the key handler.
- **Prompt:** `Sword skill: 4 ticks startup, 1 active, 6 recovery. Damage only on the active tick. Show the three phases as a tick table before coding.`
- **In Minecraft:** A server-side tick counter per player; see `AbilityTimeline.java` in
  `minecraft-game-feel`. Epic Fight's `AttackAnimation` names the same phases `antic`,
  `preDelay`, `contact` and `recovery`, in seconds.
- **Overuse:** On tiny utility actions (toggle a light, open a menu). Those should be instant.

### Speed ramp (time remapping)
`general`
- **Meaning:** The swing does not run at one speed. It creeps, snaps, and creeps again.
- **Changes:** The strike looks fast because what comes before it is slow. No clock is changed.
- **Prompt:** `Speed ramp on the heavy swing: the wind-up covers most of its way in the first 2 of 6 ticks, then creeps. The cut hangs for a moment and covers the second half of its way in less than a tick.`
- **In Minecraft:** A curve on the pose: `1 - (1 - x)^2.6` for the wind-up, `x^1.7` for the cut. The server's ticks and
  the damage tick stay where they are. `/tick rate` slows everybody down, that is not this.
- **Overuse:** On quick light attacks there are too few ticks to see it.

### Telegraph (tell)
`general`
- **Meaning:** A clear signal that a specific attack is coming, and what kind. This entry is
  for player abilities and PvP. Mob and boss attacks: `../minecraft-terms-mobs-bosses/references/combat-readability.md`.
- **Changes:** The target saw the question before the answer. Replaces damage on the
  key-press tick.
- **Prompt:** `The hammer smash shows itself for 8 ticks: raised arms other players can see, one low sound on tick 0. Damage only on the active tick. No other ability uses that sound.`
- **In Minecraft:** The caster predicts the pose, everyone else needs it from the server: a
  synced flag or an entity event. Vanilla lengths to compare: creeper fuse 30 ticks, warden
  sonic boom about 34 ticks. Drawing a ground mark: `../minecraft-terms-vfx/references/ability-parts.md`.
- **Overuse:** Long warnings on weak attacks make a fight slow. Longer warning = more damage.

### Reaction window
`general`
- Time between the first clear sign and the damage. Full entry: `../minecraft-terms-mobs-bosses/references/combat-readability.md`.
  Never under 8 ticks; add 2-4 ticks on servers, because the target sees the attacker late.

### Commitment
`general`
- **Meaning:** Once you start, you accept the risk until it ends.
- **Changes:** Choosing when to attack matters. Replaces abilities that can be fired
  with no risk while walking backwards.
- **Prompt:** `The heavy attack is a commitment: movement at 40% during startup, no item swap, no sprint until recovery ends. Only the dodge may break it.`
- **In Minecraft:** A temporary `MOVEMENT_SPEED` modifier added and removed on the
  server. Holding a use item already multiplies movement input by 0.2. Better Combat
  ships with 0.5 movement speed while attacking.
- **Overuse:** On every light attack it makes Minecraft feel like walking in mud,
  especially against groups.

### Animation lock
`general`
- **Meaning:** The time a playing animation blocks other actions.
- **Changes:** Naming it separates "the clip is still playing" from "I may not act".
  Agents often tie the two together and lock players for a full 1.5-second clip.
- **Prompt:** `Animation lock ends at tick 8. The clip may keep playing to tick 16 as a visual tail and is replaced as soon as the player acts.`
- **In Minecraft:** Keep the lock in the server state machine, not in the
  PlayerAnimator or GeckoLib clip length.
- **Overuse:** As a design goal. It is a cost to keep small, except on heavy moves.

### Cancel window
`general`
- **Meaning:** A span of ticks in which one action may be cut short by another.
- **Changes:** Fluid chains without spam. Say what can cancel, into what, and when.
- **Prompt:** `Light attack: recovery cancels into light 2 or dash from tick 2 after a hit. On a miss nothing cancels except the dash, from tick 5.`
- **In Minecraft:** A set of allowed next actions per phase, checked on the server.
  Better Combat calls cancelling during the upswing a feint and lets players turn it on
  or off.
- **Overuse:** Cancel anything into anything at any time removes recovery, and with it
  the reason to aim.

### Hit confirm
`general`
- **Meaning:** Seeing that a hit landed before committing to the follow-up. In network
  code, the message that tells the attacker so.
- **Changes:** Follow-ups depend on success, so a combo is earned.
- **Prompt:** `The third hit is only available for 12 ticks after a confirmed second hit. On confirm, play one distinct tick sound for the attacker only.`
- **In Minecraft:** Server sends a small packet after `hurt` returns true. Fabric:
  `ServerLivingEntityEvents.AFTER_DAMAGE`. NeoForge: `LivingDamageEvent.Post`.
- **Overuse:** Hitmarker sounds on every tick of a beam or aura.

### Whiff and whiff punish
`general`
- **Meaning:** An attack that hits nothing, and the opening it gives the other side.
- **Changes:** A miss looks, sounds and costs different from a hit. Agents usually play
  the full impact effect in the air.
- **Prompt:** `On a whiff: swing sound only, no hit-stop, no camera, no impact sprite, and 4 extra recovery ticks.`
- **In Minecraft:** Vanilla already does this: swinging at air resets the attack
  strength ticker, so the next hit is weak. Neo and Forge fire
  `PlayerInteractEvent.LeftClickEmpty` on the client only.
- **Overuse:** Heavy whiff penalties on slow-start weapons punish twice.

### Combo string
`general`
- **Meaning:** A fixed set of attacks that follow each other on repeated presses.
- **Changes:** Each press gives a different move with its own angle and timing, instead
  of one swing repeated.
- **Prompt:** `Three-hit string: right slash (100°), left slash (100°), overhead (30°, +30% damage). Startup 3, 3, 6. Resets after 25 idle ticks.`
- **In Minecraft:** Better Combat weapon attributes: an `attacks` list with `hitbox`,
  `angle`, `damage_multiplier`, `upswing` and `animation`. Its combo resets after 3
  weapon cooldowns by default. Range is `attack_range` on 1.20.1; the 1.21.1 branch
  marks that deprecated in favour of `range_bonus`.
- **Overuse:** Strings over 4 hits rarely finish against vanilla mobs, which die or get
  knocked away first.

### Finisher
`general`
- **Meaning:** The last, heaviest hit of a string.
- **Changes:** Gives the string a goal and a place for the expensive feedback.
- **Prompt:** `Only the finisher gets hit-stop (2 ticks), knockback above 0.4 and a camera kick. Hits 1 and 2 keep the target in place with knockback 0.1.`
- **In Minecraft:** Reduce knockback on early hits with `LivingKnockBackEvent#setStrength`
  (Forge and NeoForge) or the target flies out of reach before the finisher.
- **Overuse:** A finisher reached every 1.5 seconds is no longer special.

### Delayed attack (rhythm break)
`general`
- One hit in a pattern comes later than the beat suggests. Full entry: `../minecraft-terms-mobs-bosses/references/combat-readability.md`.
  One per pattern; several in a row look like lag.

### Attack strength scale
`minecraft`
- **Meaning:** Vanilla's melee recharge. Base damage is multiplied by `0.2 + 0.8 × s²`,
  where `s` goes from 0 to 1.
- **Changes:** Reuses a rule players know instead of a second cooldown next to it.
- **Prompt:** `Scale the skill's damage by the vanilla attack strength scale, trigger its special part only above 0.9, and reset the ticker after use so the vanilla indicator shows recovery.`
- **In Minecraft:** `player.getAttackStrengthScale(0.5F)` (Yarn
  `getAttackCooldownProgress`), `resetAttackStrengthTicker()`. Full recharge takes
  `20 / attack_speed` ticks: sword 1.6 = 12.5. Crit, sweep and sprint knockback all
  need `s > 0.9`.
- **Overuse:** On ranged or magic abilities the crosshair bar confuses players.

### Upswing
`minecraft`
- **Meaning:** Better Combat's word for startup: the share of the weapon cooldown that
  passes before damage.
- **Changes:** Lets data-driven weapons have real startup without code.
- **Prompt:** `Set upswing 0.5 for the greatsword and 0.25 for the dagger, and move the animation's contact keyframe to the same point.`
- **In Minecraft:** The `upswing` field per attack. The server config
  `upswing_multiplier` (default 0.5) scales it again, so 0.5 plays as about 25% of the
  cooldown.
- **Overuse:** Above 0.6 on fast weapons, damage comes after the swing looks finished.

### Cooldown vs recovery
`general`
- **Meaning:** Recovery locks the body for a moment. Cooldown locks one ability for longer.
- **Changes:** Agents use a cooldown for both, so abilities have no weight and long waits.
- **Prompt:** `Recovery 8 ticks (nothing else can start), cooldown 80 ticks (this ability only). Show the cooldown, let recovery be felt through the pose.`
- **In Minecraft:** Cooldown: `player.getCooldowns().addCooldown(item, ticks)`, which draws
  the vanilla sweep. Recovery: your own state machine.
- **Overuse:** Long cooldowns on basic movement or defence make players hoard them.
