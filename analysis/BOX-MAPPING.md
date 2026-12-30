# BOX-MAPPING - Pavel's collection mapped to boxes, trays and compartments

Phase 1 analysis, written 2026-12-30. Machine-readable twin of this document: `data/box-mapping.json` (storage units, locations, setup map, gaps) and `data/trays.json` (official cavity codes).

## 1. How to read this document

* **Where the facts come from.** Pavel's own records - the skill files `storage-map.md`, `inventory-audit-2026-08-29.md`, `owned-content.md`, `setup-manifests.md` and the inventory document `Heroes_III_inventar_a_mapa_krabic.pdf/.docx` - plus the two official Trays Guides and the twelve official Content Guides. Nothing here was measured or photographed by us; we only read those sources and looked at the eleven photographs embedded in the inventory PDF.
* **Confidence labels** (as asked for in the task):

| Label | Meaning |
|---|---|
| **confirmed by photo** | The skill records a photograph that shows it, or the photo is embedded in the inventory PDF. |
| **stated in inventory** | Written in the inventory document or the dated audit, without a recorded photograph of the exact place. |
| **inferred** | Our deduction from the official guides or from the two sources above. |
| **unknown** | No source says where the item is. Listed as a gap. |

* A storage unit can be *confirmed by photo* and still be coarse: the label says that the family is kept there, the **detail level** column says how fine the record is (category, tray, cavity, compartment). A confirmed place never means that every piece was counted.
* **No permanent layer numbers exist yet.** The skill defines a locator scheme `B<box>-L<layer>-T<tray>-C<compartment>` but has not assigned layer numbers, because the final repack was never photographed. This document therefore uses the skill's working names (`SEQ-A` ... `SEQ-H`, `TM1`-`TM3`, `BF-OT`, `B1-CT`) for Box 1 and our own unit ids (`B2/T1`, `B2/TILES`, ...) for Box 2. Ids of the form `B1/...` and `B2/...` are ours and only serve as keys in `box-mapping.json`.
* Official cavity codes (C1, D7, I10, U16, S8 ...) identify **which model belongs in which moulded cavity**. They are printed in the official Trays Guides and moulded into the trays. They are not layer positions.

## 2. What Pavel owns

