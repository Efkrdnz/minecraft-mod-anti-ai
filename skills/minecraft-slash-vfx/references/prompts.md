# Vague request to precise one

| Asked | Say this instead |
|---|---|
| "make a cool sword slash" / "havalı bir kılıç kesiği yap" | Use the layered slash. `LEVEL`, outer 42, span 250, life 12, iron ramp. Damage when the edge arrives, impact line only on a hit. |
| "combo" / "üçlü kombo" | `LEVEL`, `BACKHAND`, `RISING`, one per click. The server keeps the step and resets it after 20 ticks. |
| "critical hits should feel strong" / "kritik vuruş güçlü hissettirsin" | `CRIT`: same clock, gold stroke, 6 more sparks, pale air and pale line. Add 2 ticks of hit-stop from `minecraft-game-feel`. |
| "wolf claw attack" / "kurt pençesi" | `CLAW` for two paws, `RAKE` for one. Red ramp, soot air, second cut 2 ticks late, no mirror image. |
| "anime slash, like a water breathing style" / "anime tarzı kesik" | Redraw the stroke map as two overlapping waves with a foam edge, frost ramp, `Eat` 0.8, span 262. Invent the shape, do not trace a frame. |
| "it looks like a progress bar" / "dolan çubuk gibi duruyor" | Slide the map from behind the start (`uv.x + 1 - HEAD`), do not cut the finished arc off at an angle. |
| "it looks flat" / "düz duruyor" | Check the dark inner row, the bristles and the drop from flood to edge after tick 2. Do not add glow. |
| "add glow" / "parlasın" | Full-bright top shades, a hot flood of 3 ticks, darker shade next to it. No bloom, no additive quad. |
| "too long" / "çok uzun sürüyor" | Life 8 or 9 in `SlashLook` and `VfxKind`. The table skips stages by itself. |
