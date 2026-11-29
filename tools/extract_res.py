#!/usr/bin/env python3
"""Extract named resources from ICQ/Snoog .res theme files.

Format notes: see analysis/RES_FORMAT.md

Usage:
  python3 tools/extract_res.py ICQ_eng-spaces.im.jar
  python3 tools/extract_res.py path/to/ICQTheme.res -o assets/theme
  python3 tools/extract_res.py ICQ_eng-spaces.im.jar --all
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import zipfile
from pathlib import Path
from struct import unpack


def read_utf(data: bytes, pos: int):
    if pos + 2 > len(data):
        return None, pos
    ln = unpack(">H", data[pos : pos + 2])[0]
    if not (0 <= ln <= 2000) or pos + 2 + ln > len(data):
        return None, pos
    raw = data[pos + 2 : pos + 2 + ln]
    try:
        s = raw.decode("utf-8")
    except UnicodeDecodeError:
        return None, pos
    if not all(c == "\t" or 32 <= ord(c) < 127 for c in s):
        return None, pos
    return s, pos + 2 + ln


def safe_name(name: str) -> str:
    return "".join(c if c.isalnum() or c in "-_" else "_" for c in name)


def extract_binaries(data: bytes) -> list[dict]:
    items: list[dict] = []
    seen: set[int] = set()

    p = 0
    while p < len(data) - 5:
        if data[p] == 0xF1:
            sz = unpack(">I", data[p + 1 : p + 5])[0]
            if 8 <= sz <= len(data) - p - 5:
                blob = data[p + 5 : p + 5 + sz]
                name = None
                for back in range(1, 64):
                    if p - back - 2 < 0:
                        break
                    ln = unpack(">H", data[p - back - 2 : p - back])[0]
                    if ln == back and all(32 <= c < 127 for c in data[p - back : p]):
                        name = data[p - back : p].decode("ascii")
                        break
                if blob[:4] == b"\x89PNG":
                    kind = "png"
                elif blob[:3] == b"ID3" or (
                    len(blob) > 1 and blob[0] == 0xFF and (blob[1] & 0xE0) == 0xE0
                ):
                    kind = "mp3"
                else:
                    kind = "bin"
                if p not in seen:
                    seen.add(p)
                    items.append(
                        {
                            "name": name or f"unnamed_{p}",
                            "kind": kind,
                            "offset": p,
                            "size": sz,
                            "data": blob,
                        }
                    )
                p += 5 + sz
                continue
        p += 1

    p = 0
    while p < len(data) - 10:
        s, npos = read_utf(data, p)
        if s and 3 <= len(s) <= 40 and npos + 4 <= len(data):
            sz = unpack(">I", data[npos : npos + 4])[0]
            if 100 <= sz <= 200000 and npos + 4 + sz <= len(data):
                blob = data[npos + 4 : npos + 4 + sz]
                is_audio = blob[:3] == b"ID3" or (
                    blob[0] == 0xFF and (blob[1] & 0xE0) == 0xE0
                )
                if is_audio and npos not in seen:
                    seen.add(npos)
                    items.append(
                        {
                            "name": s,
                            "kind": "mp3",
                            "offset": npos,
                            "size": sz,
                            "data": blob,
                        }
                    )
                    p = npos + 4 + sz
                    continue
        p += 1

    return items


def write_items(items: list[dict], out_dir: Path) -> list[dict]:
    out_dir.mkdir(parents=True, exist_ok=True)
    manifest = []
    for it in items:
        base = safe_name(it["name"])
        ext = it["kind"] if it["kind"] in ("png", "mp3") else "bin"
        fname = f"{base}.{ext}"
        fpath = out_dir / fname
        if fpath.exists():
            fname = f"{base}_{it['offset']}.{ext}"
            fpath = out_dir / fname
        fpath.write_bytes(it["data"])
        manifest.append(
            {
                "name": it["name"],
                "file": fname,
                "kind": it["kind"],
                "size": it["size"],
                "offset": it["offset"],
                "sha256": hashlib.sha256(it["data"]).hexdigest()[:16],
            }
        )
    (out_dir / "manifest.json").write_text(
        json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )
    return manifest


def extract_settings_strings(data: bytes) -> list[str]:
    strings = []
    p = 0
    while p < len(data) - 2:
        s, npos = read_utf(data, p)
        if s and len(s) >= 1:
            strings.append(s)
            p = npos
        else:
            p += 1
    return strings


def from_jar(jar_path: Path, out_root: Path) -> None:
    with zipfile.ZipFile(jar_path) as zf:
        mapping = {
            "Themes/ICQTheme.res": out_root / "theme",
            "Themes/GenericTheme.res": out_root / "theme_generic",
            "ICQSettings.res": out_root / "settings",
        }
        for entry, dest in mapping.items():
            if entry not in zf.namelist():
                print(f"skip missing {entry}", file=sys.stderr)
                continue
            data = zf.read(entry)
            if entry.endswith("ICQSettings.res"):
                dest.mkdir(parents=True, exist_ok=True)
                strings = extract_settings_strings(data)
                (dest / "ICQSettings_strings.json").write_text(
                    json.dumps(strings, indent=2, ensure_ascii=False) + "\n",
                    encoding="utf-8",
                )
                (dest / "ICQSettings.res").write_bytes(data)
                print(f"{entry}: {len(strings)} strings -> {dest}")
            else:
                items = extract_binaries(data)
                man = write_items(items, dest)
                kinds = {}
                for m in man:
                    kinds[m["kind"]] = kinds.get(m["kind"], 0) + 1
                print(f"{entry}: {len(man)} resources {kinds} -> {dest}")


def main():
    ap = argparse.ArgumentParser(description="Extract ICQ .res theme resources")
    ap.add_argument("input", type=Path, help="JAR or .res file")
    ap.add_argument(
        "-o",
        "--output",
        type=Path,
        default=None,
        help="Output directory (default: assets/ from JAR, or <name>_out from .res)",
    )
    ap.add_argument(
        "--all",
        action="store_true",
        help="When input is JAR, extract all known .res entries",
    )
    args = ap.parse_args()
    inp: Path = args.input
    if not inp.is_file():
        sys.exit(f"not found: {inp}")

    if inp.suffix.lower() == ".jar" or args.all:
        out = args.output or Path("assets")
        from_jar(inp, out)
        return

    data = inp.read_bytes()
    out = args.output or Path(inp.stem + "_out")
    if inp.name == "ICQSettings.res":
        out.mkdir(parents=True, exist_ok=True)
        strings = extract_settings_strings(data)
        (out / "ICQSettings_strings.json").write_text(
            json.dumps(strings, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
        )
        print(f"{len(strings)} strings -> {out}")
        return

    items = extract_binaries(data)
    man = write_items(items, out)
    print(f"{len(man)} resources -> {out}")


if __name__ == "__main__":
    main()
