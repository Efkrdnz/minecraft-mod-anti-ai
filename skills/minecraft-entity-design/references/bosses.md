# Bosses: bars, phases, telegraphs, arenas

For Forge 1.20.1 and NeoForge 1.21.1 the whole fight is a finished kit: `minecraft-boss-kit`. This page is for its look, for other
loaders, and for bosses you build yourself.

## 1. The AI boss

A big model made of random cubes, 500 HP, a purple boss bar, a chat line
"§5The Shadow Lord has awakened!", one attack that deals damage on contact,
a 360-particle ring every few seconds, and a hitbox that gets stuck in the first
tree. Players learn nothing from fighting it.

## 2. Shape

- **One focal point.** Players look at the head (or the core, the eye, the
  lantern). Make it the biggest readable thing, with the weak spot visible.
- **3 or 4 big masses** (head, torso, 2 arms or a tail) plus a few signature
  details. Read it from 30 blocks as a black shape.
- **Scale with intent**: 2-4 blocks tall is already huge in Minecraft (Wither
  3.5, Ravager 2.2, Warden 2.9). Over 5 blocks needs an arena and a reason.
- **Texture density stays 1 texel = 1 px.** Big bosses get a 128x128 or
  256x128 texture because the unwrap is bigger, not to add detail.

## 3. Boss bar

Use the vanilla bar first. It already looks right and players read it at once.

```java
// Mojmap, inside the boss entity (Forge 1.20.1, NeoForge 1.21.1, Fabric with Mojmap)
private final ServerBossEvent bossEvent = new ServerBossEvent(
        getDisplayName(), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_6);

@Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossEvent.addPlayer(p); }
@Override public void stopSeenByPlayer(ServerPlayer p)  { super.stopSeenByPlayer(p);  bossEvent.removePlayer(p); }

@Override protected void customServerAiStep() {
    super.customServerAiStep();
    bossEvent.setProgress(getHealth() / getMaxHealth());
}
```

- **Color = the boss's identity**, not "purple because boss". The seven colors
  are pink, blue, red, green, yellow, purple, white.
- **Notches = phases.** `NOTCHED_6/10/12/20` divide the bar; pick the one whose
  lines land near your phase thresholds, or `PROGRESS` with no phases.
- Fabric Yarn names: `ServerBossBar`, `BossBar.Color`, `BossBar.Style`,
  `onStartedTrackingBy` / `onStoppedTrackingBy`, `mobTick`.
- Custom bar art (only if the mod's GUI style needs it): draw a 182x5 empty and
  filled sprite like vanilla's (see `minecraft-gui-hud`) and swap it in with
  `CustomizeGuiOverlayEvent.BossEventProgress` (Forge 1.20.1 and NeoForge
  1.21.1, cancel and draw your own) or a mixin on `BossHealthOverlay`
  (Fabric: `BossBarHud`).
- Name is plain: "The Bog Warden", not "✦ THE ETERNAL VOID KING ✦"
  (see `minecraft-content-voice`).
- Darken sky / play music / create fog: vanilla flags exist
  (`setDarkenScreen`, `setPlayBossMusic`, `setCreateWorldFog`). Use one at most.

## 4. Phases

- **2-3 phases.** Each one changes something the player can **see and hear**:
  a new attack, a broken shell, a new texture variant, a faster walk cycle, a
  different sound. A boss that only "hits harder" has no phase.
- Switch with a **transition**: 20-40 ticks where the boss is invulnerable and
  plays a roar or collapse animation. Gives the player a breath and a signal.
- Store the phase in a synced data parameter (`SynchedEntityData`) so client
  model, texture and sounds change together.
- Change texture by phase with a second texture or a texture layer, not with a
  color tint.

## 5. Telegraphs

Every attack that can hurt the player has a wind-up they can learn:

| Attack | Wind-up | Telegraph |
|---|---|---|
| Heavy melee swing | 12-20 ticks | arm raised, body leans back, sound cue at start |
| Ground slam | 15-25 ticks | jumps or raises both arms; crack decal on the ground under the target zone |
| Charge | 15-30 ticks | lowers head, paws ground (2-3 dust sprites), roar |
| Ranged volley | 10-20 ticks | mouth or hands open, a few gathering sprite particles at the source |
| Area burst | 20-40 ticks | ground decal or a ring sprite (one particle, drawn ring) growing in 3-4 frames |

- **Telegraph with shape and sound, not color only.** A red tint alone is hard
  to read and fails for colorblind players.
- Ground decals are a flat textured quad or one particle sprite, frame-animated
  (see `examples/grids/slam_telegraph.grid`), not a ring of 100 dust particles.
- After a big attack, a **recovery** of 20-60 ticks where the boss is open.
- Keep the telegraph timing fixed per attack. Random wind-up times feel unfair.

## 6. Arena and hitbox

- Hitbox covers the torso; arms and tails swing outside it like vanilla limbs.
  A boss hitbox wider than ~2 blocks gets stuck in forests and caves: give it a
  built arena, a custom navigation, or make it fly or burrow.
- Do not let the boss break every block (griefing) unless that is its identity;
  respect the `mobGriefing` game rule.
- Leash it to its arena (return home when the player leaves), or players cheese
  it from a pillar.
- Boss should not despawn: `requiresCustomPersistence` / `isPersistenceRequired`.

## 7. Feedback

- **Hit feedback**: vanilla red tint, a heavier hurt sound, sometimes a flinch
  on big hits only. No damage numbers floating unless the mod is built around them.
- **Weak spot**: a part that looks different (exposed core, cracked shell) and
  takes more damage. Show it on the model, do not write it in chat.
- **Death**: 40-200 ticks is fine for a boss (dragon-style). Collapse animation,
  a few sprite-particle bursts with sound, a loot drop or a chest. No 1,000
  particle explosion, no rainbow beams.
- **Music and ambience**: one custom track or `setPlayBossMusic`, plus distinct
  ambient, hurt, death and attack sounds.
- **Advancement** for killing it, written in vanilla voice.
