# data/ - structured game data extracted in Phase 1

This folder holds the game data that could be taken out of the official Archon Studio books (English, all "Version: 1.0 ENG") and out of Pavel's own records, in a form the app's content pipeline can read. It is the evidence base for `../REVIEW.md`, `../COMPONENTS.md`, `../BOX-MAPPING.md` and `../APP-SPEC.md`.

**What this data is - and is not.** It is analysis data: facts (numbers, names, counts, page references) plus short working summaries in English. It is *not* finished app content. The app's Czech and English guide texts are still to be written in Phase 2 (`APP-SPEC.md` section 16); the summaries here are the starting notes for that, not the final wording. No artwork, card scans, photographs or PDF pages are stored here, and no official file was copied into this folder.

**Totals:** 25 JSON files, about 3.1 MB: 15 files in this folder and 10 Mission Book files in `scenarios/`.

---

## 1. Conventions used in every file

| Topic | Convention |
|---|---|
| Document ids | As in `sources.json`: `rulebook`, `intro-scenario`, `astrologers-answer`, `battlefield-rulebook`, `tournament-book`, `mb-core`, `mb-sg`, `mb-rampart`, `mb-fortress`, `mb-inferno`, `mb-stronghold`, `mb-conflux`, `mb-cove`, `mb-naval`, `mb-sg2`, `cg-core`, `cg-tower-sg`, `cg-rampart`, `cg-fortress`, `cg-inferno`, `cg-battlefield`, `cg-stronghold`, `cg-conflux`, `cg-cove`, `cg-naval`, `cg-sg-regular`, `cg-sg-crystal`, `trays-b1`, `trays-b2`. |
| Product ids | `core`, `tower-sg`, `rampart`, `fortress`, `inferno`, `battlefield`, `stronghold`, `conflux`, `cove`, `naval-battles`, `sg-regular`, `sg-crystal`. |
| Page numbers | Always the PDF page index. In every official book the printed page number equals the PDF page index (covers are unnumbered), so a citation can be opened as `<url>#page=<n>`. Fields are called `page`, `pages`, `pdf_page(s)`, or a `source` object `{doc, page}`. |
| Boxes | `B1` and `B2` are Pavel's two big boxes (`box-mapping.json`). The field `box` / `pavel_box` says in which of them a product is kept; `null` = not recorded as owned (Naval Battles). |
| `null` | "Not printed", "not legible" or "not recorded" - never zero. A neighbouring `note`, `reader_note`, `uncertain_fields` or `gaps` field says which. |
| Quotes | Fields named `quote`, `quote_2`, `*_as_printed`, `printed_*`, `caption*`, `title_printed` hold short text exactly as printed (used to show a contradiction, a misprint or a caption). Everything else is our own wording. |
| Spoilers | Campaign story instructions are flagged (`spoiler: true` on the item, or the word "spoiler" in the note). Story text itself is not reproduced. |
| Language | Texts are English. Czech exists only in `glossary.json` (terms verified in the official Czech Rulebook). `summary_cs` fields are present but `null`: Czech wording is Phase 2 work. |
| Finding ids | `R-nn` (rules), `D-nn` (publisher documents), `S-nn` (skill) refer to `../REVIEW.md`. Raw issue ids (`AA-ISS-nn`, `BF-ISS-nn`, `TB-ISS-nn`, `IS-ISS-nn`, `<BOOK>-Bnn`, `<BOOK>-S<n>-nn`) refer to `../REVIEW-ISSUE-LOG.md`, which is generated from the `issues` / `book_issues` lists in these files. |

### Extraction status labels

Each file states its status in its `_about` or `_meta` block. The three kinds are:

* **Directly extracted** - copied from the text layer or read from a picture: names, numbers, counts, costs, tile IDs, page numbers, captions, short quotes.
* **Our paraphrase / summary** - rules and effects re-told in our own words (`text`, `summary`, `statement`, `answer_summary`, `effect`, `key_points`, `summary_en`, `description`).
* **Our normalisation or inference** - ids, categories, groupings, cross-references, relation labels, derived product requirements, anything marked `inferred`, `derived`, `best reading` or `confidence`.

