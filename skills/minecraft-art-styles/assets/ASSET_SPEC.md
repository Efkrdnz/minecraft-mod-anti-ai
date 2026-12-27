# Asset spec for every style folder `assets/<id>/`

Every style ships the same 6 `.grid` files (format: `../minecraft-pixel-art/scripts/pixelgrid.py`)
so `scripts/render_gallery.py` can compose them. Sizes are fixed:

| File | Size | Frames | What |
|---|---|---|---|
| `panel.grid` | 32x32 | 1 | nine-slice panel source; border region = outer 8 px on every side (corners 8x8 may hold ornaments; edges 8px deep must tile when repeated; the 16x16 center must tile too) |
| `bar.grid` | 48x7 | 2 | frame 0 = empty gauge, frame 1 = full gauge (same frame, filled); fill is cropped left→right in game |
| `resource_icon.grid` | 9x9 | 3 | frame 0 full, frame 1 half (left half filled), frame 2 empty; HUD row icon, spaced 8 px |
| `slot.grid` | 18x18 | 2 | frame 0 normal ability slot frame (16x16 transparent or face-colored center at +1,+1), frame 1 "ready" flash variant |
| `ability_icon.grid` | 16x16 | 1 | a signature ability icon for the style |
| `particle.grid` | 8x8 | 4 | signature particle, frame-animated (birth → peak → break up → fade) |

Rules for all of them
- Max ~12 colors per file, ramps hue-shifted, light from top-left.
- Hard alpha only (transparent or opaque).
- Outline = dark shade of the object's own ramp, not #000000 (vanilla style may use #000000 on the outermost panel edge only).
- No noise, no dither checkerboards, no smooth gradient runs (6+ px of tiny steps).
- Must pass `texture_lint.py` when rendered (the gallery script checks).
