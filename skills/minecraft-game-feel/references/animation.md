# Player and item animation

An ability out of a player who stands still holding the item still is the most
common "no one animated this" tell. Pick the cheapest tool that gives the body
the three phases (wind-up, action, recovery).

| Need | Tool | Cost |
|---|---|---|
| hold the item like a bow/spear/shield while charging | vanilla `UseAnim` on the item | tiny |
| custom arm pose while holding the item (both arms up, aiming) | arm pose (Forge/NeoForge `IClientItemExtensions#getArmPose`, Fabric mixin) | small |
| swing on cast | `player.swing(hand, true)` | tiny |
| first-person hand motion for one item | `applyForgeHandTransform` (Forge/NeoForge), mixin on Fabric | small |
| whole-body clip (slash spin, slam, kick, cast pose) | PlayerAnimator library | medium |
| animated item or armor model (gauntlet opening, blade extending) | GeckoLib `GeoItem` / `GeoArmor` | medium |
| fully custom player body | GeckoLib replaced player renderer | large; avoid unless it is the mod's point |

## 1. Vanilla first: UseAnim, swing, arm poses

- `Item#getUseAnimation` returns `UseAnim.BOW`, `SPEAR`, `BLOCK`, `CROSSBOW`,
  `SPYGLASS`, `TOOT_HORN`, `BRUSH`, `EAT`, `DRINK` or `NONE` (Yarn `UseAction`;
  renamed `ItemUseAnimation` in 1.21.2+). With `getUseDuration` and
  `startUsingItem` you also get: slowed walking while charging (vanilla 20%),
  release on button up (`releaseUsing`), and the animation for other players,
  all synced by vanilla. **For a charge ability bound to an item, this is the best
  base.** `SPEAR` reads as "about to throw", `BOW` as "drawing", `BLOCK` as
  "bracing", `TOOT_HORN` as "channeling at the mouth".
- `player.swing(InteractionHand.MAIN_HAND, true)` on the server plays the swing for
  everyone including the caster. On the client, `swing(hand)` plays it locally
  (prediction). Swing length is 6 ticks; keep your action tick inside it.
- Forge 1.20.1 / NeoForge 1.21.1: `IClientItemExtensions#getArmPose` can return
  a custom `HumanoidModel.ArmPose` made with `ArmPose.create(name, twoHanded,
  transformer)` (Forge enum extension; on NeoForge 1.21.1 enum extension moved to
  `enumextensions.json`; check your version). Fabric: mixin into
  `PlayerRenderer#getArmPose` (Yarn `PlayerEntityRenderer#getArmPose`).

### Stop the held item bobbing
If ability state (cooldown, charge, mana) lives in the item's NBT (1.20.1) or
data components (1.21.1) and changes every tick, the held item replays the
re-equip animation and bobs. It screams "unfinished". Fix:
- Keep timers on the player (capability / attachment / server-side map), not the item.
- Use vanilla `player.getCooldowns().addCooldown(item, ticks)` for cooldowns
  (Yarn `getItemCooldownManager().set`): it also draws the white sweep over the item.
- If the item must change, override `shouldCauseReequipAnimation` (Forge/NeoForge
  `IItemExtension`) or `allowComponentsUpdateAnimation` (Fabric `FabricItem`, 1.20.5+)
  to return false unless the item itself changed.

## 2. PlayerAnimator (whole-body clips)

KosmX's `player-animation-lib` animates the vanilla player model in first and third
person, on Forge, NeoForge and Fabric. Clips are made in Blockbench with the
player-animation (Emotecraft) format and saved to
`assets/<modid>/player_animation/<name>.json`. Check the exact artifact and
version for your loader and MC version on its Maven/Modrinth page; API package
names below are from the 1.0.x/2.0 line, check them in your workspace.

```java
// client setup: one layer per mod, priority above vanilla
PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
    LAYER_ID, 42, player -> new ModifierLayer<>());

// play a clip on any AbstractClientPlayer (yourself or another player)
static void play(AbstractClientPlayer player, ResourceLocation clipId) {
    var layer = (ModifierLayer<IAnimation>)
        PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER_ID);
    if (layer == null) return;
    KeyframeAnimation clip = PlayerAnimationRegistry.getAnimation(clipId);
    if (clip == null) return;
    var anim = new KeyframeAnimationPlayer(clip);
    // first person: show the arms of the third-person animation
    anim.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
    layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(2, Ease.OUTQUAD), anim);
}
```

Making the clip feel right:
- Author it **on the same tick grid** as the ability (Blockbench timeline at
  20 fps). Wind-up keyframes at the ticks of `examples/ability-timelines.md`.
- Wind-up: move *opposite* to the strike (pull the arm back, crouch before a leap).
- Action: 1-2 ticks, the biggest pose change in the clip, with **linear or
  ease-out** interpolation. Ease-in on a strike reads as slow motion.
- Hold the strike pose 1-3 ticks (this is where hit-stop pauses), then ease back
  over the recovery ticks.
- Fade in 2 ticks, fade out 3-4. Body easing is fine here; sprites still step by frames.
- Keep the feet planted unless the ability moves the player; sliding feet look wrong.
- Rotate the torso and head, not only the arms. Arms-only clips look like a puppet.
- One clip per ability, ≤ 1.5 s. Idle loops while an ability is active (channel)
  should be subtle: 2-3° of motion, not a dance.

Multiplayer: PlayerAnimator is client-side. Other players see a clip only if the
server sends a packet to everyone tracking the caster and each client calls
`play(otherPlayer, clip)`. Look the player up by entity id:
`Minecraft.getInstance().level.getEntity(id) instanceof AbstractClientPlayer p`.

## 3. GeckoLib (items and armor)

Use GeckoLib when the **item** or **armor** has moving parts: a gauntlet whose
plates open on charge, a blade that extends on the action tick, a staff whose head
spins up. Trigger its animations from the same ability phases:
`triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "controller", "charge")`
on the server, which syncs to clients. Rules:
- Keep model pixel density at 16 px per block and the texture palette small
  (`minecraft-pixel-art`); GeckoLib does not excuse smooth gradients.
- Animate at 20 fps keyframes; avoid continuous spinning parts at idle.
- Do not use GeckoLib to replace the player body for one ability. Use PlayerAnimator.

## 4. First person

- First person is what the caster sees 100% of the time. Test there first.
- The hand should do the wind-up too: a short pull-back via
  `IClientItemExtensions#applyForgeHandTransform(poseStack, player, arm, stack,
  partialTick, equipProcess, swingProcess)` (Forge 1.20.1 / NeoForge 1.21.1, return
  true when you handled it) or a mixin into `ItemInHandRenderer#renderArmWithItem`
  (Yarn `HeldItemRenderer#renderFirstPersonItem`) on Fabric.
- Move the hand a few pixels (0.05-0.15 units), rotate ≤ 30°. Huge first-person
  motion covers the screen and causes motion sickness.
- Interpolate with `partialTick` here (it is a body motion, not a sprite).

## 5. Mobs and summons

Mobs follow the same three phases. A boss that deals damage the tick its attack
goal starts has no wind-up. Pattern: goal sets `attackTick = 10`, syncs a
"winding up" flag via `SynchedEntityData` so the client plays the pose, damage
lands when `attackTick` hits the action tick, then a recovery delay before the
goal can restart. Vanilla's iron golem (`attackAnimationTick` 10) and ravager
are good references.
