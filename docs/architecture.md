# Architecture

```
analysis/data, content/             facts from phase 1, our own texts in English and Czech
        │   tools/build_content.py
        ▼
app/src/main/assets/content         38 JSON files, generated and committed
        │
        ▼
content-model    plain Kotlin       classes for these files, loader, text folding, search query and ranking, part finder
        │
        ▼
rules-engine     plain Kotlin       rounds, income, levels, Combat and its board, setup list with exact parts, put-away list, rulings, score
        │
        ▼
app              Android            screens, search index, user data
```

Five rules hold everywhere:

1. **Content is data.** No screen contains a rule. A new article, scenario or ruling needs no change in Kotlin.
2. **The engine is pure.** Its classes are immutable, a change returns a new value, and it knows nothing about Android. That makes
   "undo" trivial and the tests fast.
3. **Unknown stays unknown.** What the official documents do not say is `null` or a line of the kind `MISSING`, and the screens say
   so. There are no guessed defaults.
4. **Offline.** Everything works without a network. The app opens a connection for one purpose only, the pictures of the game, and only
   after the user has asked for them (see [pictures.md](pictures.md)). The code for that stands in one package, `pictures`. The manifest asks for `INTERNET` and
   `ACCESS_NETWORK_STATE`, nothing else; `ManifestTest` guards this. Links go to the browser of the user. AndroidX adds one technical entry,
   `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; it belongs to the app itself and grants nothing.
5. **No picture of the game in the project.** The repository and the APK hold positions of pictures, never the pictures. `tools/check_content.py` stops
   when one gets in.

## The app module

One activity, Jetpack Compose, Navigation Compose with type-safe routes. No dependency injection framework and no view models: there
are few long-living objects, and they stand in one class.

| Class | Role |
|---|---|
| `Guide` | The parts that live as long as the process: content, settings, databases, running game, search, backup. Made in `GuideApplication`. |
| `GuideState` | An immutable snapshot of the content, all choices of the user and the language. Screens read it from `LocalGuide`. A changed choice makes a new one. |
| `Pictures` | The pictures of the game on this device and their download. |
| `SessionController` | The running game. `change { … }` applies a function of the engine, saves the result and remembers up to 50 earlier states for "undo". |
| `Navigator`, `Route` | All places of the app. Links in the content and search results are translated into routes here. |
| `Screen` | The frame of every page: title, back arrow, search, a lazy list. |

| Package | Content |
|---|---|
| `data` | settings, databases, search index, backup, language of the app |
| `pictures` | download, checks and cache of the pictures; the only code that uses the network |
| `ui/pictures` | showing pictures and their stand-ins, the enlarged view, the page about the download |
| `ui/drawings` | our own drawings: maps, boards, trays, sketches of the table, diagrams; one pen (`Pen.kt`) for all of them |
| `ui/play` | setup, rounds and turns, Combat, tools, putting away |
| `ui/rules`, `ui/scenarios`, `ui/boxes`, `ui/more`, `ui/search` | the other tabs and the search |
| `ui/components`, `ui/icons`, `ui/theme` | shared parts, own icons as code, colours |

**Start.** `Guide.start()` parses the large content files on background threads and loads the running game, then the first screen
appears. After that the search index is built if the content is new. Nobody waits for it, except a search that comes too early.

**Threads.** State that a page reads is written on the main thread only. An effect that waits for work in the background goes on there with `onMain { … }`,
and the flows of the app are read with `follow()`; both stand in `GuideState.kt`. `withContext` alone is not enough: the test rule of Compose goes on
on the thread that finished the work, and a frame drawn from there now and then broke a test.

**Pictures and drawings.** Content names pictures by their id. `Thumb`, `PictureRow` and `Figures` show the picture when it is on the device and otherwise our own
icon, outline or drawing, so no page has to ask. A drawing has an id as well, for example `town/Castle/20-4-1/3/-`; the enlarged view opens both kinds. The formats and all ids are in
[pictures.md](pictures.md).

## User data

| Data | Place |
|---|---|
| settings, owned products | DataStore `settings` |
| running game, table rulings, recorded places, campaign results, own storage profile, values of Pack sides | Room, `guide-user.db` |
| search index | Room, `guide-search.db`, never backed up because it can always be made again |
| pictures of the game and the state of their download | files in `noBackupFilesDir/pictures`, never backed up |
| language of the app on Android 12 and older | shared preferences; newer systems keep it themselves |

* Larger values are stored as JSON. Unknown fields are ignored and missing ones get their default, so **every new field needs a default
  value**. Then a game from an older version can still be continued. `SavedDataTest` checks this with files from versions 0.8.0 and 0.9.0.
* `guide-user.db` works without a write-ahead log. The backup of the device copies exactly one file, and with a log the latest changes
  would be in a second one.
* A change of the tables of `guide-user.db` needs a migration; the schemas are in `app/schemas`. The search index is simply built anew. When
  only its content changes in form, raise `SearchIndex.FORMAT`.
* Restoring a backup is one transaction: it works completely or changes nothing.
* When something cannot be saved, usually because the storage is full, the app says so and goes on. `Guide.succeeds { … }` tells whether a
  change was saved, for messages such as "Profile loaded".

## Search

SQLite FTS4 finds, Kotlin ranks. Texts are folded for the index: lower case, no diacritics, ids whole and in parts (`R-05` is found as
`r05`, `r-05` and `05`). A query word may continue and loses one common ending, so "útoku" finds "útok". Both languages are always
searched. Exact titles come first, then other names, headings and texts. When no entry has all words, the best partial ones are shown and
marked as such. The places of the storage profile change with the user, so they are searched directly.

## Setup

`SetupPlanner` puts the general steps of the Rulebook, the values of the scenario, the parts of the expansions in play and the places of
the storage profile into one list. The kind of game decides which steps there are. The Introduction Scenario has its own steps from the
booklet. `KitFinder` works out the exact parts of every step, with numbers and pictures, for this scenario, these factions and these Heroes. What a game leaves
open stays a choice without a number. `PutAwayPlanner` turns the same list around: only what was taken out has to go back.

A **storage profile** consists of boxes with units (trays, bags, layers), families of components with their units, the packing order and
the open points. Every record has a confidence, from "seen in a photo" to "unknown". Places that the user records lie on top of the
profile and do not change it.

## Languages

Texts of the app are string resources (`values`, `values-cs`). Texts of the content are `LText(en, cs)`; a missing Czech text falls back
to English. The two languages can be set separately, because the cards on the table may be in the other one.

## Look

Pages adapt to the width of a line in relation to the size of the letters, not to the kind of device. `lineWidth()` tells how much room there
is; below `SHORT_LINE` tables are shown row by row and numbers move below the names. From 640 dp on, the tabs stand at the side.

Since Android 14 large letters grow less than small ones, so a height must never be computed from one large `sp` value. `titleHeight()` shows how.

The app draws up to the edges of the screen. `Frame` in `GuideApp.kt` keeps everything away from cameras and system buttons at the sides, the
bars of the app do the same at the top and the bottom. Windows lower than 480 dp (`isLowWindow()`), such as a phone in landscape, get titles
of one line.

Sheets are always a `GuideSheet` or a `PickSheet`, questions an `AskDialog`: they scroll, so that the last button and the whole question can be
reached in every window. A sheet hides the message line of the page (`LocalSnackbar`). Whatever can happen while a sheet is open, such as a
link without a browser or a full storage, is told with `tell(context, message)` instead.

**An effect that needs a part of a page belongs next to that part.** `Scaffold` composes its parts later than the page around it. A page that
asked for the focus of the field in its own header crashed when the effect came first; see `FilterField`.

## Tests

| Module | What is tested |
|---|---|
| `content-model` | The files that are really shipped: strict parsing, every link, citation and id, box places, search in both languages |
| `rules-engine` | Rules against the official tables, all 72 scenarios in every difficulty, whole Combats, summaries, rulings |
| `app` | The real app on the JVM with Robolectric: every page in five looks, whole games, search, backup, data of older versions, full storage, oldest Android, the download of the pictures from a server of our own |

`./gradlew testDebugUnitTest` runs them all; see [building.md](building.md).

## Where to change what

| Task | Place |
|---|---|
| add or correct a text | `content/`, then `tools/build_content.py`; see [content-pipeline.md](content-pipeline.md) |
| add a kind of content | `tools/build_content.py`, `Models.kt`, `ContentRepository`, `SearchDocuments` |
| add a page | `Route`, `Graph.kt`, and `everyRoute()` in the tests; a test fails when a route is missing there |
| add a value to a running game | `GameSession` or `PlayerState`, with a default |
| add an icon | `GuideIcons.kt`; own drawings only |
| show a figure of a book with an article | `content/pictures/figures.txt`; see [pictures.md](pictures.md) |
| add a diagram | a function in `ui/drawings`, an entry in `DIAGRAMS` with the page it follows, a `draw:` line in the article |
| react to a changed PDF | measure again; see [pictures.md](pictures.md) |

## Decisions

* **FTS4, not FTS5.** Room supports only FTS3 and FTS4. The ranking that FTS5 would bring is done in Kotlin, where it can prefer the language of the
  reader and exact ids.
* **Generated content is committed.** A clean checkout builds without Python, and a change of the content is visible in the history.
* **One running game.** Two games at the same time do not happen at one table, and one is simpler to use. A game can be kept as a backup file.
* **Pinned library versions.** They fit Android Gradle Plugin 8.9.1 and are updated together, not one by one.
* **Pictures come from the publisher, at the wish of the user.** The project may not pass on pictures of the game, but nobody should have to wonder whether they hold the
  right part. So the app brings a list of positions, and the device of the user loads the public PDFs and cuts them. What that costs: a download of 41 MB for
  the base game, and a new measurement when the publisher replaces a PDF.
* **PDFs instead of a server of our own.** A server with ready-made pictures would be simpler and smaller, but it would hand out other people's work and would have to be run.
* **Maps are drawn, not cut out.** The positions of the tiles are data, so the same drawing fits every size and both themes, and it needs no download.
* **Numbers of the Pack sides are typed in by the players.** The official documents show the Pack side only as a small thumbnail without readable numbers, or not at all. A number
  that is not in them must not come from us.
