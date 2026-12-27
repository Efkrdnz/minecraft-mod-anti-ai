# Network feel terms

An ability that feels right in single player can feel broken on a server. These words
make the agent plan for it. Code for each loader:
`../minecraft-game-feel/references/networking-and-sync.md`.

## Contents
Server authority · Client prediction · Reconciliation · Grace window · Lag compensation ·
Interpolation delay · Broadcast to trackers

### Server authority
`general` · TR: sunucu yetkisi
- The server decides what really happened. Full entry: `../minecraft-terms-systems-code/references/code-architecture.md`.
  Player movement is the exception: the client moves its own player and the server checks it.
  Do not wait for the server before showing anything: see the next entry.

### Client prediction
`general` · TR: istemci tahmini
- **Meaning:** The client shows the likely result at once, without waiting for the server.
- **Changes:** Same feel at 0 and 150 ms ping.
- **Prompt:** `Predict only cosmetics: pose, wind-up sound, own dash. Never predict damage, deaths, item loss or knockback on others.`
- **In Minecraft:** Play the wind-up in the client key handler, then send the packet. Exclude the
  caster from the server's sound (`level.playSound(caster, ...)`), or it plays twice.
- **Overuse:** Predicted kills that turn out wrong look worse than a delay.

### Reconciliation (rollback of a prediction)
`general` · TR: düzeltme, sunucuyla uzlaşma
- **Meaning:** What the client does when the server disagrees.
- **Changes:** Rejected abilities end cleanly instead of playing to the end with no effect.
- **Prompt:** `If the server rejects the cast, it sends a reject packet. The client fades the pose out over 2 ticks, stops the sound and corrects the cooldown display.`
- **In Minecraft:** Full position rollback is not needed. Cancel cosmetics, sync the state.
- **Overuse:** Do not build a rollback engine for a mod.

### Grace window (lag tolerance)
`general` · TR: gecikme payı
- **Meaning:** The server accepts inputs that are slightly early, late or out of range.
- **Changes:** Fewer false rejections at normal ping.
- **Prompt:** `Accept ability requests up to 2 ticks before the cooldown ends, and melee targets up to 0.5 blocks past reach. Log rejections in debug mode.`
- **In Minecraft:** Vanilla does this too: the 1.20.1 server accepts entity attacks from up to
  about 6 blocks although the client only reaches 3.
- **Overuse:** Large grace is an exploit. Keep it under 3 ticks and 1 block.

### Lag compensation
`general` · TR: gecikme telafisi
- **Meaning:** The server checks a shot against where targets were when the shooter saw them.
- **Changes:** Knowing the word helps to decide against it. Vanilla has no such system.
- **Prompt:** `No lag compensation. Instead make the hitbox 0.25 blocks wider than the visual and give attacks a 3-tick or longer startup.`
- **In Minecraft:** It would need a position history per entity. Better Combat instead lets
  the client pick its targets, with optional range checks on the server.
- **Overuse:** Victims get hit behind cover. Only worth it for hitscan PvP guns.

### Interpolation delay
`general` · TR: ara değerleme gecikmesi
- **Meaning:** Other entities are drawn slightly in the past so they move smoothly.
- **Changes:** Explains why a fair 4-tick warning feels like 1 tick online.
- **Prompt:** `Assume the target sees the attacker 100-200 ms late. Add 3 ticks to every telegraph meant for players.`
- **In Minecraft:** Remote entities glide toward the last received position over a few ticks
  (vanilla uses 3 steps for most, verify in your version).
- **Overuse:** Do not fix it with teleport packets every tick; motion gets jerky.

### Broadcast to trackers
`minecraft` · TR: izleyenlere yayın
- **Meaning:** Sending an effect to every player who can see the entity.
- **Changes:** Other players see the attack. Forgetting it is the classic single-player bug.
- **Prompt:** `Send the pose packet to all players tracking the caster, not to the caster. Test with two clients: B must see A's full wind-up.`
- **In Minecraft:** Forge `PacketDistributor.TRACKING_ENTITY`, NeoForge
  `PacketDistributor.sendToPlayersTrackingEntity`, Fabric `PlayerLookup.tracking(entity)`.
- **Overuse:** Never send one packet per particle or per tick. Send the event once.
