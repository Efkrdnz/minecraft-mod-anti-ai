#!/usr/bin/env python3
"""compose_screen.py - build a container/machine screen texture from hand-drawn parts.

You draw the parts as .grid files (format: minecraft-pixel-art/scripts/pixelgrid.py):
a nine-slice panel, a slot frame, widgets (arrow, flame, gauge, tank...). This script
puts them together at exact pixel positions from a small JSON layout, so the slot grid,
player inventory and widget UVs are always right. It does not invent any pixels: every
pixel comes from one of your grids, placed whole (corners), or tiled whole (nine-slice
edges and center, cropped at the end like the game's tiled nine-slice does).

Layout (paths relative to the layout file; slot coordinates are MENU coordinates, i.e.
the top-left of the 16x16 item area, the same numbers you pass to `new Slot(...)`):

{
  "name": "kiln",
  "size": [176, 166],                       # imageWidth, imageHeight
  "sheet": 256,                             # 1.20.1-style sheet size (power of two)
  "panel": {"grid": "../grids/vanilla_panel.grid", "frame": 0, "border": 8},
  "slot":  {"grid": "../grids/slots.grid", "frame": 0},
  "slots": [[35, 17], [53, 17], [44, 53]],  # container slots, 18x18 frame at (x-1, y-1)
  "big_slots": {"grid": "../grids/big_slot.grid", "frame": 0, "at": [[116, 35]]},
                                            # 26x26 frame at (x-5, y-5)
  "player_inventory": [8, 84],              # 3x9 + hotbar 4px below (omit for none)
  "parts":  [{"grid": "...", "frame": 0, "at": [x, y]}],   # baked into the background
  "states": [{"id": "lit_progress", "grid": "...", "frame": 1,
              "uv": [176, 0], "at": [45, 36]}]             # drawn by code at runtime
}

Writes into the output folder:
  <name>.png                 sheet: background at (0,0) + every state at its uv (1.20.1 blit)
  <name>_background.png      background alone, exact size (1.20.2+ background texture)
  sprites/<id>.png           every state alone (1.20.2+ GUI sprites, textures/gui/sprites/...)
  <name>_full_preview.png    background with every state drawn at "at", upscaled
  <name>_layout.txt          slot positions and blit/blitSprite numbers to paste into code

Usage:
  python compose_screen.py layout.json -o out/ [--preview 4]

Needs Pillow and ../../minecraft-pixel-art/scripts/pixelgrid.py next to this skill.
"""
import argparse
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "..", "minecraft-pixel-art", "scripts"))
try:
    from PIL import Image
    from pixelgrid import parse_grid, render
except ImportError as e:  # noqa: F841
    sys.exit("compose_screen.py needs Pillow and minecraft-pixel-art/scripts/pixelgrid.py "
             "(install the whole skill set; python -m pip install pillow)")

warnings = []


def load(base, spec):
    path = os.path.join(base, spec["grid"])
    palette, frames, w, h = parse_grid(path)
    f = spec.get("frame", 0)
    if f >= len(frames):
        raise ValueError(f"{spec['grid']}: has {len(frames)} frames, asked for frame {f}")
    return render(frames[f], palette, w, h)


def nine_slice(src, width, height, b):
    """Corners copied whole; edges and center tiled whole, last tile cropped."""
    sw, sh = src.size
    if sw <= 2 * b or sh <= 2 * b:
        raise ValueError(f"panel {sw}x{sh} too small for border {b}")
    out = Image.new("RGBA", (width, height))
    mw, mh = sw - 2 * b, sh - 2 * b            # middle segment of the source
    tw, th = width - 2 * b, height - 2 * b     # middle area of the target

    def tile(region, x0, y0, w, h):
        piece = src.crop(region)
        pw, ph = piece.size
        for y in range(0, h, ph):
            for x in range(0, w, pw):
                cw, ch = min(pw, w - x), min(ph, h - y)
                out.paste(piece.crop((0, 0, cw, ch)), (x0 + x, y0 + y))

    # corners
    out.paste(src.crop((0, 0, b, b)), (0, 0))
    out.paste(src.crop((sw - b, 0, sw, b)), (width - b, 0))
    out.paste(src.crop((0, sh - b, b, sh)), (0, height - b))
    out.paste(src.crop((sw - b, sh - b, sw, sh)), (width - b, height - b))
    # edges
    tile((b, 0, b + mw, b), b, 0, tw, b)
    tile((b, sh - b, b + mw, sh), b, height - b, tw, b)
    tile((0, b, b, b + mh), 0, b, b, th)
    tile((sw - b, b, sw, b + mh), width - b, b, b, th)
    # center
    tile((b, b, b + mw, b + mh), b, b, tw, th)
    return out


