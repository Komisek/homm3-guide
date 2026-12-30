#!/usr/bin/env python3
"""Assemble analysis/COMPONENTS.md.

Hand-written text lives in tools/parts/components-*.md; every table that can be derived from
data/components.json is generated here, so the document and the data cannot drift apart.

usage: python3 analysis/tools/build_components_md.py analysis/data/components.json \
           analysis/tools/parts analysis/COMPONENTS.md
"""
import json
import os
import re
import sys
from collections import OrderedDict

TYPE = {
    "card": "card", "hero_card": "hero card", "token": "cardboard token", "board": "board",
    "town_board": "town board + building tiles", "map_tile": "map tile", "book": "book",
    "player_aid": "player's aid", "die": "die", "cube": "cube", "miniature": "plastic model",
    "plastic_piece": "plastic piece", "leaflet": "leaflet", "location_tile": "location tile",
}

# (family label, category, regex on the printed heading, what it is for, where the rules explain it)
FAMILIES = [
    ("Ability cards", "card", r"^ABILITY CARD", "Hero skills with a Basic and an Expert effect; one shared Ability deck", "Rulebook p13"),
    ("Artifact cards", "card", r"^ARTIFACT CARD", "Minor / Major / Relic artifacts in one shared deck", "Rulebook p14"),
    ("Spell cards", "card", r"^SPELLS? CARD", "Shared Spell deck; includes the Magic Arrow copies used in starting decks", "Rulebook pp9, 14-15"),
    ("Specialty cards", "card", r"^SPECIALTY CARD", "Three per hero (levels I, IV, VI)", "Rulebook pp11-12"),
    ("Statistics cards", "card", r"^STATISTICS CARD", "Attack / Defense / Power / Knowledge cards that form the starting deck", "Rulebook pp9, 12-13"),
    ("Empowered Statistics cards", "card", r"^EMPOWERED STATISTICS", "Statistic cards with a single stronger effect that does not use up an Expert use (Inferno)", "Inferno Mission Book p3"),
    ("Faction Unit cards (Few / Pack)", "card", r"^UNIT CARD", "Seven double-sided cards per faction", "Rulebook pp26-28"),
    ("Neutral Unit cards", "card", r"^NEUTRAL UNITS?$", "Four tier decks: Bronze, Silver, Gold, Azure", "Rulebook pp9, 28, 35"),
    ("Summoned Unit cards", "card", r"^SUMMONED UNITS", "Own deck of units fetched by Summon spells (Conflux)", "Conflux Mission Book p5"),
    ("Astrologers Proclaim cards", "card", r"^ASTROLOGERS PROCLAIM", "One is drawn at the start of every Astrologers' round", "Rulebook p9"),
    ("AI cards", "hero_card", r"^AI HERO CARD", "Solo / campaign enemy hero deck (Attack, Defense, Cast a spell, Use a skill; variants A and B)", "Rulebook p33; Core Mission Book p19"),
    ("Wall and Gate cards", "card", r"^GATES & WALLS", "Siege obstacles placed on the centre line of the Combat board", "Rulebook pp17, 30; Astrologers Answer p5"),
    ("Arrow Tower card", "card", r"^ARROW TOWER", "Extra ranged defender in a siege; stays off the board", "Rulebook p17; Introduction Scenario pp25-26"),
    ("Event cards", "card", r"^EVENT CARD", "One drawn in every Resource round except the first (Fortress)", "Fortress Mission Book p3"),
    ("Spell Scroll cards", "card", r"^SPELL SCROLL", "Half are mixed into the Artifact deck, the rest form a Spell Scroll deck (Stronghold)", "Stronghold Mission Book p5"),
    ("War Machine cards", "card", r"^WAR MACHINES", "Shared deck of purchasable cards: Ballista, Catapult, First Aid Tent, Ammo Cart, Cannon", "Rampart Mission Book p3; Cove Mission Book p5; Additional Content Mission Book p7"),
    ("Pandora's Box cards", "card", r"^PANDORA", "Optional alternative outcome deck for the Pandora's Box location", "Additional Content Mission Book p7"),
    ("Random Town cards", "card", r"^RANDOM TOWN", "One card per faction (the book calls them Town cards); randomise factions and the Random Town garrison", "Additional Content Mission Book pp6-7; Inferno Mission Book p3"),
    ("Battlefield Adventure cards", "card", r"^ADVENTURES CARD", "Battlefield Adventure mode deck", "Battlefield Rulebook (see rules-battlefield.json)"),
    ("Battlefield Morale cards", "card", r"^(POSITIVE|NEGATIVE) MORALE CARD", "Battlefield morale decks, 10 positive + 10 negative", "Battlefield Rulebook p3"),
    ("Creature Bank Unit cards", "card", r"^CREATURE BANK CARD", "Face-up deck of the units guarding Creature Banks (Naval Battles)", "Naval Battles Mission Book pp5-6"),
    ("Empowered Ability cards", "card", r"^EMPOWERED ABILITIES", "Stronger versions of Ability cards (Naval Battles)", "Naval Battles Mission Book p4"),
    ("Hero cards (double-sided)", "hero_card", r"^HERO CARD", "One card = two heroes of a faction; level track on the card", "Rulebook pp8, 11-12"),
    ("Town boards + building tiles", "town_board", r"^TOWN BOARD", "One board and 7 building tiles per faction; income track and three action-token spots", "Rulebook pp8, 10, 17"),
    ("Map tiles", "map_tile", r"^MAP TILE", "7-field tiles: Starting, Far, Near, Center (+ Sea, Subterranean, Elemental)", "Rulebook pp18-19"),
    ("Creature Bank location tiles", "location_tile", r"^LOCATION TILE", "Small tiles (the book calls them Creature Bank tokens) that turn a blocked field into a guarded treasure location", "Naval Battles Mission Book p5"),
    ("Combat boards", "board", r"^COMBAT BOARDS?$", "5 rows x 4 spaces for unit cards", "Rulebook p29; Introduction Scenario pp12-13"),
    ("Battlefield board", "board", r"^BATTLEFIELD BOARD", "Large hex board for the Battlefield expansion", "Battlefield Rulebook"),
    ("Round tracker", "board", r"^ROUND TRACKER", "16 spaces in two rows; black cube marks the round", "Rulebook p9; Introduction Scenario p19"),
    ("Dice", "die", r"^DICE", "Attack (red), Resource (yellow), Treasure (grey)", "Rulebook pp3, 16, 18, 30"),
    ("Acrylic cubes", "cube", r"^ACRYLIC CUBES", "Faction cubes (flags, level, income, activation) and black cubes (round, visited fields)", "Rulebook pp5, 8-9, 19"),
    ("Gold tokens", "token", r"^GOLD TOKEN", "Values 1 / 3 / 10", "Rulebook p16"),
    ("Building Materials tokens", "token", r"^BUILDING MATERIALS", "Values 1 / 3", "Rulebook p16"),
    ("Valuables tokens", "token", r"^VALUABLES", "Values 1 / 3", "Rulebook p16"),
    ("Damage tokens", "token", r"^DAMAGE TOKEN", "Double-sided 1/2 and 3/5", "Rulebook p26"),
    ("Movement tokens", "token", r"^MOVEMENT TOKEN", "Flipped to count spent Movement Points", "Rulebook p10"),
    ("Defense / Paralysis tokens", "token", r"^DEFENSE / PARALYSIS", "Double-sided: Defense on one side, Paralysis on the other", "Rulebook p30; Introduction Scenario p25"),
    ("Morale tokens", "token", r"^MORALE TOKEN", "Positive on one side, Negative on the other (one per faction in the expansions)", "Rulebook p10"),
    ("Build / Population / Spell Book tokens", "token", r"^(BUILD|POPULATION|SPELLS? BOOK) TOKEN", "Three town-action tokens per faction", "Rulebook p10"),
    ("Grail token", "token", r"^GRAIL TOKEN", "Scenario objective marker", "Rulebook p23"),
    ("Time tokens", "token", r"^TIME TOKEN", "Optional countdown markers for effects that last several rounds", "Stronghold MB p4; Conflux MB p4; Cove MB p4; Additional Content MB p6"),
    ("Attack tokens", "token", r"^ATTACK TOKEN", "Double-sided: raise a unit's Attack by 1 or 2", "Stronghold MB p5; Additional Content MB p6"),
    ("Weakness tokens", "token", r"^WEAKNESS TOKEN", "Double-sided: lower a unit's Attack by 1 or 2", "Cove MB p3; Additional Content MB p6"),
    ("Corrosion tokens", "token", r"^CORROSION TOKEN", "Lower a unit's Defense for the rest of a Combat", "Stronghold MB p5"),
    ("Quicksand tokens", "token", r"^QUICKSAND TOKEN", "Hidden traps of the Quicksand spell, half of them real", "Stronghold MB p5"),
    ("Subterranean Gate tokens", "token", r"^SUBTERRANEAN GATE", "Two-hex token laid across the border of a surface tile and a Subterranean tile: the way underground", "Stronghold MB p4; Additional Content MB p4"),
    ("Monolith tokens", "token", r"^MONOLITH TOKEN", "Mark linked map fields (One-way entrance / exit, Two-way)", "Conflux MB p4"),
    ("Summon tokens", "token", r"^SUMMON TOKEN", "Mark which units in a Combat were summoned", "Conflux MB p6"),
    ("Fire Wall tokens", "token", r"^FIRE WALL TOKEN", "Stand-ins for the hero Luna's Fire Wall cards on the Battlefield board", "Conflux MB p5"),
    ("Whirlpool tokens", "token", r"^WHIRLPOOL TOKEN", "Mark linked sea fields", "Cove MB p3"),
    ("Clone tokens", "token", r"^CLONE TOKEN", "Mark the copy created by the Clone spell", "Cove MB p4"),
    ("Landmine tokens", "token", r"^LANDMINE TOKEN", "Real and dummy mines of the Land Mine spell", "Additional Content MB p8"),
    ("Force Field tokens", "token", r"^FORCE FIELD TOKEN", "Marks the Force Field spell; acts as an obstacle", "Additional Content MB p7"),
    ("Battlefield Initiative token", "token", r"^INITIATIVE TOKEN", "Marks who acts first", "Battlefield Rulebook p3"),
    ("Battlefield Obstacle tokens", "token", r"^OBSTACLE TOKEN", "10 double-sided obstacles for the hex board", "Battlefield Rulebook p3"),
    ("Naval Battles tokens", "token", r"^TOKENS$", "10 Empowered Ability + 9 Stack tokens", "Naval Battles MB pp4-5"),
    ("Hero, unit and town models", "miniature", r"^(HERO MODEL|MINIATURES|TOWN MINIATURES)", "Plastic models; the guide's MINIATURES headings also include plastic map elements and plastic tokens", "Trays Guides; Stretch Goals MB p3"),
    ("Plastic resource tokens", "plastic_piece", r"^PLASTIC TOKENS", "Plastic replacements for Gold, Building Materials, Valuables and Morale", "Tower + SG Content Guide pp28-29"),
    ("Plastic map replacements", "plastic_piece", r"^MAP REPLACEMENTS", "Grail, Treasure Chests, Campfires, Hourglass", "Tower + SG Content Guide p28"),
    ("Books", "book", r"^(BOOKS?|DESIGNER.S COMMENTARY)", "Rulebook, Mission Books, Tournament Book, Astrologers Answer", "sources.json"),
    ("Player's Aids", "player_aid", r"^PLAYER.S AID", "A5 summary sheets", "-"),
    ("Leaflets", "leaflet", r"LEAFLET", "Unit, location and HotA leaflets of the second wave", "SG Regular Content Guide pp28-30"),
]

