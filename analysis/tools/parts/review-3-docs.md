## 4. Part B - Slips and inconsistencies in the publisher's documents

These findings are not rule conflicts. They are places where an official document contradicts its own picture, another official document or Pavel's box. They matter because the app takes tile IDs, counts and component names from these pages. The general rule we apply: **the physical component and the picture win over a caption; an itemised list wins over a printed subtotal.** Findings D-01 to D-09 are the nine caption or total slips of the Content Guides that are also stored in `data/components.json` -> `publisher_caption_issues`.

For every D finding the skill fix, unless stated otherwise, is one more line under "Known publisher-document caveat" in `skill/references/official-source-registry.md`. The skill has two such caveats today (Inferno miniatures, Introduction Scenario dice), so the wording model exists.

#### D-01 Inferno Far tiles are captioned F13-F15; the tiles show F16-F18

* **Severity:** High for setup (wrong tile pulled). **Basis:** [V] picture viewed, IDs legible on the tile art.
* **Sources:** `cg-inferno` p17 - captions "Inferno Far Tile (F13)", "(F14)", "(F15)"; the three pictured tiles are marked F16, F17, F18. `cg-fortress` p17 - F13, F14, F15 are the Fortress Far tiles.
* **Resolution:** the ID printed on the tile wins. Inferno Far tiles are F16-F18.
* **Skill today:** no caveat. **Proposed caveat:** "Inferno Content Guide v1.0 p. 17 captions the three Inferno Far tiles F13-F15; the pictured tiles are F16-F18 (F13-F15 are Fortress, Fortress guide p. 17). Use the ID on the tile."

#### D-02 Conflux Starting tile is captioned S5; the tile shows S8

* **Severity:** High for setup. **Basis:** [V].
* **Sources:** `cg-conflux` p20 - caption "Conflux Starting Tile (S5)"; the pictured tile is marked S8. S5 is the Fortress Starting tile (`cg-fortress` p17).
* **Resolution:** Conflux Starting tile = S8.
* **Skill today:** the audit lists "start tiles by town: Conflux, Stronghold, Cove" without IDs. **Proposed caveat:** "Conflux Content Guide v1.0 p. 20 captions the Conflux Starting tile S5; the tile itself is S8 (S5 is Fortress)."

#### D-03 Conflux guide calls the Conflux Town board "Inferno"

* **Severity:** Low. **Basis:** [V].
* **Sources:** `cg-conflux` p19 - captions "Inferno Town Board (×1)" and "Inferno Town Board Tiles" under pictures of the Conflux board and tiles.
* **Resolution:** copy-paste slip; it is the Conflux board.
* **Skill today:** no caveat. **Proposed caveat:** one line, as above.

#### D-04 Cove tile N22 is captioned "Elemental Near Fire"

* **Severity:** Low. **Basis:** [V].
* **Sources:** `cg-cove` p19 - caption "Elemental Near Fire (N22)"; the picture shows an ordinary green Near tile with the IV-V back. The Elemental Near tiles are N14-N21 in the Conflux guide.
* **Resolution:** N22 is the Cove box's ordinary Near tile.
* **Skill today:** "8 Conflux Elemental Near tiles: Fire `N14-N15`, Water `N16-N17`, Air `N18-N19`, and Earth `N20-N21`" - correct and enough; a caveat line for N22 is optional.

#### D-05 Stretch Goals Regular: "#F11-#F13" are captioned as Near tiles

* **Severity:** Medium for setup. **Basis:** [V] back II-III and face ID viewed.
* **Sources:** `cg-sg-regular` p24 - captions "Stretch Goals Near Tile (#F11)", "(#F12)", "(#F13)"; the tiles carry the II-III back and F numbers.
* **Resolution:** they are Far tiles. Tile IDs written with "#" (the Stretch Goals sets) are a separate series: "#F11" is not "F11" (a Rampart Far tile, `cg-rampart`), and "#F13" is not "F13" (Fortress).
* **Skill today:** no caveat. **Proposed caveat:** one line, as above.

#### D-06 Stretch Goals Regular guide shows the "Stronghold Mission Book"

* **Severity:** Low. **Basis:** [V].
* **Sources:** `cg-sg-regular` p27 - the BOOK section pictures and names the Stronghold Mission Book. The set's book is the Additional Content Mission Book (file name "SG2").
* **Resolution:** picture and caption reused from the Stronghold guide.
* **Skill today:** "`HoMM-SG2-Mission-Book` is the official filename/landing-page label for the book whose printed title is **Additional Content Mission Book**." - correct. Optional caveat line.

#### D-07 Stretch Goals Regular: miniatures "IN TOTAL: 67", the captions add up to 69

