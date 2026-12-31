# Pictures

The app shows two kinds of pictures.

* **Our own drawings**: icons, diagrams, the maps of the scenarios, the boards with their cubes and tiles, and sketches of the table. They are
  drawn by the app from data in this repository.
* **Pictures of the game**: cards, tiles, tokens, boards and models. They belong to Archon Studio. **Neither this repository nor the
  APK holds any of them.** The app holds a *crop map*: a list of rectangles on the pages of the publisher's own PDF files. When the
  user asks for the pictures, the device downloads these PDFs from the publisher, cuts the rectangles out and deletes the PDFs.

`tools/check_content.py` stops when a PDF, picture or font gets into the project outside of `docs/screenshots`. The build scripts stop when one gets into the APK
(`check_no_pictures` in `scripts/common.sh`). The screenshots are made without pictures of the game.

## Files

| File | Made by | Content |
|---|---|---|
| `content/pictures/measured.json` | `tools/measure_pictures.py` | every picture of the 29 official documents that the tool can find or is told to cut out: page, rectangle in points, outline, fingerprint; the tiles of all printed maps |
| `content/pictures/wiki-measured.json` | `tools/measure_wiki.py` | size and fingerprint of the pictures from the community wiki |
| `content/pictures/figures.txt` | by hand | illustrations of the books, and where the app shows them |
| `content/pictures/symbols.txt` | by hand | printed symbols |
| `content/pictures/trays.txt` | by hand | tray pictures and the place of every compartment |
| `content/scenario-parts.txt` | by hand | the parts that only one scenario needs, see below |
| `content/pictures/maps.txt`, `tile-looks.txt` | by hand | which tiles on a printed map belong to which scenario; which bitmap shows which tile |
| `content/pictures/sites.txt`, `wiki.txt` | by hand | web sites besides the publisher's, and which of their files the app may load |
| `app/src/main/assets/content/pictures.json`, `figures.json`, `maps.json`, `kits.json` | `tools/build_content.py` | what the app reads. The entries of `units.json`, `tiles.json` and the others name their pictures in `pics` |

### Making the crop map again

The normal build needs neither the PDFs nor extra Python packages, because the measured positions are committed. To measure again:

```
python3 -m venv .venv && .venv/bin/pip install PyMuPDF numpy pillow
.venv/bin/python -I tools/measure_pictures.py FOLDER_WITH_PDFS          # about half a minute
.venv/bin/python -I tools/measure_wiki.py FOLDER_WITH_WIKI_PICTURES
./gradlew generateContent checkContent
```

The first tool takes only files whose SHA-256 stands in `analysis/data/sources.json`. Both have `--check`, which compares with the
committed file and writes nothing. Keep the folders outside of the project or in the ignored `work/`.

## Page numbers

There are three ways to count pages, so be careful:

| Where | Counts from | Page 1 of the Rulebook is |
|---|---|---|
| number printed on the page, citations, `#page=` in links, `measured.json`, ids of pictures (`rulebook/1/...`) | 1 | 1 |
| position of the page in the PDF file | 1 | 1 |
| `page` in `pictures.json`, `PdfRenderer.openPage(index)`, PyMuPDF | **0** | **0** |

In all official books the printed number equals the position in the file, because the publisher counts the cover as page 1. That
was compared for every document. Only `pictures.json` counts from zero, since the app hands the number to `PdfRenderer` as it is.

## Rectangles

* `measured.json` and the authored files use points (1/72 inch) of the page **as a reader shows it**: the origin is the top left
  corner, x runs to the right and y downwards. PDF files themselves count y from the bottom.
* `pictures.json` holds `at: [left, top, right, bottom]` in 1/10000 of the width and height of the page, from the same corner. The app
  multiplies them with the size that it draws the page in, so the values do not depend on a resolution.
* **Rotated pages.** A PDF page can ask to be turned by 90, 180 or 270 degrees. PyMuPDF and `PdfRenderer` both report and draw the page
  after this rotation, and the rectangles refer to that turned page too. At the moment no page of an official document is
  rotated, none has a separate crop box, and all start at the point 0, 0.
* All pages have A4 size, except those of the Trays Guide of box 2 (578.3 × 810.7 points). `size` of a document in `pictures.json` says so.
* A page is drawn with `scale` pixels per point: 2.5 as a rule. The pictures of the cards lie in the PDFs with at most 2.1 pixels
  per point, so more would not show more. Symbols use 8, trays 4.
* The pixels of a picture are `floor(top) until ceil(bottom)` and the same from left to right.
* `shape` is the outline: `rect` (the default), `tile` (seven fields), `circle`, `hex` or `free`. Parts with a free form lie on white.

