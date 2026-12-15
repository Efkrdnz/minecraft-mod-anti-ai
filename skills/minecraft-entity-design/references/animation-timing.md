# Animation timing: weight, not wobble

20 ticks = 1 second. Times below are starting points; tune in game next to
vanilla mobs of the same size.

## 1. Why AI animations feel wrong

- **Statue slide**: no walk animation, the model glides.
- **Floaty**: the whole body bobs on a sine wave, every bone has smooth
  easing, nothing touches the ground.
- **Treadmill legs**: a fixed walk loop that plays at full speed while the mob
  stands still or sprints.
- **Damage before the swing**: the attack animation starts on the same tick
  the target takes damage.
- **Everything at once**: idle, walk and attack layered with no priority, arms
  twitching between two poses.

## 2. Timing table

| Animation | Normal mob | Big mob / boss | Notes |
|---|---|---|---|
| Idle loop | 40-80 ticks | 60-120 ticks | breathing: 0.5-1 px body/head rise, small head turn or ear flick at random times |
| Walk cycle | 20-30 ticks | 30-50 ticks | must follow movement speed (see below) |
| Run cycle | 12-20 ticks | 20-30 ticks | longer stride, body leans forward 5-10 degrees |
| Melee wind-up | 4-8 ticks | 10-25 ticks | arm/head pulls back, body leans away |
| Hit frame | 1-3 ticks | 2-4 ticks | fastest part; damage applies here |
| Recovery | 4-10 ticks | 10-30 ticks | the window where the player punishes |
| Hurt | engine does it | engine + optional flinch 4-6 ticks | vanilla red tint via `hurtTime` |
| Death | 20 ticks tip-over | custom, 40-200 ticks | vanilla rotates the body 90 degrees then poofs |

## 3. Walk driven by movement

Vanilla legs swing from the entity's walk animation state, so they slow down,
stop and speed up with the mob:

```java
// Mojmap, inside setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, ...)
float swing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
this.rightLeg.xRot = swing;
this.leftLeg.xRot = -swing;
```

`limbSwing` / `limbSwingAmount` come from `entity.walkAnimation` (1.20+). That
`cos` is fine: it is driven by distance walked, not by time. What is not fine is
`Mth.sin(ageInTicks * 0.1F)` applied to the whole body.

- Vanilla keyframe models: `this.animateWalk(WALK_ANIMATION, limbSwing,
  limbSwingAmount, maxSpeed, scale)` plays the walk definition by distance.
- GeckoLib: choose walk only when `state.isMoving()`, and scale playback by
  speed: `state.getController().setAnimationSpeed(...)` from the entity's
  current horizontal speed, clamped (e.g. 0.6-1.6).

## 4. Keyframe rules

- **Contact poses first**: foot down, foot passing, foot up. Then in-betweens.
- **Linear or step interpolation** for most keys; ease only the wind-up (ease-in)
  and the recovery (ease-out). Catmull-Rom on everything = floaty.
- **Snappy hit**: wind-up long, strike 1-3 ticks, overshoot 5-15 degrees, settle.
- **Follow-through on loose parts** (tail, ears, antenna, hanging lantern) lags
  the body by 2-4 ticks. That single trick removes most stiffness.
- **Big mobs move less and slower**, small mobs twitch more. Do not give a
  golem-sized boss the timing of a chicken.
- **Rotation in whole degrees**, translations in whole or half pixels. Huge
  rotations (over 90 degrees) on limbs only for special moves.
- **Keep feet on the ground**: body rise in walk is 0.5-1 px, not 3.

## 5. Server sync: damage on the hit frame

The client animates, the server deals damage. Start the attack on the server,
send the state to the client, and apply damage after the wind-up:

```java
// Mojmap, in the mob
private int attackTimer = 0;                 // counts down on the server
private static final int WINDUP = 8;         // ticks before the hit frame

public void startAttack() {                  // called from the attack goal
    attackTimer = WINDUP + 6;                // wind-up + recovery
    level().broadcastEntityEvent(this, (byte) 4); // vanilla-style "attack" event to clients
}

@Override public void aiStep() {
    super.aiStep();
    if (!level().isClientSide && attackTimer > 0) {
        attackTimer--;
        if (attackTimer == 6 && getTarget() != null && distanceToSqr(getTarget()) < 9) {
            doHurtTarget(getTarget());       // the hit frame
        }
    }
}

@Override public void handleEntityEvent(byte id) {
    if (id == 4) attackAnimationState.start(tickCount); // client starts the animation
    else super.handleEntityEvent(id);
}
```

GeckoLib does the same with triggerable animations: register
`controller.triggerableAnim("attack", ATTACK)` and call
`triggerAnim("main", "attack")` on the server; still delay the damage.

## 6. Vanilla keyframe animations (no library)

Since 1.19.3 vanilla has keyframe animations (Warden, Frog, Camel, Sniffer,
Breeze use them):
- Entity: `public final AnimationState idleState = new AnimationState();`
  started/stopped on the client (`idleState.startIfStopped(tickCount)`).
- Model: extend `HierarchicalModel` (Mojmap, 1.20.1 and 1.21.1), define
  `AnimationDefinition` constants with `KeyframeAnimations`, and in `setupAnim`
  call `this.animate(entity.idleState, IDLE, ageInTicks)`.
- Blockbench can export these with the "Animation to Java Converter" plugin.
- Yarn (Fabric default mappings): `SinglePartEntityModel`, `Animation`,
  `AnimationState`, `updateAnimation(...)`.

Use vanilla keyframes when the mob has 1-4 animations and you want no
dependency. Use GeckoLib when there are many animations, layered controllers or
an artist already works in its Blockbench plugin.

## 7. Hurt and death

- Keep vanilla's **red hurt overlay** (`OverlayTexture`, driven by `hurtTime`).
  Do not draw your own red flash or white flash on top.
- Optional flinch: 4-6 tick head or body jerk away from the hit, only on mobs
  where it helps readability (bosses, big mobs).
- Hurt **sound** with pitch `0.8F + random * 0.4F`, like vanilla. Never silent.
- Death: vanilla tips the body over 20 ticks (`deathTime`) and then spawns poof
  particles. A custom death is fine for bosses (collapse, crumble into a few
  sprite particles, drop an item), but keep it under ~5 seconds for normal
  mobs and do not spawn hundreds of particles.
