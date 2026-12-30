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

| Part | Findings | High | Medium | Low | Info |
|---|---:|---:|---:|---:|---:|
| Part A - rules | 42 | 3 | 18 | 18 | 3 |
| Part B - publisher documents | 22 | 2 | 6 | 13 | 1 |
| Part C - skill | 15 | 0 | 6 | 9 | 0 |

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

| Id | Document | Printed year | Pages | What was read | Where the result is |
|---|---|---|---:|---|---|
| `rulebook` | Core Rulebook | 2022 | 40 | all 40 pages, text layer; pages 3, 8-13, 18, 26-32, 40 also as pictures | `rules-core.json`, `glossary.json` |
| `mb-core` | Core Mission Book | 2022 | 32 | all 32 pages; 8 scenarios; layouts as pictures | `scenarios/mb-core.json` (40 points logged) |
| `mb-sg` | Stretch Goals Mission Book (Tower + first-campaign stretch goals) | 2022 | 44 | all 44 pages; 10 scenarios; layouts as pictures | `scenarios/mb-sg.json` (71 points logged) |
| `mb-rampart` | Rampart Mission Book | 2022 | 28 | all 28 pages; 5 scenarios; layouts as pictures | `scenarios/mb-rampart.json` (61 points logged) |
| `mb-fortress` | Fortress Mission Book | 2022 | 28 | all 28 pages; 5 scenarios; layouts as pictures | `scenarios/mb-fortress.json` (60 points logged) |
| `mb-inferno` | Inferno Mission Book | 2022 | 16 | all 16 pages; 3 scenarios; layouts as pictures | `scenarios/mb-inferno.json` (28 points logged) |
| `tournament-book` | Tournament Book | 2022 | 12 | all 12 pages | `rules-tournament.json` (22 points logged) |
| `battlefield-rulebook` | Battlefield Rulebook | 2022 | 16 | all 16 pages | `rules-battlefield.json` (29 points logged) |
| `astrologers-answer` | Astrologers Answer (Designer's Commentary) | 2023 | 12 | all 12 pages; 104 questions | `faq-astrologers-answer.json` (35 points logged) |
| `intro-scenario` | Introduction Scenario (Rulebook Supplement) | 2024 | 32 | all 32 pages; diagrams as pictures | `rules-intro-scenario.json` (25 points logged) |
| `mb-stronghold` | Stronghold Mission Book | 2024 | 36 | all 36 pages; 6 scenarios; layouts as pictures | `scenarios/mb-stronghold.json` (43 points logged) |
| `mb-conflux` | Conflux Mission Book | 2024 | 48 | all 48 pages; 7 scenarios; layouts as pictures | `scenarios/mb-conflux.json` (50 points logged) |
| `mb-cove` | Cove Mission Book | 2024 | 40 | all 40 pages; 6 scenarios; layouts as pictures | `scenarios/mb-cove.json` (56 points logged) |
| `mb-naval` | Naval Battles Mission Book | 2024 | 24 | all 24 pages; 3 scenarios; layouts as pictures | `scenarios/mb-naval.json` (33 points logged) |
| `mb-sg2` | Additional Content Mission Book (SG2) | 2024 | 48 | all 48 pages; 8 scenarios; layouts as pictures | `scenarios/mb-sg2.json` (51 points logged) |
| `cg-core` | Core Game Content Guide | 2023 | 37 | all 37 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-tower-sg` | Tower + Stretch Goals Content Guide | 2023 | 30 | all 30 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-rampart` | Rampart Content Guide | 2023 | 20 | all 20 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-fortress` | Fortress Content Guide | 2023 | 21 | all 21 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-inferno` | Inferno Content Guide | 2023 | 21 | all 21 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-battlefield` | Battlefield Content Guide | 2023 | 13 | all 13 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-stronghold` | Stronghold Content Guide | 2024 | 25 | all 25 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-conflux` | Conflux Content Guide | 2024 | 24 | all 24 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-cove` | Cove Content Guide | 2024 | 24 | all 24 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-naval` | Naval Battles Content Guide | 2024 | 10 | all 10 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-sg-regular` | Stretch Goals Regular Content Guide | 2024 | 32 | all 32 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `cg-sg-crystal` | Stretch Goals Crystal Content Guide | 2024 | 5 | all 5 pages: captions from the text layer, every page picture viewed; card and board pictures transcribed where legible | `components.json`, `units.json`, `heroes.json`, `town-buildings.json` |
| `trays-b1` | Trays Guide (Big Box 1) | 2022 | 2 | both pages as pictures | `trays.json` |
| `trays-b2` | Trays Guide (Big Box 2) | - | 2 | both pages as pictures | `trays.json` |

Skill files read in full: `skill/SKILL.md` and the eleven references `sources.md`, `official-source-registry.md`, `guided-play.md`, `setup-manifests.md`, `modes.md`, `edge-cases.md`, `learned-notes.md`, `owned-content.md`, `storage-map.md`, `box1-red-back-inventory.md`, `inventory-audit-2026-08-29.md`; also the baseline note `data/official/HoMM3-official-EN-baseline.md` and the inventory document (`.docx` text and `.pdf` pages). Not reviewed, because they are outside the task's input list: `skill/agents/`, `skill/assets/`, `skill/scripts/` and the repository's archive tooling.

Not covered, and why: see section 7.

## 3. Part A - Rules: contradictions, errata and clarifications between official sources

Reading aid. "RB" = Core Rulebook, "AA" = Astrologers Answer (the designers' commentary booklet), "IS" = Introduction Scenario (file name "Rulebook Supplement"), "MB" = Mission Book. A page number is always the PDF page, which equals the printed page in every book. Printed copyright years: RB, Core MB, Stretch Goals MB, Battlefield Rulebook, Tournament Book 2022; AA 2023; IS and all second-wave books 2024.

"Skill today" quotes the skill where it says something on the point. Where the skill is silent, the proposed text is a new entry for `skill/references/edge-cases.md` (section "Resolved Cases" when the resolution is clear, "Open Cases" otherwise), written in that file's own record format; only the ruling sentence is given here.

### 3.1 Core rules: Rulebook (2022) against Astrologers Answer (2023) and Introduction Scenario (2024)

#### R-01 Paralysis: when the token comes off and when the unit strikes back

* **Severity:** High. **Kind:** contradiction between official sources. **Basis:** [X] all three texts read and compared.
* **Sources**
  * `rulebook` p30: a paralysed unit skips its next activation and then loses the token. Before that, the token is removed as soon as the unit "is attacked or takes any damage", and the unit then retaliates if it has not yet done so in this Combat round. No damage is required.
  * `astrologers-answer` p7 (also p6): the token is removed only when the unit really takes 1 or more damage (from an attack, a spell, even from its owner). It retaliates only if the damage came from an attack, the attacker is adjacent and the unit still has its retaliation. Damage from a Ranged attack or a spell only removes the token. A unit freed before its activation then activates normally (p7).
  * `intro-scenario` p25: the token is removed when the unit receives at least 1 damage from any source; if an attack caused it, the unit retaliates normally provided it is adjacent to the attacker.
* **Resolution:** use the AA / IS version (1 or more damage needed). Two later official texts agree, and AA answers exactly this question. The Rulebook differs only when an attack deals 0 damage: by RB the token falls and the unit retaliates, by the later texts nothing happens.
* **Skill today:** silent. **Proposed entry:** "Paralysis: remove the token early only when the unit takes 1+ damage from any source. The unit retaliates only if that damage came from an adjacent attacker and it has not retaliated this Combat round. Sources: Astrologers Answer v1.0 p. 7 and p. 6; Introduction Scenario v1.0 p. 25. This narrows Core Rulebook v1.0 p. 30 ('is attacked or takes any damage'). Status: resolved, confidence: clear."

#### R-02 "Ignore Retaliation": first attack only, or every attack

* **Severity:** Medium. **Kind:** contradiction. **Basis:** [X] texts; [I] scope of the conflict.
* **Sources**
  * `rulebook` p27 (repeated on the Player's Aid page p40): an Attack Action ability is resolved when the unit attacks; if the unit attacks more than once, only on the first attack.
  * `intro-scenario` p25: same rule again - Attack Action abilities do not work on a retaliation, and with additional attacks they apply only to the first one. On p13 the neutral Harpies' ignore-retaliation ability is presented as such an ability.
  * `astrologers-answer` p6: asked whether ignoring the Retaliation Attack covers all attacks or only the first one in a round, the designers answer: all attacks.
* **Resolution:** for abilities worded "ignore Retaliation Attack(s)" follow AA - it is the only text that addresses this ability by name. Keep the general first-attack rule for every other Attack Action ability. Show the entry as "official sources disagree", because the newer IS repeats the general rule without mentioning the exception.
* **Limit:** the conflict exists only for abilities printed with the Attack Action symbol. Our transcription of the unit cards (`data/units.json`) did not record the ability symbols, so we cannot list the affected units (gap).
* **Skill today:** silent. **Proposed entry:** "Ignore Retaliation Attack applies to every attack of the unit (Astrologers Answer v1.0 p. 6). Core Rulebook p. 27 and Introduction Scenario p. 25 limit Attack Action abilities to the first attack in general; treat this ability as the stated exception. Status: resolved by FAQ, confidence: interpretation."

#### R-03 All units lost against Neutral Units: where the Hero goes

* **Severity:** High. **Kind:** contradiction between the two later booklets; the Rulebook is silent. **Basis:** [X] texts; [I] recommended reading.
* **Sources**
  * `rulebook` p26: whenever you lose all your units, in Combat or by retreating, replace them with the scenario's starting units. p32: only a Main Hero beaten by another player is moved to a Town or Settlement (and pays 5 gold, gains Negative Morale). Nothing says where the Hero goes after neutrals wipe out the army.
  * `astrologers-answer` p6: beaten by Neutral Units with every unit lost - the Hero is moved to a Town or Settlement the player controls and the player takes the starting units.
  * `intro-scenario` p24: a player who runs out of units while fighting Neutral Units must retreat (a retreat puts the Hero back on the field it came from); if the unit deck ever runs out completely, it is reset to the starting units.
* **Resolution:** no official tie-breaker exists. Recommended default, using both texts as far as they go: (1) all your units on the board are beaten but you still own others - forced retreat to the previous field (IS p24); (2) you own no unit at all any more - Hero to your Town or Settlement, take the starting units (AA p6). Case 2 is where the booklets really differ (IS would also send the Hero only one field back). Inside the Introduction Scenario follow its own text.
* **Skill today:** silent. **Proposed entry (Open Cases):** "Defeat by Neutral Units. AA v1.0 p. 6: all units lost - Hero to own Town/Settlement, take starting units. Introduction Scenario v1.0 p. 24: out of units in the fight - forced retreat; unit deck empty - reset to starting units. Core Rulebook p. 26/p. 32 give no Hero position. Competing interpretations: `faq-literal` (Town/Settlement) and `tutorial-literal` (previous field). Status: open; temporary ruling suggested: faq-literal when no unit is left at all."

#### R-04 Specialty cards gained at levels IV and VI: deck or hand

* **Severity:** Medium. **Kind:** inconsistent wording. **Basis:** [X]; [I] reading of "deck".
* **Sources**
  * `rulebook` p12: level 4 "Add a second Specialty card to your deck", level 6 a third. p13: every gained card goes straight into the hand unless stated otherwise.
  * `astrologers-answer` p3: a gained card goes into the hand; p4: the level IV and VI Specialty cards are added "to your deck".
  * `intro-scenario` p22: the Specialty card gained on a level-up is added to the hand.
* **Resolution:** into the hand. The newest text says so plainly and it agrees with the general rule of RB p13; "deck" on RB p12 and AA p4 is best read as "your deck of Might and Magic" in the wide sense of all your cards.
* **Skill today:** silent. **Proposed entry:** "Level IV/VI Specialty cards go to the hand (Introduction Scenario v1.0 p. 22; general rule Core Rulebook p. 13). The words 'to your deck' on Core Rulebook p. 12 and Astrologers Answer p. 4 do not mean the draw pile. Status: resolved, confidence: interpretation."

#### R-05 Round 1 gives no income; which round is which

* **Severity:** High (every game). **Kind:** rule missing from the Rulebook, added later. **Basis:** [X].
* **Sources**
  * `rulebook` p9: Resource rounds and Astrologers' rounds alternate; at the start of a Resource round everyone gains income, at the start of an Astrologers' round a card is drawn. It does not say what round 1 is and gives no exception.
  * `astrologers-answer` p3: no income in the first round, only the scenario's starting resources. The reference printed under the answer is "Player's Aid".
  * `intro-scenario` p19: round 2 (bottom row of the Round tracker) is an Astrologers' round, round 3 (top row) a Resource round, and so on alternately. On the tracker odd rounds are in the top row, even rounds in the bottom row. The booklet never names the type of round 1; its scripted first round simply has no income step.
* **Resolution:** round 1 sits in the Resource row but pays no income; even rounds are Astrologers' rounds (first card in round 2); income is paid from round 3 on in every odd round. AA wins over the Rulebook's unqualified sentence because it answers the exact question.
* **Unverified:** the separate Player's Aid sheet that AA cites is shown in the Core Content Guide (p34) only as a picture 145 pixels wide - unreadable. The Player's Aid page of the Rulebook (p40) says nothing about round 1.
* **Skill today:** silent on the rule (the tutorial manifest only says "Put a black cube on round 1"). **Proposed entry:** "No income in round 1 (Astrologers Answer v1.0 p. 3). Even rounds are Astrologers' rounds, odd rounds from 3 on are Resource rounds with income (Introduction Scenario v1.0 p. 19; Core Rulebook p. 9). Status: resolved, confidence: clear."

#### R-06 Fire Wall and other "Effect Obstacles" can be entered

* **Severity:** Low. **Kind:** change to a Rulebook rule, stated openly. **Basis:** [X].
* **Sources:** `rulebook` p30 - every card on the Combat board is a combat obstacle that blocks non-flying movement. `astrologers-answer` p6 - the obstacle created by the Fire Wall spell (an "Effect Obstacle") does not stop a unit from entering its space; reason given: card text beats the Rulebook. The term comes from the Battlefield expansion (`battlefield-rulebook` p8, p11), which itself does not say whether Effect tokens can be entered.
* **Resolution:** AA. The card's own text was not available to us (card texts are a gap), so the app should cite AA and tell players to read the card.
* **Skill today:** silent. **Proposed entry:** "Fire Wall's Effect Obstacle may be entered by any unit (Astrologers Answer v1.0 p. 6); it is not a blocking Combat obstacle in the sense of Core Rulebook p. 30. Status: resolved."

#### R-07 Experience for beating an AI Hero

* **Severity:** Medium (solo, cooperative). **Kind:** change. **Basis:** [X].
* **Sources:** `rulebook` p32 (also p11) - defeating an Enemy Hero gives Experience by comparing levels; p33 and `mb-core` p18 call AI opponents Enemy Heroes but give them no level. `astrologers-answer` p10 - everything gained from beating an AI Hero, Experience included, is what the scenario states; if it states nothing, nothing is gained.
* **Resolution:** AA. The Rulebook table cannot even be applied, because AI Heroes have no level.
* **Skill today:** silent. **Proposed entry:** "AI Heroes give Experience and rewards only as printed in the scenario (Astrologers Answer v1.0 p. 10); the level table of Core Rulebook p. 32 is for player Heroes and Neutral Units. Status: resolved."

#### R-08 Solo campaign: no surrender, and a retreat counts as a lost fight

* **Severity:** Medium (campaigns). **Kind:** change limited to the solo campaign. **Basis:** [X].
* **Sources:** `rulebook` p32 - "Retreating from Combat does not count as a defeat"; surrender is possible only against another player. `astrologers-answer` p10 - in the solo campaign there is no surrender (an AI Hero is not an enemy player); retreating from non-Azure Neutral Units stays possible, but for scenario conditions it is a lost fight with an Enemy Army, so a scenario that forbids such a loss also forbids retreating. `mb-stronghold` p14 (campaign rules) states the same: no surrender to AI Heroes.
* **Resolution:** AA for solo campaigns; the Rulebook sentence stays valid elsewhere.
* **Skill today:** silent. **Proposed entry:** "Solo campaign: surrender does not exist; a retreat from Neutral Units counts as a lost fight for scenario win/lose conditions (Astrologers Answer v1.0 p. 10). Outside the solo campaign Core Rulebook p. 32 applies. Status: resolved."

#### R-09 The Combat board: five rows, a centerline, orthogonal movement

* **Severity:** Medium (teaching). **Kind:** clarification; the Rulebook is thin. **Basis:** [X]; board picture [V].
* **Sources**
  * `rulebook` p29 calls the board "4 x 5" and names a Backline and a Frontline for each side; p30 defines "adjacent" as one space away in a cardinal direction, never diagonally. The English text does not say in words that units move orthogonally.
  * `intro-scenario` p12: units are placed on your backline or frontline, never on the centerline; p13: units move only orthogonally.
  * `astrologers-answer` p6: on the Combat board only the four orthogonal neighbours are adjacent; on the Battlefield hex board every space sharing a border is adjacent.
  * Czech Rulebook (`HoMM-Rulebook_CZ.pdf`, movement paragraph): adds the word "ortogonálně" where the English text has none - a clarification, not a different rule.
* **Resolution:** the board has 4 columns and 5 rows: backline, frontline, centerline, frontline, backline. Deployment only on the two own rows; movement and adjacency are orthogonal. No conflict between the texts.
* **Skill today:** the tutorial manifest says units go "in the front or back row, never the middle row" (`setup-manifests.md`, deviations table, p. 12 row) - correct. **Proposed addition to `learned-notes.md`:** "Combat board = 4 columns x 5 rows (backline, frontline, centerline, frontline, backline). Movement and adjacency are orthogonal only (Introduction Scenario p. 12-13; Astrologers Answer p. 6; Core Rulebook p. 29-30)."

#### R-10 Playing cards outside your own turn

* **Severity:** Medium. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p10 lets Town actions be used in other players' turns and a Positive Morale token "at any point", but has no general sentence on cards. `astrologers-answer` p3: cards may be played in another player's turn only during a Combat in which your Main Hero takes part (or your Secondary Hero, if a scenario allows cards there). `intro-scenario` p23: cards only on your own turn or in a Combat started against your Hero. `astrologers-answer` p9: Instant cards may also be played on the map, in your turn.
* **Resolution:** as AA / IS; no conflict.
* **Skill today:** silent. **Proposed entry:** "Cards are played on your own turn, or during a Combat involving your Main Hero in another player's turn (Astrologers Answer p. 3; Introduction Scenario p. 23). Town actions may still be taken in other players' turns, not during Combat (Core Rulebook p. 10)."

#### R-11 Entering a field means resolving it; using the same field again costs 1 MP

* **Severity:** Low to Medium. **Kind:** addition. **Basis:** [X].
* **Sources:** `astrologers-answer` p3 - a field you enter must be resolved (Combat first); using the field you already stand on a second time (a renewed field, a Trading Post) costs 1 Movement Point. `intro-scenario` p27 - a Revisitable field is used again by moving back onto it or by paying 1 MP while standing on it; a Visitable field gets its Black cube even when the player declines the effect. `rulebook` p19-25 word many location effects as "you may".
* **Resolution:** you must stop and deal with the field (fight first); optional effects stay optional, but the field still counts as visited. Re-use costs 1 MP.
* **Skill today:** silent. **Proposed entry:** "Re-using the field your Hero stands on costs 1 MP (Astrologers Answer p. 3; Introduction Scenario p. 27). A Visitable field is marked with a Black cube even if its optional effect is declined (Introduction Scenario p. 27)."

#### R-12 Neutral Units: must attack, never defend, cannot be Reinforced

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p30 - an activated Neutral Unit must attack, otherwise it moves as close as it can. `astrologers-answer` p6 - the controlling player may not make it defend or wander; with several targets the controller chooses target and route. `intro-scenario` p23, p25 - the opposing player controls Neutral Units, Ranged ones go to the backline, they must attack and can never defend. `astrologers-answer` p9 and `intro-scenario` p23 - Neutral Unit cards gained through effects (Diplomacy, events) are single-sided and cannot be Reinforced.
* **Who controls them:** `rulebook` p29 - in Clash and Alliance the player who has just ended their turn controls the Neutral Units and must put Ranged ones in the backline "if it is possible"; in solo and co-operative play a fixed placement order by Initiative replaces the choice. `intro-scenario` p12, p23 says "the opposing player" and drops the "if it is possible". With two players both wordings name the same person; with three or more only the Rulebook gives an answer, so the Rulebook wording is the general rule.
* **Resolution:** consistent apart from the wording of the controller; state it once in the combat reference, with the Rulebook's "player who has just ended their turn".
* **Skill today:** silent. **Proposed addition to `learned-notes.md`:** "Neutral Units never take the Defend action and cannot be Reinforced when recruited (Introduction Scenario p. 23, 25; Astrologers Answer p. 6, 9)."

#### R-13 Siege: where Walls, Gate and Arrow Tower go and how they fall

* **Severity:** Medium. **Kind:** rules missing from the Rulebook, supplied later; one difference in the Ranged penalty. **Basis:** [X].
* **Sources**
  * `rulebook` p17: a Citadel adds walls, a gate and an arrow tower to a besieged Town; a defender who is elsewhere may pay 8 gold to defend with the army but without the Hero, so without cards. p30: Walls and Gate are obstacles; an adjacent Ground or Flying unit can destroy them; the defender's units pass through their own Gate. p27: a Ranged unit has an extra -1 Attack against a unit "behind enemy walls or gates". No placement rule, nothing on how the Arrow Tower is beaten.
  * `astrologers-answer` p5: Walls and Gate go on the four shadowed spaces of the centerline; the defender decides which space gets the Gate.
  * `intro-scenario` p25-26: Walls and Gate on the centerline in any order; the Arrow Tower lies outside the board, acts as a Ranged unit, cannot retaliate, can be damaged only by spells or Ranged attacks, is destroyed automatically when all Walls and the Gate are gone and need not be beaten to win. An attack on a Wall or Gate by an adjacent Ground or Flying unit always succeeds, without die, cards or Attack Action abilities. Defenders standing in the same column behind a remaining Wall or Gate take 1 damage less from Ranged attacks, unless either unit has moved to or past the centerline.
* **Resolution:** use the IS description - it is the only complete one. The Ranged modifier is worded as -1 Attack in RB p27 and as -1 damage in IS p26; the result is the same number, and the IS adds the two conditions (same column, nobody at or past the centerline).
* **Skill today:** the pull list names "Arrow Tower ×1; Gate ×1; Walls ×3" (correct, `rulebook` p4) but gives no placement. **Proposed addition to `learned-notes.md`:** "Siege: Walls and Gate on the centerline, defender chooses the Gate space (Astrologers Answer p. 5); Arrow Tower outside the board, hit only by spells or Ranged attacks, falls with the last Wall/Gate (Introduction Scenario p. 25-26)."

#### R-14 Ranged units: pinned units and the combat penalty

* **Severity:** Medium. **Kind:** clarification with one loose wording. **Basis:** [X].
* **Sources:** `rulebook` p27, p31 - a Ranged unit may attack and then move up to 1 space, never attack after moving; with no enemy adjacent it may shoot anything; penalty (roll 2 Attack dice, use the lower) against an adjacent unit or from backline to backline. `intro-scenario` p24 - a Ranged unit that starts next to an enemy and wants to attack must attack an adjacent enemy; the penalty also applies when a Ranged unit retaliates. `astrologers-answer` p7, p11 - a pinned Ranged unit may "either attack an adjacent unit or move"; it stays a Ranged unit for all effects.
* **Resolution:** pinned Ranged unit: attack an adjacent enemy (with penalty) and then, as usual, move up to 1 space - or just move. AA's "either ... or" is read as listing the two possible starts of the activation, not as forbidding the 1-space move after the attack; the stricter "move or attack" rule belongs to the Battlefield board (R-35). Penalty also on retaliation (IS p24).
* **Skill today:** silent. **Proposed entry:** "Ranged unit with an adjacent enemy: it may only target adjacent enemies; combat penalty applies, also when it retaliates (Introduction Scenario p. 24; Core Rulebook p. 27; Astrologers Answer p. 7, 11). Confidence: interpretation for 'attack then move 1'."

#### R-15 Defense and Morale tokens: small refinements

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** Defense - `rulebook` p30 (token discarded at the start of the unit's next activation; it cannot defend again in that activation), `intro-scenario` p25 (same, phrased as "cannot take the defense action two turns in a row"; Neutral Units never defend). Morale - `rulebook` p10 (one Positive token at a time; Necropolis ignores Morale effects), `intro-scenario` p21 (a second Positive Morale may be taken after spending the first on the spot; a second Negative Morale makes you discard your hand at the end of your turn; Necropolis can neither gain nor lose Morale).
* **One narrower wording:** the Positive Morale action "Reroll 1 die" (`rulebook` p10, p40) reads "Reroll a die you've just thrown" in `intro-scenario` p21. Neither book says whether a die rolled by an opponent may be rerolled; the app shows the IS wording and marks the opponent's die as not defined.
* **Resolution:** consistent; use the IS wording as the plainer one.
* **Skill today:** silent. No skill change needed beyond the app's reference text.

#### R-16 Quick Combat gives no Experience; Secondary Hero uses the Main Hero's level

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p32 - Quick Combat when the Hero's level is at least 1 above the Field Difficulty; the Experience table gives nothing for a difficulty below your level. `intro-scenario` p15 - says outright that a Quick Combat gives no Experience. `astrologers-answer` p5 - a Secondary Hero uses the Main Hero's level for Quick Combat; p4 - a Secondary Hero's Treasure-die Experience result is ignored.
* **Resolution:** consistent.
* **Skill today:** silent. No skill change needed.

#### R-17 Trading Post: one of two services per visit

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p23, p36 - exchange resources by the Trade Table "or" remove 1 card from hand for 1 gold; Specialty, Statistic, starting Ability and Magic Arrow cards cannot be removed. `intro-scenario` p29 - not both in a single visit. `mb-rampart` p3 (War Machines) - buying a War Machine at a Trading Post also uses up the visit. The Trade Table is printed in `rulebook` p36 and on the back cover of `mb-core` (p32).
* **Resolution:** one service per visit; a further visit while standing there costs 1 MP (R-11).
* **Skill today:** "the Core Mission Book supplies the difficulty/Trade tables used later" (`setup-manifests.md`) - correct. No change needed.

#### R-18 Hiring a Secondary Hero with the Population token

* **Severity:** Low. **Kind:** inconsistent wording. **Basis:** [X].
* **Sources:** `rulebook` p11 - pay 10 gold "while expanding your army using the Population token". `intro-scenario` p21 - hiring is done "instead of" Recruiting or Reinforcing. `astrologers-answer` p5 - lists hiring "or" recruiting.
* **Resolution:** unresolved in strict terms. The two later texts both read as either/or; the app should present "one Population action per round: units or a Secondary Hero" and mark it as the newer wording.
* **Skill today:** silent. **Proposed entry (Open Cases):** "Population token: units and a Secondary Hero in the same use? Core Rulebook p. 11 'while expanding your army'; Introduction Scenario p. 21 'instead of'; Astrologers Answer p. 5 'or'. Status: open; default: either/or."

#### R-19 Card timing in Combat: Activation and Ongoing cards, Instant cards, and how long Ongoing effects last

* **Severity:** Medium. **Kind:** (a) contradiction between the Rulebook and the Introduction Scenario; (b) loose wording in AA; (c) two statements inside the Rulebook. **Basis:** [X]; [I] for the defaults.
* **Sources**
  * (a) `rulebook` p30 - cards with the Activation or Ongoing symbol may be used only during the activation of one of your units, "but before an attack is made"; p31 puts that decision at step 3 of an activation, after the movement step. `intro-scenario` p23 (general rule) and p17 (Magic Arrow in the walkthrough) - such a card "must be played at the start of your unit's activation". By the Rulebook a unit may move first and then get the card; by the booklet it may not. AA does not address the point.
  * (b) `rulebook` p30 - Instant cards at any time except between an attack roll and its resolution. `astrologers-answer` p6 - "must be played before the attack roll"; but p5 allows Instant cards between an attack and the retaliation, and has Resurrection played when a unit's HP reaches zero.
  * (c) `rulebook` p13 and p40 - an Ongoing effect lasts until it is used up or until the player who played it starts their next turn; p30 - until the end of the Combat or until used up. `intro-scenario` p23 repeats the p13 wording. The two differ when a Combat ends before the owner's next turn begins (for example a second Combat in the same turn).
* **Resolution:** (a) open - no official text settles it. Default for the app: teach the booklet's order (card first, then move, then attack), because that order is legal under both texts, and show a note that the Rulebook also allows the card after the move. (b) Rulebook wording; the AA sentence is about cards meant to change that attack. (c) open; default [I]: an Ongoing card played in a Combat ends with that Combat (p30 is the Combat-specific rule), an Ongoing card played on the map follows p13.
* **Skill today:** silent. **Proposed entry (Open Cases):** "Activation/Ongoing cards: Core Rulebook v1.0 p. 30-31 allows them any time in the unit's activation before the attack (also after moving); Introduction Scenario v1.0 p. 23 requires the start of the activation. Interpretations: `rulebook-window` and `start-of-activation`. Status: open; temporary ruling suggested: start-of-activation (legal under both)."

#### R-20 Small slips inside Astrologers Answer

* **Severity:** Low. **Kind:** internal inconsistencies of one booklet. **Basis:** [X].
* **Points:** (a) p8 says a Knowledge card can always return a discarded Ongoing card, p10 says Knowledge works only for Spell cards - use p10. (b) p3 summarises Search (X) more loosely than `rulebook` p13 (only the top card of the discard pile may be taken; look at X cards, keep one) - use the Rulebook. (c) p3 says a bonus "has to" be chosen when re-flagging a Settlement, `rulebook` p24-25 says "may"; the printed reference (p19) is not where the Settlement rule stands. (d) p9 limits Permanent cards to one per player while the cited `mb-rampart` p3 says one per Hero - same in practice, only the Main Hero uses cards. (e) p2: the designers' letter calls the booklet optional and the rulebooks accurate, yet five answers change Rulebook rules (R-01, R-02, R-06, R-07, R-08); the priority list on p3 does not say where the booklet itself stands.
* **Resolution:** as noted per point. For (e): treat an explicit AA answer as ruling for its exact question - this is also what the skill's authority order does.
* **Skill today:** "1. A current official erratum, FAQ, or Designers' Commentary entry that explicitly addresses the exact issue." - adequate. No change needed.

#### R-21 Who starts: four different methods in four books

* **Severity:** Info. **Kind:** different procedures, not a conflict. **Basis:** [X].
* **Sources:** `rulebook` p9 step 22 - fastest to name 5 neutral units, or highest Attack die; p8 step 2 - a Resource die decides the choice of faction if players disagree. `mb-core` p3 step 7 - "choose the starting player", no method. `intro-scenario` p9 - each rolls 2 Resource dice, the higher chooses the faction; Necropolis always starts. `tournament-book` p3 - 2 Resource dice, the "highest raw amount of resources" starts and the other player gets a Morale token; no tie rule. `battlefield-rulebook` p4 - "highest result" on 2 Resource dice.
* **Resolution:** scenario or mode text first; otherwise the Rulebook method. The app's setup wizard shows the method of the chosen book.
* **Skill today:** "Necropolis is always the starting player after faction assignment." (tutorial manifest) - correct for that scenario. No change needed.

#### R-42 Elimination countdown: "without a Town or Settlement" or "without your Town"

* **Severity:** Low. **Kind:** different wording, tutorial against Rulebook. **Basis:** [X].
* **Sources:** `rulebook` p35 - unless a scenario says otherwise, a player who stays without a Town or Settlement for 3 full rounds loses and is eliminated; the same happens when the Main Hero is defeated defending a besieged Town and no Town or Settlement is left. `intro-scenario` p26 counts three full rounds played "without your Town"; p29 (Town entry) gives three rounds "to capture a Town". The word "Settlement" does not occur anywhere in the booklet, and it leaves open whether taking the enemy's Town instead of one's own stops the count.
* **Resolution:** general rule = Rulebook p35 (Town or Settlement, any that the player controls). Inside the Introduction Scenario its own victory text applies.
* **Skill today:** the tutorial manifest does not restate the loss condition. No change needed; if a line is added, cite both pages.

### 3.2 Expansion and module rules

#### R-22 Alliance: what allies may hand to each other

* **Severity:** Medium. **Kind:** different wording in the Rulebook and in six expansion books. **Basis:** [X].
* **Sources:** `rulebook` p36 - allied players may exchange Artifact or Spell cards, one card for another, from hand, with Heroes on adjacent fields. `mb-rampart` p4, `mb-fortress` p5, `mb-inferno` p5, `mb-stronghold` p6, `mb-conflux` p7, `mb-cove` p6 (the same text in all six) - allies exchange artifacts between adjacent Heroes and resources freely during either ally's turn; spells are not mentioned, nor "one for one" or "from hand". `mb-naval` p11 (Barbarian Breakout, cooperative) repeats the artifact sentence as a scenario rule. `mb-cove` p7 (Strait of Storms) narrows the resource rule to the sender's own turn - a scenario override.
* **Resolution:** in an Alliance scenario follow the Mission Book (Mission Books rank above the Rulebook, AA p3): artifacts between adjacent Heroes, resources freely. Whether Spell cards may still be swapped under RB p36 is not settled anywhere; default: not, because every Alliance chapter lists artifacts only.
* **Skill today:** `modes.md` describes Alliance turn order only. **Proposed addition to `modes.md`:** "Alliance exchange: artifacts between adjacent allied Heroes, resources freely in either ally's turn (expansion Mission Books, e.g. Rampart p. 4). Core Rulebook p. 36 also names Spell cards, one-for-one from hand - the Mission Books do not repeat this; treat spell exchange as unconfirmed."

#### R-23 Alliance: turn order

* **Severity:** Low. **Kind:** rule exists only in AA. **Basis:** [X].
* **Sources:** `astrologers-answer` p3 - teams alternate until everyone has acted; a team decides which member acts when its slot comes up, so the inner order can change every round. The Alliance chapters of the expansion books give no turn order, seating or starting team.
* **Resolution:** AA.
* **Skill today:** "Teams alternate activations until all four players have acted. When a team activates for the first time in a round, it may choose which teammate acts first" (`modes.md`) - correct. No change needed.

#### R-24 Conflux: what happens to a summoned unit after Combat

* **Severity:** Medium (Conflux). **Kind:** three statements in one book that do not agree. **Basis:** [X] via the extraction of `mb-conflux`.
* **Sources:** `mb-conflux` p5 - the general Summon rule keeps the unit (it joins the owner's unit deck unless stated otherwise); the Summon Spells rule on the same page says a unit summoned by a spell is not added to the unit deck; p6 has a third wording for units summoned by other effects (see `data/scenarios/mb-conflux.json`, `book_issues[0]`).
* **Resolution:** card text first (cards rank highest); for spells use the specific Summon Spells rule (not kept); otherwise the general rule. Mark as "not clearly defined by the publisher".
* **Skill today:** `modes.md` lists "Summon rules, the separate Summoned Units deck, Summon tokens" without detail. **Proposed entry (Open Cases):** "Conflux Summon: are summoned units kept after Combat? Conflux Mission Book p. 5-6 gives a general rule (kept) and a spell rule (not kept). Status: open; default: spell-summoned units leave after Combat."

#### R-25 War Machines: Trading Post price and the Permanent-card limit

* **Severity:** Low. **Kind:** different wording between books. **Basis:** [X] texts; card prices read from guide pictures [V, helper reading].
* **Sources:** `mb-rampart` p3 - at a Trading Post a War Machine costs 3 gold more than at the War Machine Factory and uses up the visit. `mb-cove` p5 and `mb-sg2` p7 - "3 or 4 Gold" more. Each War Machine card prints both prices (read from the content-guide pictures: Catapult 8 / 12, Ballista 7 / 10, First Aid Tent 3 / 6, Ammo Cart 5 / 8, Cannon 10 / 14). Rampart p3 and Cove p5 limit a Hero to one Permanent card; the Cannon carries the Permanent symbol; no book says whether a War Machine blocks other Permanent cards or how many machines a Hero may own.
* **Resolution:** pay the price printed on the card for the place where you buy it (cards outrank books). The ownership question stays open.
* **Skill today:** "Rampart: War Machines and book-specific campaign/scenario rules." **Proposed entry (Open Cases):** "War Machines and the one-Permanent-card limit (Rampart Mission Book p. 3; Cove p. 5): not defined whether a Permanent War Machine blocks other Permanent cards. Prices: use the two prices printed on each card."

#### R-26 Random Town: two ways to choose the defending faction

* **Severity:** Low. **Kind:** rule replaced in a later book. **Basis:** [X].
* **Sources:** `mb-inferno` p3 (2022) - every player rolls 2 Resource dice; the highest "raw sum of resources" chooses a faction not in the game. `mb-sg2` p7 (2024) - draw one Town card from the Town deck after removing the factions in play. Both give the same garrison (1 Pack Bronze, 2 Packs Silver, 2 Few Gold) and both forbid the Arrow Tower card.
* **Resolution:** with the Town cards of the Additional Content set (Pavel owns them, `sg-regular`) draw a card; without them use the dice. Either is official.
* **Skill today:** `modes.md` lists "Town cards and Random Town" under Additional Content. No change needed beyond naming both methods.

#### R-27 Monoliths, Subterranean Gates and Time tokens: rules with holes

* **Severity:** Medium (Stronghold, Conflux, Additional Content). **Kind:** incomplete or inconsistent rules. **Basis:** [X] via the book extractions.
* **Points**
  * Monoliths: `mb-conflux` p3-4 gives 12 tokens without a breakdown and two placement sentences that pull apart (as the layout indicates / as the player wishes); layouts draw the markers in gaps between tiles (p14-15, p34). `mb-sg2` p5 speaks of Monolith models, its scenarios ask for tokens (p20, p37), and it does not say whether travel costs Movement Points, ends the move or is optional.
  * Subterranean Gate: `mb-stronghold` p4 covers only the case where the surface tile is found first; it never says whether Dungeon tiles count as Subterranean, although scenarios put the Gate between such tiles (p24, p29). `mb-sg2` p3-4 lists "4 x Subterranean Gate model" but describes a two-part token.
  * Time tokens: `mb-stronghold` p4, `mb-conflux` p4, `mb-cove` p4, `mb-sg2` p6 all count down a "total value" without ever giving the value of a token.
* **Resolution:** follow the scenario layout where one exists; otherwise the table decides and the app says so. For Time tokens the app offers its own round countdown instead (the rule itself calls the tokens an optional aid).
* **Skill today:** modules are listed by name only. **Proposed addition to `modes.md`:** "Monolith travel cost, Subterranean status of Dungeon tiles and the value of a Time token are not defined in the official books (Conflux MB p. 3-4, Additional Content MB p. 5, Stronghold MB p. 4). Record a procedural table choice before play."

#### R-28 Campaigns and the difficulty level

* **Severity:** Medium (all solo campaigns). **Kind:** missing rule. **Basis:** [X].
* **Sources:** `rulebook` p9 step 16 and p35 - players choose a difficulty; it sets the Starting Bonus and the column of the Field Difficulty Level Table. `mb-core` p18-20 (campaign chapter) never mentions difficulty, prints its own bonus choice per scenario, and p19 names the three AI card types without giving a deck recipe per difficulty. `mb-sg` sends the reader eight times to the Rulebook table (p9, 12, 13, 16, 20, 32, 36, 39) without naming a column. `mb-rampart` and `mb-fortress` have no campaign rules chapter at all; `mb-fortress` p20 mentions a "Difficulty Setting" once. `mb-stronghold` p12 and p31 use difficulty without a rule for choosing it; `mb-naval` p6 ties the number of Stack tokens to an undefined "game difficulty level". `intro-scenario` p23 states Normal for the tutorial.
* **Resolution:** the general setup rule applies: the player picks a difficulty and uses that column; the scenario's own bonus list replaces the Starting Bonus of the table. The app asks for the difficulty in every campaign setup and notes that the books leave it to the player.
* **Skill today:** "Difficulty: **Normal / normální** when the tutorial proceeds to random Neutral Units." - correct for the tutorial; nothing on campaigns. **Proposed addition to `guided-play.md` (session pin table):** a row "Difficulty | chosen by the players unless the scenario fixes it; campaign books do not prescribe one".

#### R-29 Campaign hero change: "step 3" should read "step 2"

* **Severity:** Low. **Kind:** wrong internal reference, repeated in three books. **Basis:** [X].
* **Sources:** `mb-stronghold` p14, `mb-cove` p13, `mb-sg2` p22 - the paragraph on changing Hero between scenarios swaps the Statistic cards and the level 1 Specialty card "in step 3", but those cards are set aside in step 2 of the numbered list. The same paragraph mentions "Empowered Statistic(s) cards", which only the Inferno box contains.
* **Resolution:** read as step 2.
* **Skill today:** silent. No change needed.

#### R-30 Two different locations called "Cyclops Stockpile"

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-stronghold` p32 - a field with a Neutral Army reinforced by 2 Gold-tier Cyclopes, reward 4 Resource dice. `mb-naval` p9 - a Creature Bank guarded by 4 Cyclopes paying 8 Building Materials and 2 Valuables.
* **Resolution:** use the definition of the book whose component (tile field or Creature Bank token) is in play. The app keys locations by product.
* **Skill today:** silent. No change needed.

#### R-31 Cove: Whirlpools with two tokens

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-cove` p3 defines travel only for three Whirlpool tokens; Strait of Storms (p7) uses two and prints no travel rule; campaign scenario 2 (p29) uses two and adds its own sentence. p4 sends the reader to p34 for the new locations; the chapter is on p35-37.
* **Resolution:** with two tokens a Hero entering one moves to the other [I]; say so as our reading.
* **Skill today:** silent. No change needed.

#### R-32 Naval Battles: open points

* **Severity:** Medium if the set is owned (ownership is unresolved, see BOX-MAPPING). **Basis:** [X].
* **Points:** `mb-naval` p3 introduces Naval Combat as optional for scenarios with Sea tiles, but none of its three scenarios uses Sea tiles (p14 imposes it by a timed event on edge fields). p6: Stack-token count depends on an undefined difficulty; p5 against p6: a reward unit gets one Stack token when gained / a random one before every Combat. p5: Creature Bank placement has no rule for a tile without a blocked field. p2: 50 Creature Bank Unit cards listed, 12 banks x 4 guards = 48 needed. Components: Mission Book p2 lists 2 neoprene Combat boards, the Content Guide p7 lists 1 (finding D-10).
* **Resolution:** none official; the app marks Naval Battles content as "not confirmed as owned" and shows these points as open.
* **Skill today:** "Use only when ownership of the separate Naval Battles set is confirmed." - appropriate. No change needed.

#### R-33 Schools of Magic: "every spell has one School" and Magic Arrow

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-fortress` p4, `mb-inferno` p4, `mb-sg2` p8 - every Spell card belongs to one of four Schools; a note directly below says Magic Arrow belongs to all four (`mb-sg2`: it counts for one School at a time). `astrologers-answer` p10 - a Basic spell shows one School symbol, an Expert spell four; Magic Arrow shows four different ones.
* **Resolution:** Magic Arrow is the stated exception.
* **Skill today:** silent. No change needed. (The School per spell is printed on the cards and was not transcribed - gap G-6 in COMPONENTS.md.)

### 3.3 Battlefield expansion

#### R-34 Battlefield: Expert uses during the big Combat

* **Severity:** Medium (Adventure and Skirmish modes). **Kind:** contradiction inside one page. **Basis:** [X].
* **Sources:** `battlefield-rulebook` p9 - sentence 1: the Expert limit counts per Combat round, not per whole Combat; sentence 3: at the end of each Combat round a player recovers 1 Expert use up to the Hero's limit. A Hero with limit 3 who spends 3 in round 1 has 3 again by the first sentence and 1 by the third. p6 calls Expert uses "single-use" during the Adventure and "renewed" when the Combat starts. p12 (regular games) has no such block.
* **Resolution:** unresolved. The spend-and-recover reading (start with the full limit, regain 1 per Combat round) is the only one that gives sentence 3 a meaning [I]. In regular games on the Battlefield board the Core limit per game round stays (`rulebook` p12).
* **Skill today:** `modes.md` describes the three Battlefield routes, no combat detail. **Proposed entry (Open Cases):** "Battlefield Rulebook v1.0 p. 9: Expert limit 'per Combat round' versus 'recover 1 Expert at the end of each Combat round'. Interpretations: `full-refresh` and `recover-one`. Status: open; choose before the battle."

#### R-35 Battlefield: deliberate differences from the Core Game, and what is left unsaid

* **Severity:** Medium. **Kind:** module rules that replace Core rules; several gaps. **Basis:** [X]; board size counted on pictures [V, helper reading].
* **Differences (intended):** hex board instead of the 4 x 5 board; a Ranged unit may "either move or attack" (p9, p12) instead of attack-then-move-1 (`rulebook` p27); Ranged penalty against an adjacent unit or a unit 8 or more hexes away (p9) instead of backline-to-backline; up to 7 units in Adventure and in Skirmish LARGE (p6, p10) instead of 5; no round limit and no MP payment against Neutral Units on the board (p11); Siege uses 4 Wall and 1 Gate pieces and no Arrow Tower (p12-13); Positive Morale cards, up to 2 (p5); an Initiative token breaks ties (p9, p12).
* **Gaps:** board size is never printed (counted: 9 rows of 13 hexes, deployment zones of 18 hexes - unverified against the board); how many Obstacle tokens each player places (p8, p11); adjacency on hexes (answered only in AA p6); "highest result" on 2 Resource dice for the first player with no tie rule (p4); the unit limit in regular games on the board; which Gold units fight in Skirmish SHORT and MEDIUM (p10); who controls Neutral Units on the hex board (p11); whether the -1 Attack against units behind walls still applies.
* **Resolution:** play the printed differences; for the gaps record a procedural table choice. The app lists both groups on the Battlefield screen.
* **Skill today:** "Players develop for 9, 13, or 16 rounds ... then resolve one Battlefield Combat" and the Short / Medium / Large templates - correct (p6, p10). **Proposed addition to `modes.md`:** "Battlefield changes Core combat: Ranged units move or attack, penalty at 8+ hexes, up to 7 units in Adventure/Skirmish LARGE, no Arrow Tower. Board size and number of obstacles are not printed (Battlefield Rulebook p. 8-12)."

### 3.4 Tournament Book

#### R-36 Tournament: the first-round mulligan (the skill's EC-2026-001)

* **Severity:** Medium (tournament play). **Kind:** rule that cannot be applied as printed. **Basis:** [X].
* **Sources:** `tournament-book` p4, Additional Rule 3 - at the start of the first round each player may once shuffle the hand back into the deck and draw a new starting hand. `rulebook` p9 (setup steps 11-14) deals no hand; p10 - cards are first drawn at the start of a player's own turn, up to the hand limit (4 at level 1, p12).
* **What follows:** at the literal moment "start of the first round" no player holds a hand, least of all the second player. The rule can only work once a hand exists, i.e. at the start of each player's first turn after the normal draw. The Tournament Book does not say this, and no other official text does.
* **Resolution:** keep as unresolved, as the skill does. Our reading: the option is used once per player right after the first draw of that player's first turn. The community rewrite v2.0.1 words it the same way but adds the discard pile to the reshuffle - that addition is not in the official text.
* **Skill today:** "`official-literal`: resolve once at the start of Round 1 using only the starting hand, as printed in Tournament Book v1.0." **Proposed change to EC-2026-001:** add under "Official clarification status": "Core Rulebook v1.0 p. 9-10 deals no hand before a player's first turn, so no 'starting hand' exists at the start of Round 1. Interpretation 1 can therefore only be applied at each player's first draw; it then differs from interpretation 2 only in whether the discard pile is included." Keep status open.

#### R-37 Tournament: other open points

* **Severity:** Low to Medium. **Basis:** [X].
* **Points:** p3 demands three times that tiles be placed by the Core "Map Tile Placement" rules, which need a Hero next to the tile and two neighbouring tiles (`rulebook` p19) - impossible while the map is being built. p3: no tie-breaker for Victory Points; 4 VP for the enemy Main Hero once per scenario, 2 VP for a Secondary Hero without limit. p3-4: the second player's compensation and Additional Rule 5 rely on a Morale token, which the Necropolis faction cannot use (`rulebook` p10). p5-8: no difficulty or Starting Bonus is named for the three scenarios. p5-7: pictured centre tiles and the tile lists overlap unclearly; p9: in the Scenario Creator the first to meet a Victory Condition wins, in the tournament pages it only ends the game.
* **Resolution:** none official; an organiser must announce rulings. The app shows the three scenarios with these notes.
* **Skill today:** "Tournament is the official 1v1 format with map construction, VP scoring, optional rules, and scenario-specific constraints" - correct. **Proposed entries (Open Cases):** one stub each for "VP tie", "Morale-token compensation for Necropolis" and "difficulty in Tournament scenarios".

### 3.5 Scenario texts

#### R-38 Scenario pages whose own numbers or lists do not agree

* **Severity:** Medium for the scenario concerned. **Kind:** slips inside a scenario. **Basis:** [X] via the scenario extractions; each line is also in the scenario's `issues` list in `data/scenarios/*.json`.

| Book, scenario | Page | What does not fit | What we suggest |
|---|---|---|---|
| `mb-conflux` Troubled Walking on Clouds | p19, p20 | length 13 rounds, but the timed events make the player lose at the end of round 12 | play to the end of round 12 (the event is the more specific text); flag it |
| `mb-conflux` Troubled Walking on Clouds / Master of the Elements | p19, p38 | the Tower Far-tile pool is "#F1-#F3" in one and "#F1-#F3, #F7" in the other, otherwise identical lists | use the list of the scenario being played |
| `mb-conflux` Too Many Monsters | p13 | "3 sectors, one per player" but both layouts put every Starting tile in sector 1 | follow the layout picture |
| `mb-sg2` Crimson and Clover | p20 | a winner is named at the end of round 14, and "all players lose" if the condition is not met by then | unresolved; decide before play |
| `mb-sg2` Strike the Iron While It's Cold | p32-33 | the Lose paragraph is garbled (the Town clause hangs on the retreat sentence) and clashes with rules that let Towns fall | read: lose when the countdown started by 2 fallen Towns runs out |
| `mb-sg2` Keepers of Sorrows | p36 | starting Building Materials not printed; Phoenixes listed twice | unknown - gap |
| `mb-sg2` Loss of Innocence | p18 | the intro speaks of "you and your ally" in a 3-player scenario without an alliance rule | ignore the intro sentence |
| `mb-sg` Master | p20-21 | starting Gold not printed; a lost Combat is not a loss condition, unlike the scenario before | unknown - gap |
| `mb-sg` Duke Alarice | p24, p26 | three Near tiles in all, yet after the second one the story asks to discover "the remaining two" | discover the remaining one |
| `mb-sg` Blood Thirsty | p12-15 | 10 rounds but no round-10 event; "Dungeon Enemy Hero" where Castle and Necropolis models are used | play to the end of round 10 |
| `mb-sg` Rust Dragons / Faerie Dragons | p30, p33 | playable only with Fortress / Rampart; the book does not say how the campaign continues without them | Pavel owns both |
| `mb-rampart` Final Peace | p16 | win needs all Enemy Armies beaten; the round-13 event names only Lord Fayette | the Win/Lose box governs |
| `mb-fortress` March of the Undead | p16-17 | win by Flagging all Settlements and Mines; the round-12 event makes defeat depend on the Enemy Army | both conditions apply |
| `mb-fortress` Burning of Tatalia | p21 | three Enemy Heroes listed, "both" placed with two models | Lord Haart has no model |
| `mb-fortress` Arrogance / Search for the Grail | p6, p8 | a rule for "two tiles with the Grail" where the setup allows only one | the rule cannot trigger |
| `mb-core` Homecoming | p20-21 | start tile "already discovered" in the text, face down in the layout | the text governs |
| `mb-core` Unholy Quest / Gelea's Champions | p16, p12 | Obelisk condition for the Dragon Utopia worded per Hero in one, per faction in the other | use each scenario's own wording |
| `mb-stronghold` Gathering the Legion | p23 | needs 3 Legion cards "if you have them"; Core + Stronghold contain exactly 3, the other two are in Rampart and Fortress | Pavel owns all five |
| `mb-stronghold` Dwarven Tunnels | p12 | round limits for Normal / Hard / Impossible, none for Easy | Easy is not offered |
| `mb-naval` Island of Fire | p16, p18 | "first resolve" the story effect against "the field is not resolved" | unresolved |

* **Resolution:** per line. The scenario browser shows each note on the scenario's page under "Known slips in the official text".
* **Skill today:** silent (only the Introduction Scenario has a manifest). **Proposed addition to `setup-manifests.md`:** when a manifest is written for one of these scenarios, copy its line into the manifest's "scenario exceptions" field with the page number.

#### R-39 Scenario rules that override Core rules on purpose

* **Severity:** Info. **Basis:** [X].
* **Examples:** `mb-cove` p9 and p11 (With Sword and Fire, Blazing Archipelago) allow the Might and Magic deck to be used when a player pays Gold for the defence of their own Faction Town - the Rulebook (p17) forbids cards there. Many scenarios forbid Secondary Heroes (`intro-scenario` p21; `mb-cove` p9, p11). `mb-core` campaign scenarios place Enemy Heroes on Obelisk or blocked fields (p24, p27) although the solo rules put them in their Town (`rulebook` p33). `mb-stronghold` p14-16: AI Heroes move after the player and share reshuffled AI decks.
* **Resolution:** scenario text wins inside its scenario (AA p3; the skill's rule 2). The wizard lists such overrides in the last setup step.
* **Skill today:** "Treat explicit scenario text as controlling only within that scenario." - correct. No change needed.

### 3.6 Language versions

#### R-40 Czech companions were only sampled

* **Severity:** Info (coverage limit). **Basis:** [X] for the one point checked.
* **What was done:** the Czech Rulebook text was extracted and used for the glossary and for spot checks. One difference of substance was seen: the Czech text adds "ortogonálně" to the unit-movement rule (see R-09) - it agrees with the later English booklets. The other 14 Czech companions were not opened; only their URLs were verified (`data/sources.json`).
* **Resolution:** the app's Czech texts are our own; Czech official terms come from the Czech Rulebook (`data/glossary.json`). A full Czech/English comparison is future work.
* **Skill today:** "Use current Czech companions for Pavel's table-facing terminology, then compare the English text when translation or a card name is ambiguous." - sound. No change needed.

### 3.7 Open points inside single books

The extraction of each book also logged every place where one book is unclear by itself (no second source to compare with). They are findings of one kind and share the same answer:

#### R-41 Points a single official book leaves undefined

* **Severity:** Low to Medium, by point. **Kind:** unclear or missing rule, no conflicting source. **Basis:** [X]; the full text of every point, with a short quote where useful, is in the `issues` / `book_issues` lists of the data files named in the tables below.
* **Resolution (same for all):** play the printed text; where it is silent the players agree on a procedure before it matters. The app shows the point on the relevant screen as "not defined by the publisher" and never invents a ruling.
* **Skill today:** "Create an open stub as soon as Pavel reports a concrete ambiguous interaction." (`edge-cases.md`) - adequate; no advance entries needed. **Suggested fix:** none beyond linking this list from `edge-cases.md` as a research aid.

| Document | Points logged | conflict | unclear | missing | reference / layout | typo | other notes | Full list |
|---|---:|---:|---:|---:|---:|---:|---:|---|
| Astrologers Answer (`astrologers-answer`) | 35 | 7 | 22 | 3 | 1 | 2 | 0 | `data/faq-astrologers-answer.json` |
| Battlefield Rulebook (`battlefield-rulebook`) | 29 | 1 | 18 | 7 | 2 | 1 | 0 | `data/rules-battlefield.json` |
| Tournament Book (`tournament-book`) | 22 | 1 | 14 | 5 | 1 | 1 | 0 | `data/rules-tournament.json` |
| Introduction Scenario (`intro-scenario`) | 25 | 4 | 13 | 2 | 2 | 4 | 0 | `data/rules-intro-scenario.json` |
| Core Mission Book (`mb-core`) | 40 | 6 | 21 | 0 | 1 | 4 | 8 | `data/scenarios/mb-core.json` |
| Stretch Goals Mission Book (`mb-sg`) | 71 | 14 | 42 | 0 | 0 | 6 | 9 | `data/scenarios/mb-sg.json` |
| Rampart Mission Book (`mb-rampart`) | 61 | 10 | 31 | 0 | 1 | 6 | 13 | `data/scenarios/mb-rampart.json` |
| Fortress Mission Book (`mb-fortress`) | 60 | 9 | 31 | 0 | 1 | 5 | 14 | `data/scenarios/mb-fortress.json` |
| Inferno Mission Book (`mb-inferno`) | 28 | 7 | 15 | 0 | 0 | 3 | 3 | `data/scenarios/mb-inferno.json` |
| Stronghold Mission Book (`mb-stronghold`) | 43 | 4 | 29 | 0 | 1 | 1 | 8 | `data/scenarios/mb-stronghold.json` |
| Conflux Mission Book (`mb-conflux`) | 50 | 7 | 24 | 0 | 3 | 5 | 11 | `data/scenarios/mb-conflux.json` |
| Cove Mission Book (`mb-cove`) | 56 | 6 | 32 | 0 | 1 | 5 | 12 | `data/scenarios/mb-cove.json` |
| Additional Content Mission Book (SG2) (`mb-sg2`) | 51 | 11 | 25 | 0 | 3 | 2 | 10 | `data/scenarios/mb-sg2.json` |
| Naval Battles Mission Book (`mb-naval`) | 33 | 5 | 17 | 0 | 1 | 0 | 10 | `data/scenarios/mb-naval.json` |
| **Total** | **604** | **92** | **334** | **17** | **18** | **45** | **98** | `REVIEW-ISSUE-LOG.md` |

Every point is listed one per line, with page and kind, in **`REVIEW-ISSUE-LOG.md`** (generated from the data files). The mission-book counts include the points logged for each scenario. "Other notes" are mostly cross-checks that came out clean (for example: every table of contents was compared page by page) and remarks about the extraction itself.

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

## 7. Limits of this review

What could not be checked, and what follows for the app. Nothing below was filled in by guessing.

| # | Limit | Consequence | How to close it |
|---:|---|---|---|
| 1 | **Card texts** (Spell, Artifact, Ability, Specialty, Statistic, Astrologers Proclaim, Event, War Machine, AI and Adventure cards) are shown in the content guides only as small pictures. We have names and counts (`data/components.json`), not the effects. | Rulings that depend on a card's wording (25 Astrologers Answer entries) are recorded as the booklet gives them. The app can list cards and cite rulings, but cannot show card effects. | Read the physical cards; the texts would then be summarised in our own words. |
| 2 | **Unit ability symbols** were not recorded when the unit cards were transcribed (`data/units.json` has a short ability summary where legible, no symbol). The **Pack side** of the double-sided faction Unit cards is not pictured in any official PDF (the guides show one side), so its values are missing for all 71 cards. | The scope of R-02 cannot be listed unit by unit; the unit reference shows the Few side only. | Check the physical unit cards for the Attack Action symbol; photograph or type in the Pack sides. |
| 3 | **Town-board building effects** are not legible in the guide pictures; names and costs are (`data/town-buildings.json`), some names only partly. | The town reference in the app shows costs, not effects. | Read the ten Town Boards. |
| 4 | **Player's Aid sheets** are shown only at about 150 x 210 pixels (D-22). | The printed reference behind "no income in round 1" (R-05) is unverified. | Photo of both sides of one sheet. |
| 5 | **Czech companion PDFs**: only the Czech Rulebook was opened (R-40). | No statement about translation differences in the other 14 files. | A later Czech/English comparison. |
| 6 | **Scenario map layouts** were recorded as tile lists, counts and notes, not as exact geometry. | The app describes a layout in words and links to the page; it cannot draw it. | Hand-made layout diagrams per scenario (own drawings). |
| 7 | **Publisher URLs** were checked by an automated HEAD request on 2026-12-30 (44 URLs, all answered 200). The downloads landing page refused the automated client (403) and was not read. | A file added or replaced on the landing page since the skill's registry date would not be noticed. | Open the landing page in a browser before release. |
| 8 | **Five files in the skill's local archive are not byte-identical to the registry hashes** (S-12). We reviewed the local files. | If the published files differ in content, a finding for those five guides could be out of date. | Re-download and compare. |
| 9 | **Community sources** (rules rewrite, wiki, forum threads) were not reviewed; they are not official. | None for this review. | - |
| 10 | **Physical components** were not seen at all; everything about Pavel's boxes comes from the skill's records and the inventory document. | Box locations carry a confidence label (`BOX-MAPPING.md`). | The photo list in `BOX-MAPPING.md` section 9. |

## 8. Questions only Pavel (or the boxes) can answer

Ordered by how much they help the app.

| # | Question | Finding | Why it matters |
|---:|---|---|---|
| 1 | Which dice are yellow and which are grey in the box - the ones with resource faces or the ones with treasure faces? | D-16, S-04 | the first game is taught from the booklet that draws them the other way round |
| 2 | Do the Inferno Far tiles carry F16-F18, the Conflux Starting tile S8, the Cove Near tile N22? Are the backs of #F11-#F13 Far backs? | D-01, D-02, D-04, D-05 | tile pulls in every setup that uses them |
| 3 | What is the top card of the Gold Neutral deck in Box 1 - is it really "Behemoths"? | S-05 | either a misreading or Box 2 neutral cards are already mixed in |
| 4 | Both sides of the two Conflux and two Cove Hero cards, and of the Stronghold Battle Mage card. | S-06 | the Hero list of Box 2 |
| 5 | Is Naval Battles owned? If yes: one neoprene Combat board or two? | R-32, D-10 | decides whether its three scenarios are shown as playable |
| 6 | A photo of both sides of a Player's Aid sheet. | D-22, R-05 | verifies the round-1 income reference |
| 7 | Inferno miniatures: 9 or 10? Additional Content miniatures: 67 or 69? | D-08, D-07 | inventory counts |
| 8 | Box 2: number of token sheets and tokens, the ten unit leaflets, the "20 Plastic Markers". | D-12 | inventory counts; 322 printed against 304 in the guides |
| 9 | Colour of the Paralyze/Defense plastic tokens (the audit says yellow, the guide says black). | D-15, S-11 | the app's token legend |
| 10 | Which units show "ignore Retaliation" with the Attack Action symbol? | R-02 | scope of the one FAQ answer that contradicts the tutorial |
| 11 | Table preferences for the open rules: R-03 (defeat by Neutral Units), R-18 (Population token and Secondary Hero), R-19 (card timing), R-24 (Conflux summons), R-34 (Battlefield Expert uses), R-36 (Tournament mulligan). | as listed | the app stores a "table ruling" per open point; defaults are proposed in each finding |
