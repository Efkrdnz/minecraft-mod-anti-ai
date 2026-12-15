# Before / after: a swamp mob

Request: "add a scary swamp monster, and a boss version".

## Before (typical AI output)

```java
// model: realistic, tiny details, odd sizes
PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
        .texOffs(0, 0).addBox(-2.5F, -5F, -2.5F, 5, 5, 5), PartPose.offset(0, -18, 0));   // tiny head
PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
        .texOffs(40, 0).addBox(-0.5F, 0, -0.5F, 1, 22, 1), PartPose.offset(5, -14, 0));    // 1 px arm, 22 long
for (int i = 0; i < 24; i++) {                                                         // 24 random spikes
    root.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(60, i)
            .addBox(0, 0, 0, 0.5F, 2, 0.5F), PartPose.rotation(i * 0.26F, 0, i * 0.4F));
}
return LayerDefinition.create(mesh, 256, 256);                                         // "HD" texture

// animation: everything bobs, always
body.y = Mth.sin(ageInTicks * 0.15F) * 3F;
armL.xRot = Mth.sin(ageInTicks * 0.3F);                                                // ignores walking

// "glowing eyes" with a pulsing shader + chat message on spawn
player.sendSystemMessage(Component.literal("§5§lThe Swamp Horror has risen!"));
```

Texture: a 256x256 painted swamp skin with 900 colors, red glowing eyes, black
outline. Spawn egg `0x000000, 0xFF0000`. Boss = same model at scale 3 with 600
HP, purple boss bar, damage on contact.

## After (hand-made approach)

Plan in 5 lines:
1. Lives in swamps, at night, near water.
2. Zombie height but hunched: 26 px tall, wide head (8x8x8), arms 4x14x4 that
   hang low, short legs 4x8x4. Hitbox 0.8 x 1.2.
3. Silhouette: big head with a crooked 1x3 px horn on one side, a lily pad
   draped on the head (overlay, inflate 0.25).
4. Ramps: muted olive skin, peat brown mud; accent: two sickly yellow 1 px eyes.
5. Moves: slow shuffle (walk cycle 28 ticks), lunging swipe (8 tick wind-up).

```java
PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
        .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)                 // vanilla head size
        .texOffs(32, 0).addBox(2, -11, -1, 1, 3, 1),              // one crooked horn, asymmetric
        PartPose.offsetAndRotation(0, -14, -2, 0.2F, 0, 0));        // hunched forward
PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
        .texOffs(40, 16).addBox(-3, -2, -2, 4, 14, 4), PartPose.offset(-5, -12, 0));
return LayerDefinition.create(mesh, 64, 64);                      // fits the unwrap, 1 texel = 1 px

// setupAnim: legs follow distance walked, arms hang and sway a little
float swing = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
rightLeg.xRot = swing;  leftLeg.xRot = -swing;
rightArm.xRot = -0.3F - swing * 0.5F;  leftArm.xRot = -0.3F + swing * 0.5F;
animate(entity.attackState, ATTACK, ageInTicks);                  // keyframed swipe, damage on tick 8
```

- Head texture: `grids/bog_lurker_head.grid` (32x16 box UV unwrap, 9 colors).
- Eyes layer: `grids/bog_lurker_eyes.grid`, only the 2 eye pixels, so they
  read at night like a spider's. Not a shader, no pulse.
- Sounds: wet gurgle ambient, squelch hurt (pitch 0.8-1.2), long bubbling death.
- Spawn egg: base olive `#4a5a2c`, spots sickly yellow `#c9b84a`
  (candidates compared in `grids/spawn_egg_swatch.grid`).
- No chat message. Players notice it by the sound and the two eyes in the dark.

Boss version, "The Bog Warden":
- New model, not a scaled copy: 3 blocks tall, huge head with a mouth that opens
  as the weak spot, roots hanging from the arms, mud shell on the back.
- Green boss bar, `NOTCHED_6`, phase change at 50%: the mud shell breaks
  (texture layer swap, 30 tick roar, invulnerable).
- Attacks: slam (20 tick wind-up, crack decal from `grids/slam_telegraph.grid`
  under the target), mud spit (12 tick wind-up, mouth opens), summon 2 small
  lurkers in phase 2.
- Arena: a sunken swamp hut it never leaves; returns home if players run.
