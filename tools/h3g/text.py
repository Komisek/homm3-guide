"""Parser for the authored text files in content/ (the format is described in docs/content-pipeline.md)."""
from __future__ import annotations

import re
from dataclasses import dataclass, field
from pathlib import Path

HEADER = re.compile(r"^([a-zA-Z][A-Za-z0-9.-]*):(?:\s+(.*))?$")
SIGN = re.compile(r"^\[([a-z][a-z-]*)(?: ([^\s\]]+))?\] ")  # "[icon] " or "[icon picture] " at the start of a line
BLOCK_KINDS = {
    "s": "s",  # summary, the short answer
    "p": "p",  # paragraph
    "-": "li",  # bullet
    "#": "h",  # subheading
    "!": "w",  # caution
    "T": "t",  # table reference
    "D": "d",  # reference to a drawing
    ">": "a",  # something a player may do: "[icon picture] what | cost | link"
    "c": "c",  # what one official text says
    "@": "o",  # option of a ruling
    "n": "n",  # note
}


class ContentError(Exception):
    """A problem in an authored file. The message names file and line."""


@dataclass
class Block:
    kind: str
    en: str = ""
    cs: str | None = None
    refs: list[str] = field(default_factory=list)  # raw citation or unit codes after "@@"
    key: str = ""  # option id, claim citation, table or drawing id, link of an action
    number: int | None = None
    line: int = 0
    icon: str = ""
    picture: str = ""
    cost: str = ""
    cost_cs: str | None = None


@dataclass
class Record:
    id: str
    file: str
    line: int
    head: dict[str, str] = field(default_factory=dict)
    lists: dict[str, list[str]] = field(default_factory=dict)  # repeatable header keys
    blocks: list[Block] = field(default_factory=list)

    def words(self, key: str) -> list[str]:
        return self.head.get(key, "").split()

    def commas(self, key: str) -> list[str]:
        return [part.strip() for part in self.head.get(key, "").split(",") if part.strip()]

    def text(self, key: str) -> dict | str | None:
        en = self.head.get(key)
        if en is None:
            return None
        return localized(en, self.head.get(key + ".cs"))


def localized(en: str, cs: str | None) -> dict | str:
    """A text for the app: a plain string while only English exists."""
    return en if cs is None else {"en": en, "cs": cs}


REPEATABLE = {"take"}


def read_records(path: Path) -> list[Record]:
    """Reads one authored file with "=== id" records."""
    records: list[Record] = []
    current: Record | None = None
    in_header = False
    last: Block | None = None
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        line = raw.rstrip()
        where = f"{path}:{number}"
        if line.startswith("# --") or (current is None and line.startswith("#")):
            continue
        if line.startswith("=== "):
            current = Record(id=line[4:].strip(), file=str(path), line=number)
            if any(r.id == current.id and r.file == current.file for r in records):
                raise ContentError(f"{where}: record '{current.id}' exists twice")
            records.append(current)
            in_header, last = True, None
            continue
        if not line:
            in_header = in_header and not (current and current.head)
            continue
        if current is None:
            raise ContentError(f"{where}: text before the first record")
        if in_header:
            header = HEADER.match(line)
            if header:
                key, value = header.group(1), (header.group(2) or "").strip()
                if key in REPEATABLE:
                    current.lists.setdefault(key, []).append(value)
                elif key in current.head:
                    raise ContentError(f"{where}: header '{key}' exists twice")
                else:
                    current.head[key] = value
                continue
            in_header = False
        last = _body_line(line, number, where, current, last)
    return records


def _body_line(line: str, number: int, where: str, record: Record, last: Block | None) -> Block:
    if line.startswith("~ "):
        if last is None or last.cs is not None:
            raise ContentError(f"{where}: Czech line without an English line before it")
        last.cs = line[2:].strip()
        if last.kind == "a":
            last.cs, last.cost_cs = _cells(last.cs, 2, where)
        return last
    mark, _, rest = line.partition(" ")
    if mark.isdigit():
        text, refs = _split_refs(rest)
        block = Block("st", text, refs=refs, number=int(mark), line=number)
        _take_sign(block)
    elif last is not None and last.kind == "o" and not last.en and mark not in BLOCK_KINDS:
        last.en = line.strip()
        return last
    elif mark in BLOCK_KINDS:
        kind = BLOCK_KINDS[mark]
        text, refs = _split_refs(rest)
        block = Block(kind, text, refs=refs, line=number)
        if kind in ("t", "d"):
            block.key, block.en = text.strip(), ""
        elif kind == "c":
            block.key, _, block.en = text.partition(" ")
        elif kind == "o":
            block.key, _, tail = text.partition(" ")
            block.refs, block.en = tail.split(), ""
        elif kind == "li":
            _take_sign(block)
        elif kind == "a":
            _take_sign(block)
            if not block.icon:
                raise ContentError(f"{where}: an action starts with its icon")
            block.en, block.cost, block.key = _cells(block.en, 3, where)
    elif last is not None and last.kind == "o" and not last.en:
        last.en = line.strip()
        return last
    else:
        raise ContentError(f"{where}: unknown block mark in '{line[:60]}'")
    record.blocks.append(block)
    return block


def _take_sign(block: Block) -> None:
    sign = SIGN.match(block.en)
    if sign:
        block.icon, block.picture, block.en = sign.group(1), sign.group(2) or "", block.en[sign.end():]


def _cells(text: str, count: int, where: str) -> list[str]:
    cells = [cell.strip() for cell in text.split("|")]
    if len(cells) != count or not all(cells):
        raise ContentError(f"{where}: expected {count} parts with a \"|\" between them")
    return cells


def _split_refs(text: str) -> tuple[str, list[str]]:
    body, sep, refs = text.partition(" @@ ")
    return body.strip(), refs.split() if sep else []


def read_rows(path: Path, columns: int) -> list[list[str]]:
    """Reads a "a | b | c" list. Short rows are filled with empty strings."""
    rows = []
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        cells = [cell.strip() for cell in line.split("|")]
        if columns and len(cells) != columns:
            raise ContentError(f"{path}:{number}: {len(cells)} columns, expected {columns}")
        rows.append(cells)
    return rows


def read_pairs(path: Path) -> dict[str, tuple[str, str | None]]:
    """Reads "key = English" lines, each followed by an optional "~ Czech" line."""
    pairs: dict[str, tuple[str, str | None]] = {}
    last = None
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        line = raw.rstrip()
        if not line or line.startswith("#"):
            continue
        if line.startswith("~ "):
            if last is None or pairs[last][1] is not None:
                raise ContentError(f"{path}:{number}: Czech line without a key before it")
            pairs[last] = (pairs[last][0], line[2:].strip())
            continue
        key, sep, value = line.partition(" = ")
        if not sep:
            raise ContentError(f"{path}:{number}: expected 'key = text'")
        if key in pairs:
            raise ContentError(f"{path}:{number}: key '{key}' exists twice")
        pairs[key.strip()] = (value.strip(), None)
        last = key.strip()
    return pairs
