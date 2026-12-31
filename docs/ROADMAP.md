# Roadmap

What is done, what is only partly there, what was put off and why. The phases are those of the specification,
[analysis/APP-SPEC.md](../analysis/APP-SPEC.md) section 18.

## Where the project stands

Version 0.8.0 contains the code and the texts of phases 3 to 8. No person has checked them yet at a table, on a phone or as a second
reader. That is most of the work before version 1.0.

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
| 9 | Public release (v1.0) | **open**, see below |

## Before version 1.0

### Needs the game, a phone or a decision by the owner of the project

- [ ] **Try the app on a real phone.** It was only tested on the JVM (simulated Android 8 and 15), because this machine cannot run an emulator.
      The classes of the optimised release build ran there too, once and by hand: a setup, a backup, a second start and thousands of random taps
      found no fault of the optimisation. The APK itself has never run anywhere.
- [ ] **Accessibility by hand:** TalkBack, a small phone, the largest text. The tests make sure that every button has a name and that no text is cut;
      whether the reading order makes sense can only be heard.
- [ ] **Table tests** with the real game: 1. Introduction Scenario from the box to the last round; 2. a Clash scenario with an expansion
      faction; 3. a campaign scenario with an AI Hero; 4. a siege; 5. putting away with the checklist.
- [ ] **Czech proofreading** by a player who owns the Czech edition: about 6000 texts. The official terms were taken from the Czech Rulebook, the sentences
      are ours.
- [ ] **Checks with the components**, eleven questions in [REVIEW.md](../analysis/REVIEW.md) section 8. The most useful ones: which die is yellow and
      which is grey; the tile ids F16-F18, S8 and N22; the top card of the Gold Neutral deck; the Hero cards of Conflux and Cove.
- [ ] **Decide the open points of the specification** (section 20): licence of our own texts and icons (proposal: none for now), contact with Archon
      Studio, Naval Battles owned or not, the proposals for the open rulings, backup of the device on (as now) or off, the list of community links
      (now separate and marked as unofficial).
- [ ] **Legal check** of names, notices and store texts.
- [ ] **Release key**: make it and keep a copy, see [building.md](building.md). The release script is ready and was tested up to the point where it asks for
      the key.

### Work on the project

- [ ] Correct what the points above bring up.
- [ ] Run `tools/check_links.py` right before the release. Last run on 2026-12-31: all 44 official PDFs unchanged; four web pages refuse automatic checks.
- [ ] Release notes and the first GitHub release, by hand.

## Partly there

| What | What works | What is missing and why |
|---|---|---|
| Pack sides of the units | Order, damage and flipping in Combat; the values can be typed in once per unit | The official documents show only the Few side. Values must come from the cards, not from memory. |
| Arrow Tower | It is in the order of a siege and shoots | Its values are not in the data; the app asks for them. |
| Income | Everything the scenario prints; the tracker calculates from the round and the kind of round | The income tracks of the ten Town Boards could be read reliably on only three pictures, so no board value is preset. |
| Abilities of the units | 152 texts with symbols, compared with the Rulebook | Doubtful numbers are marked at the unit, for example the Champions. |
| Names of components | All 1397 lines of the Content Guides, 534 with a Czech name | The other 863 keep their printed English name. There is no official Czech one, and we do not invent any. |
| Expansion terms in Czech | An explanation in brackets where it helps | No Czech edition of the expansions was among the sources. |
| Hero cards | All 64 Heroes with values | Which two Heroes share a card is taken from the guides; for Conflux and Cove it is not confirmed. |
| Storage profile | The example with its confidence labels, own places, exchange as a file | 16 gaps of the example are open, for example the compartments of the card tray. A profile cannot be edited as a whole in the app: only places can be recorded. |
| Naval Battles | Its three scenarios, setup, Naval Combat and Creature Banks as articles | The Combat guide has no own mode for ships. The product may not be in the collection, so it could not be checked. |
| Maps of the scenarios | The layout in words, with the tiles to take | Drawn plans per scenario need a drawing of our own for 61 scenarios. |

## Put off

| What | Why |
|---|---|
| Effects of Ability, Spell, Artifact and Specialty cards | The cards cannot be read in the official PDFs. They would have to be described from the real cards, in our own words. |
| Effects of the buildings | They are printed only on the Town Boards; the data has names and costs. |
| Own photos of places in the boxes | Optional in the specification ("later"). It needs storage for pictures and a place in the backup file. |
| Notes for a whole campaign | Results and what is carried over are kept per scenario; a free log can follow if somebody misses it. |
| Automatic tests of the optimised release build | They need a device or an emulator. So far its classes ran only once on the JVM. |
| App store | First GitHub Releases. The rules of a store about other people's brands must be read before. |

## Not planned

A digital version of the game, a map on the phone, a dice roller, accounts, online features, advertising, official pictures or texts, rulings of our own,
fan-made scenarios. The reasons are in APP-SPEC section 1.5.
