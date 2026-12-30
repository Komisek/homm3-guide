#!/usr/bin/env python3
"""Build analysis/data/box-mapping.json - Pavel's two storage boxes mapped to components.

Everything here is taken from three places and labelled accordingly:
  * the skill's storage references (storage-map.md, inventory-audit-2026-08-29.md,
    owned-content.md, setup-manifests.md)            -> source "skill:<file>"
  * the inventory document (Heroes_III_inventar_a_mapa_krabic.pdf/.docx) -> "inventory-doc"
  * the official Trays Guides / Content Guides        -> "trays-b1", "trays-b2", "cg-*"

Confidence vocabulary (as requested in the task):
  photo      = confirmed by photo (the skill records a photograph, or the photo is embedded in the inventory PDF)
  inventory  = stated in the inventory document / dated audit, without a recorded photograph of the exact place
  inferred   = our deduction from official guides or from the two sources above
  unknown    = no source tells where the item is

usage: python3 build_box_mapping.py <out.json>
"""
import json
import sys

S_MAP = "skill:storage-map.md"
S_AUD = "skill:inventory-audit-2026-08-29.md"
S_OWN = "skill:owned-content.md"
S_MAN = "skill:setup-manifests.md"
INV = "inventory-doc"

boxes = [
    {
        "id": "B1",
        "name": "Box 1 - first campaign all-in storage box",
        "printed_tagline": "All of Erathia in one place!",
        "barcode": "5901414674892",
        "products": ["core", "tower-sg", "rampart", "fortress", "inferno", "battlefield"],
        "also_contains": ["Tournament Book (listed as a Core-box book in the Core content guide p33)",
                          "Astrologers Answer booklet (Core content guide p33 'Designer's Commentary')",
                          "Box 1 Trays Guide (2 pages)"],
        "orientation_rule": {"text": "All Box 1 directions assume the box edge nearest the white plastic cap is the bottom edge of the view ('reference edge').",
                             "source": S_MAP, "confidence": "photo"},
        "status": {"text": "Declared complete by the owner after the photo audit of 2026-08-29; item-by-item counts are partial.",
                   "source": S_AUD},
        "printed_contents": [
            {"item": "Rulebook", "count": 1}, {"item": "Battlefield Rulebook", "count": 1},
            {"item": "Mission Books", "count": 5, "detail": "Core, Stretch Goals, Rampart, Fortress, Inferno"},
            {"item": "Tournament Book", "count": 1},
            {"item": "Player's Aid sheets", "count": 7}, {"item": "Battlefield Player's Aids", "count": 2},
            {"item": "Map Tiles", "count": 56, "detail": "Start I x7, Far II-III x28, Near IV-V x15, Center VI-VII x6"},
            {"item": "Town Boards", "count": 7}, {"item": "Town Models", "count": 8},
            {"item": "Hero Models", "count": 14}, {"item": "Unit Models", "count": 64},
            {"item": "Plastic Tokens", "count": 90}, {"item": "Map Elements", "count": 10},
            {"item": "Round Tracker", "count": 1}, {"item": "Battlefield Combat Board", "count": 1},
            {"item": "Double-sided Hero Cards", "count": 14}, {"item": "Various cards", "count": 661},
            {"item": "Various tokens", "count": 260}, {"item": "Acrylic cubes", "count": 220},
            {"item": "Custom dice", "count": 8},
        ],
        "printed_contents_source": S_OWN,
        "check_against_content_guides": {
            "result": "All countable lines agree with the sum of the six Box 1 content guides.",
            "matches": {"cards": 661, "cardboard_tokens": 260, "cubes": 220, "dice": 8, "map_tiles": 56,
                        "town_boards": 7, "hero_cards": 14, "plastic_tokens": 90, "map_elements": 10,
                        "players_aids": "7 + 2 Battlefield", "town_models": 8, "hero_models": 14},
            "notes": [
                "260 tokens only add up when the Battlefield Initiative token (1) and the 10 Battlefield obstacles are counted as tokens.",
                "8 town models = the 7 in the Tower + Stretch Goals guide p27 (six towns + Dragon Utopia) + the Inferno town (Inferno guide p20).",
                "64 unit models = 49 faction units + 15 neutral units by the Trays Guide. The 21 Castle/Dungeon/Necropolis unit models are pictured in NO content guide (Core guide p36 lists only the 6 hero models) - a documentation gap, not a missing component.",
                "The printed list does not mention the Standard Combat Board, the Astrologers Answer booklet or the Trays Guide, which the Core content guide (pp30, 33) and the owner's audit list.",
            ],
            "source": "our cross-check of components.json against the printed list",
        },
        "removal_sequence": {
            "note": "Photographed removal order of what was left in the box after the books and some loose tokens had been taken out. 'SEQ-x' are the skill's working names, not permanent layer numbers.",
            "source": S_MAP,
            "steps": [
                {"seq": "TOP", "what": "Books, Player's Aids, Battlefield aids, Trays Guide", "confidence": "inventory",
                 "note": "Removed before the photo sequence; the inventory document places documents on top. Exact stacking not recorded."},
                {"seq": "SEQ-A", "what": "Full-size map/player insert: map-tile piles, Town Boards, Hero cards, some loose bags", "confidence": "photo", "evidence": "photo 15810"},
                {"seq": "SEQ-B", "what": "Miniature tray TM1 (small units, heroes)", "confidence": "photo", "evidence": "photo 15811"},
                {"seq": "SEQ-C", "what": "Standard Combat Board (reference-left) + deep black card tray B1-CT (reference-right)", "confidence": "photo", "evidence": "photo 15812"},
                {"seq": "SEQ-D", "what": "Battlefield Combat Board under the Standard Combat Board; card tray continues on the right", "confidence": "photo", "evidence": "photo 15813"},
                {"seq": "SEQ-E", "what": "Battlefield obstacle tray BF-OT under the Battlefield board; card tray continues on the right", "confidence": "photo", "evidence": "photo 15814"},
                {"seq": "SEQ-F", "what": "Miniature tray TM3 (reference-left) + a large-model tray section (reference-right)", "confidence": "photo", "evidence": "photo 15816",
                 "note": "The skill marks the physical split of the large-model tray assembly as partial."},
                {"seq": "SEQ-G", "what": "Miniature tray TM2 (large models) under TM3", "confidence": "photo", "evidence": "photos 15817, 15818"},
                {"seq": "SEQ-H", "what": "Illustrated flat bottom panel or board", "confidence": "unknown", "evidence": "photo 15818", "note": "Identity unresolved."},
            ],
        },
        "simple_layers_bottom_to_top": {
            "source": INV,
            "note": "The inventory document's four-layer packing scheme. It is simpler than the photographed sequence above: in the photos tray TM1 lies directly under the map/player insert, above the combat boards.",
            "layers": [
                {"n": 1, "cs": "Miniatury", "en": "Miniatures", "contents": "original moulded trays by the Trays Guide, large models"},
                {"n": 2, "cs": "Karty, kostky, žetony", "en": "Cards, cubes, tokens", "contents": "faction and neutral card sets, 7 colour sets of cubes, token bags, dice"},
                {"n": 3, "cs": "Desky a mapové díly", "en": "Boards and map tiles", "contents": "7 Town Boards, 14 double-sided Hero cards, 56 map tiles, Combat Boards"},
                {"n": 4, "cs": "Dokumenty", "en": "Documents", "contents": "Rulebook, mission books, Player's Aids, Battlefield Steps, Trays Guide"},
            ],
        },
        "storage_units": [
            {"id": "B1/SEQ-A", "name": "Map/player insert", "kind": "insert",
             "contents": ["56 map tiles in shaped wells, sorted by back (I, II-III, IV-V, VI-VII)",
                          "7 Town Boards and the Hero cards in the rectangular wells",
                          "some bags of cubes, dice and markers in the remaining wells"],
             "confidence": "photo", "detail_level": "category - which well holds which pile is not recorded", "source": [S_OWN, S_MAP]},
            {"id": "B1/TM1", "name": "Miniature tray 1 (official Trays Guide p1)", "kind": "moulded tray", "trays_json": "B1-TM1",
             "position": "SEQ-B, directly under the map/player insert",
             "contents": ["small faction units of Castle, Dungeon, Necropolis, Tower, Rampart, Fortress (codes x1-x5/x6)", "12 hero models of those six factions (x8, x9)",
                          "neutral Rogues, Sharpshooters, Enchanters", "small red, yellow and black plastic pieces in unlabelled cavities - by colour these are the plastic resource tokens of the Tower + Stretch Goals guide pp28-29 (Valuables red, Gold and Morale yellow, Building Materials black); inferred"],
             "confidence": "photo", "detail_level": "cavity - every named cavity matches the official guide", "source": [S_MAP, "trays-b1 p1"]},
            {"id": "B1/TM2", "name": "Miniature tray 2 (official Trays Guide p2, upper picture)", "kind": "moulded tray", "trays_json": "B1-TM2",
             "position": "SEQ-G, under TM3",
             "contents": ["16 large models: Griffins, Champions, Manticores, Black Dragon, Basilisks, Gorgons, Wyverns, Hydras, Dread Knights, Ghost Dragons, Unicorns, Gold Dragons, Titans, Crystal Dragons, Azure Dragon, Rust Dragons"],
             "confidence": "photo", "detail_level": "cavity", "source": [S_MAP, "trays-b1 p2"]},
            {"id": "B1/TM3", "name": "Miniature tray 3 (official Trays Guide p2, lower picture)", "kind": "moulded tray", "trays_json": "B1-TM3",
             "position": "SEQ-F, reference-left",
             "contents": ["Inferno units and heroes (I1-I9)", "7 town models + Dragon Utopia along the lower edge (C10, U16, F10, D10, T10, R10, N10) and the Inferno town (I10)",
                          "Archangels, Pegasi", "neutral Peasants, Halflings, Boars, Nomads, Mummies, Trolls, Gold Golems, Diamond Golems, Faerie Dragons", "unlabelled cavities with small yellow pieces - most likely the 10 plastic 'map replacements' of the Tower + Stretch Goals guide p28 (Grail, 4 Treasure Chests, 4 Campfires, Hourglass); inferred"],
             "confidence": "photo", "detail_level": "cavity",
             "note": "The skill records that the Tower and Necropolis town models had been swapped (T10/N10) and were put right on refill.",
             "source": [S_MAP, "trays-b1 p2"]},
            {"id": "B1/CT", "name": "Deep black card tray", "kind": "card tray", "position": "SEQ-C to SEQ-E, reference-right; stays in place while the boards and BF-OT are lifted out on the left",
             "compartments": [
                 {"id": "B1-CT-C01", "position": "full-width upper row", "shape": "longest deep ribbed well, several card stacks", "contents": None, "confidence": "unknown"},
                 {"id": "B1-CT-C02", "position": "lower-left", "shape": "medium card-sized deep well", "contents": None, "confidence": "unknown"},
                 {"id": "B1-CT-C03", "position": "lower-centre", "shape": "small square accessory well with raised floor", "contents": None, "confidence": "unknown"},
                 {"id": "B1-CT-C04", "position": "lower-right", "shape": "medium card-sized deep well", "contents": None, "confidence": "unknown"},
             ],
             "contents": ["all Box 1 card families (see component_locations) - which family sits in which compartment is NOT recorded"],
             "confidence": "photo", "detail_level": "tray position and empty geometry confirmed; contents per compartment unknown", "source": [S_MAP]},
            {"id": "B1/SCB", "name": "Standard Combat Board", "kind": "board", "position": "SEQ-C, reference-left, on top of the Battlefield board",
             "confidence": "photo", "detail_level": "exact place in the working sequence", "source": [S_MAP]},
            {"id": "B1/BFB", "name": "Battlefield Combat Board (large green hex board)", "kind": "board", "position": "SEQ-D, under the Standard Combat Board",
             "confidence": "photo", "detail_level": "exact place in the working sequence", "source": [S_MAP]},
            {"id": "B1/BF-OT", "name": "Battlefield obstacle tray (transparent)", "kind": "moulded tray", "position": "SEQ-E, reference-left, under the Battlefield board",
             "orientation": "white plastic cap below the tray; the three overlapping round wells on the reference-left",
             "compartments": [
                 {"id": "BF-OT-C01", "position": "upper-left irregular well", "contents": "3-hex obstacle", "cue": "long white skeleton / ribcage", "confidence": "photo"},
                 {"id": "BF-OT-C02", "position": "upper-right irregular well", "contents": "3-hex obstacle", "cue": "large skull and scattered bones/rocks", "confidence": "photo"},
                 {"id": "BF-OT-C03", "position": "middle-left irregular well", "contents": "2-hex obstacle", "cue": "horizontal cut log", "confidence": "photo"},
                 {"id": "BF-OT-C04", "position": "central-left single-hex well", "contents": "1-hex obstacle", "cue": "small pile of pale rocks/bones", "confidence": "photo"},
                 {"id": "BF-OT-C05", "position": "central-right single-hex well", "contents": "1-hex obstacle", "cue": "animal skull / jaw", "confidence": "photo"},
                 {"id": "BF-OT-C06", "position": "middle-right irregular well", "contents": "2-hex obstacle", "cue": "horizontal cut log", "confidence": "photo"},
                 {"id": "BF-OT-C07", "position": "lower-left irregular well", "contents": "4-hex obstacle", "cue": "stump, boulders, branch and small skeleton", "confidence": "photo"},
                 {"id": "BF-OT-C08", "position": "lower-right irregular well", "contents": "5-hex obstacle", "cue": "blue pond", "confidence": "photo"},
                 {"id": "BF-OT-C09", "position": "upper large round well (left stack)", "contents": "Fire Wall obstacle", "cue": "round fiery wall", "confidence": "photo"},
                 {"id": "BF-OT-C10", "position": "middle large round well (left stack)", "contents": "Fire Wall obstacle", "cue": "round fiery wall", "confidence": "photo"},
                 {"id": "BF-OT-C11", "position": "lower, smaller round well (left stack)", "contents": "Initiative token", "cue": "brown running figure", "confidence": "photo"},
             ],
             "confidence": "photo", "detail_level": "compartment - the only Box 1 unit mapped down to each well",
             "check": "Matches the Battlefield content guide: 10 obstacles (one 5-hex, one 4-hex, two 3-hex, two 2-hex, two 1-hex, two Fire Wall) + 1 Initiative token.",
             "source": [S_MAP, "cg-battlefield"]},
            {"id": "B1/BAGS", "name": "Loose bags (tokens, resources, cubes, dice)", "kind": "bags",
             "contents": ["cardboard Gold (1/3/10), Building Materials (1/3), Valuables (1/3)", "Damage, Movement, Morale tokens, Build/Population/Spell Book tokens",
                          "7 colour sets of acrylic cubes with black cubes", "one bag with all 8 dice", "plastic resource pieces"],
             "confidence": "photo", "detail_level": "category - no bag has an identifier or a fixed place yet", "source": [S_OWN, S_MAP]},
            {"id": "B1/DOCS", "name": "Books and aids", "kind": "flat stack",
             "contents": ["Rulebook", "Battlefield Rulebook", "Core, Stretch Goals, Rampart, Fortress, Inferno Mission Books", "Tournament Book",
                          "Astrologers Answer booklet", "Trays Guide", "7 Player's Aids", "2 Battlefield Player's Aids"],
             "confidence": "inventory", "detail_level": "category - 'on top'; exact stacking not recorded", "source": [S_AUD, INV]},
            {"id": "B1/SEQ-H", "name": "Illustrated flat bottom panel", "kind": "unknown", "contents": [], "confidence": "unknown", "source": [S_MAP]},
        ],
    },
    {
        "id": "B2",
        "name": "Box 2 - second campaign expansion storage box",
        "printed_tagline": "Even more of Erathia in the second box!",
        "barcode": "5901414677961",
        "requires": "Core Game (stated on the box)",
        "products": ["stronghold", "conflux", "cove", "sg-regular", "sg-crystal"],
        "also_contains": ["Introduction Scenario booklet", "Box 2 Trays Guide (2 pages)", "thank-you sheet and 'The Card Game' material (owner's audit)"],
        "orientation_rule": {"text": "No fixed viewing orientation has been recorded for Box 2.", "confidence": "unknown"},
        "status": {"text": "Declared complete by the owner after the photo audit of 2026-08-29. Five card packs are still sealed and four token sheets are unpunched.",
                   "source": S_AUD},
        "printed_contents": [
            {"item": "Mission Books", "count": 4, "detail": "Stronghold, Conflux, Cove, Additional Content"},
            {"item": "Player's Aid sheets", "count": 5}, {"item": "Introduction Scenario", "count": 1},
            {"item": "Location leaflet", "count": 1}, {"item": "Unit leaflets", "count": 10}, {"item": "HotA leaflet", "count": 1},
            {"item": "Map Tiles", "count": 51}, {"item": "Town Boards", "count": 3}, {"item": "Town Models", "count": 5},
            {"item": "Hero Models", "count": 7}, {"item": "Unit & Machine Models", "count": 53},
            {"item": "Plastic Tokens", "count": 32}, {"item": "Plastic Markers", "count": 20}, {"item": "Map Elements", "count": 31},
            {"item": "Combat Board", "count": 1}, {"item": "Double-sided Hero Cards", "count": 18},
            {"item": "Various cards", "count": 405}, {"item": "Various tokens", "count": 322}, {"item": "Acrylic cubes", "count": 90},
        ],
        "printed_contents_source": S_OWN,
        "check_against_content_guides": {
            "result": "Most lines agree with the five Box 2 content guides; five lines cannot be reconciled.",
            "matches": {"cards": 405, "map_tiles": 51, "cubes": 90, "hero_cards": 18, "town_boards": 3,
                        "town_models": "5 = Stronghold, Conflux, Cove towns + Random Town + Temple of the Sea",
                        "hero_models": "7 = 2 Stronghold + 2 Conflux + 2 Cove + Tarnum",
                        "unit_and_machine_models": "53 = 21 faction units + 8 elementals + 4 neutrals (Satyr, Leprechaun, Fangarm, Steel Golem) + 10 war machines + 10 ships",
                        "plastic_tokens": "32 = 10 wound (6 with 1/2, 4 with 3/5) + 8 Paralyze/Defense + 14 Retaliation",
                        "map_elements": "31 = 4 Subterranean + 4 Windmill + 12 Monolith + 4 Obelisk + 4 Learning Stone + 3 Witch Hut",
                        "combat_board": 1},
            "unexplained": [
                {"line": "Various tokens 322", "guides_sum": 304, "difference": 18, "note": "Stronghold 101 + Conflux 86 + Cove 86 + SG Regular 31. The skill also records that no category breakdown of the 322 exists."},
                {"line": "Unit leaflets 10", "guides_sum": 7, "note": "SG Regular guide pp29-30 lists seven (Castle, Necropolis, Dungeon, Rampart, Fortress, Inferno, Tower). The owner's audit says 10 are physically present."},
                {"line": "Player's Aid sheets 5", "guides_sum": 4, "note": "One each in the Stronghold, Conflux, Cove and SG Regular guides."},
                {"line": "HotA leaflet 1", "guides_sum": 2, "note": "The same leaflet is listed in both the Cove guide (p21) and the SG Regular guide (p28)."},
                {"line": "Plastic Markers 20", "guides_sum": None, "note": "Only the 5 Negative Morale models are left unassigned after the other lines are matched; what the 20 markers are is not stated in any guide."},
                {"line": "Introduction Scenario 1", "guides_sum": 0, "note": "The booklet appears in no content guide."},
            ],
            "source": "our cross-check of components.json against the printed list",
        },
        "simple_layers_bottom_to_top": {
            "source": INV,
            "note": "The only recorded packing order for Box 2. No photographed removal sequence exists.",
            "layers": [
                {"n": 1, "cs": "Miniatury", "en": "Miniatures", "contents": "tray 2 at the very bottom, tray 1 on top of it; the empty Crag Hack cavity is intentional"},
                {"n": 2, "cs": "Kostky, žetony, výlisky", "en": "Cubes, tokens, punchboards", "contents": "3 colour sets of cubes, plastic tokens and markers, 4 unpunched punchboards, 5 sealed card packs"},
                {"n": 3, "cs": "Desky, karty a mapy", "en": "Boards, cards and maps", "contents": "3 Town Boards, 18 Hero cards, 30 unit cards, 51 map tiles in separate piles"},
                {"n": 4, "cs": "Dokumenty", "en": "Documents", "contents": "expansion books, Introduction Scenario, leaflets, Player's Aids, Trays Guide"},
            ],
        },
        "storage_units": [
            {"id": "B2/T1", "name": "Miniature tray 1 (official Box 2 Trays Guide p1)", "kind": "moulded tray", "trays_json": "B2-T1",
             "position": "layer 1, on top of tray 2",
             "contents": ["small Stronghold, Conflux and Cove units and five of their six hero models", "First Aid Tents, Ammo Carts", "Air/Fire/Earth/Water Elementals",
                          "Leprechaun, Steel Golems, Satyrs", "10 ships, windmills, monoliths, obelisks, learning stones, witch huts, Negative Morale markers"],
             "confidence": "photo", "detail_level": "cavity for coded models (official guide); the unlabelled map-element cavities are identified by shape only",
             "source": [S_AUD, INV, "trays-b2 p1"]},
            {"id": "B2/T2", "name": "Miniature tray 2 (official Box 2 Trays Guide p2)", "kind": "moulded tray", "trays_json": "B2-T2",
             "position": "layer 1, at the very bottom",
             "contents": ["Wolf Raiders, Thunderbirds, Behemoths, Stronghold Hero II, Stronghold Town", "Phoenixes, Conflux Town", "Ayssids, Nix, Haspids, Cove Town",
                          "Ballistas, Catapults, Cannons", "Fangarm, Tarnum hero, Random Town, Temple of Sea", "4 hexagonal terrain pieces",
                          "one empty cavity marked '*' for the Crag Hack follower gift (correctly empty)"],
             "confidence": "photo", "detail_level": "cavity for coded models", "source": [S_AUD, INV, "trays-b2 p2"]},
            {"id": "B2/TILES", "name": "Map-tile insert with two round wells", "kind": "insert",
             "contents": ["51 tiles in seven piles: I x3; II-III x12; IV-V normal x10; IV-V underground x10; IV-V water x10; VI-VII underground x3; VI-VII water x3"],
             "confidence": "photo", "detail_level": "pile identities and counts confirmed; which well holds which pile is not recorded", "source": [S_AUD, S_OWN, INV]},
            {"id": "B2/PACKS", "name": "Five labelled, sealed card packs", "kind": "card packs",
             "contents": ["Stronghold Expansion EN - Deck 1/1", "Conflux Expansion EN - Deck 1/1", "Cove Expansion EN - Deck 1/1",
                          "Regular Stretch Goals EN - Deck 1/2", "Regular Stretch Goals EN - Deck 2/2"],
             "confidence": "photo", "detail_level": "pack labels read; cards inside not checked one by one; place in the box = layer 2 (inventory)", "source": [S_OWN, S_AUD, INV]},
            {"id": "B2/LOOSE-CARDS", "name": "30 loose unit-format cards", "kind": "cards",
             "contents": ["21 faction Unit cards (Stronghold 7, Conflux 7, Cove 7)", "8 Conflux Summoned Unit cards (Earth, Fire, Water, Air x2 each)", "1 alternate Manticores card"],
             "confidence": "photo", "detail_level": "counted 30/30; place = layer 3 (inventory)", "source": [S_AUD, INV]},
            {"id": "B2/FLATS", "name": "Town Boards, Hero cards, Combat Board", "kind": "flat stack",
             "contents": ["3 Town Boards with 21 building tiles", "18 double-sided Hero cards", "1 Standard Combat Board"],
             "confidence": "photo", "detail_level": "presence confirmed; exact place = layer 3 (inventory), Combat Board 'beside the inserts'", "source": [S_OWN, S_AUD]},
            {"id": "B2/PUNCH", "name": "Four unpunched token sheets", "kind": "punchboards",
             "contents": ["resources, damage, attack/weakness, time, movement, morale, whirlpools, force fields, gates/monoliths and other scenario markers (as seen on the sheets)"],
             "confidence": "photo", "detail_level": "sheets seen; front/back of each sheet and final bags after punching not recorded", "source": [S_OWN, S_AUD]},
            {"id": "B2/BAGS", "name": "Bags of cubes and plastic tokens", "kind": "bags",
             "contents": ["3 cube sets: yellow, turquoise, pink, each with black cubes", "8 yellow Paralyze/Defense plastic tokens",
                          "10 red Damage plastic tokens (6 showing 1/2, 4 showing 3/5)", "14 black Retaliation plastic tokens", "6 double-hex pieces"],
             "confidence": "photo", "detail_level": "counted; bag identifiers and places not recorded",
             "note": "The 6 double-hex pieces are most likely the 6 Subterranean Gate tokens of the Stronghold guide p17 (75.6 x 43.6 mm = two map hexes) - inferred from size and count, not stated by the owner's audit.",
             "source": [S_AUD, INV]},
            {"id": "B2/DOCS", "name": "Books, leaflets and aids", "kind": "flat stack",
             "contents": ["Stronghold, Conflux, Cove and Additional Content Mission Books", "Introduction Scenario", "Map Locations double-sided sheet",
                          "HotA material", "10 Unit leaflets", "Player's Aid set", "Trays Guide", "thank-you sheet, The Card Game material", "'Content Guides' (listed in the inventory document)"],
             "confidence": "inventory", "detail_level": "category - 'on top'", "source": [S_AUD, INV]},
        ],
    },
]

