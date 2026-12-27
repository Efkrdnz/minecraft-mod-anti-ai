# Sources

Checked 2026-12-27. Everything here is written in our own words. No text or art was copied.
Vanilla numbers were measured from sprite sizes, `.mcmeta` files and pixel colors.

## Minecraft and loaders

| Claim | Source |
|---|---|
| `nine_slice`, `tile`, `stretch`, `border` fields | https://github.com/neoforged/Documentation (version-1.21.1, resources/client/textures.md) |
| Vanilla sprite sizes, nine-slice borders, palette counts, panel and slot colors, empty-slot icon color, 1.21.4 tooltip sprites with `stretch_inner` | https://github.com/misode/mcmeta (branches 1.21.1-assets, 1.21.4-assets) |
| Screen, widget, focus and narration interfaces, `blitSprite` | https://docs.neoforged.net/docs/1.21.1/gui/screens |
| `ContainerData` short limit, `quickMoveStack` | https://github.com/neoforged/Documentation (version-1.21.1, gui/menus.md) |
| Layer names and order, `leftHeight`/`rightHeight` reset to 39, F1 and survival checks only on vanilla layers | https://github.com/neoforged/NeoForge/tree/1.21.1 (`VanillaGuiLayers`, `GuiLayerManager`, `Gui.java.patch`) |
| Tooltip colors, no wrapping in vanilla, wrapping in NeoForge, image on line 2 | same repository (`TooltipRenderUtil.java.patch`, `GuiGraphics.java.patch`, `ClientHooks`) |
| Heart blink timing, old value kept 1000 ms, food row jitter, Forge overlay names | https://github.com/MinecraftForge/MinecraftForge/tree/1.20.1 (`ForgeGui`, `VanillaGuiOverlay`) |
| Item bar width 0 to 13 | NeoForge `Item.java.patch`, 1.21.1 |
| `TooltipComponentCallback`, HUD callbacks on Fabric | https://github.com/FabricMC/fabric-api/tree/1.21.1 |
| `HudElementRegistry`, custom widgets | https://github.com/FabricMC/fabric-docs |
| Method names: `GuiGraphics`, `Slot` (1.20.1 and 1.21.1), `WidgetSprites`, `AbstractWidget`, `Screen`, `ItemCooldowns`, `KeyMapping`, `Component`, `Tooltip`, `ConfirmScreen`, `CyclingSlotBackground`, `ClientTooltipComponent`, `BossEvent.BossBarOverlay`, `Minecraft#getToasts` | https://mappings.dev/1.21.1/index.html |
| Layout classes in 1.21.x and 1.20.1 | https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/client/gui/layouts/package-summary.html, https://mappings.dev/1.20.1/net/minecraft/client/gui/layouts/HeaderAndFooterLayout.html |
| `use_cooldown` groups, `tooltip_style`, no `setColor` from 1.21.2 | https://docs.neoforged.net/primer/docs/1.21.2 |
| One blur per frame, deferred tooltips, waypoint styles in 1.21.6 | https://docs.neoforged.net/primer/docs/1.21.6 |
| Locator bar behaviour | https://feedback.minecraft.net/hc/en-us/articles/37432144057997-Minecraft-Java-Edition-1-21-6-Chase-the-Skies |
| GUI scale formula, attack indicator options, Menu Background Blur | https://minecraft.wiki/w/Options |
| HUD elements and when they show | https://minecraft.wiki/w/Heads-up_display |
| Food row shakes at zero saturation | https://minecraft.wiki/w/Starving |
| Rarity colors | https://minecraft.wiki/w/Rarity |

## Mods named as examples

| Mod | Source |
|---|---|
| AppleSkin (hunger preview while holding food) | https://modrinth.com/mod/appleskin |
| Create, Ponder scenes | https://github.com/Creators-of-Create/Create/wiki/Internal---Ponder-UI |
| Create, value boxes | https://github.com/Creators-of-Create/Create (`ValueBox`, `ValueSettingsScreen`, branch mc1.21.1/dev) |
| JEI, ghost ingredients | https://github.com/mezz/JustEnoughItems (`IGhostIngredientHandler`, branch 1.20.1) |

## Design terms

