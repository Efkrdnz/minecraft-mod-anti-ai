# Verified facts (fact-check pass, 2026-12-15)

Checked against official or primary sources: Fabric API source on GitHub, NeoForge and
Forge source/javadocs, Mojang-mapped declarations on mappings.dev, Yarn javadocs,
Minecraft Wiki, Fabric/NeoForge docs, GeckoLib wiki and Modrinth/CurseForge, the
Wispforest Accessories docs, and the Curios and Trinkets source.

Result key: **confirmed** = source matches the file; **corrected** = file was wrong and
has been edited; **unconfirmed** = no source could be reached, file keeps its "verify" note.

Paths are relative to `skills/`.

## Checked claims

| # | Claim | File | Result | Source |
|---|---|---|---|---|
| 1 | Humanoid head 8x8x8, body 8x12x4, arms/legs 4x12x4, slim arms 3 px, outer skin layer +0.5 (head +1 total) | minecraft-entity-design/references/proportions-and-texels.md, minecraft-armor-wearables/SKILL.md | confirmed | https://minecraft.wiki/w/Skin |
| 2 | Hitboxes: zombie 0.6x1.95, creeper 0.6x1.7, enderman 0.6x2.9, pig 0.9x0.9, cow 0.9x1.4, chicken 0.4x0.7, spider 1.4x0.9, iron golem 1.4x2.7 | minecraft-entity-design/references/proportions-and-texels.md | confirmed | https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Entity_metadata |
| 3 | "Zombie / player" share hitbox 0.6x1.95 | minecraft-entity-design/references/proportions-and-texels.md | corrected (player is 0.6x1.8) | https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Entity_metadata |
| 4 | 1.21.2+ worn-armor textures at `textures/entity/equipment/humanoid/` and `humanoid_leggings/`, equipment JSON in `assets/<ns>/equipment/` | minecraft-armor-wearables/references/loader-notes.md | confirmed | https://docs.fabricmc.net/1.21.10/develop/items/custom-armor |
| 5 | GeckoLib 4.x for Forge 1.20.1 (4.7.4 exists) | minecraft-entity-design/references/loader-apis.md, minecraft-armor-wearables/references/loader-notes.md | confirmed | https://www.curseforge.com/minecraft/mc-mods/geckolib/files/6920925 |
| 6 | GeckoLib 4.x for NeoForge 1.21.1 (4.8.1 exists) | same | confirmed | https://modrinth.com/mod/geckolib/version/5TEe2zHc |
| 7 | GeckoLib 5 targets newer MC (first build 5.0-alpha1 for 1.21.5) | minecraft-entity-design/references/loader-apis.md | confirmed | https://modrinth.com/mod/geckolib/version/5.0-alpha1 |
| 8 | Artifact `software.bernie.geckolib:geckolib-<loader>-<mc>`, Maven `https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/` | minecraft-entity-design/references/loader-apis.md | confirmed | https://github.com/bernie-g/geckolib/wiki/Installation-(Geckolib4) |
| 9 | Fabric `ServerLivingEntityEvents.AFTER_DEATH` `(LivingEntity, DamageSource)` | minecraft-ability-vfx/references/effect-archetypes.md | confirmed (verify note removed, signature added) | https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.1/fabric-entity-events-v1/src/main/java/net/fabricmc/fabric/api/entity/event/v1/ServerLivingEntityEvents.java |
| 10 | Fabric `LivingEntityFeatureRendererRegistrationCallback` (1.21.1) | minecraft-ability-vfx/references/effect-archetypes.md, minecraft-armor-wearables/references/loader-notes.md | confirmed | https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.1/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/LivingEntityFeatureRendererRegistrationCallback.java |
| 11 | Fabric `ArmorRenderer.register(renderer, items...)`, `ArmorRenderer.renderPart` (1.21.1) | minecraft-armor-wearables/references/loader-notes.md | confirmed | https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.1/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/ArmorRenderer.java |
| 12 | Fabric `WorldRenderContext` has `matrixStack()`, `camera()`, `consumers()`, `tickCounter()` (1.21.1) | minecraft-ability-vfx/references/effect-archetypes.md, minecraft-hud-patterns/references/loader-code.md | confirmed | https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.1/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/WorldRenderContext.java |
| 13 | `Camera#setup` = Yarn `Camera#update`; `getPosition` = Yarn `getPos`; `rotation()` = Yarn `getRotation()` | minecraft-ability-vfx/references/motion-and-timing.md, minecraft-hud-patterns/references/loader-code.md | confirmed (verify note removed) | https://mappings.dev/1.21.1/net/minecraft/client/Camera.html |
| 14 | "Forge 1.20.1 also has `ViewportEvent.ComputeFov`" (implying NeoForge doesn't) | minecraft-ability-vfx/references/motion-and-timing.md | corrected (NeoForge 1.21.1 has it too) | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/neoforged/neoforge/client/event/viewportevent |
| 15 | Accessories: "renderers register through its own registry (check class names)" | minecraft-armor-wearables/references/loader-notes.md | corrected (now names `AccessoryRenderer`, `AccessoriesRendererRegistry`, `DefaultAccessoryRenderer`, `transformToModelPart`/`transformToFace`) | https://docs.wispforest.io/accessories/developer/rendering_api |
| 16 | Accessories loaders "Fabric and NeoForge, 1.20.1+"; compat with Curios/Trinkets | minecraft-armor-wearables/references/loader-notes.md | corrected (Forge builds also listed; compat comes from the separate Accessories Compatibility Layer mod) | https://modrinth.com/mod/accessories |
| 17 | Curios `ICurioRenderer` helpers `followBodyRotations`, `translateIfSneaking`, `rotateIfSneaking` (1.20.x) | minecraft-armor-wearables/references/loader-notes.md | confirmed | https://raw.githubusercontent.com/TheIllusiveC4/Curios/1.20.x/src/main/java/top/theillusivec4/curios/api/client/ICurioRenderer.java |
| 18 | Curios 9.x on NeoForge 1.21.1 | minecraft-armor-wearables/references/loader-notes.md | confirmed | https://modrinth.com/mod/curios/version/9.4.0+1.21.1 |
| 19 | Trinkets `TrinketRendererRegistry.registerRenderer(Item, TrinketRenderer)`; helpers `followBodyRotations`, `translateToFace`, `translateToChest`, `translateToRightArm` | minecraft-armor-wearables/references/loader-notes.md | confirmed | https://raw.githubusercontent.com/emilyploszaj/trinkets/main/src/main/java/dev/emi/trinkets/api/client/TrinketRenderer.java |
| 20 | Sound field `BREEZE_WIND_BURST` (1.21) | minecraft-ability-vfx/references/particle-recipes.md, minecraft-vfx-style-kits/references/anime-abilities.md, minecraft-ability-vfx/references/effect-archetypes.md | corrected: the field is `BREEZE_WIND_CHARGE_BURST`, type `Holder.Reference<SoundEvent>` (id `entity.breeze.wind_burst`) | https://mappings.dev/1.21.1/net/minecraft/sounds/SoundEvents.html |
| 21 | `GENERIC_EXPLODE` is a Holder in 1.21.x | minecraft-ability-vfx (examples/before-after.md, effect-archetypes.md, vfx-by-style.md) | confirmed (`RegistryEntry.Reference` in Yarn 1.21.1) | https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/registry/entry/class-use/RegistryEntry.Reference.html |
| 22 | `NOTE_BLOCK_*` and `AMBIENT_CAVE` are Holders | minecraft-ability-vfx/references/vfx-by-style.md | confirmed (1.21.1) | same as #21 |
| 23 | `ARMOR_EQUIP_*` are `Holder<SoundEvent>` | minecraft-ability-vfx/references/vfx-by-style.md | confirmed (`ARMOR_EQUIP_IRON`, 1.21.1) | https://mappings.dev/1.21.1/net/minecraft/sounds/SoundEvents.html |
| 24 | `AMETHYST_BLOCK_RESONATE` exists, 1.20+ | minecraft-ability-vfx/references/vfx-by-style.md | confirmed (plain `SoundEvent` in 1.21.1; resonance added in 1.20) | https://mappings.dev/1.21.1/net/minecraft/sounds/SoundEvents.html, https://minecraft.wiki/w/Amethyst_block |
| 25 | Dark `0x7F000000` cooldown fill "matches the vanilla item cooldown look" | minecraft-gui-hud/examples/before-after.md | corrected (same shape; vanilla color is white `0x7FFFFFFF`, as the other files already say) | see unconfirmed list (#U2) |
| 26 | `blitSprite(id, x, y, w, h)` and `blitSprite(id, texW, texH, u, v, x, y, w, h)` in 1.20.2-1.21.1; Yarn `drawGuiTexture` | minecraft-gui-hud/references/loader-apis.md, minecraft-container-screens, minecraft-hud-patterns | confirmed | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/minecraft/client/gui/guigraphics, https://mappings.dev/1.20.2/net/minecraft/client/gui/GuiGraphics.html |
| 27 | 1.21.2-1.21.5: `blitSprite(RenderType::guiTextured, id, ...)` (Function first) | minecraft-gui-hud/references/loader-apis.md | confirmed (1.21.4) | https://mappings.dev/1.21.4/net/minecraft/client/gui/GuiGraphics.html |
| 28 | 1.21.6+: `blitSprite(RenderPipelines.GUI_TEXTURED, id, ...)` | minecraft-gui-hud/references/loader-apis.md | confirmed | https://mappings.dev/1.21.6/net/minecraft/client/gui/GuiGraphics.html |
| 29 | `blitNineSliced(TEX, x, y, w, h, sliceSize, uWidth, vHeight, uOffset, vOffset)` + 4-side overload, 1.20.1 | minecraft-gui-hud/references/loader-apis.md, minecraft-art-styles/styles/*.md | confirmed | https://mappings.dev/1.20.1/net/minecraft/client/gui/GuiGraphics.html |
| 30 | `blitNineSliced` available in "1.20.x" | minecraft-gui-hud/references/loader-apis.md | corrected (removed in 1.20.2) | https://mappings.dev/1.20.2/net/minecraft/client/gui/GuiGraphics.html |
| 31 | Sprite `.mcmeta` `{"gui":{"scaling":{"type":"nine_slice","width","height","border"}}}`, border int or `{left,top,right,bottom}`, `tile` type | minecraft-gui-hud/references/loader-apis.md, minecraft-art-styles/styles/*.md | confirmed | https://docs.neoforged.net/docs/1.21.3/resources/client/textures |
| 32 | NeoForge 1.21.1 `RegisterGuiLayersEvent.registerAbove(ResourceLocation, ResourceLocation, LayeredDraw.Layer)` | minecraft-gui-hud, minecraft-hud-patterns, minecraft-ability-vfx | confirmed | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/neoforged/neoforge/client/event/registerguilayersevent |
| 33 | `VanillaGuiLayers.CAMERA_OVERLAYS`, `FOOD_LEVEL`; XP bar drawn before the health/food stacks | same | confirmed (field list from the 1.20.6 NeoForge javadoc) | https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.20.6-neoforge/net/neoforged/neoforge/client/gui/VanillaGuiLayers.html |
| 34 | NeoForge `Gui` has public `leftHeight` / `rightHeight` | minecraft-gui-hud, minecraft-hud-patterns | confirmed | https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/patches/net/minecraft/client/gui/Gui.java.patch |
| 35 | Forge 1.20.1 `RegisterGuiOverlaysEvent.registerAbove(ResourceLocation, String, IGuiOverlay)`; `VanillaGuiOverlay.FROSTBITE` / `FOOD_LEVEL`; health stacks before `EXPERIENCE_BAR` | minecraft-gui-hud, minecraft-hud-patterns, minecraft-ability-vfx | confirmed | https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/client/event/RegisterGuiOverlaysEvent.java, .../VanillaGuiOverlay.java |
| 36 | `ForgeGui.leftHeight/rightHeight`, `shouldDrawSurvivalElements()`, `getMinecraft()` | minecraft-gui-hud, minecraft-hud-patterns | confirmed | https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/client/gui/overlay/ForgeGui.java |
| 37 | Fabric `HudRenderCallback`: 1.21.1 `(DrawContext, RenderTickCounter)`, 1.20.1 `(DrawContext, float tickDelta)` | minecraft-gui-hud, minecraft-hud-patterns | confirmed | https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.1/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/HudRenderCallback.java |
| 38 | Fabric 1.21.6+ `HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, id, element)` | minecraft-gui-hud, minecraft-ability-vfx | confirmed | https://raw.githubusercontent.com/FabricMC/fabric-api/1.21.6/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/hud/HudElementRegistry.java |
| 39 | `HudRenderCallback` usable up to 1.21.5, deprecated only in 1.21.6 | minecraft-gui-hud/references/loader-apis.md | corrected (added: deprecated since Fabric API 0.116; 1.21.4-1.21.5 use `HudLayerRegistrationCallback` with `IdentifiedLayer`, bars share `HOTBAR_AND_BARS`) | https://docs.fabricmc.net/1.21.4/develop/rendering/hud |
| 40 | Overlay `blit(TEX, 0, 0, -90, 0f, 0f, w, h, w, h)` overload in 1.21.1; private `Gui#renderCameraOverlays` | minecraft-gui-hud/references/hud-patterns.md | confirmed (verify notes removed) | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/minecraft/client/gui/guigraphics, https://mappings.dev/1.21.1/net/minecraft/client/gui/Gui.html |
| 41 | `CustomizeGuiOverlayEvent.BossEventProgress` `getX/getY/getIncrement/setIncrement/getGuiGraphics` | minecraft-gui-hud/references/hud-patterns.md | confirmed | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/neoforged/neoforge/client/event/customizeguioverlayevent.bosseventprogress |
| 42 | Private boss-bar draw method name | minecraft-gui-hud/references/hud-patterns.md | confirmed and filled in (`drawBar`, Yarn `renderBossBar`) | https://mappings.dev/1.21.1/net/minecraft/client/gui/components/BossHealthOverlay.html |
| 43 | `IClientMobEffectExtensions.renderGuiIcon` / `isVisibleInGui` | minecraft-gui-hud/references/hud-patterns.md | confirmed | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/neoforged/neoforge/client/extensions/common/iclientmobeffectextensions |
| 44 | 1.21.2+ `Toast.update(ToastManager, long)` and `render(GuiGraphics, Font, long)` | minecraft-gui-hud/references/hud-patterns.md | confirmed (1.21.4) | https://mappings.dev/1.21.4/net/minecraft/client/gui/components/toasts/Toast.html |
| 45 | `ClientTooltipComponent.getHeight(Font)` 1.21.2+ (1.21.1 `getHeight()`) | minecraft-gui-hud/references/hud-patterns.md | confirmed (1.21.3 / 1.21.1) | https://mappings.dev/1.21.3/net/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent.html |
| 46 | `getDebugOverlay().showDebugScreen()` | minecraft-gui-hud/references/hud-patterns.md | confirmed | https://mappings.dev/1.21.1/net/minecraft/client/gui/components/DebugScreenOverlay.html |
| 47 | `AbstractSelectionList.renderListBackground` / `renderListSeparators`; ctor `(Minecraft, w, h, y, itemHeight)` | minecraft-gui-hud/references/screen-patterns.md | confirmed (1.21.1) | https://mappings.dev/1.21.1/net/minecraft/client/gui/components/AbstractSelectionList.html |
| 48 | "1.21.4+ changed the NativeImage pixel API" | minecraft-gui-hud/references/screen-patterns.md | corrected (already ARGB `setPixel`/`getPixel` in 1.21.3, i.e. the 1.21.2 line) | https://mappings.dev/1.21.3/com/mojang/blaze3d/platform/NativeImage.html |
| 49 | `InventoryScreen.renderEntityInInventoryFollowsMouse` signature (1.21.1) | minecraft-gui-hud/references/screen-patterns.md | confirmed, signature written in | https://mappings.dev/1.21.1/net/minecraft/client/gui/screens/inventory/InventoryScreen.html |
| 50 | 1.21.4+ item model `assets/<ns>/items/<item>.json`, `range_dispatch` on `use_duration` | minecraft-ability-vfx/references/effect-archetypes.md | confirmed (property is `minecraft:use_duration`, optional `remaining`) | https://docs.neoforged.net/docs/1.21.4/resources/client/models/items, Minecraft Wiki "Items model definition" |
| 51 | NeoForge `RenderLevelStageEvent.getPartialTick()` returns `DeltaTracker`; `getModelViewMatrix()` exists | minecraft-ability-vfx/references/effect-archetypes.md | confirmed (at `AFTER_BLOCK_ENTITIES` and `AFTER_PARTICLES` the rotation is already in the model-view matrix: only translate, see S3) | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/neoforged/neoforge/client/event/renderlevelstageevent |
| 52 | `DimensionTransition(level, pos, velocity, yRot, xRot, DimensionTransition.DO_NOTHING)` (1.21.1) | minecraft-worldgen-structures/references/biomes-and-dimensions.md | confirmed | https://mappings.dev/1.21.1/net/minecraft/world/level/portal/DimensionTransition.html |
| 53 | Patchouli page ~116 px wide | minecraft-books-tooltips/SKILL.md | confirmed, height added (book 272x180, page 116x156, 9 px lines) | https://raw.githubusercontent.com/VazkiiMods/Patchouli/1.20.x/Xplat/src/main/java/vazkii/patchouli/client/book/gui/GuiBook.java |

Totals: **44 confirmed, 9 corrected** (53 claims checked; the BREEZE fix covers 3 files), plus the unconfirmed items below.

## Shaders and world effects (2026-12-29)

Read in the public sources of the loaders, Iris and Oculus. None of it was run in a game.

| # | Fact | Used in | Source |
|---|---|---|---|
| S1 | With a pack on, Iris 1.20.1 / 1.21.1 and Oculus 1.20.1 turn colour and depth writes off for core shaders they do not know, in the world only | minecraft-shader-vfx, minecraft-ability-vfx/references/shader-policy.md | https://github.com/IrisShaders/Iris (`MixinShaderInstance`), https://github.com/Asek3/Oculus |
| S2 | `IrisApi.getInstance().isShaderPackInUse()` exists in both | minecraft-client-vfx `ShaderPacks` | https://github.com/IrisShaders/Iris (`IrisApi`) |
| S3 | `RenderLevelStageEvent` at the entity and particle stages: translating by minus the camera position is enough, the view rotation is applied already | minecraft-client-vfx/references/quad-drawing.md | https://github.com/neoforged/NeoForge 1.21.1, https://github.com/MinecraftForge/MinecraftForge 1.20.1 |
| S4 | `#moj_import <modid:file.glsl>` reads `assets/modid/shaders/include/` on Forge, NeoForge and with Fabric API | minecraft-shader-vfx/references/pipeline-loading.md | the loaders' `ShaderInstance` patches and Fabric's import mixin |
| S5 | JSON `blend` of a core shader is applied on 1.20.1 and not on 1.21.1 | minecraft-shader-vfx/references/pipeline-loading.md | same patches and Yarn; the 1.20.1 half is inferred |
| S6 | `RegisterShadersEvent` (Forge, NeoForge) and `CoreShaderRegistrationCallback` (Fabric) register core shaders and run again on reload | minecraft-shader-vfx/references/pipeline.md | same repositories |
| S7 | Photon 2 is CC BY-NC-SA 4.0 with extra terms, Photon 1 is GPL-3.0 | minecraft-client-vfx/references/libraries.md | `LICENSE` in https://github.com/Low-Drag-MC/Photon, branches 1.21 and 1.20.1 |

Seen in the running game on 2026-12-30, NeoForge 21.1.269 and Forge 47.4.0, software renderer:

| # | Fact | Used in |
|---|---|---|
| S8 | The depth buffer is empty at `RenderGuiEvent.Pre`, the hand is not in it either | minecraft-shader-vfx/references/screen-scene-copy.md |
| S9 | `ParticleTypes.BLOCK` ignores the speed it is given; `setParticleSpeed` on the created particle works | minecraft-impact-frame/references/how-it-works.md |
| S10 | `updateSourceVolume(MASTER, ...)` turns everything down for some ticks and back, without touching the options | minecraft-sound-design/references/audio-production.md |
| S11 | 1.21.1: code in `LivingDamageEvent.Post` runs before the knockback of the same hit, so a pull set there is partly undone | minecraft-port-1201-1211/references/enchantments.md |
| S12 | A player gets a push from the server one tick late and already braked, so a pull needs more than distance divided by ticks | minecraft-boss-kit (`BossFight`) |
| S13 | 1.21.1: a tool or armor that is not in its `minecraft:` item tag takes no enchantment, and nothing says so | minecraft-port-1201-1211/references/items.md |
| S14 | 1.20.1 project with the plugin `legacyforge`: the build can stop at `net.minecraftforge:fmlcore`; Forge's own maven in `repositories` mends it (one day, 2027-01-01) | minecraft-self-test, minecraft-port-1201-1211 |

The port skill keeps its own list of sources in `references/sources.md`.

## Still unconfirmed (verify notes kept)

- **U1. Armor model inflation 1.0 (outer, layer_1) / 0.5 (inner, layer_2).** mappings.dev shows
  `LayerDefinitions.OUTER_ARMOR_DEFORMATION` / `INNER_ARMOR_DEFORMATION` but not their values.
  Matches the well-known vanilla code; not source-checked here.
  (minecraft-armor-wearables/SKILL.md, references/armor-layer-uv.md)
- **U2. Vanilla item cooldown overlay color `0x7FFFFFFF`, shrinking from the top.** No reachable
  source shows the `renderItemDecorations` body. Stated in minecraft-gui-hud/references/hud-patterns.md
  and minecraft-hud-patterns/references/cooldown-charge-combo.md.
- **U3. Holder status of `TRIDENT_THUNDER`, `UI_BUTTON_CLICK`, `SOUL_ESCAPE` in 1.21.1.** The
  pages listing them were cut off. ARMOR_EQUIP_*, GENERIC_EXPLODE, NOTE_BLOCK_*, AMBIENT_CAVE and
  BREEZE_WIND_CHARGE_BURST are confirmed Holders. (minecraft-ability-vfx/references/vfx-by-style.md)
- **U4. `WIND_CHARGE_BURST` Mojang field name** (Yarn `ENTITY_WIND_CHARGE_WIND_BURST` exists).
  The files no longer depend on it.
- **U5. Partial `blitSprite(id, texW, texH, u, v, ...)` draws the whole sprite when the sprite has
  nine_slice/tile scaling** (minecraft-gui-hud/references/layout-recipes.md). Not source-checked.
- **U6. `RenderType.guiOverlay()` in the cooldown fill snippet** (minecraft-gui-hud/references/hud-patterns.md).
  `fill(RenderType, ...)` is confirmed for 1.21.1; the `guiOverlay()` factory was not checked.
- **U7. Fabric stack-height helper mirroring `Gui#renderPlayerHealth`** (minecraft-gui-hud/references/hud-patterns.md).
- **U8. Name tag scale `0.025, -0.025, 0.025` vs vanilla `renderNameTag`** (minecraft-hud-patterns/references/loader-code.md).
- **U9. `BeaconRenderer.renderBeaconBeam` parameters 1.20 vs 1.21; 1.21.2+ entity render states;
  `SingleQuadParticle` refactor; Display entity setters private in 1.20.1; late-1.21.x Fabric world
  rendering changes** (minecraft-ability-vfx/references/effect-archetypes.md).
- **U10. `TabNavigationBar` builder API, `OptionsList.addSmall`** (minecraft-gui-hud/references/screen-patterns.md).
- **U11. Patchouli lines per text page (13-14)**: page is 156 px tall with 9 px lines, so the exact
  count depends on page padding (minecraft-books-tooltips/SKILL.md).
- **U12. Vanilla GUI palette hex values** (minecraft-gui-hud/references/vanilla-gui-palette.md):
  needs the jar textures.
- **U13. Forge 1.20.1 / Fabric 1.20.1 dimension travel calls** (`changeDimension(level, ITeleporter)`,
  `FabricDimensions.teleport`): not checked.
