# Ability sound kits per art style

Pick the same style the mod uses for its visuals (`minecraft-art-styles`; if that
skill names its styles differently, match its names). One family per mod: a
rustic mod with a sci-fi zap sounds as wrong as a neon GUI in a medieval mod.

Each kit lists:
- **Sources**: what the real files should be made of (record or synthesize).
- **Vanilla placeholders**: event ids to layer until real audio exists. All exist
  in 1.20.1 and 1.21.1 unless marked. Play 2 at once at the pitches shown, with the
  shared random pitch on top.
- **Pitch / length**: where the kit sits.
- **AI version**: what a model writes for this style by default.

Placeholders are an honest first pass, not final sound. Iconic sounds (dragon,
wither, warden, elder guardian, totem, raid horn, goat horn) are left out on
purpose: players know what those mean.

---

## Vanilla-faithful (`vanilla`)

Sounds like Mojang could have shipped it next to blazes and tridents.

- **Sources**: real foley, dry, short; one material per sound; small, mid-heavy.
- **Pitch / length**: 0.8-1.2, casts 0.3-0.8 s, impacts up to 1.2 s.

| Moment | Placeholder layers (event @ pitch, volume) |
|---|---|
| cast / throw | `entity.player.attack.sweep` @1.3 0.6 + `item.trident.throw` @1.1 0.5 |
| fire projectile | `item.firecharge.use` @1.0 0.7 + `entity.blaze.shoot` @1.4 0.3 |
| impact | `entity.generic.explode` @1.6 0.3 + `block.basalt.break` @0.8 0.7 |
| buff on | `entity.experience_orb.pickup` @0.7 0.4 + `item.armor.equip_chain` @1.2 0.6 |
| cooldown ready | `block.stone_button.click_on` @1.8 0.3 |

**AI version**: `ENTITY_GENERIC_EXPLODE` at volume 4 for every hit.

## Rustic (`rustic`)

Wood, rope, leather, iron nails, hearth. Farming, medieval, village, crafting mods.

- **Sources**: wood knocks and creaks, rope and leather stretch, cloth snaps,
  hammer on iron, crackling hearth, paper and parchment.
- **Pitch / length**: 0.7-1.05 (lower, heavier), soft low-pass, short.

| Moment | Placeholder layers |
|---|---|
| cast / swing | `item.crossbow.loading_end` @0.9 0.6 + `block.wool.place` @1.2 0.5 |
| craft / work | `block.smithing_table.use` @1.0 0.5 + `block.wood.break` @1.2 0.4 |
| open / unlock | `block.barrel.open` @1.1 0.6 + `block.chain.place` @1.3 0.3 |
| grind / sharpen | `block.grindstone.use` @1.1 0.5 + `item.axe.strip` @1.3 0.4 |
| warm buff | `block.campfire.crackle` @1.0 0.8 + `item.book.page_turn` @0.9 0.6 |

**AI version**: orchestral "village" stinger, harp gliss on every craft.

## Arcane / runic (`arcane`)

Glyphs, crystals, enchanting, old stone circles. Wizardry, rune, enchantment mods.

- **Sources**: rubbed wine-glass rims, tapped glasses and crystals, singing bowls,
  bells, soft page rustles, a short filtered noise "breath", stone scraping for runes.
- **Pitch / length**: chimes 1.2-1.8, stone layers 0.8-1.0; casts 0.5-1.2 s,
  tails ringing but short.

| Moment | Placeholder layers |
|---|---|
| rune drawn | `block.enchantment_table.use` @1.2 0.6 + `block.end_portal_frame.fill` @1.4 0.4 |
| cast | `entity.illusioner.cast_spell` @1.3 0.5 + `block.amethyst_block.chime` @1.5 0.6 |
| shard / bolt hit | `block.amethyst_cluster.break` @1.2 0.7 + `entity.shulker_bullet.hit` @1.4 0.4 |
| charge up | `block.respawn_anchor.charge` @1.3 0.5 |
| ward / shield | `block.bell.resonate` @1.6 0.3 + `block.small_amethyst_bud.break` @1.0 0.5 |
| ready | `block.note_block.chime` @1.5 0.3 |

**AI version**: "sparkle whoosh" library sound, choir pad, glittery riser on every spell.

## Tech / industrial (`tech`)

Gears, pistons, copper, steam, redstone. Machines, tech mods, gadgets.

