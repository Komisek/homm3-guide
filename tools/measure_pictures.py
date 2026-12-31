#!/usr/bin/env python3
"""Measures where the pictures of the official PDFs are and writes content/pictures/measured.json.

Usage: tools/measure_pictures.py PDF_FOLDER [PDF_FOLDER ...] [--check]

The result holds positions only: no picture and no artwork. It is committed, so a normal build needs neither the PDFs nor
PyMuPDF. The tool takes only the files whose SHA-256 is registered in analysis/data/sources.json, wherever they lie in the
given folders. With --check it compares the result with the committed file instead of writing it.

Positions are points (1/72 inch) of the page as a reader shows it: origin in the top left corner, x to the right,
y downwards, after the rotation that the page asks for. "page" is the number printed on the page, which starts at one.
In all official books it equals the position of the page in the file; docs/pictures.md explains this in detail.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
import pymupdf

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))

from h3g import pdf  # noqa: E402
from h3g.look import fingerprint  # noqa: E402
from h3g.maps import Layout, read_layouts  # noqa: E402
from h3g.text import read_rows  # noqa: E402

PICTURES = ROOT / "content" / "pictures"
TARGET = PICTURES / "measured.json"
# The app draws with the same values, see PAGE_SCALE in content-model/src/main/kotlin/cz/homm3guide/content/Pictures.kt.
SCALE = 2.5  # pixels per point
FINE = 8.0  # for tiny symbols
SHARP = 4.0  # for the trays, whose pictures have more pixels than the others
QUALITY = 88  # of the JPEG files in the cache of the app


def slug(text: str) -> str:
    return re.sub(r"[^a-z0-9]+", "-", text.lower().replace("'", "").replace("’", "")).strip("-")


def entry(name: str, page: int, box, shape: str, shown: pdf.Shown, scale: float | None = None, **more) -> dict:
    corners = [round(float(v), 2) for v in box]
    pixels = shown.crop(tuple(corners), scale)
    return {"id": name, "page": page, "box": corners, "shape": shape, **{k: v for k, v in more.items() if v},
            **({"scale": scale} if scale else {}), "print": fingerprint(pixels), "jpeg": pdf.jpeg_size(pixels, QUALITY)}


def guide(doc: pymupdf.Document, document: str) -> list[dict]:
    """The component pictures of a content guide or tray guide, each with the caption that is printed below it."""
    outlines, result, used = pdf.Outlines(doc), [], {}
    for page in doc:
        placed = pdf.placed_pictures(page, outlines)
        pdf.pair_captions(placed, pdf.captions(page))
        placed = pdf.merge_parts([p for p in placed if p.caption])
        if not placed:
            continue
        shown = pdf.Shown(page, SCALE)
        for picture in in_reading_order(placed):
            caption = pdf.COUNT.sub("", picture.caption).strip()
            name = f"{document}/{page.number + 1}/{slug(caption)}"
            used[name] = used.get(name, 0) + 1
            if used[name] > 1:
                name = f"{name}-{used[name]}"
            result.append(entry(name, page.number + 1, picture.box, picture.shape, shown,
                                caption=caption, look=picture.look, turn=picture.turn))
    return result


def in_reading_order(pictures: list) -> list:
    """Row by row, from left to right. Pictures of one row overlap in height."""
    rows: list[list] = []
    for picture in sorted(pictures, key=lambda p: (p.placed.y0 + p.placed.y1)):
        middle = (picture.placed.y0 + picture.placed.y1) / 2
        for row in rows:
            if abs((row[0].placed.y0 + row[0].placed.y1) / 2 - middle) < row[0].placed.height * 0.4:
                row.append(picture)
                break
        else:
            rows.append([picture])
    return [p for row in rows for p in sorted(row, key=lambda p: p.placed.x0)]


def titled(doc: pymupdf.Document, document: str) -> list[dict]:
    """The pictures of a book that stand right below a heading: the locations of the map."""
    outlines, result, used = pdf.Outlines(doc), [], {}
    for page in doc:
        heads = []
        for block in page.get_text("dict")["blocks"]:
            for line in block.get("lines", []):
                spans = [s for s in line["spans"] if s["text"].strip()]
                if spans and max(s["size"] for s in spans) >= 11.5:
                    box = pymupdf.Rect(spans[0]["bbox"])
                    for span in spans[1:]:
                        box |= pymupdf.Rect(span["bbox"])
                    heads.append((box, re.sub(r"\s+", " ", " ".join(s["text"].strip() for s in spans)).strip()))
        found = []
        for picture in pdf.placed_pictures(page, outlines):
            if not 200 < picture.box.width < 300 or picture.box.height > 130:
                continue
            middle = (picture.box.x0 + picture.box.x1) / 2
            above = [(picture.box.y0 - box.y1, text) for box, text in heads
                     if abs((box.x0 + box.x1) / 2 - middle) < picture.box.width * 0.2 and -4 < picture.box.y0 - box.y1 < 16]
            if above:
                picture.caption = min(above)[1]
                found.append(picture)
        if not found:
            continue
        shown = pdf.Shown(page, SCALE)
        for picture in in_reading_order(found):
            name = f"{document}/{page.number + 1}/{slug(picture.caption)}"
            if name in used:
                continue  # the heading is printed twice, or a second picture belongs to the same heading
            used[name] = 1
            result.append(entry(name, page.number + 1, picture.box, picture.shape, shown, title=picture.caption))
    return result


def named(doc: pymupdf.Document, document: str, rows: list[list[str]], shape: str, scale: float | None = None) -> list[dict]:
    """The areas that an authored file names by hand: name, document, page and the box in points."""
    pages: dict[int, pdf.Shown] = {}
    result = []
    for name, _, page, box, *_ in rows:
        number = int(page)
        shown = pages.setdefault(number, pdf.Shown(doc[number - 1], SCALE))
        result.append(entry(f"{document}/{number}/{name}", number, [float(v) for v in box.split()], shape, shown, scale))
    return result


def maps(doc: pymupdf.Document, document: str, layouts: list[Layout], names: dict[str, str]) -> tuple[list[dict], dict]:
    """The drawings of the scenario maps: one crop for each page and the middle of every tile."""
    outlines, crops, pages = pdf.Outlines(doc), [], {}
    for number in sorted({layout.page for layout in layouts}):
        page = doc[number - 1]
        radius, tiles = pdf.map_tiles(page, outlines, names)
        shown = [layout for layout in layouts if layout.page == number]
        used = sorted({n for layout in shown for n in layout.tiles or range(1, len(tiles) + 1)})
        if used != list(range(1, len(tiles) + 1)):
            raise SystemExit(f"maps.txt: {document} page {number} has {len(tiles)} tiles, the layouts name {used}")
        area = pymupdf.Rect(tiles[0].box)
        for tile in tiles[1:]:
            area |= tile.box
        for layout in shown:
            for mark in layout.marks:
                for tile, x, y in mark.places:
                    x, y = tiles[tile - 1].x + x * radius, tiles[tile - 1].y + y * radius
                    area |= pymupdf.Rect(x - radius, y - radius, x + radius, y + radius)
        for label in pdf.map_labels(page, tiles, radius):
            area |= label
        area = (area + (-8, -8, 8, 8)) & page.rect
        crops.append(entry(f"{document}/{number}/map", number, area, "rect", pdf.Shown(page, SCALE)))
        pages[str(number)] = {"radius": round(radius, 3), "tiles": [[t.name, round(t.x, 2), round(t.y, 2), t.turn] for t in tiles]}
    return crops, pages


def measure(job: tuple[dict, str, dict[str, list[list[str]]], list[Layout], dict[str, str]]) -> tuple[str, dict]:
    document, path, rows, layouts, names = job
    doc = pymupdf.open(path)
    if len(doc) != document["pages"]:
        raise SystemExit(f"{path}: {len(doc)} pages, the registry says {document['pages']}")
    kind = document["kind"]
    found = guide(doc, document["id"]) if kind == "content_guide" else []
    if kind in ("rules", "mission_book"):
        found += titled(doc, document["id"])
    found += named(doc, document["id"], rows["figures"], "rect")
    found += named(doc, document["id"], rows["symbols"], "free", FINE)
    found += named(doc, document["id"], rows["trays"], "rect", SHARP)
    crops, pages = maps(doc, document["id"], layouts, names)
    found += crops
    first = doc[0].rect
    return document["id"], {
        "sha256": document["sha256_registry"], "bytes": int(document["http_check"]["content_length"]),
        "pages": len(doc), "size": [round(first.width, 2), round(first.height, 2)], "maps": pages, "pictures": found,
    }


def find_files(folders: list[Path], documents: list[dict]) -> dict[str, Path]:
    """The registered files. Other versions of a document that lie in the same folders are left alone."""
    wanted = {d["sha256_registry"]: d["id"] for d in documents}
    names = {d["file_name"] for d in documents}
    found: dict[str, Path] = {}
    for folder in folders:
        for path in sorted(folder.glob("*.pdf")):
            if path.name in names and (id_ := wanted.get(pdf.file_hash(path))):
                found.setdefault(id_, path)
    return found


def render(documents: dict[str, dict]) -> str:
    """One picture per line, so that a change can be read in a diff."""
    parts = []
    for id_, document in documents.items():
        head = json.dumps({k: v for k, v in document.items() if k not in ("maps", "pictures")}, ensure_ascii=False)[1:-1]
        maps_ = ",\n   ".join(f'"{page}": {json.dumps(tiles, ensure_ascii=False)}' for page, tiles in document["maps"].items())
        rows = ",\n   ".join(json.dumps(p, ensure_ascii=False) for p in document["pictures"])
        parts.append(f' "{id_}": {{{head},\n  "maps": {{{maps_ and f"{chr(10)}   {maps_}{chr(10)}  "}}},\n'
                     f'  "pictures": [{rows and f"{chr(10)}   {rows}{chr(10)}  "}]}}')
    return "{\n" + ",\n".join(parts) + "\n}\n"


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("folders", nargs="+", type=Path, help="folders with the official PDFs")
    parser.add_argument("--check", action="store_true", help="compare with the committed file, change nothing")
    args = parser.parse_args()
    documents = json.loads((ROOT / "analysis" / "data" / "sources.json").read_text(encoding="utf-8"))["documents"]
    files = find_files(args.folders, documents)
    if missing := [d["id"] for d in documents if d["id"] not in files]:
        print(f"ERROR: no file with the registered SHA-256 for: {', '.join(missing)}", file=sys.stderr)
        return 1
    rows = {"figures": read_rows(PICTURES / "figures.txt", 7),
            "symbols": [[f"symbol-{name}", *rest] for name, *rest in read_rows(PICTURES / "symbols.txt", 4)],
            "trays": [[f"tray-{name.lower()}", *rest] for name, *rest in read_rows(PICTURES / "trays.txt", 5)]}
    names = {look: tile for looks, tile in read_rows(PICTURES / "tile-looks.txt", 2) for look in looks.split()}
    _, layouts = read_layouts(PICTURES / "maps.txt")
    jobs = [(d, str(files[d["id"]]), {kind: [r for r in all_ if r[1] == d["id"]] for kind, all_ in rows.items()},
             [layout for layout in layouts if layout.document == d["id"]], names) for d in documents]
    jobs.sort(key=lambda job: -job[0]["pages"])  # the largest documents first
    with ProcessPoolExecutor(8) as pool:
        measured = dict(pool.map(measure, jobs))
    text = render({d["id"]: measured[d["id"]] for d in documents})
    if args.check:
        same = TARGET.read_text(encoding="utf-8") == text
        print("measured.json is up to date" if same else "ERROR: measured.json differs from the PDFs")
        return 0 if same else 1
    TARGET.write_text(text, encoding="utf-8")
    print(f"{TARGET.relative_to(ROOT)}: {text.count(chr(34) + 'print' + chr(34))} pictures of {len(jobs)} documents")
    return 0


if __name__ == "__main__":
    sys.exit(main())
