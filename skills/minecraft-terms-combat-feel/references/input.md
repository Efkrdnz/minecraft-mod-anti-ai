# Input and responsiveness terms

## Contents
Response time · Input buffer · Denied cue · Hold and release · Charge stages ·
Tap and hold · Aim assist · Lunge (melee magnetism) · Input forgiveness · Edge and level trigger

### Response time (responsiveness)
`general` · TR: tepki süresi, tuşa cevap verme
- **Meaning:** The time from key press to the first visible or audible answer.
- **Changes:** Separates "slow attack" from "slow answer". A heavy attack may land after
  10 ticks, but something must happen on the first.
- **Prompt:** `Every accepted press answers within 1 tick on the caster's client: pose starts and wind-up sound plays. Damage may come later.`
- **In Minecraft:** Read keys in the client tick with `consumeClick()`. A common guide is
  50-100 ms feels tight, and about 200 ms feels sluggish. One round trip to a server can
  use all of that, so see client prediction in `netcode.md`.
- **Overuse:** Do not remove startup in the name of responsiveness.

### Input buffer
`general` · TR: girdi tamponu, tuş hafızası
- **Meaning:** A press that comes slightly too early is remembered and used as soon as
  it is allowed.
- **Changes:** Combos flow and presses are not lost. Players describe the missing buffer
  as "the game ate my input".
- **Prompt:** `Buffer 1 action for 5 ticks. A newer press replaces it. Fire it on the first tick the state machine allows. Clear it on death, item swap and opening a screen.`
- **In Minecraft:** A client counter; code in
  `../minecraft-game-feel/references/input-and-feedback.md`.
- **Overuse:** Windows above 6-8 ticks fire actions the player no longer wants. Never queue two.

### Denied cue
`general` · TR: reddedildi uyarısı
- **Meaning:** A small, dull answer when an action is not available.
- **Changes:** Silence feels like a bug. Chat text feels like a plugin.
- **Prompt:** `Pressed on cooldown: one low quiet click and the HUD slot shifts 1 px for 2 ticks. At most once per 10 ticks. No chat, no action bar.`
- **In Minecraft:** Client only, from the mirrored cooldown.
- **Overuse:** Loud error sounds on a key people hold down.

### Hold and release (negative edge)
`general` · TR: basılı tut, bırakınca ateşle
- **Meaning:** The action fires when the key goes up.
- **Changes:** Player picks the exact moment. Fighting games call input on release
  negative edge.
- **Prompt:** `Charge while held, fire on the tick the key is released. Releasing before 5 ticks cancels with no cost.`
- **In Minecraft:** Item-bound: `startUsingItem` and `releaseUsing`, like a bow. Key-bound:
  compare `isDown()` with the last tick and send a release packet. Opening a screen
  also counts as release.
- **Overuse:** For instant utility it adds delay for nothing.

### Charge stages
`general` · TR: şarj kademeleri
- **Meaning:** Charging has clear steps, not a smooth percentage.
- **Changes:** Players can tell the state without reading a bar.
- **Prompt:** `Three stages at 6, 12 and 20 ticks. Each step: same sound with pitch 0.8, 1.0, 1.25 and one pose change. Damage ×1, ×1.5, ×2.2.`
- **In Minecraft:** The server computes the stage from its own start tick and uses the lower
  of its value and the client's.
- **Overuse:** More than three stages. If full charge is always best, there is only one.

### Tap and hold
`general` · TR: dokun / basılı tut ayrımı
- **Meaning:** One key does a quick action on tap and a strong one on hold.
- **Changes:** Fewer keybinds. Replaces six default keys.
- **Prompt:** `One key: released before 5 ticks = quick slash, held longer = charged slash. Start the shared wind-up pose on press so there is no wait.`
- **In Minecraft:** The shared pose hides the time the game needs to tell them apart.
- **Overuse:** Do not add double tap as well. Double-tap forward already sprints.

### Aim assist
`general` · TR: nişan yardımı
- **Meaning:** The game quietly helps a near miss become a hit. Kinds: slowing the turn
  near a target, bending the shot, or a wider hit test.
- **Changes:** Naming the kind avoids forced camera turns.
- **Prompt:** `No camera help. The spell's hit test is a 0.4-block-wide ray while the visual stays thin.`
- **In Minecraft:** `ProjectileUtil.getEntityHitResult` takes an inflation value for the
  target box. Vanilla mouse play needs very little.
- **Overuse:** Homing projectiles for everything. They remove aiming and look cheap.

### Lunge (melee magnetism)
`general` · TR: hamle, hedefe atılma
- **Meaning:** A short step toward the target during startup, so the hit connects.
- **Changes:** Melee works while both sides move, without longer reach.
- **Prompt:** `On startup tick 2 move the attacker 0.35 blocks per tick forward for 2 ticks, stop at 1.2 blocks from the target, only on the ground, not off ledges.`
- **In Minecraft:** Velocity on the attacker's own client; walls stop it by themselves.
- **Overuse:** On light attacks it slides players around while they build or mine.

### Input forgiveness
`general` · TR: hata payı, affedicilik
- **Meaning:** Rules bend a few ticks or pixels in the player's favour. Coyote time, buffers
  and corner correction all belong here.
- **Changes:** Gets the agent to look for all the near misses at once.
- **Prompt:** `List every near miss in this ability (1 tick early, 1 tick late, 0.2 blocks short) and say how each is forgiven. Forgive in the player's favour only.`
- **In Minecraft:** The server must accept the same grace, or it rejects what the client allowed.
- **Overuse:** Too much and players stop believing the visuals.

### Edge and level trigger
`general` (code) · TR: kenar / seviye tetikleme
- **Meaning:** Edge fires once when the key changes. Level is true for as long as it is held.
- **Changes:** Prevents an ability firing 20 times a second from one press.
- **Prompt:** `Edge-triggered: while (KEY.consumeClick()) once per client tick. Use isDown() only for charge and channel.`
- **In Minecraft:** Fabric's `ClientPreAttackCallback` fires every tick the attack key is
  held; `clickCount != 0` means it was just clicked. Forge and NeoForge:
  `InputEvent.InteractionKeyMappingTriggered`, with `setSwingHand(false)` to hide the
  vanilla swing when you cancel it.
- **Overuse:** None. It is a correctness word.
