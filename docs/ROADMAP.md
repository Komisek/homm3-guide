# Roadmap

What is done, what is only partly there, what was put off and why. The phases are those of the specification,
[analysis/APP-SPEC.md](../analysis/APP-SPEC.md) section 18.

## Where the project stands

Version 0.9.0 contains the code and the texts of phases 3 to 8, and the pictures and drawings that were decided on afterwards. No person has checked
them yet at a table, on a phone or as a second reader. That is most of the work before version 1.0.

| Phase | Goal | State |
|---|---|---|
| 1 | Analysis | done |
| 2 | Decisions and checks | **partly**: the decisions that the app needed are made; the checks with the real components are open |
| 3 | Content foundation | done: content pipeline with checks, own icons and diagrams, all 16 groups of the rules reference in Czech and English |
| 4 | Reference app (v0.1) | done: rules, search, official answers, glossary, symbols, settings, sources, About |
| 5 | Scenarios and setup (v0.2) | done in code; table test 1 is open |
| 6 | Rounds, turns, trackers (v0.3) | done in code; no whole game was played with it yet |
| 7 | Combat (v0.4) | done in code, with typed-in values for the Pack sides; table tests 2 and 4 are open |
| 8 | Expansions (v0.5 to v0.8) | done in code: ten Mission Books, campaigns, Battlefield, Tournament; table test 3 is open |
| – | Pictures, previews and drawings (v0.9), not in the specification | done in code: crop map, download on the device, own drawings on all pages, see [pictures.md](pictures.md); the download was never tried on a real phone |
| 9 | Public release (v1.0) | **open**, see below |

**What changed with version 0.9.** The specification (section 1.5) ruled out official pictures in the app and every use of the network, and this roadmap had put off drawn
maps of the scenarios. The owner of the project decided otherwise on 31 December 2026: nobody should have to wonder whether they hold the right part. The rule for
the project itself stays: no picture of the game in the repository or in the APK. The device of the user downloads them from the publisher when the user asks for it, and
the app draws the maps from data. A map shows the layout at the start; it does not follow the game.

## Before version 1.0

### Needs the game, a phone or a decision by the owner of the project

- [ ] **Try the app on a real phone.** It was only tested on the JVM (simulated Android 8 and 15), because this machine cannot run an emulator.
      The classes of the optimised release build ran there too, once and by hand: a setup, a backup, a second start and thousands of random taps
      found no fault of the optimisation; the same was done again for version 0.9.0, with a download of all pictures. The APK itself has never run anywhere.
- [ ] **Try the download of the pictures on a real phone**, on an old and on a new Android: over Wi-Fi, over mobile data, with a break in the middle, with the app in
      the background, with little storage. The tests use a server and documents of their own. The whole way was run once with the real PDFs and the same engine (PDFium), but on the
      JVM, see [pictures.md](pictures.md).
- [ ] **Compare the drawings with the real components** on the table: the Town Board with its tracks, the Combat boards, the trays, some maps.
- [ ] **Accessibility by hand:** TalkBack, a small phone, the largest text. The tests make sure that every button, drawing and picture to tap has a name and that no text is cut;
      whether the reading order makes sense can only be heard.
- [ ] **Table tests** with the real game: 1. Introduction Scenario from the box to the last round; 2. a Clash scenario with an expansion
      faction; 3. a campaign scenario with an AI Hero; 4. a siege; 5. putting away with the checklist.
- [ ] **Czech proofreading** by a player who owns the Czech edition: about 6000 texts. The official terms were taken from the Czech Rulebook, the sentences
      are ours.
- [ ] **Checks with the components**, eleven questions in [REVIEW.md](../analysis/REVIEW.md) section 8. The most useful ones: which die is yellow and
      which is grey (the app shows them as the Rulebook and the Content Guide do; the booklet of the Introduction Scenario draws them the other way round); the tile ids F16-F18,
      S8 and N22; the top card of the Gold Neutral deck; the Hero cards of Conflux and Cove.
- [ ] **Ask for consent:** Archon Studio about an app that reads their PDFs, and the community wiki about the 75 pictures. The wiki states no licence and no terms of use. If the
      wiki objects, three small files are deleted and the app does without it, see [pictures.md](pictures.md). If the publisher objects, the download has to be taken out of the app; everything else works
      without it, as it does before the first download.
