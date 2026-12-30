# APP-SPEC - Android guide app for Heroes of Might & Magic III: The Board Game

Phase 1 specification. Status: proposal for Pavel Rypien, written 2026-12-30 from the analysis in this folder. No app code exists yet and none was written in this phase.

How to read this document:

* **[rules]** marks a statement taken from the official books; the source is given as `doc` + page (doc ids are those of `data/sources.json`, page = PDF page = printed page).
* **[design]** marks our proposal. Everything about screens, data formats and technology is a proposal.
* **[decision]** marks a product decision Pavel has already made (section 2).
* **[open]** marks a point Pavel still has to decide (collected in section 20).
* Finding ids `R-nn`, `D-nn`, `S-nn` refer to `REVIEW.md`; `G-n` and `V n` to `COMPONENTS.md`.

## 1. Goals, audience, scope, non-goals

### 1.1 Goals

1. **Get a game onto the table without opening five booklets.** The app walks the players through choosing a scenario, pulling the components from the right box and tray, and setting up.
2. **Keep the game moving.** A guided round and turn flow and a guided combat flow say what happens next and remind players of the things the books scatter (round type, income, town-action tokens, hand limit, retaliation).
3. **Answer rules questions at the table in seconds**, in Czech or English, offline, with the official source and page next to every answer.
4. **Be honest about the rules.** Where official texts disagree or are silent (REVIEW.md lists 42 rule findings and 604 logged points), the app says so, shows the recommended default and lets the table record its own ruling. It never invents a ruling.
5. **Help with the physical collection**: where each component lives, and how to pack the boxes again.
6. **Stay legally clean**: own wording, own icons, facts and numbers as data, links to the publisher's PDFs instead of copies.

### 1.2 Audience

| Who | Needs |
|---|---|
| Pavel and his table (Czech speakers, owner of both "big boxes") | Czech texts, setup with his own box and tray locations, the first game taught from the Introduction Scenario, quick rulings |
| Other owners of the game (the app is public) | the same guide filtered to the products they own; storage help limited to the publisher's tray codes |
| New players at any table | plain explanations, a glossary, the Czech and English term side by side |
| Experienced players | fast search, FAQ, the list of open rulings, scenario comparison |

Reading level: the app is used during play, often by non-native English speakers. Texts are short, in everyday words, one idea per sentence.

### 1.3 Scope: products

The game exists as twelve products with their own content guide (`COMPONENTS.md` section 2). The app covers all of them as data; the owned-products filter decides what is shown as playable.

| Product (our id) | Factions | Mission book | Scenarios | In Pavel's boxes | In the app |
|---|---|---|---:|---|---|
| `core` Core Game | Castle, Dungeon, Necropolis | Core Mission Book | 8 | Box 1 | yes - base of everything |
| `tower-sg` Tower + Stretch Goals | Tower | Stretch Goals Mission Book | 10 | Box 1 | yes |
| `rampart` | Rampart | Rampart Mission Book | 5 | Box 1 | yes |
| `fortress` | Fortress | Fortress Mission Book | 5 | Box 1 | yes |
| `inferno` | Inferno | Inferno Mission Book | 3 | Box 1 | yes |
| `battlefield` | - | Battlefield Rulebook (7 modes) | - | Box 1 | yes - own section |
| `stronghold` | Stronghold | Stronghold Mission Book | 6 | Box 2 | yes |
| `conflux` | Conflux | Conflux Mission Book | 7 | Box 2 | yes |
| `cove` | Cove | Cove Mission Book | 6 | Box 2 | yes |
| `sg-regular` Additional Content (Stretch Goals Regular) | extra Heroes | Additional Content Mission Book ("SG2") | 8 | Box 2 | yes |
| `sg-crystal` Stretch Goals Crystal | - (models only) | - | - | Box 2 | storage and component data only |
| `naval-battles` | - | Naval Battles Mission Book | 3 | **not confirmed** | data included; shown as "not owned / not confirmed" until Pavel says otherwise (R-32) |

Also covered: the Introduction Scenario (tutorial, Core components only), the Tournament Book (3 scenarios, scenario creator) and the designers' FAQ booklet Astrologers Answer (104 questions).

