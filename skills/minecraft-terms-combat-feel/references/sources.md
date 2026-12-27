# Sources

Read on 2026-12-27. Everything is written in our own words. Turkish wording: option and
attribute names marked with capitals (Hasar Sarsıntısı, Savrulma Direnci, Saldırı
Göstergesi) are the official ones from Minecraft's `tr_tr.json`. The rest are plain
translations, because Turkish players mostly use the English word.

## Loader and vanilla code (primary)

| Fact | Source |
|---|---|
| Damage × `0.2 + 0.8 s²`, crit × 1.5, sweep conditions (`s` above 0.9, on ground, slower than own speed), sweep knockback 0.4, shield cooldown 100 | [NeoForge 1.21.1 Player patch](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/patches/net/minecraft/world/entity/player/Player.java.patch), [SweepAttackEvent](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/src/main/java/net/neoforged/neoforge/event/entity/player/SweepAttackEvent.java) |
| Same `0.9` gate and formula on 1.20.1 | [Forge 1.20.1 Player patch](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/patches/minecraft/net/minecraft/world/entity/player/Player.java.patch) |
| `invulnerableTime` 20, blocks above 10, difference rule, `hurtTime` 10, `bypasses_cooldown`, shield needs 5 ticks, `noJumpDelay` 10, `LivingKnockBackEvent` | [NeoForge 1.21.1 LivingEntity patch](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/patches/net/minecraft/world/entity/LivingEntity.java.patch) |
| `setPostAttackInvulnerabilityTicks` | [DamageContainer](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/src/main/java/net/neoforged/neoforge/common/damagesource/DamageContainer.java) |
| Using an item multiplies input by 0.2, double-tap sprint window of 7 ticks | [NeoForge LocalPlayer patch](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/patches/net/minecraft/client/player/LocalPlayer.java.patch) |
| `bobHurt`, `no_flinch` tag, camera roll added by NeoForge | [GameRenderer patch](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/patches/net/minecraft/client/renderer/GameRenderer.java.patch), [Camera patch](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/patches/net/minecraft/client/Camera.java.patch) |
| FOV event starts with the slider applied | [NeoForge ComputeFovModifierEvent](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/src/main/java/net/neoforged/neoforge/client/event/ComputeFovModifierEvent.java), [Forge 1.20.1](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/client/event/ComputeFovModifierEvent.java) |
| `ENTITY_REACH`, `BLOCK_REACH`, `ENTITY_GRAVITY`, `STEP_HEIGHT_ADDITION` | [ForgeMod 1.20.1](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/src/main/java/net/minecraftforge/common/ForgeMod.java) |
| 1.20.1 server entity-attack distance (6 blocks) | [Forge 1.20.1 packet listener patch](https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/patches/minecraft/net/minecraft/server/network/ServerGamePacketListenerImpl.java.patch) |
| `canDisableShield`, `getSweepHitBox` | [IItemExtension](https://raw.githubusercontent.com/neoforged/NeoForge/1.21.1/src/main/java/net/neoforged/neoforge/common/extensions/IItemExtension.java) |
| 1.21.1 attribute list, `no_knockback` tag (in 1.21.1, not in 1.20.1), option names in English and Turkish | [misode/mcmeta](https://github.com/misode/mcmeta) (generated vanilla data) |
| Attack key callback rules, damage events | [ClientPreAttackCallback](https://raw.githubusercontent.com/FabricMC/fabric/1.21.1/fabric-events-interaction-v0/src/client/java/net/fabricmc/fabric/api/event/client/player/ClientPreAttackCallback.java), [ServerLivingEntityEvents](https://raw.githubusercontent.com/FabricMC/fabric/1.21.1/fabric-entity-events-v1/src/main/java/net/fabricmc/fabric/api/entity/event/v1/ServerLivingEntityEvents.java) |
| Mojang and Yarn names | [Options](https://mappings.dev/1.21.1/net/minecraft/client/Options.html), [Player](https://mappings.dev/1.21.1/net/minecraft/world/entity/player/Player.html), [LivingEntity](https://mappings.dev/1.21.1/net/minecraft/world/entity/LivingEntity.html) |
| Damage event order | [NeoForge docs, living entities](https://docs.neoforged.net/docs/1.21.8/entities/livingentity) (1.21.8 page) |

## Vanilla behaviour (Minecraft Wiki and Mojang)

- [Damage](https://minecraft.wiki/w/Damage?so=search), [Melee attack](https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Attack), [Knockback](https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Knockback_(mechanic)), [Blocking](https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Blocking), [Movement](https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Movement) (the last four through a November 2025 mirror of the wiki)
- [Mace](https://minecraft.wiki/w/Mace), [Creeper](https://minecraft.wiki/w/Creeper), [Evoker](https://minecraft.wiki/w/Evoker), [Warden](https://minecraft.wiki/w/Warden), [Ravager](https://minecraft-archive.fandom.com/wiki/Ravager)
- [Java Edition 1.19.4 changelog](https://feedback.minecraft.net/hc/en-us/articles/13987663727757-Minecraft-Java-Edition-1-19-4): directional damage tilt and its slider
- [Explosion knockback notes](https://gist.github.com/lntricate1/e7a2c3f0e10eaa40ac932cab74619ea7)

## Mods used as reference

- Better Combat: [1.21.1 weapon attributes](https://raw.githubusercontent.com/ZsoltMolnarrr/BetterCombat/1.21.1/common/src/main/java/net/bettercombat/api/WeaponAttributes.java), [server config](https://raw.githubusercontent.com/ZsoltMolnarrr/BetterCombat/1.21.1/common/src/main/java/net/bettercombat/config/ServerConfig.java), [1.20.1 attributes](https://raw.githubusercontent.com/ZsoltMolnarrr/BetterCombat/1.20.1/common/src/main/java/net/bettercombat/api/WeaponAttributes.java), [readme](https://github.com/ZsoltMolnarrr/BetterCombat)
- Combat Roll: [server config](https://raw.githubusercontent.com/ZsoltMolnarrr/CombatRoll/1.21.1/common/src/main/java/net/combat_roll/config/ServerConfig.java)
- Epic Fight: [AttackAnimation](https://raw.githubusercontent.com/Antikythera-Studios/epicfight/1.21.1/src/main/java/yesman/epicfight/api/animation/types/AttackAnimation.java), [StunType](https://raw.githubusercontent.com/Antikythera-Studios/epicfight/1.21.1/src/main/java/yesman/epicfight/world/damagesource/StunType.java), [readme](https://github.com/Antikythera-Studios/epicfight)
- Parry wording in Minecraft mods: [Shield Parry](https://modrinth.com/mod/shield_parry), [En Garde](https://www.curseforge.com/minecraft/mc-mods/engarde)

## Game design

- Game feel vocabulary: [Designing Game Feel, a survey](https://ar5iv.arxiv.org/html/2011.09201), [Swink, Game Feel, chapter 1](https://puccjogos.github.io/balanceamento-2017-1s/materiais/GameFeel_Chap1.pdf)
- Hit-stop: [Sakurai's column, translated](https://sourcegaming.info/2015/11/11/thoughts-on-hitstop-sakurais-famitsu-column-vol-490-1/), [SmashWiki, Hitlag](https://ssbwiki.com/Hitlag), [Capcom SF Seminar](https://game.capcom.com/cfn/sfv/column/131545?lang=en), [Impact feel study](https://arxiv.org/pdf/2208.06155)
- Frame data: [Capcom SF Seminar](https://game.capcom.com/cfn/sfv/column/131432?lang=en), Street Fighter V glossary [D-J](https://primagames.com/eguides/street-fighter-v-eguide/glossary/d-j) and [K-O](https://primagames.com/eguides/street-fighter-v-eguide/glossary/k-o), [Wiktionary fighting game glossary](https://en.wiktionary.org/wiki/Appendix:Glossary_of_fighting_games), [SmashWiki, Lag](https://ssbwiki.com/Lag), [SmashWiki, Hitstun](https://www.ssbwiki.com/Hitstun)
- Cancels: [Combat Canceled](https://www.gamedeveloper.com/game-platforms/combat-canceled-i-god-of-war-i-action-game-design). Developers on God of War: [PlayStation Blog](https://blog.playstation.com/2022/10/04/game-developers-explain-what-makes-god-of-war-2018s-combat-tick/)
- Telegraphs, reaction and response times: [Enemy Attacks and Telegraphing](https://gamedeveloper.com/design/enemy-attacks-and-telegraphing), [Anatomy of an Enemy Attack in Dark Souls 3](https://www.gamedeveloper.com/game-platforms/anatomy-of-an-enemy-attack-in-dark-souls-3)
- Hitboxes: [PC Gamer](https://pcgamer.com/how-hitboxes-work), [Game Design Skills](https://gamedesignskills.com/?p=33184)
- Poise, hyper armor, i-frames, deflect: [Elden Ring wiki, Stance](https://eldenring.wiki.gg/wiki/Stance), [Hyper Armor](https://eldenring.wiki.gg/wiki/Hyperarmor), [CritPoints on dodge rolls](https://critpoints.net/2017/07/25/how-iframes-augment-dodge-rolls/), [Sekiro deflection](https://sekiroshadowsdietwice.wiki.fextralife.com/Deflection)
- Forgiveness: [Celeste & Forgiveness](https://maddymakesgames.com/articles/celeste_and_forgiveness/index.html)
- Camera: [Eiserloh's GDC talk](https://gamedeveloper.com/programming/video-sprucing-up-cameras-with-math), [trauma implementation in Bevy](https://docs.rs/bevy/0.17.3/src/2d_screen_shake/2d_screen_shake.rs.html), [KidsCanCode](https://kidscancode.org/godot_recipes/3.x/2d/screen_shake/)
- Lock-on and aim assist: [CritPoints](https://critpoints.net/2015/05/24/what-is-your-ideal-form-of-lock-on-in-action-games/), [Halopedia](https://www.halopedia.org/Aim_assist)
- Juice levels: [Improbable Research on Kao's action RPG study](https://improbable.com/2020/06/01/the-effects-of-juiciness-in-an-action-rpg-new-study/) (summary, the paper itself was not read)
- Impact effects list: [recreation of The Art of Screenshake](https://dkliao.itch.io/the-art-of-screenshake-recreation/devlog/451576/quick-breakdown-of-all-the-effects)
- Networking: Gambetta on [prediction](https://gabrielgambetta.com/client-side-prediction-server-reconciliation.html), [interpolation](https://gabrielgambetta.com/entity-interpolation.html), [lag compensation](https://gabrielgambetta.com/lag-compensation.html)

## Not confirmed at a primary source (verify)

- Remote entities glide over 3 steps: from general modding knowledge, not read in source.
- `setNoAi(true)` also stopping gravity and knockback: general modding knowledge.
- White overlay (`getWhiteOverlayProgress`), `ProjectileUtil.getEntityHitResult` and the noise
  classes: known names, signatures not re-read. (`RenderLivingEvent.Pre`, `PartEntity`,
  `LeftClickEmpty`, `LivingAttackEvent` and the Fabric attachment API were found in the loaders' source at the merge.)
- Epic Fight phase times being in seconds: read from how the code compares them with
  elapsed time, not from its documentation.
- Prompt numbers with no source (buffer 5 ticks, poise 40, coyote 3 ticks and so on) are
  our starting values, matched to `minecraft-game-feel`. They are not vanilla or industry facts.
