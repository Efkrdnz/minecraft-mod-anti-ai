# Aim, first person, server

## The plane

`SlashShape.plane(cut, yaw, pitch)` gives the way of the blade at the middle of the swing (x), the way away from the attacker (y), and the
normal. It uses 70 percent of the pitch, at most 60 degrees, or a look down would bury the ring in the floor. Yaw and pitch are those of the
moment the swing began: the ring moves with the attacker but does not turn with the mouse.

The centre is at 55 percent of the attacker's height. A player's eyes are about 0.65 blocks above it, so in first person the ring
crosses the lower half of the screen. That is why `shownToOwnEyes()` returns true here and why no second first-person version is needed.

| View | What to check |
|---|---|
| first person, looking level | the stroke crosses below the crosshair, both ends leave the screen |
| first person, looking down 60 degrees | the front still shows, the rest may vanish in the ground |
| third person, behind | the face of the ring shows, not a line. If not, raise `lift` |
| another player, 10 blocks away | direction and length of the swing are clear |

Follow the arm: `toLeft` true goes with a right-handed first swing. For a combo use `LEVEL`, `BACKHAND`, `RISING`, then `CRIT` or a wide finisher.
For a left-handed player mirror the cut (`toLeft`, `turn` and `roll` negated) and decide that on the server.

If the mod plays an attack animation, start the swing on the frame where the arm begins to move fast, not on the wind-up. `minecraft-game-feel` has the timelines.

## What the server sends

| Packet | When | Holds |
|---|---|---|
| start of the look | once per swing, to everyone within 48 blocks, the attacker included | kind, attacker's id, yaw and pitch, seed, start tick |
| start of the line | once per target that took damage | kind, place, way of the blade as yaw and pitch, seed |

About 40 bytes each, through `ServerVfx` of `minecraft-client-vfx`. No packet per tick and no particles from the server.

## Hits

`SlashAttack.tick` runs once per server tick. A target is hit when the leading edge has passed its angle, it is within reach (`outer` plus
0.4 blocks) and in line of sight. A hit may start a counter-swing. The swing ends when the attacker dies or changes dimension. With `LEVEL` a target on the right is hit on tick 1, in front on tick 2, on the left on tick 3. Each target takes damage once per swing.

Decide these for the mod before you ship it:
- **Who may be hit.** The test spares teammates and spectators. Pets, villagers, armor stands and the PvP rules of a claim mod are up to you.
- **Damage.** `hurt` gets the number you pass. Enchantments, attack cooldown and weapon wear are not in it.
- **Several cuts, several hits.** For real multi-hits clear `done` per cut, and mind the 10 ticks of invulnerability after a hit.
- **Spam.** Check the cooldown on the server before you call `swing`.

## Latency

The attacker sees the slash one round trip after the click. On a good connection the arm animation, which moves at once, covers that. If it bothers, let the
client start the same look right away through `VfxManager.start` with a key of its own (a negative number), and leave the attacker out of the packet. Hits and impact line stay with the server.

## Sound

Swing on tick 0: `SoundEvents.PLAYER_ATTACK_SWEEP`, pitch 0.9 to 1.15 from the seed, 0.75 for a greatsword. Hit on the tick of the line: a dull, short
sound, `PLAYER_ATTACK_STRONG`, or `PLAYER_ATTACK_CRIT` for gold. Do not play a hit sound per target: the loudest two are enough.

## Cost

One swing asks for 14 to 28 quads per cut plus 8 to 18 sparks, in two or three draw calls shared by all swings on screen. Beyond 24 blocks the air and the sparks
are left out. Most of the ring's area is empty and thrown away by the shader, so the arc mesh matters in first person, where it is large.
