# HoMM3 Board Game Guide (unofficial)

[Česká verze](README.cs.md)

An offline Android app for people who play *Heroes of Might & Magic III: The Board Game*. It answers rules questions
together with the page where the answer stands, prepares a scenario step by step, leads you through rounds and Combat, and
knows in which box and tray each component lies. In English and Czech.

> Unofficial fan-made guide. Heroes of Might & Magic III: The Board Game © Archon Studio; Heroes of Might and Magic is a trademark of Ubisoft. Not affiliated.

**You need the board game to use this guide.** The guide explains the rules in its own words. Neither this repository nor
the app contains official artwork, cards, photos or pages. If you like, the app downloads the publisher's public PDFs to your
device and cuts pictures of the components out of them there; see [Privacy](#privacy) and [docs/pictures.md](docs/pictures.md).

<p align="center">
  <img src="docs/screenshots/en-setup.png" width="19%" alt="Setup of a scenario: which Hero model to take and in which box and tray it lies">
  <img src="docs/screenshots/en-round.png" width="19%" alt="Round guide: what to do at the start of round 3 and who gets which income">
  <img src="docs/screenshots/en-combat.png" width="19%" alt="Combat guide: the unit whose turn it is and what it may do">
  <img src="docs/screenshots/en-rules.png" width="19%" alt="Rule article about Paralysis with page references">
  <img src="docs/screenshots/en-boxes.png" width="19%" alt="Map of a tray with the codes of its compartments">
</p>

## What it can do

* **Rules.** 115 short articles about setup, turns, Combat, solo and team games, expansions, Battlefield and Tournament.
  Every rule comes with its official source and page; one tap opens the publisher's PDF there in your browser. Also 198
  official answers, a glossary in both languages, the symbols, 198 unit cards, 64 Heroes, Towns, locations and map tiles.
* **Open points.** Where the official texts differ or are silent, the guide says so: 37 entries with what each text says. Many
  are settled by a later official text. For 12 of them your table chooses how to play; the guide proposes a reading where it
  can, and marks the choice as a table ruling, not as an official one.
* **Search** through everything at once, in both languages, with or without diacritics.
* **Scenarios.** All 61 scenarios of the ten Mission Books, the Introduction Scenario, the three Tournament scenarios and
  the Battlefield modes, with filters for players, length, mode and the products you own. Campaigns remember their results,
  and spoilers stay closed until you open them.
* **Setup.** Choose a scenario, factions and Heroes and tick off the list: starting values, decks, tiles, and where to find
  them, for example "Box 1 › Miniature tray TM1 › compartment C8".
* **At the table.** A guide through rounds and turns with the events of the scenario; trackers for level, resources, income,
  Morale, army and notes; a Combat guide with the order of units, damage, Retaliation, sieges and retreat; the guards of a
  field, trade, Victory Points and putting the game away. The running game is saved after every change and can be undone.
* **Boxes.** What lies where, the five official miniature trays with their codes, and all 1397 lines of the official Content
  Guides. The storage profile that comes with the app is one owner's example. You can record your own places, load
  somebody else's profile or use none.

## What it does not know

The guide only says what the official documents say, and it names what they leave open. For example, the books show only the
Few side of faction units. You can type in the Pack values from your own cards once; the guide then uses them in every
Combat. The effects of individual cards and buildings are not described. The full list is in [docs/ROADMAP.md](docs/ROADMAP.md).

## Status

Version 0.8.0. The source code is complete enough to play with, but **there is no release to download yet**. Automated tests
open every page of the app in both languages and play sample games on a simulated Android 15; the main paths also run on
Android 8. The app has not been tried on a real phone or in a real game yet, and the Czech texts still need a second reader.

## Build it yourself

You need JDK 17 or newer and the Android SDK with platform 36.

```
git clone https://github.com/Komisek/homm3-guide.git
cd homm3-guide
./scripts/build-apk.sh
```

The script runs the tests and writes `dist/homm3-guide-debug.apk`. It runs on Android 8.0 or newer. More in
[docs/building.md](docs/building.md).

## Privacy

There are no ads, no accounts and no analytics. The app uses the internet for one thing only: to download pictures of the
game, and only after you have asked for it.

* The official PDFs come straight from the publisher, `archon-studio.com`. If you leave that choice on, the Pack sides of the
  Unit cards come from a fan site, `en.homm3bg.wiki`. As with any download, these sites see your IP address, the file that is
  asked for, and the name and version of the app. Nothing else is sent.
* The download waits for Wi-Fi without a data limit unless you allow other networks. It can be stopped, and the pictures can be
  deleted, at any time. Everything works without them too.
* The pictures stay on your device and are never part of a backup.

That is why the app has two permissions: `INTERNET`, and `ACCESS_NETWORK_STATE` to tell Wi-Fi from mobile data. Links open in
your browser. Your games and settings stay on your device; you can save them to a file and load them again. If the backup of
your device is switched on in Android, it covers this data too.

## For developers

Kotlin, Jetpack Compose, Room, DataStore; a content pipeline in Python without dependencies.

| Document | About |
|---|---|
| [docs/building.md](docs/building.md) | building, testing, signing a release |
| [docs/architecture.md](docs/architecture.md) | modules, data flow, decisions |
| [docs/content-pipeline.md](docs/content-pipeline.md) | how the texts and data are made and checked |
| [docs/translation-guide.md](docs/translation-guide.md) | Czech texts and the official terms |
| [docs/ROADMAP.md](docs/ROADMAP.md) | what is done, what is missing and why |
| [CHANGELOG.md](CHANGELOG.md) | versions |
| [analysis/](analysis/) | the analysis of the game and the specification this app follows |

## Found a mistake?

Please [open an issue](https://github.com/Komisek/homm3-guide/issues) and name the official document and page. Do not attach
photos or scans of cards or pages.

## Licence

* The **source code** is under the [MIT License](LICENSE).
* The **game content** is not. Rules, scenarios, names, game terms, statistics and component lists of Heroes of Might & Magic
  III: The Board Game belong to Archon Studio and its licensors. The guide describes them in its own words. See
  [NOTICE](NOTICE), also for how to reach us if you represent a rights holder.
* The libraries in the app are under the Apache License 2.0. The app lists them under More › About.
