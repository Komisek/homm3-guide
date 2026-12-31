#!/usr/bin/env python3
"""Notes size and look of the wiki pictures that content/pictures/wiki.txt names, in content/pictures/wiki-measured.json.

Usage: tools/measure_wiki.py FOLDER [--fetch] [--check]

FOLDER holds the files under the names that they have on the site; it must lie outside of the project or in an ignored
folder, because the pictures belong to others. With --fetch the tool loads missing files, one after the other and with a
pause. With --check it compares the result with the committed file instead of writing it. The app shows a picture of the
wiki only while it still looks like the one that was measured here. Needs Pillow and NumPy.
"""
from __future__ import annotations

import argparse
import json
import sys
import time
import urllib.request
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))

from h3g.look import fingerprint  # noqa: E402
from h3g.text import read_records, read_rows  # noqa: E402

PICTURES = ROOT / "content" / "pictures"
TARGET = PICTURES / "wiki-measured.json"


def fetch(address: str, target: Path) -> None:
    with urllib.request.urlopen(address, timeout=30) as answer:
        if answer.status != 200 or not answer.headers["content-type"].startswith("image/"):
            raise SystemExit(f"{address}: {answer.status} {answer.headers['content-type']}")
        target.write_bytes(answer.read())
    time.sleep(0.5)


def look(path: Path) -> dict:
    with Image.open(path) as picture:
        picture = picture.convert("RGBA")
        paper = Image.new("RGBA", picture.size, "white")
        pixels = np.asarray(Image.alpha_composite(paper, picture).convert("RGB")).astype(np.float64)
    height, width = pixels.shape[:2]
    return {"bytes": path.stat().st_size, "size": [width, height], "print": fingerprint(pixels)}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("folder", type=Path)
    parser.add_argument("--fetch", action="store_true", help="load the files that are missing in the folder")
    parser.add_argument("--check", action="store_true", help="compare with the committed file, change nothing")
    args = parser.parse_args()
    sites = {r.id: r for r in read_records(PICTURES / "sites.txt")}
    result = {}
    for _, site, name in read_rows(PICTURES / "wiki.txt", 3):
        path = args.folder / name
        if not path.exists():
            if not args.fetch:
                print(f"ERROR: {path} is missing, use --fetch", file=sys.stderr)
                return 1
            fetch(sites[site].head["files"] + name, path)
        result[f"{site}/{name}"] = look(path)
    text = "{\n" + ",\n".join(f' "{name}": {json.dumps(value)}' for name, value in result.items()) + "\n}\n"
    if args.check:
        same = TARGET.read_text(encoding="utf-8") == text
        print("wiki-measured.json is up to date" if same else "ERROR: wiki-measured.json differs from the files")
        return 0 if same else 1
    TARGET.write_text(text, encoding="utf-8")
    print(f"{TARGET.relative_to(ROOT)}: {len(result)} pictures, {sum(v['bytes'] for v in result.values())} bytes")
    return 0


if __name__ == "__main__":
    sys.exit(main())
