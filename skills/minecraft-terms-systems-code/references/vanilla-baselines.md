# Vanilla numbers to balance against (Java Edition)

Tiers and swords are from the Minecraft Wiki. Check the wiki for your exact version before you quote a number.

| Tier | Durability | Mining speed | Sword damage | Sword DPS (1.6 attacks/s) | Enchantability |
|---|---|---|---|---|---|
| Wood | 59 | 2 | 4 | 6.4 | 15 |
| Stone | 131 | 4 | 5 | 8.0 | 5 |
| Iron | 250 | 6 | 6 | 9.6 | 14 |
| Gold | 32 | 12 | 4 | 6.4 | 22 |
| Diamond | 1561 | 8 | 7 | 11.2 | 10 |
| Netherite | 2031 | 9 | 8 | 12.8 | 15 |

Bow: 6 damage at full draw, up to 11 with the critical charge (about 9 on average), 1 second to draw, 384 uses.

| Full set | Armor | Toughness |
|---|---|---|
| Leather | 7 | 0 |
| Gold | 11 | 0 |
| Iron | 15 | 0 |
| Diamond | 20 | 8 |
| Netherite | 20 | 12 |

Damage after armor, before enchantments:
`damage * (1 - min(20, max(armor / 5, armor - 4 * damage / (toughness + 8))) / 25)`

Protection enchantments: 4% per level, capped at 80% in total.

## Hits to kill a 20-health target
Calculated from the formula above. Full-charge hits, no criticals, no enchantments, no healing.

| Damage per hit | No armor | Full iron | Full diamond | Full netherite |
|---|---|---|---|---|
| 5 | 4 | 8 | 16 | 17 |
| 6 | 4 | 7 | 13 | 14 |
| 7 | 3 | 6 | 11 | 12 |
| 8 | 3 | 5 | 9 | 10 |
| 9 | 3 | 4 | 8 | 9 |
| 10 | 2 | 4 | 7 | 8 |
| 12 | 2 | 3 | 6 | 6 |
| 14 | 2 | 3 | 5 | 5 |
| 16 | 2 | 2 | 4 | 4 |

How to read it:
- Going from 9 to 10 damage saves a hit on an unarmored player. Going from 7 to 9 does not.
- Doubling damage from 8 to 16 cuts hits on diamond armor from 9 to 4, more than half, because big hits get through armor better. High single-hit damage is stronger in PvP than its DPS suggests.

## Units
- 1 heart = 2 health. Player health is 20.
- 20 ticks = 1 second. One in-game day = 24000 ticks = 20 minutes.