# where each component family is, product by product
L = []


def loc(family, products, box, unit, locator, confidence, cue, source, note=None):
    d = {"family": family, "products": products, "box": box, "storage_unit": unit, "locator": locator,
         "confidence": confidence, "how_to_recognise": cue, "source": source}
    if note:
        d["note"] = note
    L.append(d)


B1P = ["core", "tower-sg", "rampart", "fortress", "inferno"]
loc("Rulebook, Mission Books, Tournament Book, Battlefield Rulebook, Astrologers Answer", B1P + ["battlefield"], "B1", "B1/DOCS", None, "inventory",
    "title on the cover", [S_AUD, INV])
loc("Player's Aids (7) and Battlefield Player's Aids (2)", B1P + ["battlefield"], "B1", "B1/DOCS", None, "inventory", "A5 sheets", [S_AUD, INV])
loc("Map tiles (56)", B1P, "B1", "B1/SEQ-A", None, "photo",
    "back shows I, II-III, IV-V or VI-VII; the tile ID (S/F/N/C + number, '#' for Stretch Goal tiles) is printed on the face", [S_OWN, S_MAP],
    "Piles are sorted by back; the well of each pile is not recorded.")
loc("Town Boards (7) with building tiles", B1P, "B1", "B1/SEQ-A", None, "photo", "faction artwork; faction name on the back (skill manifest)", [S_OWN, S_MAN],
    "Photographed order top to bottom: Dungeon, Tower, Necropolis, Rampart, Fortress, Castle, Inferno (skill). Exact slot unresolved.")
