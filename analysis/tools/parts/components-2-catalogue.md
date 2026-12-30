## 4. Catalogue per product

One table per Content Guide, in the order of the guide. "Count" is the number printed after "IN TOTAL" in the heading; where the captions add up differently, both numbers are shown. "Items" lists the captions under the heading; a caption without "(xN)" counts as one piece. Reverse-side pictures are left out. Double-sided cards and tokens are listed once.

How to read a line: `ABILITY CARD | card | 30 | 63x88 | Offense x2; ... | pp3-4` means the Core guide shows the Ability cards on pages 3-4, says there are 30 of them, 63 x 88 mm, and captions two copies of "Offense".

{{CATALOGUE}}

## 5. Map-tile registry

All 107 large map tiles of the nine products that contain tiles, by the ID printed on the tile face. IDs are what scenario setups refer to ("Place S1, N1 ..."), so the app needs this table to tell the player which pile a tile comes from.

* **Shape and backs** (Rulebook p18): a tile is a cluster of 7 hexagonal fields. The back shows the tile type as a Roman-numeral range: Starting **I**, Far **II-III**, Near **IV-V**, Center **VI-VII**. Sea and Subterranean tiles have their own backs (Cove guide p20, Stronghold guide p21, SG Regular guide pp24-26).
* **"#" prefix.** Tiles from the two Stretch Goals sets carry a "#" in front of the ID (for example #F4). No official text explains the sign; it simply keeps the Stretch Goals numbering apart from the retail numbering (F4 and #F4 are different tiles).
* **Elemental tiles** (Conflux N14-N21) are Near tiles with an element (Fire, Water, Air, Earth - two each; Conflux guide pp20-21, Conflux Mission Book p4).
* Size of every tile: 113.5 x 109 mm (as printed in all guides).

{{TILE_REGISTRY}}

Known problems with tile IDs in the guides (details in section 8): the Inferno guide captions its three Far tiles F13-F15 although the tiles themselves read F16-F18; the Conflux guide captions its Starting tile S5 although the tile reads S8; the SG Regular guide captions #F11-#F13 as "Near" tiles. The registry above uses the ID printed on the tile.

Naval Battles adds 24 small **Creature Bank location tiles** (37.8 x 43.6 mm, guide p8) which are placed on map fields; they are not map tiles and have no ID. Twelve names, two copies each: Imp Cache, Crypt, Shipwreck, Dragon Fly Hive, Medusa Stores, Dwarven Treasury (back II-III) and Griffin Conservatory, Derelict Ship, Pyramid, Naga Bank, Cyclops Stockpile, Dragon Utopia (back IV-V).

## 6. Trays (plastic inserts)

The official Trays Guides show five moulded miniature trays and print a code for every cavity; the 132 coded cavities are in `data/trays.json` and tabulated in `BOX-MAPPING.md` (sections 3.3 and 4).

| Tray (our id) | Guide, page | Coded cavities | Holds |
|---|---|---:|---|
| `B1-TM1` | Box 1 Trays Guide p1 | 42 | 27 small units and the 12 hero models of Castle, Dungeon, Necropolis, Tower, Rampart, Fortress; neutral Rogues, Sharpshooters, Enchanters; uncoded cavities with small red, yellow and black pieces |
| `B1-TM2` | Box 1 Trays Guide p2, upper picture | 16 | large models: Griffins, Champions, Manticores, Black Dragon, Dread Knights, Ghost Dragons, Titans, Unicorns, Gold Dragons, Basilisks, Gorgons, Wyverns, Hydras, Crystal Dragons, Azure Dragon, Rust Dragons |
| `B1-TM3` | Box 1 Trays Guide p2, lower picture | 28 | the 7 Inferno units and 2 heroes; 7 town models (Castle, Dungeon, Necropolis, Tower, Rampart, Fortress, Inferno) and the Dragon Utopia; Archangels, Pegasi; 9 neutral units; uncoded cavities with small yellow pieces |
| `B2-T1` | Box 2 Trays Guide p1 | 28 | 14 small units and 5 hero models of Stronghold, Conflux, Cove; First Aid Tent, Ammo Cart; 7 second-wave neutral units; uncoded cavities with map-element models and ships |
| `B2-T2` | Box 2 Trays Guide p2 | 18 | 7 large units (Wolf Raiders, Thunderbirds, Behemoths, Phoenixes, Ayssids, Nix, Haspids); Stronghold Hero II; 3 town models; Ballista, Catapult, Cannon; Fangarm, Tarnum hero, Random Town, Temple of the Sea; a cavity marked '*' for a campaign-follower gift miniature |

* **Code scheme** (printed): a letter for the faction or group (C Castle, D Dungeon, N Necropolis, T Tower, R Rampart, F Fortress, I Inferno, U neutral and first-wave Stretch Goals, S Stronghold, X Conflux, V Cove, W War Machines, G second-wave Stretch Goals) and a number: 1-7 the seven units in level order, 8 and 9 the two hero models, 10 the town model.
* **Model colours** seen in the tray pictures (our observation): Castle blue, Dungeon purple, Necropolis grey, Tower white, Rampart light green, Fortress dark green, Inferno red, neutral yellow.
* **Publisher slips**: the Box 1 guide p2 draws a cavity T10 (the Tower town model) but its legend has no T10 line; the F1 "Gnolls" legend line is printed twice on p1 (`REVIEW.md` D-13).
* The guides say **which model goes into which cavity**, not how trays are stacked in the box and not where cards, tiles and tokens go. Those answers come only from Pavel's own records.

## 7. Box contents lists checked against the guides

Pavel's two boxes print a contents list. `BOX-MAPPING.md` section 8 compares both lists line by line with the sums of the Content Guides. Summary:

| Box | Result | Lines that agree | Lines that do not |
|---|---|---|---|
| B1 "All of Erathia in one place!" | every countable line agrees | 661 cards (641 + 20 AI cards), 260 tokens (with the 11 Battlefield pieces), 220 cubes, 8 dice, 56 map tiles (7 / 28 / 15 / 6 by back), 14 Hero cards, 7 Town boards, 8 town models, 14 hero models, 90 plastic tokens, 10 map elements | none; but the 21 Castle / Dungeon / Necropolis unit models are pictured in **no** Content Guide (the Core guide p36 shows only the 6 hero models), so "64 unit models" can only be checked against the Trays Guide |
| B2 "Even more of Erathia in the second box!" | most lines agree | 405 cards, 51 map tiles, 90 cubes, 18 Hero cards, 3 Town boards, 5 town models, 7 hero models, 53 unit and machine models, 32 plastic tokens, 31 map elements, 1 Combat board | tokens: the box prints 322, the guides add up to 304 (Stronghold 101 + Conflux 86 + Cove 86 + SG Regular 31); unit leaflets 10 vs 7; Player's Aids 5 vs 4; "20 Plastic Markers" matches no guide line; the Introduction Scenario booklet is in no guide; the HotA leaflet appears in two guides |

These differences are documentation questions (the guides and the box print disagree with each other); the audit of 2026-08-29 declared both boxes complete.

## 8. Slips in the Content Guides

Nine captions or totals in the guides contradict the picture next to them. They matter for the app because tile IDs and counts come from these pages. The same list is in `components.json` -> `publisher_caption_issues`; `REVIEW.md` Part B gives them finding ids (D-01 ... D-09).

{{CAPTION_ISSUES}}

Further slips noticed while reading (spelling as printed): "Pit Lor" for Pit Lord, "Earh" Elemental, "Whirpool", "Balista", "Cyclop", "lazur" as a colour name, "Champion" / "Skeleton" in captions where the cards read "Champions" / "Skeletons", "Lord Haart - Estates Iness" for the level I Specialty card. The app uses the name printed on the component, not the caption.
