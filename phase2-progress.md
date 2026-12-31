# Phase 2 - progress log

Building the Android app "HoMM3 Board Game Guide (unofficial)" from `analysis/APP-SPEC.md`.
Newest milestone at the bottom. Times are not logged; the git history has them.

## Design decisions taken in this phase

- **Modules:** `content-model` (models, loader, validator, text normalisation) and `rules-engine` (pure game logic,
  setup-step generator, combat, trackers) are plain Kotlin and run in fast JVM tests; `app` holds Compose UI, Room, DataStore.
- **Content pipeline:** `tools/build_content.py` reads `analysis/data/` (never writes there) and our own texts in `content/`,
  and writes `app/src/main/assets/content/`. The generated assets are committed, so a clean checkout builds without Python.
- **Languages:** every text is `{en, cs}`. A missing Czech text falls back to English. Official Czech
  terms come only from `glossary.json`; expansion terms without a verified Czech form stay English.
- **Rulings:** defaults from REVIEW.md, all documented readings offered, the table's choice is stored and labelled
  "table ruling - not official".
- **No emulator on this machine** (ARM64 WSL, no KVM). The app is exercised on the JVM with Robolectric's native runtime
  (real SQLite/FTS, real rendering), which supports ARM64 Linux since 4.18.
- **Not shipped in the app:** quotes from the issue logs, private file paths, notes about the owner's private records.

## Milestones

- [done] Read APP-SPEC, REVIEW, COMPONENTS, BOX-MAPPING, data/README and all data files.
- [done] First commit: `analysis/` + `.gitignore` (checked: only .md/.json/.py, no official files, no secrets). Pushed.
- [done] Project skeleton: Gradle wrapper 8.11.1, three modules, version catalog, `LICENSE` (MIT + scope paragraph), `NOTICE`,
  own launcher icon, manifest without any permission, both build scripts, first test. `./gradlew testDebugUnitTest assembleDebug`: passes.
  - The planned copy of the wrapper from `wifi-analyzer` was part of a command that this non-interactive session refused (it needed an
    approval nobody could give). Nothing of it ran. The wrapper was generated with Gradle's own `wrapper` task instead.
  - `.gitignore` had `keystore*`, which also hid the required example file; one line `!keystore.properties.example` was added.
  - Checked on this machine: Robolectric renders real screens and runs real SQLite FTS4, so UI and search can be tested without an emulator.
- [done] Content pipeline and first content: `tools/build_content.py` (33 generated files), `tools/check_content.py`, `tools/cs_todo.py`.
  Written by hand in `content/`, English and Czech: 115 rule articles in 16 groups, 37 rulings, 25 setup steps, 61 run-time sentences,
  76 storage records, 70 locations, 55 symbols. Formats: `docs/content-pipeline.md`.
  - Checks: 7581 texts, equal numbers in English and Czech (12 reviewed exceptions), links, no private remarks: 0 problems.
  - Copied-text check against the plain text of the official books (local only): runs of 13 or more equal words are only lists of armies,
    cards or tile IDs. Sentences that came close were reworded.
  - Texts that come from the phase 1 data (scenarios, FAQ, tutorial, unit abilities) start in English. Czech versions go to `content/cs/`.
- [done] `content-model` and `rules-engine`, plain Kotlin, 87 JVM tests.
  - `content-model`: classes for all 34 generated files, loader, normaliser for Czech and English, search query, scoring, snippets,
    search documents (campaign spoilers are never indexed). Every link, citation and ID of the shipped content is resolved in a test.
  - `rules-engine`: rounds, income, Experience, Morale, trade, Neutral Unit draws, combat with initiative and damage preview, setup plan for all
    72 scenarios with box and tray, put-away list, rulings with the table's choice, tournament score, campaign progress.
