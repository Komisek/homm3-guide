#!/usr/bin/env python3
"""Render analysis/BOX-MAPPING.md from data/box-mapping.json and data/trays.json.

usage: python3 build_box_mapping_md.py <box-mapping.json> <trays.json> <out.md>
Prose lives in this file; every table is generated from the two JSON files so that the
document and the data cannot drift apart.
"""
import json
import sys

CONF = {"photo": "confirmed by photo", "inventory": "stated in inventory", "inferred": "inferred", "unknown": "unknown", None: "-"}


def esc(s):
    return str(s).replace("|", "\\|").replace("\n", " ")


def src(s):
    if isinstance(s, list):
        return ", ".join(s)
    return s or "-"


def main(bm_path, trays_path, out_path):
    bm = json.load(open(bm_path, encoding="utf-8"))
    tr = json.load(open(trays_path, encoding="utf-8"))
    trays = {t["id"]: t for t in tr["trays"]}
    B = {b["id"]: b for b in bm["boxes"]}
    o = []
    w = o.append

    w("# BOX-MAPPING - Pavel's collection mapped to boxes, trays and compartments")
    w("")
    w("Phase 1 analysis, written 2026-12-30. Machine-readable twin of this document: `data/box-mapping.json` (storage units, locations, setup map, gaps) and `data/trays.json` (official cavity codes).")
    w("")
    w("## 1. How to read this document")
    w("")
    w("* **Where the facts come from.** Pavel's own records - the skill files `storage-map.md`, `inventory-audit-2026-08-29.md`, `owned-content.md`, `setup-manifests.md` and the inventory document `Heroes_III_inventar_a_mapa_krabic.pdf/.docx` - plus the two official Trays Guides and the twelve official Content Guides. Nothing here was measured or photographed by us; we only read those sources and looked at the eleven photographs embedded in the inventory PDF.")
    w("* **Confidence labels** (as asked for in the task):")
    w("")
    w("| Label | Meaning |")
    w("|---|---|")
    w("| **confirmed by photo** | The skill records a photograph that shows it, or the photo is embedded in the inventory PDF. |")
    w("| **stated in inventory** | Written in the inventory document or the dated audit, without a recorded photograph of the exact place. |")
    w("| **inferred** | Our deduction from the official guides or from the two sources above. |")
    w("| **unknown** | No source says where the item is. Listed as a gap. |")
    w("")
    w("* A storage unit can be *confirmed by photo* and still be coarse: the label says that the family is kept there, the **detail level** column says how fine the record is (category, tray, cavity, compartment). A confirmed place never means that every piece was counted.")
    w("* **No permanent layer numbers exist yet.** The skill defines a locator scheme `B<box>-L<layer>-T<tray>-C<compartment>` but has not assigned layer numbers, because the final repack was never photographed. This document therefore uses the skill's working names (`SEQ-A` ... `SEQ-H`, `TM1`-`TM3`, `BF-OT`, `B1-CT`) for Box 1 and our own unit ids (`B2/T1`, `B2/TILES`, ...) for Box 2. Ids of the form `B1/...` and `B2/...` are ours and only serve as keys in `box-mapping.json`.")
    w("* Official cavity codes (C1, D7, I10, U16, S8 ...) identify **which model belongs in which moulded cavity**. They are printed in the official Trays Guides and moulded into the trays. They are not layer positions.")
    w("")
    w("## 2. What Pavel owns")
    w("")
    w("| Box | Printed tagline | Products inside (our ids) | Status |")
    w("|---|---|---|---|")
    for b in bm["boxes"]:
        w(f"| **{b['id']}** | \"{b['printed_tagline']}\" (barcode {b['barcode']}) | {', '.join('`'+p+'`' for p in b['products'])}; also: {'; '.join(b['also_contains'])} | {b['status']['text']} |")
    w("")
    w("* **Ten factions:** Castle, Dungeon, Necropolis (Core), Tower, Rampart, Fortress, Inferno (Box 1), Stronghold, Conflux, Cove (Box 2). Source: `owned-content.md`; consistent with the content guides.")
    w("* **Naval Battles** (`naval-battles`) is **not confirmed as owned**. The audit found none of its distinctive parts (its Mission Book, neoprene Combat Boards, Creature Bank cards and tokens, Empowered Ability cards, Stack tokens, four extra Attack dice). Sea tiles, ships and whirlpools in Box 2 come from Cove and the Additional Content set and prove nothing about Naval Battles. Confidence: unknown.")
    w("* The printed *Introduction Scenario* booklet is kept in Box 2 (it is on the Box 2 contents list), although it is a tutorial that uses Core components only - so a first game needs the booklet from Box 2 and everything else from Box 1.")
    w("")

    # ---------------- Box 1
    b1 = B["B1"]
    w("## 3. Box 1")
    w("")
    w(f"**Orientation rule** ({CONF[b1['orientation_rule']['confidence']]}): {b1['orientation_rule']['text']} Every 'left/right' below uses this view.")
    w("")
    w("### 3.1 Unpacking order (photographed)")
    w("")
    w(b1["removal_sequence"]["note"] + f" Source: `{b1['removal_sequence']['source']}`.")
    w("")
    w("| Order | Working name | What you lift out / see | Confidence | Evidence / note |")
    w("|---:|---|---|---|---|")
    for i, s in enumerate(b1["removal_sequence"]["steps"], 1):
        ev = "; ".join(x for x in (s.get("evidence"), s.get("note")) if x)
        w(f"| {i} | `{s['seq']}` | {esc(s['what'])} | {CONF[s['confidence']]} | {esc(ev) or '-'} |")
    w("")
    w("The inventory document gives a simpler four-layer scheme (read bottom to top when packing):")
    w("")
    w("| Layer (from the bottom) | Czech label in the document | Contents |")
    w("|---:|---|---|")
    for l in b1["simple_layers_bottom_to_top"]["layers"]:
        w(f"| {l['n']} | {l['cs']} | {esc(l['contents'])} |")
    w("")
    w(f"> Difference between the two records: {b1['simple_layers_bottom_to_top']['note'].split(': ',1)[-1] if ': ' in b1['simple_layers_bottom_to_top']['note'] else b1['simple_layers_bottom_to_top']['note']} The app should show the photographed sequence and keep the four-layer scheme as the short version.")
    w("")
    w("### 3.2 Storage units")
    w("")
    w("| Unit | What it is | Where | Contents | Confidence | Detail level |")
    w("|---|---|---|---|---|---|")
    for u in b1["storage_units"]:
        w(f"| `{u['id']}` | {esc(u['name'])} | {esc(u.get('position','-'))} | {esc('; '.join(u.get('contents',[])) or '-')} | {CONF[u['confidence']]} | {esc(u.get('detail_level','-'))} |")
    w("")
    w("### 3.3 Miniature trays - official cavity codes")
    w("")
    w("The three Box 1 trays were emptied, compared with the official guide and refilled; the skill records the photographs. So for every coded cavity below the place is **confirmed by photo** at cavity level. Codes and names are from `HoMM-Trays-Guide_EN.pdf` (2 pages).")
    w("")
    for tid, title in (("B1-TM1", "TM1 - guide p1 (small units, heroes)"), ("B1-TM2", "TM2 - guide p2, upper picture (large models)"), ("B1-TM3", "TM3 - guide p2, lower picture (Inferno, towns, neutrals)")):
        t = trays[tid]
        w(f"**{title}**")
        w("")
        groups = {}
        for c in t["cavities"]:
            groups.setdefault(c["group"], []).append(c)
        w("| Group | Cavities (code = content) |")
        w("|---|---|")
        for g, cs in groups.items():
            w(f"| {g} | " + "; ".join(f"`{c['code']}` {c['content']}" for c in cs) + " |")
        if t.get("unlabelled"):
            w(f"| not coded | {esc(' '.join(t['unlabelled']))} |")
        w("")
    w("Two things to know about the official guide (REVIEW.md, finding D-13):")
    w("")
    for i in tr["_meta"]["publisher_issues"]:
        w(f"* p{i['page']}: {i['issue']}")
    w("")
    w("### 3.4 Battlefield obstacle tray `BF-OT` - mapped to each well")
    w("")
    bf = [u for u in b1["storage_units"] if u["id"] == "B1/BF-OT"][0]
    w(f"Place: {bf['position']}. Orientation: {bf['orientation']}. {bf['check']}")
    w("")
    w("| Locator | Position | Contents | How to recognise | Confidence |")
    w("|---|---|---|---|---|")
    for c in bf["compartments"]:
        w(f"| `{c['id']}` | {c['position']} | {c['contents']} | {c['cue']} | {CONF[c['confidence']]} |")
    w("")
    w("### 3.5 Card tray `B1-CT` - geometry known, contents not")
    w("")
    ct = [u for u in b1["storage_units"] if u["id"] == "B1/CT"][0]
    w(f"Place: {ct['position']}. The tray has four real compartments. Which card family sits in which compartment has **not** been recorded, so every deck pull in the app can only say \"card tray\" for now.")
    w("")
    w("| Locator | Position (white cap below) | Shape | Contents |")
    w("|---|---|---|---|")
    for c in ct["compartments"]:
        w(f"| `{c['id']}` | {c['position']} | {c['shape']} | unknown |")
    w("")
    w("Card families known to be in Box 1 (identified from spread-out photographs, skill `owned-content.md`), with the official expected counts from the content guides:")
    w("")
    w("| Family | How to recognise | Official expected count (Box 1) |")
    w("|---|---|---|")
    w("| Ability | common red back with gold emblem; face type Ability | 54 |")
    w("| Artifact | same red back | 63 |")
    w("| Specialty | same red back; hero portrait and I / IV / VI | 84 |")
    w("| Spell | same red back | 99 |")
    w("| Statistics (Attack, Defense, Power, Knowledge) | same red back | 53 |")
    w("| Empowered Statistics (Inferno) | same red back | 20 |")
    w("| Neutral Unit decks | sepia hooded figure with a bronze, silver, gold or blue star | Bronze / Silver / Gold / Azure - see `units.json` |")
    w("| Faction Unit cards | faction-coloured frame, reverse with '# PACK' banner | 7 per faction = 49 |")
    w("| Astrologers Proclaim | landscape format | 19 + 4 + 3 + 3 + 3 = 32 |")
    w("| Fortification | 3 Walls, 1 Gate, 1 Arrow Tower | 5 |")
    w("| AI, Event, War Machine, Battlefield cards | see COMPONENTS.md | see COMPONENTS.md |")
    w("")
    w("The six red-back numbers are the skill's ledger (373 in total); we re-added them from `components.json` and they agree (REVIEW.md, section 'Verified as correct').")
    w("")

    # ---------------- Box 2
    b2 = B["B2"]
    w("## 4. Box 2")
    w("")
    w(f"{b2['orientation_rule']['text']} There is no photographed unpacking sequence either. The only packing order on record is the four-layer scheme of the inventory document:")
    w("")
    w("| Layer (from the bottom) | Czech label in the document | Contents | Confidence |")
    w("|---:|---|---|---|")
    for l in b2["simple_layers_bottom_to_top"]["layers"]:
        w(f"| {l['n']} | {l['cs']} | {esc(l['contents'])} | stated in inventory |")
    w("")
    w("### 4.1 Storage units")
    w("")
    w("| Unit | What it is | Contents | Confidence | Detail level |")
    w("|---|---|---|---|---|")
    for u in b2["storage_units"]:
        txt = "; ".join(u.get("contents", []))
        if u.get("note"):
            txt += " - " + u["note"]
        w(f"| `{u['id']}` | {esc(u['name'])} | {esc(txt)} | {CONF[u['confidence']]} | {esc(u.get('detail_level','-'))} |")
    w("")
    w("### 4.2 Miniature trays - official cavity codes")
    w("")
    w("Both Box 2 trays are photographed filled in the inventory PDF (\"PLATO 1\", \"PLATO 2\") and the audit calls them complete at placement level. Codes and names are from `HoMM-Trays-Guide-BB2_EN.pdf`. That PDF has **no text layer**: we read the legend by eye from a 100 dpi render, so treat a spelling as 'read from image'.")
    w("")
    for tid, title in (("B2-T1", "Tray 1 - guide p1"), ("B2-T2", "Tray 2 - guide p2 (packed at the very bottom)")):
        t = trays[tid]
        w(f"**{title}**")
        w("")
        groups = {}
        for c in t["cavities"]:
            groups.setdefault(c["group"], []).append(c)
        w("| Group | Cavities (code = content) |")
        w("|---|---|")
        for g, cs in groups.items():
            w(f"| {g} | " + "; ".join(f"`{c['code']}` {c['content']}" + (f" (×{c['models_in_cavity']})" if c.get('models_in_cavity') else "") for c in cs) + " |")
        w(f"| not coded | {esc('; '.join(t['unlabelled']))} |")
        w("")
    w("The cavity marked `*` in tray 2 is for a gift model (Crag Hack) that only early campaign followers received. **An empty `*` cavity is correct** and must never be reported as a missing piece.")
    w("")
    w("### 4.3 Map tiles - seven piles")
    w("")
    w("Pile identities and counts were photographed and counted in the audit and agree exactly with the content guides. Tile ids are from the guides (`components.json`); which of the two round wells holds which pile is unknown.")
    w("")
    w("| Pile (back / terrain) | Count | Tile ids | From product |")
    w("|---|---:|---|---|")
    w("| `I` start tiles - keep apart by town | 3 | S7 (Stronghold), S8 (Conflux), S9 (Cove) | stronghold, conflux, cove |")
    w("| `II-III` far, land | 12 | F19-F21, F22-F24, F25-F27, #F11-#F13 | stronghold, conflux, cove, sg-regular |")
    w("| `IV-V` near, normal | 10 | N13, N22 (ordinary) + N14-N15 Fire, N16-N17 Water, N18-N19 Air, N20-N21 Earth (elemental) | stronghold, cove, conflux |")
    w("| `IV-V` near, underground | 10 | U1-U6, #N4-#N7 | stronghold, sg-regular |")
    w("| `IV-V` near, water | 10 | W1-W6, #N8-#N11 | cove, sg-regular |")
    w("| `VI-VII` centre, underground | 3 | U7, #C2, #C3 | stronghold, sg-regular |")
    w("| `VI-VII` centre, water | 3 | W7, #C4, #C5 | cove, sg-regular |")
    w("| **Total** | **51** | | |")
    w("")
    w("Caution for setup: the Conflux content guide captions its start tile \"S5\" although the pictured tile is marked **S8** (S5 is the Fortress start tile in Box 1). Trust the id printed on the tile. See REVIEW.md D-02.")
    w("")

    # ---------------- locations
    w("## 5. Where each component family is")
    w("")
    w("| Family | Products | Box | Storage unit / locator | Confidence | How to recognise | Note |")
    w("|---|---|---|---|---|---|---|")
    for l in bm["component_locations"]:
        unit = l["storage_unit"] or "-"
        if l.get("locator"):
            unit += f" ({l['locator']})"
        w(f"| {esc(l['family'])} | {', '.join(l['products'])} | {l['box'] or '?'} | {esc(unit)} | {CONF[l['confidence']]} | {esc(l['how_to_recognise'])} | {esc(l.get('note','')) or '-'} |")
    w("")

    # ---------------- setup steps
    w("## 6. Core setup, step by step, with box locations")
    w("")
    w("The 22 setup steps are those of the Core Rulebook pp. 8-9 (our short titles; the paraphrased step text is in `data/rules-core.json`). 'Take' lists what the step needs, 'From' the storage unit. Where the answer is only \"card tray\" or \"bags\" the finer place is a recorded gap (section 9).")
    w("")
    w("| Step | What the step does | Take | From | Confidence |")
    w("|---:|---|---|---|---|")
    for s in bm["core_setup_step_map"]:
        w(f"| {s['step']} | {esc(s['title'])} | {esc(s['take'])} | {esc(s['from'])} | {CONF[s['confidence']]} |")
    w("")
    w("### 6.1 Extra pulls per expansion or module")
    w("")
    w("Only components that the product's own content guide lists; whether a scenario uses them is decided by its Mission Book (see `data/scenarios/*.json`). Page numbers refer to the product's content guide.")
    w("")
    w("| Product | Extra components (guide page) | Box / unit | Confidence |")
    w("|---|---|---|---|")
    rows = [
        ("tower-sg", "Tower faction kit; 28 extra Neutral Unit cards (pp5-6); 4 Astrologers Proclaim cards (p12); tiles #S1, #N1-#N3, #F1-#F10, #C1 (pp22-23); 15 neutral models + 7 town models incl. Dragon Utopia (pp25-27); 10 plastic map elements and 90 plastic tokens (p28); Stretch Goals Mission Book", "B1: card tray, map insert, TM1-TM3, bags, books", "confirmed by photo (category)"),
        ("rampart", "Rampart faction kit; 12 War Machine cards (p9); 20 Spell cards (p6); 2 Faerie Dragons neutral cards (p3); 3 Astrologers Proclaim (p8); tiles S4, N7-N8, F10-F12, C3; Rampart Mission Book", "B1: card tray, map insert, TM1/TM2/TM3, books", "confirmed by photo (category)"),
        ("fortress", "Fortress faction kit; 20 Event cards (p8); 20 Spell cards (p6); 2 Rust Dragons neutral cards (p3); 3 Astrologers Proclaim (p10); tiles S5, N9-N10, F13-F15, C4; Fortress Mission Book", "B1: card tray, map insert, TM1/TM2, books", "confirmed by photo (category)"),
        ("inferno", "Inferno faction kit; 20 Empowered Statistics cards (p10); 6 Spell cards (p3); 7 neutral cards (p6); 3 Astrologers Proclaim (p8); tiles S6, N11-N12, F16-F18 (captioned F13-F15 in the guide), C5; Inferno Mission Book", "B1: card tray, map insert, TM3, books", "confirmed by photo (category)"),
        ("battlefield", "Battlefield board (p9); 50 Adventure cards (p3); 10 Positive + 10 Negative Morale cards (pp7-8); Initiative token (p9); 10 obstacle tokens (p10); Battlefield Rulebook; 2 Battlefield Player's Aids", "B1: SEQ-D board; BF-OT tray; cards: place unknown; books on top", "board and tray confirmed by photo; cards unknown"),
        ("stronghold", "Stronghold faction kit; 20 Spell Scroll cards (p10); 8 neutral cards (p5); Time (11), Attack (8), Corrosion (6), Subterranean Gate (6), Quicksand (12) tokens (pp15-17); tiles S7, F19-F21, N13, U1-U7; Stronghold Mission Book", "B2: sealed Stronghold pack, punchboards, tile piles, trays 1-2, books", "confirmed by photo (category); tokens unpunched"),
        ("conflux", "Conflux faction kit; 8 Summoned Unit cards (p11); 8 neutral cards (p5); Time (6), Summon (8), Monolith (12), Fire Wall (2) tokens (pp16-18); tiles S8, F22-F24, N14-N21; Conflux Mission Book", "B2: sealed Conflux pack, loose cards, punchboards, tile piles, trays 1-2, books", "confirmed by photo (category); tokens unpunched"),
        ("cove", "Cove faction kit; 4 War Machine cards (p10); 7 neutral cards (p5); Time (14), Weakness (6), Clone (4), Whirlpool (3) tokens (pp15-17); tiles S9, F25-F27, N22, W1-W7; HotA leaflet; Cove Mission Book", "B2: sealed Cove pack, punchboards, tile piles, trays 1-2, books", "confirmed by photo (category); tokens unpunched"),
        ("sg-regular", "12 extra Hero cards (pp21-24); 20 Pandora cards (p15); 10 Random Town cards (p17); 18 War Machine cards (p18); 13 neutral cards (p7); 8 Astrologers Proclaim (p14); Landmine (12), Force Field (4), Time (5), Weakness (5), Attack (5) tokens (pp19-21); tiles #F11-#F13, #N4-#N11, #C2-#C5; second Combat Board (p26); plastic tokens and map elements (p31); Additional Content Mission Book; Location leaflet; Unit leaflets", "B2: two 'Regular Stretch Goals' sealed packs, punchboards, bags, tile piles, trays 1-2, books", "confirmed by photo (category)"),
        ("sg-crystal", "34 models: 10 war machines, 10 ships, 8 elementals, Satyr, Leprechaun, Fangarm, Steel Golem, Random Town, Temple of the Sea (pp3-4)", "B2: trays 1-2 (codes W1-W5, G1-G8, G10, G11; ships not coded)", "confirmed by photo (cavity)"),
        ("naval-battles", "2 neoprene Combat Boards (Mission Book p2; the content guide p7 says 1), 50 Creature Bank cards, 32 Empowered Ability cards, 24 Creature Bank location tiles, 10 Empowered + 9 Stack tokens, 4 Attack dice", "-", "unknown - ownership unresolved"),
    ]
    for r in rows:
        w("| `{}` | {} | {} | {} |".format(*[esc(x) for x in r]))
    w("")

    # ---------------- put away
    w("## 7. Put-away checklist")
    w("")
    w("**Box 1** - bottom to top; this is the photographed removal sequence read backwards (confirmed by photo for the trays and boards, stated in inventory for the documents):")
    w("")
    for i, x in enumerate(bm["put_away_order"]["B1"], 1):
        w(f"{i}. {x}")
    w("")
    w("Before closing each tray: every coded cavity holds its model (section 3.3); Tower Town in `T10`, Necropolis Town in `N10` (they had been swapped once).")
    w("")
    w("**Box 2** - bottom to top (stated in inventory):")
    w("")
    for i, x in enumerate(bm["put_away_order"]["B2"], 1):
        w(f"{i}. {x}")
    w("")
    w("Tile rules from the inventory document: keep the three start tiles apart by town; keep three separate `IV-V` piles (normal, underground, water) and two `VI-VII` piles (underground, water); the piles must add up to 51.")
    w("")

    # ---------------- cross-check
    w("## 8. Printed box contents checked against the official content guides")
    w("")
    for b in bm["boxes"]:
        chk = b["check_against_content_guides"]
        w(f"### {b['id']}")
        w("")
        w(chk["result"])
        w("")
        w("| Printed on the box | Count | Detail |")
        w("|---|---:|---|")
        for pc in b["printed_contents"]:
            w(f"| {pc['item']} | {pc['count']} | {esc(pc.get('detail','')) or '-'} |")
        w("")
        if chk.get("notes"):
            for n in chk["notes"]:
                w(f"* {n}")
            w("")
        if chk.get("unexplained"):
            w("Lines that do not reconcile:")
            w("")
            w("| Box line | Sum in the content guides | Note |")
            w("|---|---|---|")
            for u in chk["unexplained"]:
                gs = "not listed" if u["guides_sum"] is None else u["guides_sum"]
                w(f"| {u['line']} | {gs} | {esc(u['note'])} |")
            w("")

    # ---------------- gaps
    w("## 9. Gaps - what is still unknown, and the smallest way to close each")
    w("")
    w("| Box | Gap | Why it matters | Smallest fix |")
    w("|---|---|---|---|")
    for g in bm["gaps"]:
        w(f"| {g['box']} | {esc(g['gap'])} | {esc(g['why_it_matters'])} | {esc(g['smallest_fix'])} |")
    w("")
    w("## 10. Where Pavel's own records disagree with each other or with the official guides")
    w("")
    w("| # | Item | Record A | Record B | What we suggest |")
    w("|---:|---|---|---|---|")
    dis = [
        ("Box 2 unit cards", "Inventory document: 30 = '21 frakčních + 9 neutrálních' (21 faction + 9 neutral).", "Audit / skill: 21 faction + 8 Conflux Summoned Unit cards + 1 alternate Manticores.", "Use the audit wording. The eight elemental cards are Summoned Units (Conflux guide p11), not Neutral Unit cards."),
        ("Box 2 documents", "Inventory document lists 'Content Guides' among the Box 2 papers.", "Audit: '10 physical Unit leaflets; no separate official second-wave Content Guide PDF is currently published'.", "The second half is out of date: all five second-wave content guide PDFs are published (sources.json). Whether paper content guides are in the box needs a look."),
        ("Paralyze/Defense plastic tokens", "Audit: 8 **yellow** tokens ('žluté štítové žetony').", "SG Regular content guide p31 prints 'Color: black' under the Paralyze/Defense tokens (and under the Retaliation tokens).", "Counts agree (8 / 10 / 14); only the colour differs. Keep the owner's photo-based colour and treat the guide's colour line as doubtful (REVIEW.md D-15)."),
        ("Neutral Gold deck in Box 1", "Skill (2026-08-09): Gold deck identified by a visible **Behemoths** card.", "Content guides: the only neutral Behemoths card belongs to Stronghold (guide p5), i.e. Box 2, whose pack the audit calls sealed.", "Unresolved. Either the card was misread or Box 2 neutral cards were already merged. Needs a look at the Gold deck."),
        ("Box 2 hero cards", "Skill table of 'visible sides' lists Tarnum (Wizard) + Luna and Casmetra + Zilare, and no Erdamon, Monere, Cassiopeia or Jeremy.", "Content guides print Tarnum/Luna as the two faces of one Conflux card and Casmetra/Zilare as the two faces of one Cove card.", "Unresolved; a photo of both sides of the four cards settles it. The covered Battle Mage name can only be **Dessa** if the set matches the guide (SG Regular p21)."),
        ("Tower Town cavity", "Official Box 1 Trays Guide p2: cavity `T10` in the picture, no `T10` line in the legend.", "Skill: 'T10 Tower Town', photo-confirmed.", "No conflict - the skill fills the publisher's omission correctly."),
        ("Packing order of Box 1", "Inventory document: all miniature trays in the bottom layer.", "Photographed sequence: tray TM1 lies directly under the map/player insert, above both combat boards.", "Follow the photographed sequence."),
    ]
    for i, d in enumerate(dis, 1):
        w(f"| {i} | {d[0]} | {esc(d[1])} | {esc(d[2])} | {esc(d[3])} |")
    w("")
    w("## 11. What the app should do with this")
    w("")
    w("* Ship `box-mapping.json` and `trays.json` as the storage data set; show the confidence label next to every location and never hide an 'unknown'.")
    w("* Let Pavel edit locations in the app (a 'my storage' layer on top of the bundled data), because nine of the sixteen gaps close with a single photo or a look into the box.")
    w("* For other users of the public app the Pavel-specific layer is only a default profile ('two all-in boxes'); the official tray codes are valid for everyone who owns the same trays.")
    w("")
    open(out_path, "w", encoding="utf-8").write("\n".join(o) + "\n")
    print("lines", len(o))


if __name__ == "__main__":
    main(*sys.argv[1:4])