## Fingerprints

If the publisher replaces a PDF by a new edition, old rectangles could cut out something else. So every picture has a fingerprint, `print`:
the picture is divided into 8 × 8 parts, and each part gives one hexadecimal digit for its mean brightness (0.299 red + 0.587 green +
0.114 blue, divided by 16). `tools/h3g/look.py` and the app calculate it in the same way.

A file with the registered SHA-256 is taken as it is. For any other file the app compares every picture with its fingerprint. The PDF engines
of Android (PDFium) and of the measuring tool (MuPDF) draw slightly differently, so small differences are normal. Measured on 31 December
2026 with 2194 pictures: the mean difference per part is 0.05 in the middle and 0.45 at most, and no single part differs by more than 2.
Two different pictures differ by 2.2 in the middle.

When a document has changed: put the new file into the folder, register its SHA-256 and page count, run the measuring tool, look at contact sheets
of the new crops, and raise `PICTURE_FORMAT` in `tools/build_content.py` if the format of the crop map changes.

## What has a picture

`tools/check_content.py` prints the coverage, and `PicturesTest` fails when an entry has none.

| Entries | With a picture |
|---|---|
| Units (faction, neutral, summoned, Creature Bank, War Machine cards) | 198 of 198 |
| Heroes | 64 of 64, with the other side of the card |
| Towns and their buildings | 10 of 10 and 70 of 70, with the reverse sides |
| Map tiles | 107 of 107, with the reverse sides |
| Locations | 70 of 70 |
| Symbols | 55 of 55 |
| Parts of the catalogue: cards, tokens, boards, books, dice, cubes, models | 1397 of 1397 |
| Trays and their compartments | 5 of 5 and 132 of 132 |
| Scenarios with a printed map | 65 of 65 (61 of the Mission Books, 3 of the Tournament Book, the Introduction Scenario) |

Known limits:

* **Pack sides.** The Content Guides show only the Few side of the Unit cards. The leaflet of the Regular Stretch Goals shows both sides for
  the units of seven factions, but each card is only about 75 pixels wide. The app shows the leaflet as the official picture and can load larger pictures from the
  community wiki, see below. For the units of Stronghold, Conflux and Cove there is no official picture of the Pack side.
* **Unit models of Castle, Necropolis and Dungeon.** The Content Guide of the core box shows only the six Hero models. The unit models are visible in the
  pictures of the Trays Guide.
* **"The Realm of Chaos"** allows two to four players, but the book prints maps for two and for four only. The app says so for three players.
* **Wrong captions.** Eight captions of the Content Guides do not fit the picture above them. The name in the app then follows the picture, and
  a note (`content/component-slips.txt`) says what is printed.
* **Dice.** The booklet of the Introduction Scenario swaps the colours of the Resource and Treasure dice. Its picture is not used; the ones from the Rulebook and
  the Content Guide agree.
* The Attack dice, cubes and some tokens are the publisher's renderings, not photos.

### How the pictures were checked

All pictures were cut out, put on contact sheets with their names, and looked at on 31 December 2026: 198 units, 64 heroes, 107 tiles, 70
buildings, 10 town boards, 92 pictures of locations, 30 card backs, 55 symbols, 200 figures and 1397 parts of the catalogue, from
all 28 documents. Figures that contained a line of text or cut something off were corrected and checked again. The same
crops were then made with PDFium, the engine of Android, and compared with the fingerprints. The tiles of the 77 printed maps were drawn from the
data and laid over the printed pages.

## Maps of the scenarios

`maps.json` holds one map for each printed layout. Lengths are in field radii. A field is a hexagon that stands on a corner, so its
neighbours lie at (±√3, 0) and (±√3/2, ±1.5). A tile is a field with its six neighbours.

The positions of the tiles were read from the vector data of the Mission Books and lie exactly as printed. `turn` is only set where the book
prints a tile turned (three tiles). Tiles that the book prints face down have no orientation in the data: you decide how to turn them when you
discover them. Where a book marks only the tile and not the field, the map says so below the drawing.

The same drawing without words stands in small in the lists of scenarios (`MapPreview`).

## The parts of every setup step

Every step of the setup names the parts to take, with a picture and a number. Three things come together:

1. The last cell of a `take:` line in `content/setup.txt`, `content/modules.txt`, `content/tutorial-takes.txt` and `content/combat-parts.txt` says what is meant.
2. `tools/h3g/kits.py` turns fixed parts into pictures, names and numbers right away. The names and numbers come from the catalogue of the Content
   Guides. What depends on a faction, a Hero or a book goes to `kits.json`.