- [done] Czech for everything the player reads: 61 Mission Book scenarios, 3 Tournament scenarios, 198 official answers, the Introduction
  Scenario, component names, 152 unit abilities. Every text was translated from the English data with the official Czech terms and then read once
  against the English. A proofreading by a Czech player who owns the game is still open.
  - Found on the way: 24 English texts from the phase 1 data that were wrong, unclear or a remark for ourselves. They ship corrected; the
    corrections are listed in `content/en-fixes.txt` and `analysis/` itself is unchanged.
- [done] App frame, reference and search, scenarios.
  - One activity, five tabs with their own back stacks, light and dark theme, Czech and English (per-app language on Android 13+, own
    setting below), larger text, page references that open the official PDF at the page in the browser.
  - Rules by subject, open rulings with the table's choice, official answers, glossary, symbols, units, Heroes, Towns, locations, map tiles, diagrams.
  - Full-text search over more than 1400 entries with SQLite FTS4, in both languages at once, with or without diacritics.
  - Scenario list with filters, details, campaigns with results, Battlefield, Tournament, Introduction Scenario.
  - Tests run the real app on the JVM and save pictures of the screens. They found two faults before anybody used the app: the backup file lacked
    its format marker, and the check of imported profiles refused our own bundled one.
- [done] Play tab.
  - One game at a time, saved after every change, with undo. Setup wizard for all scenarios, the Introduction Scenario and the Battlefield modes; it says
    what to take and in which box and tray it lies, with the confidence of the record. A profile without places works too.
  - Round and turn guide with the events of the scenario (campaign spoilers stay closed until they are due), trackers for level, resources, income,
    Morale, Movement Points, moves of the Town, army, flags and notes.
  - Combat guide: draw of the guards, order by Initiative with fair ties, damage helper with both units' abilities, Retaliation, defending, siege with the
    Arrow Tower, Battlefield board with its Initiative token, retreat, surrender, and a result that goes into the trackers as one change.
  - Guards, trade and Tournament score also work without a game. Put away: what is on the table, then box by box in packing order.
  - The values of the Pack sides are not in the data (only the Few sides are pictured). The app says so and lets the players type in the
    numbers of their own cards once; they are kept, backed up and used in every later Combat.
  - Tests play whole games on the JVM: guards into the trackers, a siege that ends with a surrender, a Skirmish, setup to put away. They and the
    pictures found four faults of the engine and the screens, all corrected (for example a side got a second turn after a tie when its first unit was beaten by a Retaliation).
- [done] Boxes tab.
  - The boxes of the storage profile from the top to the bottom with the contents and the confidence of each record, the packing order, the five model
    trays with the official codes (the two slips of the Trays Guides are marked), and a page for each group of components.
  - "Find a component" searches 132 models by code or name and all 1397 lines of the official Content Guides, in both languages, and says
    where the part lies. Catalogue by product with counts, pages and the nine slips of the guides.
  - Places can be recorded everywhere ("recorded by you"); what nobody knows is a list with the reason and the smallest fix.
  - Profile: none, the example, or a file from another owner; export and import through the file picker of the system, without any permission.
  - 863 of the 1397 parts keep their printed English name, because there is no official Czech one.
- [done] More tab, and a walk through the whole app.
  - Settings (language of the app and of the content, text size, theme, defaults), products with presets, table rulings, sources with the day of the last
    check, About with the required sentence in both languages, licences of all libraries generated from the build itself.
  - Backup of all own data to a file and back, end the game, delete everything. All through the file picker, still without any permission.
  - The state of a running game can be shared as plain text, for example for the next evening.
  - A test opens every page of the app (more than 1200, one for each id of the content) in four looks: both languages on a normal phone with the largest
    letters, Czech on a small phone, English with twice the system text size. It looks for crashes, empty pages, unfinished texts, cut texts, words broken in
    the middle and buttons without a name for screen readers. It found no crash and no leaked id, but about 250 names and labels that broke or were cut on
    small screens with large letters; lists, tables, tiles and titles now adapt.
  - The main paths also run on the simulated oldest system (Android 8). That needs one more library of 90 MB from Maven Central for the tests, not for the app.
  - Full storage: a game goes on when it cannot be saved and the app says so; the search says that it is not available, everything else works.
  - A test that failed once in many runs led to a fault in closing the app's databases in the middle of work (only tests close them). Fixed and repeated under load.
  - Android lint: no error; unused texts removed, wrong Czech plurals ("1-6 hráči") corrected.
  - 187 tests: 50 in `content-model`, 82 in `rules-engine`, 55 in `app`.
