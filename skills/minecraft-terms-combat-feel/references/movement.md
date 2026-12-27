# Movement feel terms

Vanilla speeds to compare with: walk 4.3 blocks per second (0.216 per tick), sprint
5.6 (0.28), sprint-jump about 7.1 (0.356). Jump height 1.25 blocks.

## Contents
Dash curve · Momentum carry · Coyote time · Jump buffer · Hang time · Fast fall ·
Air control · Landing recovery · Corner correction

### Dash curve
`general` · TR: atılma eğrisi
- **Meaning:** Speed over time in a dash: instant peak, short hold, quick decay.
- **Changes:** Feels like a push, not a teleport or a slow glide.
- **Prompt:** `Dash: 1 tick lean, 3 ticks at 1.1 blocks per tick, then release to normal friction. 4-5 blocks in total. Direction from movement keys, forward if none.`
- **In Minecraft:** Set velocity on the caster's own client during the action ticks only.
  Details and server checks: `../minecraft-game-feel/references/movement-abilities.md`.
- **Overuse:** Holding full speed past 5 ticks makes it flight.

### Momentum carry
`general` · TR: momentum taşıma
- **Meaning:** Speed from one move goes into the next.
- **Changes:** Chains feel smooth. Agents call `setDeltaMovement(0,0,0)` at the end of an
  ability and the player stops dead.
- **Prompt:** `When the dash ends keep 40% of its speed. A jump in its last 2 ticks keeps 70%. Never zero the velocity.`
- **In Minecraft:** Ground friction leaves about 55% of horizontal speed per tick, air 91%, so
  a jump at the end of a dash carries far. Cap it.
- **Overuse:** Uncapped chains beat the elytra and break maps.

### Coyote time
`general` · TR: çakal süresi (kenardan sonra zıplama payı)
- **Meaning:** You can still jump for a moment after running off an edge.
- **Changes:** Late jumps work, so players blame themselves less often.
- **Prompt:** `Allow the ability jump for 3 ticks after leaving the ground, only if the player walked off (vertical speed not positive). One use until landing.`
- **In Minecraft:** Vanilla has none: jumping checks `onGround()`. Count ticks since the last
  ground contact on the client. Use it for your own leap or double jump, not the base jump.
- **Overuse:** Above 4 ticks people visibly jump from the air. It can also trip anti-cheat.

### Jump buffer
`general` · TR: zıplama tamponu
- **Meaning:** A jump pressed just before landing happens on landing.
- **Changes:** Same idea as the input buffer, for landing.
- **Prompt:** `A leap pressed up to 3 ticks before landing fires on the landing tick.`
- **In Minecraft:** Holding space already repeats jumps in vanilla, every 10 ticks at most
  (`noJumpDelay`). Needed only for custom jump abilities.
- **Overuse:** Together with a long general buffer it causes unwanted second leaps.

### Hang time
`general` · TR: havada asılı kalma
- **Meaning:** Falling is softer near the top of a jump.
- **Changes:** Time to aim an air attack, without slow falling all the way.
- **Prompt:** `While vertical speed is between -0.1 and 0.1 and the key is held, halve gravity, for at most 6 ticks per leap.`
- **In Minecraft:** 1.21.1: a temporary `Attributes.GRAVITY` modifier. Forge 1.20.1:
  `ForgeMod.ENTITY_GRAVITY`. Default is 0.08.
- **Overuse:** This is the "floaty" complaint when applied to the whole jump.

### Fast fall (plunge)
`general` · TR: hızlı düşüş
- **Meaning:** The way down is faster than the way up.
- **Changes:** Slams gain weight.
- **Prompt:** `Slam: rise 6 ticks, hang 2 ticks, then fall at 1.4 blocks per tick straight down. Impact on the ground-contact tick, not on a timer.`
- **In Minecraft:** Set Y on the caster's client, reset fall distance on the server, detect
  landing with `onGround()`. The vanilla mace also clears fall damage when its smash connects.
- **Overuse:** No warning above other players. Pair it with a ground mark.

### Air control
`general` · TR: havada kontrol
- **Meaning:** How much you can steer in the air.
- **Changes:** Full control makes leaps safe, none makes them a commitment.
- **Prompt:** `During the leap air control is 30% of normal and returns to normal on landing.`
- **In Minecraft:** Scale the input in `MovementInputUpdateEvent` (Forge, NeoForge) on the client.
- **Overuse:** Zero control over lava or the void is cruel.

### Landing recovery (landing lag)
`general` · TR: iniş toparlanması
- **Meaning:** A short pause after touching the ground.
- **Changes:** Landing has a moment of its own. Big air attacks can be punished.
- **Prompt:** `Normal leap landing: no lock, only a 3-tick knee bend. Slam landing: 10 ticks recovery, dash allowed from tick 6.`
- **In Minecraft:** Start it on the first `onGround()` tick after the airborne state.
- **Overuse:** On ordinary jumps it ruins vanilla movement.

### Corner correction (ledge forgiveness)
`general` · TR: köşe düzeltme
- **Meaning:** The game moves you slightly when you clip an edge.
- **Changes:** A dash does not die on a single block.
- **Prompt:** `During dash ticks raise step height to 1.0 so a one-block ledge does not stop it. Restore it on the last dash tick and on interruption.`
- **In Minecraft:** 1.21.1 `Attributes.STEP_HEIGHT`; Forge 1.20.1
  `ForgeMod.STEP_HEIGHT_ADDITION`. Use a transient modifier so it cannot stay after a crash.
- **Overuse:** Always-on step height changes how the whole game feels.
