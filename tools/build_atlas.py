#!/usr/bin/env python3
"""Build Compose sprite atlases from assets/theme/*.png

Outputs:
  assets/atlas/emoticons.png + emoticons.json
  assets/atlas/statuses.png  + statuses.json
  assets/atlas/icons16.png   + icons16.json
  assets/atlas/catalog.json

Requires: Pillow (PIL)

  python3 tools/build_atlas.py
"""
from __future__ import annotations

import json
import sys
from pathlib import Path
from struct import unpack

try:
    from PIL import Image
except ImportError:
    sys.exit("Pillow required: pip install Pillow")

ROOT = Path(__file__).resolve().parents[1]
THEME = ROOT / "assets" / "theme"
OUT = ROOT / "assets" / "atlas"


def load_png(path: Path) -> Image.Image:
    return Image.open(path).convert("RGBA")


def pack(names: list[str], out_png: Path, out_json: Path, cell: int, cols: int) -> None:
    images: list[tuple[str, Image.Image]] = []
    for n in names:
        p = THEME / f"{n}.png"
        if not p.exists():
            print(f"  skip missing {n}", file=sys.stderr)
            continue
        images.append((n, load_png(p)))
    if not images:
        return
    cols = min(cols, len(images))
    rows = (len(images) + cols - 1) // cols
    atlas = Image.new("RGBA", (cols * cell, rows * cell), (0, 0, 0, 0))
    frames = {}
    for i, (name, im) in enumerate(images):
        r, c = divmod(i, cols)
        x = c * cell + (cell - im.size[0]) // 2
        y = r * cell + (cell - im.size[1]) // 2
        atlas.paste(im, (x, y), im)
        frames[name] = {
            "x": c * cell,
            "y": r * cell,
            "w": cell,
            "h": cell,
            "srcW": im.size[0],
            "srcH": im.size[1],
            "index": i,
        }
    OUT.mkdir(parents=True, exist_ok=True)
    atlas.save(out_png, optimize=True)
    meta = {
        "image": out_png.name,
        "cell": cell,
        "columns": cols,
        "rows": rows,
        "count": len(frames),
        "frames": frames,
    }
    out_json.write_text(json.dumps(meta, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Wrote {out_png.relative_to(ROOT)} ({atlas.size[0]}x{atlas.size[1]}) frames={len(frames)}")


def main() -> None:
    if not THEME.is_dir():
        sys.exit(f"Missing {THEME} — run: python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets")

    emots = [f"emot{i}" for i in range(29)]
    pack(emots, OUT / "emoticons.png", OUT / "emoticons.json", cell=16, cols=8)

    statuses = [
        "StatusAvail", "StatusAway", "StatusBusy", "StatusNA", "StatusOff",
        "StatusUndefined", "Status_availoff",
        "aimStatus_avail", "aimStatus_away", "aimStatus_off", "aimStatus_unk",
        "phoneStatusavail",
        "Facebook_available", "Facebook_idle", "Facebook_medium", "Facebook_offline",
        "Twitter_medium", "ICQ_medium",
    ]
    pack(statuses, OUT / "statuses.png", OUT / "statuses.json", cell=16, cols=6)

    status_set = set(statuses) | set(emots)
    other16 = []
    for p in sorted(THEME.glob("*.png")):
        data = p.read_bytes()
        if len(data) < 24 or data[12:16] != b"IHDR":
            continue
        w, h = unpack(">II", data[16:24])
        if (w, h) == (16, 16) and p.stem not in status_set:
            other16.append(p.stem)
    pack(other16, OUT / "icons16.png", OUT / "icons16.json", cell=16, cols=8)

    catalog = {
        "atlases": {
            "emoticons": "emoticons.png",
            "statuses": "statuses.png",
            "icons16": "icons16.png",
        },
        "sounds": {
            "signIn": "SignIn.mp3",
            "contactSignIn": "ContactSignIn.mp3",
            "incomingIM": "IncomingIM.mp3",
            "outgoingIM": "OutgoingIM.mp3",
        },
        "standalone": {
            "loginBackground": "LoginBackground.png",
            "loginFailure": "LoginFaliure.png",
            "appIcon": "icq.png",
            "msgIcon": "MsgIcon.png",
            "searchIcon": "SearchIcon.png",
            "iconI": "IconI.png",
            "iconQuestion": "IconQuestion.png",
            "header": "Header2.png",
        },
    }
    (OUT / "catalog.json").write_text(json.dumps(catalog, indent=2) + "\n", encoding="utf-8")
    print("Wrote assets/atlas/catalog.json")


if __name__ == "__main__":
    main()