BOX_ORDER = ["core", "tower-sg", "rampart", "fortress", "inferno", "battlefield",
             "stronghold", "conflux", "cove", "sg-regular", "sg-crystal", "naval-battles"]


def norm_title(t):
    return t.upper().replace("\u2019", "'")


def pages(pp):
    a, b = pp
    return f"p{a}" if a == b else f"pp{a}-{b}"


def esc(s):
    return str(s).replace("|", "\\|")


def items_text(sec):
    """Items under a heading; identical consecutive names are merged."""
    merged = OrderedDict()
    for it in sec["items"]:
        if it["kind"] == "reverse_side":
            continue
        name = it.get("name") or it.get("caption") or "?"
        name = re.sub(r"\s+", " ", name).strip()
        if sec["category"] == "map_tile" and it.get("tile_id") and it.get("tile_id_as_printed") \
                and it["tile_id"] != it["tile_id_as_printed"]:
            name += f" [caption says {it['tile_id_as_printed']}; tile shows {it['tile_id']}]"
        c = it.get("count")
        key = (name, it["kind"] == "caption_without_count" or c is None)
        merged[key] = merged.get(key, 0) + (c or 0 if not key[1] else 0)
        if key[1]:
            merged[key] = None
    out = []
    for (name, nocount), c in merged.items():
        if nocount:
            out.append(f"{name} (no count printed)")
        elif c == 1:
            out.append(name)
        else:
            out.append(f"{name} ×{c}")
    return "; ".join(out)


