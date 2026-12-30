## 10. Trackers for the table

Only things the rules themselves ask players to track. Each tracker names its rule. The app mirrors bookkeeping, never the map.

| # | Tracker | What it stores | Rule basis | Notes |
|---:|---|---|---|---|
| T-1 | **Round** | round number, round type, events due | `rulebook` p9; `astrologers-answer` p3; `intro-scenario` p19 (R-05) | the physical Round tracker has slots 1-16 (`intro-scenario` p8, p19); the app shows the scenario's last round |
| T-2 | **Resources** | Gold, Building Materials, Valuables per player; income per resource | `rulebook` p8 (setup steps 8-9), p9 (income in Resource rounds), p16 | starting values come from the scenario data. Income steps offered by the tracker: Gold 10-45 in steps of 5, Building Materials 0-14 in steps of 2, Valuables 0-7 - read with certainty only on the Stronghold, Conflux and Cove boards, best reading on four more, not legible on the Core boards (`town-buildings.json`); free entry stays possible |
| T-3 | **Town actions** | Build / Population / Spell Book used this round, per player | `rulebook` p10 | reset automatically at the start of each round |
| T-4 | **Buildings** | which of the 7 building tiles are built, per player | `rulebook` p17; costs from `town-buildings.json` | shows cost and whether T-2 can pay; the effect text is on the Town Board (not in our data) |
| T-5 | **Hero level and Experience** | level 1-7 in half-level steps | `rulebook` p12, p32, p40 | shows what the new level gives: hand limit, Expert uses, "Search (2) the Ability deck" or a Specialty card (to hand, R-04) |
| T-6 | **Expert uses** | used this round / limit (0-3 by level) | `rulebook` p12 | Battlefield: two readings of the limit (R-34) - follows the table ruling |
| T-7 | **Movement Points** | spent / available: Main Hero 3, Secondary Hero 2, plus bonuses the player adds | `rulebook` p10-11 | the "re-use this field: 1 MP" and "extend combat: 1 MP" buttons live here |
| T-8 | **Morale** | none / Positive / Negative per player | `rulebook` p10; `intro-scenario` p21 (R-15) | disabled for Necropolis (ignores Morale) |
| T-9 | **Army** | unit cards owned, side (Few / Pack) | `rulebook` p26 | units picked from `units.json`; Pack-side statistics are not in our data (the guides show one side), so the player reads them from the card |
| T-10 | **Combat state** | Combat round, initiative order, activated, retaliated, damage, Defense / Paralysis tokens, Spell card used this Combat round | `rulebook` p29-32 | section 6.3 |
| T-11 | **Neutral army helper** | Field Difficulty I-VII x difficulty -> cards to draw per deck | `rulebook` p35 (table checked cell by cell) | a lookup, no state |
| T-12 | **Trade helper** | conversions of the Trade Table | `rulebook` p36; `mb-core` p32 | a lookup; reminder "one service per visit" (R-17) |
| T-13 | **Scenario clock** | rounds left; timed events of the scenario | scenario data (`length_rounds`, `timed_events`) | spoilers stay hidden until due |
| T-14 | **Countdown** | a free countdown in rounds | Time tokens: `mb-stronghold` p4, `mb-conflux` p4, `mb-cove` p4, `mb-sg2` p6 | the books never give the value of a Time token (R-27); the countdown is offered as a substitute and labelled as such |
| T-15 | **Tournament score** | Victory Points per player by the printed table (11 rows: 4 for the enemy Main Hero once, 2 per Secondary Hero, 1 per Mine or Settlement, 1 per Building, 1 per 2 Artifact cards, 1 per Hero level, scenario extras) | `tournament-book` p3, p5-8 | open points shown (no tie-breaker; odd Artifact card), R-37 |
| T-16 | **Battlefield Adventure** | Adventure round (9, 13 or 16), "draw an Adventure card" reminder, no draw in the last round | `battlefield-rulebook` p6 | |
| T-17 | **Campaign log** | section 9.4 | campaign chapters of the Mission Books | |

Deliberately not tracked: positions on the map, visited fields and flags, cards in hand or deck, the Astrologers Proclaim deck. They live on the table, and copying them costs more time than it saves.

