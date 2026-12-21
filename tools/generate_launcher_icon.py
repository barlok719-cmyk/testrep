#!/usr/bin/env python3
"""Generate mipmap ic_launcher if missing (neon green badge)."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "composeApp" / "src" / "androidMain" / "res"
SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

def make_icon(size: int) -> Image.Image:
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    pad = max(2, size // 16)
    # rounded square bg
    d.rounded_rectangle(
        (pad, pad, size - pad - 1, size - pad - 1),
        radius=size // 5,
        fill=(12, 40, 18, 255),
        outline=(80, 255, 100, 255),
        width=max(2, size // 24),
    )
    # inner glow circle
    m = size // 2
    r = size // 3
    d.ellipse((m - r, m - r, m + r, m + r), fill=(60, 200, 80, 255))
    # letter Z
    try:
        font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", size // 2)
    except Exception:
        font = ImageFont.load_default()
    text = "Z"
    bbox = d.textbbox((0, 0), text, font=font)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    d.text(((size - tw) / 2 - bbox[0], (size - th) / 2 - bbox[1]), text, fill=(255, 255, 255, 255), font=font)
    return im

def main():
    for folder, size in SIZES.items():
        out = RES / folder / "ic_launcher.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        make_icon(size).save(out, "PNG")
        print(out.relative_to(ROOT), out.stat().st_size)

if __name__ == "__main__":
    main()
