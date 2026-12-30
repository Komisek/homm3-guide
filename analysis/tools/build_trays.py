#!/usr/bin/env python3
"""Build analysis/data/trays.json - the official miniature tray maps.

Box 1 guide (HoMM-Trays-Guide_EN.pdf, 2 pages, (c) 2022) has a text layer: the
legend was taken from the text and the diagrams were viewed at 150 dpi.
Box 2 guide (HoMM-Trays-Guide-BB2_EN.pdf, 2 pages, (c) 2025) is image-only: the
legend was read by eye from a 100 dpi render (status "read_from_image").

usage: python3 build_trays.py <out.json>
"""
import json
import sys

PREFIX = {
    "C": ("Castle", "core"), "D": ("Dungeon", "core"), "N": ("Necropolis", "core"),
    "T": ("Tower", "tower-sg"), "R": ("Rampart", "rampart"), "F": ("Fortress", "fortress"),
    "I": ("Inferno", "inferno"), "U": ("Neutral / Stretch Goals (first wave)", "tower-sg"),
    "S": ("Stronghold", "stronghold"), "X": ("Conflux", "conflux"), "V": ("Cove", "cove"),
    "W": ("War Machines", "sg-crystal"), "G": ("Stretch Goals (second wave)", None),
}

# product for second-wave "G" cavities, from the content guides
G_PRODUCT = {
    "G1": "sg-crystal", "G2": "sg-crystal", "G3": "sg-crystal", "G4": "sg-crystal",
    "G5": "sg-crystal", "G6": "sg-crystal", "G7": "sg-crystal", "G8": "sg-crystal",
    "G9": "sg-regular", "G10": "sg-crystal", "G11": "sg-crystal",
}

# Town models of the three core factions and Rampart/Fortress are listed in the
# Tower + Stretch Goals content guide (p27 "TOWN MINIATURES"), not in the faction guides.
TOWN_PRODUCT_OVERRIDE = {"C10": "tower-sg", "D10": "tower-sg", "N10": "tower-sg",
                         "R10": "tower-sg", "F10": "tower-sg", "T10": "tower-sg", "U16": "tower-sg"}


def cav(code, content, kind, qty=None, note=None, legend=True):
    letter = code[0]
    faction, product = PREFIX[letter]
    product = TOWN_PRODUCT_OVERRIDE.get(code, G_PRODUCT.get(code, product))
    d = {"code": code, "content": content, "kind": kind, "group": faction, "product": product,
         "in_legend": legend}
    if qty:
        d["models_in_cavity"] = qty
    if note:
        d["note"] = note
    return d


def units(prefix, names, start=1):
    return [cav(f"{prefix}{start + i}", n, "unit") for i, n in enumerate(names)]


B1_TM1 = [
    cav("C1", "Halberdiers", "unit"), cav("C2", "Marksmen", "unit"), cav("C4", "Crusaders", "unit"),
    cav("C5", "Zealots", "unit"), cav("C8", "Castle Hero I", "hero"), cav("C9", "Castle Hero II", "hero"),
    cav("D1", "Troglodytes", "unit"), cav("D2", "Harpies", "unit"), cav("D3", "Evil Eyes", "unit"),
    cav("D4", "Medusas", "unit"), cav("D5", "Minotaurs", "unit"),
    cav("D8", "Dungeon Hero I", "hero"), cav("D9", "Dungeon Hero II", "hero"),
    cav("F1", "Gnolls", "unit", note="The code F1 is printed twice in the legend and marks two cavities in the diagram."),
    cav("F2", "Lizardmen", "unit"), cav("F3", "Dragon Flies", "unit"),
    cav("F8", "Fortress Hero I", "hero"), cav("F9", "Fortress Hero II", "hero"),
    cav("N1", "Skeletons", "unit"), cav("N2", "Zombies", "unit"), cav("N3", "Wraiths", "unit"),
    cav("N4", "Vampires", "unit"), cav("N5", "Liches", "unit"),
    cav("N8", "Necropolis Hero I", "hero"), cav("N9", "Necropolis Hero II", "hero"),
    cav("R1", "Centaurs", "unit"), cav("R2", "Dwarves", "unit"), cav("R3", "Elves", "unit"),
    cav("R5", "Dendroids", "unit"), cav("R8", "Rampart Hero I", "hero"), cav("R9", "Rampart Hero II", "hero"),
    cav("T1", "Gremlins", "unit"), cav("T2", "Gargoyles", "unit"), cav("T3", "Iron Golems", "unit"),
    cav("T4", "Magi", "unit"), cav("T5", "Genies", "unit"), cav("T6", "Nagas", "unit"),
    cav("T8", "Tower Hero I", "hero"), cav("T9", "Tower Hero II", "hero"),
    cav("U3", "Rogues", "unit"), cav("U7", "Sharpshooters", "unit"), cav("U11", "Enchanters", "unit"),
]

