#!/usr/bin/env python3
"""Extract Smiles for ICQ.zip → assets/packs/icq_animated/"""
import json, zipfile, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ZIP_CANDIDATES = [ROOT / "Smiles for ICQ.zip", ROOT / "Smiles_for_ICQ.zip"]
OUT = ROOT / "assets" / "packs" / "icq_animated"

def letter_pair(i: int) -> str:
    return f"{chr(ord('a')+i//26)}{chr(ord('a')+i%26)}.gif"

def main() -> None:
    zpath = next((p for p in ZIP_CANDIDATES if p.exists()), None)
    if not zpath:
        sys.exit("Place 'Smiles for ICQ.zip' in repo root")
    OUT.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(zpath) as z:
        for info in z.infolist():
            if info.is_dir() or "Animated.zip" in info.filename:
                continue
            base = Path(info.filename).name
            if base == "_define.ini" or base.endswith(".gif"):
                (OUT / base).write_bytes(z.read(info))
    ini = (OUT / "_define.ini").read_text(encoding="utf-8", errors="replace")
    lines = [l.strip() for l in ini.splitlines() if l.strip()]
    entries = []
    for i, line in enumerate(lines):
        codes = [c.strip() for c in line.split(",") if c.strip()]
        fname = letter_pair(i)
        entries.append({"index": i, "file": fname, "codes": codes, "exists": (OUT / fname).exists()})
    catalog = {
        "id": "icq_animated",
        "name": "Smiles for ICQ",
        "format": "define_ini",
        "count": len(entries),
        "source_zip": zpath.name,
        "entries": entries,
    }
    (OUT / "catalog.json").write_text(json.dumps(catalog, ensure_ascii=False, indent=2))
    print(f"OK {len(entries)} entries → {OUT}")

if __name__ == "__main__":
    main()
