#!/usr/bin/env python3
"""Merge the card transcriptions (work/extract/*.json) into three data files:

    analysis/data/units.json           unit-like cards (faction, neutral, summoned, creature bank, war machine)
    analysis/data/heroes.json          hero faces and physical Hero cards
    analysis/data/town-buildings.json  town boards and building tiles

All values were read by eye from the small card pictures inside the official Content Guides
(one reader pass + one verification pass per card). Nothing here is copied card text:
ability summaries are our own short paraphrases.

usage: python3 analysis/tools/build_cards_data.py work/extract analysis/data
"""
import glob
import json
import os
import re
import sys
from collections import Counter, OrderedDict

DOC = {"core": "cg-core", "tower-sg": "cg-tower-sg", "rampart": "cg-rampart", "fortress": "cg-fortress",
       "inferno": "cg-inferno", "stronghold": "cg-stronghold", "conflux": "cg-conflux", "cove": "cg-cove",
       "sg-regular": "cg-sg-regular", "naval-battles": "cg-naval", "battlefield": "cg-battlefield",
       "sg-crystal": "cg-sg-crystal"}
WAVE1 = {"core", "tower-sg", "rampart", "fortress", "inferno", "battlefield"}
PRODUCT_ORDER = ["core", "tower-sg", "rampart", "fortress", "inferno", "stronghold", "conflux", "cove",
                 "sg-regular", "naval-battles"]
TIER_ORDER = {"bronze": 0, "silver": 1, "gold": 2, "azure": 3, None: 9}
BOX = {"core": "B1", "tower-sg": "B1", "rampart": "B1", "fortress": "B1", "inferno": "B1",
       "stronghold": "B2", "conflux": "B2", "cove": "B2", "sg-regular": "B2", "naval-battles": None}


def slug(s):
    s = (s or "unknown").lower().replace("'", "")
    return re.sub(r"[^a-z0-9]+", "-", s).strip("-")


def thumb(product):
    return "145x202 px picture" if product in WAVE1 else "226x316 px picture"


def load(folder, pattern):
    out = []
    for f in sorted(glob.glob(os.path.join(folder, pattern))):
        out.append((os.path.basename(f), json.load(open(f, encoding="utf-8"))))
    return out


