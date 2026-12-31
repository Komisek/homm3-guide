# Changelog

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), the versions follow
[Semantic Versioning](https://semver.org/).

## [0.9.0] - not released yet

Pictures, previews and drawings everywhere: in the setup, in the course of play and in the rules. The app now has the permissions `INTERNET` and
`ACCESS_NETWORK_STATE`. It uses them for one thing only, to download pictures of the game after you have asked for it.

### Added

* **Pictures of the game** as a choice: the app downloads the publisher's public PDFs, cuts the pictures out on the device, deletes the PDFs and keeps the
  pictures for use without a connection. For each product on its own, with the size, progress, stop, "Try again" and delete. Only over free Wi-Fi unless
  you allow other networks. The first screen asks once, also after an update; later it is under More and in the settings.
* The 75 Pack sides of the Unit cards, which the PDFs lack or show only as thumbnails, from the community wiki, as a choice of its own with credits.
* **An enlarged view** with zoom for every picture and drawing. It names the official page.
* **Maps of all 61 scenarios**, of the Introduction Scenario and of the tournament scenarios, drawn from data, with the real tiles on them once the pictures are on
  the device. Small maps in the lists of scenarios.
* **Setup:** every step names the exact parts for this game with picture, number, owner and place in the box, and shows where they go on the table. The parts that
  only one scenario needs have a step of their own. At the end you compare your table with a drawing.
* **Course of play:** the Round tracker, signs for the tasks, the table of every player as it should look now (Town Board, Hero card, tokens, army), all
  actions with their price.
* **Combat:** the board of exactly this Combat with the places of the guards, the cards of the units, the parts for a siege, where a unit may go and whom it may shoot at.
* **Rules:** 20 diagrams, signs for the steps of every procedure, and the figures of the official books in 78 articles.
* **Boxes and lists:** a picture for every unit, Hero, Town, building, map tile, location, symbol and part of the catalogue; every tray as a map with the wanted
  compartment marked.
* The credits for the pictures on the About page and in `NOTICE`.
* Tools that measure where the pictures lie in the PDFs, and checks that every entry has one and that none of them gets into the project or the APK.

### Changed

* A tile with two buildings is now built in two steps, as in the game. Running games from version 0.8.0 go on.
* Factions are chosen by their board or colour, Heroes by their card.
* Official pictures and drawn maps are no longer "not planned", see [docs/ROADMAP.md](docs/ROADMAP.md) and [docs/pictures.md](docs/pictures.md).

### Fixed

* After two quick taps, words typed for the place of one component or for the result of one campaign scenario could get to another one. A result that is
  being typed now also stays when the device is turned.

## [0.8.0] - not released yet

The first version of the source code. There is no download yet; see [docs/ROADMAP.md](docs/ROADMAP.md) for what is still missing.

### Added

* **Rules:** 115 articles in 16 groups with page references, 37 open points with what the official texts say and the choice of your table, 198
  official answers, glossary, symbols, units, Heroes, Towns, locations, map tiles, own diagrams.
* **Search** through everything in both languages at once, with or without diacritics.
* **Scenarios:** the 61 scenarios of the ten Mission Books, the Introduction Scenario, three Tournament scenarios, the Battlefield modes, and
  campaigns with results.
* **Play:** setup list with the places in the boxes, guide through rounds and turns, trackers, Combat guide with sieges, guards, trade, Victory
  Points, putting away, undo, the state of a game as text.
* **Boxes:** example storage profile, five miniature trays, find a component, catalogue of the Content Guides, own places, exchange of profiles.
* **More:** language, text size, theme, owned products, table rulings, backup to a file, sources with links to the official PDFs, licences.
* Czech and English, light and dark theme, phone and tablet, Android 8.0 and newer. No permissions, no internet.
* Content pipeline in Python with checks, 34 generated content files.
* Scripts for a debug APK and for a signed release APK.
