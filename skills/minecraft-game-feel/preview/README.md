# Before / after preview: minecraft-game-feel

Mockups drawn at game-pixel scale with Pillow, not in-game footage (this build
environment cannot download or run Minecraft).

- `slam_before_after.gif`: one ground slam, 1 frame = 1 tick (50 ms).
  Left, AI default: damage on key press, body never moves, mobs float straight
  up, perfect dust ring, 2 s of 6 px camera shake, chat message.
  Right, with the skill: 6-tick crouch wind-up, leap, land, 3-tick hit-stop,
  stepped 2 px camera dip, one knockback impulse outward with falloff, hit flash,
  debris, crack, hand-drawn shockwave sprite, cooldown sweep on a slot.
- `slam_before_after_keyframes.png`: 8 key ticks of the same, as a still strip.
- `timing_before_after.png`: tick timelines for slash, dash, ground slam, beam
  and summon, AI default vs the skill's timing table.
- `src/`: the scripts that drew them (`python3 slam_gif.py <out-prefix>`,
  `python3 timeline.py <out.png>`; need Pillow).
