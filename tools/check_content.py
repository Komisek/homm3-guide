#!/usr/bin/env python3
"""Checks the generated content files.

Usage: tools/check_content.py [--against DIR ...]

1. The files in app/src/main/assets/content are what tools/build_content.py makes from the current input.
2. No text mentions private notes, local paths or remarks about how the data was read.
3. English and Czech texts name the same numbers.
4. Links inside texts lead somewhere.
5. No Czech text uses a word of content/wrong-terms.txt, for which the official Czech Rulebook has another one.
6. The project holds no PDF, scan, photo or font. The only pictures are screenshots of the app itself, in docs/screenshots.
7. With --against: no text shares a run of 8 or more words with the reference texts in DIR (plain .txt files of the
   official books, which are not part of this project). Long lists of names are not counted.
"""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
import tempfile
import unicodedata
from pathlib import Path

from build_content import CONTENT, ROOT, Builder

ASSETS = ROOT / "app" / "src" / "main" / "assets" / "content"
PRIVATE = re.compile(
    r"pavel|komisek|rypien|homm3-board-game-skill|skill/|SKILL\.md|/home/|\bdpi\b|text layer|text-layer|placeholder|"
    r"\bbrief's\b|low-resolution|low resolution|barcode|\bwork/|our count from|\bmy count|this job|machine-readable|data set|"
    r"\b[a-z]+_[a-z_]+\b|counts match|\bsee issues\b|\bmy (?:multiplication|addition|reading|guess)\b", re.IGNORECASE)
# Files that could hold official material. The icons and diagrams of the app are drawings written as code or XML.
PICTURES = {".pdf", ".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp", ".tif", ".tiff", ".svg", ".ico", ".heic", ".avif", ".psd", ".ttf", ".otf", ".zip"}
SCREENSHOTS = "docs/screenshots/"
OUTPUT = {".git", ".gradle", ".kotlin", ".idea", ".venv", "build", "dist", "work"}
# Number words. "both", "second" and the like are left out: they rarely match one to one between the languages.
WORDS = {
    "en": {"two": 2, "twice": 2, "three": 3, "four": 4, "five": 5, "six": 6, "seven": 7, "eight": 8, "nine": 9, "ten": 10},
    "cs": {"dva": 2, "dvě": 2, "dvou": 2, "dvěma": 2, "dvakrát": 2, "tři": 3, "tří": 3, "třem": 3, "třemi": 3, "třech": 3,
           "třikrát": 3, "čtyři": 4, "čtyř": 4, "čtyřmi": 4, "čtyřech": 4, "pět": 5, "pěti": 5, "šest": 6, "šesti": 6,
           "sedm": 7, "sedmi": 7, "osm": 8, "osmi": 8, "devět": 9, "devíti": 9, "deset": 10, "deseti": 10},
}


def texts(value, path=""):
    """All texts of a content file with their place."""
    if isinstance(value, dict):
        if set(value) == {"en", "cs"}:
            yield path, value["en"], value["cs"]
        else:
            for key, item in value.items():
                yield from texts(item, f"{path}/{value.get('id', '') if key != 'id' else ''}{'.' if value.get('id') else ''}{key}")
    elif isinstance(value, list):
        for i, item in enumerate(value):
            yield from texts(item, f"{path}[{i}]")
    elif isinstance(value, str) and " " in value:
        yield path, value, None


# Names keep their English words in Czech: "Two-way" is a kind of Monolith, and a title stands in quotes.
NAMES = re.compile(r"""\b(?:one|two)-way\b|"[^"]*"|„[^“]*“|(?<!\w)'[^']*'(?!\w)""", re.IGNORECASE)


def numbers(text: str, language: str) -> set[int]:
    found = {int(n) for n in re.findall(r"\d+", text)}
    found |= {WORDS[language][w] for w in re.findall(r"\w+", text.lower()) if w in WORDS[language]}
    return {n for n in found if n >= 2}


def same_numbers(english: str, czech: str) -> bool:
    """True when both texts name the same numbers; number words inside names may be missing on one side."""
    digits = set(map(int, re.findall(r"\d+", english + " " + czech)))
    en, cs = numbers(english, "en"), numbers(czech, "cs")
    in_names = {n for text, language in ((english, "en"), (czech, "cs"))
                for name in NAMES.findall(text) for n in numbers(name, language)} - digits
    return en - in_names == cs - in_names


