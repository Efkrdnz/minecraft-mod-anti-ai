# Sources and open points

- A short tutorial video on a layered sword slash in Unity VFX Graph, supplied by the user. Seen as stills at 30 frames per second; its sound was not heard.
  Only the technique was used. Its textures, art and names are not in this skill: every map, ramp and sheet here was drawn by `scripts/draw_maps.py`.
- Render types, vertex calls, shader registration and the shader pack rule: as recorded in `minecraft-shader-vfx` and `minecraft-client-vfx`, not checked again.

## Checked

- `shader_check.py`: both programs compile and link for 1.20.1 and 1.21.1. `style_lint.py`: no failures. One software driver (Mesa llvmpipe).
- `slash_scene.py`: all six looks from behind, from the front and in first person, four of them again with the baked sheets, first person at night.
- `SlashAttack` again on stand-in classes after the merge: hits in order, a counter-swing started by a hit, a portal in the middle of a swing.
- The nine baked sheets equal a new bake, pixel for pixel.
- Java against stand-in classes for 1.20.1 and 1.21.1: compiles; hits come right, front, left on ticks 1, 2, 3; targets behind and out of reach are spared;
  one packet per swing and one per hit; every look ends on time with the shader path and with the sheet path.

## Not checked

- Anything in Minecraft: a real compile, looks, frame time, two clients, water, a real Iris or Oculus pack, NVIDIA, AMD and macOS drivers.
- Fabric events ran nowhere. All lines of `hookup.md` were put into the three loader folders as written: no name or type error between our own classes.
- The weapon table in `tuning.md` apart from the sword, and the ideas for other stroke maps.
