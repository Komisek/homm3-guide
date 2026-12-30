## 16. Content pipeline

[decision PD-4] The pipeline is built around one rule: **original wording in, citation attached, copied text out.**

### 16.1 Stages

| # | Stage | Input | Output | Who / how |
|---:|---|---|---|---|
| 1 | **Source registry** | publisher's download page | `sources.json`: URL, pages, version, hash per document, Czech companion URL | script + manual check of the downloads page |
| 2 | **Extraction** (this phase) | official PDFs, read locally | `analysis/data/*.json`: facts, page references, paraphrased notes, issue logs | done for all 29 English documents; see `data/README.md` |
| 3 | **Authoring** | extraction data + the cited page open next to the editor | `content/` records with Czech and English texts | a person writes each text in their own words, in both languages, from the facts - not by editing the publisher's sentence |
| 4 | **Automatic checks** | `content/` | pass / fail report | local scripts, section 16.2 |
| 5 | **Review** | each record + its cited page | `provenance.checked_on` set | second reading against the page; for Czech: terminology against the Czech companion |
| 6 | **Packaging** | `content/` | assets in the APK + content version | Gradle task |
| 7 | **Update watch** | publisher's files | list of changed documents | before each release: compare the registry hashes with the published files; a changed file re-opens the records that cite it |

The official PDFs, their extracted text and any page images are **never committed** to the public repository. A developer who runs the checks downloads the PDFs to a local, git-ignored folder; the repository contains URLs and hashes only.

### 16.2 Automatic checks (all local)

| Check | Rule | Fails when |
|---|---|---|
| Schema | every file validates against its JSON schema | a field is missing or mistyped |
| Citations | every rules, FAQ, ruling, scenario and unit record has at least one citation; `doc` exists in `sources.json`; `page` is within the document's page count | a text has no source |
| Ids and links | every `[[id]]`, `related`, `findings`, product id and tile id resolves | a dangling link |
| Both languages | `cs` and `en` present for every text; missing ones are listed, and a release fails above an agreed number | untranslated content ships unnoticed |
| **No copied text** | each English text is compared with the locally extracted official text of the cited document: no shared run of words longer than a set limit (proposal: 8 consecutive words, game terms excluded) outside a `Quote` | a sentence was pasted |
| Quotes | a `Quote` has source and reason, stays under a length limit (proposal: 25 words) and the total per document stays small | quoting replaces summarising |
| Czech terms | official Czech terms from `glossary.json` are used where a term exists; known wrong variants are flagged | terminology drifts |
| Facts | numbers in texts match the `facts` fields and the data tables (for example unit statistics, table cells) | text and data disagree |
| Assets | no image file in the repository other than own vector icons and diagrams; no PDF | official material slipped in |
| Links | HEAD request to every URL in `sources.json` (run by hand before a release; sends no personal data) | a document moved |

The same checks run on the Czech texts against locally extracted Czech companions once those have been read (R-40).

### 16.3 Authoring rules for writers

1. Read the cited page, close it, write the entry from the facts. Then compare.
2. One idea per entry; short sentences; the official term for every game concept (from the glossary), everything else in plain words.
3. Numbers, names and ids exactly as printed. Never round, never "fix" a number - a suspected misprint goes into `known_slips` with the page.
4. If two official texts disagree, describe both neutrally and set `status`; do not pick silently.
5. Never write a rule that has no source. "Not defined by the publisher" is a valid entry.
6. Story text of scenarios is not retold; only instructions are summarised, and spoilers are flagged.
7. Czech and English are written as two texts with the same content, not as a word-for-word translation.

### 16.4 What Phase 1 already delivers to the pipeline

`sources.json` (stage 1) and the extraction files (stage 2) for every official English document; the glossary; the review with its 79 findings; the component and storage data. Missing for stage 3: Czech texts everywhere, card effects, unit ability symbols, building effects, Czech names (REVIEW.md section 7).

## 17. Testing

All tests run locally (`./gradlew test`, `./gradlew connectedAndroidTest`, and the content scripts). No hosted service is required.

