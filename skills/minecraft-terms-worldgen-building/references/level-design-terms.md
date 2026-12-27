# Level design and discovery terms

How players find a place, read it and move through it.

Start with: environmental storytelling, landmark, siting, risk-reward placement, circulation and loops.

Contents: landmark (weenie), sightline, occlusion and reveal, reward and denial,
breadcrumbs, siting, arrival, discovery interval, node / edge /
district, prospect and refuge, choke point, circulation and loops, pacing room,
environmental storytelling, vignette, hero piece, kit and art fatigue,
risk-reward placement, loot pool roles, themed loot.

## Finding it

### Landmark (weenie)
`general` · TR: nirengi noktası, uzaktan çeken yapı
- **Meaning**: a tall or odd shape that pulls people toward it. "Weenie" is Walt Disney's name for it.
- **Changes**: players choose to walk there. Replaces structures you only bump into or find with `/locate`.
- **Prompt**: "The signal tower rises 20+ blocks above the trees with one feature no tree has (a broken wheel), visible from 150 blocks."
- **In Minecraft**: height above canopy, a clear silhouette, smoke from a campfire on a hay bale. Structure render depends on the player's view distance, so aim for 6 to 10 chunks.
- **Overuse**: if every structure is a landmark, none is. One in five is plenty.

### Sightline
`general` · TR: görüş hattı
- **Meaning**: the straight view from where the player stands to what matters.
- **Changes**: the exit, boss or stair is seen at the right moment, not hidden by a pillar.
- **Prompt**: "From the entrance the player sees the altar 18 blocks ahead, and the side stair only after 6 steps."
- **In Minecraft**: check from eye height 1.62 blocks, not from flying.
- **Overuse**: seeing everything at once leaves nothing to explore.

### Occlusion and reveal
`general` · TR: gizleme ve ortaya çıkarma
- **Meaning**: a hill or wall hides a thing, then shows it as the player moves. Known from the "triangle rule" of Breath of the Wild.
- **Changes**: walking gives a series of small discoveries.
- **Prompt**: "Hide the camp behind a low rise; from the road only the smoke is visible, and the tents appear at 30 blocks."
- **In Minecraft**: jigsaw cannot read hills, so build the hiding part (wall, trees, mound) into the start piece.
- **Overuse**: hiding everything makes players miss it.

### Reward and denial
`general` · TR: göster, sakla, ulaştır
- **Meaning**: show the goal, take it out of view, show it again up close.
- **Changes**: a simple walk gains tension.
- **Prompt**: "The vault is seen through iron bars at the start; the route goes down and around for 3 rooms before reaching it."
- **In Minecraft**: bars, glass or a balcony. Players can dig, so the shortcut must be guarded or worth it.
- **Overuse**: more than one long detour feels like a trick.

### Breadcrumbs
`general` · TR: ekmek kırıntısı izi
- **Meaning**: a chain of small similar signs along a route.
- **Changes**: a trail to a hidden place that feels found.
- **Prompt**: "3 to 5 cairns, 12 to 20 blocks apart, lead from the road to the cave."
- **In Minecraft**: extra jigsaw pieces with `terrain_matching`, or lanterns, bones, wool scraps.
- **Overuse**: tight, bright trails feel like being herded.

### Siting
`general` · TR: yer seçimi
- **Meaning**: the reason a place stands exactly there: water, view, trade, defence.
- **Changes**: placement makes sense before anyone reads lore.
- **Prompt**: "State in one line why it is here, then turn it into rules: mill = plains or forest biome beside river; watchtower = windswept hills."
- **In Minecraft**: biome tags give only the biome. River side or hill top needs a custom structure type or placement check in code.
- **Overuse**: do not write a page of history for a well.

### Arrival
`general` · TR: varış anı
- **Meaning**: how the player first enters the place.
- **Changes**: a gate, a bend, a drop in light. Replaces a door hole in the middle of a wall.
- **Prompt**: "Approach: worn path, 2 broken posts, a low 2-high passage, then the 7-high hall."
- **In Minecraft**: put the approach in the start piece so it always exists.
- **Overuse**: a hut only needs a doorstep.

### Discovery interval
`general` · TR: keşif aralığı
- **Meaning**: how long a player travels between interesting things. The Witcher 3 team aimed for something to notice about every 40 seconds.
- **Changes**: balances all your spawn rates together, not one by one.
- **Prompt**: "Something small (log, cairn, flower ring) every 30 to 60 seconds of walking, a small site every 5 minutes, a major site every 20 or more."
- **In Minecraft**: walking is about 4.3 blocks per second, so 40 seconds is about 170 blocks or 11 chunks. Vanilla biomes and mobs already count.
- **Overuse**: a mod in a big pack must be rarer than alone. Offer a config value.

### Node, edge, district
`general` · TR: düğüm, sınır, bölge
- **Meaning**: parts of a mental map, from city planner Kevin Lynch, together with paths and landmarks.
- **Changes**: a village or dungeon you can draw after one visit.
- **Prompt**: "One node (well square), 2 districts (fishers, smiths) with different roofs, the stream as edge, one landmark at the node."
- **In Minecraft**: start piece as node, one pool per district.
- **Overuse**: for sites with more than about 8 buildings or rooms.

## Moving through it