def boxes_overlap(a, b):
    return a[0] < b[2] and b[0] < a[2] and a[1] < b[3] and b[1] < a[3]


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("layout")
    ap.add_argument("-o", "--out", required=True)
    ap.add_argument("--preview", type=int, default=4)
    a = ap.parse_args()

    base = os.path.dirname(os.path.abspath(a.layout))
    with open(a.layout, encoding="utf-8") as f:
        L = json.load(f)
    name = L["name"]
    W, H = L["size"]
    sheet_size = L.get("sheet", 256)
    if W > 256 or H > 256:
        warnings.append(f"{W}x{H}: larger than 256; check it fits a 480x270 screen (1080p at GUI scale 4) with any side tabs")
    if W % 2 or H % 2:
        warnings.append(f"{W}x{H}: odd size; leftPos = (width - imageWidth) / 2 then lands on half pixels at some scales")

    p = L["panel"]
    bg = nine_slice(load(base, p), W, H, p.get("border", 8))

    taken = []  # boxes of item areas, to catch overlaps

    def put_item_area(x, y, what):
        box = (x, y, x + 16, y + 16)
        for o, ow in taken:
            if boxes_overlap(box, o):
                warnings.append(f"{what} at ({x},{y}) overlaps {ow}")
        taken.append((box, f"{what} at ({x},{y})"))
        if x < 1 or y < 1 or x + 17 > W or y + 17 > H:
            warnings.append(f"{what} at ({x},{y}) is outside the panel")

    slot_img = load(base, L["slot"]) if "slot" in L else None
    slot_list = [tuple(s) for s in L.get("slots", [])]
    pinv = L.get("player_inventory")
    inv_list = []
    if pinv:
        px, py = pinv
        for r in range(3):
            for c in range(9):
                inv_list.append((px + c * 18, py + r * 18))
        for c in range(9):
            inv_list.append((px + c * 18, py + 58))
        if px != 8:
            warnings.append(f"player inventory x={px}: vanilla uses 8; players notice a shifted inventory")
        if H - (py + 58 + 16) not in range(6, 10):
            warnings.append(f"hotbar bottom margin is {H - (py + 74)}px; vanilla leaves 8 (imageHeight = inventory y + 82)")
    for i, (x, y) in enumerate(slot_list + inv_list):
        put_item_area(x, y, "slot" if i < len(slot_list) else "player slot")
        if slot_img:
            bg.alpha_composite(slot_img, (x - 1, y - 1))
    # loose container slots should sit on an 18px pitch with each other when in a row/column
    for (x1, y1) in slot_list:
        for (x2, y2) in slot_list:
            if y1 == y2 and x1 != x2 and abs(x1 - x2) < 18:
                warnings.append(f"slots ({x1},{y1}) and ({x2},{y2}) closer than 18px")

    bs = L.get("big_slots")
    if bs:
        img = load(base, bs)
        ox = (img.width - 16) // 2
        for x, y in bs["at"]:
            put_item_area(x, y, "big slot")
            bg.alpha_composite(img, (x - ox, y - ox))

    for part in L.get("parts", []):
        img = load(base, part)
        x, y = part["at"]
        if x < 0 or y < 0 or x + img.width > W or y + img.height > H:
            warnings.append(f"part {part['grid']} at ({x},{y}) goes outside the panel")
        bg.alpha_composite(img, (x, y))

    os.makedirs(os.path.join(a.out, "sprites"), exist_ok=True)
    bg_path = os.path.join(a.out, f"{name}_background.png")
    bg.save(bg_path)

    sheet = Image.new("RGBA", (sheet_size, sheet_size))
    sheet.paste(bg, (0, 0))
    used = [(0, 0, W, H, "background")]
    full = bg.copy()
    lines = [f"# {name}: imageWidth = {W}, imageHeight = {H}",
             "# title at (8, 6), inventory label at (8, imageHeight - 94), color 0x404040, no shadow",
             "", "## container slots (menu coordinates)"]
    for i, (x, y) in enumerate(slot_list):
        lines.append(f"addSlot(new Slot(container, {i}, {x}, {y}));")
    if bs:
        for j, (x, y) in enumerate(bs["at"]):
            lines.append(f"addSlot(new YourOutputSlot(container, {len(slot_list) + j}, {x}, {y}));  // big slot, take-only")
    if pinv:
        lines.append(f"// player inventory at ({pinv[0]}, {pinv[1]}), hotbar at ({pinv[0]}, {pinv[1] + 58})")
    lines += ["", "## runtime states"]
    for st in L.get("states", []):
        img = load(base, st)
        u, v = st["uv"]
        box = (u, v, u + img.width, v + img.height)
        for ub in used:
            if boxes_overlap(box, ub[:4]):
                warnings.append(f"state {st['id']} uv ({u},{v}) overlaps {ub[4]} on the sheet")
        if box[2] > sheet_size or box[3] > sheet_size:
            warnings.append(f"state {st['id']} does not fit on the {sheet_size} sheet")
        used.append(box + (st["id"],))
        sheet.alpha_composite(img, (u, v))
        img.save(os.path.join(a.out, "sprites", f"{st['id']}.png"))
        at = st.get("at")
        if at:
            full.alpha_composite(img, tuple(at))
            lines.append(f"{st['id']}: {img.width}x{img.height}, screen offset ({at[0]}, {at[1]}), "
                         f"1.20.1 uv ({u}, {v}) on the {sheet_size} sheet, 1.20.2+ sprite '<modid>:{st.get('sprite_path', 'container/' + name + '/' + st['id'])}'")
        else:
            lines.append(f"{st['id']}: {img.width}x{img.height}, uv ({u}, {v})")
    sheet_path = os.path.join(a.out, f"{name}.png")
    sheet.save(sheet_path)

    s = max(1, a.preview)
    full.resize((W * s, H * s), Image.NEAREST).save(os.path.join(a.out, f"{name}_full_preview.png"))
    if warnings:
        lines += ["", "## warnings"] + [f"- {w}" for w in warnings]
    with open(os.path.join(a.out, f"{name}_layout.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")

    for w in warnings:
        print("warning:", w, file=sys.stderr)
    print(sheet_path)
    print(bg_path)
    print(os.path.join(a.out, f"{name}_full_preview.png"))


if __name__ == "__main__":
    try:
        main()
    except (ValueError, KeyError) as e:
        sys.exit(f"error: {e}")