| Term | Source |
|---|---|
| Diegetic, non-diegetic, spatial, meta (Fagerholt and Lorentzon) | https://www.gamedeveloper.com/design/user-interface-design-in-video-games |
| Peripheral reading, glanceability | https://www.gamedeveloper.com/design/perceiving-without-looking-designing-huds-for-peripheral-vision |
| Contextual HUD, hierarchy in a HUD | https://uxdesign.cc/how-to-not-overwhelm-players-c0e1d14c6b4c, https://bugnet.io/blog/how-to-design-a-readable-hud |
| Damage chip, delayed bar | https://www.framesprite.com/guides/health-bar-damage-chip-delayed-fill |
| Life meters made of symbols | https://tvtropes.org/pmwiki/pmwiki.php/Main/LifeMeter |
| "Swipe" as the name of the cooldown shade | https://warcraft.wiki.gg/wiki/API:Cooldown_SetDrawSwipe |
| Radial menus: dead zone, item count | https://en.wikipedia.org/wiki/Pie_menu, https://research.autodesk.com/app/uploads/2023/03/the-limits-of-expert.pdf_recyw5wL6ekPqcE4Q.pdf |
| Off-screen indicators | https://code.tutsplus.com/positioning-on-screen-indicators-to-point-to-off-screen-targets--gamedev-6644t |
| Visual hierarchy, squint test | https://www.nngroup.com/articles/visual-hierarchy-ux-definition/ |
| Proximity, common region, figure and ground, Fitts's law, whitespace | https://www.nngroup.com/articles/gestalt-proximity/, https://www.nngroup.com/articles/visual-design-cheat-sheet/ |
| Chrome | https://www.nngroup.com/articles/browser-and-gui-chrome/ |
| Response time limits | https://www.nngroup.com/articles/website-response-times/ |
| Tooltip guidelines | https://www.nngroup.com/articles/tooltip-guidelines/ |
| Information scent | https://jakobnielsenphd.substack.com/p/information-scent |
| Progressive disclosure, skeuomorphism | https://ixdf.org/literature/topics/progressive-disclosure, https://ixdf.org/literature/topics/skeuomorphism |
| Signifier versus affordance | https://www.alice.id.tue.nl/references/norman-2008.pdf |
| Feedforward versus feedback | https://documentserver.uhasselt.be/bitstream/1942/14759/1/VermeulenLuytenVandenHovenConinx_chi2013.pdf |
| Contrast ratios | https://learn.microsoft.com/en-us/gaming/accessibility/xbox-accessibility-guidelines/102 |
| Not color alone, no Unicode icons | https://learn.microsoft.com/en-gb/gaming/accessibility/xbox-accessibility-guidelines/103 |
| Focus indicator | https://learn.microsoft.com/en-us/gaming/accessibility/xbox-accessibility-guidelines/113 |
| Settings preview, consistent reuse | https://learn.microsoft.com/en-us/gaming/accessibility/xbox-accessibility-guidelines/114 |
| Mixels | https://yari-pixels.github.io/Articles/mixels.html |
| Integer scaling, limited palette | https://unity.com/glossary/pixel-art |
| Light from the upper left in classic interfaces | https://peteroupc.github.io/classic-wallpaper/docs/uielements.html |
| Optical alignment | https://icons8.com/blog/articles/why-great-designers-break-alignment-rules |
| Hold to confirm | https://dev.to/tomj/why-holding-buttons-is-superior-to-confirmation-dialogs-in-ux-design-1fic |

## Not verified

- **Vanilla cooldown overlay color** `0x7FFFFFFF` and its exact direction: no primary source reached.
- **Low-health heart jitter**: the threshold and offsets. The food row numbers are confirmed.
- **Method bodies** behind some names (`Tooltip` on keyboard focus, `AbstractWidget` scrolling long
  labels, `ConfirmScreen#setDelay` keeping buttons off): the names are confirmed, the behaviour is
  from general knowledge.
- **EMI and REI** class names were not checked here.
- **Empty state** and **recognition over recall**: standard UX terms, but the reference pages could not
  be read, so those two entries rest on general knowledge.
- **Our own rules of thumb**, not from a source: hide after 60 ticks, 12px dead zone, ghost for 20 ticks
  outside hearts, 12x12 minimum hit area, 30% text slack, 30-tick hold, 4 to 5 visible markers, 3 key hints.
- **Turkish wording**: common usage among Turkish players and developers where one exists, a plain
  translation otherwise. No glossary was found to check it against.