# ----------------------------------------------------------------------------- units
def build_units(folder):
    units, backs = [], []
    seen = Counter()
    for fname, d in load(folder, "units-*.json"):
        for c in d["cards"]:
            src = {"doc": DOC[c["product"]], "page": c["pdf_page"]}
            if c["kind"] == "card_back":
                backs.append(OrderedDict(
                    product=c["product"], caption_as_printed=c["caption"], tier=c.get("tier"),
                    description=c.get("notes"), source=src))
                continue
            kind = c["kind"]
            group = c.get("faction") or {"neutral_unit": "neutral", "summoned_unit": "summoned",
                                         "creature_bank_unit": "creature-bank",
                                         "war_machine": "war-machine"}.get(kind, "other")
            base = f"{c['product']}/{slug(group)}/{slug(c['name_on_card'])}"
            seen[base] += 1
            uid = base if seen[base] == 1 else f"{base}-{seen[base]}"
            ab = c.get("ability") or {}
            rec = OrderedDict()
            rec["id"] = uid
            rec["name"] = c["name_on_card"]
            rec["kind"] = kind
            rec["faction"] = c.get("faction")
            rec["product"] = c["product"]
            rec["box"] = BOX.get(c["product"])
            rec["tier"] = c.get("tier")
            rec["unit_type"] = c.get("unit_type")
            if kind == "faction_unit":
                rec["side_shown"] = "few"
            elif kind == "summoned_unit":
                rec["side_shown"] = "few (bar under the picture reads '# FEW')"
            else:
                rec["side_shown"] = "single-sided card"
            for k in ("attack", "defense", "hp", "initiative"):
                rec[k] = c.get(k)
            rec["recruit_cost"] = c.get("recruit_cost")
            rec["reinforce_cost"] = c.get("reinforce_cost")
            rec["ability"] = OrderedDict(present=bool(ab.get("present")),
                                         summary_en=ab.get("summary"), summary_cs=None,
                                         legible=ab.get("legible"))
            if kind == "faction_unit":
                rec["pack_side"] = None
            rec["copies"] = c.get("copies")
            if c.get("other_values"):
                rec["other_values"] = c["other_values"]
            rec["caption_as_printed"] = c["caption"]
            rec["source"] = src
            rec["read_from"] = thumb(c["product"])
            rec["uncertain_fields"] = c.get("uncertain_fields") or []
            if c.get("notes"):
                rec["reader_note"] = c["notes"]
            units.append(rec)

    def key(u):
        return (PRODUCT_ORDER.index(u["product"]),
                {"faction_unit": 0, "neutral_unit": 1, "summoned_unit": 2, "war_machine": 3,
                 "creature_bank_unit": 4}.get(u["kind"], 9),
                u["faction"] or "", TIER_ORDER.get(u["tier"], 9), u["source"]["page"], u["name"])
    units.sort(key=key)
    kinds = Counter(u["kind"] for u in units)
    about = OrderedDict(
        what="Unit-like cards of Heroes of Might & Magic III: The Board Game, read from the pictures in the official Content Guides.",
        counts=OrderedDict(sorted(kinds.items())),
        extraction=OrderedDict(
            directly_extracted="name, tier (star on the card), unit type icon, Attack, Defense, HP, Initiative, costs, number of copies (caption)",
            our_paraphrase="ability.summary_en - a short description in our own words of the ability printed on the card; never the card text itself",
            our_normalisation="id, kind, faction (from caption or frame colour), box"),
        how_read="Each picture was enlarged from the embedded image and read twice by a reader pass and a checking pass; 'uncertain_fields' lists what stayed doubtful. First-wave pictures are 145x202 px, second-wave pictures 226x316 px.",
        limits=[
            "Faction Unit cards are double-sided (Few / Pack). The Content Guides show ONE side only, taken to be the Few side: 'pack_side' is null for every faction unit (gap).",
            "summary_cs is null everywhere: Czech wording has to be written in Phase 2.",
            "Ability summaries depend on tiny print (about 4 px tall on first-wave cards); treat them as a reading aid, not as rules text, until checked against the physical card.",
            "Neutral Unit cards and faction Unit cards of the same name are different cards with different values.",
            "War Machine cards have no statistics; their two prices are stored in other_values (War Machine Factory price and Trading Post price, as named by the Additional Content Mission Book p7).",
            "Creature Bank unit cards (Naval Battles) print the bank name instead of a cost and no tier star.",
        ],
        sources="Content Guides, see sources.json (doc ids cg-*). Page = PDF page = printed page.",
        generated_by="analysis/tools/build_cards_data.py from work/extract/units-*.json",
    )
    return OrderedDict(_about=about, units=units, card_backs=backs)