- [ ] **Decide the open points of the specification** (section 20): licence of our own texts and icons (proposal: none for now), contact with Archon
      Studio, Naval Battles owned or not, the proposals for the open rulings, backup of the device on (as now) or off, the list of community links
      (now separate and marked as unofficial).
- [ ] **Legal check** of names, notices and store texts.
- [ ] **Release key**: make it and keep a copy, see [building.md](building.md). The release script is ready and was tested up to the point where it asks for
      the key.

### Work on the project

- [ ] Correct what the points above bring up.
- [ ] Run `tools/check_links.py` right before the release. Last run on 2026-12-31: all 44 official PDFs unchanged; four web pages refuse automatic checks.
      When a PDF has changed, measure its pictures again, see [pictures.md](pictures.md).
- [ ] Release notes and the first GitHub release, by hand.

## Partly there

| What | What works | What is missing and why |
|---|---|---|
| Pack sides of the units | Order, damage and flipping in Combat; the values can be typed in once per unit, next to the picture of the card; all 75 pictures from the community wiki | The official documents give no values and show the Pack side of 49 units only as thumbnails. Values must be read from the cards by the players. |
| Pictures of the models | All Heroes and the models of 147 Unit cards; the trays with everything in them | The Content Guide of the base game shows none of its 21 unit models. They are visible only in the pictures of the trays. |
| Maps of the scenarios | All printed maps of 65 scenarios, drawn from data | The book has no map for three players in "The Realm of Chaos"; the app says so. A direction is shown only for the three tiles for which a book prints one. |
| Pictures in Czech | The pictures of the English PDFs, with Czech names next to them where there is one | The publisher offers the Content Guides, which show the parts, only in English. The figures of the Czech books were not measured. |
| Arrow Tower | It is in the order of a siege and shoots | Its values are not in the data; the app asks for them. |
| Income | Everything the scenario prints, drawn on the tracks of the Town Board; the tracker calculates from the round and the kind of round | What a building changes about the income stands on the Town Board, too small to be read in the official pictures, so it has to be changed by hand. |
| Abilities of the units | 152 texts with symbols, compared with the Rulebook | Doubtful numbers are marked at the unit, for example the Champions. |
| Names of components | All 1397 lines of the Content Guides, 534 with a Czech name | The other 863 keep their printed English name. There is no official Czech one, and we do not invent any. |
| Expansion terms in Czech | An explanation in brackets where it helps | No Czech edition of the expansions was among the sources. |
| Hero cards | All 64 Heroes with values | Which two Heroes share a card is taken from the guides; for Conflux and Cove it is not confirmed. |
| Storage profile | The example with its confidence labels, own places, exchange as a file | 16 gaps of the example are open, for example the compartments of the card tray. A profile cannot be edited as a whole in the app: only places can be recorded. |
| Naval Battles | Its three scenarios, setup, Naval Combat and Creature Banks as articles | The Combat guide has no own mode for ships. The product may not be in the collection, so it could not be checked. |

## Put off

| What | Why |
|---|---|
| Effects of Ability, Spell, Artifact and Specialty cards as texts | The pictures of the cards now show them, but in a low resolution (at most 2.1 pixels per point): most of it can be read, small print and numbers not always. A list to search in, in our own words, has to be made with the real cards. |
| Effects of the buildings | They are printed on the Town Boards, and in the official pictures they are too small to be read. The data has names and costs. |
| Own photos of places in the boxes | Optional in the specification ("later"). It needs a place in the backup file. |
| Newer editions of the PDFs without an update of the app | The app refuses a document whose pictures lie elsewhere, so that it never shows wrong ones. Its crop map comes with the app; loading a newer one would need a server. |
| Pictures from other sources | BoardGameGeek refused our reader, so its terms could not be checked. No other site with pictures of the parts was found. |
| Notes for a whole campaign | Results and what is carried over are kept per scenario; a free log can follow if somebody misses it. |
| Automatic tests of the optimised release build | They need a device or an emulator. So far its classes ran only once on the JVM. |
| App store | First GitHub Releases. The rules of a store about other people's brands must be read before. |

## Not planned

A digital version of the game, a map to play on, a dice roller, accounts, online features, advertising, official pictures or texts inside the app or this repository,
rulings of our own, fan-made scenarios. The reasons are in APP-SPEC section 1.5; for the pictures see "What changed with version 0.9" above.