def sec_total(s):
    t = s["printed_total"]
    return t if t is not None else (s["sum_of_listed_counts"] or 0)


def products_table(d):
    L = ["| Product (our id) | Factions | Wave | Pavel's box | Guide pages | Deck cards | Hero cards | Town boards | Map tiles | Cardboard tokens | Plastic models and pieces | Cubes | Dice |",
         "|---|---|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|"]
    prods = {p["id"]: p for p in d["products"]}
    tot = [0] * 8
    for pid in BOX_ORDER:
        p = prods[pid]
        c = {k: 0 for k in ("card", "hero", "town", "tile", "token", "plastic", "cube", "die")}
        for s in p["sections"]:
            t = norm_title(s["title_as_printed"])
            n = sec_total(s)
            cat = s["category"]
            if cat == "card" or (cat == "hero_card" and t.startswith("AI HERO")):
                c["card"] += n
            elif cat == "hero_card":
                c["hero"] += n
            elif cat == "town_board":
                c["town"] += n
            elif cat in ("map_tile",):
                c["tile"] += n
            elif cat in ("token", "location_tile"):
                c["token"] += n
            elif cat in ("miniature", "plastic_piece"):
                c["plastic"] += n
            elif cat == "cube":
                c["cube"] += n
            elif cat == "die":
                c["die"] += n
        vals = [c["card"], c["hero"], c["town"], c["tile"], c["token"], c["plastic"], c["cube"], c["die"]]
        tot = [a + b for a, b in zip(tot, vals)]
        box = p["pavel_box"] or "not confirmed as owned"
        fac = ", ".join(p["factions"]) or "-"
        L.append(f"| {p['name']} (`{pid}`) | {fac} | {p['wave']} | {box} | {p['pdf_pages']} | " +
                 " | ".join(str(v) if v else "-" for v in vals) + " |")
    L.append("| **All twelve guides** | | | | | " + " | ".join(f"**{v}**" for v in tot) + " |")
    return "\n".join(L)


