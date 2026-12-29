# What vanilla and good stylized effects teach here

What was read is in `references/sources.md`. "Inferred" marks conclusions drawn for this folder.

| Source | What it does | What to take from it |
|---|---|---|
| World border | Flat walls with thin diagonal stripes that drift slowly. Aqua, green while growing, red while shrinking. Seen only when you come near | A barrier may be almost invisible while idle. State is a colour change, not a stronger glow. `ward_dome` breaks the stripes, because a border is a machine and a spell is not |
| End portal | Repeats one star picture in many layers. Since 1.11 fixed to the screen, not to the world | Layers make depth. Fixed to the screen it swims when you turn, so `z_void` uses real depths behind the surface |
| Conduit | A few textured boxes: shell, cage, wind in two directions, an eye that opens and closes. No sphere anywhere | Even a round idea is built from flat, drawn faces. A second state is a second drawing |
| Beacon beam | Textured beam up to 2048 blocks high | Long things are scrolling textures (`references/attack-beam.md`) |
| League of Legends VFX guide (summary read) | One primary element carries the gameplay, the rest is lower in value and contrast. No pure black or white. Peak in the first quarter, then fade. No photo textures or noisy detail | The rim of a zone and the lip of a rift are primary. Everything else stays in the two dark steps |
| FFXIV artists on job effects (interview) | Constant effects get tighter limits than effects that play once. Protection areas must show what they protect | An aura is weaker than any attack. A dome shows its foot |
| Blightbound breakdown | Flat drawn art on overlapping planes at different angles, meshes only where depth is needed | Cards for aura and curtain. A shell only for dome and domain |
| Shield studies on realtimevfx | Calm idle, impacts excite the surface at the point of the hit. One author skipped the edge glow because the shield must work from inside | Hits have a place. No edge glow anywhere |
| Magic circle study on realtimevfx | The star appears along its drawing path, stored as a gradient in a texture. Rune text gets a new offset every time | The stroke order map of `ground_sigil` |
| Shield and card study (Sketch 16) | Feedback: too linear, everything enters together, bring parts in one by one | 0 to 6 ticks of delay per plate |

## How a stylized engine effect is translated

| In Unity or Unreal | Here | Why |
|---|---|---|
| Sphere with fresnel | loose plates, or a sparse dented shell | fresnel draws a perfect circle around everything |
| Depth fade line where the shield meets the ground | an uneven foot in the lowest texels of the mesh | needs no depth texture, survives more setups |
| Soft noise dissolve with a glowing edge | clumps in four steps, one bright texel at the front | a smooth threshold with a glow is the best known look of a generated effect |
| Polar coordinates for circles | a drawn map, or the block outline | polar shapes repeat around the centre |
| Bloom | one bright colour on few texels | no haze in Minecraft |
| Panning noise | whole texels on held frames, different speeds per row | sliding noise looks like water on glass |
| Sine pulse | held states of unequal length | a pulse is what the eye notices as a loop |

## Common mistakes in this group, and the check

| Look | Cause | Fix |
|---|---|---|
| perfect ring | `abs(length(uv) - r)` | block outline or drawn map |
| flower, gear, star | `sin(angle * 8)` | unequal sectors (`asy_sector`), one of them much larger |
| marble | noise in more than 4 colours or without a threshold | 4 colours, cells of 4 texels or more |
| soap bubble | shell visible everywhere at the same strength | bare areas, dense only near viewer and ground |
| screensaver | everything rotates | nothing rotates. Turn a mark once, at the cast |
| static | noise per texel, new every frame | clumps, held 2 ticks or more |
| fog in your face | the effect is built round the camera | the lane and height rules in `references/zone.md`, section 6 |
| flicker on the ground | decal in the same plane as the block | lift 0.02 and polygon offset, one quad per block |
| shimmer far away | texels smaller than a pixel | `z_density()` |
