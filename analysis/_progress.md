# Phase 1 analysis - progress log

Run started: 2026-12-30 (non-interactive run, model Fable 5.2).
Inputs are read-only (skill repo untouched). Outputs go to `analysis/`.

## Log
- [start] Surveyed inputs: 29 official PDFs (text + page images prepared in `work/`), inventory PDF/DOCX, skill (SKILL.md + 11 references).
- [done] Read the whole skill: SKILL.md, all 11 references, README, baseline, inventory PDF text + DOCX text; viewed all 11 embedded inventory photos (extracted to work/hi/inv).
- [done] URL verification: Archon landing page returns HTTP 403 to automated clients (Cloudflare), so the link list could not be re-read from the page. All 44 direct PDF URLs from the skill registry (29 EN + 15 CZ) answer HTTP 200 to a plain HEAD request (results in work/url-check.json). 
- [done] Hash check: 24 of 29 local EN PDFs match the registry SHA-256. The 5 second-wave content guides (Stronghold, Conflux, Cove, Naval Battles, SG Crystal) differ locally in bytes and size, but the currently published files hash exactly to the registry values and their text layer is identical to the local copies (checked in-stream, nothing saved).
- [next] Deep read: core rulebook, rulebook supplement (Introduction Scenario), designer's commentary, battlefield rulebook, tournament book; then mission books and content guides.
- [done] Read in full: Core Rulebook (40 p), Introduction Scenario / Rulebook Supplement (32 p), Astrologers Answer / designer's commentary (12 p), Battlefield Rulebook (16 p), Tournament Book (12 p).
- [running] Seven parallel helpers extract structured scenario data + rules-section summaries + source problems from the ten mission books into analysis/data/scenarios/<book-id>.json (shared brief: work/briefs/mission-book-brief.md). Lead will spot-check them against the text.
- [done] Content guides (12) parsed with analysis/tools/parse_content_guides.py -> work/components-raw.json. Printed "IN TOTAL" re-adds everywhere except: Inferno p20 miniatures (header 9, 10 pictured = publisher slip), SG Regular p31 miniatures (header 67, captions add to 69), Naval Battles p9 tokens (19 is right; parser artefact, "Stack" is a reverse side).
- [done] Box 1 printed contents vs content guides: cards 661, tokens 260, cubes 220, tiles 56, hero cards 14, plastic tokens 90, map elements 10 all match exactly. Box 2: cards 405, tiles 51, cubes 90, hero cards 18 match; tokens 304 vs 322 printed, unit leaflets 7 vs 10, player aids 4 vs 5, "20 Plastic Markers" not attributable -> gaps.
- [done] Both Trays Guides viewed (Box 1 has a text layer; Box 2 guide is image-only, read from a 100 dpi render).
- [done] Card thumbnails cut from all 12 content guides (analysis/tools/extract_card_thumbs.py -> work/cards, 1,813 pictures with captions). Legibility test: unit and hero statistics ARE readable from native thumbnails; card effect text of first-wave cards mostly is not.
- [done] Caption errors confirmed against the pictures: Conflux start tile printed "S5" (tile shows S8); Inferno Far tiles printed F13-F15 (tiles show F16-F18); Cove N22 captioned "Elemental Near Fire" (ordinary Near tile); Conflux town board captioned "Inferno Town Board"; SG Regular book captioned "Stronghold Mission Book".
- [running] Four helpers transcribe unit cards, hero cards and town boards from reading sheets (work/sheets, brief work/briefs/card-reading-brief.md) into work/extract/*.json.
- [done] data/sources.json (29 EN documents + 15 Czech companions, URLs, registry hashes, HEAD check of 2026-12-30, landing-page 403 note) - built by tools/build_sources.py.
- [done] data/components.json (12 products, 260 sections, 1,387 items, 3 corrections, 9 publisher caption issues) - built by tools/build_components.py.
- [done] data/rules-core.json (core rulebook as structured paraphrase + facts with page citations; Field Difficulty table verified cell by cell from a 120 dpi render) - built by tools/build_rules_core.py.
- [running] Three more helpers: Astrologers Answer FAQ, Battlefield + Tournament rules, Introduction Scenario (brief work/briefs/rules-data-brief.md).
- [done] Official Czech rulebook text streamed (nothing saved to the output) for a CZ/EN glossary. Same pagination as the English book. One wording difference found so far: Czech p31 step 2 says the activated unit moves "ortogonalne" (orthogonally); the English p31 does not say it.
- [20:08] On disk so far: scenarios mb-core, mb-cove, mb-rampart, mb-sg, mb-sg2, mb-stronghold; card transcriptions heroes-1, heroes-2, units-A, units-B, units-C (helpers still running, not yet validated).
- [done] data/glossary.json - 176 Czech/English term pairs, every one located in both rulebook text layers (tools/build_glossary.py).
- [done] data/trays.json - 5 official miniature trays, 132 coded cavities (tools/build_trays.py). Found: Box 1 tray guide p2 marks cavity T10 but its legend has no T10 line.
- [done] data/box-mapping.json - both boxes: printed contents, cross-check with the content guides, removal sequence, storage units with confidence, 33 component-family locations, 22 setup steps mapped, 16 gaps (tools/build_box_mapping.py).
- [checked] Core Mission Book back cover (p32) repeats the Trade Table, Field Difficulty table and starting bonus; identical to Rulebook pp35-36. The tutorial's pointer "back of the Mission Book" is therefore right.
- [checked] Helper transcription of core unit cards agrees with all 14 of my own reference reads. Hero faces (64) transcribed; the covered Stronghold Battle Mage of the skill can only be Dessa (SG Regular guide p21).
- [found] Naval Battles: content guide p7 says 1 Combat Board, Mission Book p2 says 2 neoprene boards. Skill: a neutral "Behemoths" card is named as the top card of the Box 1 Gold deck, but that card exists only in the Stronghold set (Box 2).
- [20:22] Scenario files on disk: core, cove, fortress, inferno, rampart, sg, sg2, stronghold (conflux, naval still running). Town boards: towns-C done.
- [20:40] BOX-MAPPING.md written (generated from data/box-mapping.json + data/trays.json).
- [20:51] COMPONENTS.md written (tools/build_components_md.py + tools/parts/components-*.md): products table, 61 component families, per-product catalogue, 107-tile registry, trays, box cross-check, 9 guide slips, 19 visuals with own-diagram plan, symbol legend, 12 gaps.
- [20:46] All ten scenario files are on disk and valid JSON (61 scenarios). AA FAQ and Battlefield rules files arrived. Next: merge units/heroes/town buildings, then REVIEW.md, APP-SPEC.md, data/README.md.
- [20:57] data/town-buildings.json complete (all ten Town Boards); units.json / heroes.json rebuilt. COMPONENTS.md rebuilt after correcting the Box 2 token figures (box prints 322, guides add up to 304).
- [21:03] All extraction passes finished: faq-astrologers-answer.json (104 entries), rules-battlefield.json, rules-tournament.json, rules-intro-scenario.json (94 clarifications, 25 issues).
- [21:09] REVIEW.md written (R-01..R-42 rules, D-01..D-22 publisher documents, S-01..S-15 skill, checked-and-correct table, limits, questions for Pavel) + REVIEW-ISSUE-LOG.md (604 logged points, generated). Built by tools/build_review_md.py from tools/parts/review-*.md.
- Next: APP-SPEC.md, data/README.md, final validation.
- [21:12] data/map-tiles.json (107 tiles) and data/scenario-index.json (72 entries: 61 scenarios + tutorial + 3 tournament + 7 Battlefield modes; product requirements stated / derived / pools) generated by tools/build_indexes.py.
- [21:25] APP-SPEC.md written (20 sections + appendices A-C; built by tools/build_appspec_md.py from tools/parts/appspec-*.md).
- Next: data/README.md, final validation (JSON, cross-references, skill repo untouched).
- [21:31] Copied-text scan of all outputs against the official texts (word runs shared with the books). About thirty data strings and one review sentence followed the official sentence too closely and were re-worded (tools/patch_paraphrases.py; rules-core generator updated to match). What remains outside marked quotes: short factual phrases, lists of names with counts, printed section titles. REVIEW.md, REVIEW-ISSUE-LOG.md, APP-SPEC.md and the two index files rebuilt.
- [21:36] data/README.md written (conventions, one section per data file: contents, shape, extraction status, completeness and gaps; how the files connect; how they were produced and checked).
- [21:38] Final validation:
  - 25 JSON files parse; regenerated rules-core.json equals the delivered file.
  - 79 findings defined in REVIEW.md (R 42, D 22, S 15), no duplicate ids; every finding id cited in COMPONENTS.md, BOX-MAPPING.md, APP-SPEC.md, data/README.md and the data files exists.
  - every document id used in a citation exists in data/sources.json; product ids are the twelve of components.json (sources.json also uses 'intro', 'box-1', 'box-2' for three documents that belong to no single product - noted in data/README.md).
  - every tile ID named by a scenario exists in data/map-tiles.json.
  - analysis/ holds only .md, .json and .py files: no PDF, image or other official file was copied into the output.
  - no unreplaced placeholders in the documents.
  - Skill repository untouched: `git status` shows no modified or deleted tracked file (HEAD 362008ab); it lists 8 untracked PDFs in data/official/, which carry file times of 19:24-19:25, before this run started (19:30). No file outside .git is newer than the start of the run.
- DONE. Deliverables: REVIEW.md (+ REVIEW-ISSUE-LOG.md), COMPONENTS.md, BOX-MAPPING.md, APP-SPEC.md, data/*.json (15 files) + data/scenarios/*.json (10 files), data/README.md. Open points for Pavel are in REVIEW.md section 8 and APP-SPEC.md section 20.
- [21:42] Last consistency fix: the Pack-side gap now says 71 cards everywhere (10 factions x 7 plus the alternative Manticores card, cg-sg-regular p8) and is listed in REVIEW.md section 7; COMPONENTS.md and REVIEW.md rebuilt (one line changed in each). Reference checks re-run: clean.
- (Times in this log are local clock times taken from the file timestamps.)