### Prospect and refuge
`general` · TR: açık alan ve sığınak
- **Meaning**: open space with a view, against covered space you can look out from.
- **Changes**: exposure and safety take turns. Good for ambushes and arenas.
- **Prompt**: "The yard is open 14x14 with archers above; two broken walls 1 to 2 high give cover."
- **In Minecraft**: remember that players carry blocks and make cover.
- **Overuse**: all refuge is a corridor; all prospect is a field.

### Choke point
`general` · TR: dar geçit
- **Meaning**: a narrow place everyone must pass.
- **Changes**: controls speed and makes the next room feel larger.
- **Prompt**: "A 2-wide, 3-high passage 5 blocks long before the hall."
- **In Minecraft**: too easy to hold with a shield; let mobs come round through a second way.
- **Overuse**: one-wide corridors everywhere are the standard AI dungeon.

### Circulation and loops
`general` · TR: dolaşım, döngüsel yol
- **Meaning**: circulation is how one walks through a building. A loop brings you back to a known place by another way.
- **Changes**: no long walk back from dead ends, and mobs can go round you.
- **Prompt**: "Every wing with more than 2 rooms returns to the hall by a ladder, broken floor or drop."
- **In Minecraft**: jigsaw chains are trees and cannot close a loop by plan. Put the loop inside one larger piece, or a drop shaft in the start piece.
- **Overuse**: a crypt with one dead end is fine and scarier.

### Pacing room
`general` · TR: nefes odası, tempo
- **Meaning**: a calm space between hard ones.
- **Changes**: fights stand out. Mojang added the trial chamber atrium partly as a break from tight corridors.
- **Prompt**: "After every 2 fight rooms one quiet room: no spawner, light, a small detail to read."
- **In Minecraft**: a separate pool, or a piece with an empty spawn list.
- **Overuse**: a safe room with free healing removes the tension.

## Meaning

### Environmental storytelling
`general` · TR: çevreyle hikâye anlatma
- **Meaning**: objects placed so that players work out what happened.
- **Changes**: replaces lore books and "Ancient ..." names.
- **Prompt**: "Tell this with blocks only: the miners broke into a flooded cave. Pickaxes dropped facing the exit, a half-built dam of planks, one boat, water marks 2 blocks up. No text."
- **In Minecraft**: block states, item frames, pots, damaged tools in loot, banners. First write 3 events in order, then give each event 2 objects.
- **Overuse**: skeleton-with-a-note is worn out. Players may read it differently, and that is fine.

### Vignette
`general` · TR: küçük sahne
- **Meaning**: one tiny scene, 3 to 6 objects.
- **Changes**: small rewards for looking, cheap to build.
- **Prompt**: "5 vignettes of 3 to 6 blocks: unfinished chess game, cat's corner, spilled barrel, failed still, letters by the window. Each house gets at most 1."
- **In Minecraft**: a decor pool with small jigsaw pieces and an empty element.
- **Overuse**: repeats are noticed at once; keep 5+ per pool or lower the chance.

### Hero piece
`general` · TR: vitrin parçası
- **Meaning**: a unique, detailed piece used once per site.
- **Changes**: work goes to one memorable thing.
- **Prompt**: "One hero piece: the drowned bell in the shaft. All other rooms use the standard kit."
- **In Minecraft**: put it in the start piece, since jigsaw does not guarantee any other piece.
- **Overuse**: build the common kit first.

### Kit and art fatigue
`general` · TR: modüler set, tekrar yorgunluğu
- **Meaning**: a kit is a set of pieces that fit together on a grid. Art fatigue is when players notice the repeats.
- **Changes**: you vary what people notice first: props and clutter, before walls.
- **Prompt**: "Same 7x7 footprint and connector height for all rooms; 4 wall sets, 12 prop sets, mixed by jigsaw so a repeat is rare within one site."
- **In Minecraft**: props as child jigsaw pieces inside rooms; rotation comes free.
- **Overuse**: a kit is for sites with 6+ rooms.

## Reward

Drop rates and economy belong to `minecraft-terms-systems-code`. Only placement is here.

### Risk-reward placement
`general` · TR: risk-ödül dengesi
- **Meaning**: better loot where it is harder, farther or cleverer to reach.
- **Changes**: replaces a diamond chest beside the front door.
- **Prompt**: "3 tiers: open barrels with supplies, a chest behind the mob room, 1 hidden cache under the stair with the unique item."
- **In Minecraft**: one loot table per tier; hide by sound, light or a wrong block.
- **Overuse**: if the best chest always sits in the last room, players skip the rest.

### Loot pool roles
`minecraft` · TR: ganimet havuzu görevleri
- **Meaning**: each pool in a table has one job: supplies, trade goods, signature item.
- **Changes**: chests feel packed by a person. One flat pool gives random junk.
- **Prompt**: "Pool 1 supplies 2 to 4 rolls; pool 2 trade goods 1 roll; pool 3 signature item weight 1 against empty weight 9."
- **In Minecraft**: `pools`, `rolls`, `weight`, `minecraft:empty`. `quality` shifts weights by the player's luck.
- **Overuse**: more than 4 pools is hard to balance.

### Themed loot
`general` · TR: yere uygun ganimet
- **Meaning**: the contents tell who lived there.
- **Changes**: loot becomes part of the story.
- **Prompt**: "Fisher's hut: string, cod, a worn rod (20 to 60% durability), a map to the wreck at 1 in 12. No ore, no enchanted books."
- **In Minecraft**: `set_damage`, `exploration_map`, `set_name` functions. Folder `loot_tables` in 1.20.1, `loot_table` in 1.21.1.
- **Overuse**: a chest of pure junk stops players from opening the next one.