- [done] Documentation, and corrections found while writing it.
  - `README.md` and `README.cs.md` with pictures of the app itself (drawn by a test, no official artwork), `CHANGELOG.md`, `docs/building.md`,
    `docs/architecture.md`, `docs/ROADMAP.md`, `content/README.md` with the notice.
  - The backup of the device would have missed the latest changes: Android copies one database file, the changes were in a second one. A test proved it;
    now everything is in one file.
  - Restoring a backup is one step that works completely or changes nothing. "Loaded" is only said after it was saved.
  - Setup and Introduction Scenario open at the next open step again after a break.
  - A player without a faction read "choose a Hero of not chosen yet" in the setup. Corrected.
  - New checks: no pictures, scans or PDFs in the project; no Czech word that differs from the official term; `tools/check_links.py` asks by hand whether the
    official documents still exist (all 44 PDFs do, unchanged; four web pages do not answer programs).
  - Any JDK from 17 on works; before, two modules insisted on exactly 17.
  - The optimised release build works (2.5 MB, unsigned, no permission of the platform, no pictures inside).
  - 193 tests: 50 in `content-model`, 83 in `rules-engine`, 60 in `app`.
- [done] The finished app looked at once more from other sides: the optimised release build, landscape, large letters, data of an older version.
  - The optimised classes of the release build were started on the JVM and walked through: setup, rounds, trackers, search, settings, a backup, reading the
    backup of the normal build, a second start, and thousands of random taps. No fault of the optimisation.
  - These walks showed a crash that the normal tests hide, because their test rule lays out a page before its effects run: search could ask for the focus of
    a field that did not exist yet. Fixed; a new test opens every kind of page the other way round.
  - Landscape: a camera or the system buttons could cover texts, the end of a list lay under the buttons of a tablet, and with large letters the fifth
    tab was out of reach. Fixed with tests for both directions, a tablet and very low windows.
  - Sheets and questions scroll now, so that "delete everything" can always be read to the end. Messages about links and a full storage were hidden
    behind an open sheet; they now appear above it.
  - A backup with a value in every field, written by version 0.8.0, is kept as a test file: later versions must be able to read it.
  - 206 tests: 50 in `content-model`, 83 in `rules-engine`, 73 in `app`.

## Final summary

The app is built, tested on this machine and pushed. It is version 0.8.0, not released. It has never run on a real phone, and nobody has played with it yet.

### What is implemented, by phase of APP-SPEC section 18

| Phase | State |
|---|---|
| 1 Analysis | done before; `analysis/` is unchanged |
| 2 Decisions and checks | partly: the decisions given for this phase are followed; the physical checks need the game |
| 3 Content foundation | done: pipeline, checks, own icons and diagrams, 115 articles in 16 groups in Czech and English |
| 4 Reference app | done: search in both languages, 198 official answers, 37 open points (12 can be decided by the table), 218 terms, 198 units, 64 Heroes, 10 Towns, 107 tiles, 70 locations, 55 symbols, settings, sources, About, licences |
| 5 Scenarios and setup | done in code: 72 entries (61 Mission Book scenarios of ten books, 3 Tournament scenarios, 7 Battlefield modes, Introduction Scenario), setup list with box and tray, putting away; table test open |
| 6 Rounds, turns, trackers | done in code: guide, trackers, saved game, undo; no whole game played yet |
| 7 Combat | done in code: standard board, sieges, Battlefield board, unit browser, table rulings; the values of the Pack sides must be typed in once; table tests open |
| 8 Expansions | done in code: all ten Mission Books, 10 campaigns with results, Battlefield, Tournament; table test open |
| 9 Public release | open |

