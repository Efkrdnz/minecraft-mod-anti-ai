# Impact burst

**Reads as** the hit landing, and from which side. It is the most used effect in the mod, so it is also the
one that must stay small.

| Layer | Quad | What |
|---|---|---|
| Star | billboard at the contact point, +x turned along the blow, 24x24 or 40x40 | `impact_burst` |
| Chips | 3 to 8 particles of the target's material, in a cone along the blow | block or sprite particles |

Spawn it 0.3 blocks in front of the target towards the attacker, or half of it hides in the body.

**Uniform**: `Spikes` 7. **knob** 1 adds the dark tick. **Ramp**: the attack's element, or `steel` for weapons.

| Tick (life 6) | Shape |
|---|---|
| 0 | a solid hot star at two thirds of its size |
| 1 | full size. Normal: ramp from hot to body. Finisher: the inside turns dark, only the rim stays hot |
| 2 | the middle opens, off centre |
| 3-5 | the spikes fly on as loose shards and shrink |

**Weight comes from time, not from size:**

| Hit | Size | Life | knob | Extra |
|---|---|---|---|---|
| light | 24 | 6 | 0 | none |
| heavy | 32 | 7 | 0 | knockback delayed by 1 tick |
| finisher | 40 | 8 | 1 | target held 2-3 ticks, 4-tick shake for the attacker (`minecraft-game-feel`) |

A longer life stretches the first stages too, so a finisher holds its solid tick and its dark tick for 1 to 2
ticks each. That is the anime impact frame, kept on a 2.5-block quad. The full-screen version is in `references/screen.md`.

**Flash safety**: the solid tick followed by the dark tick is one flash. WCAG allows at most three in any
second. One dark tick per combo and one per beam stays far below that. Offer a config switch that sets `knob` to 0.
**Breaks the symmetry**: spike 0 is always the longest and points along the blow, spikes on the attacker's
side are cut short, angle, length and width are uneven, the hole is lumpy.
**Sound**: on tick 0, together with the damage tick. Material sound plus one element layer.
**Fallback**: `textures/vfx/fallback/impact_burst_<row>.png` (baked without the dark tick).
**Sprite is better** for a mod with one signature hit mark: draw it once, 6 frames, and use it everywhere.
