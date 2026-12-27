#!/usr/bin/env python3
"""Generate mipmap ic_launcher from brand icon.png (not the neon Z placeholder)."""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "composeApp" / "src" / "androidMain" / "res"
BRAND = ROOT / "assets" / "brand" / "icons"
SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}


def clean_alpha(im: Image.Image, thr: int = 40) -> Image.Image:
    im = im.convert("RGBA")
    px = im.load()
    w, h = im.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < thr:
                px[x, y] = (r, g, b, 0)
                continue
            mx, mn = max(r, g, b), min(r, g, b)
            if a < 220 and (mx - mn) < 18 and 100 < mx < 200:
                px[x, y] = (r, g, b, 0)
    return im


def fit_square(im: Image.Image, size: int) -> Image.Image:
    im = im.convert("RGBA")
    im.thumbnail((size, size), Image.Resampling.LANCZOS)
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    x = (size - im.size[0]) // 2
    y = (size - im.size[1]) // 2
    canvas.alpha_composite(im, (x, y))
    return canvas


def main() -> None:
    src = BRAND / "icon_clean.png"
    if not src.is_file():
        src = BRAND / "icon.png"
    if not src.is_file():
        raise SystemExit(f"missing brand icon: {src}")
    icon = clean_alpha(Image.open(src))
    for folder, size in SIZES.items():
        out = RES / folder / "ic_launcher.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        fit_square(icon, size).save(out, "PNG")
        # also round alias if present
        round_out = RES / folder / "ic_launcher_round.png"
        fit_square(icon, size).save(round_out, "PNG")
        print(out.relative_to(ROOT), out.stat().st_size)


if __name__ == "__main__":
    main()
