# Before / after: game feel

## 1. "Shadow strike" key ability

### Before (AI default)
```java
// client tick
if (STRIKE_KEY.consumeClick()) {
    LocalPlayer p = mc.player;
    for (Entity e : p.level().getEntities(p, p.getBoundingBox().inflate(4)))
        if (e instanceof LivingEntity le) {
            le.hurt(p.damageSources().playerAttack(p), 12);       // client-side damage: does nothing on a server
            le.setDeltaMovement(0, 1.5, 0);                       // balloon launch
        }
    p.sendSystemMessage(Component.literal("§5[Shadow] §dShadow Strike activated!"));
    shakeTicks = 40; shakeStrength = 8f;                          // 2 s of 8° shake
}
```
Works only in single player, hits everything around you instantly, launches
mobs into the sky, spams chat, and shakes the camera for two seconds.

### After
- Client: on press, if the local mirror says ready → PlayerAnimator clip
  `shadow_strike` (arm back 3 ticks), quiet whoosh-in, send `UseAbilityC2S`.
  If not ready → denied click, slot icon jiggles 1 px.
- Server: check cooldown → start timeline (wind-up 3, action 2, recovery 6) →
  broadcast clip to trackers → on action tick, swept box 3 blocks in front,
  `hurt`, `knockback(0.5, dx, dz)`, sweep sound excluding caster, slash sprite.
- Hit-confirm to caster: hit-stop 2 ticks only if it was a crit.
- Cooldown 15 ticks on the player (not the item), shown on the HUD slot; ready click.

## 2. Ground slam knockback

### Before
```java
for (LivingEntity e : targets) {
    e.setDeltaMovement(e.getDeltaMovement().add(0, 2.0, 0));
    e.hurtMarked = true;
}
// and in a tick loop for 20 ticks: e.setDeltaMovement(dir.scale(0.5));
```
Floaty, ignores knockback resistance, mobs glide for a second.

### After
```java
Vec3 c = slamCenter;
for (LivingEntity e : targets) {
    double d = e.position().distanceTo(c);
    if (d > RADIUS || !hasLineOfSight(level, c, e)) continue;
    double s = 0.8 * (1 - d / RADIUS);
    e.hurt(level.damageSources().playerAttack(caster), 8f * (float) (1 - d / RADIUS * 0.5));
    // knockback() direction points from the target toward the source
    e.knockback(s, c.x - e.getX(), c.z - e.getZ());
    e.push(0, 0.15 * (1 - d / RADIUS), 0);   // a little extra lift near the center
    e.hurtMarked = true;
}
```
One impulse, stronger near the center, blocked by walls, respects resistance.

## 3. Camera

### Before
```java
// every hit, every cast
float s = 6f;
event.setYaw(event.getYaw() + (float) Math.sin(t * 2.3) * s);
event.setPitch(event.getPitch() + (float) Math.cos(t * 1.7) * s);
```
Sine-wave wobble, 6°, on everything, ignores the accessibility slider.

### After
`examples/CameraNudge.java`: kick(1.5f) on the slam only, stepped decay
1.5 → 1 → 1 → 0.5 → 0.5 → 0, random sign per step, times
`screenEffectScale`, 0 beyond 8 blocks, a config toggle.

## 4. Dash

### Before
```java
Vec3 look = p.getLookAngle();
p.setPos(p.getX() + look.x * 8, p.getY() + look.y * 8, p.getZ() + look.z * 8);
```
Through walls, into the floor when looking down, fall damage after, rubber-band
or "moved wrongly" on servers.

### After
`examples/DashAbility.java`: input-relative horizontal direction, velocity 1.0
b/t for 4 ticks set on the client, friction slide-out, server checks cooldown and
resets fall distance, temporary step height, FOV +6%.

## 5. Cooldown

### Before
```java
stack.getOrCreateTag().putInt("cooldown", cd--);        // every tick → held item bobs
if (cd > 0) player.displayClientMessage(Component.literal("§cOn cooldown: " + cd / 20.0 + "s"), false);
```

### After
```java
// server, when the ability starts
player.getCooldowns().addCooldown(stack.getItem(), 40);   // white sweep on the item, synced by vanilla
AbilityState.get(player).cooldownEnd = level.getGameTime() + 40;
```
Pressed early: denied click + icon jiggle on the client. Ready: one quiet click.

## 6. Keybinds

### Before
Six abilities on R, G, V, Z, X, C by default, category "key.categories.misc",
no conflict context, firing while a chest is open.

### After
`Use Ability` on G and `Next Ability` on V, the other four unbound, category
`key.categories.<modid>`, `KeyConflictContext.IN_GAME` (Forge/NeoForge) or a
`screen == null` check (Fabric), abilities picked with the cycle key and shown
in one HUD slot strip.
