# Comfort and safety of screen effects

## Flash limits

| Rule | Source |
|---|---|
| No more than 3 flashes in any one second | WCAG 2.3.1, Xbox guideline 118 |
| A flash is a change of 10 percent of full brightness and back, if the darker side is below 0.8 | both |
| The area limit is about 25 percent of a 10-degree field (WCAG), about 20 percent of the screen (Xbox). A full-screen effect is always over it | both |
| Saturated red is its own case: red share R/(R+G+B) of 0.8 or more | Xbox |
| Large stripes with strong contrast can also be a trigger | Xbox |

House limit, stricter so that two mods together stay safe: **one full-screen brightness change per second**
(20 ticks), one impact frame per finisher, no strobing between normal and inverted. The two pages of a heavy hit go dark, light and
back to normal in 3 ticks. That is one event and uses up the whole second.

At 20 ticks per second a picture that alternates every 2 ticks flashes 5 times per second. Hold it.

## Design choices that lower the risk

- Impact frame: Paper at 0.80, 0.75, 0.66 instead of white. In the preview scene the mean brightness goes
  from 0.32 to 0.26, so the frame is darker than daylight. At night the default `Low` and `High` give an
  almost black frame; use 0.10 and 0.30, and keep Paper below 0.5.
- Hit edge: multiply the scene by a dull red on one side only. Never fill the screen with red.
- Domain palette: it changes the brightness once in, once out, spread over 10 ticks.
- No speed lines with even spacing across the whole screen.

## Motion

- Every offset is multiplied by the vanilla slider. With the slider at 0, `Push` is 0 and the shockwave only
  leaves a thin shade line. If even that is unwanted, skip the effect at 0.
- No constant wobble. Vanilla nausea is the only effect that bends the view for long, and it has the slider.
- Do not add camera shake, FOV change and screen distortion to the same event. Pick one. The exception is the heavy hit
  (`references/screen-heavy-hit.md`): all three for 7 ticks, each on its vanilla slider, on one hit in many.

## Vanilla settings to respect

| Setting (en_us) | Mojang name | Use |
|---|---|---|
| Distortion Effects | `options.screenEffectScale()` 0..1 | scale every push |
| Hide Lightning Flashes | `options.hideLightningFlash()` | no impact frame, no flash |
| Darkness Pulsing | `options.darknessEffectScale()` | scale pulsing vignettes |
| Damage Tilt | `options.damageTiltStrength()` | scale hit edges that go with a camera tilt |
| FOV Effects | `options.fovEffectScale()` | scale any zoom |

## Own config, client side

```
screenEffects = true        # everything in ScreenFx
screenFlashes = true        # impact frames
```

Show both in the config screen, not only in a file. Check that each ability still tells the player what
happened with both off: sound, sprite in the world, HUD icon.
