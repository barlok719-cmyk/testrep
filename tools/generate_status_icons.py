#!/usr/bin/env python3
"""Generate neon-style status icons (no external assets)."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "drawable"
SIZE = 96

def glow_circle(color, symbol: str, name: str):
    im = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    cx = cy = SIZE // 2
    r, g, b = color
    for i, alpha in [(44, 40), (38, 70), (32, 120)]:
        d.ellipse((cx - i, cy - i, cx + i, cy + i), fill=(r, g, b, alpha))
    d.ellipse((cx - 28, cy - 28, cx + 28, cy + 28), fill=(r, g, b, 255))
    d.ellipse((cx - 28, cy - 28, cx + 28, cy + 28), outline=(255, 255, 255, 200), width=2)
    if symbol == "check":
        d.line([(cx - 12, cy), (cx - 4, cy + 12), (cx + 14, cy - 12)], fill=(255, 255, 255, 255), width=5)
    elif symbol == "clock":
        d.ellipse((cx - 12, cy - 12, cx + 12, cy + 12), outline=(255, 255, 255, 255), width=3)
        d.line([(cx, cy), (cx, cy - 8)], fill=(255, 255, 255, 255), width=3)
        d.line([(cx, cy), (cx + 7, cy + 4)], fill=(255, 255, 255, 255), width=3)
    elif symbol == "dash":
        d.line([(cx - 14, cy), (cx + 14, cy)], fill=(255, 255, 255, 255), width=6)
    elif symbol == "zzz":
        d.line([(cx - 10, cy - 8), (cx + 6, cy - 8)], fill=(255, 255, 255, 255), width=3)
        d.line([(cx + 6, cy - 8), (cx - 10, cy + 2)], fill=(255, 255, 255, 255), width=3)
        d.line([(cx - 10, cy + 2), (cx + 6, cy + 2)], fill=(255, 255, 255, 255), width=3)
    elif symbol == "x":
        d.line([(cx - 12, cy - 12), (cx + 12, cy + 12)], fill=(255, 255, 255, 255), width=5)
        d.line([(cx + 12, cy - 12), (cx - 12, cy + 12)], fill=(255, 255, 255, 255), width=5)
    OUT.mkdir(parents=True, exist_ok=True)
    path = OUT / f"{name}.png"
    im.save(path, "PNG")
    print(path.relative_to(ROOT), path.stat().st_size)

def main():
    glow_circle((80, 220, 90), "check", "status_available")
    glow_circle((255, 170, 40), "clock", "status_away")
    glow_circle((230, 70, 70), "dash", "status_busy")
    glow_circle((140, 110, 220), "zzz", "status_na")
    glow_circle((90, 95, 105), "x", "status_offline")

if __name__ == "__main__":
    main()