B1_TM2 = [
    cav("C3", "Griffins", "unit"), cav("C6", "Champions", "unit"),
    cav("D6", "Manticores", "unit"), cav("D7", "Black Dragon", "unit"),
    cav("F4", "Basilisks", "unit"), cav("F5", "Gorgons", "unit"), cav("F6", "Wyverns", "unit"), cav("F7", "Hydras", "unit"),
    cav("N6", "Dread Knights", "unit"), cav("N7", "Ghost Dragons", "unit"),
    cav("R6", "Unicorns", "unit"), cav("R7", "Gold Dragons", "unit"),
    cav("T7", "Titans", "unit"),
    cav("U12", "Crystal Dragons", "unit"), cav("U13", "Azure Dragon", "unit"), cav("U15", "Rust Dragons", "unit"),
]

B1_TM3 = [
    cav("C7", "Archangels", "unit"), cav("C10", "Castle Town", "town"),
    cav("D10", "Dungeon Town", "town"), cav("F10", "Fortress Town", "town"),
    cav("I1", "Familiars", "unit"), cav("I2", "Magogs", "unit"), cav("I3", "Cerberi", "unit"),
    cav("I4", "Demons", "unit"), cav("I5", "Pit Lords", "unit"), cav("I6", "Efreet", "unit"),
    cav("I7", "Arch Devils", "unit"), cav("I8", "Inferno Hero I", "hero"), cav("I9", "Inferno Hero II", "hero"),
    cav("I10", "Inferno Town", "town"),
    cav("N10", "Necropolis Town", "town"), cav("R4", "Pegasi", "unit"), cav("R10", "Rampart Town", "town"),
    cav("T10", "Tower Town (inferred)", "town", legend=False,
        note="The cavity T10 is marked in the diagram (white town model between D10 and R10) but the printed legend has no T10 line. 'Tower Town' is inferred from the code pattern (x10 = town) and the Tower + Stretch Goals content guide p27, which lists a Tower Town miniature."),
    cav("U1", "Peasants", "unit"), cav("U2", "Halflings", "unit"), cav("U4", "Boars", "unit"),
    cav("U5", "Nomads", "unit"), cav("U6", "Mummies", "unit"), cav("U8", "Trolls", "unit"),
    cav("U9", "Gold Golems", "unit"), cav("U10", "Diamond Golems", "unit"),
    cav("U14", "Faerie Dragons", "unit"), cav("U16", "Dragon Utopia", "location_model"),
]

B2_T1 = [
    cav("S1", "Goblins", "unit"), cav("S3", "Orcs", "unit"), cav("S4", "Ogres", "unit"), cav("S6", "Cyclopes", "unit"),
    cav("S8", "Stronghold Hero I", "hero"),
    cav("X1", "Sprites", "unit"), cav("X2", "Storm Elementals", "unit"), cav("X3", "Ice Elementals", "unit"),
    cav("X4", "Energy Elementals", "unit"), cav("X5", "Magma Elementals", "unit"), cav("X6", "Magic Elementals", "unit"),
    cav("X8", "Conflux Hero I", "hero"), cav("X9", "Conflux Hero II", "hero"),
    cav("V1", "Oceanids", "unit"), cav("V2", "Seamen", "unit"), cav("V3", "Sea Dogs", "unit"), cav("V5", "Sorceresses", "unit"),
    cav("V8", "Cove Hero I", "hero"), cav("V9", "Cove Hero II", "hero"),
    cav("W1", "First Aid Tent", "war_machine", 2), cav("W2", "Ammo Cart", "war_machine", 2),
    cav("G1", "Air Elemental", "unit", 2), cav("G2", "Fire Elemental", "unit", 2),
    cav("G3", "Earth Elemental", "unit", 2), cav("G4", "Water Elemental", "unit", 2),
    cav("G5", "Leprechaun", "unit"), cav("G6", "Steel Golems", "unit"), cav("G7", "Satyrs", "unit"),
]

