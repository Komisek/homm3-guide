"""Measures the pictures of the official PDFs with PyMuPDF. Only tools/measure_pictures.py needs this module.

Every position is a point of the page as a reader shows it: the origin is the top left corner, x grows to the right, y grows
downwards, and a rotation that the page asks for has been applied. Pages count from zero here, printed pages from one.
"""
from __future__ import annotations

import hashlib
import math
import re
from dataclasses import dataclass, field
from pathlib import Path

import numpy as np
import pymupdf

COUNT = re.compile(r"\s*\(\s*(?:×|x)\s*\d+\s*\)?")
SIZE_LINE = re.compile(r"^(?:Size|Base|Color):")
WHITE = 250  # the publisher's pictures are pure white outside of their outline


@dataclass
class Picture:
    """One picture as it is placed on a page."""

    xref: int
    box: pymupdf.Rect  # what can be seen of it
    placed: pymupdf.Rect  # the whole bitmap, with its invisible border
    pixels: tuple[int, int]
    shape: str
    turn: int  # degrees clockwise
    look: str  # equal for equal bitmaps of one document
    caption: str = ""
    order: int = 0
    lines: list[str] = field(default_factory=list)


def file_hash(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def _samples(pix: pymupdf.Pixmap) -> np.ndarray:
    data = np.frombuffer(pix.samples, np.uint8).reshape(pix.height, pix.stride)
    return data[:, : pix.width * pix.n].reshape(pix.height, pix.width, pix.n)


def _outside(white: np.ndarray) -> np.ndarray:
    """White pixels that reach an edge of the bitmap in a straight line."""
    along = np.logical_and.accumulate
    return (
        along(white, axis=1)
        | along(white[:, ::-1], axis=1)[:, ::-1]
        | along(white, axis=0)
        | along(white[::-1], axis=0)[::-1]
    )


class Outlines:
    """What can be seen of each bitmap of one document."""

    def __init__(self, doc: pymupdf.Document):
        self.doc = doc
        self.known: dict[int, tuple[np.ndarray, str]] = {}

    def of(self, xref: int) -> tuple[np.ndarray, str]:
        if xref not in self.known:
            self.known[xref] = self._read(xref)
        return self.known[xref]

    def _read(self, xref: int) -> tuple[np.ndarray, str]:
        pix = pymupdf.Pixmap(self.doc, xref)
        look = hashlib.sha1(pix.samples).hexdigest()[:12]
        if pix.colorspace and pix.colorspace.n > 3:
            pix = pymupdf.Pixmap(pymupdf.csRGB, pix)
        colours = _samples(pix)
        mask_xref = self.doc.extract_image(xref).get("smask") or 0
        if mask_xref:
            mask = _samples(pymupdf.Pixmap(self.doc, mask_xref))[:, :, 0]
            if mask.min() < 128:
                if mask.shape != colours.shape[:2]:
                    rows = np.arange(colours.shape[0]) * mask.shape[0] // colours.shape[0]
                    cols = np.arange(colours.shape[1]) * mask.shape[1] // colours.shape[1]
                    mask = mask[rows][:, cols]
                return mask >= 128, look
        white = (colours[:, :, : min(3, colours.shape[2])] >= WHITE).all(axis=2)
        corners = [white[0, 0], white[0, -1], white[-1, 0], white[-1, -1]]
        if sum(corners) >= 3:
            return ~_outside(white), look
        return np.ones(white.shape, bool), look


def shape_of(seen: np.ndarray, width: float, height: float) -> str:
    """The kind of outline: rect, tile (seven fields), circle, hex (corner on top) or free."""
    rows, cols = np.flatnonzero(seen.any(axis=1)), np.flatnonzero(seen.any(axis=0))
    if not len(rows):
        return "free"
    part = seen[rows[0] : rows[-1] + 1, cols[0] : cols[-1] + 1]
    filled, ratio = float(part.mean()), width / height
    if filled > 0.96:
        return "rect"
    if abs(ratio - 3 * math.sqrt(3) / 5) < 0.035 and abs(filled - 0.70) < 0.03:
        return "tile"
    if abs(ratio - 1) < 0.04 and abs(filled - math.pi / 4) < 0.025:
        return "circle"
    if abs(ratio - math.sqrt(3) / 2) < 0.04 and abs(filled - 0.75) < 0.03:
        return "hex"
    return "free"


def placed_pictures(page: pymupdf.Page, outlines: Outlines, widest: float = 330) -> list[Picture]:
    """The real pictures of a page. Shadows, frames and glows have no xref; banners and backgrounds are wider."""
    seen_places: set[tuple] = set()
    found = []
    for info in page.get_image_info(xrefs=True):
        placed = pymupdf.Rect(info["bbox"]) * page.rotation_matrix
        if not info["xref"] or info["width"] < 20 or placed.width > widest or placed.height > widest:
            continue
        if min(placed.width, placed.height) < 12:
            continue
        place = tuple(round(v) for v in placed)
        if place in seen_places:
            continue
        seen_places.add(place)
        seen, look = outlines.of(info["xref"])
        matrix = pymupdf.Matrix(info["transform"]) * page.rotation_matrix
        rows, cols = np.nonzero(seen)
        if not len(rows):
            continue
        height, width = seen.shape
        # The corners of the outermost pixels, moved to the page: exact for turned pictures as well.
        x = np.concatenate([cols, cols + 1, cols, cols + 1]) / width
        y = np.concatenate([rows, rows, rows + 1, rows + 1]) / height
        px, py = matrix.a * x + matrix.c * y + matrix.e, matrix.b * x + matrix.d * y + matrix.f
        box = pymupdf.Rect(px.min(), py.min(), px.max(), py.max())
        turn = round(math.degrees(math.atan2(matrix.b, matrix.a))) % 360
        flat = turn % 90 == 0
        shape = shape_of(seen, *((box.width, box.height) if turn % 180 == 0 else (box.height, box.width))) if flat else "free"
        found.append(Picture(info["xref"], box, placed, (info["width"], info["height"]), shape, turn, look))
    return found


@dataclass
class Caption:
    box: pymupdf.Rect
    lines: list[str]


def captions(page: pymupdf.Page) -> list[Caption]:
    """The small texts of a page. Lines with the same middle that follow each other belong together."""
    lines = []
    for block in page.get_text("dict")["blocks"]:
        for line in block.get("lines", []):
            spans = [s for s in line["spans"] if s["text"].strip()]
            if not spans or max(s["size"] for s in spans) >= 11:
                continue
            box = pymupdf.Rect(spans[0]["bbox"])
            for span in spans[1:]:
                box |= pymupdf.Rect(span["bbox"])
            text = re.sub(r"\s+", " ", " ".join(s["text"].strip() for s in spans)).strip()
            lines.append((box * page.rotation_matrix, text))
    lines.sort(key=lambda entry: (entry[0].y0, entry[0].x0))
    groups: list[Caption] = []
    for box, text in lines:
        for group in reversed(groups):
            same_middle = abs((group.box.x0 + group.box.x1) - (box.x0 + box.x1)) / 2 < 8
            if same_middle and -4 < box.y0 - group.box.y1 < 6:
                group.box |= box
                group.lines.append(text)
                break
        else:
            groups.append(Caption(pymupdf.Rect(box), [text]))
    return groups


def pair_captions(pictures: list[Picture], texts: list[Caption]) -> None:
    """Gives each picture the caption below it. The pictures of a row without own captions share the caption of the row."""
    free = [c for c in texts if not COUNT.sub("", c.lines[0]).startswith("Size:")]
    for picture in pictures:
        middle = (picture.box.x0 + picture.box.x1) / 2
        best = None
        for text in free:
            across = abs((text.box.x0 + text.box.x1) / 2 - middle)
            down = text.box.y0 - picture.box.y1
            if across <= picture.box.width * 0.45 and -6 <= down <= 50:
                rank = across + max(down, 0)
                if best is None or rank < best[0]:
                    best = (rank, text)
        if best:
            picture.lines = list(best[1].lines)
    for picture in pictures:
        if picture.lines:
            continue
        row = [p for p in pictures if abs(p.box.y0 - picture.box.y0) < 6 and p.lines]
        if row:
            picture.lines = list(min(row, key=lambda p: abs(p.box.x0 - picture.box.x0)).lines)
    for picture in pictures:
        kept = [line for line in picture.lines if not SIZE_LINE.match(line)]
        picture.caption = " ".join(kept).strip()


def merge_parts(pictures: list[Picture]) -> list[Picture]:
    """Some pictures were cut into overlapping parts when the PDF was made. Parts touch each other and share a caption."""
    groups: list[list[Picture]] = []
    for picture in pictures:
        reach = picture.box + (-1, -1, 1, 1)
        near = [g for g in groups if any(p.caption == picture.caption and not (reach & p.box).is_empty for p in g)]
        joined = [picture]
        for group in near:
            joined = group + joined
            groups.remove(group)
        groups.append(joined)
    result = []
    for group in groups:
        first = group[0]
        if len(group) > 1:
            for part in group[1:]:
                first.box, first.placed = first.box | part.box, first.placed | part.placed
            first.look = hashlib.sha1("".join(sorted(p.look for p in group)).encode()).hexdigest()[:12]
            first.shape = "hex" if abs(first.box.width / first.box.height - math.sqrt(3) / 2) < 0.03 else "rect"
        result.append(first)
    return result


@dataclass
class MapTile:
    """A map tile in a drawing of a scenario map: its name in content/pictures/tile-looks.txt and its middle."""

    name: str
    x: float
    y: float
    turn: int
    box: pymupdf.Rect


def map_tiles(page: pymupdf.Page, outlines: Outlines, names: dict[str, str]) -> tuple[float, list[MapTile]]:
    """The radius of one field and the tiles of a page, row by row from left to right."""
    found: list[MapTile] = []
    for picture in placed_pictures(page, outlines):
        name = names.get(picture.look)
        if name is None:
            if picture.shape == "tile":
                raise SystemExit(f"{page.parent.name} page {page.number + 1}: unknown tile picture {picture.look} at {picture.box}")
            continue
        box = picture.box
        found.append(MapTile(name, (box.x0 + box.x1) / 2, (box.y0 + box.y1) / 2, picture.turn, box))
    widths = sorted(t.box.width for t in found if t.turn % 180 == 0)
    radius = widths[len(widths) // 2] / (3 * math.sqrt(3))
    tiles: list[MapTile] = []
    for tile in found:  # one tile of the Stronghold book was cut into four overlapping parts
        if twin := next((t for t in tiles if math.dist((t.x, t.y), (tile.x, tile.y)) < radius), None):
            twin.box |= tile.box
            twin.x, twin.y = (twin.box.x0 + twin.box.x1) / 2, (twin.box.y0 + twin.box.y1) / 2
        else:
            tiles.append(tile)
    tiles.sort(key=lambda t: (round(t.y / radius / 1.5), t.x))
    return radius, tiles


def map_labels(page: pymupdf.Page, tiles: list[MapTile], radius: float) -> list[pymupdf.Rect]:
    """The coloured names next to the tiles of a map, and the captions that tell the number of players."""
    found = []
    for block in page.get_text("dict")["blocks"]:
        for line in block.get("lines", []):
            spans = [s for s in line["spans"] if s["text"].strip()]
            if not spans:
                continue
            red, green, blue = (spans[0]["color"] >> shift & 255 for shift in (16, 8, 0))
            text = " ".join(s["text"] for s in spans)
            if max(red, green, blue) - min(red, green, blue) < 40 and not re.search(r"\bPLAYER\b|^SCENARIO$|^AREA|^SECTOR", text.strip()):
                continue
            box = pymupdf.Rect(line["bbox"]) * page.rotation_matrix
            middle = ((box.x0 + box.x1) / 2, (box.y0 + box.y1) / 2)
            if min(math.dist(middle, (t.x, t.y)) for t in tiles) < 6.7 * radius:
                found.append(box)
    return found


class Shown:
    """A page as the app renders it, for the fingerprint and for the size of a crop."""

    def __init__(self, page: pymupdf.Page, scale: float):
        self.page, self.scale = page, scale
        self._whole: np.ndarray | None = None

    def crop(self, box: tuple[float, float, float, float], scale: float | None = None) -> np.ndarray:
        """The pixels of a part of the page. Crops with a scale of their own are rendered alone."""
        if scale:
            return _samples(self.page.get_pixmap(matrix=pymupdf.Matrix(scale, scale), clip=pymupdf.Rect(box)))[:, :, :3]
        if self._whole is None:
            self._whole = _samples(self.page.get_pixmap(matrix=pymupdf.Matrix(self.scale, self.scale)))[:, :, :3]
        left, top, right, bottom = (v * self.scale for v in box)
        return self._whole[int(top) : max(int(top) + 1, math.ceil(bottom)), int(left) : max(int(left) + 1, math.ceil(right))]


def jpeg_size(pixels: np.ndarray, quality: int) -> int:
    """How many bytes a crop needs in the cache of the app."""
    height, width = pixels.shape[:2]
    return len(pymupdf.Pixmap(pymupdf.csRGB, width, height, pixels.tobytes(), False).tobytes("jpeg", jpg_quality=quality))