def family_table(d):
    prods = {p["id"]: p for p in d["products"]}
    used = set()
    L = ["| Family | Used for | Explained in | Count per product (as printed in the guides) | Box 1 | Box 2 |",
         "|---|---|---|---|---:|---:|"]
    for label, cat, rx, purpose, where in FAMILIES:
        per = []
        b1 = b2 = 0
        for pid in BOX_ORDER:
            p = prods[pid]
            n = 0
            hit = False
            for s in p["sections"]:
                if s["category"] == cat and re.search(rx, norm_title(s["title_as_printed"])):
                    n += sec_total(s)
                    hit = True
                    used.add(s["id"])
            if hit:
                per.append(f"{pid} {n}")
                if p["pavel_box"] == "B1":
                    b1 += n
                elif p["pavel_box"] == "B2":
                    b2 += n
        L.append(f"| {label} | {purpose} | {where} | {', '.join(per)} | {b1 or '-'} | {b2 or '-'} |")
    missing = [s["id"] for p in d["products"] for s in p["sections"] if s["id"] not in used]
    if missing:
        raise SystemExit("sections not covered by a family: " + ", ".join(missing))
    return "\n".join(L)


def catalogue(d):
    L = []
    for p in d["products"]:
        box = p["pavel_box"] or "not confirmed as owned"
        L.append(f"### {p['name']}  (`{p['id']}`)")
        L.append("")
        L.append(f"Source: `{p['source_file']}` ({p['pdf_pages']} pages, v{p['version_printed']}) · "
                 f"release wave {p['wave']} · Pavel's box: **{box}**")
        L.append("")
        L.append("| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |")
        L.append("|---|---|---:|---|---|---|")
        for s in p["sections"]:
            tot = s["printed_total"]
            tot_txt = "not stated" if tot is None else str(tot)
            if tot is not None and s["sum_of_listed_counts"] is not None and not s["totals_agree"]:
                tot_txt += f" (captions add to {s['sum_of_listed_counts']})"
            L.append("| {t} | {ty} | {c} | {sz} | {it} | {pg} |".format(
                t=esc(s["title_as_printed"]), ty=TYPE.get(s["category"], s["category"]), c=tot_txt,
                sz=esc(s["size_mm"] or "-"), it=esc(items_text(s)) or "-", pg=pages(s["pdf_pages"])))
        L.append("")
    return "\n".join(L).rstrip()


TILE_KIND = [
    (r"Starting", "Starting", "I"), (r"Sea Center", "Sea Center", "sea (own back)"),
    (r"Sea Near", "Sea Near", "sea (own back)"),
    (r"Subterr\w+ Center", "Subterranean Center", "subterranean (own back)"),
    (r"Subterr\w+ Near", "Subterranean Near", "subterranean (own back)"),
    (r"Far", "Far", "II-III"), (r"Near", "Near", "IV-V"), (r"Center", "Center", "VI-VII"),
]