B2_T2 = [
    cav("S2", "Wolf Raiders", "unit"), cav("S5", "Thunderbirds", "unit"), cav("S7", "Behemoths", "unit"),
    cav("S9", "Stronghold Hero II", "hero"), cav("S10", "Stronghold Town", "town"),
    cav("X7", "Phoenixes", "unit"), cav("X10", "Conflux Town", "town"),
    cav("V4", "Ayssids", "unit"), cav("V6", "Nix", "unit"), cav("V7", "Haspids", "unit"), cav("V10", "Cove Town", "town"),
    cav("W3", "Ballista", "war_machine", 2), cav("W4", "Catapult", "war_machine", 2), cav("W5", "Cannon", "war_machine", 2),
    cav("G8", "Fangarm", "unit"), cav("G9", "Tarnum Hero", "hero"),
    cav("G10", "Random Town", "town"), cav("G11", "Temple of Sea", "location_model"),
]

doc = {
    "_meta": {
        "title": "Official miniature tray maps (cavity code -> content)",
        "status": "directly extracted (codes and names as printed); 'product' and 'kind' assigned by us from the content guides",
        "sources": [
            {"doc_id": "trays-b1", "file": "HoMM-Trays-Guide_EN.pdf", "pages": 2, "copyright_year": 2022,
             "read_method": "text layer + 150 dpi view of the diagrams"},
            {"doc_id": "trays-b2", "file": "HoMM-Trays-Guide-BB2_EN.pdf", "pages": 2, "copyright_year": 2025,
             "read_method": "image-only PDF, legend read by eye from a 100 dpi render"},
        ],
        "code_scheme": {
            "letter": {k: v[0] for k, v in PREFIX.items()},
            "numbers": "1-7 = the seven units of a faction in level order; 8 and 9 = the two hero models; 10 = the town model. U and G codes number neutral and stretch-goal models.",
            "note": "The guides show which model sits in which cavity; they do not state how the trays are stacked in the box. The stacking order comes from the owner's own inventory (see box-mapping.json).",
        },
        "model_colours_seen_in_the_guides": {
            "note": "Colours as they appear in the tray pictures (our observation, not a printed statement).",
            "Castle": "blue", "Dungeon": "purple", "Necropolis": "grey", "Tower": "white",
            "Rampart": "light green", "Fortress": "dark green", "Inferno": "red", "Neutral": "yellow",
        },
        "publisher_issues": [
            {"id": "TRAYS-B1-P2-T10", "page": 2,
             "issue": "Diagram of the lower tray marks a cavity T10; the legend below it has no T10 entry (27 legend lines for 28 marked cavities)."},
            {"id": "TRAYS-B1-P1-F1", "page": 1,
             "issue": "Legend prints 'F1: Gnolls' twice; the diagram marks F1 once near two adjacent cavities."},
        ],
    },
    "trays": [
        {"id": "B1-TM1", "box": "B1", "guide": "trays-b1", "page": 1, "position_on_page": "whole page",
         "skill_locator": "TM1", "cavities": B1_TM1,
         "unlabelled": ["Small cavities with red, yellow and black pieces are drawn but carry no code and no legend line (content not named by the guide)."]},
        {"id": "B1-TM2", "box": "B1", "guide": "trays-b1", "page": 2, "position_on_page": "upper tray",
         "skill_locator": "TM2", "cavities": B1_TM2, "unlabelled": []},
        {"id": "B1-TM3", "box": "B1", "guide": "trays-b1", "page": 2, "position_on_page": "lower tray",
         "skill_locator": "TM3", "cavities": B1_TM3,
         "unlabelled": ["Several small cavities with yellow pieces (cone/pyramid shapes and a small chest-like piece) carry no code (content not named by the guide)."]},
        {"id": "B2-T1", "box": "B2", "guide": "trays-b2", "page": 1, "position_on_page": "whole page",
         "skill_locator": None, "read_status": "read_from_image", "cavities": B2_T1,
         "unlabelled": [
             "4 windmill models", "witch-hut-like tower models", "5 small statue-like pieces (Negative Morale markers by shape)",
             "obelisk and learning-stone models", "monolith models in yellow, red and black",
             "5 small and 5 large ship models",
             "Names for the unlabelled pieces are our reading of the shapes against the SG Regular (p31) and SG Crystal (pp3-4) content guides - inferred, not printed in the tray guide."]},
        {"id": "B2-T2", "box": "B2", "guide": "trays-b2", "page": 2, "position_on_page": "whole page",
         "skill_locator": None, "read_status": "read_from_image", "cavities": B2_T2,
         "unlabelled": [
             "4 hexagonal terrain pieces (Subterranean, by shape and count in SG Regular guide p31) - inferred",
             "A cavity marked '*': the guide's footnote says it is for a campaign-follower gift miniature (Crag Hack) that only early followers received."]},
    ],
}

n = sum(len(t["cavities"]) for t in doc["trays"])
doc["_meta"]["cavity_count"] = n
json.dump(doc, open(sys.argv[1], "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("trays:", len(doc["trays"]), "cavities:", n)
