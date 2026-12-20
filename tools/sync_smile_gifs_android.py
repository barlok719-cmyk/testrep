#!/usr/bin/env python3
"""Copy pack GIFs → composeApp/src/androidMain/assets/smiles/ for Coil playback."""
from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "assets" / "packs" / "icq_animated"
DST = ROOT / "composeApp" / "src" / "androidMain" / "assets" / "smiles"

def main() -> None:
    if not SRC.is_dir():
        print("no pack dir", SRC)
        return
    DST.mkdir(parents=True, exist_ok=True)
    n = 0
    for p in sorted(SRC.glob("*.gif")):
        shutil.copy2(p, DST / p.name)
        n += 1
    print(f"synced {n} gifs → {DST}")

if __name__ == "__main__":
    main()
