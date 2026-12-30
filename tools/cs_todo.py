#!/usr/bin/env python3
"""Helps with the Czech texts in content/cs (see docs/translation-guide.md).

Usage: tools/cs_todo.py                     overview of all scopes
       tools/cs_todo.py SCOPE [...]         the open texts of these scopes, each with its number
       tools/cs_todo.py --all SCOPE         all texts of a scope with their Czech version
       tools/cs_todo.py --fill SCOPE FILE…  takes lines "NUMBER ~ Czech text" into content/cs/SCOPE.txt
       tools/cs_todo.py --check SCOPE [...] checks content/cs/SCOPE.txt: unknown lines, numbers, open texts
       tools/cs_todo.py --shared            texts that occur in more than one scope (they belong into common.txt)
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

from build_content import CONTENT, Builder
from check_content import numbers
from h3g.text import ContentError

CZECH = CONTENT / "cs"


def file_of(scope: str) -> Path:
    return CZECH / f"{scope}.txt"


def built(files: list[Path] | None = None) -> Builder:
    builder = Builder(files)
    builder.build()
    return builder


def check(scope: str) -> int:
    path = file_of(scope)
    try:
        builder = built([path] if scope == "common" else [CZECH / "common.txt", path])
    except ContentError as error:
        print("ERROR:", error)
        return 1
    problems = 0
    count = 0
    exceptions = set((CONTENT / "number-exceptions.txt").read_text(encoding="utf-8").splitlines())
    for english, (czech, where) in builder.words.pairs.items():
        if not where.startswith(f"{path}:"):
            continue
        count += 1
        if english not in builder.words.used:
            print(f"ERROR: {where}: this English line is not in the data: {english[:90]}")
            problems += 1
        elif numbers(english, "en") != numbers(czech, "cs") and english not in exceptions:
            print(f"CHECK: {where}: numbers {sorted(numbers(english, 'en'))} / {sorted(numbers(czech, 'cs'))}: {english[:90]}")
            problems += 1
    open_texts = {english for _, english in builder.words.missing.get(scope, [])}
    print(f"{scope}: {count} translations, {problems} to check, {len(open_texts)} texts still open")
    return 1 if problems else 0


def fill(scope: str, files: list[str]) -> int:
    """Writes content/cs/SCOPE.txt: the texts of the scope in their order, with the old and the new translations."""
    path = file_of(scope)
    words = built().words
    texts = list(words.seen.get(scope, {}).items())
    if not texts:
        print(f"ERROR: unknown scope '{scope}'")
        return 1
    elsewhere = {english for english, (_, where) in words.pairs.items() if not where.startswith(f"{path}:")}
    czech = {english: pair[0] for english, pair in words.pairs.items() if english not in elsewhere}
    problems = 0
    for name in files:
        for number, raw in enumerate(Path(name).read_text(encoding="utf-8").splitlines(), start=1):
            line = raw.strip()
            if not line or line.startswith("#"):
                continue
            match = re.match(r"^(\d+)\s*~\s*(.+)$", line)
            if not match or not 1 <= int(match.group(1)) <= len(texts):
                print(f"ERROR: {name}:{number}: expected 'NUMBER ~ Czech text' with a number from 1 to {len(texts)}")
                problems += 1
                continue
            english = texts[int(match.group(1)) - 1][0]
            if english in elsewhere:
                print(f"NOTE: {name}:{number}: already translated in {words.pairs[english][1]}, not used")
                continue
            czech[english] = match.group(2).strip()
    if problems:
        return 1
    lines = [f"# Czech texts of the scope '{scope}'. Format and style: docs/translation-guide.md.", ""]
    for english, where in texts:
        if english in czech:
            lines += [f"# {where}", english, f"~ {czech[english]}", ""]
    path.write_text("\n".join(lines).rstrip() + "\n", encoding="utf-8")
    return check(scope)


def shared() -> int:
    words = built().words
    scopes: dict[str, list[str]] = {}
    for scope, texts in words.seen.items():
        for english in texts:
            scopes.setdefault(english, []).append(scope)
    for english, names in scopes.items():
        if len(names) > 1:
            print(f"# {' '.join(names)}\n{english}\n~ {words.pairs.get(english, ('', ''))[0]}\n")
    return 0


def main() -> int:
    command = sys.argv[1] if len(sys.argv) > 1 else ""
    if command == "--check":
        return max((check(scope) for scope in sys.argv[2:]), default=0)
    if command == "--fill":
        return fill(sys.argv[2], sys.argv[3:])
    if command == "--shared":
        return shared()
    words = built().words
    if not command:
        for scope, texts in sorted(words.seen.items()):
            left = [english for english in texts if english not in words.pairs]
            print(f"{scope:16} {len(left):4} open texts, {sum(map(len, left)):6} characters, {len(texts):4} texts in all")
        return 0
    for scope in [name for name in sys.argv[1:] if name != "--all"]:
        for number, (english, where) in enumerate(words.seen.get(scope, {}).items(), start=1):
            done = english in words.pairs
            if command == "--all":
                print(f"[{number}] {where}\n{english}\n~ {words.pairs[english][0] if done else ''}\n")
            elif not done:
                print(f"[{number}] {where}\n{english}\n")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except BrokenPipeError:
        sys.exit(0)