loc("Hero cards (14 double-sided)", B1P, "B1", "B1/SEQ-A", None, "photo", "portrait and name; frame colour of the faction", [S_OWN],
    "Stack sits in the map/player insert; exact slot unresolved.")
loc("Faction Unit cards (7 per faction)", B1P, "B1", "B1/CT", None, "photo", "faction-coloured frame; reverse has a '# PACK' banner", [S_OWN, S_MAN],
    "Card family identified; compartment of the card tray unknown.")
loc("Neutral Unit cards - four tier decks", B1P, "B1", "B1/CT", None, "photo", "same sepia back with a bronze, silver, gold or blue star", [S_OWN, "cg-core p8-10"],
    "Compartment unknown.")
loc("Ability, Artifact, Spell, Specialty, Statistics, Empowered Statistics cards (common red back)", B1P, "B1", "B1/CT", None, "photo",
    "common red back with a gold emblem; sort by face type", [S_OWN, "skill:box1-red-back-inventory.md"], "Official expected total 373; physical count and compartment open.")
loc("Astrologers Proclaim cards", ["core"], "B1", "B1/CT", None, "photo", "landscape cards with a celestial emblem", [S_OWN], "Compartment unknown.")
loc("AI cards, Event cards, War Machine cards, Town-related cards", B1P, "B1", "B1/CT", None, "photo", "see the content guide of the product", [S_OWN],
    "Families seen in the spread photographs; compartment unknown. A separator 'Tower Stretch Goals AI Deck II' is present (skill).")