| Level | What is tested | Examples |
|---|---|---|
| Content tests | section 16.2 on every change of `content/` | schema, citations, links, both languages, no copied text |
| Unit tests - rules engine (JVM) | pure functions against the extracted tables | round 1 = no income, round 2 = Astrologers', round 3 = Resource with income; hand limit and Expert uses for levels 1-7; Experience steps for lower / equal / higher difficulty; all 28 cells of the Field Difficulty table; the six Trade Table conversions; Quick Combat check; Tournament score rows |
| Unit tests - generators (JVM) | setup-step generator and requirement filter | Introduction Scenario yields the steps of section 4.3; a scenario naming F16-F18 warns about the caption slip; Naval Battles scenarios are flagged for a profile without the product; an unknown location yields "not recorded", never an empty line |
| Unit tests - search | index and query | "utok" finds "útok"; "odvet" finds Retaliation in both languages; "F16" jumps to the tile; alias "SG2" finds the Additional Content Mission Book |
| UI tests (Compose) | main flows on an emulator and on the Pixel | wizard from scenario to last step with state restored after the app is killed; language switch in the middle of a session; combat round with retaliation marks; settings change the visible scenarios |
| Offline test | airplane mode from installation on | everything works except "Open official PDF", which shows a clear message |
| Accessibility pass | TalkBack, 200 % text, dark theme, small screen | no clipped text, every icon labelled |
| Upgrade test | new content version over an old session | user data kept; rulings and storage edits survive |
| Table tests (manual, with the real game) | the app against a real session | 1. Introduction Scenario from box to last round; 2. a Clash scenario with an expansion faction; 3. a campaign scenario with an AI Hero; 4. a siege; 5. put-away with the checklist. Each run produces a list of wrong, missing or slow steps |

Content correctness is the main risk of this app, not code. The table tests and the review stage of the pipeline are therefore release criteria, not optional extras.

## 18. Phased implementation plan

No dates: the phases are ordered by dependency and each ends with something usable. Sizes are relative (S / M / L).