---

## 2. Overview

| File | Size | Main records | Status in one line | Completeness |
|---|---|---|---|---|
| `sources.json` | 42 KB | 29 documents, 15 Czech companions, 44 URLs | URLs and registry hashes copied from the skill's registry; HTTP checks are ours | Complete for the 29 English books; Czech files only URL-checked |
| `components.json` | 326 KB | 12 products, 260 sections, 1,755 entries | Extracted from the content-guide captions; categories are ours | Complete for the 12 content guides |
| `map-tiles.json` | 37 KB | 107 map tiles | Extracted (IDs, captions); kind/back normalised | Complete for IDs; field-by-field tile contents not transcribed |
| `units.json` | 225 KB | 198 unit-like cards, 30 card backs | Values read from pictures; ability summaries are paraphrases | All pictured cards; Pack side of faction units missing |
| `heroes.json` | 60 KB | 64 Hero faces on 32 cards | Read from pictures; affinity derived | Complete for the printed values; Specialty card effects missing |
| `town-buildings.json` | 83 KB | 10 Town boards, 70 building tiles | Names and costs read from pictures | Costs complete (2 tiles partly legible); building effects missing |
| `trays.json` | 26 KB | 5 trays, 132 cavities | Extracted from the two Trays Guides | Complete as printed; 11 cavities unlabelled in the guides |
| `box-mapping.json` | 52 KB | 2 boxes, 20 storage units, 33 component families | Summarised from Pavel's skill and inventory; not official | As far as the owner's records go; 16 gaps listed |
| `rules-core.json` | 49 KB | 22 setup steps, 26 locations, 14 optional rules, tables | Paraphrase + fact tables from the Rulebook | Structured digest of all chapters, not a sentence-by-sentence record |
| `rules-intro-scenario.json` | 206 KB | 24 setup steps, 33 scripted steps, 94 clarifications | Paraphrase; quotes marked | All 32 pages covered |
| `faq-astrologers-answer.json` | 189 KB | 104 questions and answers | Paraphrase; quotes marked | Every question on p3-p11 has one entry |
| `rules-battlefield.json` | 130 KB | 22 sections, 7 modes, 12 tables | Paraphrase + fact tables | All 16 pages covered |
| `rules-tournament.json` | 76 KB | 10 sections, 11 VP rows, 3 scenarios | Paraphrase + fact tables | All 12 pages covered |
| `scenarios/mb-*.json` | 1.4 MB | 10 books, 61 scenarios, 178 rules sections | Paraphrase + extracted setup facts | All pages read; story text deliberately left out |
| `scenario-index.json` | 98 KB | 72 playable entries | Generated; required products are inferred | Complete as an index; requirements are a lower bound |
| `glossary.json` | 35 KB | 176 Czech-English term pairs | Terms extracted; pairing is ours | Core Rulebook vocabulary only |

---

## 3. The files in detail

### 3.1 `sources.json` - documents and links

* **Contains:** every official English document used (4 rules books, 1 clarifications booklet, 10 Mission Books, 12 Content Guides, 2 Trays Guides), with its public URL on Archon's site, page count, printed version and copyright year, and the URL of the Czech companion file where one exists (15). Also the landing page, two other official links, twelve community links copied from the skill (labelled unofficial, not re-verified) and the two private inputs (skill, inventory).
* **Shape:** `documents[]`: `id, kind, title, product, language, url, file_name, pages, version_printed, copyright_year_printed, printed_page_equals_pdf_page, sha256_registry, sha256_local_archive, local_archive_matches_registry, http_check{date, method, status, content_length, last_modified, size_equals_local_archive}, czech_companion{url, language, sha256_registry, http_check, note}, note`.
* **Note on `product`:** it is one of the twelve product ids, except for three documents that belong to no single product: `intro` (Introduction Scenario booklet), `box-1` and `box-2` (the two Trays Guides, one per big box).
* **Status:** URLs and registry hashes are copied from `skill/references/official-source-registry.md`. HTTP status, sizes and dates come from our own HEAD requests on 2026-12-30 (all 44 file URLs answered 200). The landing page `https://archon-studio.com/downloads/heroes-iii` answered 403 to an automated client, so the link list on that page could not be re-read.
* **Completeness / caveats:** 24 of 29 local PDFs match the registry hash; five differ (`cg-stronghold`, `cg-conflux`, `cg-cove`, `cg-naval`, `cg-sg-crystal`) - see REVIEW.md S-12. Czech companions were not opened except the Czech Rulebook (for the glossary).

