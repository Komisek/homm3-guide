"""Citations: short codes in the authored files, "document:pages" strings in the app."""
from __future__ import annotations

import re

from .text import ContentError


class Citations:
    def __init__(self, codes: dict[str, str], pages: dict[str, int]):
        self.codes = codes  # code -> document id
        self.pages = pages  # document id -> number of pages
        self._ordered = sorted(codes, key=len, reverse=True)

    def parse(self, code: str, where: str) -> str:
        for prefix in self._ordered:
            rest = code[len(prefix):]
            if code.startswith(prefix) and re.fullmatch(r"\d+(-\d+)?", rest):
                return self.build(self.codes[prefix], rest, where)
        raise ContentError(f"{where}: unknown citation '{code}'")

    def many(self, codes: list[str], where: str) -> list[str]:
        result = []
        for code in codes:
            cite = self.parse(code, where)
            if cite not in result:
                result.append(cite)
        return result

    def build(self, doc: str, pages: str, where: str) -> str:
        if doc not in self.pages:
            raise ContentError(f"{where}: unknown document '{doc}'")
        first, _, last = pages.partition("-")
        low, high = int(first), int(last or first)
        if not 1 <= low <= high <= self.pages[doc]:
            raise ContentError(f"{where}: {doc} has no page {pages}")
        return f"{doc}:{pages}"

    def from_source(self, source, where: str) -> list[str]:
        """Converts {"doc", "page"} or {"doc", "pages"} objects of analysis/data."""
        if source is None:
            return []
        if isinstance(source, list):
            result: list[str] = []
            for one in source:
                for cite in self.from_source(one, where):
                    if cite not in result:
                        result.append(cite)
            return result
        page = source.get("page", source.get("pdf_page", source.get("pages")))
        if isinstance(page, list):
            page = f"{page[0]}-{page[-1]}" if len(page) > 1 and page[0] != page[-1] else page[0]
        return [self.build(source["doc"], str(page), where)]