3. `KitFinder` in the module `rules-engine` puts in what the game decides: the factions, the Heroes, the tiles, starting buildings and units of the scenario.

| Word in the cell | Meaning |
|---|---|
| `core/damage-token-p22` | all parts of this section of the catalogue |
| `=core/spell-card-p12` | the section as one deck, with its printed total |
| `cg-core/34/resource-dice-d6*2` | one picture, here with another number than in the box. It can also be the picture of a reverse; name and number are those of its part |
| `neutral-decks`, `black-cube` | the four decks of Neutral Units, a single black cube |
| `ai-kinds` | the three kinds of AI cards with the sign at their bottom |
| `town-board` `buildings` `bronze` `units` `bronze-units` `unit-models` `models` `cubes` `cube` `build` `population` `spell-book` | parts of the faction |
| `specialties` `specialty-1` `ability` | cards of the Hero |
| `hero-card` `statistics` `magic-arrow` | cards of the Hero with the numbers of the Hero card |
| `book` `tiles` `starting-buildings` `starting-units` | what the scenario says |

`kits.json` also names the other sides of the tokens that are turned over in the game: `used` of every faction (Build, Population, Spell Book), `movement-reverse` and
`morale-reverse`. The pages of the running game show them.

**Parts of a Combat.** `content/combat-parts.txt` lists what an ordinary Combat does not need: Walls, Gate and Arrow Tower for a siege, the board of the Battlefield expansion
with its obstacles, and both together. It becomes `combat` in `kits.json`; the page of a Combat shows the parts with their place in the box. The Content Guide prints the ruins of the
Walls and the Gate first and calls the standing side their reverse. The app shows the side that lies up at the start (`STANDING` in `kits.py`).

What is the same for all players stands above their names only once. The heading then says whose it is: "What each player takes" for the parts of a player, "The shared pile for
everybody" for the piles of the whole table (`isPersonal`).

When something is left open, the app does not decide it. If a player has not chosen a Hero, all Heroes of the faction are shown, without a number. If a scenario
gives "2 × Few of bronze units" and the faction has three such cards, all three are shown, again without a number.

A pile whose number holds for the base game only names the expansions that add to it (`more`). The app then says so when one of them is used.

**Parts of one scenario.** `content/scenario-parts.txt` lists what only one scenario asks for: models, Unit cards and spells of the enemies, cards of a starting
bonus, Monoliths, Creature Banks. `tools/h3g/scenario_parts.py` looks every name up in the catalogue and stops when the text of the scenario does not contain it,
when the boxes hold fewer copies, or when a number is missing on one side. What a hidden event asks for is not listed, because that would give it away. The setup shows these parts in the step
"Other components of this scenario", and the page of the scenario shows the same list.

**Families of components.** Every family of the storage profile has pictures (`family/<id>` in `figures.json`). Most are illustrations of the Rulebook. For plastic tokens,
plastic map elements and Naval Battles the books have none, so the first parts of the catalogue stand for them.

**Compartments of the trays.** `pics` of a compartment is the picture of its model. The Content Guides show two Hero models for each faction and call them A and B. The Trays Guide calls its
places I and II, and nothing says which model belongs to which place, so the app shows both and says so. The 21 units of the base game have no picture of their model: their
compartments show the Unit card, and the picture of the tray shows the model itself.

**Building tiles.** The round sign on a tile says what it is. `analysis/data/town-buildings.json` describes the signs, and `signs()` in `kits.py` reads them:

| Sign | Building | `kind` |
|---|---|---|
| bronze, silver or gold star | the Dwelling of this tier (Rulebook p. 17) | `bronze`, `silver`, `gold` |
| fort | Citadel | `citadel` |
| house with a pole or horn | City Hall | `city-hall` |
| ring of rays | Mage Guild | `mage-guild` |
| tent | the building that only this faction has | `faction` |

One tile of every faction holds two buildings (`double`). Its reverse shows only the first one. The guides print the reverse sides in another order than the
fronts, so the two sides are paired by their signs.

## Our own drawings

Every drawing has an id, so that the enlarged view can show it like a picture. `Drawings.kt` knows all of them. The words of a `draw:` line become such ids.

