# Creature design terms

Words that decide what the mob is and how it reads before anything moves.
`general` = game dev or art term, `minecraft` = term from the game or its code.
Cube sizes, texel density, faces and palettes: skill `minecraft-entity-design`.
Modelling words: `minecraft-terms-models-rendering`. Texture words: `minecraft-terms-textures`.

## Hook (TR: ana fikir, yaratığın kancası) `general`
- **Meaning:** The one gameplay idea that makes this mob worth meeting. Everything else supports it.
- **What it changes:** The mob asks the player for something new. Replaces the AI habit of "zombie, but purple, with 40 HP and Slowness on hit".
- **Prompt line:** "Hook in one sentence: the grave robber steals the item in your off hand and runs. Every ability must support that. Delete any ability that does not."
- **In Minecraft:** Vanilla lives on hooks: creeper = distance and a 30 tick fuse, enderman = eye contact, warden = sound. The author of Mowzie's Mobs publishes the same rule: scrap abilities that do not fit the design.
- **Overuse:** Two hooks on one mob cancel each other. Background animals need a light hook, not a mechanic that interrupts building.

## Silhouette read (TR: siluet okunurluğu) `general`
- **Meaning:** You know what it is from the black outline alone.
- **What it changes:** Big shapes get decided first; you stop getting a humanoid with random spikes.
- **Prompt line:** "Silhouette read test: filled in flat black, from the front and the side, at 16 blocks, it must not be confused with a zombie, a spider or any other mob in this mod. Change the big cubes until it passes, before texturing."
- **In Minecraft:** Vanilla mobs differ in outline: tall and thin (enderman), wide and low (spider), no arms (creeper). Test with a one-colour texture in game, at night too.
- **Overuse:** A unique outline for every small variant breaks the family. Variants of one creature share it.

## Shape language (TR: şekil dili) `general`
- **Meaning:** Round forms feel safe, square forms feel heavy and stable, pointed forms feel dangerous.
- **What it changes:** Body shape tells the player the temperament. Replaces red eyes as the only sign of danger.
- **Prompt line:** "Shape language: square and heavy. Wide 14 px shoulders, short legs, no spikes. It should look slow and hard to push, not evil."
- **In Minecraft:** Everything is a box, so the language is in proportion and tilt: low and wide = heavy, tall and narrow = uneasy, one 22.5 or 45 degree tilted cube = sharp.
- **Overuse:** It is a convention, not a law. A round, cute mob that bites is a good surprise once in a mod, not five times.

## Read hierarchy (TR: okuma sırası) `general`
- **Meaning:** The order in which the eye gets the facts: friend or foe, then which one, then what it is about to do. Valve used it for Team Fortress 2: team by colour, class by silhouette, weapon by contrast at the chest.
- **What it changes:** Contrast goes where the information is. Replaces equal detail on every face of the model.
- **Prompt line:** "Read hierarchy: 1) faction from the dark blue cloth, 2) role from the silhouette (archer thin, brute wide), 3) weapon held in front of a lighter chest. Legs and back stay quiet: low contrast, no detail."
- **In Minecraft:** Illagers do this: grey skin and dark cloth say "illager", the outline and held item say which one.
- **Overuse:** Pointless on a mob that lives alone and has one behaviour.

## Focal point (TR: odak noktası) `general`
- **Meaning:** The one spot the eye goes to first, usually the head or the weak point.
- **What it changes:** Players look at the place where the tells happen. Replaces a boss whose glow, horns, chains and particles all compete.
- **Prompt line:** "One focal point: the cracked lantern in the chest. It is the only bright area, max 6x6 px. No other emissive pixels on the model."
- **In Minecraft:** An eyes-type render layer with only those pixels. Check it from the player's height: the chest of a 3 block mob is at eye level, its head is not.
- **Overuse:** A focal point on a herd animal makes it look like a quest target.

## Ecological niche (TR: ekolojik niş, doğadaki yeri) `general`
- **Meaning:** Where it lives, what it eats, what it fears, when it is awake.
- **What it changes:** Colour, spawn rules, sounds and idle behaviour come from one answer. Replaces a mob that spawns everywhere and stands still until it sees a player.
- **Prompt line:** "Niche: wades in mangrove swamps at dusk, eats fish, avoids axolotls, sleeps on roots by day. Derive biome tag, spawn time, palette, prey list and two idle behaviours from this, and list them before coding."
- **In Minecraft:** Biome tag in the spawn entry, prey as extra target goals (wild wolves hunt sheep, rabbits and foxes), fear as `AvoidEntityGoal` (creepers run from cats within 6 blocks).
- **Overuse:** Do not simulate hunger and breeding cycles nobody will see. Three visible facts are enough.