| Box | Printed tagline | Products inside (our ids) | Status |
|---|---|---|---|
| **B1** | "All of Erathia in one place!" (barcode 5901414674892) | `core`, `tower-sg`, `rampart`, `fortress`, `inferno`, `battlefield`; also: Tournament Book (listed as a Core-box book in the Core content guide p33); Astrologers Answer booklet (Core content guide p33 'Designer's Commentary'); Box 1 Trays Guide (2 pages) | Declared complete by the owner after the photo audit of 2026-08-29; item-by-item counts are partial. |
| **B2** | "Even more of Erathia in the second box!" (barcode 5901414677961) | `stronghold`, `conflux`, `cove`, `sg-regular`, `sg-crystal`; also: Introduction Scenario booklet; Box 2 Trays Guide (2 pages); thank-you sheet and 'The Card Game' material (owner's audit) | Declared complete by the owner after the photo audit of 2026-08-29. Five card packs are still sealed and four token sheets are unpunched. |

* **Ten factions:** Castle, Dungeon, Necropolis (Core), Tower, Rampart, Fortress, Inferno (Box 1), Stronghold, Conflux, Cove (Box 2). Source: `owned-content.md`; consistent with the content guides.
* **Naval Battles** (`naval-battles`) is **not confirmed as owned**. The audit found none of its distinctive parts (its Mission Book, neoprene Combat Boards, Creature Bank cards and tokens, Empowered Ability cards, Stack tokens, four extra Attack dice). Sea tiles, ships and whirlpools in Box 2 come from Cove and the Additional Content set and prove nothing about Naval Battles. Confidence: unknown.
* The printed *Introduction Scenario* booklet is kept in Box 2 (it is on the Box 2 contents list), although it is a tutorial that uses Core components only - so a first game needs the booklet from Box 2 and everything else from Box 1.

## 3. Box 1

**Orientation rule** (confirmed by photo): All Box 1 directions assume the box edge nearest the white plastic cap is the bottom edge of the view ('reference edge'). Every 'left/right' below uses this view.

### 3.1 Unpacking order (photographed)

Photographed removal order of what was left in the box after the books and some loose tokens had been taken out. 'SEQ-x' are the skill's working names, not permanent layer numbers. Source: `skill:storage-map.md`.

| Order | Working name | What you lift out / see | Confidence | Evidence / note |
|---:|---|---|---|---|
| 1 | `TOP` | Books, Player's Aids, Battlefield aids, Trays Guide | stated in inventory | Removed before the photo sequence; the inventory document places documents on top. Exact stacking not recorded. |
| 2 | `SEQ-A` | Full-size map/player insert: map-tile piles, Town Boards, Hero cards, some loose bags | confirmed by photo | photo 15810 |
| 3 | `SEQ-B` | Miniature tray TM1 (small units, heroes) | confirmed by photo | photo 15811 |
| 4 | `SEQ-C` | Standard Combat Board (reference-left) + deep black card tray B1-CT (reference-right) | confirmed by photo | photo 15812 |
| 5 | `SEQ-D` | Battlefield Combat Board under the Standard Combat Board; card tray continues on the right | confirmed by photo | photo 15813 |
| 6 | `SEQ-E` | Battlefield obstacle tray BF-OT under the Battlefield board; card tray continues on the right | confirmed by photo | photo 15814 |
| 7 | `SEQ-F` | Miniature tray TM3 (reference-left) + a large-model tray section (reference-right) | confirmed by photo | photo 15816; The skill marks the physical split of the large-model tray assembly as partial. |
| 8 | `SEQ-G` | Miniature tray TM2 (large models) under TM3 | confirmed by photo | photos 15817, 15818 |
| 9 | `SEQ-H` | Illustrated flat bottom panel or board | unknown | photo 15818; Identity unresolved. |

The inventory document gives a simpler four-layer scheme (read bottom to top when packing):

| Layer (from the bottom) | Czech label in the document | Contents |
|---:|---|---|
| 1 | Miniatury | original moulded trays by the Trays Guide, large models |
| 2 | Karty, kostky, žetony | faction and neutral card sets, 7 colour sets of cubes, token bags, dice |
| 3 | Desky a mapové díly | 7 Town Boards, 14 double-sided Hero cards, 56 map tiles, Combat Boards |
| 4 | Dokumenty | Rulebook, mission books, Player's Aids, Battlefield Steps, Trays Guide |

> Difference between the two records: in the photos tray TM1 lies directly under the map/player insert, above the combat boards. The app should show the photographed sequence and keep the four-layer scheme as the short version.

### 3.2 Storage units

| Unit | What it is | Where | Contents | Confidence | Detail level |
|---|---|---|---|---|---|
| `B1/SEQ-A` | Map/player insert | - | 56 map tiles in shaped wells, sorted by back (I, II-III, IV-V, VI-VII); 7 Town Boards and the Hero cards in the rectangular wells; some bags of cubes, dice and markers in the remaining wells | confirmed by photo | category - which well holds which pile is not recorded |
| `B1/TM1` | Miniature tray 1 (official Trays Guide p1) | SEQ-B, directly under the map/player insert | small faction units of Castle, Dungeon, Necropolis, Tower, Rampart, Fortress (codes x1-x5/x6); 12 hero models of those six factions (x8, x9); neutral Rogues, Sharpshooters, Enchanters; small red, yellow and black plastic pieces in unlabelled cavities - by colour these are the plastic resource tokens of the Tower + Stretch Goals guide pp28-29 (Valuables red, Gold and Morale yellow, Building Materials black); inferred | confirmed by photo | cavity - every named cavity matches the official guide |
| `B1/TM2` | Miniature tray 2 (official Trays Guide p2, upper picture) | SEQ-G, under TM3 | 16 large models: Griffins, Champions, Manticores, Black Dragon, Basilisks, Gorgons, Wyverns, Hydras, Dread Knights, Ghost Dragons, Unicorns, Gold Dragons, Titans, Crystal Dragons, Azure Dragon, Rust Dragons | confirmed by photo | cavity |
| `B1/TM3` | Miniature tray 3 (official Trays Guide p2, lower picture) | SEQ-F, reference-left | Inferno units and heroes (I1-I9); 7 town models + Dragon Utopia along the lower edge (C10, U16, F10, D10, T10, R10, N10) and the Inferno town (I10); Archangels, Pegasi; neutral Peasants, Halflings, Boars, Nomads, Mummies, Trolls, Gold Golems, Diamond Golems, Faerie Dragons; unlabelled cavities with small yellow pieces - most likely the 10 plastic 'map replacements' of the Tower + Stretch Goals guide p28 (Grail, 4 Treasure Chests, 4 Campfires, Hourglass); inferred | confirmed by photo | cavity |
| `B1/CT` | Deep black card tray | SEQ-C to SEQ-E, reference-right; stays in place while the boards and BF-OT are lifted out on the left | all Box 1 card families (see component_locations) - which family sits in which compartment is NOT recorded | confirmed by photo | tray position and empty geometry confirmed; contents per compartment unknown |
| `B1/SCB` | Standard Combat Board | SEQ-C, reference-left, on top of the Battlefield board | - | confirmed by photo | exact place in the working sequence |
| `B1/BFB` | Battlefield Combat Board (large green hex board) | SEQ-D, under the Standard Combat Board | - | confirmed by photo | exact place in the working sequence |
| `B1/BF-OT` | Battlefield obstacle tray (transparent) | SEQ-E, reference-left, under the Battlefield board | - | confirmed by photo | compartment - the only Box 1 unit mapped down to each well |
| `B1/BAGS` | Loose bags (tokens, resources, cubes, dice) | - | cardboard Gold (1/3/10), Building Materials (1/3), Valuables (1/3); Damage, Movement, Morale tokens, Build/Population/Spell Book tokens; 7 colour sets of acrylic cubes with black cubes; one bag with all 8 dice; plastic resource pieces | confirmed by photo | category - no bag has an identifier or a fixed place yet |
| `B1/DOCS` | Books and aids | - | Rulebook; Battlefield Rulebook; Core, Stretch Goals, Rampart, Fortress, Inferno Mission Books; Tournament Book; Astrologers Answer booklet; Trays Guide; 7 Player's Aids; 2 Battlefield Player's Aids | stated in inventory | category - 'on top'; exact stacking not recorded |
| `B1/SEQ-H` | Illustrated flat bottom panel | - | - | unknown | - |

### 3.3 Miniature trays - official cavity codes

The three Box 1 trays were emptied, compared with the official guide and refilled; the skill records the photographs. So for every coded cavity below the place is **confirmed by photo** at cavity level. Codes and names are from `HoMM-Trays-Guide_EN.pdf` (2 pages).

**TM1 - guide p1 (small units, heroes)**

| Group | Cavities (code = content) |
|---|---|
| Castle | `C1` Halberdiers; `C2` Marksmen; `C4` Crusaders; `C5` Zealots; `C8` Castle Hero I; `C9` Castle Hero II |
| Dungeon | `D1` Troglodytes; `D2` Harpies; `D3` Evil Eyes; `D4` Medusas; `D5` Minotaurs; `D8` Dungeon Hero I; `D9` Dungeon Hero II |
| Fortress | `F1` Gnolls; `F2` Lizardmen; `F3` Dragon Flies; `F8` Fortress Hero I; `F9` Fortress Hero II |
| Necropolis | `N1` Skeletons; `N2` Zombies; `N3` Wraiths; `N4` Vampires; `N5` Liches; `N8` Necropolis Hero I; `N9` Necropolis Hero II |
| Rampart | `R1` Centaurs; `R2` Dwarves; `R3` Elves; `R5` Dendroids; `R8` Rampart Hero I; `R9` Rampart Hero II |
| Tower | `T1` Gremlins; `T2` Gargoyles; `T3` Iron Golems; `T4` Magi; `T5` Genies; `T6` Nagas; `T8` Tower Hero I; `T9` Tower Hero II |
| Neutral / Stretch Goals (first wave) | `U3` Rogues; `U7` Sharpshooters; `U11` Enchanters |
| not coded | Small cavities with red, yellow and black pieces are drawn but carry no code and no legend line (content not named by the guide). |

**TM2 - guide p2, upper picture (large models)**

| Group | Cavities (code = content) |
|---|---|
| Castle | `C3` Griffins; `C6` Champions |
| Dungeon | `D6` Manticores; `D7` Black Dragon |
| Fortress | `F4` Basilisks; `F5` Gorgons; `F6` Wyverns; `F7` Hydras |
| Necropolis | `N6` Dread Knights; `N7` Ghost Dragons |
| Rampart | `R6` Unicorns; `R7` Gold Dragons |
| Tower | `T7` Titans |
| Neutral / Stretch Goals (first wave) | `U12` Crystal Dragons; `U13` Azure Dragon; `U15` Rust Dragons |

**TM3 - guide p2, lower picture (Inferno, towns, neutrals)**

| Group | Cavities (code = content) |
|---|---|
| Castle | `C7` Archangels; `C10` Castle Town |
| Dungeon | `D10` Dungeon Town |
| Fortress | `F10` Fortress Town |
| Inferno | `I1` Familiars; `I2` Magogs; `I3` Cerberi; `I4` Demons; `I5` Pit Lords; `I6` Efreet; `I7` Arch Devils; `I8` Inferno Hero I; `I9` Inferno Hero II; `I10` Inferno Town |
| Necropolis | `N10` Necropolis Town |
| Rampart | `R4` Pegasi; `R10` Rampart Town |
| Tower | `T10` Tower Town (inferred) |
| Neutral / Stretch Goals (first wave) | `U1` Peasants; `U2` Halflings; `U4` Boars; `U5` Nomads; `U6` Mummies; `U8` Trolls; `U9` Gold Golems; `U10` Diamond Golems; `U14` Faerie Dragons; `U16` Dragon Utopia |
| not coded | Several small cavities with yellow pieces (cone/pyramid shapes and a small chest-like piece) carry no code (content not named by the guide). |

Two things to know about the official guide (REVIEW.md, finding D-13):

* p2: Diagram of the lower tray marks a cavity T10; the legend below it has no T10 entry (27 legend lines for 28 marked cavities).
* p1: Legend prints 'F1: Gnolls' twice; the diagram marks F1 once near two adjacent cavities.

### 3.4 Battlefield obstacle tray `BF-OT` - mapped to each well

Place: SEQ-E, reference-left, under the Battlefield board. Orientation: white plastic cap below the tray; the three overlapping round wells on the reference-left. Matches the Battlefield content guide: 10 obstacles (one 5-hex, one 4-hex, two 3-hex, two 2-hex, two 1-hex, two Fire Wall) + 1 Initiative token.

| Locator | Position | Contents | How to recognise | Confidence |
|---|---|---|---|---|
| `BF-OT-C01` | upper-left irregular well | 3-hex obstacle | long white skeleton / ribcage | confirmed by photo |
| `BF-OT-C02` | upper-right irregular well | 3-hex obstacle | large skull and scattered bones/rocks | confirmed by photo |
| `BF-OT-C03` | middle-left irregular well | 2-hex obstacle | horizontal cut log | confirmed by photo |
| `BF-OT-C04` | central-left single-hex well | 1-hex obstacle | small pile of pale rocks/bones | confirmed by photo |
| `BF-OT-C05` | central-right single-hex well | 1-hex obstacle | animal skull / jaw | confirmed by photo |
| `BF-OT-C06` | middle-right irregular well | 2-hex obstacle | horizontal cut log | confirmed by photo |
| `BF-OT-C07` | lower-left irregular well | 4-hex obstacle | stump, boulders, branch and small skeleton | confirmed by photo |
| `BF-OT-C08` | lower-right irregular well | 5-hex obstacle | blue pond | confirmed by photo |
| `BF-OT-C09` | upper large round well (left stack) | Fire Wall obstacle | round fiery wall | confirmed by photo |
| `BF-OT-C10` | middle large round well (left stack) | Fire Wall obstacle | round fiery wall | confirmed by photo |
| `BF-OT-C11` | lower, smaller round well (left stack) | Initiative token | brown running figure | confirmed by photo |

### 3.5 Card tray `B1-CT` - geometry known, contents not

Place: SEQ-C to SEQ-E, reference-right; stays in place while the boards and BF-OT are lifted out on the left. The tray has four real compartments. Which card family sits in which compartment has **not** been recorded, so every deck pull in the app can only say "card tray" for now.

| Locator | Position (white cap below) | Shape | Contents |
|---|---|---|---|
| `B1-CT-C01` | full-width upper row | longest deep ribbed well, several card stacks | unknown |
| `B1-CT-C02` | lower-left | medium card-sized deep well | unknown |
| `B1-CT-C03` | lower-centre | small square accessory well with raised floor | unknown |
| `B1-CT-C04` | lower-right | medium card-sized deep well | unknown |

Card families known to be in Box 1 (identified from spread-out photographs, skill `owned-content.md`), with the official expected counts from the content guides:

| Family | How to recognise | Official expected count (Box 1) |
|---|---|---|
| Ability | common red back with gold emblem; face type Ability | 54 |
| Artifact | same red back | 63 |
| Specialty | same red back; hero portrait and I / IV / VI | 84 |
| Spell | same red back | 99 |
| Statistics (Attack, Defense, Power, Knowledge) | same red back | 53 |
| Empowered Statistics (Inferno) | same red back | 20 |
| Neutral Unit decks | sepia hooded figure with a bronze, silver, gold or blue star | Bronze / Silver / Gold / Azure - see `units.json` |
| Faction Unit cards | faction-coloured frame, reverse with '# PACK' banner | 7 per faction = 49 |
| Astrologers Proclaim | landscape format | 19 + 4 + 3 + 3 + 3 = 32 |
| Fortification | 3 Walls, 1 Gate, 1 Arrow Tower | 5 |
| AI, Event, War Machine, Battlefield cards | see COMPONENTS.md | see COMPONENTS.md |

The six red-back numbers are the skill's ledger (373 in total); we re-added them from `components.json` and they agree (REVIEW.md, section 'Verified as correct').

## 4. Box 2

No fixed viewing orientation has been recorded for Box 2. There is no photographed unpacking sequence either. The only packing order on record is the four-layer scheme of the inventory document:

| Layer (from the bottom) | Czech label in the document | Contents | Confidence |
|---:|---|---|---|
| 1 | Miniatury | tray 2 at the very bottom, tray 1 on top of it; the empty Crag Hack cavity is intentional | stated in inventory |
| 2 | Kostky, žetony, výlisky | 3 colour sets of cubes, plastic tokens and markers, 4 unpunched punchboards, 5 sealed card packs | stated in inventory |
| 3 | Desky, karty a mapy | 3 Town Boards, 18 Hero cards, 30 unit cards, 51 map tiles in separate piles | stated in inventory |
| 4 | Dokumenty | expansion books, Introduction Scenario, leaflets, Player's Aids, Trays Guide | stated in inventory |

### 4.1 Storage units

| Unit | What it is | Contents | Confidence | Detail level |
|---|---|---|---|---|
| `B2/T1` | Miniature tray 1 (official Box 2 Trays Guide p1) | small Stronghold, Conflux and Cove units and five of their six hero models; First Aid Tents, Ammo Carts; Air/Fire/Earth/Water Elementals; Leprechaun, Steel Golems, Satyrs; 10 ships, windmills, monoliths, obelisks, learning stones, witch huts, Negative Morale markers | confirmed by photo | cavity for coded models (official guide); the unlabelled map-element cavities are identified by shape only |
| `B2/T2` | Miniature tray 2 (official Box 2 Trays Guide p2) | Wolf Raiders, Thunderbirds, Behemoths, Stronghold Hero II, Stronghold Town; Phoenixes, Conflux Town; Ayssids, Nix, Haspids, Cove Town; Ballistas, Catapults, Cannons; Fangarm, Tarnum hero, Random Town, Temple of Sea; 4 hexagonal terrain pieces; one empty cavity marked '*' for the Crag Hack follower gift (correctly empty) | confirmed by photo | cavity for coded models |
| `B2/TILES` | Map-tile insert with two round wells | 51 tiles in seven piles: I x3; II-III x12; IV-V normal x10; IV-V underground x10; IV-V water x10; VI-VII underground x3; VI-VII water x3 | confirmed by photo | pile identities and counts confirmed; which well holds which pile is not recorded |
| `B2/PACKS` | Five labelled, sealed card packs | Stronghold Expansion EN - Deck 1/1; Conflux Expansion EN - Deck 1/1; Cove Expansion EN - Deck 1/1; Regular Stretch Goals EN - Deck 1/2; Regular Stretch Goals EN - Deck 2/2 | confirmed by photo | pack labels read; cards inside not checked one by one; place in the box = layer 2 (inventory) |
| `B2/LOOSE-CARDS` | 30 loose unit-format cards | 21 faction Unit cards (Stronghold 7, Conflux 7, Cove 7); 8 Conflux Summoned Unit cards (Earth, Fire, Water, Air x2 each); 1 alternate Manticores card | confirmed by photo | counted 30/30; place = layer 3 (inventory) |
| `B2/FLATS` | Town Boards, Hero cards, Combat Board | 3 Town Boards with 21 building tiles; 18 double-sided Hero cards; 1 Standard Combat Board | confirmed by photo | presence confirmed; exact place = layer 3 (inventory), Combat Board 'beside the inserts' |
| `B2/PUNCH` | Four unpunched token sheets | resources, damage, attack/weakness, time, movement, morale, whirlpools, force fields, gates/monoliths and other scenario markers (as seen on the sheets) | confirmed by photo | sheets seen; front/back of each sheet and final bags after punching not recorded |
| `B2/BAGS` | Bags of cubes and plastic tokens | 3 cube sets: yellow, turquoise, pink, each with black cubes; 8 yellow Paralyze/Defense plastic tokens; 10 red Damage plastic tokens (6 showing 1/2, 4 showing 3/5); 14 black Retaliation plastic tokens; 6 double-hex pieces - The 6 double-hex pieces are most likely the 6 Subterranean Gate tokens of the Stronghold guide p17 (75.6 x 43.6 mm = two map hexes) - inferred from size and count, not stated by the owner's audit. | confirmed by photo | counted; bag identifiers and places not recorded |
| `B2/DOCS` | Books, leaflets and aids | Stronghold, Conflux, Cove and Additional Content Mission Books; Introduction Scenario; Map Locations double-sided sheet; HotA material; 10 Unit leaflets; Player's Aid set; Trays Guide; thank-you sheet, The Card Game material; 'Content Guides' (listed in the inventory document) | stated in inventory | category - 'on top' |

### 4.2 Miniature trays - official cavity codes

Both Box 2 trays are photographed filled in the inventory PDF ("PLATO 1", "PLATO 2") and the audit calls them complete at placement level. Codes and names are from `HoMM-Trays-Guide-BB2_EN.pdf`. That PDF has **no text layer**: we read the legend by eye from a 100 dpi render, so treat a spelling as 'read from image'.

**Tray 1 - guide p1**

| Group | Cavities (code = content) |
|---|---|
| Stronghold | `S1` Goblins; `S3` Orcs; `S4` Ogres; `S6` Cyclopes; `S8` Stronghold Hero I |
| Conflux | `X1` Sprites; `X2` Storm Elementals; `X3` Ice Elementals; `X4` Energy Elementals; `X5` Magma Elementals; `X6` Magic Elementals; `X8` Conflux Hero I; `X9` Conflux Hero II |
| Cove | `V1` Oceanids; `V2` Seamen; `V3` Sea Dogs; `V5` Sorceresses; `V8` Cove Hero I; `V9` Cove Hero II |
| War Machines | `W1` First Aid Tent (×2); `W2` Ammo Cart (×2) |
| Stretch Goals (second wave) | `G1` Air Elemental (×2); `G2` Fire Elemental (×2); `G3` Earth Elemental (×2); `G4` Water Elemental (×2); `G5` Leprechaun; `G6` Steel Golems; `G7` Satyrs |
| not coded | 4 windmill models; witch-hut-like tower models; 5 small statue-like pieces (Negative Morale markers by shape); obelisk and learning-stone models; monolith models in yellow, red and black; 5 small and 5 large ship models; Names for the unlabelled pieces are our reading of the shapes against the SG Regular (p31) and SG Crystal (pp3-4) content guides - inferred, not printed in the tray guide. |

**Tray 2 - guide p2 (packed at the very bottom)**

| Group | Cavities (code = content) |
|---|---|
| Stronghold | `S2` Wolf Raiders; `S5` Thunderbirds; `S7` Behemoths; `S9` Stronghold Hero II; `S10` Stronghold Town |
| Conflux | `X7` Phoenixes; `X10` Conflux Town |
| Cove | `V4` Ayssids; `V6` Nix; `V7` Haspids; `V10` Cove Town |
| War Machines | `W3` Ballista (×2); `W4` Catapult (×2); `W5` Cannon (×2) |
| Stretch Goals (second wave) | `G8` Fangarm; `G9` Tarnum Hero; `G10` Random Town; `G11` Temple of Sea |
| not coded | 4 hexagonal terrain pieces (Subterranean, by shape and count in SG Regular guide p31) - inferred; A cavity marked '*': the guide's footnote says it is for a campaign-follower gift miniature (Crag Hack) that only early followers received. |

The cavity marked `*` in tray 2 is for a gift model (Crag Hack) that only early campaign followers received. **An empty `*` cavity is correct** and must never be reported as a missing piece.

### 4.3 Map tiles - seven piles

Pile identities and counts were photographed and counted in the audit and agree exactly with the content guides. Tile ids are from the guides (`components.json`); which of the two round wells holds which pile is unknown.

| Pile (back / terrain) | Count | Tile ids | From product |
|---|---:|---|---|
| `I` start tiles - keep apart by town | 3 | S7 (Stronghold), S8 (Conflux), S9 (Cove) | stronghold, conflux, cove |
| `II-III` far, land | 12 | F19-F21, F22-F24, F25-F27, #F11-#F13 | stronghold, conflux, cove, sg-regular |
| `IV-V` near, normal | 10 | N13, N22 (ordinary) + N14-N15 Fire, N16-N17 Water, N18-N19 Air, N20-N21 Earth (elemental) | stronghold, cove, conflux |
| `IV-V` near, underground | 10 | U1-U6, #N4-#N7 | stronghold, sg-regular |
| `IV-V` near, water | 10 | W1-W6, #N8-#N11 | cove, sg-regular |
| `VI-VII` centre, underground | 3 | U7, #C2, #C3 | stronghold, sg-regular |
| `VI-VII` centre, water | 3 | W7, #C4, #C5 | cove, sg-regular |
| **Total** | **51** | | |

Caution for setup: the Conflux content guide captions its start tile "S5" although the pictured tile is marked **S8** (S5 is the Fortress start tile in Box 1). Trust the id printed on the tile. See REVIEW.md D-02.

## 5. Where each component family is

| Family | Products | Box | Storage unit / locator | Confidence | How to recognise | Note |
|---|---|---|---|---|---|---|
| Rulebook, Mission Books, Tournament Book, Battlefield Rulebook, Astrologers Answer | core, tower-sg, rampart, fortress, inferno, battlefield | B1 | B1/DOCS | stated in inventory | title on the cover | - |
| Player's Aids (7) and Battlefield Player's Aids (2) | core, tower-sg, rampart, fortress, inferno, battlefield | B1 | B1/DOCS | stated in inventory | A5 sheets | - |
| Map tiles (56) | core, tower-sg, rampart, fortress, inferno | B1 | B1/SEQ-A | confirmed by photo | back shows I, II-III, IV-V or VI-VII; the tile ID (S/F/N/C + number, '#' for Stretch Goal tiles) is printed on the face | Piles are sorted by back; the well of each pile is not recorded. |
| Town Boards (7) with building tiles | core, tower-sg, rampart, fortress, inferno | B1 | B1/SEQ-A | confirmed by photo | faction artwork; faction name on the back (skill manifest) | Photographed order top to bottom: Dungeon, Tower, Necropolis, Rampart, Fortress, Castle, Inferno (skill). Exact slot unresolved. |
| Hero cards (14 double-sided) | core, tower-sg, rampart, fortress, inferno | B1 | B1/SEQ-A | confirmed by photo | portrait and name; frame colour of the faction | Stack sits in the map/player insert; exact slot unresolved. |
| Faction Unit cards (7 per faction) | core, tower-sg, rampart, fortress, inferno | B1 | B1/CT | confirmed by photo | faction-coloured frame; reverse has a '# PACK' banner | Card family identified; compartment of the card tray unknown. |
| Neutral Unit cards - four tier decks | core, tower-sg, rampart, fortress, inferno | B1 | B1/CT | confirmed by photo | same sepia back with a bronze, silver, gold or blue star | Compartment unknown. |
| Ability, Artifact, Spell, Specialty, Statistics, Empowered Statistics cards (common red back) | core, tower-sg, rampart, fortress, inferno | B1 | B1/CT | confirmed by photo | common red back with a gold emblem; sort by face type | Official expected total 373; physical count and compartment open. |
| Astrologers Proclaim cards | core | B1 | B1/CT | confirmed by photo | landscape cards with a celestial emblem | Compartment unknown. |
| AI cards, Event cards, War Machine cards, Town-related cards | core, tower-sg, rampart, fortress, inferno | B1 | B1/CT | confirmed by photo | see the content guide of the product | Families seen in the spread photographs; compartment unknown. A separator 'Tower Stretch Goals AI Deck II' is present (skill). |
| Fortification cards: 3 Walls, 1 Gate, 1 Arrow Tower | core | B1 | B1/CT | confirmed by photo | green fortification art; Arrow Tower has tower art | Compartment unknown. |
| Battlefield cards (70) | battlefield | B1 | B1/CT | unknown | see cg-battlefield | No source states where the Battlefield cards are kept; the card tray is the likely place (inferred). |
| Standard Combat Board | core | B1 | B1/SCB (SEQ-C) | confirmed by photo | small rectangular board with rows of square fields | - |
| Battlefield Combat Board | battlefield | B1 | B1/BFB (SEQ-D) | confirmed by photo | large green board with a hex grid | - |
| Battlefield obstacles (10) and Initiative token | battlefield | B1 | B1/BF-OT (BF-OT-C01..C11) | confirmed by photo | see compartment table | - |
| Round Tracker | core | B1 | - | unknown | small board with fields 1-16 | Presence 'category-confirmed' by the audit; storage place not recorded. |
| Dice (8): 2 red Attack, 3 yellow Resource, 3 grey Treasure | core | B1 | B1/BAGS | confirmed by photo | identify by the face symbols | All eight in one bag; the bag's place is not recorded. |
| Acrylic cubes (7 faction sets + black) | core, tower-sg, rampart, fortress, inferno | B1 | B1/BAGS | confirmed by photo | colour of the faction | Bag places not recorded. |
| Cardboard resource tokens, Damage, Movement, Morale, Build/Population/Spell Book tokens | core, tower-sg, rampart, fortress, inferno | B1 | B1/BAGS | confirmed by photo | printed icon and value | Bag contents and places not recorded. |
| Plastic tokens / plastic resources | tower-sg | B1 | B1/TM1 and bags | confirmed by photo | red, yellow, black pieces in unlabelled cavities of TM1; more in bags | - |
| Unit, hero and town models | core, tower-sg, rampart, fortress, inferno | B1 | B1/TM1, B1/TM2, B1/TM3 (official cavity code (see trays.json)) | confirmed by photo | cavity code moulded into the tray; faction colour | - |
| Mission Books (4), Introduction Scenario, leaflets, Player's Aids, Trays Guide | stronghold, conflux, cove, sg-regular, sg-crystal | B2 | B2/DOCS | stated in inventory | title on the cover | - |
| Map tiles (51) in seven piles | stronghold, conflux, cove, sg-regular | B2 | B2/TILES | confirmed by photo | back I / II-III / IV-V / VI-VII plus terrain (normal, underground, water) | Well per pile not recorded. |
| Town Boards (3) with 21 building tiles | stronghold, conflux, cove | B2 | B2/FLATS | confirmed by photo | faction artwork | - |
| Hero cards (18 double-sided) | stronghold, conflux, cove, sg-regular | B2 | B2/FLATS | confirmed by photo | portrait, name, frame colour | - |
| Faction Unit cards (21), Summoned Unit cards (8), alternate Manticores (1) | stronghold, conflux, cove, sg-regular | B2 | B2/LOOSE-CARDS | confirmed by photo | faction frame; elementals; Manticores | - |
| All other Box 2 cards | stronghold, conflux, cove, sg-regular | B2 | B2/PACKS (pack label) | confirmed by photo | label on the sealed pack | Which card types are in 'Regular Stretch Goals Deck 1/2' versus '2/2' is not recorded. |
| Standard Combat Board (second copy) | sg-regular | B2 | B2/FLATS | confirmed by photo | same board as in Box 1 | - |
| Cardboard tokens | stronghold, conflux, cove, sg-regular | B2 | B2/PUNCH | confirmed by photo | still on four unpunched sheets | - |
| Acrylic cubes: yellow, turquoise, pink sets with black cubes | stronghold, conflux, cove | B2 | B2/BAGS | confirmed by photo | colour | The content guides name the cube colours: Stronghold 'light brown' (p22), Conflux 'pink' (p21), Cove 'lazur' (p21). The owner's audit calls the three sets yellow, turquoise and pink, so yellow = Stronghold, turquoise = Cove, pink = Conflux (matched by us). |
| Plastic tokens: 8 Paralyze/Defense, 10 Damage, 14 Retaliation | sg-regular | B2 | B2/BAGS | confirmed by photo | yellow shield tokens; red drop-shaped markers; black round sword/flag tokens | - |
| Unit, hero, town, war-machine and ship models, map elements | stronghold, conflux, cove, sg-regular, sg-crystal | B2 | B2/T1, B2/T2 (official cavity code (see trays.json)) | confirmed by photo | cavity code; shapes | - |
| Naval Battles components | naval-battles | ? | - | unknown | neoprene Combat Boards, Creature Bank cards and tokens, Empowered Ability cards, Stack tokens, 4 extra Attack dice | Ownership of the separate Naval Battles expansion is unresolved; none of its distinctive components was found in the audit. |

## 6. Core setup, step by step, with box locations

The 22 setup steps are those of the Core Rulebook pp. 8-9 (our short titles; the paraphrased step text is in `data/rules-core.json`). 'Take' lists what the step needs, 'From' the storage unit. Where the answer is only "card tray" or "bags" the finer place is a recorded gap (section 9).

| Step | What the step does | Take | From | Confidence |
|---:|---|---|---|---|
| 1 | Pick a scenario | Mission Book of the chosen product | B1/DOCS or B2/DOCS | stated in inventory |
| 2 | Pick factions | nothing to fetch (a Resource die if you roll for the choice) | B1/BAGS (dice bag) | confirmed by photo |
| 3 | Choose the Main Hero | double-sided Hero card of the faction | B1/SEQ-A (Box 1 factions) or B2/FLATS (Box 2 factions and extra heroes) | confirmed by photo |
| 4 | Take the faction kit | Town Board + 7 building tiles, 7 Unit cards, 20 faction cubes, hero model(s), Build/Population/Spell Book tokens, hero-specific Ability and Specialty cards | B1/SEQ-A + B1/CT + B1/BAGS + B1/TM1-TM3; for Stronghold, Conflux, Cove: B2/FLATS + B2/LOOSE-CARDS + the faction's sealed pack + B2/BAGS + B2/T1-T2 + B2/PUNCH (tokens) | confirmed by photo |
| 5 | Mark hero level 1 | 1 faction cube | B1/BAGS or B2/BAGS | confirmed by photo |
| 6 | Lay out the map | map tiles named by the scenario | B1/SEQ-A or B2/TILES | confirmed by photo |
| 7 | Town Board and pre-built buildings | Town Board, building tiles | B1/SEQ-A or B2/FLATS | confirmed by photo |
| 8 | Income markers and town tokens | faction cubes; Build, Population, Spell Book tokens | B1/BAGS; Box 2 factions: tokens still on B2/PUNCH sheets | confirmed by photo |
| 9 | Resource piles and starting resources | Gold, Building Materials, Valuables tokens | B1/BAGS | confirmed by photo |
| 10 | Remaining token piles | Damage, Movement, Morale, Paralysis/Defense tokens | B1/BAGS (Paralysis/Defense: bag not identified) | confirmed by photo |
| 11 | Starting deck: Statistic cards | Attack, Defense, Power, Knowledge cards | B1/CT (compartment unknown) | confirmed by photo |
| 12 | Magic Arrow | Magic Arrow spell cards | B1/CT (with the Spell cards) | confirmed by photo |
| 13 | Hero Ability and level-I Specialty | the hero's Ability card and Specialty I card | B1/CT; Box 2 heroes: sealed packs B2/PACKS | confirmed by photo |
| 14 | Shuffle the 9-card deck | - | - | - |
| 15 | Shared Ability, Artifact, Spell decks | the three shared decks | B1/CT (compartment unknown) | confirmed by photo |
| 16 | Difficulty and starting bonus | Resource dice; Artifact deck | B1/BAGS; B1/CT | confirmed by photo |
| 17 | Neutral Unit decks | Bronze, Silver, Gold, Azure decks | B1/CT (compartment unknown); expansion neutrals of Box 2 are inside the sealed packs | confirmed by photo |
| 18 | Combat Board and starting units | Standard Combat Board; Unit cards | B1/SCB (SEQ-C); B1/CT | confirmed by photo |
| 19 | Round tracker | Round Tracker + 1 black cube | Round Tracker: place unknown; black cube: B1/BAGS | unknown |
| 20 | Astrologers Proclaim deck | 19 Astrologers Proclaim cards | B1/CT (compartment unknown) | confirmed by photo |
| 21 | Hero model on the Town field | hero model of the faction colour | B1/TM1 (x8/x9 cavities), B1/TM3 (I8/I9), B2/T1-T2 (S8, S9, X8, X9, V8, V9, G9) | confirmed by photo |
| 22 | First player | Attack die if you roll for it | B1/BAGS (dice bag) | confirmed by photo |

### 6.1 Extra pulls per expansion or module

Only components that the product's own content guide lists; whether a scenario uses them is decided by its Mission Book (see `data/scenarios/*.json`). Page numbers refer to the product's content guide.

| Product | Extra components (guide page) | Box / unit | Confidence |
|---|---|---|---|
| `tower-sg` | Tower faction kit; 28 extra Neutral Unit cards (pp5-6); 4 Astrologers Proclaim cards (p12); tiles #S1, #N1-#N3, #F1-#F10, #C1 (pp22-23); 15 neutral models + 7 town models incl. Dragon Utopia (pp25-27); 10 plastic map elements and 90 plastic tokens (p28); Stretch Goals Mission Book | B1: card tray, map insert, TM1-TM3, bags, books | confirmed by photo (category) |
| `rampart` | Rampart faction kit; 12 War Machine cards (p9); 20 Spell cards (p6); 2 Faerie Dragons neutral cards (p3); 3 Astrologers Proclaim (p8); tiles S4, N7-N8, F10-F12, C3; Rampart Mission Book | B1: card tray, map insert, TM1/TM2/TM3, books | confirmed by photo (category) |
| `fortress` | Fortress faction kit; 20 Event cards (p8); 20 Spell cards (p6); 2 Rust Dragons neutral cards (p3); 3 Astrologers Proclaim (p10); tiles S5, N9-N10, F13-F15, C4; Fortress Mission Book | B1: card tray, map insert, TM1/TM2, books | confirmed by photo (category) |
| `inferno` | Inferno faction kit; 20 Empowered Statistics cards (p10); 6 Spell cards (p3); 7 neutral cards (p6); 3 Astrologers Proclaim (p8); tiles S6, N11-N12, F16-F18 (captioned F13-F15 in the guide), C5; Inferno Mission Book | B1: card tray, map insert, TM3, books | confirmed by photo (category) |
| `battlefield` | Battlefield board (p9); 50 Adventure cards (p3); 10 Positive + 10 Negative Morale cards (pp7-8); Initiative token (p9); 10 obstacle tokens (p10); Battlefield Rulebook; 2 Battlefield Player's Aids | B1: SEQ-D board; BF-OT tray; cards: place unknown; books on top | board and tray confirmed by photo; cards unknown |
| `stronghold` | Stronghold faction kit; 20 Spell Scroll cards (p10); 8 neutral cards (p5); Time (11), Attack (8), Corrosion (6), Subterranean Gate (6), Quicksand (12) tokens (pp15-17); tiles S7, F19-F21, N13, U1-U7; Stronghold Mission Book | B2: sealed Stronghold pack, punchboards, tile piles, trays 1-2, books | confirmed by photo (category); tokens unpunched |
| `conflux` | Conflux faction kit; 8 Summoned Unit cards (p11); 8 neutral cards (p5); Time (6), Summon (8), Monolith (12), Fire Wall (2) tokens (pp16-18); tiles S8, F22-F24, N14-N21; Conflux Mission Book | B2: sealed Conflux pack, loose cards, punchboards, tile piles, trays 1-2, books | confirmed by photo (category); tokens unpunched |
| `cove` | Cove faction kit; 4 War Machine cards (p10); 7 neutral cards (p5); Time (14), Weakness (6), Clone (4), Whirlpool (3) tokens (pp15-17); tiles S9, F25-F27, N22, W1-W7; HotA leaflet; Cove Mission Book | B2: sealed Cove pack, punchboards, tile piles, trays 1-2, books | confirmed by photo (category); tokens unpunched |
| `sg-regular` | 12 extra Hero cards (pp21-24); 20 Pandora cards (p15); 10 Random Town cards (p17); 18 War Machine cards (p18); 13 neutral cards (p7); 8 Astrologers Proclaim (p14); Landmine (12), Force Field (4), Time (5), Weakness (5), Attack (5) tokens (pp19-21); tiles #F11-#F13, #N4-#N11, #C2-#C5; second Combat Board (p26); plastic tokens and map elements (p31); Additional Content Mission Book; Location leaflet; Unit leaflets | B2: two 'Regular Stretch Goals' sealed packs, punchboards, bags, tile piles, trays 1-2, books | confirmed by photo (category) |
| `sg-crystal` | 34 models: 10 war machines, 10 ships, 8 elementals, Satyr, Leprechaun, Fangarm, Steel Golem, Random Town, Temple of the Sea (pp3-4) | B2: trays 1-2 (codes W1-W5, G1-G8, G10, G11; ships not coded) | confirmed by photo (cavity) |
| `naval-battles` | 2 neoprene Combat Boards (Mission Book p2; the content guide p7 says 1), 50 Creature Bank cards, 32 Empowered Ability cards, 24 Creature Bank location tiles, 10 Empowered + 9 Stack tokens, 4 Attack dice | - | unknown - ownership unresolved |

## 7. Put-away checklist

**Box 1** - bottom to top; this is the photographed removal sequence read backwards (confirmed by photo for the trays and boards, stated in inventory for the documents):

1. TM2 (large models) at the bottom, on the bottom panel
2. TM3 on the left + large-model section on the right
3. BF-OT obstacle tray on the left; card tray on the right
4. Battlefield Combat Board on the left
5. Standard Combat Board on the left
6. TM1
7. map/player insert with tiles, Town Boards, Hero cards and bags
8. books and aids on top

Before closing each tray: every coded cavity holds its model (section 3.3); Tower Town in `T10`, Necropolis Town in `N10` (they had been swapped once).

**Box 2** - bottom to top (stated in inventory):

1. tray 2
2. tray 1
3. punchboards, cubes, plastic tokens, sealed card packs
4. Town Boards, Hero cards, loose unit cards, tile piles
5. books, Introduction Scenario, leaflets, Player's Aids, Trays Guide

Tile rules from the inventory document: keep the three start tiles apart by town; keep three separate `IV-V` piles (normal, underground, water) and two `VI-VII` piles (underground, water); the piles must add up to 51.

## 8. Printed box contents checked against the official content guides

### B1

All countable lines agree with the sum of the six Box 1 content guides.

| Printed on the box | Count | Detail |
|---|---:|---|
| Rulebook | 1 | - |
| Battlefield Rulebook | 1 | - |
| Mission Books | 5 | Core, Stretch Goals, Rampart, Fortress, Inferno |
| Tournament Book | 1 | - |
| Player's Aid sheets | 7 | - |
| Battlefield Player's Aids | 2 | - |
| Map Tiles | 56 | Start I x7, Far II-III x28, Near IV-V x15, Center VI-VII x6 |
| Town Boards | 7 | - |
| Town Models | 8 | - |
| Hero Models | 14 | - |
| Unit Models | 64 | - |
| Plastic Tokens | 90 | - |
| Map Elements | 10 | - |
| Round Tracker | 1 | - |
| Battlefield Combat Board | 1 | - |
| Double-sided Hero Cards | 14 | - |
| Various cards | 661 | - |
| Various tokens | 260 | - |
| Acrylic cubes | 220 | - |
| Custom dice | 8 | - |

* 260 tokens only add up when the Battlefield Initiative token (1) and the 10 Battlefield obstacles are counted as tokens.
* 8 town models = the 7 in the Tower + Stretch Goals guide p27 (six towns + Dragon Utopia) + the Inferno town (Inferno guide p20).
* 64 unit models = 49 faction units + 15 neutral units by the Trays Guide. The 21 Castle/Dungeon/Necropolis unit models are pictured in NO content guide (Core guide p36 lists only the 6 hero models) - a documentation gap, not a missing component.
* The printed list does not mention the Standard Combat Board, the Astrologers Answer booklet or the Trays Guide, which the Core content guide (pp30, 33) and the owner's audit list.

### B2

Most lines agree with the five Box 2 content guides; five lines cannot be reconciled.

| Printed on the box | Count | Detail |
|---|---:|---|
| Mission Books | 4 | Stronghold, Conflux, Cove, Additional Content |
| Player's Aid sheets | 5 | - |
| Introduction Scenario | 1 | - |
| Location leaflet | 1 | - |
| Unit leaflets | 10 | - |
| HotA leaflet | 1 | - |
| Map Tiles | 51 | - |
| Town Boards | 3 | - |
| Town Models | 5 | - |
| Hero Models | 7 | - |
| Unit & Machine Models | 53 | - |
| Plastic Tokens | 32 | - |
| Plastic Markers | 20 | - |
| Map Elements | 31 | - |
| Combat Board | 1 | - |
| Double-sided Hero Cards | 18 | - |
| Various cards | 405 | - |
| Various tokens | 322 | - |
| Acrylic cubes | 90 | - |

Lines that do not reconcile:

| Box line | Sum in the content guides | Note |
|---|---|---|
| Various tokens 322 | 304 | Stronghold 101 + Conflux 86 + Cove 86 + SG Regular 31. The skill also records that no category breakdown of the 322 exists. |
| Unit leaflets 10 | 7 | SG Regular guide pp29-30 lists seven (Castle, Necropolis, Dungeon, Rampart, Fortress, Inferno, Tower). The owner's audit says 10 are physically present. |
| Player's Aid sheets 5 | 4 | One each in the Stronghold, Conflux, Cove and SG Regular guides. |
| HotA leaflet 1 | 2 | The same leaflet is listed in both the Cove guide (p21) and the SG Regular guide (p28). |
| Plastic Markers 20 | not listed | Only the 5 Negative Morale models are left unassigned after the other lines are matched; what the 20 markers are is not stated in any guide. |
| Introduction Scenario 1 | 0 | The booklet appears in no content guide. |

## 9. Gaps - what is still unknown, and the smallest way to close each

| Box | Gap | Why it matters | Smallest fix |
|---|---|---|---|
| B1 | Contents of the four card-tray compartments B1-CT-C01..C04 | every setup step that needs a deck (11-13, 15, 17, 20) can only say 'card tray' | one top-down photo of the filled tray in the white-cap-below orientation |
| B1 | Which well of the map/player insert holds which tile pile, the Town Boards and the Hero cards | steps 3, 6, 7 | one top-down photo of the filled insert |
| B1 | Identifier, contents and place of every token/cube/dice bag | steps 5, 8-10, 16, 19, 22 | label bags BG01..; photo of each bag's contents next to its label |
| B1 | Storage place of the Round Tracker | step 19 | photo |
| B1 | Original stacking of books and aids on top; final repack photographs | permanent layer numbers (B1-Lx) cannot be assigned | photograph each layer during the next repack |
| B1 | Identity of the illustrated bottom panel (SEQ-H) | put-away order | photo of the panel |
| B1 | Physical split of the large-model tray assembly at SEQ-F | tray order TM3 / TM2 | lid-off photo |
| B1 | Where the Battlefield cards (70) are kept | Battlefield setup | photo |
| B2 | No removal sequence and no fixed orientation | only a four-layer scheme exists | photograph each layer while unpacking once |
| B2 | Which well holds which of the seven tile piles | map setup for Stronghold, Conflux, Cove, Additional Content | one photo of the tile insert |
| B2 | Contents of the five sealed packs, in particular the split between Regular Stretch Goals Deck 1/2 and 2/2 | every Box 2 deck pull | open the packs; photo of each sub-deck's top card |
| B2 | Four punchboards unpunched: token identities, counts and final bags | the box list says 322 tokens, the content guides add up to 304 | photo of both sides of each sheet before punching |
| B2 | The '20 Plastic Markers' of the box list are not identified | inventory completeness | photo of the bags with plastic pieces |
| B2 | Unit leaflets: 10 in the box list and audit, 7 in the content guide | which three are extra (most likely Stronghold, Conflux, Cove - not stated anywhere) | photo of the ten leaflets |
| B2 | Physical front/back pairing of the 18 Hero cards | the skill's first-photo list does not fit the pairing printed in the content guides (see REVIEW.md S-06) | photo of both sides of the two Conflux and two Cove faction cards |
| - | Naval Battles ownership | decides whether the app's Naval Battles content is 'owned' | look for the Naval Battles Mission Book or a neoprene Combat Board |

## 10. Where Pavel's own records disagree with each other or with the official guides

| # | Item | Record A | Record B | What we suggest |
|---:|---|---|---|---|
| 1 | Box 2 unit cards | Inventory document: 30 = '21 frakčních + 9 neutrálních' (21 faction + 9 neutral). | Audit / skill: 21 faction + 8 Conflux Summoned Unit cards + 1 alternate Manticores. | Use the audit wording. The eight elemental cards are Summoned Units (Conflux guide p11), not Neutral Unit cards. |
| 2 | Box 2 documents | Inventory document lists 'Content Guides' among the Box 2 papers. | Audit: '10 physical Unit leaflets; no separate official second-wave Content Guide PDF is currently published'. | The second half is out of date: all five second-wave content guide PDFs are published (sources.json). Whether paper content guides are in the box needs a look. |
| 3 | Paralyze/Defense plastic tokens | Audit: 8 **yellow** tokens ('žluté štítové žetony'). | SG Regular content guide p31 prints 'Color: black' under the Paralyze/Defense tokens (and under the Retaliation tokens). | Counts agree (8 / 10 / 14); only the colour differs. Keep the owner's photo-based colour and treat the guide's colour line as doubtful (REVIEW.md D-15). |
| 4 | Neutral Gold deck in Box 1 | Skill (2026-08-09): Gold deck identified by a visible **Behemoths** card. | Content guides: the only neutral Behemoths card belongs to Stronghold (guide p5), i.e. Box 2, whose pack the audit calls sealed. | Unresolved. Either the card was misread or Box 2 neutral cards were already merged. Needs a look at the Gold deck. |
| 5 | Box 2 hero cards | Skill table of 'visible sides' lists Tarnum (Wizard) + Luna and Casmetra + Zilare, and no Erdamon, Monere, Cassiopeia or Jeremy. | Content guides print Tarnum/Luna as the two faces of one Conflux card and Casmetra/Zilare as the two faces of one Cove card. | Unresolved; a photo of both sides of the four cards settles it. The covered Battle Mage name can only be **Dessa** if the set matches the guide (SG Regular p21). |
| 6 | Tower Town cavity | Official Box 1 Trays Guide p2: cavity `T10` in the picture, no `T10` line in the legend. | Skill: 'T10 Tower Town', photo-confirmed. | No conflict - the skill fills the publisher's omission correctly. |
| 7 | Packing order of Box 1 | Inventory document: all miniature trays in the bottom layer. | Photographed sequence: tray TM1 lies directly under the map/player insert, above both combat boards. | Follow the photographed sequence. |

## 11. What the app should do with this

* Ship `box-mapping.json` and `trays.json` as the storage data set; show the confidence label next to every location and never hide an 'unknown'.
* Let Pavel edit locations in the app (a 'my storage' layer on top of the bundled data), because nine of the sixteen gaps close with a single photo or a look into the box.
* For other users of the public app the Pavel-specific layer is only a default profile ('two all-in boxes'); the official tray codes are valid for everyone who owns the same trays.