Total content to present: 61 Mission Book scenarios, 1 tutorial, 3 tournament scenarios, 7 Battlefield modes (`data/scenario-index.json`, 72 entries); 198 unit-like cards, 64 Hero faces, 10 Town Boards, 107 map tiles, 1,387 catalogued component lines.

### 1.4 Scope: functions

In scope: setup wizard, guided round and turn flow, guided combat, rules reference with search, FAQ and open rulings, scenario browser, table trackers, storage helper, settings, About and licences. Sections 4 to 13 specify each.

### 1.5 Non-goals

| Not planned | Why |
|---|---|
| Replacing the rulebooks | The app summarises and points to the page; the official PDF stays the authority and is one tap away. |
| Official artwork, card scans, photos of components, PDF pages inside the app | [decision] - see section 19. |
| Verbatim rule text | [decision] - own summaries; short marked quotes only where exact words matter. |
| A digital version of the game (playing on the phone, AI opponent, map state) | It is a companion for the physical game. The board on the table is the truth; the app never mirrors the map. |
| Card database with full card effects | Card texts could not be read from the official PDFs (REVIEW.md section 7, limit 1). Names and counts are in; effects can be added later from the physical cards, in our own words. |
| Dice roller | The face distribution of the Attack and Treasure dice is not documented (G-5); the game has physical dice. |
| Accounts, cloud sync, analytics, ads, network features | Offline app [decision]. The app needs no network permission; links open in the user's browser. |
| Rulings of our own | Open points stay open; the app stores the table's choice. |
| Community content (fan scenarios, rewritten rulebook) | Not official. May be listed as "further reading" links only, clearly separated. |
| Paid build infrastructure | [decision] - builds happen locally. |
| iOS, tablets-first layouts, Wear | Target is Android phones; the layout must not break on tablets, nothing more. |

## 2. Product decisions already made by Pavel

These are requirements, not proposals. Each is traced to the section that implements it.