| Phase | Goal | Work | Size | Done when |
|---|---|---|---|---|
| 1 | Analysis (this phase) | review, component catalogue, box mapping, data extraction, this specification | - | delivered |
| 2 | **Decisions and checks** | Pavel answers the open decisions of section 20 and the physical checks of REVIEW.md section 8 (dice colours, tile IDs, Gold deck, Hero cards, Naval Battles, Player's Aid photo) | S | answers recorded; data files updated |
| 3 | **Content foundation** | repository layout with `LICENSE` and `NOTICE`; JSON schemas; check scripts; convert `analysis/data` into `content/`; own icon set v1; write groups A-D of the reference in CZ and EN | L | checks pass; first 40-50 articles reviewed |
| 4 | **Reference app (v0.1)** | app skeleton, navigation, settings (languages, products), Sources and About screens, reference browser, glossary, search, FAQ list | M | a rules question can be answered offline in CZ and EN with a page citation |
| 5 | **Scenarios and setup (v0.2)** | scenario browser and pages for the Core book and the Introduction Scenario; setup wizard; storage helper with the example profile; put-away checklist | L | table test 1 passes |
| 6 | **Round, turn and trackers (v0.3)** | round and turn guide, trackers T-1 to T-9 and T-11 to T-13, session save and restore | M | a full Clash game can be run with the app |
| 7 | **Combat (v0.4)** | combat guide for the standard board, unit browser, table rulings, combat reference; remaining reference groups E-L | L | table tests 2 and 4 pass |
| 8 | **Expansions (v0.5 - v0.8)** | per product: module rules (group M), scenarios, campaign progress; then Battlefield and Tournament | L | every owned Mission Book is browsable and settable up; table test 3 passes |
| 9 | **Public release (v1.0)** | Czech proofreading by a second reader; accessibility pass; link check; legal check of names, notices and store texts; release build and release notes | M | all checks green; notices in place; Pavel signs off |
| later | Card effects, Pack sides, building effects, Czech names, layout diagrams per scenario, Naval Battles in full | depends on reading the physical components | - | - |

Order of content work inside the phases follows what Pavel will play first: tutorial, Core, then Box 1 expansions, then Box 2.

## 19. Copyright and attribution

This section states how the project treats other people's rights. It is a working policy, not legal advice; before the public release it should be read by someone qualified, and telling Archon Studio about the project is recommended [open].

### 19.1 Who owns what

| Material | Owner | How the app uses it |
|---|---|---|
| The board game: rules texts, scenario texts, artwork, graphic design, card and component design | Archon Studio and its licensors. The books print "© 2022 Archon" / "© 2024 Archon" and a Ubisoft trademark notice (`rulebook` p38; `intro-scenario` p31) | not copied; described in our own words; linked |
| The names Heroes of Might and Magic, Might & Magic and related marks | Ubisoft (the books state that the marks are used by Archon under licence) | used only to say what the guide is about; no logo; attribution on the About screen and in `NOTICE` |
| App source code | Pavel Rypien | MIT (`LICENSE`) |
| Our summaries, translations, icons, diagrams | written and drawn for this project | shipped with the app; see 19.4 |
| Pavel's storage records | Pavel | private unless he publishes them as an example profile |

### 19.2 Rules the project follows

1. **No official artwork or scans** - no card images, no component photos, no PDF pages, no logos, no screenshots of the PDFs, not even as thumbnails. Icons and diagrams are our own simple drawings (COMPONENTS.md section 9 lists all 19 visuals and how each is drawn).
2. **No verbatim rules text.** Summaries in our own words in both languages; the pipeline blocks copied sentences (section 16.2). Short marked quotes only where the exact words are the point.
3. **Facts as data.** Unit statistics, costs, counts, ids and page numbers are stored as structured data [decision PD-6].
4. **Cite and link.** Every entry names its official source and page and can open the publisher's own PDF on the publisher's site. Nothing official is redistributed.
5. **No story text.** Campaign narrative is not retold.
6. **Clear status.** "Unofficial fan-made guide" appears on the About screen, in the README, in the store text and on the first-run screen. The app name and icon must not look like an official product: no official logo, no cover art, no title lettering imitation [open: name].
7. **No money.** No ads, no purchases, no donations inside the app [proposal; Pavel's call].
8. **Responsive to the rights holders.** The `NOTICE` invites them to ask for changes or removal; such a request is acted on promptly.
9. **Unofficial sources stay out.** Community texts are not copied either; their own licences would apply.

### 19.3 Attribution texts

* About screen: the sentence of PD-3, verbatim (section 13.1).
* `NOTICE`: section 13.3.
* Each citation chip names the official document; the Sources screen lists all documents with "published by Archon Studio" and the URL.
* Store listing and README: the same sentence, the licence split, and "You need the board game to use this guide."

### 19.4 Still to settle

* **Licence of our own texts and icons.** Pavel's decision covers the code (MIT) and states that the game content belongs to Archon Studio. It does not say under what terms other people may reuse the summaries and icons we create. Options: (a) say nothing beyond the `NOTICE` (all rights in our texts reserved by default, game content Archon's); (b) offer our own texts and icons under a Creative Commons licence "as far as they are ours". We recommend (a) until Archon's position is known [open].
* **Archon's view.** No fan-content policy of Archon Studio was among the sources we read; whether one exists should be checked on their site before release, and the project should be announced to them [open].
* **Store rules.** If the app goes to a store, that store's rules on third-party brands apply in addition.

## 20. Open decisions for Pavel

| # | Decision | Options / our recommendation |
|---:|---|---|
| 1 | App name and icon | a descriptive name that says "unofficial guide" and does not start with the game's title; own icon |
| 2 | Release channel | APK on the project page first; stores later after reading their brand rules |
| 3 | Is Pavel's storage profile public? | recommend: ship the publisher layer for everyone, keep the personal profile as an importable file; publish it as an "example" only if Pavel wants |
| 4 | Year in the MIT copyright line; plain MIT file or MIT plus scope paragraph | recommend the scope paragraph (section 13.2) |
| 5 | Licence of our own texts and icons | recommend: no extra licence for now (section 19.4) |
| 6 | Contact with Archon Studio before release | recommended |
| 7 | Naval Battles: owned or not | decides three scenarios and one rules group |
| 8 | Defaults for the open rulings (R-03, R-18, R-19, R-24, R-34, R-36) | proposals are in each finding; Pavel's table may prefer others |
| 9 | Physical checks (REVIEW.md section 8) | eleven questions; most need one look into the box |
| 10 | Minimum Android version | proposal: Android 8.0 (API 26) |
| 11 | Device backup of user data | on (default Android behaviour) or off |
| 12 | Where mistakes are reported | the repository's issue page once it exists |
| 13 | Community links in the app | recommend: a short, clearly separated "unofficial" list or none |
| 14 | Which language is authored first | recommend Czech and English together per entry, Czech terms from the official Czech PDFs |