loc("Fortification cards: 3 Walls, 1 Gate, 1 Arrow Tower", ["core"], "B1", "B1/CT", None, "photo", "green fortification art; Arrow Tower has tower art", [S_OWN, S_MAN], "Compartment unknown.")
loc("Battlefield cards (70)", ["battlefield"], "B1", "B1/CT", None, "unknown", "see cg-battlefield", [],
    "No source states where the Battlefield cards are kept; the card tray is the likely place (inferred).")
loc("Standard Combat Board", ["core"], "B1", "B1/SCB", "SEQ-C", "photo", "small rectangular board with rows of square fields", [S_MAP])
loc("Battlefield Combat Board", ["battlefield"], "B1", "B1/BFB", "SEQ-D", "photo", "large green board with a hex grid", [S_MAP])
loc("Battlefield obstacles (10) and Initiative token", ["battlefield"], "B1", "B1/BF-OT", "BF-OT-C01..C11", "photo", "see compartment table", [S_MAP])
loc("Round Tracker", ["core"], "B1", None, None, "unknown", "small board with fields 1-16", [S_AUD], "Presence 'category-confirmed' by the audit; storage place not recorded.")
loc("Dice (8): 2 red Attack, 3 yellow Resource, 3 grey Treasure", ["core"], "B1", "B1/BAGS", None, "photo", "identify by the face symbols", [S_OWN, S_AUD],
    "All eight in one bag; the bag's place is not recorded.")
