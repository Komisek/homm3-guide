## 5. Part C - Review of the skill

Scope: `skill/SKILL.md`, the eleven files in `skill/references/`, and the two inventory documents in `data/inventory/` (PDF and DOCX, same content). Line numbers refer to the files as they were on 2026-12-30. Nothing in the skill repository was changed; every fix below is a proposal.

Overall: the skill is careful and mostly right. It is a procedure-and-inventory skill - it says how to find and cite a rule rather than restating rules - so its rule content is small and we found no wrong rule statement in it. The findings are: one record that is out of date, a few records that contradict each other or the official guides, and durable knowledge that is missing (the official disagreements of Part A and the caption slips of Part B).

#### S-01 The authority order does not say what to do when the core booklets disagree

* **Severity:** Medium. **Kind:** ambiguous.
* **Skill today** (`SKILL.md`, document-authority list): "3. Current official Core Rulebook, Introduction Scenario / Supplement, and Battlefield Rulebook as applicable."
* **Problem:** the Core Rulebook (printed 2022) and the Introduction Scenario (2024) state several general rules differently (R-01, R-04, R-05, R-13), and in one case the Introduction Scenario and Astrologers Answer (2023) disagree (R-03). Level 3 puts the two books side by side, and level 1 always lets the FAQ booklet win, even against a newer book.
* **Sources:** see R-01 to R-05 for pages.
* **Resolution:** keep the order, add a tie rule.
* **Proposed wording:** "3. Current official Core Rulebook, Introduction Scenario and Battlefield Rulebook as applicable. Where two of them state a general rule differently, prefer the newer printing (Introduction Scenario, 2024, over Core Rulebook, 2022) unless the passage is marked tutorial-only, and record the difference in `edge-cases.md`. If a level-1 FAQ entry and a newer book disagree, say so, apply the FAQ entry as the default and keep the case open."

#### S-02 Known official disagreements are not recorded anywhere in the skill

* **Severity:** Medium. **Kind:** missing.
* **Skill today** (`references/edge-cases.md`): one open case, EC-2026-001, and "No resolved edge cases have been recorded yet."
* **Problem:** the skill can find these answers at run time, but nothing durable tells it that the Rulebook wording is superseded in five places (paralysis, ignore-retaliation, Effect Obstacles, AI-hero Experience, solo retreat) or that round 1 pays no income. A session that opens only the Rulebook will answer wrongly.
* **Sources:** `astrologers-answer` p3, p6, p7, p10; `intro-scenario` p19, p22, p24, p25; `rulebook` p9, p12, p26, p27, p30, p32.
* **Resolution:** add the entries proposed under R-01 to R-08, R-18, R-19, R-22, R-24 and R-34 (eight resolved; five open: R-03, R-18, R-19, R-24, R-34).
* **Proposed wording:** as given in each of those findings.

#### S-03 "No second-wave Content Guide PDF is published" is out of date

* **Severity:** Medium. **Kind:** outdated; the skill contradicts itself.
* **Skill today** (`references/inventory-audit-2026-08-29.md`, Box 2 documents): "10 physical Unit leaflets; no separate official second-wave Content Guide PDF is currently published".
* **Against it:** `references/sources.md`: "Official second-wave Content Guides, added to the downloads page by 2026-11-01"; `official-source-registry.md` lists all six with hashes. Our own check on 2026-12-30 found all six files online (HTTP 200).
* **Resolution:** the audit line was true on 2026-08-29 and is not any more.
* **Proposed wording:** "10 physical Unit leaflets. (When this audit was made no second-wave Content Guide PDF existed; six were published by 2026-11-01 - see `official-source-registry.md`. They list 7 Unit leaflets, 4 Player's Aids and 304 cardboard tokens for the Box 2 products, against 10, 5 and 322 on the box.)"

#### S-04 The dice note blames the captions; the picture has the colours swapped

* **Severity:** Low. **Kind:** imprecise.
* **Skill today** (`learned-notes.md`, 2026-08-29 note; similar in `inventory-audit-2026-08-29.md`, `owned-content.md`, `setup-manifests.md` and the registry): "Its p. 9 illustration swaps the gray/yellow Resource and Treasure die captions and p. 16 repeats the impossible 'gray Resource die'"; Gate 4: "the color captions in the Introduction Scenario p. 9 illustration are reversed."
* **Problem:** on p9 the grey dice are drawn with resource faces and the yellow dice with treasure faces, so the captions fit the drawn faces and p16 fits the picture. The booklet is consistent with itself and differs from the Rulebook (p3) and the Core guide (p34) in the colour of the dice it draws (finding D-16). The practical advice in the skill - go by the faces - is right.
* **Proposed wording:** see D-16. Drop the word "impossible".