### 3.2 `components.json` - component catalogue

* **Contains:** every component line of the twelve Content Guides, grouped by product and by the guide's own sections, with counts, sizes, card-back groups and tile IDs.
* **Shape:** `products[]`: `id, name, wave, factions, pavel_box, source_file, pdf_pages, sections[]`; a section has `id, title_as_printed, category, printed_total, sum_of_listed_counts, totals_agree, size_mm, pdf_pages, items[]`; an item has `kind, caption, name, count, pdf_page, back_group, tile_id_as_printed, tile_id, colour, base_mm, size_mm, note`. Item `kind` is `item` (1,387 counted lines), `reverse_side` (358 captions of a picture's back) or `caption_without_count` (10). Top level also has `corrections[3]` (our reading where a caption is wrong) and `publisher_caption_issues[9]`.
* **Status:** names, counts, sizes and pages are extracted from the captions; categories, ids, `back_group` and `tile_id` are our normalisation. Page pictures were viewed to resolve every arithmetic mismatch.
* **Completeness / caveats:** section totals re-add in 258 of 260 sections; the two that do not are publisher slips (Inferno guide p20, Stretch Goals Regular guide p31 - REVIEW.md D-08, D-07). The Tournament Book and the Introduction Scenario have no content guide. Card texts are not part of this file.

### 3.3 `map-tiles.json` - map tile registry

* **Contains:** the 107 large map tiles by the ID printed on the tile, with product, type (Starting / Far / Near / Center / sea / subterranean), back and faction or group.
* **Shape:** `tiles[]`: `id, product, pavel_box, kind, back, faction_or_group_as_captioned, element, caption, id_as_captioned, caption_note, source{doc, page}`.
* **Status:** generated by `../tools/build_indexes.py` from `components.json`. Where a caption and the tile picture disagree the picture wins and `caption_note` says so (Inferno Far tiles are F16-F18, the Conflux Starting tile is S8; REVIEW.md D-01, D-02).
* **Completeness / caveats:** IDs starting with `#` are the Stretch Goals series and are different tiles from the same number without `#`. What is printed on each tile (locations per field) is **not** transcribed - gap.

### 3.4 `units.json` - unit cards

* **Contains:** 198 unit-like cards: 95 Neutral Units, 71 faction Units (10 factions x 7, plus the alternative Manticores card of the Stretch Goals box), 19 Creature Bank units, 9 War Machines, 4 summoned units; plus descriptions of 30 card backs.
* **Shape:** `units[]`: `id, name, kind, faction, product, box, tier, unit_type, side_shown, attack, defense, hp, initiative, recruit_cost, reinforce_cost, ability{present, summary_en, summary_cs, legible}, pack_side, copies, caption_as_printed, source, read_from, uncertain_fields, reader_note, other_values`.
* **Status:** statistics and costs were read from the card pictures in the Content Guides by two passes (reader and checker). `ability.summary_en` is a short description in our own words, never the card text.
* **Completeness / caveats:**
  * Faction Unit cards are double-sided (Few / Pack). The guides show one side only; `pack_side` is `null` on all 71 faction units - **gap, needs the physical cards**.
  * 15 values on 13 cards are flagged in `uncertain_fields`.
  * Ability summaries rest on very small print (first-wave pictures are 145 x 202 px). Treat them as a reading aid until checked against the cards. No ability *symbol* is recorded.
  * `summary_cs` is `null` everywhere.
  * A Neutral Unit card and a faction Unit card with the same name are different cards with different values.

### 3.5 `heroes.json` - Hero cards

* **Contains:** all 64 Hero faces on the 32 double-sided Hero cards: name, class, Attack / Defense / Power / Knowledge, starting Ability, Specialty name.
* **Shape:** `heroes[]`: `id, name, class, affinity, faction, product, box, attack, defense, power, knowledge, starting_ability, specialty, magic_arrow_copies_in_starting_deck, card, face, caption_as_printed, source, starting_deck_size_check, uncertain_fields`; `cards[]`: `card, product, box, faces, pairing_basis, pairing_verified_on_physical_card`.
* **Status:** values extracted from the pictures; `affinity` (Might / Magic) and the Magic Arrow count are derived (Rulebook p9); every face passes the 9-card starting-deck check (Rulebook p13).
* **Completeness / caveats:** which two faces share a card is taken from the guides and has not been checked on Pavel's cards; for two cards the owner's photo record disagrees (REVIEW.md S-06). The effects of the 252 Specialty cards are not transcribed. Six faces are named Tarnum and two Lord Haart, so ids include the class.

### 3.6 `town-buildings.json` - Town boards and building tiles

* **Contains:** the ten Town boards and their 70 Town Building tiles (7 per faction) with the three cost numbers (Gold / Building Materials / Valuables).
* **Shape:** `town_boards[]`: `faction, product, box, source, caption_as_printed, income_tracks{gold, building_materials, valuables, note}, building_tiles[]{name, slot, cost, badge_description, legible, uncertain_fields, reader_note}, text_printed_on_board, board_uncertain_fields`.
* **Status:** tile names and costs are extracted (68 tiles clear, 2 partly legible); `badge_description` and notes describe the picture in our words.
* **Completeness / caveats:**
  * **Building effects** printed on the boards are not legible in the guides and are not recorded - gap.
  * **Income tracks:** read with certainty on the Stronghold, Conflux and Cove boards (Gold 10-45 in steps of 5, Building Materials 0-14 in steps of 2, Valuables 0-7). On the Tower, Rampart, Fortress and Inferno boards the same sequence is a "best reading" from digit shapes. On the Castle, Necropolis and Dungeon boards the values are `null` (digits about 3 px tall).
  * The Mage Guild price printed on the board could not be read.

### 3.7 `trays.json` - miniature trays

* **Contains:** the five moulded miniature trays of the two Trays Guides and what each coded cavity holds (132 cavities).
* **Shape:** `trays[]`: `id, box, guide, page, position_on_page, skill_locator, cavities[]{code, content, kind, group, product, in_legend, models_in_cavity, note}, unlabelled[]`; `_meta.code_scheme` explains the letter codes (C Castle, D Dungeon, N Necropolis, T Tower, R Rampart, F Fortress, I Inferno, U neutral, S Stronghold, X Conflux, V Cove, W War Machines, G second-wave Stretch Goals).
* **Status:** codes and names as printed; `product` and `kind` assigned by us. The Box 2 guide is an image-only PDF and was read by eye.
* **Completeness / caveats:** 11 cavities carry no code in the guides (`unlabelled`). Two publisher slips are recorded in `_meta.publisher_issues` (a cavity T10 without a legend line; "F1: Gnolls" printed twice). The guides show positions, not which side of the box a tray faces.

### 3.8 `box-mapping.json` - Pavel's boxes

* **Contains:** the two big boxes, their storage units (trays, card trays, bags, document stacks), the place of each component family, a map from the 22 core setup steps to storage places, the put-away order and the list of gaps.
* **Shape:** `boxes[]`: `id, name, products, printed_contents, removal_sequence, simple_layers_bottom_to_top, storage_units[]{id, name, kind, contents, confidence, detail_level, source, compartments, position, note}`; `component_locations[]`: `family, products, box, storage_unit, locator, confidence, how_to_recognise, source, note`; `core_setup_step_map[]`: `step, title, take, from, confidence, rule_source`; `put_away_order`; `gaps[]`: `box, gap, why_it_matters, smallest_fix`.
* **Status:** summarised from the owner's skill and inventory document - **not official data**. Each record carries a confidence: `photo` (confirmed by a photo recorded in the skill or embedded in the inventory), `inventory` (stated without a photo of the exact place), `inferred` (our deduction), `unknown`.
* **Completeness / caveats:** storage units: 17 photo, 2 inventory, 1 unknown; component families: 27 photo, 3 inventory, 3 unknown (Battlefield cards, Round Tracker, Naval Battles components). A `photo` confidence confirms that a family is kept in that unit at the stated level of detail; it does not mean every piece was counted. Compartment-level positions are mostly unknown, and permanent layer numbers have not been assigned by the owner. The 16 gaps each name the smallest fix (usually one photograph).

### 3.9 `rules-core.json` - Core Rulebook digest

* **Contains:** the rules needed for the guided flows: 4 game modes, the 22 setup steps (each with the kit to fetch), round types and turn structure, Heroes and the level table, card rules, resources and dice results, Town rules, map and the 26 core locations, unit rules and tier table, Combat (setup, the 8-step round order, experience, Quick Combat), solo/AI rules, 14 optional rules, difficulty and the Field Difficulty table, trade table, symbol legend.
* **Shape:** an object with one key per topic (`modes, setup_steps, rounds, turn, heroes, level_effects, cards, resources, town, map, locations, units, combat, solo_ai, optional_rules, difficulty, victory_default, trade_table, symbols_legend, components_core_box`); most leaves are `{text, source{doc, page}}` or fact tables.
* **Status:** `text` fields are our paraphrase; table cells and values are facts copied from the cited page.
* **Completeness / caveats:** a structured digest, not a record of every sentence. It reflects the Rulebook as printed; where a later booklet clarifies or changes a rule, a `refinement` / `refinements` field gives that ruling with its own source. The full comparison between the books, and which one wins, is in `REVIEW.md` Part A - the app's rule statuses must come from there, not from this file alone. The Player's Aid sheets were not legible and are not used.

### 3.10 `rules-intro-scenario.json` - Introduction Scenario booklet

* **Contains:** the tutorial scenario (setup in 24 steps, the scripted first round in 33 steps, 18 rules for continued play, 17 locations, 13 tutorial-only deviations), 94 statements compared with the Core Rulebook, 32 terms, 12 cross-references, the dice-colour mentions, 25 issues and 12 gaps.
* **Shape:** `structure[]`, `scenario{…, setup_steps[], scripted_round[], continuation_rules[], locations[], tutorial_only_deviations[]}`, `clarifications[]`: `id, source, topic_tags, statement, relation_to_core_rulebook, core_rulebook_ref{page, note}, quote, extraction`; `terminology_introduced[]`, `cross_references_to_other_books[]`, `issues[]`, `gaps[]`.
* **Status:** paraphrase; numbers and defined terms as printed; quotes marked. `relation_to_core_rulebook`: clarifies 51, adds 30, restates 7, conflicts 5, changes 1 (the label is our judgement).
* **Completeness:** all 32 pages read as text and checked against page pictures.

### 3.11 `faq-astrologers-answer.json` - Astrologers Answer (designer's commentary)

* **Contains:** one entry for each of the 104 questions and answers on pages 3-11, the booklet's own priority rule, 35 issues, 7 gaps.
* **Shape:** `entries[]`: `id (AA-pNN-nn), source, section_printed, topic_tags, question_summary, answer_summary, key_facts, quote, relation_to_core_rulebook, core_rulebook_ref{page, also_pages, note}, printed_reference, see_also[]{doc, page, note}, continues_on_page`; `priority_rule`; `issues[]`; `gaps[]`.
* **Status:** question and answer are paraphrased; `key_facts` and numbers are facts; quotes are verbatim and marked. `relation_to_core_rulebook`: not-covered-in-rulebook 34, adds 22, restates 22, clarifies 21, changes 3, conflicts 2 (our judgement; the five departures are listed in `_about.departures_from_core_rulebook`).
* **Completeness:** complete for the booklet. The comparison covers the Core Rulebook and the booklets named in `see_also`; it is not a comparison against every Mission Book.

### 3.12 `rules-battlefield.json` - Battlefield Rulebook

* **Contains:** 22 sections, the 7 ways to use the expansion (Adventure, Skirmish and use in regular games), 12 tables, 8 component lines, a 30-term glossary and 29 issues.
* **Shape:** `sections[]`: `id, title_printed, pages, summary, facts, differences_from_core_rules, steps`; `modes[]`: `id, name_printed, players, length, setup_facts, victory, source`; `tables[]`: `id, title, columns, rows, source`; `glossary[]`; `issues[]`.
* **Status:** paraphrase plus fact tables; values that exist only in pictures are marked as picture-derived.
* **Completeness:** all 16 pages covered. The effects of the 70 Battlefield cards (50 Adventure, 10 Positive Morale, 10 Negative Morale) are not listed in the booklet - it pictures sample cards only - and are not recorded.

### 3.13 `rules-tournament.json` - Tournament Book

* **Contains:** 10 sections, the Victory Point table (11 rows), the 3 tournament scenarios (8, 11 and 14 rounds), the scenario-creator procedure and 22 issues.
* **Shape:** `sections[]`, `victory_points_table[]`: `what, vp, vp_printed, limit_or_note, scope, source`; `scenarios[]`: `id, title, players, length_rounds, pages, map, starting_resources, starting_income, starting_buildings, starting_units, additional_rules, victory_conditions, scenario_vp_extras, gaps`; `scenario_creator{}`; `issues[]`.
* **Status:** paraphrase plus fact tables. Statements about single fields on the small map pictures are marked as picture-derived.
* **Completeness:** all 12 pages covered.

### 3.14 `scenarios/mb-*.json` - the ten Mission Books

| File | Book | Scenarios |
|---|---|---|
| `mb-core.json` | Core Mission Book | 8 |
| `mb-sg.json` | Stretch Goals Mission Book (Tower + SG box) | 10 |
| `mb-rampart.json` | Rampart | 5 |
| `mb-fortress.json` | Fortress | 5 |
| `mb-inferno.json` | Inferno | 3 |
| `mb-stronghold.json` | Stronghold | 6 |
| `mb-conflux.json` | Conflux | 7 |
| `mb-cove.json` | Cove | 6 |
| `mb-naval.json` | Naval Battles | 3 |
| `mb-sg2.json` | Stretch Goals 2 | 8 |

* **Contains (per book):** the component list as printed in the book, the new rules of the expansion as sections (178 in total), new map locations (80), tables (87), the scenarios (61), issues found in the book (169 book-level and 324 scenario-level points) and a coverage statement.
* **Shape:** `book_id, source_file, printed_title, version, pdf_page_count, component_list{items[]}, rules_sections[]{id, title, kind, pdf_pages, summary, key_points, modifies_core_rules}, map_locations[]{name, category, effect, pdf_page, new_in_this_book}, tables[]{title, pdf_pages, data, note}, book_issues[]{kind, pdf_page, description, quote}, coverage{pages_read, pages_viewed_as_images, not_covered}`. A scenario has `id, title, mode, mode_as_printed, campaign, players, teams, length_rounds, length_as_printed, pdf_pages, factions_and_heroes, map{tiles[], per_player_tile_pool, layout_pdf_page, layout_description, layout_grid}, starting_resources, starting_income, starting_buildings, starting_units, starting_bonus_or_difficulty, ai_setup, additional_rules[], victory_conditions[], loss_conditions[], round_limit_rule, timed_events[], special_components[], required_products_as_stated, campaign_carry_over, extraction_confidence, gaps[], issues[]`.
* **Status:** setup facts (tiles, resources, income, buildings, units, AI armies and decks, round numbers) are extracted; rules, victory conditions and events are paraphrased; `layout_description` and `layout_grid` describe the map picture in our words.
* **Completeness / caveats:** every page was read as text and viewed as an image. `extraction_confidence` is `high` for 60 scenarios and `medium` for 1. Story text, the Naval Battles paragraph section and credits were read but deliberately not reproduced; only game instructions inside them were extracted and flagged as spoilers. Map layouts are descriptions of the pictures - exact tile orientation is often not recoverable from the 60-150 dpi pictures and is listed under `gaps`. Texts of Event, War Machine and other sample cards shown in the books are not legible.

### 3.15 `scenario-index.json` - everything that can be played

* **Contains:** a flat list of 72 entries: 61 Mission Book scenarios, the tutorial, 3 Tournament scenarios and 7 Battlefield modes, with title, mode, players, length, pages and the products needed.
* **Shape:** `entries[]`: `id, kind, book, book_product, number_in_book, title, mode, campaign, players, length_rounds, pages, products_stated_in_text, requirements_note_from_book, tile_ids_named, generic_tile_requirements, products_of_named_tiles, tile_ids_in_pool_notes, products_of_tile_pools, products_required_derived, products_optional, all_required_products_in_pavels_boxes, missing_or_unconfirmed_products, issues_logged, review_refs`.
* **Status:** generated by `../tools/build_indexes.py`. Titles, players, lengths and pages are copied from the per-book files. `products_stated_in_text` (9 entries) is hand-entered from the cited page. **`products_required_derived` is inferred**: Core Game + the book's own product + the products of the named tile IDs + products the text requires.
* **Completeness / caveats:** the derived requirement is a lower bound - no book prints a full requirements line, and a scenario that only asks for "a Far tile" or "another faction" may need more. All tile IDs named by the scenarios resolve against `map-tiles.json` (38 entries name IDs). 69 of 72 entries need only products recorded in Pavel's two boxes; the three Naval Battles scenarios do not.

### 3.16 `glossary.json` - Czech-English terms

* **Contains:** 176 term pairs with the first page on which each occurs in the English and in the Czech Rulebook, in 13 categories (components, flow, combat, locations, unit names …).
* **Shape:** `terms[]`: `id, category, en, cs, en_first_page, cs_first_page, verified_in_both_texts`.
* **Status:** both forms are extracted as printed by the publisher; the pairing is ours. All 176 were found in both text layers; 148 first appear on the same page in both books.
* **Completeness / caveats:** only the Czech **Rulebook** was read. Expansion vocabulary (Tower, Rampart, Fortress, Inferno, Stronghold, Conflux, Cove, war machines, ships, Battlefield, Tournament) has no verified Czech form here - gap, to be filled from the other 14 Czech companion PDFs in Phase 2. Card names are not included.

---

## 4. How the files connect

* `sources.json` document ids are used by every `source{doc, page}` citation and by the app's deep links.
* `components.json` product ids are used by `units.json`, `heroes.json`, `town-buildings.json`, `map-tiles.json`, `trays.json`, `box-mapping.json` and `scenario-index.json`.
* Scenario `map.tiles[].ids` -> `map-tiles.json` `id` -> `product` -> `box-mapping.json` storage unit. This chain is what lets the setup wizard say which box to open.
* `rules-core.json` `setup_steps[].kit` and `box-mapping.json` `core_setup_step_map[]` share the step number 1-22.
* `scenario-index.json` `id` = the scenario `id` in the per-book file; `review_refs` and `issues_logged` link to `REVIEW.md` and `REVIEW-ISSUE-LOG.md`.
* `faq-astrologers-answer.json` and `rules-intro-scenario.json` point back to the Core Rulebook through `core_rulebook_ref.page`.

---

## 5. Gaps across the data (what the sources did not give)

1. **Card texts**: Spell, Artifact, Ability, Specialty, Statistic, Astrologers Proclaim, Event, War Machine and Battlefield card effects are not in any book and are not recorded. Only names and counts exist (`components.json`).
2. **Pack side of faction Unit cards** (`units.json`), **unit ability symbols**, and 15 uncertain values on 13 cards.
3. **Town building effects**, the Mage Guild price and the income tracks of the three Core boards (`town-buildings.json`).
4. **Map tile contents** (which location is on which field) and exact tile orientation in many scenario layouts.
5. **Player's Aid sheets**: not legible in the guides, not used anywhere.
6. **Czech**: only the Rulebook was read; no Czech summaries exist yet.
7. **Storage**: compartment-level positions, the place of the Round Tracker and of the Battlefield cards, and whether Naval Battles is owned (`box-mapping.json` `gaps`).
8. **Required products per scenario**: inferred, not printed (`scenario-index.json`).

These are discussed in `REVIEW.md` section 7 (limits) and section 8 (questions for Pavel), in `COMPONENTS.md` and `BOX-MAPPING.md` (their gap lists) and in `APP-SPEC.md` section 20 (open decisions). The `gaps`, `limits`, `uncertain_fields` and `not_covered` entries inside the files are the detailed record.

---

## 6. How the data was produced and checked

* **Sources read:** the 29 official English PDFs in the skill repository (text layer + page pictures; pictures re-rendered at higher resolution where needed), the official Czech Rulebook (glossary only), the skill's reference files and the inventory document. The skill repository was only read.
* **Scripts** (in `../tools/`; analysis tooling, not app code):

  | Script | Writes |
  |---|---|
  | `build_sources.py` | `sources.json` (from the skill's registry and our URL / hash checks) |
  | `parse_content_guides.py` + `build_components.py` | `components.json` |
  | `build_cards_data.py` | `units.json`, `heroes.json`, `town-buildings.json` (from the picture transcriptions) |
  | `build_trays.py` | `trays.json` |
  | `build_box_mapping.py` | `box-mapping.json` |
  | `build_rules_core.py` | `rules-core.json` (hand-authored content held in the script) |
  | `build_glossary.py` | `glossary.json` (checks each pair against both rulebook texts) |
  | `build_indexes.py` | `map-tiles.json`, `scenario-index.json` |
  | `patch_paraphrases.py` | re-words strings that followed the official sentence too closely (see the scan below) |
  | `build_components_md.py`, `build_box_mapping_md.py`, `build_review_md.py`, `build_appspec_md.py` | the four Markdown documents and `REVIEW-ISSUE-LOG.md`; their tables are generated from these files, so documents and data agree |
  | `extract_card_thumbs.py`, `make_read_sheets.py` | work files only (card pictures enlarged for reading); these contain official artwork and stay outside `analysis/` |

  `faq-astrologers-answer.json`, `rules-intro-scenario.json`, `rules-battlefield.json`, `rules-tournament.json` and `scenarios/mb-*.json` were written from page-by-page reading and are maintained by hand. Some scripts read intermediate files in the run's `work/` folder, which is not part of the deliverables; the JSON files here are the durable result.
* **Checks run:**
  * all files parse as JSON;
  * content-guide totals re-added (258 of 260 sections agree; the two exceptions are publisher slips);
  * Box 1 printed contents compared with the sums of the guides;
  * all 64 Hero faces pass the 9-card starting-deck check;
  * every tile ID named by a scenario exists in the tile registry;
  * every finding id cited by the documents exists in `REVIEW.md`;
  * all 44 URLs answered HTTP 200 on 2026-12-30;
  * **copied-text scan**: every string in the data and every line of the documents was compared with the text of all official books for shared word runs. After re-wording about thirty strings, what remains outside quote fields and quotation marks are short factual phrases of up to about a dozen words, lists of names with counts (card lists, army lists, tile lists), printed section titles and defined terms. The longest run inside a marked quote is 24 words. The scan is a word-run comparison, so it finds copied wording, not copied meaning; Phase 2 should run the same check on the app's texts (`APP-SPEC.md` section 16).
* **Not checked against physical components:** nothing in this folder was compared with Pavel's actual cards, boards or tiles. Values read from small pictures should be confirmed on the table before the app presents them as certain; the files mark where (`uncertain_fields`, `legible`, `best reading`, `gaps`).