loc("Acrylic cubes (7 faction sets + black)", B1P, "B1", "B1/BAGS", None, "photo", "colour of the faction", [S_OWN, S_AUD], "Bag places not recorded.")
loc("Cardboard resource tokens, Damage, Movement, Morale, Build/Population/Spell Book tokens", B1P, "B1", "B1/BAGS", None, "photo", "printed icon and value", [S_OWN],
    "Bag contents and places not recorded.")
loc("Plastic tokens / plastic resources", ["tower-sg"], "B1", "B1/TM1 and bags", None, "photo", "red, yellow, black pieces in unlabelled cavities of TM1; more in bags", [S_OWN, S_MAP])
loc("Unit, hero and town models", B1P, "B1", "B1/TM1, B1/TM2, B1/TM3", "official cavity code (see trays.json)", "photo", "cavity code moulded into the tray; faction colour", [S_MAP, "trays-b1"])

B2P = ["stronghold", "conflux", "cove", "sg-regular", "sg-crystal"]
loc("Mission Books (4), Introduction Scenario, leaflets, Player's Aids, Trays Guide", B2P, "B2", "B2/DOCS", None, "inventory", "title on the cover", [S_AUD, INV])
loc("Map tiles (51) in seven piles", ["stronghold", "conflux", "cove", "sg-regular"], "B2", "B2/TILES", None, "photo",
    "back I / II-III / IV-V / VI-VII plus terrain (normal, underground, water)", [S_AUD, INV], "Well per pile not recorded.")