#### S-05 "Gold - Behemoths" cannot be a Box 1 neutral card

* **Severity:** Medium. **Kind:** wrong or unverified identification.
* **Skill today** (`learned-notes.md` 2026-08-09; also `owned-content.md` card-back locator and `storage-map.md`, two places): "Bronze with Zombies visible, Silver with Dendroids, Gold with Behemoths, and Azure/blue with Hydras".
* **Sources:** `cg-core` p8-10 and `cg-tower-sg` p5-6 and `cg-inferno` p6 list the Gold neutral cards of Box 1: Archangels, Black Dragons, Champions, Diamond Golems, Dread Knights, Enchanters, Ghost Dragons, Gold Golems, Manticores, Trolls; Nagas, Unicorns, Wyverns; Arch Devils, Efreet. The only neutral Behemoths card is in `cg-stronghold` p5 - a Box 2 product whose card pack the audit records as sealed. Zombies (Bronze, `cg-core` p8), Dendroids (Silver) and Hydras (Azure, both `cg-tower-sg` p6) are consistent.
* **Resolution:** unresolved without a look at the deck. Either the card was misread on the photo, or Stronghold neutral cards had already been mixed into the Box 1 decks.
* **Proposed wording:** "Gold - top card to be re-read (no neutral Behemoths card exists in the first-wave guides; it belongs to Stronghold, guide p. 5)". Identify the tier by the star colour only.

#### S-06 The Box 2 Hero-card table does not fit the card pairs printed in the guides

* **Severity:** Medium. **Kind:** contradiction between the skill's record and the official guides; one misfiled Hero; one gap that can be closed.
* **Skill today** (`owned-content.md`, "Box 2 Hero cards confirmed from the visible sides"): "The first photographs below showed one side of all 18"; rows "Tower | Cyra - Wizard; Tarnum - Wizard", "Cove | Casmetra - Navigator; Astra - Navigator; Zilare - Navigator", "Conflux | Luna - Elementalist; Ciele - Elementalist", and "one additional Battle Mage whose name is covered and unreadable".
* **Sources:** the guides print each card as a front followed by a picture captioned "REVERSE": `cg-stronghold` p18 Crag Hack / Yog and Shiva / Gundula; `cg-conflux` p18 Erdamon / Monere and Tarnum (Wizard) / Luna; `cg-cove` p17 Cassiopeia / Jeremy and Casmetra / Zilare; `cg-sg-regular` p21-24 Tarnum (Barbarian) / Dessa, Pasis / Ciele, Valeska / Ingham, Moandor / Septienna, Lorelei / Sephinroth, Torosar / Cyra, Ivor / Melodia, Gerwulf / Merist, Octavia / Ash, Miriam / Astra, Tarnum (Knight) / Tarnum (Ranger), Tarnum (Beastmaster) / Tarnum (Overlord). That is 18 cards and 36 faces - the totals of the skill are right.
* **Problems**
  1. If the guides show the physical pairs, a photo of one side of all 18 cards cannot show both Tarnum (Wizard) and Luna, nor both Casmetra and Zilare, and it must show one face each of the Erdamon / Monere and Cassiopeia / Jeremy cards, which the table lacks. Either the physical cards are paired differently from the guide (for example each Might hero with a Magic hero), or the first-photo list is not what its heading says.
  2. "Tarnum - Wizard" is filed under Tower. The card pictured in `cg-conflux` p18 has the Conflux frame and is captioned "Conflux Hero"; only its class line reads Wizard.
  3. The covered Battle Mage: the guides show exactly two Stronghold Battle Mages for Box 2 - Gundula (`cg-stronghold` p18) and Dessa (`cg-sg-regular` p21). If Pavel's set matches the guides, the covered name is Dessa.
* **Resolution:** one photo of both sides of the two Conflux and the two Cove faction cards settles point 1; until then the pairing in `data/heroes.json` is marked `pairing_verified_on_physical_card: false`.
* **Proposed wording:** move Tarnum (Wizard) to the Conflux row with the note "class Wizard, Conflux frame (Conflux guide p. 18)"; replace the covered-name sentence by "the covered Battle Mage is Dessa if the set matches the Stretch Goals Regular guide p. 21 (not yet read from the card)"; add under the table: "The official guides print the 18 cards as these front/reverse pairs: ... - check against the physical cards before relying on which two Heroes share a card."

#### S-07 Tile-ID caveats are missing