| Id | Drawing | Follows |
|---|---|---|
| `map/<scenario>/<number>` | the map of a scenario | the page of the Mission Book |
| `town/<faction>/<gold>-<materials>-<valuables>/<places>/<used>` | Town Board with the income cubes, the three action tokens and the built tiles. `r` after a place means that the reverse lies up, `?` that the book prints no value, `-` that nothing is there. The last part is optional and names the tokens that were used: `build+population+spell-book` | Content Guide |
| `level/<level>/<Hero or faction>` | Hero card with the level cube; `3.5` is the place between levels III and IV | Content Guide |
| `track/<round>` | Round tracker with the black cube | Content Guide |
| `tray/<tray>/<code>+<code>` | a tray from above with these compartments marked, or `-` for none | Trays Guide |
| `table`, `area`, `arena`, with `/<place>+<place>` | sketch of the shared table, of the area of one player, and of the table for the Battlefield modes. The places after the slash stand out | Rulebook p. 7–9, Battlefield Rulebook p. 4–5 |
| `diagram/<name>` | one of the 20 explanations in the rules, for example how a unit moves; the list is `DIAGRAMS` in `Diagrams.kt` | the page that each entry names |
| `guards/<Unit>+<Unit>` | the places of Neutral Units in solo and cooperative games. `CombatBoard` in the engine works them out | Rulebook p. 29 |

The places on the boards were measured in the pictures of the Content Guides. They are the same for all ten Town Boards; the numbers on the income
tracks too (all ten were looked at: Gold 10 to 45 in steps of 5, Building Materials 0 to 14 in steps of 2, Valuables 0 to 7). When the pictures are on the device, the
real board lies below the drawing. The codes of a tray were measured in the same way in the pictures of the Trays Guide.

The diagrams of the Combat board, of the siege, of Naval Battles, of the Creature Banks and of the Battlefield board were compared with the pictures in the official books.
`CombatBoard` also works out how far a unit gets, so the drawing cannot say anything else than the rule.

Words in a drawing follow the text size of the device as long as they have room; then they get smaller, so that no word is broken and nothing is covered (`fitting` in `Pen.kt`).

The sketches of the table show what lies next to what, because that is all that the books say. They name no place for the Mission Book, the dice and the spare cubes; the caption
says so.

## The download in the app

The code is in `app/src/main/kotlin/cz/homm3guide/pictures`, the screens are in `ui/pictures`. Nothing goes over the network before the user taps
"Download". The card on the first screen asks once; afterwards the page "Pictures of the game" (More, Settings) does the same.

| Class | Role |
|---|---|
| `Pictures` | What the screens use: which pictures are there, orders (download, stop, delete), reading a picture for a place on the screen |
| `PictureLoader` | One order: a document after the other, check, cut out, save, delete the document |
| `Fetcher` | One file over HTTPS, with continuation |
| `PageDrawer`, `PdfPages` | Drawing a page. `PdfRenderer` is behind an interface, because it does not run in tests on the JVM |
| `PictureStore` | The cache |
| `PictureOrder` | What the user wants, problems of the last try; a small file, so that a download goes on after a restart |
| `PictureJob`, `JobKeeper` | A job of the system that keeps the process alive and starts it again |
| `AndroidNetworks` | Which network may be used |

**Choice.** A download consists of packs: one for each product, one for the booklet of the Introduction Scenario and one for the trays. The usual
choice is the base game, the products in the collection and the two small extras. The sizes shown are the sizes of the files that are still
missing. The pictures of the community wiki are a switch of their own.

**Course.** For each document: look for free storage (the file, its pictures and 50 MB of reserve), load the PDF into a temporary file, check it, draw the
pages that are needed one by one, save every rectangle as a JPEG file (quality 88), delete the PDF. Only one page is open at a time, and only the part of it that
holds the rectangles is drawn, so the largest bitmap is one A4 page with 2.5 pixels per point (12.5 MB). Bitmaps are recycled at once.

**Networks.** By default only Wi-Fi or cable without a data limit is used ("not metered" in Android). Every connection is bound to that network, so a download never
moves over to mobile data. When the network goes away, the download waits and goes on where it was. The user can allow all networks, also in the middle.

**Interruptions.** A file is continued with `Range` and `If-Range`, so parts of two editions never get mixed. A broken connection or a busy server is tried again after 2, 10 and 30 seconds,
or after the time that the server asks for. The publisher's site can show a waiting room at busy times: its web page is recognised, and its cookie
is kept in memory for the next try. After that the document counts as failed, the others go on, and "Try again" loads only what is missing.
A document that has ended the app three times while it was drawn is given up, so that it cannot block the start of the app. An error that nobody expected counts as a problem of
the document in which it happens ("an unexpected error on this device"); it never ends the app, because the stored order would run into it again at every start. Its cause is in the log
of the device under `Pictures`.

**Safety.** Only `https` addresses are asked, also after a redirect; `usesCleartextTraffic` is off. The app identifies itself as `HoMM3Guide/<version> (Android)` and
sends nothing about the user. A cookie that a site sets goes back only to this site and is forgotten with the end of the download. A file that is much larger than expected is refused.