## Form follows function (TR: biçim işlevi izler) `general`
- **Meaning:** Each body part is there because the creature uses it.
- **What it changes:** The attack can be guessed from the body: big claws dig, a sac spits. Replaces decorative horns and glowing crystals.
- **Prompt line:** "Form follows function: for each cube group, name what it does in game. If the answer is 'looks cool', remove it. The throat sac must inflate before the spit attack."
- **In Minecraft:** The breeze is mostly wind and attacks with wind; the goat's horns are what it rams with. Bones that take part in an attack need their own pivot.
- **Overuse:** One or two parts with no function are fine as character (a scar, a crooked ear).

## Readable state (TR: durumun duruştan okunması) `general`
- **Meaning:** Calm, alert, attacking and hurt look different at a glance.
- **What it changes:** The player learns intent from posture. Replaces icons over the head or a chat line saying "The guardian is angry!".
- **Prompt line:** "Three readable states with a different pose each: grazing (head down), alert (head up, still, 20 ticks), hostile (body low, ears back). No text, no icons."
- **In Minecraft:** `setAggressive(true)` is synced and vanilla models use it to change arm pose; for more states sync an enum or int with `SynchedEntityData`. A tamed wolf shows its health in its tail.
- **Overuse:** More than about four states cannot be told apart at 16 blocks.

## Damage state (TR: hasar görünümü) `general`
- **Meaning:** The body shows how hurt it is.
- **What it changes:** Health becomes visible in the world. Replaces a floating health bar on a normal mob.
- **Prompt line:** "Damage states like the iron golem: overlay textures at 75%, 50% and 25% health. Cracks grow from the same place each time. No health bar."
- **In Minecraft:** Iron golem cracks appear at those thresholds. Build it as a render layer that picks one of three textures from `getHealth() / getMaxHealth()`.
- **Overuse:** Only for mobs that survive long enough to be looked at. A 20 HP mob dies before you see it.

## Visual family (TR: görsel aile, ortak tasarım dili) `general`
- **Meaning:** Members of a group share shapes, materials and an accent colour.
- **What it changes:** New mobs look like they belong to one mod. Replaces ten unrelated creatures with ten accent colours.
- **Prompt line:** "Visual family 'Bog Order': all members share a 2 px rope belt, moss on the left shoulder and one ochre accent. Roles differ by outline only."
- **In Minecraft:** Illagers, piglins and undead each keep shared parts. Put the group in an entity type tag so AI and loot can use it too.
- **Overuse:** If everything matches, roles blur. Keep one strong difference per role.

## Reskin (TR: sadece rengi değişmiş mob, reskin) `general`
- **Meaning:** An existing mob with a new texture and higher numbers. Use the word to forbid it.
- **What it changes:** Forces a difference in outline, movement or behaviour. This is the most common complaint about boss mods and datapacks.
- **Prompt line:** "No reskins: compared with a zombie it must differ in at least two of these: silhouette, movement, attack pattern, reaction to the player."
- **In Minecraft:** Real variants are fine and vanilla does them with a small twist: the husk gives Hunger and does not burn, the stray shoots Slowness arrows.
- **Overuse:** Biome colour variants of an animal are not reskins in the bad sense. Do not block those.

## Scale reference (TR: ölçek referansı) `general`
- **Meaning:** Naming a known thing it is as big as.
- **What it changes:** Stops 6 block bosses in 3 block corridors, and tiny heads on huge bodies.
- **Prompt line:** "Scale reference: shoulder height of an iron golem, body length of a horse. Hitbox 1.4 x 2.4. It must pass a 2 wide, 3 high tunnel."
- **In Minecraft:** Player 0.6 x 1.8, ravager 1.95 x 2.2, iron golem 1.4 x 2.7, warden 0.9 x 2.9, wither 0.9 x 3.5. In 1.21.1 there is a `SCALE` attribute; 1.20.1 has none in vanilla.
- **Overuse:** Do not use `SCALE` to turn a normal mob into a boss: its texels grow and it looks like a zoomed zombie.
