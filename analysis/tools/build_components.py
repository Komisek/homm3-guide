#!/usr/bin/env python3
"""Turn the raw caption parse of the Content Guides into analysis/data/components.json.

Input : work/components-raw.json  (written by parse_content_guides.py)
Output: analysis/data/components.json

Everything in the output is a FACT LIST (names, counts, sizes, page numbers) taken from the captions
printed in the official Content Guides. No rule text and no artwork is copied. Corrections that were
made after looking at the page pictures are listed under "corrections" with their evidence; caption
errors found in the official files are listed under "publisher_caption_issues" and are NOT silently fixed.

Usage: python3 analysis/tools/build_components.py work/components-raw.json analysis/data/components.json
"""
import json
import re
import sys

PRODUCTS = {
    "core": {"name": "Core Game", "wave": 1, "factions": ["Castle", "Dungeon", "Necropolis"], "pavel_box": "B1"},
    "tower-sg": {"name": "Tower expansion + first-campaign Stretch Goals", "wave": 1, "factions": ["Tower"], "pavel_box": "B1"},
    "rampart": {"name": "Rampart expansion", "wave": 1, "factions": ["Rampart"], "pavel_box": "B1"},
    "fortress": {"name": "Fortress expansion", "wave": 1, "factions": ["Fortress"], "pavel_box": "B1"},
    "inferno": {"name": "Inferno expansion", "wave": 1, "factions": ["Inferno"], "pavel_box": "B1"},
    "battlefield": {"name": "Battlefield expansion", "wave": 1, "factions": [], "pavel_box": "B1"},
    "stronghold": {"name": "Stronghold expansion", "wave": 2, "factions": ["Stronghold"], "pavel_box": "B2"},
    "conflux": {"name": "Conflux expansion", "wave": 2, "factions": ["Conflux"], "pavel_box": "B2"},
    "cove": {"name": "Cove expansion", "wave": 2, "factions": ["Cove"], "pavel_box": "B2"},
    "naval-battles": {"name": "Naval Battles expansion", "wave": 2, "factions": [], "pavel_box": None},
    "sg-regular": {"name": "Second-campaign Stretch Goals - Regular (Additional Content)", "wave": 2, "factions": [], "pavel_box": "B2"},
    "sg-crystal": {"name": "Second-campaign Stretch Goals - Crystal (miniatures)", "wave": 2, "factions": [], "pavel_box": "B2"},
}

CATEGORY_RULES = [
    (r"HERO CARD", "hero_card"), (r"AI HERO", "card"),
    (r"TOWN BOARD", "town_board"), (r"MAP TILE", "map_tile"), (r"LOCATION TILE", "location_tile"),
    (r"COMBAT BOARD|BATTLEFIELD BOARD", "board"), (r"ROUND TRACKER", "board"),
    (r"PLASTIC TOKENS", "plastic_piece"), (r"MAP REPLACEMENTS", "plastic_piece"),
    (r"MINIATURE|HERO MODEL", "miniature"),
    (r"CUBES", "cube"), (r"DICE", "die"),
    (r"LEAFLET", "leaflet"), (r"PLAYER.S AID", "player_aid"), (r"BOOK|COMMENTARY", "book"),
    (r"TOKEN|^VALUABLES$|^BUILDING MATERIALS$|DEFENSE / PARALYSIS", "token"),
    (r"CARD|NEUTRAL UNIT|ASTROLOGERS|WAR MACHINES|SUMMONED UNITS|ARROW TOWER|EMPOWERED STATISTICS|UNIT", "card"),
]


def category(title):
    t = title.upper()
    if "SPELL BOOK TOKEN" in t or "SPELLS BOOK TOKEN" in t:
        return "token"
    for rx, cat in CATEGORY_RULES:
        if re.search(rx, t):
            return cat
    return "other"


def slug(s):
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")