loc("Town Boards (3) with 21 building tiles", ["stronghold", "conflux", "cove"], "B2", "B2/FLATS", None, "photo", "faction artwork", [S_AUD])
loc("Hero cards (18 double-sided)", ["stronghold", "conflux", "cove", "sg-regular"], "B2", "B2/FLATS", None, "photo", "portrait, name, frame colour", [S_AUD, S_OWN])
loc("Faction Unit cards (21), Summoned Unit cards (8), alternate Manticores (1)", ["stronghold", "conflux", "cove", "sg-regular"], "B2", "B2/LOOSE-CARDS", None, "photo",
    "faction frame; elementals; Manticores", [S_AUD, INV])
loc("All other Box 2 cards", ["stronghold", "conflux", "cove", "sg-regular"], "B2", "B2/PACKS", "pack label", "photo", "label on the sealed pack", [S_OWN, S_AUD],
    "Which card types are in 'Regular Stretch Goals Deck 1/2' versus '2/2' is not recorded.")
loc("Standard Combat Board (second copy)", ["sg-regular"], "B2", "B2/FLATS", None, "photo", "same board as in Box 1", [S_OWN, "cg-sg-regular p26"])
loc("Cardboard tokens", ["stronghold", "conflux", "cove", "sg-regular"], "B2", "B2/PUNCH", None, "photo", "still on four unpunched sheets", [S_AUD, S_OWN])
loc("Acrylic cubes: yellow, turquoise, pink sets with black cubes", ["stronghold", "conflux", "cove"], "B2", "B2/BAGS", None, "photo", "colour", [S_AUD],
    "The content guides name the cube colours: Stronghold 'light brown' (p22), Conflux 'pink' (p21), Cove 'lazur' (p21). The owner's audit calls the three sets yellow, turquoise and pink, so yellow = Stronghold, turquoise = Cove, pink = Conflux (matched by us).")