[design] All trackers of a session are saved continuously and survive closing the app. A session can be exported as a text summary. "Undo" covers the last change of every tracker.

## 11. Box and storage helper

### 11.1 What it is

[design] A map of where every component family lives, plus a packing checklist. The data has two layers:

| Layer | Valid for | Source | File |
|---|---|---|---|
| Publisher layer | every owner of the same product | official Trays Guides (cavity codes, 132 cavities in 5 trays), printed box contents, content guides | `trays.json`, `components.json` |
| Collection layer ("storage profile") | one owner's boxes | Pavel's skill records and inventory document: 2 boxes, 20 storage units, 33 component families, removal sequence, 16 gaps | `box-mapping.json` |

The app ships the publisher layer for everyone. Pavel's collection layer is a profile; whether it is published with the app as an example ("two all-in boxes") or kept as a private import file is Pavel's decision [open]. Other users start from an empty profile or copy the example and edit it.

### 11.2 Confidence labels

Every location shows one of four labels, exactly as recorded (BOX-MAPPING.md section 1):

| Label | Meaning | Count among the 33 families |
|---|---|---:|
| confirmed by photo | the family is seen in that storage unit on a photo recorded in the skill or the inventory PDF | 27 |
| stated in inventory | written in the inventory document or audit, no photo of the exact place | 3 |
| inferred | our deduction | 0 at family level (used for single steps) |
| unknown | no source | 3 |

"Confirmed by photo" confirms the storage unit, usually not the exact compartment: for example the card tray is confirmed, which compartment holds which deck is not. The app shows this as "Box 1 > card tray > compartment not recorded".

### 11.3 Screens

* **Box browser (SCR-20)**: Box 1 and Box 2 as layer lists (top to bottom, as you unpack), each storage unit with its contents and label. Miniature trays are drawn as our own schematic grid of cavities with the official codes (letter = faction, 1-7 units, 8-9 Heroes, 10 Town; `trays.json`), never as the publisher's picture. Tapping a cavity shows the model's name; the publisher's two omissions are marked (cavity T10 has no legend line, F1 is listed twice - D-13).
* **Find a component (SCR-21)**: type a name ("Arrow Tower", "N8", "Monolith") and get: product, count as printed, box, storage unit, how to recognise it (for example the four Neutral Unit decks by the star colour on the back), confidence, and the guide page.
* **Component catalogue (SCR-23)**: per product, every component line of the content guides (1,387 lines, `components.json`) with counts and pages; the nine caption slips of the guides are shown as warnings (D-01 to D-09).
* **Record a location**: for every "unknown" or "compartment not recorded" the user can type the place (and, later, attach an own photo that stays on the device). User entries are stored in the profile and labelled "recorded by you".
* **Gaps list**: the 16 open gaps with "why it matters" and "smallest fix" (BOX-MAPPING.md section 9), so that one repack with a camera closes most of them.

### 11.4 Put-away checklist (SCR-22)

[design] The reverse of unpacking, per box, as a tick list:

* Box 1, bottom to top (reverse of the photographed removal sequence): large-model tray TM2; tray TM3 with the large-model section; Battlefield obstacle tray and card tray; Battlefield board; standard Combat board; tray TM1; map/player insert with tiles, Town Boards, Hero cards and bags; books and aids.
* Box 2, bottom to top (inventory document; no photographed sequence exists): tray 2; tray 1; punchboards, cubes, plastic tokens, card packs; Town Boards, Hero cards, loose unit cards, tile piles; books, Introduction Scenario, leaflets, Player's Aids, Trays Guide.

Before the box list, a **table sweep** generated from the session: the components the setup wizard pulled, grouped by where they go back (decks to sort by back and type, tokens by bag, tiles by back, models by cavity code). Two records disagree about the Box 1 order (S-09); the app follows the photographed sequence and says so.

## 12. Settings

