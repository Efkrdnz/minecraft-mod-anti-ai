#!/usr/bin/env python3
"""Write the ramp sheet of the attack shaders, textures/vfx/ramps.png: 8 columns by 16 rows. Row = element, column = step.

Columns: 0 rim or shadow, 1 shade, 2 body, 3 light, 4 hot, 5 accent, 6 and 7 spare (copies of 4 and 5).
Each ramp shifts its hue as it gets lighter. Edit the list, run the script, press F3+T in game.
"""
import sys
from pathlib import Path
from PIL import Image

RAMPS = [
    ("steel",   "2b2f3a 5b6675 93a3ad cfdad8 f7f8ee c9b26a"),
    ("ember",   "3a1418 8c2a1b d9601f f4a637 fdeea4 6a4a52"),
    ("frost",   "1c2d4c 34608c 5ea3c4 a8dbe2 f0fbf5 8d86c9"),
    ("storm",   "2a2350 4f4a9c 7f86d8 b9cdf5 fbfbe6 f2d25c"),
    ("void",    "150f24 3d1f5c 7a3592 c76bb4 f7cfd8 4fb39b"),
    ("venom",   "1d2b1c 3d6128 7a9a2e b9cc4b f0f3a6 7d4b86"),
    ("rose",    "36142b 822a50 cf4d6b f0918a fce3cf 5c7f8f"),
    ("gold",    "47280f 94591b d09a2f efd062 fdf6c8 a34a3c"),
    ("ink",     "0d0f16 262b38 4c5667 98a59f eef0dd c7583b"),
    ("tide",    "0f2f3a 1d5f66 2f9a8d 7ccfae e3f5cf d98b6a"),
    ("dust",    "3a3129 63564a 8f806c b7a98f d6ccb4 7c8a63"),
    ("moss",    "20301f 3f5a2d 6d8a3c a5b85f dfe3a0 b5764a"),
]


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def main():
    here = Path(__file__).resolve().parent.parent
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else here / "assets" / "examplemod" / "textures" / "vfx" / "ramps.png"
    img = Image.new("RGBA", (8, 16), (255, 0, 255, 255))   # unused rows are magenta on purpose
    for y, (_, line) in enumerate(RAMPS):
        c = [rgb(h) for h in line.split()]
        c += [c[4], c[5]]
        for x in range(8):
            img.putpixel((x, y), c[x])
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    print(out, "rows:", ", ".join(f"{i} {n}" for i, (n, _) in enumerate(RAMPS)))


if __name__ == "__main__":
    main()
