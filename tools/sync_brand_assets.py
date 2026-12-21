#!/usr/bin/env python3
"""Decode assets/brand/*.b64 → drawable + mipmap."""
from pathlib import Path
import base64

ROOT = Path(__file__).resolve().parents[1]
BRAND = ROOT / "assets" / "brand"
DRAW = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "drawable"
RES = ROOT / "composeApp" / "src" / "androidMain" / "res"

def write(b64_path: Path, dest: Path):
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_bytes(base64.b64decode(b64_path.read_text().strip()))
    print(dest.relative_to(ROOT), dest.stat().st_size)

def main():
    for p in sorted(BRAND.glob("status_*.png.b64")):
        write(p, DRAW / p.name.replace(".b64", ""))
    if (BRAND / "zombiq_logo.png.b64").exists():
        write(BRAND / "zombiq_logo.png.b64", DRAW / "zombiq_logo.png")
    for dens in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
        f = BRAND / f"ic_launcher_{dens}.png.b64"
        if f.exists():
            write(f, RES / f"mipmap-{dens}" / "ic_launcher.png")

if __name__ == "__main__":
    main()
