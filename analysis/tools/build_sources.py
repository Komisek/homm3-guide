#!/usr/bin/env python3
"""Build analysis/data/sources.json from the skill's registry and our own verification runs.

Reads (never writes) /home/komisek/projects/homm3-board-game-skill/skill/references/official-source-registry.md,
work/url-check.json (HTTP HEAD results), work/local-sha256.txt, work/remote-sha256-5guides.txt and pdfinfo.
No official file is copied; only URLs, hashes and metadata are stored.
"""
import json, os, re, subprocess, sys
from urllib.parse import unquote

SKILL = "/home/komisek/projects/homm3-board-game-skill"
REG = f"{SKILL}/skill/references/official-source-registry.md"
PDFDIR = f"{SKILL}/data/official"
IDS = {
 "homm-rulebook_EN.pdf": ("rulebook", "rules", "Core Rulebook"),
 "homm-mission-book_EN.pdf": ("mb-core", "mission_book", "Core Mission Book"),
 "homm-sg-mission-book_EN.pdf": ("mb-sg", "mission_book", "Stretch Goals Mission Book (Tower + first-campaign stretch goals)"),
 "homm-rampart-mission-book_EN.pdf": ("mb-rampart", "mission_book", "Rampart Mission Book"),
 "homm-fortress-mission-book_EN.pdf": ("mb-fortress", "mission_book", "Fortress Mission Book"),
 "homm-inferno-mission-book_EN.pdf": ("mb-inferno", "mission_book", "Inferno Mission Book"),
 "homm-tournament-book_EN.pdf": ("tournament-book", "rules", "Tournament Book"),
 "homm-battlefield-rulebook_EN.pdf": ("battlefield-rulebook", "rules", "Battlefield Rulebook"),
 "homm-designers-commentary_EN.pdf": ("astrologers-answer", "clarifications", "Astrologers Answer (Designer's Commentary)"),
 "ENG HoMM - Rulebook Supplement - WEB_EN.pdf": ("intro-scenario", "rules", "Introduction Scenario (Rulebook Supplement)"),
 "HoMM-Stronghold-Mission-Book_EN.pdf": ("mb-stronghold", "mission_book", "Stronghold Mission Book"),
 "HoMM-Conflux-Mission-Book_EN.pdf": ("mb-conflux", "mission_book", "Conflux Mission Book"),
 "HoMM-Cove-Mission-Book_EN.pdf": ("mb-cove", "mission_book", "Cove Mission Book"),
 "HoMM-Naval-Battles-Mission-Book_EN.pdf": ("mb-naval", "mission_book", "Naval Battles Mission Book"),
 "HoMM-SG2-Mission-Book_EN.pdf": ("mb-sg2", "mission_book", "Additional Content Mission Book (SG2)"),
 "HoMM-Core-Game-Content-Guide_EN.pdf": ("cg-core", "content_guide", "Core Game Content Guide"),
 "HoMM-Tower+SG-Content-Guide_EN.pdf": ("cg-tower-sg", "content_guide", "Tower + Stretch Goals Content Guide"),
 "HoMM-Rampart-Content-Guide_EN.pdf": ("cg-rampart", "content_guide", "Rampart Content Guide"),
 "HoMM-Fortress-Content-Guide_EN.pdf": ("cg-fortress", "content_guide", "Fortress Content Guide"),
 "HoMM-Inferno-Content-Guide_EN.pdf": ("cg-inferno", "content_guide", "Inferno Content Guide"),
 "HoMM-Battlefield-Content-Guide_EN.pdf": ("cg-battlefield", "content_guide", "Battlefield Content Guide"),
 "HoMM-Stronghold-Content-Guide_EN.pdf": ("cg-stronghold", "content_guide", "Stronghold Content Guide"),
 "HoMM-Conflux-Content-Guide_EN.pdf": ("cg-conflux", "content_guide", "Conflux Content Guide"),
 "HoMM-Cove-Content-Guide_EN.pdf": ("cg-cove", "content_guide", "Cove Content Guide"),
 "HoMM-Naval-Battles-Content-Guide_EN.pdf": ("cg-naval", "content_guide", "Naval Battles Content Guide"),
 "HoMM-SG-Regular-Content-Guide_EN.pdf": ("cg-sg-regular", "content_guide", "Stretch Goals Regular Content Guide"),
 "HoMM-SG-Crystal-Content-Guide_EN.pdf": ("cg-sg-crystal", "content_guide", "Stretch Goals Crystal Content Guide"),
 "HoMM-Trays-Guide_EN.pdf": ("trays-b1", "tray_guide", "Trays Guide (Big Box 1)"),
 "HoMM-Trays-Guide-BB2_EN.pdf": ("trays-b2", "tray_guide", "Trays Guide (Big Box 2)"),
}
PRODUCT = {"rulebook": "core", "mb-core": "core", "mb-sg": "tower-sg", "mb-rampart": "rampart", "mb-fortress": "fortress",
 "mb-inferno": "inferno", "tournament-book": "core", "battlefield-rulebook": "battlefield", "astrologers-answer": "core",
 "intro-scenario": "intro", "mb-stronghold": "stronghold", "mb-conflux": "conflux", "mb-cove": "cove", "mb-naval": "naval-battles",
 "mb-sg2": "sg-regular", "cg-core": "core", "cg-tower-sg": "tower-sg", "cg-rampart": "rampart", "cg-fortress": "fortress",
 "cg-inferno": "inferno", "cg-battlefield": "battlefield", "cg-stronghold": "stronghold", "cg-conflux": "conflux", "cg-cove": "cove",
 "cg-naval": "naval-battles", "cg-sg-regular": "sg-regular", "cg-sg-crystal": "sg-crystal", "trays-b1": "box-1", "trays-b2": "box-2"}