* **Severity:** Medium (wrong tile in a setup). **Kind:** missing.
* **Skill today** (`official-source-registry.md`): two "Known publisher-document caveat" paragraphs (Inferno miniature total; Introduction Scenario dice). The audit lists Box 2 tile groups by back and count, with IDs only for the Elemental tiles.
* **Sources:** D-01 (Inferno Far tiles are F16-F18, captions say F13-F15), D-02 (Conflux Starting tile is S8, caption says S5), D-05 ("#F11-#F13" are Far tiles, captions say Near), D-07 (Stretch Goals Regular miniatures 69, header 67), D-09.
* **Resolution:** add the caveats; the skill's own gate rule "verify ... by face ID" already protects a careful user.
* **Proposed wording:** the caveat lines given under D-01, D-02, D-05, D-07.

#### S-08 Naval Battles component line takes one side of an official disagreement

* **Severity:** Low. **Kind:** incomplete.
* **Skill today** (`inventory-audit-2026-08-29.md`): "two double-sided neoprene Combat Boards, 50 Creature Bank Unit cards, 32 Empowered Ability cards, 24 Creature Bank tokens, 10 Empowered Ability tokens, 9 Stack tokens, and 4 Attack dice".
* **Sources:** all numbers match `cg-naval` p3-9 except the boards: the guide (p7) lists 1 Combat board, `mb-naval` p2 lists 2 (D-10).
* **Proposed wording:** see D-10.

#### S-09 Two different packing orders for Box 1

* **Severity:** Low. **Kind:** internal inconsistency.
* **Skill today:** `inventory-audit-2026-08-29.md`: "Recommended high-level packed order from bottom to top: 1. molded miniature trays and large models; 2. card tray, cubes, dice, resources, and token bags; 3. Town Boards, Hero Cards, map tiles, Combat Boards ...". `storage-map.md` (photographed sequence): "`SEQ-B` | `TM1`, the official small-unit/Hero tray, beneath the map/player insert" and then the Combat Boards, the obstacle tray, `TM3` and `TM2` below it.
* **Problem:** in the photographed order tray TM1 lies near the top, above both Combat Boards and the card tray; in the recommended order all miniature trays are at the bottom. The inventory document says the same as the audit ("MINIATURY -> KOMPONENTY -> DESKY/MAPY -> DOKUMENTY"). A reader cannot tell which one describes the box.
* **Resolution:** the photographed sequence is evidence; the other is a suggestion. BOX-MAPPING.md follows the photographed one.
* **Proposed wording (audit):** add "This order is a suggestion. The sequence actually photographed on 2026-08-09 differs: TM1 sits directly under the map/player insert, above both Combat Boards (see `storage-map.md`, SEQ-A to SEQ-H)."

#### S-10 The inventory document still differs from the audit in two lines

* **Severity:** Low. **Kind:** inconsistency between `data/inventory/Heroes_III_inventar_a_mapa_krabic.docx` (and PDF) and the skill.
* **Document today:** Box 2 unit cards "CELKEM | 30 | 21 frakčních + 9 neutrálních" (rows: Elementálové 8, Neutrální 1 Manticore); Box 2 documents include "Content Guides".
* **Skill today:** "21 faction Unit cards ...; 8 Conflux Summoned Unit cards ...; 1 optional alternate Manticores card from Additional Content that replaces the Core version" - this matches `cg-conflux` p11 (Summoned Units, 8 cards) and `cg-sg-regular` p8 (alternate Manticores, a Dungeon faction card).
* **Problem:** the eight elemental cards are Summoned Units, not Neutral Units, and the Manticores card is a faction card. "Content Guides" as a Box 2 paper item is not in the box list or the audit (which lists Unit leaflets).
* **Proposed wording (document):** "CELKEM | 30 | 21 frakčních + 8 vyvolaných jednotek (Conflux) + 1 alternativní karta Manticores"; replace "Content Guides" by "Unit leaflets ×10" or state what was meant.

#### S-11 Counts match, colour does not: Paralyze/Defense tokens

* **Severity:** Low. **Kind:** incomplete.
* **Skill today** (audit): "8 yellow double-sided Paralyze/Defense plastic tokens ... These 32 physically counted pieces exactly match the official Additional Content component list".
* **Sources:** `cg-sg-regular` p31 - 8 Paralyze/Defense, 6 + 4 Wound and 14 Retaliation tokens (32); its colour line for the Paralyze/Defense tokens reads "black" (D-15).
* **Proposed wording:** see D-15.

#### S-12 Local archive: five files are not the published files