| Setting | Values | Notes |
|---|---|---|
| Language of the app | System / Čeština / English | uses Android's per-app language setting |
| Language of game content | same as app / Čeština / English | independent, so that a Czech UI can show English rule texts |
| Show the other language's term | on / off | "Odvetný útok (Retaliation)" - helps when cards are in another language than the UI |
| Owned products | 12 switches; presets "Core only", "Big Box 1", "Big Box 1 + 2" | Naval Battles has three states: owned / not owned / not confirmed (default for Pavel's profile: not confirmed) |
| Storage profile | none / example profile / own | section 11.1 |
| Table rulings | list of open rulings with the chosen option | section 8.3; "reset to proposed defaults" |
| Default difficulty | Easy / Normal / Hard / Impossible / ask every time | `rulebook` p35 |
| Spoilers | hide campaign events until due (default) / show | section 9.3 |
| Display | theme (system / light / dark), text size, keep screen on in the Play tab | table use |
| Data | export / import user data as a file; reset session; reset everything | local only; no account |

## 13. About, credits and licensing split

### 13.1 About screen (SCR-26)

[decision] The screen shows, in this order:

1. App name, version, content version and date of the content.
2. The required sentence, verbatim, in English in both language versions:

   > Unofficial fan-made guide. Heroes of Might & Magic III: The Board Game © Archon Studio; Heroes of Might and Magic is a trademark of Ubisoft. Not affiliated.

   In the Czech UI a Czech rendering is shown above it (proposed: "Neoficiální fanouškovský průvodce. Heroes of Might & Magic III: The Board Game © Archon Studio; Heroes of Might and Magic je ochranná známka společnosti Ubisoft. Aplikace není s těmito společnostmi nijak spojena.").
3. **Two licences, stated separately:**
   * "App code: MIT License, Copyright (c) Pavel Rypien." - with a button showing the full `LICENSE` text.
   * "Game content: all game content, names and material belong to Archon Studio. The texts in this app are our own summaries; they are not official rules." - with a button showing the `NOTICE` text.
4. Sources: link to the Sources screen (every official document with its URL) and to `https://archon-studio.com/downloads/heroes-iii`.
5. "Found a mistake?" - how to report it (the project's issue page; URL to be filled in when the repository exists [open]).
6. Open-source licences of the libraries used (generated list).

The same sentence and the licence split are repeated in the repository `README` and in any store listing.

### 13.2 `LICENSE` file - code only

[decision] MIT. Proposed content of the file:

```
MIT License

Copyright (c) Pavel Rypien

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

Scope: this license applies to the source code and build scripts of this
project only. It does not apply to the game content in the content/ directory
or to any names, terms, numbers or other material of Heroes of Might & Magic
III: The Board Game. See NOTICE.
```

Notes: (a) Pavel's wording has no year; a year may be added at the first release [open]. (b) The closing "Scope" paragraph makes the file itself say that it covers code only, as required. Automatic licence detectors may then report "MIT with additions"; the alternative is to keep the file as the plain MIT text and state the scope only in `NOTICE` and `README` [open - we recommend the explicit paragraph].

### 13.3 `NOTICE` file - game content and trademarks

Proposed content:

```
NOTICE

This project is an unofficial, fan-made guide to the board game
"Heroes of Might & Magic III: The Board Game". It is not affiliated with,
endorsed by or sponsored by Archon Studio or Ubisoft.

Heroes of Might & Magic III: The Board Game (c) Archon Studio.
Heroes of Might and Magic is a trademark of Ubisoft.

Game content. All game content of Heroes of Might & Magic III: The Board
Game - rules, scenarios, names of units, heroes, towns, cards and locations,
game terms, statistics and component lists - belongs to Archon Studio and
its licensors. The files in content/ describe that game: facts and numbers
are taken from the official rulebooks, mission books and content guides;
all explanatory texts are summaries written for this project and are not
official rules. No official artwork, card scan, component photograph or
rulebook page is included. The MIT License in LICENSE does not apply to
the game content.

Official sources. The official documents are published by Archon Studio at
https://archon-studio.com/downloads/heroes-iii . This project links to them
and does not redistribute them. The list of documents and pages used is in
content/sources.json.

Icons and diagrams in this project are original drawings made for it.

If you represent a rights holder and want something changed or removed,
please open an issue in the project repository or contact the maintainer.
```

Repository layout that keeps the split visible: `app/` and `tools/` (code, MIT) - `content/` (game data and our texts, covered by `NOTICE`, with its own short `content/README` repeating the notice) - `LICENSE`, `NOTICE`, `README` at the top. What other people may do with our own summary texts (as distinct from Archon's game content) is not settled by Pavel's decision; see section 19.4 [open].