def main(out):
    reg = open(REG).read()
    head = {r["url"]: r for r in json.load(open("work/url-check.json"))["results"]}
    local_sha = {}
    for line in open("work/local-sha256.txt"):
        h, n = line.rstrip("\n").split("  ", 1); local_sha[n] = h
    remote_sha = {}
    for line in open("work/remote-sha256-5guides.txt"):
        h, n = line.rstrip("\n").split("  ", 1); remote_sha[n.replace("remote:", "")] = h
    pn = json.load(open("work/page-number-check.json"))
    en = {}   # filename -> (url, sha, cz_url, cz_sha, pages)
    for row in reg.splitlines():
        if not row.startswith("|"): continue
        m = re.search(r"\[EN\]\((\S+?)\)\s*`([0-9a-f]{64})`\s*\|\s*\[CZ\]\((\S+?)\)\s*`([0-9a-f]{64})`", row)
        if m:
            pages = int(re.search(r"\|\s*(\d+)\s*\|", row).group(1))
            en[unquote(m.group(1).rsplit("/", 1)[1])] = dict(url=m.group(1), sha=m.group(2), cz_url=m.group(3), cz_sha=m.group(4), pages=pages)
            continue
        m = re.search(r"\[PDF\]\((\S+?)\)\s*\|\s*`([0-9a-f]{64})`", row)
        if m:
            pg = re.search(r"/\s*(\d+)\s*\|", row)
            en[unquote(m.group(1).rsplit("/", 1)[1])] = dict(url=m.group(1), sha=m.group(2), cz_url=None, cz_sha=None, pages=int(pg.group(1)) if pg else None)
    docs = []
    for fn, (sid, kind, title) in IDS.items():
        r = en[fn]
        info = subprocess.run(["pdfinfo", os.path.join(PDFDIR, fn)], capture_output=True, text=True).stdout
        pages = int(re.search(r"Pages:\s+(\d+)", info).group(1))
        h = head.get(r["url"], {})
        pchk = pn.get(fn[:-4], {})
        d = {
            "id": sid, "kind": kind, "title": title, "product": PRODUCT[sid], "language": "en", "official": True,
            "publisher": "Archon Studio",
            "url": r["url"],
            "file_name": fn,
            "pages": pages,
            "pages_in_skill_registry": r["pages"],
            "version_printed": (pchk.get("version") or [None])[0],
            "copyright_year_printed": (pchk.get("copyright_years") or [None])[-1],
            "printed_page_equals_pdf_page": True if kind != "tray_guide" else None,
            "sha256_registry": r["sha"],
            "sha256_local_archive": local_sha.get(fn),
            "local_archive_matches_registry": local_sha.get(fn) == r["sha"],
            "http_check": {"date": "2026-12-30", "method": "HEAD", "status": h.get("status"), "content_length": h.get("content_length"),
                           "last_modified": h.get("last_modified"), "size_equals_local_archive": h.get("size_matches_local_archive")},
            "czech_companion": None,
        }
        if fn in remote_sha:
            d["sha256_published_file_2026-12-30"] = remote_sha[fn]
            d["note"] = ("Local archive copy is byte-different from the published file (hash differs, file is larger) but the "
                         "text layer is identical; the registry hash equals the published file.")
        if sid == "trays-b2":
            d["note"] = "Image-only PDF (no text layer); cavity codes were read from a 100 dpi render."
        if r["cz_url"]:
            hc = head.get(r["cz_url"], {})
            d["czech_companion"] = {"url": r["cz_url"], "sha256_registry": r["cz_sha"], "language": "cs",
                                    "http_check": {"date": "2026-12-30", "method": "HEAD", "status": hc.get("status"),
                                                   "content_length": hc.get("content_length"), "last_modified": hc.get("last_modified")},
                                    "note": "Not downloaded or read in this analysis; URL verified only."}
        docs.append(d)
    out_obj = {
        "_about": {
            "what": "Registry of the sources used for the analysis and to be deep-linked from the app.",
            "extraction": "URLs and registry hashes: copied from the skill's official-source-registry.md (verified there on 2026-11-01). "
                          "HTTP status, sizes and dates: our own HEAD requests on 2026-12-30 (all 44 returned 200). Page counts: pdfinfo on the local archive.",
            "limits": ["The landing page https://archon-studio.com/downloads/heroes-iii answered HTTP 403 to automated requests on 2026-12-30, "
                       "so the list of links on that page could not be re-read; each direct file URL was checked individually instead.",
                       "Czech companion PDFs were not opened; only their URLs were verified.",
                       "Nothing was downloaded into the output; hashes of published files were computed in-stream for the five files whose local copies differ."],
            "deep_link_rule": "Open '<url>#page=<n>' - printed page numbers equal PDF page indexes in every official book.",
        },
        "landing_pages": [
            {"id": "archon-downloads", "url": "https://archon-studio.com/downloads/heroes-iii", "official": True,
             "http_check": {"date": "2026-12-30", "status": "HTTP 403 for automated clients (page exists for browsers per the skill registry, 2026-11-01)"}},
        ],
        "documents": docs,
        "other_official_links": [
            {"id": "archon-combat-article", "url": "https://archon-studio.com/blog/news-1/fight-fight-fight-combat-system-explained",
             "title": "Archon news article on the combat system", "official": True, "verified_by_us": False, "source": "skill/references/sources.md"},
            {"id": "archon-discord", "url": "https://discord.com/invite/KpBCetd", "title": "Archon Studio Discord invite", "official": True,
             "verified_by_us": False, "source": "skill/references/sources.md"},
        ],
        "community_sources_unofficial": [
            {"id": "rewrite-repo", "url": "https://github.com/Heegu-sama/Homm3BG", "title": "Rule Book Rewrite project", "official": False},
            {"id": "rewrite-v2.0.1", "url": "https://github.com/Heegu-sama/Homm3BG/releases/download/v2.0.1/Heroes3_English_Rules_Rewrite_2_0_1.pdf",
             "title": "Rules Rewrite v2.0.1 (EN)", "official": False, "sha256_in_skill": "72d6ec8fad4cb132ac5aad9d3d24cdf9412cc7bc41264f2aee528fc8f2a6f405"},
            {"id": "rewrite-cs-build", "url": "https://raw.githubusercontent.com/qwrtln/Homm3BG-build-artifacts/cs/main_cs.pdf",
             "title": "Rules Rewrite - Czech experimental build", "official": False},
            {"id": "fan-mission-book-repo", "url": "https://github.com/qwrtln/Homm3BG-mission-book", "title": "Fan-Made Mission Book project", "official": False},
            {"id": "fan-mission-book-v2.0", "url": "https://github.com/qwrtln/Homm3BG-mission-book/releases/download/v2.0/Heroes3_English_Fan_Made_Mission_Book_2_0.pdf",
             "title": "Fan-Made Mission Book v2.0 (EN)", "official": False, "sha256_in_skill": "737e420ee1395f516e23028e1d24c5884aeeb7a867862a75e398c267fa7d7749"},
            {"id": "fan-mission-book-cs-build", "url": "https://raw.githubusercontent.com/qwrtln/Homm3BG-mission-book-build-artifacts/cs/main_cs.pdf",
             "title": "Fan-Made Mission Book - Czech experimental build", "official": False},
            {"id": "wiki", "url": "https://en.homm3bg.wiki/", "title": "Community card database / wiki", "official": False},
            {"id": "bgg", "url": "https://boardgamegeek.com/boardgame/355326/heroes-of-might-and-magic-iii-the-board-game", "title": "BoardGameGeek game page", "official": False},
            {"id": "bgg-rewrite-thread", "url": "https://boardgamegeek.com/thread/3235221/the-rule-book-rewrite-project", "title": "BGG rewrite discussion", "official": False},
            {"id": "map-editor", "url": "https://github.com/zedero/HoMM3Boardgame", "title": "Scenario map editor", "official": False},
            {"id": "zatrolene-hry", "url": "https://www.zatrolene-hry.cz/spolecenska-hra/heroes-of-might-magic-iii-the-board-game-12914/", "title": "Czech discussion and files (Zatrolene hry)", "official": False},
            {"id": "reddit", "url": "https://www.reddit.com/r/homm3boardgame/", "title": "Subreddit", "official": False},
        ],
        "community_note": "Community URLs are copied from skill/references/sources.md and were NOT re-verified by us. They are not rules authorities; "
                          "the app should list them only as 'further reading' and never mix them with official citations.",
        "local_inputs_not_public": [
            {"id": "skill", "path": "homm3-board-game-skill/skill (SKILL.md + references/*.md)", "what": "Pavel's private rules-assistant skill"},
            {"id": "inventory-guide", "path": "homm3-board-game-skill/data/inventory/Heroes_III_inventar_a_mapa_krabic.pdf (+ .docx)", "what": "Pavel's inventory and box map, 8 pages, with 11 photographs"},
        ],
    }
    json.dump(out_obj, open(out, "w"), ensure_ascii=False, indent=1)
    print("documents", len(docs), "cz", sum(1 for d in docs if d["czech_companion"]),
          "hash-mismatch-local", [d["id"] for d in docs if not d["local_archive_matches_registry"]],
          "pages-diff", [(d["id"], d["pages"], d["pages_in_skill_registry"]) for d in docs if d["pages"] != d["pages_in_skill_registry"]])

if __name__ == "__main__":
    main(sys.argv[1])
