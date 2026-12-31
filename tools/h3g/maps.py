"""The layouts of the scenario maps: reads content/pictures/maps.txt and turns the measured positions into a drawing."""
from __future__ import annotations

import math
import re
from dataclasses import dataclass, field
from pathlib import Path

from .text import ContentError, Record, read_records

ROOT3 = math.sqrt(3)
# The middle of each field of a map tile, in field radii from the middle of the tile. The fields stand on a corner.
FIELDS = {"mid": (0.0, 0.0), "E": (ROOT3, 0.0), "W": (-ROOT3, 0.0), "NE": (ROOT3 / 2, -1.5), "NW": (-ROOT3 / 2, -1.5),
          "SE": (ROOT3 / 2, 1.5), "SW": (-ROOT3 / 2, 1.5)}
# The fields that would fit into the notches of the outline.
NOTCHES = {"N": (0.0, -3.0), "S": (0.0, 3.0), "ENE": (1.5 * ROOT3, -1.5), "ESE": (1.5 * ROOT3, 1.5),
           "WNW": (-1.5 * ROOT3, -1.5), "WSW": (-1.5 * ROOT3, 1.5)}
PLACES = {**FIELDS, **NOTCHES}
HALF_WIDTH, HALF_HEIGHT = 1.5 * ROOT3, 2.5  # of a tile
TOUCHING = math.sqrt(21)  # the distance between the middles of two tiles that touch without a gap
MARKS = {"hero", "blocked", "gate", "whirlpool", "monolith-one", "monolith-two", "monolith-entry", "monolith-exit"}
COLORS = {"blue", "red", "yellow", "green", "purple", "grey", "brown", "pink", "white"}
BOOKS = {"intro": "intro-scenario", "tournament": "tournament-book"}


@dataclass
class Mark:
    kind: str
    places: list[tuple[int, float, float]]  # tile number and distance from its middle
    label: str | None = None


@dataclass
class Layout:
    scenario: str
    players: list[int]
    page: int
    tiles: list[int]  # empty: all tiles of the page
    ids: dict[int, list[str]]
    example: list[int]
    ghost: list[int]
    zones: dict[str, list[int]]
    marks: list[Mark]
    record: Record = field(repr=False)

    @property
    def document(self) -> str:
        book = self.scenario.split("/")[0]
        return BOOKS.get(book, book)

    @property
    def where(self) -> str:
        return f"{self.record.file}:{self.record.line}: {self.record.id}"


def numbers(text: str) -> list[int]:
    """"1-4 7" stands for 1, 2, 3, 4 and 7."""
    result: list[int] = []
    for part in text.split():
        first, _, last = part.partition("-")
        result += range(int(first), int(last or first) + 1)
    return result


def place(text: str) -> tuple[int, float, float]:
    if exact := re.fullmatch(r"(\d+)\+(-?[\d.]+),(-?[\d.]+)", text):
        return int(exact[1]), float(exact[2]), float(exact[3])
    tile, _, name = text.partition(".")
    if not tile.isdigit() or name not in PLACES:
        raise ContentError(f"'{text}' is no place on a tile")
    return int(tile), *PLACES[name]


def read_layouts(path: Path) -> tuple[dict[str, Record], list[Layout]]:
    """The kinds of zones and the layouts."""
    zones: dict[str, Record] = {}
    layouts: list[Layout] = []
    for record in read_records(path):
        name, _, players = record.id.partition(" ")
        if name == "zone":
            if record.head.get("color") not in COLORS or not record.head.get("title") or not record.head.get("title.cs"):
                raise ContentError(f"{path}:{record.line}: a zone needs a color, a title and a Czech title")
            zones[players] = record
            continue
        head = record.head
        ids = dict(cell.split("=") for cell in record.words("ids"))
        marks = []
        areas = {}
        for key, value in head.items():
            kind, _, what = key.partition(".")
            if kind == "zone":
                if what not in zones:
                    raise ContentError(f"{path}:{record.line}: unknown zone '{what}'")
                areas[what] = numbers(value)
            elif kind == "mark":
                if what not in MARKS:
                    raise ContentError(f"{path}:{record.line}: unknown mark '{what}'")
                for word in value.split():
                    where, _, label = word.partition("=")
                    parts = [where] if re.search(r"\+-?[\d.]+,", where) else where.split("+")
                    marks.append(Mark(what, [place(p) for p in parts], label or None))
            elif key not in ("page", "tiles", "ids", "example", "ghost", "note", "note.cs"):
                raise ContentError(f"{path}:{record.line}: unknown line '{key}'")
        first, _, last = players.partition("-")
        layouts.append(Layout(
            scenario=name, players=list(range(int(first), int(last or first) + 1)), page=int(head["page"]),
            tiles=numbers(head.get("tiles", "")), ids={int(k): v.split("/") for k, v in ids.items()},
            example=numbers(head.get("example", "")), ghost=numbers(head.get("ghost", "")),
            zones=areas, marks=marks, record=record,
        ))
    return zones, layouts