def main():
    src, dst = sys.argv[1:3]
    raw = json.load(open(src))
    corrections = []
    issues = []
    products = []
    for g in raw["guides"]:
        pid = g["product_id"]
        meta = PRODUCTS[pid]
        sections = []
        for s in g["sections"]:
            title = s["title"]
            items = []
            back = None
            for it in s["items"]:
                if it["kind"] == "reverse":
                    back = re.sub(r"^REVERSE\s*-?\s*", "", it["caption"]).strip() or None
                    items.append({"kind": "reverse_side", "caption": it["caption"], "pdf_page": it["pdf_page"]})
                    continue
                if it["kind"] == "note":
                    items.append({"kind": "caption_without_count", "caption": it["caption"], "pdf_page": it["pdf_page"]})
                    continue
                name = it["name"]
                entry = {"kind": "item", "name": name, "count": it["count"], "pdf_page": it["pdf_page"]}
                # attributes such as "Base: 25 mm Color: red"
                for a in it.get("attributes") or []:
                    m = re.search(r"Base:\s*([\d,\.]+)\s*mm", a)
                    if m:
                        entry["base_mm"] = m.group(1)
                    m = re.search(r"Colou?r:\s*(.+)$", a)
                    if m:
                        entry["colour"] = m.group(1).strip()
                m = re.match(r"^(.*?)\s*Size:\s*(.+?)\s*mm$", name)
                if m:  # Battlefield obstacles carry their own size in the caption
                    entry["name"] = m.group(1).strip()
                    entry["size_mm"] = m.group(2).replace(" ", "")
                m = re.search(r"\((#?[A-Z]\d+)\)?$", entry["name"])
                if category(title) == "map_tile" and m:
                    entry["tile_id_as_printed"] = m.group(1)
                    if not entry["name"].endswith(")"):
                        entry["name"] += ")"
                        corrections.append({"product": pid, "section": title, "pdf_page": it["pdf_page"],
                                            "what": f"caption '{name}' lacks the closing bracket in print; bracket added",
                                            "evidence": "text layer"})
                if it.get("after_reverse"):
                    entry["back_group"] = it["after_reverse"]
                items.append(entry)
            sec = {
                "id": f"{pid}/{slug(title)}-p{s['pdf_page_start']}",
                "title_as_printed": title,
                "category": category(title),
                "printed_total": s["printed_total"],
                "sum_of_listed_counts": s["sum_of_item_counts"],
                "totals_agree": s["total_matches"],
                "size_mm": s["size_mm"],
                "pdf_pages": [s["pdf_page_start"], s["pdf_page_end"]],
                "distinct_items": sum(1 for i in items if i["kind"] == "item"),
                "items": items,
            }
            sections.append(sec)
        products.append({
            "id": pid, "name": meta["name"], "wave": meta["wave"], "factions": meta["factions"],
            "pavel_box": meta["pavel_box"],
            "source_file": g["source_file"], "version_printed": g["version_printed"], "pdf_pages": g["pdf_pages"],
            "printed_page_equals_pdf_page": True,
            "sections": sections,
        })

    def sec(pid, title_part, page=None):
        for p in products:
            if p["id"] == pid:
                for s in p["sections"]:
                    if title_part in s["title_as_printed"] and (page is None or s["pdf_pages"][0] == page):
                        return s
        raise KeyError((pid, title_part))

    # --- corrections made after looking at the page pictures -------------------------------------------
    s = sec("naval-battles", "TOKENS")
    new_items = []
    for it in s["items"]:
        if it["kind"] == "item" and it["name"].startswith("REVERSE Stack"):
            new_items.append({"kind": "reverse_side", "caption": "REVERSE Stack (×9)", "pdf_page": it["pdf_page"],
                              "note": "common back of the 9 Stack tokens (crossed axes)"})
        else:
            if it["kind"] == "item" and it["name"] != "Empowered":
                it["back_group"] = "Stack"
            new_items.append(it)
    s["items"] = new_items
    s["sum_of_listed_counts"] = sum(i["count"] for i in new_items if i["kind"] == "item")
    s["totals_agree"] = s["sum_of_listed_counts"] == s["printed_total"]
    s["distinct_items"] = sum(1 for i in new_items if i["kind"] == "item")
    corrections.append({"product": "naval-battles", "section": "TOKENS", "pdf_page": 9,
                        "what": "'REVERSE Stack (×9)' is the shared back of the HP/Initiative/Attack/Defense tokens "
                                "(2+3+2+2 = 9), not a tenth token type; total 10 Empowered + 9 Stack = 19 as printed",
                        "evidence": "page picture p9 (viewed) + arithmetic"})

    s = sec("rampart", "UNIT CARD")
    for it in s["items"]:
        if it["kind"] == "caption_without_count" and "Centaurs" in it["caption"]:
            it.update({"kind": "item", "name": "Rampart - Centaurs", "count": None,
                       "note": "count not printed in the caption"})
            it.pop("caption", None)
    s["distinct_items"] = sum(1 for i in s["items"] if i["kind"] == "item")
    issues.append({"id": "CG-RAMPART-P7", "product": "rampart", "pdf_page": 7, "severity": "low",
                   "printed": "'Rampart - Centaurs' has no count; 'Rampart - Elves (×2)'; header IN TOTAL: 7",
                   "assessment": "Seven different unit cards are pictured; the header 7 is reached only because Centaurs has "
                                 "no count and Elves is printed as ×2. Most likely one copy of each (7 cards).",
                   "evidence": "text layer p7; page picture"})

    # --- caption errors in the official guides (checked against the pictures) -----------------------
    issues += [
        {"id": "CG-INFERNO-P20", "product": "inferno", "pdf_page": 20, "severity": "low",
         "printed": "MINIATURES header 'IN TOTAL: 9'",
         "assessment": "Ten miniatures are pictured and captioned ×1 each (2 heroes, 7 units, 1 town). The Big Box 1 "
                       "content list needs 8 town models, which only works when the Inferno town model is counted. "
                       "Header should read 10.",
         "evidence": "page picture p20 (viewed); Trays Guide code I10"},
        {"id": "CG-INFERNO-P17", "product": "inferno", "pdf_page": 17, "severity": "medium",
         "printed": "captions 'Inferno Far Tile (F13)', '(F14)', '(F15)'",
         "assessment": "The tile faces in the same pictures are marked F16, F17 and F18. F13-F15 are the Fortress Far tiles. "
                       "Use the ID printed on the tile.",
         "evidence": "thumbnails inferno p17 (viewed, IDs legible on the tile art); Fortress guide p17"},
        {"id": "CG-CONFLUX-P20", "product": "conflux", "pdf_page": 20, "severity": "medium",
         "printed": "caption 'Conflux Starting Tile (S5)'",
         "assessment": "The pictured tile is marked S8. S5 is the Fortress starting tile.",
         "evidence": "thumbnail conflux p20 (viewed)"},
        {"id": "CG-CONFLUX-P19", "product": "conflux", "pdf_page": 19, "severity": "low",
         "printed": "captions 'Inferno Town Board (×1)' and 'Inferno Town Board Tiles'",
         "assessment": "Copy-paste slip: the page shows the Conflux town board and tiles.",
         "evidence": "page picture p19 (viewed)"},
        {"id": "CG-COVE-P19", "product": "cove", "pdf_page": 19, "severity": "low",
         "printed": "caption 'Elemental Near Fire (N22)'",
         "assessment": "The pictured tile N22 is an ordinary green Near tile (back IV-V); the 'Elemental Near Fire' wording "
                       "comes from the Conflux guide.",
         "evidence": "thumbnail cove p19 (viewed)"},
        {"id": "CG-SGREG-P24", "product": "sg-regular", "pdf_page": 24, "severity": "low",
         "printed": "captions 'Stretch Goals Near Tile (#F11)', '(#F12)', '(#F13)'",
         "assessment": "These three tiles have the II-III back and F-numbers, i.e. they are Far tiles; 'Near' is a caption slip.",
         "evidence": "thumbnails sg-regular p24 (viewed: back 'II-III', face '#F11')"},
        {"id": "CG-SGREG-P27", "product": "sg-regular", "pdf_page": 27, "severity": "low",
         "printed": "BOOK section shows and names the 'Stronghold Mission Book'",
         "assessment": "The Regular Stretch Goals set belongs to the 'Additional Content' Mission Book; picture and caption "
                       "were reused from the Stronghold guide.",
         "evidence": "thumbnail sg-regular p27 (viewed: cover reads STRONGHOLD MISSION BOOK)"},
        {"id": "CG-SGREG-P31", "product": "sg-regular", "pdf_page": 31, "severity": "low",
         "printed": "MINIATURES header 'IN TOTAL: 67'",
         "assessment": "The captions add up to 69 (1+4+5+4+3+3+6+4+4+3+6+4+8+14). The itemised numbers agree with the Big Box 2 "
                       "content list (31 map elements, 32 plastic tokens), so the header is the doubtful figure.",
         "evidence": "page picture p31 (viewed); Box 2 printed contents"},
    ]
    for pid, title_part, page, key in [("inferno", "MINIATURES", 20, "CG-INFERNO-P20"),
                                       ("sg-regular", "MINIATURES", 31, "CG-SGREG-P31")]:
        sec(pid, title_part, page)["issue_ref"] = key
    fix_ids = {("inferno", "F13"): "F16", ("inferno", "F14"): "F17", ("inferno", "F15"): "F18", ("conflux", "S5"): "S8"}
    for p in products:
        for s in p["sections"]:
            if s["category"] != "map_tile":
                continue
            for it in s["items"]:
                if it["kind"] != "item":
                    continue
                k = (p["id"], it.get("tile_id_as_printed"))
                it["tile_id"] = fix_ids.get(k, it.get("tile_id_as_printed"))
                if k in fix_ids:
                    it["tile_id_source"] = "ID read from the tile picture; caption differs (see publisher_caption_issues)"

    out = {
        "_about": {
            "what": "Component catalogue of Heroes of Might & Magic III: The Board Game, per product, from the official "
                    "Archon Studio Content Guides (EN, v1.0).",
            "extraction": "DIRECTLY EXTRACTED: names, counts, sizes and page numbers come from the PDF text layer "
                          "(captions under the pictures). Categories, ids, 'back_group' and 'tile_id' are our own "
                          "normalisation. Page pictures were viewed to resolve every arithmetic mismatch and several captions.",
            "page_numbers": "Content Guides print the same page number as the PDF page index.",
            "not_included": "No artwork, no card text. Card statistics are in units.json / heroes.json / town-buildings.json.",
            "generated_by": "analysis/tools/parse_content_guides.py + analysis/tools/build_components.py",
            "products_without_content_guide": ["Tournament Book (listed as a book in the Core guide p33)",
                                               "Introduction Scenario / Rulebook Supplement booklet"],
        },
        "products": products,
        "corrections": corrections,
        "publisher_caption_issues": issues,
    }
    json.dump(out, open(dst, "w"), ensure_ascii=False, indent=1)
    n_sec = sum(len(p["sections"]) for p in products)
    n_items = sum(1 for p in products for s in p["sections"] for i in s["items"] if i["kind"] == "item")
    print(f"products={len(products)} sections={n_sec} items={n_items} corrections={len(corrections)} issues={len(issues)}")
    for p in products:
        bad = [s for s in p["sections"] if not s["totals_agree"]]
        if bad:
            print("  totals differ:", p["id"], [(s["title_as_printed"], s["printed_total"], s["sum_of_listed_counts"]) for s in bad])


if __name__ == "__main__":
    main()