* **Severity:** Medium (inventory). **Basis:** [X] arithmetic on the captions; [V].
* **Sources:** `cg-sg-regular` p31 - header 67; captions 1+4+5+4+3+3+6+4+4+3+6+4+8+14 = 69. The itemised numbers agree with the Box 2 printed contents (31 map elements, 32 plastic tokens).
* **Resolution:** 69; the header is wrong.
* **Skill today:** no caveat. **Proposed caveat:** "Stretch Goals Regular Content Guide v1.0 p. 31 prints 'Miniatures in total 67'; its captions add up to 69, 31 map elements + 32 plastic tokens (both figures match the Box 2 list) + 1 hero model + 5 Negative Morale pieces."

#### D-08 Inferno: miniatures "IN TOTAL: 9", ten are pictured

* **Severity:** Medium (inventory). **Basis:** [V]; Trays Guide code I10.
* **Sources:** `cg-inferno` p20 - header 9; captions 2 heroes + 7 units + 1 town = 10. The Box 1 list needs 8 town models, which only works with the Inferno town counted.
* **Resolution:** 10.
* **Skill today:** "Inferno Content Guide v1.0 printed p. 20 says 'Miniatures in total 9,' while its own itemized lines show 2 Heroes + 7 Units + 1 Inferno Town = 10." - correct. No change.

#### D-09 Rampart unit cards: Centaurs without a count, Elves "×2"

* **Severity:** Low. **Basis:** [X] text layer; [V].
* **Sources:** `cg-rampart` p7 - seven different unit cards are pictured, header "IN TOTAL: 7"; the caption "Rampart - Centaurs" has no count and "Rampart - Elves" is printed "(×2)".
* **Resolution:** one copy of each, 7 cards.
* **Skill today:** no caveat. **Proposed caveat:** one line, as above.

#### D-10 Naval Battles: one Combat board or two

* **Severity:** Medium if the set is owned. **Basis:** [X].
* **Sources:** `cg-naval` p7 - "COMBAT BOARDS - in total: 1". `mb-naval` p2 - component list with 2 neoprene Combat boards. The guide also calls the 24 Creature Bank tokens "Location Tile" (p8).
* **Resolution:** unknown which is right; neither can be checked without the product. Pavel's ownership of Naval Battles is itself unresolved.
* **Skill today:** "two double-sided neoprene Combat Boards" (`inventory-audit-2026-08-29.md`, Naval paragraph). **Proposed wording:** "Combat Boards: 2 neoprene boards per the Mission Book p. 2, 1 per the Content Guide p. 7 - the official documents disagree."

#### D-11 Core guide pictures no Castle, Dungeon or Necropolis unit miniatures

* **Severity:** Low. **Basis:** [X] the guide's miniature pages; Box 1 Trays Guide.
* **Sources:** `cg-core` p36 shows only the 6 hero models. The 21 unit models of the three Core factions appear in no Content Guide; they are named only in `trays-b1` (codes C1-C7, D1-D7, N1-N7). The Box 1 line "64 Unit Models" can therefore be checked only against the Trays Guide.
* **Resolution:** take the names from the Trays Guide.
* **Skill today:** uses the tray codes (`storage-map.md`) - correct. No change.

#### D-12 Box 2 printed contents against the Content Guides

* **Severity:** Medium (inventory completeness). **Basis:** [X] sums from `data/components.json`; box list as recorded in the skill.
* **Sources:** Box 2 print (via `owned-content.md`): 322 various tokens, 10 Unit leaflets, 5 Player's Aid sheets, 20 Plastic Markers, 1 Introduction Scenario, 1 HotA leaflet. Guides: cardboard tokens 101 + 86 + 86 + 31 = 304 (Stronghold, Conflux, Cove, Stretch Goals Regular); 7 Unit leaflets (`cg-sg-regular` p29-30: one per first-wave faction); 4 Player's Aids; no line that matches "20 Plastic Markers"; the Introduction Scenario booklet is in no guide; the HotA leaflet is in two guides (`cg-cove` p21, `cg-sg-regular` p28).
* **Resolution:** open. The differences are between two official lists; the audit of 2026-08-29 accepted the box as complete. Three extra leaflets and one extra Player's Aid would fit "one per second-wave faction", but no document says so.
* **Skill today:** "The 322-token figure is the official printed all-in-box aggregate; no verified category subledger exists yet." **Proposed addition:** "The Content Guides add up to 304 cardboard tokens (Stronghold 101, Conflux 86, Cove 86, Stretch Goals Regular 31) and list 7 Unit leaflets and 4 Player's Aids; the box prints 322, 10 and 5."