def tile_registry(d):
    L = ["| Product | Box | Kind (back group as captioned) | Back | Tile IDs | Count | Guide page | Note |",
         "|---|---|---|---|---|---:|---|---|"]
    total = 0
    for pid in BOX_ORDER:
        p = next(x for x in d["products"] if x["id"] == pid)
        for s in p["sections"]:
            if s["category"] != "map_tile":
                continue
            groups = OrderedDict()
            for it in s["items"]:
                if it["kind"] != "item":
                    continue
                groups.setdefault(it["back_group"], []).append(it)
            for g, its in groups.items():
                kind, back = g, "?"
                for rx, k, b in TILE_KIND:
                    if re.search(rx, g):
                        kind, back = k, b
                        break
                ids = []
                notes = []
                wrong = []
                for it in its:
                    name = re.sub(r"\s*\(.*$", "", it["name"]).strip()
                    owner = name.replace(" Tile", "")
                    if pid == "cove" and owner.startswith("Elemental Near"):
                        owner = "Cove Near"
                        notes.append("captioned 'Elemental Near Fire' in the guide; the picture shows an ordinary Near tile")
                    if owner.startswith("Subterrain"):
                        owner = owner.replace("Subterrain", "Subterranean")
                        notes.append("captioned 'Subterrain' in the guide")
                    ids.append((it["tile_id"], owner))
                    if it.get("tile_id_as_printed") and it["tile_id_as_printed"] != it["tile_id"]:
                        wrong.append((it["tile_id_as_printed"], it["tile_id"]))
                    if re.search(r"Near", it["name"]) and kind == "Far":
                        notes.append("captioned 'Near' in the guide; back and ID say Far")
                if wrong:
                    notes.append("captions print " + ", ".join(w[0] for w in wrong) +
                                 "; the tiles themselves show " + ", ".join(w[1] for w in wrong))
                # group by owner label for readability
                by_owner = OrderedDict()
                for tid, owner in ids:
                    lab = re.sub(r"\s+(Starting|Near|Far|Center)$", "", owner)
                    lab = re.sub(r"^(Sea|Subterranean|Center)$", "", lab).strip()
                    by_owner.setdefault(lab, []).append(tid)
                txt = "; ".join((f"{k}: " if k else "") + ", ".join(v) for k, v in by_owner.items())
                pgs = sorted({it["pdf_page"] for it in its})
                pg = f"p{pgs[0]}" if len(pgs) == 1 else f"pp{pgs[0]}-{pgs[-1]}"
                note = "; ".join(OrderedDict.fromkeys(notes)) or ""
                L.append(f"| `{pid}` | {p['pavel_box'] or '-'} | {kind} | {back} | {txt} | {len(its)} | {pg} | {note} |")
                total += len(its)
    L.append(f"| **Total** | | | | | **{total}** | | |")
    return "\n".join(L)


def caption_issues(d):
    L = ["| Ref | Guide, page | What is printed | Assessment | Evidence |", "|---|---|---|---|---|"]
    for i in d["publisher_caption_issues"]:
        L.append(f"| `{i['id']}` | `{i['product']}` p{i['pdf_page']} | {esc(i['printed'])} | {esc(i['assessment'])} | {esc(i['evidence'])} |")
    L.append("")
    L.append("Corrections applied to the data while parsing (all recorded in `components.json` -> `corrections`):")
    L.append("")
    for c in d["corrections"]:
        L.append(f"* `{c['product']}` p{c['pdf_page']}, {c['section']}: {c['what']} (evidence: {c['evidence']}).")
    return "\n".join(L)


def main(src, parts_dir, dst):
    d = json.load(open(src, encoding="utf-8"))
    gen = {
        "PRODUCTS_TABLE": products_table(d),
        "FAMILY_TABLE": family_table(d),
        "CATALOGUE": catalogue(d),
        "TILE_REGISTRY": tile_registry(d),
        "CAPTION_ISSUES": caption_issues(d),
    }
    out = []
    for name in sorted(os.listdir(parts_dir)):
        if not (name.startswith("components-") and name.endswith(".md")):
            continue
        txt = open(os.path.join(parts_dir, name), encoding="utf-8").read()
        for k, v in gen.items():
            txt = txt.replace("{{" + k + "}}", v)
        left = re.findall(r"\{\{[A-Z_]+\}\}", txt)
        if left:
            raise SystemExit(f"{name}: unknown placeholders {left}")
        out.append(txt.rstrip() + "\n")
    open(dst, "w", encoding="utf-8").write("\n".join(out))
    print("written", dst, sum(len(x) for x in out), "chars")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3])
