# Phase 3 progress: images, previews and graphics

Started on 31 December 2026 from commit 198a6c4 (version 0.8.0). Target: version 0.9.0.

This file is updated after every milestone. The final summary is at the end once the phase is done.

## Milestones

- [x] M0 Read the code, the analysis and the documentation. The baseline build is green (206 tests, 0 failed; Gradle had nothing to
      do again, so these are the stored results of phase 2).
- [x] M1 Crop map: generator, JSON, contact sheets, visual check, coverage
- [x] M2 Sources: which wikis exist, their terms, which of them may be used
- [x] M3 Downloader, cache, settings, first-run card, zoomable viewer
- [x] M4 Our own graphics: maps of the scenarios, player area, turn and round, combat, setup
- [x] M5 Pictures and diagrams in all parts of the app
- [x] M6 Tests
- [x] M7 Documentation, version 0.9.0, final build and check of the APK

## Notes

### M0: what the official PDFs look like (checked on 31 December 2026)

- 29 English PDFs, 261.6 MB in total. All pages of all files are upright (rotation 0), without a separate crop box, and
  start at the point 0, 0. All are A4, except the Trays Guide of box 2 (578 x 811 points).
- Five local copies (the guides of Stronghold, Conflux, Cove, Naval Battles and Stretch Goals Crystal) have other bytes than the
  files on the publisher's server. The published files were downloaded once each and compared: their SHA-256 values are those of
  the registry, and the texts, the places of all pictures and the dates of change are the same as in the local copies. The crop
  map is made from the published files.

### M1: the crop map

Generator: `tools/measure_pictures.py` (positions from the PDFs), `tools/build_content.py` (`pictures.json`, `figures.json`, `maps.json`), checked by
`tools/check_content.py` and `PicturesTest`. Everything about the format is in `docs/pictures.md`.

Coverage: 2195 pictures of 28 documents (one of the 29, Astrologers Answer, has none that would help). The cover of the Introduction Scenario came last.

| Entries | With an official picture |
|---|---|
| Units | 198 of 198 |
| Heroes | 64 of 64 |
| Towns, buildings | 10 of 10, 70 of 70 |
| Map tiles | 107 of 107 |
| Locations | 70 of 70 |
| Symbols | 55 of 55 |
| Parts of the catalogue (cards, tokens, boards, books, dice, cubes, models) | 1397 of 1397 |
| Trays, compartments | 5 of 5, 132 of 132 |
| Scenarios with a printed map, drawn from data | 65 of 65 (61 Mission Book, 3 tournament, 1 introduction), 77 layouts, 793 tiles |

Visual checks, all on 31 December 2026:

- Contact sheets of **all** pictures, not only of samples, from all 28 documents: units, unit backs, heroes, tiles, towns, buildings, locations,
  symbols, 200 figures, 1397 parts of the catalogue (15 sheets), 7 leaflets, 5 trays with all codes. 25 figures contained a line of text or
  cut something off; they were corrected and looked at again.
- The disagreements between names and pictures were wrong captions of the publisher (8 pages). The names now follow the pictures, with a note.
- All 77 maps were drawn from the data and laid over the printed pages.
- The same 2194 rectangles were rendered with PDFium, the engine of Android. The fingerprints agree: the mean difference per part is at most 0.45 of 16.

Exceptions, explained in `docs/pictures.md`: Pack sides (official only as thumbnails for 49 units), models of the 21 core units (only in the
tray pictures), no map for three players in "The Realm of Chaos".

### M2: sources besides the publisher