loc("Plastic tokens: 8 Paralyze/Defense, 10 Damage, 14 Retaliation", ["sg-regular"], "B2", "B2/BAGS", None, "photo", "yellow shield tokens; red drop-shaped markers; black round sword/flag tokens", [S_AUD, INV])
loc("Unit, hero, town, war-machine and ship models, map elements", B2P, "B2", "B2/T1, B2/T2", "official cavity code (see trays.json)", "photo", "cavity code; shapes", [S_AUD, INV, "trays-b2"])
loc("Naval Battles components", ["naval-battles"], None, None, None, "unknown", "neoprene Combat Boards, Creature Bank cards and tokens, Empowered Ability cards, Stack tokens, 4 extra Attack dice", [S_AUD, S_OWN],
    "Ownership of the separate Naval Battles expansion is unresolved; none of its distinctive components was found in the audit.")

# core setup steps (Core Rulebook pp8-9) -> where to take the pieces
STEPS = [
    (1, "Pick a scenario", "Mission Book of the chosen product", "B1/DOCS or B2/DOCS", "inventory"),
    (2, "Pick factions", "nothing to fetch (a Resource die if you roll for the choice)", "B1/BAGS (dice bag)", "photo"),
    (3, "Choose the Main Hero", "double-sided Hero card of the faction", "B1/SEQ-A (Box 1 factions) or B2/FLATS (Box 2 factions and extra heroes)", "photo"),
    (4, "Take the faction kit", "Town Board + 7 building tiles, 7 Unit cards, 20 faction cubes, hero model(s), Build/Population/Spell Book tokens, hero-specific Ability and Specialty cards",
     "B1/SEQ-A + B1/CT + B1/BAGS + B1/TM1-TM3; for Stronghold, Conflux, Cove: B2/FLATS + B2/LOOSE-CARDS + the faction's sealed pack + B2/BAGS + B2/T1-T2 + B2/PUNCH (tokens)", "photo"),
    (5, "Mark hero level 1", "1 faction cube", "B1/BAGS or B2/BAGS", "photo"),
    (6, "Lay out the map", "map tiles named by the scenario", "B1/SEQ-A or B2/TILES", "photo"),
    (7, "Town Board and pre-built buildings", "Town Board, building tiles", "B1/SEQ-A or B2/FLATS", "photo"),
    (8, "Income markers and town tokens", "faction cubes; Build, Population, Spell Book tokens", "B1/BAGS; Box 2 factions: tokens still on B2/PUNCH sheets", "photo"),
    (9, "Resource piles and starting resources", "Gold, Building Materials, Valuables tokens", "B1/BAGS", "photo"),
    (10, "Remaining token piles", "Damage, Movement, Morale, Paralysis/Defense tokens", "B1/BAGS (Paralysis/Defense: bag not identified)", "photo"),
    (11, "Starting deck: Statistic cards", "Attack, Defense, Power, Knowledge cards", "B1/CT (compartment unknown)", "photo"),
    (12, "Magic Arrow", "Magic Arrow spell cards", "B1/CT (with the Spell cards)", "photo"),
    (13, "Hero Ability and level-I Specialty", "the hero's Ability card and Specialty I card", "B1/CT; Box 2 heroes: sealed packs B2/PACKS", "photo"),
    (14, "Shuffle the 9-card deck", "-", "-", None),
    (15, "Shared Ability, Artifact, Spell decks", "the three shared decks", "B1/CT (compartment unknown)", "photo"),
    (16, "Difficulty and starting bonus", "Resource dice; Artifact deck", "B1/BAGS; B1/CT", "photo"),
    (17, "Neutral Unit decks", "Bronze, Silver, Gold, Azure decks", "B1/CT (compartment unknown); expansion neutrals of Box 2 are inside the sealed packs", "photo"),
    (18, "Combat Board and starting units", "Standard Combat Board; Unit cards", "B1/SCB (SEQ-C); B1/CT", "photo"),
    (19, "Round tracker", "Round Tracker + 1 black cube", "Round Tracker: place unknown; black cube: B1/BAGS", "unknown"),
    (20, "Astrologers Proclaim deck", "19 Astrologers Proclaim cards", "B1/CT (compartment unknown)", "photo"),
    (21, "Hero model on the Town field", "hero model of the faction colour", "B1/TM1 (x8/x9 cavities), B1/TM3 (I8/I9), B2/T1-T2 (S8, S9, X8, X9, V8, V9, G9)", "photo"),
    (22, "First player", "Attack die if you roll for it", "B1/BAGS (dice bag)", "photo"),
]
setup_map = [{"step": n, "title": t, "take": take, "from": frm, "confidence": conf,
              "rule_source": {"doc": "rulebook", "page": 8 if n <= 9 else 9}} for n, t, take, frm, conf in STEPS]

