## 7. Rules reference with full-text search

### 7.1 Principles

* [decision] Every text is **our own summary**, written separately in Czech and in English. No rulebook passage is copied. A short quote appears only where the exact official words are the point (for example to show a contradiction); it is stored in its own field, shown in quotation marks with the source, and kept in the source language.
* **Every entry has at least one citation**: document id + page. Entries without a citation fail the content check (section 16).
* **One entry, one idea.** Articles are short; long topics are split and linked.
* **Disagreements are visible.** An entry whose rule is affected by a REVIEW finding carries a banner: "Official texts differ" (R-01, R-02, R-03, R-04, R-18, R-19, R-22, R-24, R-34), "Not defined by the publisher" (R-27, R-28, R-32, R-36, R-37 and the R-41 points) or "Clarified later" (R-05 to R-17). The banner opens the comparison and the table's stored ruling.

### 7.2 Topic tree

[design] The tree follows how the game is played, not how the books are ordered. Source data in brackets.

| Group | Articles (examples) | Data |
|---|---|---|
| A. Start here | what the game is, modes (Clash, Co-op, Campaign, Alliance), how to read a card, how to read a tile | `rules-core.json` modes; COMPONENTS.md section 9 |
| B. Setup | the 22 steps, starting deck of 9 cards, difficulty and Starting Bonus, who starts (R-21) | `rules-core.json` setup_steps, difficulty |
| C. Rounds and turns | round types and income (R-05), turn, town actions, Movement Points, Morale, timed events | rounds, turn |
| D. Heroes | Main Hero, levels and what each gives, Experience, Specialty cards (R-04), Secondary Hero (R-18) | heroes, level_effects |
| E. Cards | deck, hand, discard and reshuffle, Search, Remove, effect types (Instant, Activation, Map, Ongoing), Expert effects, Spells and the Mage Guild, Artifacts, Ability and Statistic cards, Permanent cards, Schools of Magic (R-33) | cards; expansion `rules_sections` |
| F. Resources | Gold, Building Materials, Valuables; Resource and Treasure die results; Trade Table; Trading Post (R-17) | resources, trade_table |
| G. Town | Town Board, buildings and costs per faction, building, recruiting, reinforcing, defending, capturing | town; `town-buildings.json` |
| H. Map | tile types and backs, discovering and placing tiles, entering and visiting fields (R-11), flags, the location list | map, locations; `map-tiles.json` |
| I. Units | card anatomy, Ground / Flying / Ranged, tiers, Few and Pack, Neutral Units (R-12) | units; `units.json` |
| J. Combat | the articles of section 6.5 | combat; `rules-intro-scenario.json` |
| K. Solo and campaigns | AI Hero, AI cards, campaign rules, carrying a deck between scenarios, difficulty in campaigns (R-28) | solo_ai; `scenarios/*.json` rules_sections |
| L. Co-op and Alliance | shared goals; teams, turn order (R-23), exchange (R-22) | `rules_sections` |
| M. Expansion modules | War Machines (R-25), Events, Empowered Statistics, Summon and Summoned Units (R-24), Random Town and Town cards (R-26), Subterranean tiles and Gates, Monoliths, Time tokens (R-27), Spell Scrolls, Quicksand, Attack / Corrosion / Weakness / Clone / Force Field tokens, Elemental tiles and damage, Sea tiles, Ships, Whirlpools (R-31), Pandora's Box cards, Land Mine, Advanced Settings (Chaos cards, Gold Pool, Draft Start, Neutral Army), Naval Combat, Creature Banks, Stack tokens, Empowered Ability | `scenarios/<book>.json` -> `rules_sections`, `map_locations`, `tables` |
| N. Battlefield | Adventure, Skirmish, Battlefield in regular games; differences from Core combat (R-34, R-35) | `rules-battlefield.json` |
| O. Tournament | format, map building, Victory Points, additional rules (R-36, R-37), scenario creator | `rules-tournament.json` |
| P. Optional rules | the 14 optional rules of the Rulebook with their effect on difficulty | `rules-core.json` optional_rules |

### 7.3 Full-text search (Czech + English)

[design]

* **What is indexed**: reference articles, FAQ entries, open rulings, glossary terms, symbols, units, Heroes, buildings, locations, scenarios, components, storage places. Each hit shows its type, title, a snippet and the source chip.
* **Both languages are always searched.** A Czech query finds entries through their Czech text and through the glossary pair (searching "odvetný útok", or just "odvet", finds the entries about Retaliation even in English mode). Hits in the current content language rank first.
* **Normalisation**: lower case; diacritics folded ("útok" = "utok"); prefix matching, because Czech inflects ("jednotky", "jednotek" both match "jednot"); no stemming library.
* **Synonyms and aliases** come from data: the 176 Czech-English term pairs of `glossary.json`, and an alias list for things the publisher names in two ways (D-19; for example "Astrologers Answer" = "Designer's Commentary", "Introduction Scenario" = "Rulebook Supplement", "Additional Content" = "SG2" = "Stretch Goals Regular", "Stack token" = "Stacked Unit token", "Subterrain" = "Subterranean", "Wolf Raiders" = "Wolf Riders").
* **Ids are searchable**: "F16", "#F11", "R-05", "AA-p06-02", "T10" (tray cavity) jump straight to the item.
* **Filters**: content type; owned products only; language of the hit.
* **Ranking**: exact title > alias or glossary term > heading > body; an entry with an "official texts differ" banner is never ranked below its plain twin.
* **Empty result**: suggests the glossary and shows "not found in the app - this does not mean the rules are silent".
* **Technology**: a local index built on first launch from the bundled content (section 15.3). No network.