* **Severity:** Low. **Kind:** the archive in `data/official/` does not match the registry it belongs to.
* **Skill today** (`official-source-registry.md`): hashes for all 29 files; "SHA-256 is the byte-level baseline" (`HoMM3-official-EN-baseline.md`).
* **Evidence:** our SHA-256 of the files in `data/official/` equals the registry for 24 of 29. The local Stronghold, Conflux, Cove, Naval Battles and Stretch Goals Crystal Content Guides hash differently (`data/sources.json`, fields `sha256_local_archive` and `local_archive_matches_registry`). The published files hashed in-stream on 2026-12-30 equal the registry, and the text layers of local and published copies are identical, so the local copies were most likely re-saved or re-compressed. The folder also holds `.gz` and split `.gz.part-NN` copies of some files.
* **Resolution:** no rule impact. For a clean baseline replace the five local files by the published ones.
* **Proposed wording (baseline file):** "Five local second-wave Content Guide copies are not byte-identical to the registered hashes (re-saved copies, same text)."

#### S-13 Scenario requirements across products are not recorded

* **Severity:** Low to Medium. **Kind:** missing.
* **Skill today** (`modes.md`): a mode matrix for the second-wave books and the four-player boundary; "Always open the relevant Mission Book before teaching one of these modules."
* **Missing facts** (all [X]): `mb-sg` Rust Dragons (p30) is playable only with the Fortress expansion and Faerie Dragons (p33) only with Rampart. `mb-sg2` Inferno campaign: scenarios 1 and 2 need Rampart and Inferno (p25, p31), scenario 3 Conflux and Inferno (p36). `mb-conflux` scenario 4 has an option that needs the Tower expansion (p42). `mb-stronghold` Gathering the Legion (p23) uses Legion artifacts of which two come from the Rampart and Fortress boxes. None of the first-wave or second-wave faction books prints a "required products" line; all need the Core Game for common decks, dice, Walls and Gate, AI cards and other factions' tiles.
* **Resolution:** Pavel owns all the products involved (Naval Battles aside), so nothing blocks him; the facts are still worth one table.
* **Proposed wording:** add to `modes.md` a table "Scenarios that name another expansion" with the six lines above, or point to the scenario data produced by this analysis.

#### S-14 Battlefield: the skill names the modes but not the changed combat rules

* **Severity:** Low. **Kind:** missing.
* **Skill today** (`modes.md`): the three Battlefield routes with round counts and templates.
* **Sources:** R-34, R-35.
* **Proposed wording:** the sentence given under R-35, plus the open case of R-34.

#### S-15 Small wording points

* **Severity:** Low.
* **Points**
  * `setup-manifests.md`: "Necropolis Bronze: Skeleton, Zombies, Wraiths" - the card reads "Skeletons" (`cg-core` p14 picture; `intro-scenario` p9, p12). Proposed: "Skeletons".
  * `edge-cases.md` EC-2026-001: "The literal text places the option at the start of the Round, before the normal Turn draw sequence." True, and the consequence is worth adding: before that draw nobody holds a hand (R-36).
  * `owned-content.md`: "Visible unit-card stacks identify Haspids, Behemoths, Phoenixes, and Manticores." Correct for Box 2 (Cove, Stronghold, Conflux faction cards and the alternate Manticores); add "(faction Unit cards)" so that it is not read together with the neutral "Gold - Behemoths" note (S-05).
  * `learned-notes.md` 2026-08-09: the tier grouping is cited from the publisher's blog and "the community unit database"; the Rulebook itself gives it (p26 unit card, p28 unit costs; `intro-scenario` p8: 3 Bronze, 2 Silver, 2 Gold units per faction). Proposed: cite the Rulebook first.

## 6. What we checked in the skill and found correct

Each line was compared with the official page named. [X] = text, [V] = picture.