- **HoMM3 Board Game Wiki** (https://en.homm3bg.wiki/): the only wiki found for the board game. Fan project; no licence and no terms of use stated, neither on its
  pages nor in its repository. Used only for the 75 Pack sides, by address and on request, with credits and with this fact stated openly.
- **BoardGameGeek**: its terms could not be read by our reader (HTTP 403) and it shuts out automated clients. Permission is not established, so it is not used.
- The wiki has no pictures of models. So the 21 unit models of the core box are shown only in the official tray pictures.
- Details and links: `docs/pictures.md`, section "Sources".

### M3: the download and its pages

- The download is described in `docs/pictures.md`, section "The download in the app". Nothing goes over the network before the user taps "Download".
- Choice per product with the size of what is missing: base game 41 MB, or 43 MB with its pictures from the wiki; booklet of the Introduction
  Scenario 11 MB; trays 2.1 MB. Only free Wi-Fi by default, another network on request, also in the middle of a download.
- It runs as a job of the system, goes on after a restart, continues broken files, and tries only what is missing again.
- An edition of a PDF that looks different is refused as a whole. Single pictures that differ are left out.
- Pages: card on the first screen (also after an update), page "Pictures of the game" (More and Settings), viewer with zoom.
- Tests with a server of our own: 35 for the loader, 8 for the pages, 8 for the system (Android 8 and 15), 4 for the manifest.
- Tried with the real documents on the JVM, see M7. **Not tested: a download on a real phone.** There is no phone and no emulator on this machine.

### M4: our own drawings

- **Maps of all 61 scenarios** (77 layouts with the Introduction Scenario and the tournament maps), drawn from the data in `maps.json`: kind and
  level of every tile, the tiles that the book names, starting tiles with the Hero, gates, Monoliths, Whirlpools, blocked fields, areas of teams.
  The direction of a tile is shown only where the book prints it. The chosen number of players selects the map. The pictures of the tiles
  lie on the drawing when they are on the device.
- All 77 layouts were looked at in the app itself, with and without the downloaded pictures.
- **Exact parts of every setup step** (`kits.json`, `KitFinder`): each step names its parts with picture, number and owner, for every scenario, number of players,
  faction and Hero, for both Battlefield modes and for the Introduction Scenario. What a game leaves open is shown as a choice without a number. The steps for starting
  buildings and starting units have parts of their own now. `KitFinderTest` goes through all scenarios with all numbers of players.
- **Boards**: Town Board with income, tokens and built tiles, Hero card with the level cube, Round tracker. The places were measured on all ten boards. With the pictures
  on the device the real board lies below. Looked at in light and dark, with and without pictures.
- **Table**: sketches of the shared table, the area of a player and the Battlefield table, with the places of the step standing out and a caption in words.
- **Explanations in the rules**: 20 diagrams (round track, order of teams, parts of a tile, backs of the tiles, placing a tile, movement, kinds of fields, experience, parts of a Unit card,
  Combat board, adjacent spaces, movement of the three unit types, shooting, course of an attack, siege, cover, Naval board, Creature Bank, Battlefield board and its siege).
  A new drawing shows where the guards stand that were drawn, with their cards when the pictures are on the device; the order is worked out and tested in the engine (`CombatBoard`).
  All were looked at in light and dark and compared with the official pictures.
- Correction: the first version of the crop map (commit 8cfbecc) paired front and reverse of some Building tiles of Tower, Rampart, Fortress and Inferno wrongly, because the guides
  print the reverse sides in another order. They are now paired by the signs on the tiles.
- 147 Unit cards also have the picture of their model. The guide of the base game shows none for its 21 units.

### M5: pictures and drawings in the app

- **Setup and Introduction Scenario**: every step shows its exact parts with picture, number, owner and place in the box, a drawing of where they go, and what the books show. A check at the end
  compares the finished table.
- **Extra parts of the scenarios** (`content/scenario-parts.txt`): the models, cards and tokens that only one scenario needs, with numbers and places, in the setup and on the page of the scenario.
  Every name was compared with the text of its scenario by the builder. What only a hidden event asks for is not listed.
- **Reference pages**: units (Few side, Pack side, model), Heroes (both sides of the card, starting deck), towns (board, both sides of the Building tiles, kind of building), map tiles (front and back),
  locations, symbols. All lists have thumbnails.
- **Boxes**: what lies in every box, place and tray at one glance; every tray as a map with the wanted compartment marked; models or cards in every compartment; thumbnails in the
  catalogue, the search, the storage profile and when the game is put away.
- **Rules**: every procedure has a sign for each step and a line that leads from one to the next; the actions of a turn are tiles with sign, token, price and the way to their rule; the
  table of guards shows stars instead of words; every article shows the figures of the books right after its short answer (78 of 115 articles have some).
- **Round and turn**: the Round tracker with the cube on its space, the tasks of the round with signs and with the figures of the books, the order of turns with the Hero cards. The page of a player
  shows the table as it should look now: Movement tokens (green side or spent side), the Town Board with income cubes, built tiles and used tokens turned over, the Hero card with the cube (also
  half way between two levels), the Morale token, the cards of the army with the side that lies up. "What you can do" lists all ten actions with their price; an action without a token left says so.
  A tile with two buildings is now built in two steps, as in the game. Saved games of version 0.8 are read correctly (tested).
- **Combat**: the cards of all units in every list and sheet, also next to the fields where their numbers are typed in; the drawing of the board for exactly this Combat (Combat board, siege,
  Battlefield board, siege on it); in solo, cooperative and campaign games the drawn guards stand on their places; the parts for a siege with their place in the box; where the active unit may go,
  when a shot has a penalty and when a Wall gives cover.
- **New game**: factions are chosen by their Town Board or colour, Heroes by their cards.
- Without a download every page shows our own signs and drawings and says once how to get the pictures.
- Looked at with and without the real pictures: all kinds of reference pages and box pages, the extra parts of five scenarios, the round and player pages of a Clash (rounds 1, 6 and 7) and of a
  Battlefield game, a Combat against guards, a siege on both boards, a round with a flying unit and with a shooter, the end of a Combat, all sheets. Also dark, on 320 dp and with letters of 150 %.
- Corrections found while looking: words of some drawings overlapped or broke with very large letters; they now always fit their room. The ruins of the Walls were shown instead of the standing side.

### M6: tests

355 tests, all green (phase 2: 206). New or much extended:

| Class | What it makes sure |
|---|---|
| `PicturesTest`, `check_content.py` | Every unit, Hero, card, tile, token, board, tray and symbol has a picture reference; every rectangle lies on its page, every page in its document, every source in the registry |
| `PictureDownloadTest` (35) | Success, use without a connection, only free Wi-Fi, another network in the middle, break and continuation, busy server and waiting room, redirects, no way back to `http`, too little storage, damaged and changed files, another edition, retry of the missing part only, stop, delete, restart, damaged cache, errors that nobody expected |
| `PictureScreensTest`, `PictureSystemTest`, `ManifestTest` | The card on the first screen, the page for the pictures, the job of the system on Android 8 and 15, permissions, no backup of the pictures |
| `KitFinderTest`, `SetupPlannerTest`, `SetupPicturesTest` | The exact parts of every step for all scenarios, numbers of players and modes, with place and drawing, with and without pictures |
| `CombatBoardTest`, `DrawingsTest`, `GamePagesTest` | Places of the guards, moves and shots, the maps, the boards as they should look now |
| `ReferencePicturesTest`, `EveryPageTest` | Pictures and hints on the reference pages; every page in both languages, on a small phone, with and without pictures; no text is cut, every button has a name |
| `SavedDataTest`, `DataTest` | Data and backup files of version 0.8.0 are read; a file of 0.9.0 is kept for the versions to come |

No test asks a site on the internet.

### M7: version 0.9.0 and the last checks

- Version 0.9.0 (versionCode 2), changelog, roadmap, README in both languages with 16 new screenshots without official pictures, NOTICE, architecture, `docs/pictures.md`.
- Small maps in the lists of scenarios; credits for the pictures on the About page, for every source by itself.
- The app does without the community wiki when three small files are deleted. Tried in a copy of the project with all tests. The first attempt failed: some places had taken the wiki for
  granted. They were corrected.
- The build scripts stop when a picture or a PDF gets into the APK.
- **The optimised build** ran on the JVM (Robolectric), driven only through what Android offers to screen readers: setup, trackers, search, backup file, second
  start, and random walks of about 17,000 steps over all pages, with and without pictures, from a running game, with turns of the device and with the app closed by the system in between. Not the APK
  itself: that needs a device.
- **The whole download with the real documents**, in a network without a way out, with PDFium for the pages: 2195 pictures and 75 of the wiki, none left out. Guides with other bytes were recognised,
  two exchanged guides were refused. Then six random walks during downloads with changing networks, stops and deletions, and six starts from a copy taken in the middle: always
  complete, every picture with the right bytes.
- All 28 addresses answer in the way the app asks (first kilobyte only): right sizes, no redirects, continuation possible.
- **Found by these checks and corrected, each with a test:**
  - An error that nobody expected in a download would have ended the app, and again at every start. Five cases.
  - The setup listed parts that are the same for all players only once, without saying that everybody takes them. Now: "What each player takes" and "The shared pile for everybody".
  - After two quick taps on two pictures the enlarged view kept the page number of the first gallery: a wrong picture or a crash. The same pattern in two older sheets let typed words get to another
    entry (the place of a component, the result of a campaign scenario).
- One finding was none: with an open menu the simulated phone drew frames without end. Compose looks at the place of an open menu in every frame, and the simulation delivered the next frame at once.
  With real distances between the frames ten seconds with an open menu took 0.09 seconds of work, and nothing after it was closed.

## Final summary (31 December 2026)

**Phase 3 is complete in code.** The app shows pictures, previews and drawings in the setup, in the course of play and in the rules. What nobody has done yet: run it on a real phone.

### What is implemented

- **Pictures of the game as a choice.** The app asks once on the first screen, also after an update, and offers the download under More and in the settings: per product, with size, progress, stop,
  "Try again", delete, "Download again", by default only over free Wi-Fi. It loads the public PDFs of Archon Studio, cuts the pictures out on the device, deletes the PDFs and works offline afterwards.
- **Setup:** every step names its exact parts with picture, number, owner and place in the box or tray, and shows where they go. At the end the finished table to compare with.
- **Course of play:** round tracker, tasks, actions with their price, the table of every player as it should look now, the board of exactly this Combat with moves, shots and cards.
- **Rules:** 20 diagrams, signs for every procedure, the figures of the books in 78 of 115 articles.
- **Scenarios:** maps of all 61 scenarios, the Introduction Scenario and the tournament, drawn from data, with the real tiles on them after the download.
- **Boxes and lists:** thumbnails for everything, every tray as a map with the wanted compartment marked. Every picture and drawing can be enlarged.
- Without a download everything works with our own drawings and signs, and every page says once how to get the pictures.
- Saved games, settings and backup files of version 0.8.0 are kept (tested).

### Coverage

2195 pictures from 28 PDFs and 75 from the wiki. Units 198 of 198, Heroes 64 of 64, towns 10 of 10, buildings 70 of 70, map tiles 107 of 107, locations 70 of 70, symbols 55 of 55, parts of the
catalogue 1397 of 1397, trays 5 of 5 with 132 of 132 compartments, maps 65 of 65 (77 layouts, 793 tiles).

Exceptions and their reasons:

- **Pack sides of the units:** the PDFs show 49 of them, only as thumbnails, and none for Stronghold, Conflux and Cove. The 75 pictures come from the wiki, as a choice of its own.
- **Models of the 21 units of the base game:** its guide shows none and the wiki has none. They are visible in the pictures of the trays. 147 of 198 Unit cards show their model.
- **"The Realm of Chaos" with three players:** the book prints no map; the app says so.
- **Direction of the tiles:** shown only for the three tiles for which a book prints one.
- **Eight captions of the publisher** are wrong. The names follow the pictures, with a note.
- **Dice in the booklet of the Introduction Scenario:** drawn with exchanged colours, so that picture is not used.
- The cards can mostly be read in the pictures (at most 2.1 pixels per point), the small print of the Town Boards cannot.

### Visual checks

Contact sheets of all pictures from all 28 documents; the same rectangles drawn with PDFium, the engine of Android (difference of the brightness per part: median 0.05, at most 0.45 of 16 steps); all 77 maps laid over the printed
pages and looked at in the app; the pages of setup, reference, boxes, running game, Combat, rules and tutorial with and without pictures, in light and dark, on 320 dp, with large letters;
all 16 pictures of the README. Wrong or cut-off crops were corrected and looked at again.

### Wiki and licences

- The pictures are © Archon Studio. None is in the repository or in the APK: `tools/check_content.py` watches the project, `check_no_pictures` in the build
  scripts the APK.
- [HoMM3 Board Game Wiki](https://en.homm3bg.wiki/): fan project, no licence and no terms of use stated. Used by address only, for the 75 Pack sides, with credits (Archon Studio, FlatPanda).
- BoardGameGeek refused automated reading (HTTP 403), so its terms are not known and it is not used.
- Neither Archon Studio nor the wiki was asked for consent. That is a decision for the owner of the project.

### Size of the download

| Pack | Documents | Pictures of them | They take on the device | Pictures of the wiki |
|---|---|---|---|---|
| Base game | 41.2 MB | 485 | 12.4 MB | 21, 1.9 MB |
| Booklet of the Introduction Scenario | 10.7 MB | 69 | 3.4 MB | – |
| Trays | 2.1 MB | 5 | 1.5 MB | – |
| Tower with Stretch Goals | 31.1 MB | 249 | 5.4 MB | 7, 0.7 MB |
| Rampart | 25.4 MB | 117 | 2.9 MB | 7, 0.7 MB |
| Fortress | 19.3 MB | 131 | 3.1 MB | 7, 0.7 MB |
| Inferno | 19.2 MB | 125 | 2.6 MB | 7, 0.7 MB |
| Battlefield | 11.9 MB | 98 | 3.3 MB | – |
| Stronghold | 19.1 MB | 147 | 4.1 MB | 7, 1.1 MB |
| Conflux | 22.2 MB | 184 | 5.6 MB | 11, 1.7 MB |
| Cove | 14.8 MB | 165 | 5.0 MB | 7, 1.1 MB |
| Naval Battles | 13.3 MB | 104 | 3.4 MB | – |
| Regular Stretch Goals | 23.1 MB | 299 | 9.8 MB | 1, 0.1 MB |
| Crystal Stretch Goals | 1.7 MB | 17 | 0.1 MB | – |
| **Everything** | **255.1 MB** | **2195** | **62.6 MB** | **75, 8.9 MB** |

### Tests and build

- `./gradlew testDebugUnitTest assembleDebug lintDebug`: 355 tests (app 176, content-model 69, rules-engine 110), 0 failed, 0 skipped. Lint: 0 errors, 53 warnings (39 newer versions of libraries and tools, 14 hints about
  plurals).
- `check_content.py`: 9651 texts, 0 problems. `measure_pictures.py --check` and `measure_wiki.py --check`: the committed files are up to date.
- `dist/homm3-guide-debug.apk` (not in the repository): version 0.9.0 (2), Android 8.0 and newer, 14,149,056 bytes. Looked through entry by entry: 38 content files, 4 legal texts, 16 tiny graphics of
  AndroidX (3.9 KB together), no picture, PDF or font of the game. Permissions: `INTERNET`, `ACCESS_NETWORK_STATE`.
- No release was made and nothing was signed with a release key.

### Commits

All on `main` and pushed to `origin/main`, without force:

| Commit | What |
|---|---|
| `76de11e` | Measure where the pictures of the official PDFs lie |
| `8cfbecc` | Give every entry of the content a picture reference and draw the maps from data |
| `cfc3cee` | Describe the crop map, its checks and the sources of the pictures |
| `2eb0ded` | Load the official PDFs on request and cut the pictures out on the device |
| `21d4f39` | Add the pages for the pictures: choice, progress, problems, enlarged view |
| `46dc22a` | Draw the maps of all scenarios from data, with the tiles, tokens and areas |
| `797fd6b` | Give every setup step its exact parts, and draw the boards and the table |
| `202811f` | Show the exact parts, their numbers and places in the setup and the tutorial |
| `bbfe3a2` | Show the parts of every scenario, and pictures on the reference pages and in the boxes |
| `af75ea5` | Describe the parts of the scenarios, the tray maps and the pictures on the pages |
| `3192b3e` | Let the test of the sheets wait until all data are deleted |
| `3d21087` | Work out how far units move and where Neutral Units are placed |
| `7369090` | Give the rules signs, tiles for the actions of a turn, more diagrams and the figures of the books |
| `cf9f685` | Keep the words of every drawing inside it, also with very large letters |
| `3a4f330` | Go on on the main thread after work in the background |
| `e3226f3` | Show the table of every player and the parts of a Combat while the game runs |
| `2c4c598` | Show the shape of the map in the lists of scenarios |
| `deea72e` | Credit the pictures on the About page |
| `a9b8f32` | Let the app do without the community wiki |
| `e51423e` | Stop a build when a picture gets into the APK |
| `99add69` | Keep a backup file of version 0.9.0 for the tests |
| `f1920c8` | Say when only some of the pictures of a list are missing |
| `4f06475` | Version 0.9.0 with its documents and screenshots |
| `7ecd6fd` | Keep the app alive when a download fails in an unexpected way |
| `59eb8c8` | Say in the setup which parts are for each player |
| `a1e753c` | Start a sheet and the enlarged view afresh when another entry takes its place |
| `2e928e5` | Describe the trials of the download without patience and with sudden ends |
| the last one | This summary |

### Not done, and why (details in `docs/ROADMAP.md`)

- **A real phone:** neither the app nor the download has ever run on one. This machine has no phone, and an emulator does not run on it. This is the first thing to do.
- **With the real game:** compare the drawings with the components, play the table tests, answer eleven questions about components, proofread the Czech texts.
- **Decisions of the owner:** ask Archon Studio and the wiki for consent, licence of our own texts and icons, legal check of the notices, release key, first release.
- **Put off:** the texts of the card and building effects (the pictures are too small for that), pictures from the Czech books, own photos of places, a newer crop map without an update of the app,
  automatic tests of the release build, an app store.