| # | Decision | Where it is implemented |
|---:|---|---|
| PD-1 | The app is **public**: an open, unofficial fan project with attribution to Archon Studio. | 13, 19 |
| PD-2 | **Licensing split.** App code and logic: MIT, "Copyright (c) Pavel Rypien". All game content, names and material belong to Archon Studio. A `LICENSE` file covers only the code; a separate `NOTICE` credits Archon Studio for the game content and Ubisoft for the trademark. The About screen states both. | 13, 19 |
| PD-3 | The About screen contains the sentence: "Unofficial fan-made guide. Heroes of Might & Magic III: The Board Game © Archon Studio; Heroes of Might and Magic is a trademark of Ubisoft. Not affiliated." | 13 |
| PD-4 | All guide text is **our own summary or explanation, in Czech and English**, never a verbatim copy of rulebook passages. Short quotes only where precision is essential, marked as quotes. The content pipeline is built for that: original wording, a source citation per entry instead of copied text. | 7, 14, 16 |
| PD-5 | **No bundled official artwork**, card scans, component photos or PDF pages. Own simple icons and diagrams, plus deep links to the official PDFs and pages on Archon's public site. The URLs are recorded (`data/sources.json`), Czech companion PDFs included. | 7.5, 14.3, 19; COMPONENTS.md section 9 |
| PD-6 | Game data such as unit stats, costs, setup counts and component lists may be shipped as structured data. | 14 |
| PD-7 | **Offline** app; **Czech and English** UI and content. | 12, 14.2, 15 |
| PD-8 | Target: **Android phones** in general (Pavel's device: Pixel 10 Pro). | 15 |
| PD-9 | **Builds happen locally**; no paid CI. | 15.6, 17 |

## 3. Content structure and navigation

### 3.1 Structure

[design] Five top-level destinations in a bottom navigation bar. Search is reachable from every screen (top bar).

| Tab | Purpose | Main screens |
|---|---|---|
| **Play** (Hra) | everything used during a session | Session home, Setup wizard, Round and turn guide, Combat guide, Trackers |
| **Rules** (Pravidla) | look things up | Rules reference, FAQ and open rulings, Glossary, Symbols legend, Units, Heroes, Towns, Locations |
| **Scenarios** (Scénáře) | choose what to play | Scenario browser, Scenario detail, Campaign progress, Battlefield modes, Tournament |
| **Boxes** (Krabice) | the physical collection | Box and tray browser, Find a component, Put-away checklist, Component catalogue |
| **More** (Více) | the rest | Settings, Sources and links, About and licences |

### 3.2 Screen list

| Id | Screen | Content source (data file) | Section |
|---|---|---|---|
| SCR-01 | Session home: current game, resume, "start a new game" | app state | 5 |
| SCR-02 | Setup wizard | `scenario-index.json`, `scenarios/*.json`, `rules-core.json` (22 setup steps), `box-mapping.json`, `trays.json`, `map-tiles.json` | 4 |
| SCR-03 | Round and turn guide | `rules-core.json` (rounds, turn), scenario timed events | 5 |
| SCR-04 | Combat guide | `rules-core.json` (combat), `units.json`, `rules-intro-scenario.json` (clarifications), `rules-battlefield.json` | 6 |
| SCR-05 | Trackers | `rules-core.json` (level table, difficulty table, trade table), `town-buildings.json` | 10 |
| SCR-06 | Rules reference: topic list and article | `rules/*.json` (to be authored from `rules-core.json` and the expansion `rules_sections`) | 7 |
| SCR-07 | Search results | search index over all content | 7.3 |
| SCR-08 | FAQ and open rulings | `faq-astrologers-answer.json`, REVIEW findings turned into entries | 8 |
| SCR-09 | Glossary CZ/EN | `glossary.json` (176 term pairs) | 7.4 |
| SCR-10 | Symbols legend | `rules-core.json` (symbols), COMPONENTS.md section 10 | 7.6 |
| SCR-11 | Unit browser and unit card | `units.json` | 7.6 |
| SCR-12 | Hero browser and hero card | `heroes.json` | 7.6 |
| SCR-13 | Town boards and buildings | `town-buildings.json` | 7.6 |
| SCR-14 | Locations | `rules-core.json` (26 locations), `scenarios/*.json` -> `map_locations` | 7.6 |
| SCR-15 | Scenario browser | `scenario-index.json` | 9 |
| SCR-16 | Scenario detail | `scenarios/<book>.json`, `rules-intro-scenario.json`, `rules-tournament.json` | 9 |
| SCR-17 | Campaign progress | `scenarios/*.json` (campaign, carry-over) + app state | 9.4 |
| SCR-18 | Battlefield modes | `rules-battlefield.json` | 9.5 |
| SCR-19 | Tournament | `rules-tournament.json` | 9.5 |
| SCR-20 | Box and tray browser | `box-mapping.json`, `trays.json` | 11 |
| SCR-21 | Find a component | `box-mapping.json`, `components.json` | 11 |
| SCR-22 | Put-away checklist | `box-mapping.json` (put_away_order) | 11 |
| SCR-23 | Component catalogue | `components.json` | 11 |
| SCR-24 | Settings | app state | 12 |
| SCR-25 | Sources and links | `sources.json` | 7.5 |
| SCR-26 | About and licences | static texts | 13 |

### 3.3 Navigation rules

[design]

* **Every rule statement carries its citation chip** ("Rulebook p30"). Tapping it opens a sheet with the source title, page, language choice and "Open official PDF" (a browser intent to `<url>#page=<n>`; needs a connection, the app itself stays offline).
* **Everything is linkable inside the app**: a glossary term, a unit, a location, an FAQ entry and a finding each have a stable id (section 14); texts link to them, and the guided flows link to the matching reference article ("Why?").
* **One session at a time.** The Play tab keeps the state of one running game (scenario, players, round, trackers). Leaving the tab never loses it; a new game asks before discarding it.
* **Spoiler protection.** Campaign story events are hidden until their round or trigger (the data marks them, section 9.3).
* **The owned-products filter** applies everywhere: content from products not owned is shown greyed with a "not in your collection" label, never hidden, so that cross-references still work.
* **Back always goes up one level**; the guided flows have their own Next / Back that never leave the flow by accident.
