#!/usr/bin/env bash
# Render the example grids with pixelgrid.py and lint them with texture_lint.py.
# Usage: bash render_examples.sh [out-dir]      (default: /tmp/books-tooltips-examples)
# Output mirrors a mod's assets folder so the lint applies the right rules
# (gui sprites vs item-size icons). Needs Python 3 + Pillow.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
SKILLS="$(cd "$HERE/../.." && pwd)"
PG="$SKILLS/minecraft-pixel-art/scripts/pixelgrid.py"
LINT="$SKILLS/minecraft-pixel-art/scripts/texture_lint.py"
OUT="${1:-/tmp/books-tooltips-examples}"
TEX="$OUT/assets/mymod/textures"
PREV="$OUT/previews"
mkdir -p "$TEX/gui/sprites/book" "$TEX/gui/advancements/backgrounds" "$TEX/item/book_icons" "$PREV"

python3 "$PG" "$HERE/grids/book_frame_rustic.grid" -o "$TEX/gui/sprites/book/frame"
printf '{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}\n' \
  > "$TEX/gui/sprites/book/frame.png.mcmeta"
python3 "$PG" "$HERE/grids/page_arrow.grid" -o "$TEX/gui/sprites/book/page_forward"
mv "$TEX/gui/sprites/book/page_forward_1.png" "$TEX/gui/sprites/book/page_forward_highlighted.png"
mv "$TEX/gui/sprites/book/page_forward_0.png" "$TEX/gui/sprites/book/page_forward.png"
python3 "$PG" "$HERE/grids/category_icons.grid" -o "$TEX/item/book_icons/icon"
python3 "$PG" "$HERE/grids/adv_tile_runic.grid" -o "$TEX/gui/advancements/backgrounds/runic"

for g in "$HERE"/grids/*.grid; do
  python3 "$PG" "$g" -o "$PREV/$(basename "$g" .grid)" --preview 12 >/dev/null
done
find "$PREV" -name '*.png' ! -name '*_preview.png' -delete

python3 "$LINT" "$TEX" --strict
echo "previews: $PREV"