def to_fields(tiles: list[tuple[float, float]], radius: float) -> list[tuple[float, float]]:
    """The middles of the tiles in field radii. Tiles that touch are moved to the exact grid of their fields."""
    points = [(x / radius, y / radius) for x, y in tiles]
    left, result = set(range(len(points))), [(0.0, 0.0)] * len(points)
    while left:
        group, stack = [], [min(left)]
        left.discard(stack[0])
        while stack:
            index = stack.pop()
            group.append(index)
            near = [i for i in left if math.dist(points[i], points[index]) < TOUCHING * 1.06]
            left.difference_update(near)
            stack += near
        origin = points[group[0]]
        exact = {i: _snap(points[i][0] - origin[0], points[i][1] - origin[1]) for i in group}
        shift = [sum(points[i][axis] - exact[i][axis] for i in group) / len(group) for axis in (0, 1)]
        for i in group:
            result[i] = (exact[i][0] + shift[0], exact[i][1] + shift[1])
    return result


def _snap(x: float, y: float) -> tuple[float, float]:
    """The middle of the nearest field of a grid whose fields stand on a corner."""
    row = y / 1.5
    column = x / ROOT3 - row / 2
    q, r = round(column), round(row)
    s = round(-column - row)
    off = (abs(q - column), abs(r - row), abs(s + column + row))
    if off[0] > off[1] and off[0] > off[2]:
        q = -r - s
    elif off[1] > off[2]:
        r = -q - s
    if max(abs(q - column), abs(r - row)) > 0.3:
        raise ContentError(f"a tile lies {x:.2f}, {y:.2f} field radii from its neighbour, which is no place on the grid")
    return ROOT3 * (q + r / 2), 1.5 * r


def drawing(layout: Layout, measured: dict, zones: dict[str, Record], backs: dict[str, str]) -> dict:
    """One map for the app. All lengths are field radii, measured from the top left corner of the drawing."""
    page = measured["maps"][str(layout.page)]
    chosen = layout.tiles or list(range(1, len(page["tiles"]) + 1))
    radius = page["radius"]
    middles = dict(zip(chosen, to_fields([(page["tiles"][n - 1][1], page["tiles"][n - 1][2]) for n in chosen], radius)))
    named = [*layout.ids, *layout.example, *layout.ghost, *(n for tiles in layout.zones.values() for n in tiles),
             *(place[0] for mark in layout.marks for place in mark.places)]
    if missing := sorted(set(named) - set(chosen)):
        raise ContentError(f"{layout.where}: tiles {missing} are not part of this layout")
    marks = [(m, [(middles[tile][0] + x, middles[tile][1] + y) for tile, x, y in m.places]) for m in layout.marks]
    dots = [dot for _, places in marks for dot in places]
    left = min([x - HALF_WIDTH for x, _ in middles.values()] + [x - ROOT3 / 2 for x, _ in dots])
    top = min([y - HALF_HEIGHT for _, y in middles.values()] + [y - 1 for _, y in dots])
    right = max([x + HALF_WIDTH for x, _ in middles.values()] + [x + ROOT3 / 2 for x, _ in dots])
    bottom = max([y + HALF_HEIGHT for _, y in middles.values()] + [y + 1 for _, y in dots])

    def at(x: float, y: float) -> list[float]:
        return [round(x - left, 2), round(y - top, 2)]

    owners: dict[int, int] = {}
    for index, tiles in enumerate(layout.zones.values()):
        for n in tiles:
            if n in owners:
                raise ContentError(f"{layout.where}: tile {n} lies in two zones")
            owners[n] = index
    result = []
    for n in chosen:
        name, _, _, turn = page["tiles"][n - 1]
        up = name in backs
        if up and n in layout.ids:
            raise ContentError(f"{layout.where}: tile {n} is printed face up as {name}, 'ids' must not name it")
        for id_ in layout.ids.get(n, []):
            if id_ not in backs or (backs[id_] != name):
                raise ContentError(f"{layout.where}: tile {n} has the back {name}, which does not belong to {id_}")
        example = n in layout.example
        result.append({
            "at": at(*middles[n]), "back": backs.get(name, name), "up": up or None,
            "ids": [name] if up and not example else layout.ids.get(n), "turn": (turn if up and not example else 0) or None,
            "zone": owners.get(n), "pale": n in layout.ghost or None,
        })
    return {
        "players": layout.players, "page": layout.page, "width": round(right - left, 2), "height": round(bottom - top, 2),
        "tiles": [{k: v for k, v in tile.items() if v is not None} for tile in result],
        "marks": [{"kind": m.kind, "at": [at(x, y) for x, y in places], **({"label": m.label} if m.label else {})} for m, places in marks],
        "zones": [{"color": zones[z].head["color"], "name": zones[z].text("title")} for z in layout.zones],
        "note": layout.record.text("note"),
    }


def back_name(kind: str, back: str) -> str:
    """The name of the back of a tile of analysis/data/map-tiles.json, for example "IV-V/sea"."""
    if back in ("sea", "subterranean"):
        return f"{'VI-VII' if kind.endswith('center') else 'IV-V'}/{back}"
    return back