**Checks.** A file with the registered SHA-256 is trusted. Any other file must be a PDF with the same number and size of pages, and every picture is compared with its
fingerprint. When more than a tenth differ, the whole document is refused ("another edition"). Single different pictures are left out, and the app shows its
stand-in instead. So a changed layout never leads to wrong pictures. Pictures from the wiki are checked in the same way, and one that would need more than 32 MB of memory is
left out.

**Cache.** The pictures lie in `noBackupFilesDir/pictures`, which Android never puts into a backup. The name of a file is a hash of the format of the crop map, the
SHA-256 of the document, the page, the rectangle and the scale. A new crop map therefore finds only the pictures that have not changed; all others are deleted at the
start and count as missing. A file gets its final name only when it is complete. When a file turns out to be damaged, it is deleted and counts as missing.
In memory the app keeps at most 48 MB of pictures, read in the size that the screen needs.

**Without pictures** every place shows our own icon, outline or diagram, and a line that leads to the download.

The tests (`PictureDownloadTest`, `PictureScreensTest`, `PictureSystemTest`) use a small server on the same machine and invented documents. No test asks a real site.

**Once with the real documents.** On 31 December 2026 the optimised release build ran on the JVM in a network without a way out. A server of our own answered under the names of the two sites and
handed out local copies of all 28 documents and 75 wiki pictures; the pages were drawn by PDFium with the call that `PdfRenderer` makes. All 2270 pictures arrived and none was left out,
the documents were deleted, and the largest bitmap had 12.5 MB. In a second run five guides had other bytes than the registered files: the app recognised them by their look. In a third
run two guides of the same length were exchanged behind their addresses: both were refused.

Then somebody without any patience used the app: in six random walks of 3200 steps, 2285 of them while a download ran, the download was started, stopped and deleted, the network
went away, became mobile data and came back, the device was turned and the app was closed. In the end everything that was ordered was there each time, and every picture had the same bytes as after
the quiet run. Six copies of the folder from the middle of a download, as a sudden end of the process leaves them, were completed by the next start without a tap.

On the same day all 28 addresses were asked for their first kilobyte in the way the app asks: no redirect, the registered sizes, and every file can be continued. The certificates of both
sites lead to ISRG Root X1, which Android knows since version 7.1.1. What no such trial can show is a real phone: its network, storage, PDF engine and battery.

## Sources

### Official documents (first choice)

28 of the 29 English PDFs that the publisher offers at `archon-studio.com/files/manuals/homm/` hold pictures that the app uses, 255 MB in total. The cut-out pictures take
63 MB on the device. The base game alone needs 41 MB of downloads and 12 MB on the device. The addresses, sizes and SHA-256 values come from `analysis/data/sources.json`. (`cached` in
`pictures.json` is about a quarter higher; the app uses it only to look for free storage.)

### Community wiki (for the Pack sides)

[HoMM3 Board Game Wiki](https://en.homm3bg.wiki/), read on 31 December 2026:

* A fan project, "in no way official or affiliated with Archon Studio". It exists in English, Polish, Spanish and French. Its source is the
  public repository [Mirzipan/Homm3_BG_Database](https://github.com/Mirzipan/Homm3_BG_Database), and GitHub Pages serves it.
* **It states no licence and no terms of use**, neither on its pages nor in the repository. The card pictures are © Archon Studio in any case. The wiki credits
  "FlatPanda" for its visual references.
* Nothing on the pages that were read forbids linking to the pictures, and there is no `robots.txt`.
* It has no photos of models.

The app uses it for one gap only: the 75 Pack sides, 8.9 MB. They are a choice of their own in the download, labelled as pictures of a fan site, with
the credits next to them. Each picture is loaded by its address, from the site itself; nothing of it is copied into this project. If the site ever
asks us to stop, delete `wiki.txt`, `wiki-measured.json` and `sites.txt` in `content/pictures` and build the content again. The app needs no other change: the switch, the credits and
the pictures disappear, and the cards are shown from the front. That was tried on 31 December 2026 in a copy of the project, with all tests. Only the texts in
`README`, `NOTICE` and here have to be corrected by hand.

### BoardGameGeek (not used)

Its pages with the terms of use and the terms of the API refused our automated reader (HTTP 403), and its `robots.txt` shuts out several automated clients and
forbids the paths of the API. We could not establish that an app may load pictures from the gallery, so it does not. The
pictures there belong to the people who uploaded them.

### Others

No other wiki for the board game was found. Fan-made rulebooks, mission books and map editors exist, but the official documents already cover what they could
add, so they were not used for pictures.