#### D-13 Box 1 Trays Guide: cavity T10 has no legend line; F1 is listed twice

* **Severity:** Low. **Basis:** [V] both pages.
* **Sources:** `trays-b1` p2 - the lower tray diagram marks a cavity T10; the legend has 27 lines for 28 marked cavities and no T10. p1 - the legend line F1 "Gnolls" is printed twice (the tray has two F1 cavities).
* **Resolution:** T10 is the Tower town model (the code scheme uses 10 for town models; the neighbours are town models).
* **Skill today:** "`T10` Tower Town" and "Fortress `F1` Gnolls in two cavities" - both correct. No change.

#### D-14 Spelling slips in captions

* **Severity:** Low. **Basis:** [X] text layers.
* **Sources:** "Pit Lor" (Inferno), "Earh" Elemental (Conflux), "Whirpool" (Cove), "Balista", "Cyclop" (Stronghold), "lazur" as a colour, "Champion" / "Skeleton" where the cards read "Champions" / "Skeletons", "Lord Haart - Estates Iness" (`cg-tower-sg` p8), unclosed brackets in "(#S1" (`cg-tower-sg` p22) and "(F19" (`cg-stronghold` p20). On cards visible in the guides: "Retalation Attack" (Medusas), "its gains +3" (Black Dragons) - readings from small pictures.
* **Resolution:** the app uses the name printed on the component.
* **Skill today:** "Necropolis Bronze: Skeleton, Zombies, Wraiths" (`setup-manifests.md`) repeats the caption form; the card reads "Skeletons". **Proposed wording:** "Skeletons".

#### D-15 Paralyze/Defense plastic tokens: "Color: black" in the guide, yellow in Pavel's box

* **Severity:** Low. **Basis:** [X] guide text; owner's count as recorded in the skill.
* **Sources:** `cg-sg-regular` p31 - "Paralyze/Defense Tokens (×8)" with the colour line "black", same as the 14 Retaliation tokens. Audit: "8 yellow double-sided Paralyze/Defense plastic tokens".
* **Resolution:** counts agree (8 / 10 / 14 = 32); keep the owner's photo-based colour.
* **Skill today:** "These 32 physically counted pieces exactly match the official Additional Content component list". **Proposed addition:** "(counts match; the guide's colour line for the Paralyze/Defense tokens says black, Pavel's are yellow)".

#### D-16 Introduction Scenario draws the dice in swapped colours

* **Severity:** Medium (first game). **Basis:** [V] `intro-scenario` p9, `rulebook` p3 and `cg-core` p34 viewed side by side; [X] p16 text.
* **Sources:** `rulebook` p3 and `cg-core` p34 - Resource dice are yellow (faces with resource piles), Treasure dice grey. `intro-scenario` p9 - the picture shows grey dice with resource faces captioned "Resource Dice" and yellow dice with treasure faces captioned "Treasure Dice"; p16 tells the player to roll a "gray Resource" die. Inside the booklet picture, captions and text agree with each other; it is the colour of the drawn dice that differs from the other two books.
* **Resolution:** identify a die by its faces, not its colour. Pavel's dice are 3 yellow Resource and 3 grey Treasure (photo-confirmed in the skill).
* **Skill today:** "Its p. 9 illustration swaps the gray/yellow Resource and Treasure captions and p. 16 repeats the impossible 'gray Resource die'". **Proposed wording:** "On p. 9 the booklet pictures the Resource-faced dice in grey and the Treasure-faced dice in yellow (captions follow the faces), and p. 16 says 'gray Resource die'; the Core Rulebook p. 3, the Core Content Guide p. 34 and Pavel's dice have yellow Resource and grey Treasure dice. Go by the faces."

#### D-17 Wrong page references

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-stronghold` p2 - the contents put "New Elements" on p3; the chapter starts on p4. `mb-cove` p4 - new map locations "on page 34"; the chapter is on p35-37 (the contents say 35). `mb-naval` p6 - guards "shown below"; the list is on p7-9. `astrologers-answer` p3 - the Settlement answer cites Rulebook p19; the rule is on p24-25. `mb-fortress` p3 - Timed events cited on Rulebook p9; the paragraph is at the top of p10. All other tables of contents and cross-references in the ten Mission Books were checked and are correct.
* **Resolution:** the app's deep links use the corrected pages.
* **Skill today:** "Never invent page numbers." No change needed.

#### D-18 Introductions that announce things the book does not contain

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-rampart` p2, `mb-fortress` p2, `mb-inferno` p2 - "a new scenario" (singular); the books hold 5, 5 and 3 scenarios. The same pages and `mb-conflux` p2, `mb-cove` p2 promise "optional rules for the Core Game", but no section is labelled optional. `mb-naval` p2 announces "a new type of tiles"; the box has none.
* **Resolution:** ignore; the app lists what is actually in each book.
* **Skill today:** silent. No change needed.