| Skill statement | Where | Checked against | Result |
|---|---|---|---|
| In-game priority "cards already in play -> Unit cards -> Town Boards -> Mission Books -> Rulebook" | `SKILL.md`, `guided-play.md`, `edge-cases.md` | `astrologers-answer` p3 [X] | correct |
| Alliance activation order (teams alternate; inner order free each round) | `modes.md` | `astrologers-answer` p3 [X] | correct |
| First-wave four-player scenarios are Alliance 2v2; first-wave Clash is for 2-3 players | `modes.md` | all 31 first-wave scenarios in `data/scenarios/` (Core 8, Stretch Goals 10, Rampart 5, Fortress 5, Inferno 3) [X] | correct |
| `Emerald Isles` 4-player free-for-all; `Crimson and Clover` 2-4; `Ascension` fixed 2v2 under Clash; `Realm of Chaos` shared AI objective | `modes.md` | `mb-sg2` p11-21 [X] | correct |
| Second-wave matrix (Stronghold, Conflux, Cove, Naval Battles, Additional Content) | `modes.md` | `mb-stronghold`, `mb-conflux`, `mb-cove`, `mb-naval`, `mb-sg2` [X] | correct |
| Battlefield Adventure 9 / 13 / 16 rounds; Skirmish Short / Medium / Large | `modes.md` | `battlefield-rulebook` p6, p10 [X] | correct |
| "Cove does not itself define Naval Combat" | `modes.md` | `mb-cove` whole book [X] | correct |
| Introduction Scenario manifest: tiles S1, S2, F4, F5, F7, F8, N1, N2; income 10 / 2 / 1; resources 15 / 4 / 1; three Bronze units; both 9-card decks; Necropolis starts; Normal difficulty; forced final Combat after round 8 | `setup-manifests.md` | `intro-scenario` p6-10, p20, p23 [X]; `data/heroes.json` (Mutare, Tamika) [V] | correct |
| Tutorial-only deviations (all nine cards drawn in round 1; scripted Harpies and Halberdiers; Treasure die not rolled once; Astrologers card may be redrawn) | `setup-manifests.md` | `intro-scenario` p11-19 [X] | correct |
| Box 1 Hero roster: 14 cards, 28 faces, names per faction | `owned-content.md` | `cg-core` p27, `cg-tower-sg` p19-20, `cg-rampart` p14, `cg-fortress` p15, `cg-inferno` p15 [V] | all 28 names match |
| Box 2: 18 Hero cards = 36 faces | `owned-content.md`, audit | four guides [V] | totals correct (pairing: S-06) |
| Red-back ledger: 54 Ability, 63 Artifact, 84 Specialty, 99 Spell, 53 Statistics, 20 Empowered = 373, with every card name and count | `box1-red-back-inventory.md` | five Content Guides, compared card by card by script [X] | correct, no difference |
| "Mirth is a Spell", "plain Sorcery is an Ability card", "exactly one Arrow Tower card" | `sources.md`, `owned-content.md` | `cg-rampart` p6, `cg-core` p3, p20 [X] | correct |
| Box 1 printed contents (661 cards, 260 tokens, 220 cubes, 8 dice, 56 tiles 7 / 28 / 15 / 6, 14 Hero cards, 7 Town boards) | `owned-content.md`, audit | sums of the six first-wave guides [X] | every countable line agrees |
| Box 2 tiles: 51 = 3 + 12 + 10 + 10 + 10 + 3 + 3; Elemental tiles N14-N21 | audit | `cg-stronghold`, `cg-conflux`, `cg-cove`, `cg-sg-regular` [X, V] | correct |
| Box 2 creature-format cards: 21 faction + 8 Summoned + 1 alternate Manticores | audit | `cg-stronghold` p7, `cg-conflux` p8, p11, `cg-cove` p8, `cg-sg-regular` p8 [X] | correct |
| Dice: 2 red Attack, 3 yellow Resource, 3 grey Treasure | audit, `owned-content.md` | `rulebook` p3, `cg-core` p34 [V] | correct |
| Battlefield obstacles: 1 five-hex, 1 four-hex, 2 three-hex, 2 two-hex, 2 one-hex, 2 Fire Wall; separate Initiative token | `sources.md`, `storage-map.md` | `cg-battlefield` [X] | correct |
| Tray codes, including "T10 Tower Town" and "F1 Gnolls in two cavities" | `storage-map.md` | `trays-b1` p1-2 [V] | correct (the guide's legend lacks T10, D-13) |
| Inferno miniatures: header 9, items 10 | registry | `cg-inferno` p20 [V] | correct |
| Registry: 29 English files, 15 Czech companions, URLs, page counts, "version 1.0" on every non-tray file | `official-source-registry.md` | HEAD request per URL on 2026-12-30 (44 x HTTP 200); `pdfinfo` page counts; version lines in the text layers [X] | correct; the download page itself answers 403 to scripts |
| Aliases: Astrologers Answer = Designers' Commentary; Introduction Scenario = Rulebook Supplement; Additional Content Mission Book = SG2 | registry, `modes.md` | covers and file names [X] | correct |
| Tier grouping Bronze / Silver / Gold / Azure and "Dendroids is a Silver Neutral Unit, Hydras is an Azure Neutral Unit, Zombies is a Bronze Neutral Unit" | `sources.md` | `cg-core` p8, `cg-tower-sg` p6 [V] | correct |
| Community rewrite and fan Mission Book are labelled unofficial | `SKILL.md`, `sources.md` | - | sound practice; their URLs were not re-checked by us |

Not checked: the photo references (`image-...`, `15765` ...) - the photographs are not part of the inputs; the community sources' versions and hashes; the Czech companions' content.