### 7.4 Glossary

176 verified Czech-English pairs from the Czech and English Rulebook (`glossary.json`; categories: components, locations, unit names, flow, combat, cards, units, heroes, town, modes, resources, factions). Each term links to its article. **Gap:** expansion terms have no verified Czech form yet because only the Czech Rulebook was read (R-40); until the other Czech companions are read, such terms are shown in English with a "Czech term not verified" mark rather than with an invented translation.

### 7.5 Citations and links to official documents

[decision] The app bundles no PDF and no page image. It stores, per document, the public URL on Archon Studio's site (`data/sources.json`: 29 English documents, 15 of them with a Czech companion; all 44 URLs answered HTTP 200 on 2026-12-30).

* Citation chip format: short title + page, for example "Rulebook p30", "Astrologers Answer p6", "Cove MB p13".
* Deep link: `<url>#page=<n>`. Printed page numbers equal PDF page numbers in all 29 English books, so the chip number is the number to jump to.
* Czech companions: the user chooses per tap "English" or "Czech" PDF. Page alignment between the Czech and English files is verified only roughly for the Rulebook (148 of the 176 glossary terms first appear on the same page in both); for the other 14 Czech files it is unchecked. Until checked, Czech links open the same page number with the note "page may differ slightly".
* The Sources screen (SCR-25) lists every document with title, product, pages, version as printed ("1.0 ENG"), both URLs and the downloads page `https://archon-studio.com/downloads/heroes-iii`.
* Community links (rules rewrite, wiki) may be listed in a separate "Unofficial - further reading" block. They were not verified in this analysis and are never used as citations.
* Link health is checked by a local script before each release (section 16), not by the app.

### 7.6 Reference lists built from data

| List | Shows | Data and its limits |
|---|---|---|
| Units (SCR-11) | name, faction or "Neutral", tier, type, Attack, Defense, HP, Initiative, costs, ability in our words, copies, product, source page; our own card diagram | `units.json`: 198 cards. One side only for faction units (Few); ability symbols not recorded; 15 values on 13 cards flagged uncertain; Czech summaries not yet written |
| Heroes (SCR-12) | name, class, faction, Might or Magic, the four statistics, starting Ability card, Specialty name, Magic Arrow copies in the starting deck, product | `heroes.json`: 64 faces on 32 cards; the pairing of faces on physical cards is not verified for Box 2 (S-06) |
| Towns (SCR-13) | per faction: building names and costs (Gold / Building Materials / Valuables), what each building is for in general terms | `town-buildings.json`: 10 boards, 70 tiles. Building effects are not legible in the sources (gap). Income tracks (8 spaces each): read with certainty on the Stronghold, Conflux and Cove boards (Gold 10-45 in steps of 5, Building Materials 0-14 in steps of 2, Valuables 0-7), the same as a best reading on Tower, Rampart, Fortress and Inferno, not legible on the three Core boards |
| Locations (SCR-14) | name, category (visitable, revisitable, flaggable ...), effect in our words, product | `rules-core.json` (26 Core locations); `map_locations` of each Mission Book; same name with different rules is kept apart by product (R-30) |
| Symbols (SCR-10) | our own icon + meaning for card, unit and map symbols | `rules-core.json` symbols_legend; COMPONENTS.md section 10 |
| Map tiles | ID, type, back, product, box; caption warnings | `map-tiles.json`: 107 tiles; what is printed on each tile is not recorded (gap) |

## 8. FAQ and edge cases

### 8.1 Sources of entries