Also there: the box and storage helper with the example profile, five trays with 132 compartments, 1397 catalogue lines, own places, exchange of profiles.

### Checks

- `./gradlew testDebugUnitTest assembleDebug`: successful, **206 tests, 0 failed** (50 `content-model`, 83 `rules-engine`, 73 `app`). The `app` tests run the real app
  on the JVM (Android 15, the main paths also on Android 8) and open more than 1200 pages in four looks.
- Lint: 0 errors, 55 known warnings (39 hints at newer versions, 16 false alarms).
- Content: 7782 texts, 0 problems. It comes out identical when generated again.
- Links: all 44 official PDFs exist and are unchanged. Four other pages refuse programs and must be opened by hand.
- Copied text: long equal runs with the official books are only lists, short functional phrases and one title that players must find.
- A new clone of the repository builds and passes its tests.
- **Not possible here:** a real phone or an emulator, TalkBack by ear, installing the release APK, signing, table tests, a second Czech reader.

### Build outputs (local, not in Git)

- `dist/homm3-guide-debug.apk`, 12.9 MB, by `./scripts/build-apk.sh`.
- `app/build/outputs/apk/release/app-release-unsigned.apk`, 2.5 MB, only as a check. `./scripts/build-release.sh` stops with an explanation, because no key is
  configured. No keystore was made and nothing was signed.

### Commits on `main`, all pushed to `Komisek/homm3-guide`

| Commit | Content |
|---|---|
| `f3e8668` | Add phase 1 analysis: rules review, app specification and game data |
| `67c0d98` | Add project skeleton, licences and local build scripts |
| `c4c596d` | Add content pipeline, authored guide texts (EN and CS) and generated assets |
| `f3460f5` | Add content model and rules engine with tests, Czech scenario texts |
| `127165f` | Czech FAQ, clarifications and Core/Cove books; unit abilities with named icons |
| `8b08198` | Finish the Czech scenario texts, correct flagged English texts, add recorded places |
| `ee97887` | Add the app frame, rules reference, search and scenario screens |
| `6256f6f` | Extend the rules engine: setup by game kind, team forms, round guide, fair ties, sieges, settlement |
| `1efa9bd` | Add the Play tab: setup wizard, round and turn guide, trackers, combat guide, put away |
| `e9d362b` | Name all components in both languages, find parts, general names in the storage profile |
| `f0c4315` | Add the Boxes tab: boxes, trays, find a component, catalogue, open points, storage profile |
| `ce8ffce` | Add the More tab, fit all pages to small screens and large text, survive a full storage |
| `39b98c6` | Keep all user data in one file for the device backup, reopen lists at the next step |
| `5496b7f` | Add READMEs in both languages, changelog, roadmap and developer docs |
| `6f763b6` | Test that data saved by version 0.8.0 stays readable after an update |
| `75edb98` | Open search fields safely, keep pages clear of cameras and system buttons |
| `724438f` | Let sheets and questions scroll in low windows, tell trouble above open sheets |
| the one with this summary | roadmap, progress notes |

No force push, no GitHub release, no workflow, no secret, no official file or picture in the repository.

### Deferred

Everything open is in [docs/ROADMAP.md](docs/ROADMAP.md): what must happen before version 1.0, what is only partly there and why, what was put off. The next steps with
the most use: try the APK on a phone, play the Introduction Scenario with it, answer the eleven questions of `analysis/REVIEW.md` section 8.

### Good to know

- One command of this run was refused, because nobody could approve it: copying the Gradle wrapper from `wifi-analyzer`. The wrapper was made with Gradle's
  own task instead.
- Outside the project, the builds filled the usual caches `~/.gradle` and `~/.m2` (about 290 MB of it are the two Android systems for the tests). Global Gradle settings,
  `work/`, `.venv/` and the skill repository were not changed.
- `.gitignore` got one line, so that `keystore.properties.example` can be committed.
- `analysis-prompt.md`, `phase2-prompt.md`, `phase2-status.txt` and `run-status.txt` are not in Git; whether they should be is for the owner to decide.
