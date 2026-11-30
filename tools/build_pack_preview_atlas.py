#!/usr/bin/env python3
"""Build first-frame atlas for Smiles for ICQ pack."""
from pathlib import Path
import sys
try:
    from PIL import Image
except ImportError:
    sys.exit("pip install Pillow")

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "assets" / "packs" / "icq_animated"
OUT = SRC / "preview_atlas.png"
DRAWABLE = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "drawable" / "pack_icq_animated_preview.png"
COLS, CELL, COUNT = 15, 32, 210

def letter(i):
    return f"{chr(ord('a')+i//26)}{chr(ord('a')+i%26)}.gif"

def main():
    if not (SRC / "_define.ini").exists():
        sys.exit("Run tools/unpack_smiles_pack.py first")
    cells = []
    for i in range(COUNT):
        im = Image.open(SRC / letter(i))
        im.seek(0)
        fr = im.convert("RGBA")
        fr.thumbnail((CELL, CELL), Image.Resampling.NEAREST)
        c = Image.new("RGBA", (CELL, CELL), (0, 0, 0, 0))
        c.paste(fr, ((CELL - fr.width)//2, (CELL - fr.height)//2), fr)
        cells.append(c)
    rows = (COUNT + COLS - 1) // COLS
    atlas = Image.new("RGBA", (COLS * CELL, rows * CELL), (0, 0, 0, 0))
    for i, c in enumerate(cells):
        r, col = divmod(i, COLS)
        atlas.paste(c, (col * CELL, r * CELL), c)
    atlas.save(OUT)
    DRAWABLE.parent.mkdir(parents=True, exist_ok=True)
    atlas.save(DRAWABLE)
    print("wrote", OUT, DRAWABLE, atlas.size)

if __name__ == "__main__":
    main()
