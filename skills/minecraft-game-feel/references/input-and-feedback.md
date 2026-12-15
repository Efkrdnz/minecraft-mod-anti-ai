# Input, keybinds, charge and cooldown feedback

## 1. Keybind design

Vanilla defaults to avoid: W A S D, Space, Left Shift, Left Ctrl, E, Q, F, T, /,
L, Tab, P (social interactions), C and X (hotbar save/load), 1-9, F1-F3, F5, F11,
F2, mouse buttons. Keys popular mods often take: R (JEI recipe, Iris reload), U
(JEI uses), K/O (Iris), J/M/Y (minimaps), B (backpacks), Z/H (various). There is
no "free" key, so:

- **At most 1-2 default keys per mod.** One "use ability" key and maybe one
  "cycle ability" key. G and V are the least crowded in practice. Everything else
  ships **unbound** (`InputConstants.UNKNOWN.getValue()`, Yarn `InputUtil.UNKNOWN_KEY`).
- Prefer **one key + selection** (like a hotbar of abilities, scroll or cycle)
  over one key per ability. Six default keys is the AI tell.
- Own category with a lang entry: `key.categories.<modid>` → `"<Mod Name>"`, and
  `key.<modid>.ability` → `"Use Ability"`. Plain words (`minecraft-content-voice`).
- Forge / NeoForge: pass `KeyConflictContext.IN_GAME` so the key does not fire in
  GUIs and only conflicts with in-game keys. Fabric has no conflict context:
  check `client.screen == null` yourself.
- Modifier combos (Alt+key) are for rare actions only; many keyboards and laptops
  handle them badly.
- Read the key in the **client tick** with `while (key.consumeClick())` (Yarn
  `wasPressed()`), never from a render event or a raw GLFW callback. For hold
  and release, read `key.isDown()` (Yarn `isPressed()`) each tick and compare to
  last tick.

## 2. Input buffering

A press during recovery that does nothing feels like the game ate your input.

```java
// client, per tick
static int bufferedTicks = 0;
static final int BUFFER = 5;              // 4-6 ticks feels right

void clientTick() {
    while (ABILITY_KEY.consumeClick()) bufferedTicks = BUFFER;
    if (bufferedTicks > 0) {
        if (ClientAbilityState.canStartNow()) {   // not in wind-up/action/recovery, cooldown done
            bufferedTicks = 0;
            startPredicted();                     // anim + sound + send request packet
        } else bufferedTicks--;
    }
}
```
- Buffer only the **next** action; a second press overwrites, it does not queue.
- The server still decides. If the client is a tick early because of drift, the
  server may accept with a small grace (1-2 ticks) instead of rejecting.
- Do not buffer across a cooldown longer than the buffer window; that would fire
  abilities the player forgot they pressed.

## 3. Charge (hold to power up)

- **Discrete stages**, not a smooth 0-100%. 2-3 stages, each with: a sound
  (same sound, pitch steps up: 0.8, 1.0, 1.25), a sprite or pose change, and a HUD
  pip. Full charge gets the one extra cue (a glint, a click).
- Stage ticks: 5-8 per stage for light weapons, 10-15 for heavy ones. Max hold
  then either holds at full (bow) or overcharges/auto-releases (be explicit).
- Movement slowed while charging, like a bow. Item-bound: `startUsingItem` gives it
  for free. Not item-bound: a temporary `MOVEMENT_SPEED` attribute modifier added
  on charge start and removed on release, server side.
- **Release on key up.** Send a release packet with the stage the client saw; the
  server recomputes the stage from its own start tick and uses the lower of the two.
- Allow cancel (swap item or press a cancel key) during charge, never during action.

## 4. Cooldown readability

The player should know the state of an ability without reading text.

| State | Show it with |
|---|---|
| on cooldown | item cooldown sweep (`getCooldowns().addCooldown`), or a HUD slot with a stepped fill (`minecraft-gui-hud`), dimmed icon |
| almost ready | nothing extra (no pulsing) |
| ready | one short sound (e.g. `NOTE_BLOCK_PLING` very quiet, or a custom click) + the icon swaps to a "ready" frame for 4-6 ticks |
| pressed while not ready | a dull "denied" sound (low pitch `DISPENSER_FAIL`-like, quiet), icon shakes 1 px for 2 ticks; no chat |
| not enough resource | the resource bar blinks its empty segment once (sprite swap), denied sound |

- Recovery is not cooldown. Recovery locks all actions briefly; cooldown locks
  only this ability. Show cooldown, feel recovery.
- Server owns the cooldown (store the game time it ends:
  `level.getGameTime() + ticks`). The client mirrors it from a sync packet for the
  HUD. Never trust the client's cooldown.
- Times are in ticks; if you must show a number, show whole seconds on the slot,
  not "3.2s" in chat.

## 5. Feedback for "it worked" vs "it didn't"

Every press gets an answer within one tick on the caster's client:
- Accepted → wind-up animation + wind-up sound start immediately (prediction).
- Rejected locally (cooldown, no mana, in a GUI, stunned) → denied cue.
- Rejected by the server after prediction (rare) → the server sends a cancel; the
  client stops the animation with a 2-tick fade and plays nothing else.