# ----------------------------------------------------------------------------- heroes
def build_heroes(folder):
    faces = []
    for fname, d in load(folder, "heroes-*.json"):
        faces.extend(d["faces"])
    cards = OrderedDict()
    for f in faces:
        cards.setdefault(f["physical_card_key"], []).append(f)
    out_cards, out_faces = [], []
    for key, fs in cards.items():
        fs.sort(key=lambda x: x["is_reverse"])
        product = fs[0]["product"]
        ids = []
        for f in fs:
            fid = f"{slug(f['faction_from_caption'] if f['frame_colour'] else 'x')}/{slug(f['hero_name'])}-{slug(f['hero_class'])}"
            ids.append(fid)
            rec = OrderedDict()
            rec["id"] = fid
            rec["name"] = f["hero_name"]
            rec["class"] = f["hero_class"]
            rec["affinity"] = f["affinity"]
            rec["faction"] = f["faction_from_caption"]
            rec["product"] = product
            rec["box"] = BOX.get(product)
            rec["attack"] = f["attack"]
            rec["defense"] = f["defense"]
            rec["power"] = f["power"]
            rec["knowledge"] = f["knowledge"]
            rec["starting_ability"] = f["starting_ability"]
            rec["specialty"] = f["specialty_name"]
            rec["magic_arrow_copies_in_starting_deck"] = 1 if f["affinity"] == "might" else 2
            rec["card"] = key
            rec["face"] = "reverse" if f["is_reverse"] else "front"
            rec["caption_as_printed"] = f["caption"]
            rec["source"] = {"doc": DOC[product], "page": f["pdf_page"]}
            rec["read_from"] = "203x145 px picture" if product in WAVE1 else "316x227 px picture"
            rec["uncertain_fields"] = f.get("uncertain_fields") or []
            if f.get("notes"):
                rec["reader_note"] = f["notes"]
            out_faces.append(rec)
        out_cards.append(OrderedDict(
            card=key, product=product, box=BOX.get(product), faces=ids,
            pairing_basis="front and reverse as captioned / positioned in the Content Guide",
            pairing_verified_on_physical_card=False))
    # sanity: starting deck = 9 cards (stats + ability + specialty + magic arrow)
    for r in out_faces:
        r["starting_deck_size_check"] = r["attack"] + r["defense"] + r["power"] + r["knowledge"] + 2 + \
            r["magic_arrow_copies_in_starting_deck"]
    about = OrderedDict(
        what="All 64 hero faces on the 32 double-sided Hero cards of the ten factions (Box 1: 14 cards, Box 2: 18 cards).",
        extraction=OrderedDict(
            directly_extracted="name, class, the four statistics, starting ability name, specialty name, caption, page",
            derived="affinity (Might / Magic) from the class icon and statistics line; magic_arrow_copies_in_starting_deck from the Core Rulebook p9 rule (1 for Might, 2 for Magic); starting_deck_size_check = statistics + ability + specialty + Magic Arrow copies (the Rulebook p13 says the starting deck has 9 cards)",
            our_normalisation="id, faction (from the caption; the frame colour agrees on every face), box"),
        pairing_warning="Which two faces share one physical card is taken from the Content Guides (a front picture followed by its 'REVERSE' picture). It has NOT been checked on Pavel's cards. For the Conflux card Tarnum (Wizard) / Luna and the Cove card Casmetra / Zilare the owner's first photo record lists both faces as visible at the same time, which contradicts the guide pairing - see REVIEW.md finding S-06.",
        level_track="Identical on every face: levels I-VII with six half steps; hand limit 4 / 5 / 6 / 7 printed under levels I / III / V / VII; one / two / three crowns (Expert uses) under II / IV / VI. See rules-core.json -> level_effects.",
        limits=[
            "Specialty card effects (three cards per hero: levels I, IV, VI) are not transcribed; only their names (components.json lists the 252 Specialty cards).",
            "Six different faces carry the name Tarnum and two carry the name Lord Haart; ids therefore include the class.",
        ],
        generated_by="analysis/tools/build_cards_data.py from work/extract/heroes-*.json",
    )
    return OrderedDict(_about=about, cards=out_cards, heroes=out_faces)