def wrong_terms() -> list[tuple[re.Pattern, str]]:
    lines = (CONTENT / "wrong-terms.txt").read_text(encoding="utf-8").splitlines()
    pairs = [line.rsplit(" | ", 1) for line in lines if line.strip() and not line.startswith("#")]
    return [(re.compile(pattern, re.IGNORECASE), right) for pattern, right in pairs]


def project_files() -> list[str]:
    """The files of the project. In a downloaded archive, where Git knows nothing, everything but the build folders."""
    listed = subprocess.run(["git", "ls-files", "-z"], cwd=ROOT, capture_output=True, text=True)
    if listed.returncode == 0:
        return listed.stdout.split("\0")[:-1]
    found = (path.relative_to(ROOT) for path in ROOT.rglob("*") if path.is_file())
    return [path.as_posix() for path in found if not OUTPUT & set(path.parts)]


def words(text: str) -> list[str]:
    folded = unicodedata.normalize("NFKD", text.lower()).replace("’", "'")
    folded = "".join(c for c in folded if not unicodedata.combining(c))
    return re.findall(r"[a-z0-9']+", folded)


def references(folders: list[Path], size: int) -> dict[int, str]:
    runs: dict[int, str] = {}
    for folder in folders:
        for path in [folder] if folder.is_file() else sorted(folder.rglob("*.txt")):
            tokens = words(path.read_text(encoding="utf-8", errors="replace"))
            for i in range(len(tokens) - size + 1):
                runs.setdefault(hash(tuple(tokens[i:i + size])), path.name)
    return runs


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--against", type=Path, nargs="*", default=[], help="folders or files with reference texts")
    parser.add_argument("--run", type=int, default=8, help="length of a copied run in words")
    args = parser.parse_args()
    problems: list[str] = []

    with tempfile.TemporaryDirectory() as folder:
        fresh = Path(folder)
        builder = Builder()
        builder.build()
        builder.write(fresh)
        expected = {p.relative_to(fresh).as_posix(): p.read_bytes() for p in fresh.rglob("*.json")}
        actual = {p.relative_to(ASSETS).as_posix(): p.read_bytes() for p in ASSETS.rglob("*.json")} if ASSETS.exists() else {}
        for name in sorted(set(expected) | set(actual)):
            if expected.get(name) != actual.get(name):
                problems.append(f"{name}: not up to date, run tools/build_content.py")

    exceptions = {line.strip() for line in (CONTENT / "number-exceptions.txt").read_text(encoding="utf-8").splitlines()
                  if line.strip() and not line.startswith("#")}
    used = set()
    wrong = wrong_terms()
    links = builder.article_ids | {f"faq/{i}" for i in builder.faq_ids} | builder.ruling_ids | builder.location_ids
    checked = 0
    for name, data in expected.items():
        for path, english, czech in texts(json.loads(data)):
            checked += 1
            where = f"{name} {path}"
            for text in filter(None, (english, czech)):
                if match := PRIVATE.search(text):
                    problems.append(f"{where}: private or technical remark '{match.group(0)}'")
                for link in re.findall(r"\[\[([^|\]]+)\|", text):
                    if link not in links:
                        problems.append(f"{where}: broken link '{link}'")
            for pattern, right in wrong:
                if czech and (match := pattern.search(czech)):
                    problems.append(f"{where}: '{match.group(0)}' should be {right}")
            if czech and not same_numbers(english, czech):
                if english in exceptions:
                    used.add(english)
                else:
                    problems.append(f"{where}: numbers differ: {sorted(numbers(english, 'en'))} / {sorted(numbers(czech, 'cs'))}\n"
                                    f"    EN {english}\n    CS {czech}")
    for english in sorted(exceptions - used):
        problems.append(f"content/number-exceptions.txt: not needed: {english[:70]}")

    for name in project_files():
        if Path(name).suffix.lower() in PICTURES and not name.startswith(SCREENSHOTS):
            problems.append(f"{name}: no official or foreign pictures and documents in this project")

    if args.against:
        runs = references(args.against, args.run)
        for name, data in expected.items():
            for path, english, czech in texts(json.loads(data)):
                for text in filter(None, (english, czech)):
                    tokens = words(text)
                    for i in range(len(tokens) - args.run + 1):
                        source = runs.get(hash(tuple(tokens[i:i + args.run])))
                        if source:
                            problems.append(f"{name} {path}: same {args.run} words as {source}: '{' '.join(tokens[i:i + args.run])}'")
                            break

    for problem in problems:
        print("ERROR:", problem)
    print(f"{checked} texts checked, {len(problems)} problems")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
