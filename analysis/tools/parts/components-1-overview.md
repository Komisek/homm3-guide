# COMPONENTS - components and visuals

Phase 1 analysis, written 2026-12-30. Machine-readable twins of this document: `data/components.json` (catalogue), `data/trays.json` (tray cavity codes), `data/units.json`, `data/heroes.json`, `data/town-buildings.json` (values read from the card pictures) and `data/glossary.json` (Czech/English terms). This file is assembled by `tools/build_components_md.py`; every table that can be derived from `components.json` is generated, so the document and the data agree.

## 1. Scope, method and limits

**What was read**

* The twelve official English **Content Guides** (v1.0 ENG): Core Game, Tower + Stretch Goals, Rampart, Fortress, Inferno, Battlefield, Stronghold, Conflux, Cove, Naval Battles, Stretch Goals Regular, Stretch Goals Crystal. Every page was read as text **and** looked at as a picture, because the guides are picture catalogues with short captions.
* The component lists printed in the Core Rulebook (pp3-5), in the expansion Mission Books (p2 or p3 of each book) and in the Battlefield Rulebook (p3).
* The two official **Trays Guides** (Box 1: two pages, text layer + pictures; Box 2: two pages, pictures only).
* The printed contents lists of Pavel's two boxes, as recorded in his skill (`owned-content.md`) - used only for cross-checks (section 7).

**How the catalogue was built**

* Names, counts, sizes and page numbers are **directly extracted** from the captions in the text layer (`tools/parse_content_guides.py`). Each heading prints an "IN TOTAL" number; the tool re-adds the captions under the heading and compares. All mismatches were resolved by looking at the page picture (section 8).
* Product ids, the "type" column, tile back groups and corrected tile ids are **our normalisation**.
* Content Guides print the same page number as the PDF page index, so one page number is enough everywhere.

**Limits - read these before relying on a number**

* The guides show **one picture per distinct card**, not every physical copy, and for double-sided Unit cards only the **"Few" side**. The "Pack" side of every faction unit is therefore not documented in any official PDF we have (gap G-1).
* Card pictures are small (first-wave guides 145 x 202 px, second-wave guides 226 x 316 px). Statistics could be read from them; fine print on Town boards, Player's Aids and many ability texts could not (gaps G-2, G-3).
* A Content Guide lists what the **product** contains. It does not prove what is physically in Pavel's boxes; that is covered by `BOX-MAPPING.md`.
* We bundle **no artwork**. Nothing in this folder contains a scan, photo or page image of an official component. Work renders used for reading stay outside the output folder.

## 2. Products at a glance

Counts are the "IN TOTAL" numbers printed in the guides, added up per type. "Deck cards" includes the 20 AI cards of the Core Game; "Cardboard tokens" includes the 24 Creature Bank location tiles of Naval Battles; "Plastic models and pieces" includes hero, unit and town models, plastic map elements and plastic tokens.

{{PRODUCTS_TABLE}}

Notes

* Two headings carry a printed total that the pictures contradict (Inferno miniatures: 9 printed, 10 shown; Stretch Goals Regular miniatures: 67 printed, 69 shown). The table uses the printed numbers; see section 8.
* Products without their own Content Guide: the **Tournament Book** (listed as a book of the Core Game, Core guide p33) and the **Introduction Scenario** booklet ("Rulebook Supplement"), which uses Core components only.
* **Naval Battles** has a Content Guide and a Mission Book, but none of its distinctive parts was found in Pavel's audit. Ownership is unresolved (see `BOX-MAPPING.md` section 2).
* The ten factions and their products: Castle, Dungeon, Necropolis (`core`); Tower (`tower-sg`); Rampart; Fortress; Inferno; Stronghold; Conflux; Cove.

## 3. Component families

One row per family of components. "Explained in" names the official page that tells players what the component does. The last two columns add up the guide counts for the products that Pavel keeps in each box (they are **product totals from the guides**, not a physical count of the boxes).

{{FAMILY_TABLE}}

Things worth knowing about the families

* **Two physical formats of "token".** The first wave ships cardboard resource and damage tokens; the Tower + Stretch Goals set adds plastic replacements for resources (90 pieces, guide pp28-29) and the second-wave Stretch Goals add plastic Wound, Paralyze/Defense and Retaliation tokens (32 pieces, SG Regular guide p31). Rules never distinguish cardboard from plastic.
* **"Retaliation tokens" exist only as plastic** (14 pieces, SG Regular guide p31). The Core Game has no such token: the Rulebook tells players to mark a unit that has retaliated with a black cube (p30). The app should treat a retaliation marker as optional.
* **Fortification cards**: the Core guide prints two headings, "GATES & WALLS CARD" (4) and "ARROW TOWER" (1); the Rulebook counts them as 3 Wall + 1 Gate + 1 Arrow Tower (p4). Same five cards.
* **Hero cards are double-sided and one card carries two different heroes.** Which two heroes share a card matters for setup (both cannot be in play). The pairing printed in the guides is recorded in `data/heroes.json`; it is not yet verified against Pavel's physical cards (see `REVIEW.md`, finding S-06).
* **Spell cards per school.** Expansion books add "School of Magic" rules (Fortress MB p4, Inferno MB p4, Stretch Goals MB p3, Conflux MB p6, Additional Content MB p8). The guides do not print the school per card in the captions; schools are on the cards themselves and were not transcribed (gap G-6).
* **Dice.** Eight dice in the Core Game: 2 Attack (red), 3 Resource (yellow), 3 Treasure (grey) - colours as shown in the pictures of the Core guide p34 and of the Rulebook p3. Naval Battles adds 4 more Attack dice (guide p9). The Introduction Scenario booklet describes the dice colours differently in two places (see `REVIEW.md`).
* **Cubes.** Core: 20 per faction (blue Castle, purple Dungeon, grey Necropolis) and 40 black (Rulebook p5). Every faction expansion adds 30 cubes: 20 in the faction colour + 10 black. Colours as captioned in the guides: Tower white, Rampart green, Fortress dark green, Inferno red, Stronghold light brown, Conflux pink, Cove "lazur" (azure).