- **Sources**: ratchets, latches, relays and switches, metal taps, compressed air
  and steam hiss, motors and fans recorded close, square/triangle synth blips.
- **Pitch / length**: 0.9-1.4, very short clicks, loops for running machines.

| Moment | Placeholder layers |
|---|---|
| activate | `block.lever.click` @1.2 0.6 + `block.piston.extend` @1.3 0.5 |
| fire / dispense | `block.dispenser.dispense` @1.0 0.7 + `item.crossbow.shoot` @1.3 0.5 |
| vent / overheat | `block.lava.extinguish` @1.4 0.5 + `block.fire.extinguish` @1.2 0.4 |
| mode switch | `block.comparator.click` @1.1 0.6 |
| power down | `block.redstone_torch.burnout` @0.9 0.4 + `block.iron_trapdoor.close` @0.8 0.6 |
| repair | `entity.iron_golem.repair` @1.2 0.6 |
| 1.21 only | `block.copper_bulb.turn_on`, `block.vault.open_shutter`, `block.trial_spawner.spawn_mob` |

**AI version**: sci-fi laser "pew", hologram UI bleeps, cyberpunk servo whoosh.

## Nature / organic (`nature`)

Leaves, roots, water, moss, bees, mud. Druid, farming, growth, swamp mods.

- **Sources**: leaves and twigs, grass pulled, wet earth, water drops and splashes,
  seed pods shaken, wooden flute or hollow-stick knocks, wings flapping.
- **Pitch / length**: 0.9-1.3, soft attacks are fine (a rustle), still short.

| Moment | Placeholder layers |
|---|---|
| grow / root | `block.hanging_roots.place` @0.9 0.7 + `block.moss.place` @1.1 0.6 |
| vine whip | `block.big_dripleaf.tilt_down` @1.3 0.6 + `entity.player.attack.sweep` @1.4 0.3 |
| heal / bloom | `block.sweet_berry_bush.pick_berries` @1.2 0.5 + `block.azalea_leaves.place` @1.0 0.6 |
| water spell | `entity.generic.splash` @1.3 0.4 + `block.pointed_dripstone.drip_water` @1.0 0.7 |
| sticky / slow | `block.honey_block.slide` @0.9 0.6 + `entity.slime.squish_small` @1.1 0.4 |
| petals (1.20+) | `block.cherry_leaves.break` @1.2 0.6 |

**AI version**: "nature magic" harp + bird stock ambience, synth wind pad.

## Dark / eldritch (`eldritch`)

Soul fire, sculk, void, curses. Necromancy, horror, End/Nether expansions.

- **Sources**: breath and whispers pitched down (no words), wet clicks, dragged
  chains, low wood creaks, rubbed balloons, reversed short tails, soul-fire hiss.
- **Pitch / length**: 0.5-0.9 for bodies, high clicks for detail; keep tails short
  even if the mood is slow; dread comes from texture, not sub-bass.

| Moment | Placeholder layers |
|---|---|
| curse / hex | `block.sculk_sensor.clicking` @0.7 0.6 + `particle.soul_escape` @0.9 0.7 |
| summon | `entity.evoker.prepare_summon` is iconic; use `block.respawn_anchor.deplete` @0.8 0.6 + `block.soul_sand.break` @0.7 0.7 |
| drain / siphon | `block.sculk_catalyst.bloom` @0.9 0.5 + `block.conduit.ambient.short` @0.6 0.4 |
| dash through shadow | `entity.phantom.flap` @0.8 0.5 + `entity.vex.charge` @1.2 0.3 |
| fade out | `block.beacon.deactivate` @0.7 0.4 + `block.candle.extinguish` @0.8 0.6 |
| bolt | `entity.wither.shoot` @1.3 0.25 (quiet) + `block.soul_soil.step` @0.6 0.7 |

**AI version**: horror-trailer braam, demonic voice "You will die", sub drop on every cast.

---

## Cross-style rules

- Big abilities: one more layer, not louder layers.
- Cooldown-ready sounds: one tiny click or chime, quiet, only if the player can't
  see the HUD (otherwise skip; vanilla gives no "ready" sound for most things).
- Charging/channel: a quiet loop plus a separate release sound; the release is
  louder than the loop.
- Hit confirm on targets: reuse vanilla hurt sounds of the target; add at most one
  quiet style layer.
- Status effects: vanilla effects have no ongoing sound. Apply/expire at most.