gaps = [
    {"box": "B1", "gap": "Contents of the four card-tray compartments B1-CT-C01..C04", "why_it_matters": "every setup step that needs a deck (11-13, 15, 17, 20) can only say 'card tray'", "smallest_fix": "one top-down photo of the filled tray in the white-cap-below orientation"},
    {"box": "B1", "gap": "Which well of the map/player insert holds which tile pile, the Town Boards and the Hero cards", "why_it_matters": "steps 3, 6, 7", "smallest_fix": "one top-down photo of the filled insert"},
    {"box": "B1", "gap": "Identifier, contents and place of every token/cube/dice bag", "why_it_matters": "steps 5, 8-10, 16, 19, 22", "smallest_fix": "label bags BG01..; photo of each bag's contents next to its label"},
    {"box": "B1", "gap": "Storage place of the Round Tracker", "why_it_matters": "step 19", "smallest_fix": "photo"},
    {"box": "B1", "gap": "Original stacking of books and aids on top; final repack photographs", "why_it_matters": "permanent layer numbers (B1-Lx) cannot be assigned", "smallest_fix": "photograph each layer during the next repack"},
    {"box": "B1", "gap": "Identity of the illustrated bottom panel (SEQ-H)", "why_it_matters": "put-away order", "smallest_fix": "photo of the panel"},
    {"box": "B1", "gap": "Physical split of the large-model tray assembly at SEQ-F", "why_it_matters": "tray order TM3 / TM2", "smallest_fix": "lid-off photo"},
    {"box": "B1", "gap": "Where the Battlefield cards (70) are kept", "why_it_matters": "Battlefield setup", "smallest_fix": "photo"},
    {"box": "B2", "gap": "No removal sequence and no fixed orientation", "why_it_matters": "only a four-layer scheme exists", "smallest_fix": "photograph each layer while unpacking once"},
    {"box": "B2", "gap": "Which well holds which of the seven tile piles", "why_it_matters": "map setup for Stronghold, Conflux, Cove, Additional Content", "smallest_fix": "one photo of the tile insert"},
    {"box": "B2", "gap": "Contents of the five sealed packs, in particular the split between Regular Stretch Goals Deck 1/2 and 2/2", "why_it_matters": "every Box 2 deck pull", "smallest_fix": "open the packs; photo of each sub-deck's top card"},
    {"box": "B2", "gap": "Four punchboards unpunched: token identities, counts and final bags", "why_it_matters": "the box list says 322 tokens, the content guides add up to 304", "smallest_fix": "photo of both sides of each sheet before punching"},
    {"box": "B2", "gap": "The '20 Plastic Markers' of the box list are not identified", "why_it_matters": "inventory completeness", "smallest_fix": "photo of the bags with plastic pieces"},
    {"box": "B2", "gap": "Unit leaflets: 10 in the box list and audit, 7 in the content guide", "why_it_matters": "which three are extra (most likely Stronghold, Conflux, Cove - not stated anywhere)", "smallest_fix": "photo of the ten leaflets"},
    {"box": "B2", "gap": "Physical front/back pairing of the 18 Hero cards", "why_it_matters": "the skill's first-photo list does not fit the pairing printed in the content guides (see REVIEW.md S-06)", "smallest_fix": "photo of both sides of the two Conflux and two Cove faction cards"},
    {"box": "-", "gap": "Naval Battles ownership", "why_it_matters": "decides whether the app's Naval Battles content is 'owned'", "smallest_fix": "look for the Naval Battles Mission Book or a neoprene Combat Board"},
]

doc = {
    "_meta": {
        "title": "Pavel's collection mapped to boxes, trays and compartments",
        "status": "summarised from the owner's skill and inventory document (not official data); cross-checks against the content guides are ours",
        "confidence_values": {
            "photo": "confirmed by photo (recorded in the skill, or embedded in the inventory PDF)",
            "inventory": "stated in the inventory document or the dated audit without a photograph of the exact place",
            "inferred": "our deduction",
            "unknown": "no source",
        },
        "important": "A 'photo' confidence on a storage unit confirms that the family is kept there, at the stated detail level. It does not mean that every piece was counted.",
        "locator_scheme_of_the_skill": "B<box>-L<layer>-T<tray>-C<compartment> (S = card slot, P = pile, BG = bag). Permanent layer numbers have not been assigned yet; the skill uses working names (SEQ-A..SEQ-H, TM1-TM3, BF-OT, B1-CT).",
    },
    "boxes": boxes,
    "component_locations": L,
    "core_setup_step_map": setup_map,
    "put_away_order": {
        "B1": ["TM2 (large models) at the bottom, on the bottom panel", "TM3 on the left + large-model section on the right", "BF-OT obstacle tray on the left; card tray on the right",
               "Battlefield Combat Board on the left", "Standard Combat Board on the left", "TM1", "map/player insert with tiles, Town Boards, Hero cards and bags", "books and aids on top"],
        "B1_source": "reverse of the photographed removal sequence (skill:storage-map.md)",
        "B2": ["tray 2", "tray 1", "punchboards, cubes, plastic tokens, sealed card packs", "Town Boards, Hero cards, loose unit cards, tile piles", "books, Introduction Scenario, leaflets, Player's Aids, Trays Guide"],
        "B2_source": "inventory document, bottom to top",
    },
    "gaps": gaps,
}
json.dump(doc, open(sys.argv[1], "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("boxes", len(boxes), "locations", len(L), "steps", len(setup_map), "gaps", len(gaps))
