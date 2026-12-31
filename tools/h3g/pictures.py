"""Links the entries of the content to the pictures that content/pictures/measured.json locates in the official PDFs."""
from __future__ import annotations

import json
import re
from collections import defaultdict
from pathlib import Path

from .text import ContentError

COUNT = re.compile(r"\s*\(\s*(?:×|x)\s*\d+\s*\)?")
REVERSE = re.compile(r"^reverse\b\s*")


def caption_key(text: str) -> str:
    """What two spellings of one caption have in common: no count, no punctuation, no capitals."""
    text = COUNT.sub("", text.lower()).replace("’", "").replace("'", "")
    return re.sub(r"[^a-z0-9#]+", " ", text).strip()


class Pictures:
    def __init__(self, folder: Path) -> None:
        self.folder = folder
        self.documents: dict[str, dict] = json.loads((folder / "measured.json").read_text(encoding="utf-8"))
        self.all: dict[str, dict] = {}
        self.captioned: dict[tuple[str, int, str], list[str]] = defaultdict(list)
        self.titled: dict[tuple[str, int, str], str] = {}
        for id_, document in self.documents.items():
            for picture in document["pictures"]:
                self.all[picture["id"]] = {**picture, "doc": id_}
                if "caption" in picture:
                    self.captioned[(id_, picture["page"], caption_key(picture["caption"]))].append(picture["id"])
                if "title" in picture:
                    self.titled[(id_, picture["page"], caption_key(picture["title"]))] = picture["id"]
        self.same: dict[tuple[str, str], str] = {}
        self.used: dict[str, None] = {}

    # The same bitmap often stands several times in one document, for example the back of the map tiles. One crop is enough.
    def use(self, id_: str) -> str:
        picture = self.all[id_]
        if "look" in picture and not picture.get("turn"):
            id_ = self.same.setdefault((picture["doc"], picture["look"]), id_)
        self.used[id_] = None
        return id_

    def find(self, document: str, page: int, caption: str, nth: int = 0) -> str:
        found = self.captioned.get((document, page, caption_key(caption)), [])
        if nth >= len(found):
            raise ContentError(f"measured.json: {document} page {page} has no picture number {nth + 1} with the caption '{caption}'")
        return found[nth]

    def many(self, document: str, page: int, caption: str) -> list[str]:
        return self.captioned.get((document, page, caption_key(caption)), [])

    def size(self, id_: str) -> tuple[float, float]:
        left, top, right, bottom = self.all[id_]["box"]
        return right - left, bottom - top


class Sides:
    """Finds the two sides of the parts of one content guide. Entries with equal names go by their order on the page."""

    def __init__(self, pictures: Pictures, document: str) -> None:
        self.pictures, self.document = pictures, document
        self.met: dict[tuple[int, str], int] = defaultdict(int)

    def _next(self, page: int, name: str) -> list[str]:
        """The next picture with this caption, or all seven of a set of building tiles."""
        key = (page, caption_key(name))
        if key[1].endswith("town board tiles"):
            return self.pictures.many(self.document, page, name)
        nth = self.met[key]
        self.met[key] += 1
        found = [self.pictures.find(self.document, page, name, nth)]
        if key[1] == "morale miniature":  # three pictures of one part, the largest shows it best
            found = [max(self.pictures.many(self.document, page, name), key=lambda id_: self.pictures.size(id_)[0])]
        return found

    def section(self, items: list[dict]) -> list[list[str]]:
        """The front and, where the guide shows it, the reverse of every item; empty for the reverse sides themselves."""
        names = [i.get("name") or i.get("caption") for i in items]
        keys = [caption_key(n) for n in names]
        found = [self._next(i["pdf_page"], n) for i, n in zip(items, names)]
        fronts = {k for k, i in zip(keys, items) if i["kind"] != "reverse_side"}
        # Front, reverse, front, reverse: the neighbours belong together. One Hero card carries Heroes of two factions.
        in_pairs = all((i["kind"] == "reverse_side") == (n % 2 == 1) for n, i in enumerate(items)) and len(items) % 2 == 0
        own: dict[str, list[list[str]]] = defaultdict(list)
        decks: list[tuple[int, list[str]]] = []
        for index, (item, key, ids) in enumerate(zip(items, keys, found)):
            if item["kind"] == "reverse_side":
                name = REVERSE.sub("", key)
                if match := next((f for f in fronts if name and (f == name or name.endswith(" " + f))), None):
                    own[match].append(ids)
                else:
                    decks.append((index, ids))
        result: list[list[str]] = []
        turn: dict[str, int] = defaultdict(int)
        for index, (item, key, ids) in enumerate(zip(items, keys, found)):
            if item["kind"] == "reverse_side":
                result.append([])
                continue
            back: list[str] = []
            if in_pairs:
                back = found[index + 1]
            elif own.get(key):
                back = own[key][min(turn[key], len(own[key]) - 1)]
                turn[key] += 1
            elif decks:
                back = ([d for i, d in decks if i < index] or [decks[0][1]])[-1]
            result.append(ids + back)
        return result


FIGURE_PLACES = re.compile(r"^(rules/|setup/|tutorial/[srl]\d|family/|location/|play/)")
PLAY_PAGES = {
    "setup", "setup-battlefield", "turn", "move", "discover", "town", "recruit", "round-resource", "round-astrologers", "round-start",
    "round-end", "combat-board", "combat-units", "combat-initiative", "combat-move", "attack", "siege", "battlefield",
}


def share(value: float, whole: float) -> int:
    """A length as part of the page in 1/10000."""
    return max(0, min(10000, round(value / whole * 10000)))
