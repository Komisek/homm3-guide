# REVIEW - official rules of Heroes of Might & Magic III: The Board Game, and the rules-assistant skill

Phase 1 analysis for the guide app. Date of the review: 2026-12-30. Reviewed: 29 official English PDFs of Archon Studio (all "Version: 1.0 ENG") and Pavel Rypien's private skill (`skill/SKILL.md`, `skill/references/*.md`, the inventory document). Nothing in the skill repository was changed; every "proposed wording" below is a suggestion only.

Companion files: `REVIEW-ISSUE-LOG.md` (every single point logged during extraction, 604 lines), `COMPONENTS.md`, `BOX-MAPPING.md`, `APP-SPEC.md`, `data/README.md`.

## 1. How this review was made and how to read it

### 1.1 Method

* Every page of every official PDF was read from its text layer. Pages that are mostly pictures (content guides, tray guides, scenario map layouts, the Introduction Scenario diagrams) were also looked at as page images, at higher resolution where a number or a tile ID had to be read.
* Each book was first extracted into a data file (`data/*.json`, `data/scenarios/*.json`), together with a list of everything unclear in it. These extraction passes were run as separate helper tasks. The findings in this document were then written by comparing those files with each other and with the skill, and the passages that carry a finding in section 3.1 were read again in the source text. Where a finding rests on an extraction pass without a second reading it says "via the extraction".
* The skill was checked statement by statement against the official files: the source registry (URLs, page counts, file hashes), the owned-content lists, the Box 1 red-back card ledger, the tutorial manifest, the mode summaries and the single edge case.
* Page numbers: in all 29 books the printed page number equals the PDF page number, so one number is given ("p30").
* Publication order, from the copyright years printed in the books: Core Rulebook, the five first-wave Mission Books, Battlefield Rulebook and Tournament Book 2022; Astrologers Answer and the first-wave content guides 2023; Introduction Scenario and every second-wave book 2024.

### 1.2 What a finding contains

Every finding has an id, a severity, the sources with page numbers, what each source says in our own words (short quotes only where the exact words are the point), the recommended resolution, and the fix for the skill: a short quote of what the skill says today and the proposed new wording. Ids are stable: `R-nn` rules (Part A), `D-nn` publisher documents (Part B), `S-nn` skill (Part C).

Evidence tags:

| Tag | Meaning |
|---|---|
| [X] | extracted: read in the text of the cited page and paraphrased |
| [V] | seen on the page picture (captions, tile IDs, card values, colours) |
| [I] | our inference or recommendation - not an official statement |

Severity:

| Level | Meaning |
|---|---|
| High | players would play a rule wrongly in ordinary games, or pull the wrong component during setup |
| Medium | affects one mode, expansion or scenario, or a common situation with a small effect; for the skill: a statement that can mislead |
| Low | wording, rare cases, cosmetic slips |
| Info | nothing to fix; recorded because the app's data model or texts must know about it |

### 1.3 Findings in numbers

{{FINDING_COUNTS}}

In addition, 604 single points (unclear sentences, internal slips, missing values, typos) are logged per book in `REVIEW-ISSUE-LOG.md`; finding R-41 explains how they are treated.

### 1.4 Top findings

