#!/usr/bin/env python3
"""Asks whether the linked documents still exist and whether the publisher has changed them.

Usage: tools/check_links.py

For use by hand before a release; the build never goes online for this. It sends one HEAD request per address of
analysis/data/sources.json, without anything about the person who runs it. Size and date of an official document are
compared with the registry: when they differ, there is a newer version and the texts that cite it need another look.
"""
from __future__ import annotations

import json
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor

from build_content import DATA

REFUSED = {401, 403, 405, 429, 999}


class KeepHead(urllib.request.HTTPRedirectHandler):
    """Python turns a redirected HEAD into a GET, which would load whole documents."""

    def redirect_request(self, *args, **kwargs):
        request = super().redirect_request(*args, **kwargs)
        if request:
            request.method = "HEAD"
        return request


def addresses(sources: dict):
    """Each address with the record of the last check, if there is one."""
    for document in sources["documents"]:
        for version in filter(None, (document, document.get("czech_companion"))):
            yield version["url"], version.get("http_check") or {}
    for group in ("landing_pages", "other_official_links", "community_sources_unofficial"):
        for link in sources[group]:
            yield link["url"], {}


def check(address: tuple[str, dict]) -> tuple[str, str]:
    url, known = address
    request = urllib.request.Request(url, method="HEAD", headers={"User-Agent": "link-check"})
    try:
        with urllib.request.build_opener(KeepHead).open(request, timeout=20) as answer:
            found = answer.headers
    except urllib.error.HTTPError as error:
        return ("by hand", f"{url}: the server does not answer programs ({error.code})") if error.code in REFUSED else ("gone", f"{url}: {error}")
    except OSError as error:
        return "gone", f"{url}: {error}"
    for name, field in (("size", "content_length"), ("date", "last_modified")):
        now = found.get(field.replace("_", "-"))
        if known.get(field) and now and now != known[field]:
            return "changed", f"{url}: {name} was {known[field]}, is {now}"
    return "fine", url


def main() -> int:
    sources = json.loads((DATA / "sources.json").read_text(encoding="utf-8"))
    with ThreadPoolExecutor(4) as pool:
        results = sorted(pool.map(check, addresses(sources)))
    for state, text in results:
        if state != "fine":
            print(f"{state.upper()}: {text}")
    states = [state for state, _ in results]
    print(f"{len(results)} addresses: " + ", ".join(f"{states.count(state)} {state}" for state in ("fine", "changed", "gone", "by hand")))
    return 1 if {"changed", "gone"} & set(states) else 0


if __name__ == "__main__":
    sys.exit(main())
