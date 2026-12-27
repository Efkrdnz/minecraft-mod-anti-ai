# Sources

Checked 27 December 2026. Everything is written in our own words. Tick, pixel and degree values in
the prompt lines are our starting points unless a source is named next to them.

## Animation craft

- Twelve principles, drag, moving hold: https://en.wikipedia.org/wiki/Twelve_basic_principles_of_animation
- The principles applied to games, player response against enemy wind-up: https://www.gamedeveloper.com/production/the-12-principles-of-animation-in-video-games
- Breakdown, favouring, moving hold, overshoot, twinning: https://wiki.engineeredarts.co.uk/Virtual_Robot_-_Animation_Terms_%26_Definitions
- Twinning in pose and in timing: https://www.animatorisland.com/defining-the-art-twinning/
- Line of action, silhouette, counterpose, starting from the hips: https://www.animationmentor.com/?p=39147
- Blending, seamless cycles, settling, center of mass (student notes on Jonathan Cooper's book *Game Anim*, not the book itself): https://yufeizheng.myblog.arts.ac.uk/2021/10/24/thesis-research-week-3-the-five-fundamentals-of-game-animation/
- Walk cycle poses: https://en.wikipedia.org/wiki/Walk_cycle and https://www.adobe.com/uk/creativecloud/animation/discover/animation-walk-cycle.html (only the first was read in full)
- Root motion, additive, blend space, IK, cross-fade, loop: https://mocaponline.com/blogs/mocap-news/game-animation-glossary-terms
- Layers, masks, override against additive: https://docs.unity.com/en-us/engine/6000.7/manual/animation-section/animation-mecanim/animation-animator-controller/animation-state-machines/animation-layers
- Smear and exaggerated frames, dropping anticipation for response: https://gamedeveloper.com/design/5-tips-to-make-your-game-animations-better
- Held poses without interpolation in Guilty Gear Xrd (video subtitles): https://amara.org/subtitles/bDmpkclvfB5I/en/1/download/The%20Animation%20of%20Guilty%20Gear%20Xrd%20%20Dragon%20Ball%20FighterZ.en.dfxp
- Few keyframes plus code (summary of David Rosen's GDC talk): https://gamedeveloper.com/design/video-an-indie-approach-to-procedural-animation
- Turkish names of the principles: https://dergipark.org.tr/tr/download/article-file/5137572 and https://dergipark.org.tr/tr/download/article-file/3433813. The two articles differ, so the entries use the wording that is easiest to understand. Turkish wording for the other terms is ours.

## Minecraft Java

- Vanilla clips and the classes that use them: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/client/animation/class-use/AnimationDefinition.html
- `KeyframeAnimations`: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/client/animation/KeyframeAnimations.html
- Interpolations: https://mappings.dev/1.21.1/net/minecraft/client/animation/AnimationChannel$Interpolations.html
- `HierarchicalModel` 1.20.1 and 1.21.1: https://mappings.dev/1.20.1/net/minecraft/client/model/HierarchicalModel.html, https://mappings.dev/1.21.1/net/minecraft/client/model/HierarchicalModel.html
- `AnimationState` 1.20.1 and 1.21.1: https://mappings.dev/1.20.1/net/minecraft/world/entity/AnimationState.html, https://mappings.dev/1.21.1/net/minecraft/world/entity/AnimationState.html
- `ModelPart`, `AnimationUtils`, `Mth`, `DeltaTracker`, `ChestLidController`, `Slime`, `LocalPlayer`, `LivingEntity`, `WalkAnimationState`: the class pages under https://mappings.dev/1.21.1/
- Yarn names of `animateWalk`: https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/render/entity/model/SinglePartEntityModel.html
- Fabric entity tutorial (newer versions, baked definitions, render states): https://docs.fabricmc.net/develop/entities/first-entity
- Block entity renderer and partial tick: https://docs.minecraftforge.net/en/1.20.x/blockentities/ber/
- `.mcmeta` animation: https://docs.neoforged.net/docs/1.21.1/resources/client/textures
- Display entities: https://minecraft.wiki/w/Item_display, https://minecraft.wiki/w/Template:Nbt_inherit/display_entity/template, https://docs.papermc.io/paper/dev/display-entities
- Hand transform and arm pose: https://forge.gemwire.uk/wiki/Custom_Item_Animations, https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.20.6-neoforge/net/neoforged/neoforge/client/extensions/common/IClientItemExtensions.html, https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/client/model/HumanoidModel.ArmPose.html
- Extending enums on NeoForge: https://docs.neoforged.net/docs/advanced/extensibleenums
- Re-equip: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/neoforged/neoforge/common/extensions/IItemExtension.html, `FabricItem` in https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.1/fabric-item-api-v1/src/main/java/net/fabricmc/fabric/api/item/v1/FabricItem.java and the same file on branch 1.20.1
- Interaction results and the arm swing: https://docs.neoforged.net/docs/1.21.1/items/interactionpipeline
- 6-tick swing: https://modrinth.com/datapack/five-duration-swing
- MCreator entity animations: https://mcreator.net/wiki/entity-model-animations

## Libraries and tools

- GeckoLib 4 controller: https://github.com/bernie-g/geckolib/wiki/The-Animation-Controller-(Geckolib4)
- GeckoLib 4 triggers, keyframe events, Molang, changes: https://github.com/bernie-g/geckolib/wiki/Triggerable-Animations-(Geckolib4), https://github.com/bernie-g/geckolib/wiki/Keyframe-Triggers-(Geckolib4), https://github.com/bernie-g/geckolib/wiki/Molang-(Geckolib4), https://github.com/bernie-g/geckolib/wiki/Geckolib-4-Changes
- GeckoLib 4 source, branch 1.21.1 (`AnimationController`, `AnimationProcessor`, `EasingType`, `RawAnimation`, `DefaultAnimations`, `GeoAnimatable`, `GeoModel`, `GeoEntity`): https://github.com/bernie-g/geckolib/tree/1.21.1
- GeckoLib 5 controller (`additiveAnimations`): https://wiki.geckolib.com/docs/geckolib5/concepts/animation/controller/overview
- PlayerAnimator readme and source (`FirstPersonMode`, `ModifierLayer`, `AbstractFadeModifier`, `Ease`), branch dev: https://github.com/KosmX/minecraftPlayerAnimator
- Player Animation Library: https://modrinth.com/mod/player-animation-library, https://docs.zigythebird.com/pal/gettingstarted/how_to_play_animations, https://docs.zigythebird.com/pal/gettingstarted/how_to_port_from_player_animator, https://docs.zigythebird.com/pal/features/modifiers
- Better Combat's attack animation guide: https://github.com/ZsoltMolnarrr/BetterCombat/blob/1.20.4/animations/README.md
- How the Fresh Animations author works: https://blog.curseforge.com/10-questions-with-freshlx/
- Blockbench format features, expressions, release 3.7: https://www.blockbench.net/wiki/blockbench/formats, https://blockbench.net/wiki/guides/animation-expressions/, https://github.com/JannisX11/blockbench/releases/tag/v3.7.0
- Blockbench interpolation modes (third-party format notes): https://gist.github.com/mgerhardy/48adb8a9ccaa2079779ac38a4324fa8e
- Bedrock animation files: https://bedrock.dev/docs/stable/Animations.md, https://bedrock.dev/docs/stable/Schemas.md, https://learn.microsoft.com/en-us/minecraft/creator/documents/animations/animationcontroller

## Not confirmed (verify)

Nothing in this skill was run in the game. These points come from general knowledge or from a method name:

1. Two vanilla Java clips on one bone add up. The method is called `offsetRotation`; its body was not readable.
2. A vanilla clip that does not loop stays on its last keyframe until `stop()`. So the text only says that Blockbench lists no hold-on-last for that format.
3. Haste and Mining Fatigue change the swing length.
4. Vanilla has no cross-fade: no method for it was found, which is not proof.
5. The GeckoLib 4 behaviour was read on branch 1.21.1. The wiki covers GeckoLib 4 as a whole, but the 1.20.1 source could not be opened. Its class packages differ.
6. PlayerAnimator's current source reads both `player_animations` and `player_animation`. From which version is unknown, so use `player_animation` on 1.20.1 and 1.21.1.
7. PlayerAnimator has no sound or particle keyframe handler: none was found, also not in its source.
8. The stride length formula is plain geometry for a straight leg. It has not been compared with a vanilla mob.
9. A step faked with two keys 0.01 s apart in vanilla Java.
10. Display entity interpolation runs at constant speed. The sources give only its length in ticks.