1. **Three core rules are played differently depending on which official booklet you open** - paralysis (R-01), losing all units against Neutral Units (R-03) and the income of round 1 (R-05). The 2022 Rulebook is overruled by both later booklets in the first and silent on the other two.
2. **The designers' booklet (Astrologers Answer) changes five Rulebook rules** although it calls itself optional: paralysis, "ignore retaliation" on every attack (R-02), enterable Fire Wall (R-06), Experience for AI Heroes (R-07), no surrender and "retreat = lost fight" in solo campaigns (R-08).
3. **The 2024 Introduction Scenario is the most complete rules text for combat** (board rows, siege, Arrow Tower, neutral units: R-09, R-12, R-13), but it also disagrees with the Rulebook on when Activation and Ongoing cards may be played (R-19) and with Astrologers Answer on R-02 and R-03. No official text says which booklet wins.
4. **Alliance exchange is worded differently in the Rulebook and in six expansion books** (R-22); Conflux gives three versions of what happens to summoned units (R-24); the Battlefield Rulebook contradicts itself on Expert uses in one paragraph (R-34).
5. **Campaign books never say how to choose the difficulty** (R-28), and about twenty scenario pages contain numbers or lists that do not agree with themselves (R-38).
6. **The Tournament mulligan rule cannot be applied as printed** (R-36): the skill's only edge case, EC-2026-001, is real and stays open.
7. **Content guides mislabel map tiles**: Inferno Far tiles are F16-F18, not F13-F15 (D-01); the Conflux Starting tile is S8, not S5 (D-02); five more caption slips and two wrong totals follow (D-03 to D-09).
8. **The Introduction Scenario draws the Resource and Treasure dice in swapped colours** compared with the Rulebook and the Core content guide (D-16); the documents cannot tell which is right for the physical dice.
9. **The skill is accurate where it speaks** - registry, page counts, Box 1 card ledger, tutorial manifest and mode summaries all checked out (section 6) - **but it records none of the disagreements above** (S-02) and its authority order has no rule for two core booklets that disagree (S-01).
10. **Four skill statements need correcting**: "no second-wave Content Guide PDF is published" is out of date (S-03); the Gold neutral deck "Behemoths" marker cannot be a Box 1 card (S-05); the Box 2 Hero-card table does not fit the card pairs printed in the guides (S-06); the tile-ID caveats are missing (S-07).

## 2. Which source wins, and why

The publisher gives one explicit order, in Astrologers Answer p3: when texts disagree, **cards in play** rank highest, then **unit cards**, **town boards**, **Mission Books**, and last the **Rulebook**. That list ranks the texts that are on the table during a game. It does not mention the booklet itself, the Introduction Scenario, the content guides or the mode books, and it does not say which printing is current. The skill keeps the two questions apart ("effect hierarchy" against "document-authority order", `skill/SKILL.md`), and so do we. The rules below fill the holes; rows 4 to 10 are our working rules [I], chosen to be as conservative as possible, and each use is flagged in the finding concerned.

| # | Situation | Wins | Why |
|---:|---|---|---|
| 1 | A card, unit card or town board against any book | the component | publisher's order (AA p3) |
| 2 | Scenario text against general rules | the scenario, inside that scenario only | publisher's order (Mission Books above the Rulebook); the skill says the same |
| 3 | A rules chapter of an expansion Mission Book against the Core Rulebook | the Mission Book, in games that use that expansion | publisher's order |
| 4 | An explicit answer in Astrologers Answer (2023) against the wording of the Rulebook (2022) | Astrologers Answer, for exactly the question asked | later text, written by the designers to settle exactly that question |
| 5 | Introduction Scenario (2024) against the Rulebook (2022) on a general rule | Introduction Scenario, unless the passage is a marked tutorial-only change | newest printing of the same rules by the same publisher; because both are "Version 1.0" and no erratum says so, the difference is always shown to the reader |
| 6 | Astrologers Answer against Introduction Scenario (R-02, R-03) | no winner; default = the text that addresses the exact question, shown as "official sources disagree" | no official statement exists |
| 7 | Battlefield Rulebook, Tournament Book | their own modes only | they describe separate ways to play |
| 8 | Content guides and tray guides | identity and counts of components only, never rules; the picture and the physical component beat a caption; an itemised list beats a printed subtotal | nine caption or total slips were found (D-01 to D-09) |
| 9 | Czech companion PDFs | terminology; the English text is the reference for rules in this review | only the Czech Rulebook was sampled (R-40) |
| 10 | Community sources (forum threads, the community rules rewrite) | never; pointers only | not official |

The skill's document-authority list (`skill/SKILL.md`) agrees with rows 1 to 4, 7 and 10; rows 5 and 6 are what finding S-01 proposes to add.

### 2.1 Coverage: what was read

{{COVERAGE}}

Skill files read in full: `skill/SKILL.md` and the eleven references `sources.md`, `official-source-registry.md`, `guided-play.md`, `setup-manifests.md`, `modes.md`, `edge-cases.md`, `learned-notes.md`, `owned-content.md`, `storage-map.md`, `box1-red-back-inventory.md`, `inventory-audit-2026-08-29.md`; also the baseline note `data/official/HoMM3-official-EN-baseline.md` and the inventory document (`.docx` text and `.pdf` pages). Not reviewed, because they are outside the task's input list: `skill/agents/`, `skill/assets/`, `skill/scripts/` and the repository's archive tooling.

Not covered, and why: see section 7.
