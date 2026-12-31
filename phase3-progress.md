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
- [ ] M6 Tests
- [ ] M7 Documentation, version 0.9.0, final build and check of the APK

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
- Tests with a server of our own: 29 for the loader, 8 for the pages, 4 for the system (Android 8 and 15), 4 for the manifest.
- Not tested: a download from the real servers on a real phone. There is no phone and no emulator on this machine. The real PDFs were cut with PDFium
  on this machine, and the servers answer requests for the rest of a file.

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