# ----------------------------------------------------------------------------- towns
def build_towns(folder):
    boards = []
    files = load(folder, "towns-*.json")
    for fname, d in files:
        for b in d["town_boards"]:
            tiles = []
            for i, t in enumerate(b["building_tiles"], 1):
                rec = OrderedDict()
                rec["name"] = t.get("name")
                rec["slot"] = t.get("slot") or t.get("board_slot") or i
                rec["cost"] = t.get("cost")
                rec["badge_description"] = t.get("icon_note")
                rec["legible"] = t.get("legible")
                rec["uncertain_fields"] = t.get("uncertain_fields") or []
                if t.get("notes"):
                    rec["reader_note"] = t["notes"]
                tiles.append(rec)
            tracks = b.get("resource_tracks") or {}
            printed = []
            for pb in b.get("printed_board_buildings") or []:
                printed.append(OrderedDict(
                    name=pb.get("name") or pb.get("tentative_name"),
                    note=pb.get("cost_or_effect_note"), legible=pb.get("legible"),
                    uncertain_fields=pb.get("uncertain_fields") or []))
            boards.append(OrderedDict(
                faction=b["faction"], product=b["product"], box=BOX.get(b["product"]),
                source={"doc": DOC[b["product"]], "page": b["pdf_page"]},
                caption_as_printed=b.get("caption_as_printed"),
                caption_matches_picture=b.get("caption_matches_picture", True),
                income_tracks=OrderedDict(
                    gold=tracks.get("gold"), building_materials=tracks.get("building_materials"),
                    valuables=tracks.get("valuables"),
                    note=b.get("resource_tracks_note")),
                building_tiles=tiles,
                text_printed_on_board=printed,
                board_uncertain_fields=b.get("uncertain_fields") or [],
                reader_note=b.get("notes")))
    order = ["Castle", "Necropolis", "Dungeon", "Tower", "Rampart", "Fortress", "Inferno", "Stronghold",
             "Conflux", "Cove"]
    boards.sort(key=lambda x: order.index(x["faction"]) if x["faction"] in order else 99)
    have = [b["faction"] for b in boards]
    about = OrderedDict(
        what="Town boards and Town Building tiles (7 per faction), read from the pictures in the Content Guides.",
        factions_covered=have,
        factions_missing=[f for f in order if f not in have],
        extraction=OrderedDict(
            directly_extracted="tile names and the three cost numbers (Gold / Building Materials / Valuables) printed on the back of each building tile; income-track numbers where legible",
            our_description="badge_description and notes describe what the picture shows; they are not game terms"),
        board_layout="Every board has 7 slots for building tiles in the upper half, text boxes with building effects in the lower left, three income tracks of 8 spaces (Gold, Building Materials, Valuables) in the lower right and three recesses for the Build (hammer), Population ('#' symbol) and Spell Book (book) tokens.",
        income_tracks_common="Legible on the second-wave boards: Gold 10-45 in steps of 5, Building Materials 0-14 in steps of 2, Valuables 0-7. On the first-wave boards the digits are too small to read; the track area looks the same.",
        limits=[
            "Building EFFECTS printed in the text boxes of the boards are not legible in the guides and are not recorded (gap).",
            "The role of each building (Tier 1/2/3 Dwelling, faction building) is printed as a badge on the tile; badges are described but not classified.",
            "The Mage Guild purchase price printed on the board ('cost shown on the Town board', Rulebook p15) could not be read.",
        ],
        generated_by="analysis/tools/build_cards_data.py from work/extract/towns-*.json",
    )
    return OrderedDict(_about=about, town_boards=boards)


def dump(obj, path):
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(obj, fh, ensure_ascii=False, indent=1)
        fh.write("\n")
    print("written", path, os.path.getsize(path), "bytes")


def main(src, dst):
    u = build_units(src)
    dump(u, os.path.join(dst, "units.json"))
    print("  units:", dict(Counter(x["kind"] for x in u["units"])), "backs:", len(u["card_backs"]))
    h = build_heroes(src)
    dump(h, os.path.join(dst, "heroes.json"))
    bad = [(x["id"], x["starting_deck_size_check"]) for x in h["heroes"] if x["starting_deck_size_check"] != 9]
    print("  heroes:", len(h["heroes"]), "cards:", len(h["cards"]), "deck-size check != 9:", bad)
    ids = Counter(x["id"] for x in h["heroes"])
    print("  duplicate hero ids:", [k for k, v in ids.items() if v > 1])
    t = build_towns(src)
    dump(t, os.path.join(dst, "town-buildings.json"))
    print("  towns:", t["_about"]["factions_covered"], "missing:", t["_about"]["factions_missing"])


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
