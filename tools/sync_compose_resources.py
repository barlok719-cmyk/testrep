#!/usr/bin/env python3
"""Copy atlas PNGs/JSON into composeApp composeResources."""
from pathlib import Path
import shutil
import sys

ROOT = Path(__file__).resolve().parents[1]
ATLAS = ROOT / "assets" / "atlas"
DRAWABLE = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "drawable"
FILES = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "files"

def main() -> None:
    if not ATLAS.is_dir():
        sys.exit("Run tools/build_atlas.py first")
    DRAWABLE.mkdir(parents=True, exist_ok=True)
    FILES.mkdir(parents=True, exist_ok=True)
    n = 0
    for p in ATLAS.glob("*.png"):
        shutil.copy2(p, DRAWABLE / p.name)
        n += 1
        print("drawable", p.name)
    # Brand logo (must survive atlas-only workflows)
    brand_logo = ROOT / "assets" / "brand" / "icons" / "logo_clean.png"
    if not brand_logo.is_file():
        brand_logo = ROOT / "assets" / "brand" / "icons" / "logo.png"
    if brand_logo.is_file():
        dest = DRAWABLE / "zombiq_logo.png"
        shutil.copy2(brand_logo, dest)
        n += 1
        print("drawable zombiq_logo.png (brand)")
    for p in ATLAS.glob("*.json"):
        shutil.copy2(p, FILES / p.name)
        print("files", p.name)
    print(f"Synced {n} PNGs")

if __name__ == "__main__":
    main()