| Source | Entries | How used |
|---|---:|---|
| Astrologers Answer (designers' FAQ booklet, 2023) | 104 | each question and answer summarised in our words (`faq-astrologers-answer.json`), tagged by how it relates to the Rulebook: restates 22, clarifies 21, adds 22, not covered by the Rulebook 34, changes 3, conflicts 2 |
| Introduction Scenario (2024) | 94 | clarifications of Core rules (`rules-intro-scenario.json`): clarifies 51, adds 30, restates 7, conflicts 5, tutorial-only change 1. Shown as FAQ entries where they add something; the 13 tutorial-only deviations are shown only inside the tutorial |
| REVIEW.md findings | 42 + 22 | rule findings R-01 to R-42 become "ruling" entries; document findings that affect play (wrong tile captions, dice colours) become "watch out" entries |
| Per-book issue logs | 604 | not shown as a list; the relevant ones appear on the scenario or module page as "not defined by the publisher" |
| The skill's edge case EC-2026-001 (Tournament mulligan) | 1 | covered by R-36, written from the official text |
| Pavel's learned notes | - | private. They feed the "how to recognise" hints of the storage helper and Pavel's own table notes; whether any of it ships in the public build is Pavel's call [open] |

### 8.2 Entry format

[design] Question (CZ/EN) - short answer (CZ/EN, our words) - status - sources - optional comparison table - related entries.

Status values:

| Status | Meaning | Example |
|---|---|---|
| `official` | one official text answers it, nothing contradicts | Fire Wall can be entered (R-06) |
| `official-later-text` | a later official text changes or completes the Rulebook | paralysis (R-01), round 1 income (R-05) |
| `official-conflict` | official texts disagree and nothing ranks them | all units lost against Neutral Units (R-03) |
| `undefined` | no official text covers it | value of a Time token (R-27) |
| `scenario-slip` | a scenario page disagrees with itself | the R-38 lines |
| `our-reading` | our inference, marked as such | Whirlpools with two tokens (R-31) |

### 8.3 Table rulings

[design] For every `official-conflict` and `undefined` entry the app offers the documented readings as options (for example R-03: "to own Town or Settlement" / "back to the previous field" / the combination proposed in REVIEW.md), pre-selects the default proposed in REVIEW.md, and stores the table's choice. The choice is shown wherever the rule appears in the guided flows, always labelled "table ruling - not official". A "rulings of this table" list can be exported as plain text for a tournament or a new group.

The app never adds a ruling of its own and never presents a table ruling, a community answer or our reading as official.

## 9. Mission and scenario browser

### 9.1 What can be chosen

72 entries (`data/scenario-index.json`): 61 Mission Book scenarios, the Introduction Scenario, 3 Tournament scenarios, 7 Battlefield modes.

{{BOOK_TABLE}}

Campaigns (solo; scenarios are played in order and carry the deck over):

{{CAMPAIGN_TABLE}}

The full list of the 61 scenarios with mode, players, length, pages and requirements is Appendix A.

### 9.2 List and filters

[design] Filters: number of players (1 / 2 / 3 / 4); mode (Clash, Cooperative, Campaign, Alliance, Solo, Tournament, Battlefield, Tutorial); length in rounds; factions wanted; "only what I can play with my products". Sort by book, length or title. A scenario that needs a product the user does not own stays visible with the missing product named.

"Expansions needed" has three levels, kept apart in the data because the books are vague here:

| Level | Meaning | Field |
|---|---|---|
| stated | the book says so in words (8 scenarios, for example Rust Dragons needs Fortress, `mb-sg` p30) | `products_stated_in_text` |
| derived | Core + the book's own product + the products of the tile IDs the setup names - our inference, a lower bound | `products_required_derived` |
| pool | products whose tiles are only part of a random pool; without them the pool is smaller | `products_of_tile_pools` |

No Mission Book prints a complete "required products" line (S-13); the app says so on the scenario page instead of pretending to know.

### 9.3 Scenario page

| Block | Content | Notes |
|---|---|---|
| Header | title, book, pages (chip opens the PDF page), mode, players, length, campaign position | as extracted |
| Needs | products (three levels above), factions and Heroes fixed by the scenario, special components | owned-products check |
| Setup summary | map tiles (IDs and pools), starting resources, income, buildings, units, difficulty or bonus, AI setup | numbers as data; "not printed" where the book is silent |
| Goal | victory and loss conditions in our words | short quote only if the wording is disputed |
| Special rules | additional rules of the scenario in our words; overrides of Core rules marked (R-39) | |
| Timed events | round or trigger + instruction in our words | hidden behind "reveal" in campaigns (spoilers); story text is never reproduced |
| Known slips | the R-38 line(s) for this scenario and the points from its issue log | labelled "the official text is inconsistent here" |
| Buttons | "Set up this scenario" (section 4), "Open the official page" | |

The map layout is described in words (tile list, which tiles start face up, where Heroes stand) and by a simple own diagram where we draw one; the official layout picture is not reproduced - the page chip opens it in the PDF.

### 9.4 Campaign progress

[rules] Campaign scenarios are linked: the deck of Might and Magic and other things carry over as each book's campaign rules say (`mb-core` p18-19; `mb-stronghold` p14-16; `mb-conflux` p16-18; `mb-cove` p13-15; `mb-sg2` p22-24; data field `campaign_carry_over`). [design] The app keeps, per campaign: scenarios finished, the result, the chosen difficulty (R-28), the Hero used (Hero change between scenarios: R-29), free-text notes for what the book says to keep. It does not store the deck card by card unless the player types it in.

### 9.5 Battlefield and Tournament pages

* **Battlefield** (SCR-18): the three Adventure sizes (9, 13 or 16 rounds, then one big Combat), the three Skirmish sizes, and "Battlefield in regular games", each with setup facts, the changed combat rules (6.6) and the open points (R-34, R-35). Source: `rules-battlefield.json` (7 modes, 12 tables).
* **Tournament** (SCR-19): format rules, the Victory Point table (11 rows), the three scenarios (8, 11 and 14 rounds), the scenario creator, and the open points (R-36, R-37). Source: `rules-tournament.json`.