#### D-19 One thing, two names

* **Severity:** Low (search and glossary). **Basis:** [X].
* **Sources and pairs:** "Astrologers Answer" (cover) / "Designer's Commentary" (`cg-core` p33, download page); "Introduction Scenario" (cover) / "Rulebook Supplement" (file name); "Additional Content Mission Book" (cover) / "SG2" (file name); "Wolf Raiders" (`mb-stronghold` p17, p22, cards) / "Wolf Riders" (p27) / "Wolf Rider" (miniature caption); "Stack token" (`mb-naval` p5-6) / "Stacked Unit token" (p2); "Empowered Statistic card" / "Empowered Statistics card" (`mb-inferno` p2-3); Subterranean Gate "token" (`mb-sg2` p4) / "model" (p3); Monolith "model" / "token" (`mb-sg2` p5, p20); "Creature Bank token" (`mb-naval`) / "Location Tile" (`cg-naval` p8); "Town cards" (`mb-sg2` p6) / "Random Town cards" (guide); "Dragon Slayer" / "The Dragon Slayer" (`mb-sg` p2, p28); "Gates & Walls card" + "Arrow Tower" (`cg-core` p18, p20) / "3 Wall, 1 Gate, 1 Arrow Tower" (`rulebook` p4); "Subterrain" (guide captions) / "Subterranean" (books).
* **Resolution:** the app's glossary stores both forms as aliases so that search finds either.
* **Skill today:** aliases for the three booklets are recorded in the registry - correct. **Proposed addition to the registry or `learned-notes.md`:** the component aliases above.

#### D-20 Mission-book component lists that do not match the rules or the guides

* **Severity:** Low to Medium. **Basis:** [X].
* **Sources:** `mb-sg2` p6 explains Ship models, but its component list (p3) has none; the 10 Ship miniatures are in `cg-sg-crystal` p3. `mb-conflux` p3 gives "12 Monolith tokens" without a split; `cg-conflux` p17 shows 6 Two-way, 3 One-way Entrance and 3 One-way Exit. `mb-naval` p2 - 50 Creature Bank Unit cards for 48 guard slots. `mb-stronghold` p14 refers to Empowered Statistics cards that are not in its box. `mb-core` p2 prints no component list at all; `mb-core` p19 names AI card types without a deck list (the 20 AI cards are pictured in `cg-core` p7).
* **Resolution:** for "what is in the box" the Content Guides are the reference; `data/components.json` follows them.
* **Skill today:** "Content Guides are authoritative for published component identity/count, not automatically for gameplay timing." - correct. No change needed.

#### D-21 Same unit, different card: neutral and faction versions

* **Severity:** Info (data modelling). **Basis:** [V] readings of card pictures by the transcription pass; see `data/units.json`.
* **Sources:** the neutral and the faction card of a unit differ in type or tier - Gremlins (neutral: ranged; Tower: ground, recruit cost 0), Titans (neutral: azure, ranged; Tower: gold, ground), Gold Dragons (neutral: azure; Rampart: gold), Hydras (neutral: azure; Fortress: gold), Phoenixes (neutral: azure; Conflux: gold). The alternate Manticores card of the Additional Content set (4/1/7/8, cost 12) differs from the Core Dungeon Manticores (5/1/6/7, cost 10). Inferno City Hall costs 13 gold where other factions pay 10; Rampart has no Citadel tile.
* **Resolution:** not errors. The app keys units by product + deck + name, never by name alone.
* **Skill today:** "Do not choose only by the creature illustration." - correct. No change needed.

#### D-22 Player's Aid sheets cannot be read in any official PDF

* **Severity:** Low (gap). **Basis:** [V] embedded picture sizes checked.
* **Sources:** `cg-core` p34 shows the two sides of the Player's Aid as pictures about 150 x 210 pixels; `battlefield-rulebook` p3 and the second-wave guides show their aids equally small. `astrologers-answer` p3 cites the sheet for the round-1 income rule (R-05). The Rulebook's own "Player's Aid" page (p40) is readable and was used.
* **Resolution:** gap; a photo of Pavel's sheets would close it.
* **Skill today:** lists the sheets as components. **Proposed addition to the photo wish-list in `owned-content.md`:** "one readable photo of each side of a Core Player's Aid and a Battlefield Player's Aid (their text is not legible in the official PDFs)".
