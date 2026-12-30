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

## 4. Setup wizard

### 4.1 What it does

[design] The wizard turns a chosen scenario into a numbered checklist. Every step says **what to take, how many, from which box and storage unit, and where to put it**, with the rule source. It is generated from data, never written by hand per scenario.

Inputs, asked in this order:

1. **Scenario** (from the scenario browser, section 9) - or "free game by the Rulebook" without a scenario.
2. **Players and factions**: which player takes which faction and Hero, limited to what the scenario allows and to the owned products.
3. **Difficulty**: asked whenever the scenario does not fix it. Campaign books do not prescribe one (R-28), so the wizard asks and says that the book leaves it to the player.
4. **Optional modules** the scenario permits (for example the Battlefield board for Hero-against-Hero fights, `rules-battlefield.json`).
5. **Storage profile**: where the components are (section 11). Default for Pavel: his two boxes.

### 4.2 How the steps are built

[rules] The backbone is the Rulebook's 22 setup steps (`rulebook` p8-9; stored in `rules-core.json` -> `setup_steps`). [design] The wizard merges four layers on top of it:

| Layer | Source | Example |
|---|---|---|
| 1. Core step | `rules-core.json` | step 17: sort the Neutral Units into Bronze, Silver, Gold and Azure decks |
| 2. Scenario values | `scenarios/<book>.json` (map tiles, starting resources, income, buildings, units, AI setup, additional rules) | "Starting resources: 15 Gold, 4 Building Materials, 1 Valuables" |
| 3. Expansion or module pulls | the book's `component_list` and `rules_sections`; BOX-MAPPING.md section 6.1 | Conflux: Summoned Unit cards, Summon and Monolith tokens |
| 4. Location | `box-mapping.json` (`core_setup_step_map`, `component_locations`), `trays.json` (cavity codes), `map-tiles.json` | "Hero model: Box 1, tray TM1, cavity N8" |

Rules for the generator:

* **A scenario value replaces the general value** and is shown with the scenario page; the replaced general rule stays one tap away. Scenario rules that override Core rules on purpose (R-39) are listed again in the last step, "Special rules of this scenario".
* **Tile pulls use the ID printed on the tile.** Where a content guide captions a tile wrongly, the step carries a warning: Inferno Far tiles are F16-F18 (D-01), the Conflux Starting tile is S8 (D-02), "#F11" is not "F11" (D-05).
* **Random pools are shown as pools** ("2 random Far tiles from: F3, F6, F9, #F1-#F3, F13-F15, F10-F12"), filtered to owned products, with a note when the filter makes the pool smaller than the book assumes (no book says what to do then).
* **Known slips of the scenario text** (R-38) appear in the step they affect, with our suggestion marked as such.
* **Counts are shown only where a source states them.** A missing value is shown as "not printed in the book" (for example the starting Gold of `mb-sg` Master, p20-21), never filled in.
* **Every location has its confidence label** (section 11.2). If the place is unknown the step says so and offers "record where it is" (stored in the user's storage profile).
* **Steps can be ticked, skipped and reopened**; progress is saved. A step with several players repeats per player, in seating order.

### 4.3 Worked example: Introduction Scenario with Pavel's boxes

All values below are in the data files; nothing is invented. Sources: `intro-scenario` p6-9 (setup I-VIII), `box-mapping.json`, `trays.json`.

| Wizard step | Take | From | Confidence |
|---|---|---|---|
| 0. Booklet | Introduction Scenario booklet | Box 2, papers (it is on the Box 2 contents list although it uses Core components only) | stated in inventory |
| 1. Map tiles | S1, S2 (Starting), F4, F5, F7, F8 (Far, back II-III), N1, N2 (Near, back IV-V); Far and Near tiles are mixed face down | Box 1, map/player insert (`B1/SEQ-A`) | confirmed by photo; the well of each pile is not recorded |
| 2. Combat board | standard Combat board | Box 1, `B1/SCB` | confirmed by photo |
| 3. Neutral Units | four decks by back: Bronze, Silver, Gold, Azure (sorted, not yet shuffled - tutorial change) | Box 1, card tray `B1/CT` | confirmed by photo; compartment unknown |
| 4. Siege cards | 1 Arrow Tower card, 3 Wall cards, 1 Gate card | Box 1, card tray `B1/CT` | confirmed by photo; compartment unknown |
| 5. Tokens | Gold, Building Materials, Valuables, Black cubes, Damage, Morale, Movement, Paralysis/Defense | Box 1, bags | confirmed by photo; bag of the Paralysis/Defense tokens not identified |
| 6. Heroes | Hero cards Tamika (Necropolis) and Mutare (Dungeon) | Box 1, map/player insert | confirmed by photo |
| 7-13. Faction kits | 2 Town Boards with building tiles (only the Bronze Dwelling stays on the board), town tokens, 20 Gray and 20 Purple cubes, 7 Unit cards each, one Hero model each | Box 1: insert, card tray, bags, trays TM1-TM3 | confirmed by photo (category) |
| 14. Round tracker | Round tracker + 1 Black cube on "1" | tracker: **place unknown** | unknown - gap |
| 15-17. Decks | Astrologers Proclaim, Spell, Artifact, Ability, Statistic cards; the two 9-card starting decks (Mutare: 2 Attack, 2 Defense, 1 Power, 1 Knowledge, Tactics, Dragons I, 1 Magic Arrow; Tamika: 1 Attack, 2 Defense, 2 Power, 1 Knowledge, Offense, Dread Knights I, 1 Magic Arrow) | Box 1, card tray | compartment unknown |
| 18-21. Start values | level I; income 10 Gold / 2 Building Materials / 1 Valuables; resources 15 / 4 / 1; three Bronze units per player on the Few side (Skeletons, Zombies, Wraiths - Troglodytes, Harpies, Evil Eyes) | - | - |
| 22-23. Dice and sides | 8 dice; each player rolls 2 Resource dice, the higher roller chooses a side; Necropolis starts | Box 1, dice bag | confirmed by photo |
| Notes | **Dice colours**: the booklet draws the Resource dice grey and the Treasure dice yellow; the Rulebook and the Core content guide show them the other way round (D-16). Go by the faces, not the colour. **Tutorial changes**: 13 deviations from the normal rules are listed on the last wizard page (`rules-intro-scenario.json` -> `tutorial_only_deviations`). | | |

### 4.4 Expansion and module steps

[design] When the chosen scenario or the players' factions need a product other than Core, the wizard inserts that product's pulls after the Core step they belong to. The list per product (components, guide page, storage unit, confidence) is BOX-MAPPING.md section 6.1 and comes from `components.json` and `box-mapping.json`. Module rules that change setup are taken from the Mission Book's rules chapter (`rules_sections`), for example War Machines (`mb-rampart` p3), Events (`mb-fortress`), Random Town (two official methods, R-26), Subterranean tiles and Gates (`mb-stronghold` p4), Summons and Monoliths (`mb-conflux` p3-6), Sea tiles, Ships and Whirlpools (`mb-cove` p3-5).

Sealed or unpunched material is flagged: five Box 2 card packs are still sealed and four token sheets unpunched (BOX-MAPPING.md section 2), so the first Stronghold, Conflux, Cove or Additional Content game starts with "open pack / punch sheet" steps.

### 4.5 After the game

The wizard's mirror image is the put-away checklist (section 11.4).

## 5. Round and turn flow (guided)

### 5.1 Round guide

[rules] What a round is: Resource rounds and Astrologers' rounds alternate (`rulebook` p9). Round 1 pays no income (`astrologers-answer` p3). Even rounds are Astrologers' rounds - the first card is drawn in round 2 - and odd rounds from round 3 on are Resource rounds with income (`intro-scenario` p19). See R-05 for the comparison of the three texts.

[design] The Round screen shows, for the current round:

| Element | Content |
|---|---|
| Round number and type | "Round 3 - Resource round". Round 1 is labelled "Round 1 - no income (starting resources only)". |
| Start-of-round checklist | Resource round: every player collects income. Astrologers' round: draw, read and resolve one Astrologers Proclaim card. Always: flip all town-action tokens back (`rulebook` p10). |
| Scenario events | timed events of the chosen scenario that fire this round (`timed_events`), shown when the round starts; story text is not reproduced, only the instruction in our words plus the page. |
| Turn order | players in order; Alliance: teams alternate and each team decides which member acts (`astrologers-answer` p3, R-23); scenario-specific order where printed (tutorial: Necropolis first). |
| Last round warning | from the scenario's length; scenarios whose own numbers disagree carry the R-38 note. |
| Next round | moves the tracker; asks for confirmation if a player has not ended the turn. |

### 5.2 Turn guide

[rules] A turn (`rulebook` p10; data: `rules-core.json` -> `turn`):

1. **Start**: discard any cards you want, then draw up to your hand limit (4 at levels 1-2, 5 at 3-4, 6 at 5-6, 7 at level 7; `rulebook` p12).
2. **Act**, in any order:
   * **Town actions**, each once per round, also usable in other players' turns but never during a Combat: Build (one building), Population (recruit and reinforce units, or hire the Secondary Hero - see R-18), Spell Book (buy a spell at the Mage Guild; not in the round the Guild was built, `rulebook` p15).
   * **Movement Points**: the Main Hero has 3 MP, a Secondary Hero 2 (`rulebook` p10-11). One MP moves one field, discovers an adjacent face-down tile, places a new Far tile, extends a Combat against Neutral Units by one round, or re-uses the field the Hero stands on (`astrologers-answer` p3, R-11).
   * **Cards**: on your own turn, or in a Combat that involves your Main Hero (R-10).
   * **Positive Morale** token: draw 1 card, or discard any number and draw as many, or reroll 1 die (`rulebook` p10, p40).
3. **End**: a second Negative Morale makes you discard your hand at the end of the turn (`rulebook` p10).

[design] The Turn screen is a checklist, not a script: the three town actions as toggles, an MP counter, the hand-limit reminder, quick buttons "Enter a field" (opens the location reference) and "Start combat" (section 6). Each line has a "Why?" link to the reference article.

Entering a field: you must resolve it, Combat first; optional effects stay optional but a Visitable field still gets its Black cube (R-11). The app shows the location's effect in our words with the page (`rules-core.json` has the 26 Core locations; expansion locations come from the Mission Books).

### 5.3 Variants

| Mode | What changes in the guide | Source |
|---|---|---|
| Solo campaign | after the player's turn the AI Hero acts: 3 MP, a fixed priority list for movement, AI cards in Combat; the AI wins fights against Neutral Units automatically; no surrender to AI Heroes; rewards for beating an AI Hero only as the scenario says | `rulebook` p33; `astrologers-answer` p10; R-07, R-08 |
| Cooperative | shared goal; Neutral Units are placed by the fixed procedure | `rulebook` p29, p33 |
| Alliance | team turn order; exchange of artifacts and resources between allies | R-22, R-23 |
| Tutorial | scripted first round (33 steps in `rules-intro-scenario.json` -> `scripted_round`), then normal play with the tutorial's 13 deviations | `intro-scenario` p11-18 |
| Battlefield Adventure | no map: a round is an Adventure-card draw; one big Combat at the end | `battlefield-rulebook` p6 |

### 5.4 What the app does not do

It does not enforce anything. Players can tick, untick and jump; the physical game is the state. The guide's job is to remind.

## 6. Combat: guided flow and reference

### 6.1 Entry

[design] "Start combat" asks three questions and then builds the flow:

1. **Against whom?** Neutral Units (pick the Field Difficulty I-VII) / an enemy Hero / a Town or Settlement (siege) / an AI Hero.
2. **Which board?** Standard Combat board, or the Battlefield hex board if the players use that module (changes listed in 6.6).
3. **Who attacks?**

[rules] For Neutral Units the app first checks **Quick Combat**: if the Hero's level is at least 1 above the Field Difficulty the Neutral Units flee and no Experience is gained (`rulebook` p32; `intro-scenario` p15; a Secondary Hero uses the Main Hero's level, `astrologers-answer` p5). Otherwise it shows **how many cards to draw from which deck**, from the Field Difficulty Level Table (`rulebook` p35, checked cell by cell; `rules-core.json` -> `difficulty`). Example: difficulty Normal, field III = 2 Bronze + 1 Silver.

### 6.2 Setup steps

[rules]

| Situation | Steps | Source |
|---|---|---|
| Any | The board has 4 columns and 5 rows: backline, frontline, centerline, frontline, backline. Each side deploys up to 5 units on its own two rows, never on the centerline. | `rulebook` p29; `intro-scenario` p12; R-09 |
| Neutral Units, Clash or Alliance | The player who has just ended their turn controls them and places them, Ranged units in the backline if possible. | `rulebook` p29; R-12 |
| Neutral Units, solo or co-op | Ranged on the backline, others on the front row, from the controller's left in falling Initiative; overflow to the backline; ties: higher tier first. | `rulebook` p29 |
| Hero against Hero | Attacker deploys first, then the defender. | `rulebook` p29 |
| Siege with a Citadel | Walls and Gate on the centerline, the defender chooses the Gate's space; the Arrow Tower lies outside the board. An absent defender may pay 8 Gold to defend with the army but without cards. | `rulebook` p17; `astrologers-answer` p5; `intro-scenario` p25-26; R-13 |

### 6.3 Combat round loop

[design] The app keeps an **initiative list**: the player enters the units in play (picked from `units.json`, so Initiative, Attack, Defense and HP are pre-filled, with a warning where a value was uncertain in transcription). The list is sorted by Initiative; on a tie between the sides the attacker goes first (`rulebook` p31). For the active unit the screen shows the activation steps:

[rules] (`rulebook` p30-31; data: `rules-core.json` -> `combat.round_order`)

1. Move according to the unit type; movement and adjacency are orthogonal (R-09).
2. Cards with the Activation or Ongoing symbol - **timing differs between two official texts** (R-19): the app teaches "card first, then move, then attack", which is legal under both, and shows a note.
3. Attack, or Defend instead (the unit gets a Defense token and its activation ends). Ranged units attack before moving; a Ranged unit with an enemy next to it may only target adjacent enemies; the Ranged penalty (roll 2 Attack dice, use the lower) applies against an adjacent unit, from backline to backline, and also when it retaliates (R-14).
4. Before the roll both sides may play Instant cards; roll the red Attack die (-1, 0 or +1) and add modifiers.
5. Damage = Attack minus Defense. A Pack that takes its HP in damage flips to Few and keeps the excess; a Few unit that takes its HP is removed (`rulebook` p26).
6. A surviving adjacent defender that has not retaliated in this Combat round strikes back once; mark it (the Rulebook uses a Black cube, p30).
7. Next unit; when all have acted the Combat round ends.

Per-unit state the screen tracks (all rule-based): activated this round, retaliated this round, damage, Few/Pack side, Defense token, Paralysis token, "one Spell card per Combat round" per player (`rulebook` p30).

Rulings shown inline where they matter:

* **Paralysis**: the token comes off early only on 1 or more damage (R-01).
* **Ignore Retaliation**: official texts disagree on first attack / every attack (R-02); the app shows both and the table's stored choice.
* **Neutral Units** must attack and never defend (R-12).

### 6.4 Length and end

[rules]

* Against Bronze, Silver or Gold Neutral Units a Combat lasts 1 Combat round; each further round costs 1 MP; otherwise the Hero retreats to the field it came from and the field is not visited. Against Azure units and enemy Heroes it lasts until one side is beaten or surrenders (`rulebook` p29).
* Surrender: only against another player, 10 Gold, Hero to an own Town or Settlement; not while defending a Town (`rulebook` p32). No surrender against AI Heroes (R-08).
* Experience: field difficulty or enemy level below your level - nothing; equal - 1 step (half a level); higher - 2 steps; Azure - straight to level 7 (`rulebook` p32). AI Heroes: only what the scenario states (R-07).
* A defeated Main Hero (by another player) pays 5 Gold, takes Negative Morale and moves to a Town or Settlement (`rulebook` p32).
* **All units lost against Neutral Units**: the two later booklets disagree (R-03). The end-of-combat screen shows both readings and applies the table's stored choice; default as proposed in R-03.

[design] The end screen sums up: result, Experience steps to mark, units to flip or remove, tokens to return, "field visited / not visited", MP spent on extra rounds.

### 6.5 Combat reference (same content, not guided)

One scrollable article per topic, each with citations: board and deployment; unit types (Ground, Flying, Ranged) and the Ranged penalty; attack and damage; retaliation; Defense and Paralysis tokens; card timing (Instant, Activation, Ongoing, Permanent); obstacles and Effect Obstacles (R-06); siege (Walls, Gate, Arrow Tower); Quick Combat; retreat and surrender; Experience; Secondary Hero in Combat (no cards, `rulebook` p11); AI in Combat (`rulebook` p33); War Machines (R-25); Conflux summons (R-24).

### 6.6 Battlefield board

[rules] Differences the guide switches on when the hex board is chosen (`battlefield-rulebook` p5-13; R-34, R-35): Ranged units either move or attack; Ranged penalty against adjacent units and at 8 or more hexes; up to 7 units in Adventure and Skirmish LARGE; an Initiative token breaks ties; siege with 4 Walls, 1 Gate and no Arrow Tower; no round limit against Neutral Units on this board. Not printed anywhere, so the app asks the table: the number of obstacles per player, the Expert-use rule (two readings, R-34), who controls Neutral Units.

### 6.7 Naval Combat

Reference only, and only if Naval Battles is marked as owned. The rules have several open points (R-32).

## 7. Rules reference with full-text search

### 7.1 Principles

* [decision] Every text is **our own summary**, written separately in Czech and in English. No rulebook passage is copied. A short quote appears only where the exact official words are the point (for example to show a contradiction); it is stored in its own field, shown in quotation marks with the source, and kept in the source language.
* **Every entry has at least one citation**: document id + page. Entries without a citation fail the content check (section 16).
* **One entry, one idea.** Articles are short; long topics are split and linked.
* **Disagreements are visible.** An entry whose rule is affected by a REVIEW finding carries a banner: "Official texts differ" (R-01, R-02, R-03, R-04, R-18, R-19, R-22, R-24, R-34), "Not defined by the publisher" (R-27, R-28, R-32, R-36, R-37 and the R-41 points) or "Clarified later" (R-05 to R-17). The banner opens the comparison and the table's stored ruling.

### 7.2 Topic tree

[design] The tree follows how the game is played, not how the books are ordered. Source data in brackets.

| Group | Articles (examples) | Data |
|---|---|---|
| A. Start here | what the game is, modes (Clash, Co-op, Campaign, Alliance), how to read a card, how to read a tile | `rules-core.json` modes; COMPONENTS.md section 9 |
| B. Setup | the 22 steps, starting deck of 9 cards, difficulty and Starting Bonus, who starts (R-21) | `rules-core.json` setup_steps, difficulty |
| C. Rounds and turns | round types and income (R-05), turn, town actions, Movement Points, Morale, timed events | rounds, turn |
| D. Heroes | Main Hero, levels and what each gives, Experience, Specialty cards (R-04), Secondary Hero (R-18) | heroes, level_effects |
| E. Cards | deck, hand, discard and reshuffle, Search, Remove, effect types (Instant, Activation, Map, Ongoing), Expert effects, Spells and the Mage Guild, Artifacts, Ability and Statistic cards, Permanent cards, Schools of Magic (R-33) | cards; expansion `rules_sections` |
| F. Resources | Gold, Building Materials, Valuables; Resource and Treasure die results; Trade Table; Trading Post (R-17) | resources, trade_table |
| G. Town | Town Board, buildings and costs per faction, building, recruiting, reinforcing, defending, capturing | town; `town-buildings.json` |
| H. Map | tile types and backs, discovering and placing tiles, entering and visiting fields (R-11), flags, the location list | map, locations; `map-tiles.json` |
| I. Units | card anatomy, Ground / Flying / Ranged, tiers, Few and Pack, Neutral Units (R-12) | units; `units.json` |
| J. Combat | the articles of section 6.5 | combat; `rules-intro-scenario.json` |
| K. Solo and campaigns | AI Hero, AI cards, campaign rules, carrying a deck between scenarios, difficulty in campaigns (R-28) | solo_ai; `scenarios/*.json` rules_sections |
| L. Co-op and Alliance | shared goals; teams, turn order (R-23), exchange (R-22) | `rules_sections` |
| M. Expansion modules | War Machines (R-25), Events, Empowered Statistics, Summon and Summoned Units (R-24), Random Town and Town cards (R-26), Subterranean tiles and Gates, Monoliths, Time tokens (R-27), Spell Scrolls, Quicksand, Attack / Corrosion / Weakness / Clone / Force Field tokens, Elemental tiles and damage, Sea tiles, Ships, Whirlpools (R-31), Pandora's Box cards, Land Mine, Advanced Settings (Chaos cards, Gold Pool, Draft Start, Neutral Army), Naval Combat, Creature Banks, Stack tokens, Empowered Ability | `scenarios/<book>.json` -> `rules_sections`, `map_locations`, `tables` |
| N. Battlefield | Adventure, Skirmish, Battlefield in regular games; differences from Core combat (R-34, R-35) | `rules-battlefield.json` |
| O. Tournament | format, map building, Victory Points, additional rules (R-36, R-37), scenario creator | `rules-tournament.json` |
| P. Optional rules | the 14 optional rules of the Rulebook with their effect on difficulty | `rules-core.json` optional_rules |

### 7.3 Full-text search (Czech + English)

[design]

* **What is indexed**: reference articles, FAQ entries, open rulings, glossary terms, symbols, units, Heroes, buildings, locations, scenarios, components, storage places. Each hit shows its type, title, a snippet and the source chip.
* **Both languages are always searched.** A Czech query finds entries through their Czech text and through the glossary pair (searching "odvetný útok", or just "odvet", finds the entries about Retaliation even in English mode). Hits in the current content language rank first.
* **Normalisation**: lower case; diacritics folded ("útok" = "utok"); prefix matching, because Czech inflects ("jednotky", "jednotek" both match "jednot"); no stemming library.
* **Synonyms and aliases** come from data: the 176 Czech-English term pairs of `glossary.json`, and an alias list for things the publisher names in two ways (D-19; for example "Astrologers Answer" = "Designer's Commentary", "Introduction Scenario" = "Rulebook Supplement", "Additional Content" = "SG2" = "Stretch Goals Regular", "Stack token" = "Stacked Unit token", "Subterrain" = "Subterranean", "Wolf Raiders" = "Wolf Riders").
* **Ids are searchable**: "F16", "#F11", "R-05", "AA-p06-02", "T10" (tray cavity) jump straight to the item.
* **Filters**: content type; owned products only; language of the hit.
* **Ranking**: exact title > alias or glossary term > heading > body; an entry with an "official texts differ" banner is never ranked below its plain twin.
* **Empty result**: suggests the glossary and shows "not found in the app - this does not mean the rules are silent".
* **Technology**: a local index built on first launch from the bundled content (section 15.3). No network.

### 7.4 Glossary

176 verified Czech-English pairs from the Czech and English Rulebook (`glossary.json`; categories: components, locations, unit names, flow, combat, cards, units, heroes, town, modes, resources, factions). Each term links to its article. **Gap:** expansion terms have no verified Czech form yet because only the Czech Rulebook was read (R-40); until the other Czech companions are read, such terms are shown in English with a "Czech term not verified" mark rather than with an invented translation.

### 7.5 Citations and links to official documents

[decision] The app bundles no PDF and no page image. It stores, per document, the public URL on Archon Studio's site (`data/sources.json`: 29 English documents, 15 of them with a Czech companion; all 44 URLs answered HTTP 200 on 2026-12-30).

* Citation chip format: short title + page, for example "Rulebook p30", "Astrologers Answer p6", "Cove MB p13".
* Deep link: `<url>#page=<n>`. Printed page numbers equal PDF page numbers in all 29 English books, so the chip number is the number to jump to.
* Czech companions: the user chooses per tap "English" or "Czech" PDF. Page alignment between the Czech and English files is verified only roughly for the Rulebook (148 of the 176 glossary terms first appear on the same page in both); for the other 14 Czech files it is unchecked. Until checked, Czech links open the same page number with the note "page may differ slightly".
* The Sources screen (SCR-25) lists every document with title, product, pages, version as printed ("1.0 ENG"), both URLs and the downloads page `https://archon-studio.com/downloads/heroes-iii`.
* Community links (rules rewrite, wiki) may be listed in a separate "Unofficial - further reading" block. They were not verified in this analysis and are never used as citations.
* Link health is checked by a local script before each release (section 16), not by the app.

### 7.6 Reference lists built from data

| List | Shows | Data and its limits |
|---|---|---|
| Units (SCR-11) | name, faction or "Neutral", tier, type, Attack, Defense, HP, Initiative, costs, ability in our words, copies, product, source page; our own card diagram | `units.json`: 198 cards. One side only for faction units (Few); ability symbols not recorded; 15 values on 13 cards flagged uncertain; Czech summaries not yet written |
| Heroes (SCR-12) | name, class, faction, Might or Magic, the four statistics, starting Ability card, Specialty name, Magic Arrow copies in the starting deck, product | `heroes.json`: 64 faces on 32 cards; the pairing of faces on physical cards is not verified for Box 2 (S-06) |
| Towns (SCR-13) | per faction: building names and costs (Gold / Building Materials / Valuables), what each building is for in general terms | `town-buildings.json`: 10 boards, 70 tiles. Building effects are not legible in the sources (gap). Income tracks (8 spaces each): read with certainty on the Stronghold, Conflux and Cove boards (Gold 10-45 in steps of 5, Building Materials 0-14 in steps of 2, Valuables 0-7), the same as a best reading on Tower, Rampart, Fortress and Inferno, not legible on the three Core boards |
| Locations (SCR-14) | name, category (visitable, revisitable, flaggable ...), effect in our words, product | `rules-core.json` (26 Core locations); `map_locations` of each Mission Book; same name with different rules is kept apart by product (R-30) |
| Symbols (SCR-10) | our own icon + meaning for card, unit and map symbols | `rules-core.json` symbols_legend; COMPONENTS.md section 10 |
| Map tiles | ID, type, back, product, box; caption warnings | `map-tiles.json`: 107 tiles; what is printed on each tile is not recorded (gap) |

## 8. FAQ and edge cases

### 8.1 Sources of entries

| Source | Entries | How used |
|---|---:|---|
| Astrologers Answer (designers' FAQ booklet, 2023) | 104 | each question and answer summarised in our words (`faq-astrologers-answer.json`), tagged by how it relates to the Rulebook: restates 22, clarifies 21, adds 22, not covered by the Rulebook 34, changes 3, conflicts 2 |
| Introduction Scenario (2024) | 94 | clarifications of Core rules (`rules-intro-scenario.json`): clarifies 51, adds 30, restates 7, conflicts 5, tutorial-only change 1. Shown as FAQ entries where they add something; the 13 tutorial-only deviations are shown only inside the tutorial |
| REVIEW.md findings | 42 + 22 | rule findings R-01 to R-42 become "ruling" entries; document findings that affect play (wrong tile captions, dice colours) become "watch out" entries |
| Per-book issue logs | 604 | not shown as a list; the relevant ones appear on the scenario or module page as "not defined by the publisher" |
| The skill's edge case EC-2026-001 (Tournament mulligan) | 1 | covered by R-36, written from the official text |
| Pavel's learned notes | - | private. They feed the "how to recognise" hints of the storage helper and Pavel's own table notes; whether any of it ships in the public build is Pavel's call [open] |

### 8.2 Entry format

[design] Question (CZ/EN) - short answer (CZ/EN, our words) - status - sources - optional comparison table - related entries.

Status values:

| Status | Meaning | Example |
|---|---|---|
| `official` | one official text answers it, nothing contradicts | Fire Wall can be entered (R-06) |
| `official-later-text` | a later official text changes or completes the Rulebook | paralysis (R-01), round 1 income (R-05) |
| `official-conflict` | official texts disagree and nothing ranks them | all units lost against Neutral Units (R-03) |
| `undefined` | no official text covers it | value of a Time token (R-27) |
| `scenario-slip` | a scenario page disagrees with itself | the R-38 lines |
| `our-reading` | our inference, marked as such | Whirlpools with two tokens (R-31) |

### 8.3 Table rulings

[design] For every `official-conflict` and `undefined` entry the app offers the documented readings as options (for example R-03: "to own Town or Settlement" / "back to the previous field" / the combination proposed in REVIEW.md), pre-selects the default proposed in REVIEW.md, and stores the table's choice. The choice is shown wherever the rule appears in the guided flows, always labelled "table ruling - not official". A "rulings of this table" list can be exported as plain text for a tournament or a new group.

The app never adds a ruling of its own and never presents a table ruling, a community answer or our reading as official.

## 9. Mission and scenario browser

### 9.1 What can be chosen

72 entries (`data/scenario-index.json`): 61 Mission Book scenarios, the Introduction Scenario, 3 Tournament scenarios, 7 Battlefield modes.

| Book (doc id) | Product | Pavel's box | Scenarios | Modes | Players | Rounds | Pages of the book |
|---|---|---|---:|---|---|---|---:|
| Core Mission Book (`mb-core`) | `core` | Box 1 | 8 | 3 clash, 2 cooperative, 3 campaign | 1-3 | 7-14 | 32 |
| Stretch Goals Mission Book (`mb-sg`) | `tower-sg` | Box 1 | 10 | 10 campaign | 1 | 8-13 | 44 |
| Rampart Mission Book (`mb-rampart`) | `rampart` | Box 1 | 5 | 1 clash, 1 alliance, 3 campaign | 1-4 | 10-14 | 28 |
| Fortress Mission Book (`mb-fortress`) | `fortress` | Box 1 | 5 | 1 clash, 1 alliance, 3 campaign | 1-4 | 10-14 | 28 |
| Inferno Mission Book (`mb-inferno`) | `inferno` | Box 1 | 3 | 2 clash, 1 alliance | 2-4 | 11-14 | 16 |
| Stronghold Mission Book (`mb-stronghold`) | `stronghold` | Box 2 | 6 | 1 clash, 1 cooperative, 1 alliance, 3 campaign | 1-4 | 10-13 | 36 |
| Conflux Mission Book (`mb-conflux`) | `conflux` | Box 2 | 7 | 1 clash, 1 cooperative, 1 alliance, 4 campaign | 1-4 | 10-16 | 48 |
| Cove Mission Book (`mb-cove`) | `cove` | Box 2 | 6 | 2 clash, 1 alliance, 3 campaign | 1-4 | 11-14 | 40 |
| Additional Content Mission Book (SG2) (`mb-sg2`) | `sg-regular` | Box 2 | 8 | 5 clash, 3 campaign | 1-4 | 10-16 | 48 |
| Naval Battles Mission Book (`mb-naval`) | `naval-battles` | not confirmed | 3 | 1 clash, 1 cooperative, 1 solo | 1-4 | 11-16 | 24 |
| **Total** | | | **61** | | | | |

Also: Introduction Scenario (`intro-scenario`, 2 players, tutorial, Core components only; booklet kept in Box 2), Tournament Book (`tournament-book`, 3 scenarios for 2 players: 8, 11 and 14 rounds), Battlefield Rulebook (`battlefield-rulebook`, 7 modes for 2 players).

Campaigns (solo; scenarios are played in order and carry the deck over):

| Campaign (as printed) | Faction | Book | Scenarios, in order | Other products the scenarios name |
|---|---|---|---|---|
| Castle Campaign | Castle | `mb-core` | 1. Homecoming; 2. Guardian Angels; 3. Steadwick's Liberation | - |
| Dungeon Campaign - Dragon's Blood | Dungeon | `mb-sg` | 1. Savaging the Scavengers; 2. Blood of the Dragon Father; 3. Blood Thirsty | - |
| Necropolis Campaign - Rise of the Necromancer | Necropolis | `mb-sg` | 1. Target; 2. Master; 3. Duke Alarice | - |
| Tower Campaign - The Dragon Slayer | Tower | `mb-sg` | 1. Crystal Dragons; 2. Rust Dragons; 3. Faerie Dragons; 4. Azure Dragons | required: `fortress`, `rampart` |
| Dead-Cold Revenge | Rampart | `mb-rampart` | 1. Search for a Killer; 2. Final Peace; 3. Agents of Vengeance | - |
| Playing with Fire | Fortress | `mb-fortress` | 1. Farming Towns; 2. March of the Undead; 3. Burning of Tatalia | - |
| Stronghold Campaign - Barbaric Brotherhood | Stronghold | `mb-stronghold` | 1. Harvest; 2. Gathering the Legion; 3. Secrets Revealed | optional: `fortress`, `rampart` |
| Conflux Campaign - Masters of the Elements | Conflux | `mb-conflux` | 1. Troubled Walking on Clouds; 2. Dancing in Water and Fire; 3. Hard Place; 4. Master of the Elements | tile pools: `fortress`, `rampart`, `tower-sg` |
| Cove Campaign - Terror of the Seas | Cove | `mb-cove` | 1. Evenmorn; 2. In Search of the Horn; 3. Treachery | - |
| Inferno Campaign - Makers of Sorrows | Inferno | `mb-sg2` | 1. A Devilish Plan; 2. Strike the Iron While It’s Cold; 3. Keepers of Sorrows | required: `conflux`, `inferno`, `rampart` |

The full list of the 61 scenarios with mode, players, length, pages and requirements is Appendix A.

### 9.2 List and filters

[design] Filters: number of players (1 / 2 / 3 / 4); mode (Clash, Cooperative, Campaign, Alliance, Solo, Tournament, Battlefield, Tutorial); length in rounds; factions wanted; "only what I can play with my products". Sort by book, length or title. A scenario that needs a product the user does not own stays visible with the missing product named.

"Expansions needed" has three levels, kept apart in the data because the books are vague here:

| Level | Meaning | Field |
|---|---|---|
| stated | the book says so in words (8 scenarios, for example Rust Dragons needs Fortress, `mb-sg` p30) | `products_stated_in_text` |
| derived | Core + the book's own product + the products of the tile IDs the setup names - our inference, a lower bound | `products_required_derived` |
| pool | products whose tiles are only part of a random pool; without them the pool is smaller | `products_of_tile_pools` |

No Mission Book prints a complete "required products" line (S-13); the app says so on the scenario page instead of pretending to know.

### 9.3 Scenario page

| Block | Content | Notes |
|---|---|---|
| Header | title, book, pages (chip opens the PDF page), mode, players, length, campaign position | as extracted |
| Needs | products (three levels above), factions and Heroes fixed by the scenario, special components | owned-products check |
| Setup summary | map tiles (IDs and pools), starting resources, income, buildings, units, difficulty or bonus, AI setup | numbers as data; "not printed" where the book is silent |
| Goal | victory and loss conditions in our words | short quote only if the wording is disputed |
| Special rules | additional rules of the scenario in our words; overrides of Core rules marked (R-39) | |
| Timed events | round or trigger + instruction in our words | hidden behind "reveal" in campaigns (spoilers); story text is never reproduced |
| Known slips | the R-38 line(s) for this scenario and the points from its issue log | labelled "the official text is inconsistent here" |
| Buttons | "Set up this scenario" (section 4), "Open the official page" | |

The map layout is described in words (tile list, which tiles start face up, where Heroes stand) and by a simple own diagram where we draw one; the official layout picture is not reproduced - the page chip opens it in the PDF.

### 9.4 Campaign progress

[rules] Campaign scenarios are linked: the deck of Might and Magic and other things carry over as each book's campaign rules say (`mb-core` p18-19; `mb-stronghold` p14-16; `mb-conflux` p16-18; `mb-cove` p13-15; `mb-sg2` p22-24; data field `campaign_carry_over`). [design] The app keeps, per campaign: scenarios finished, the result, the chosen difficulty (R-28), the Hero used (Hero change between scenarios: R-29), free-text notes for what the book says to keep. It does not store the deck card by card unless the player types it in.

### 9.5 Battlefield and Tournament pages

* **Battlefield** (SCR-18): the three Adventure sizes (9, 13 or 16 rounds, then one big Combat), the three Skirmish sizes, and "Battlefield in regular games", each with setup facts, the changed combat rules (6.6) and the open points (R-34, R-35). Source: `rules-battlefield.json` (7 modes, 12 tables).
* **Tournament** (SCR-19): format rules, the Victory Point table (11 rows), the three scenarios (8, 11 and 14 rounds), the scenario creator, and the open points (R-36, R-37). Source: `rules-tournament.json`.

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

## 14. Data model

### 14.1 Principles

1. **All game content is data** (JSON), outside the code, in one `content/` folder. The app code knows the schema, not the game.
2. **Three kinds of content are kept apart in every record**, because they have different legal and quality status:
   * **facts** - names, numbers, counts, ids, page numbers: directly extracted from the official documents [decision PD-6];
   * **texts** - explanations in Czech and English: written by us, never copied [decision PD-4];
   * **inferences** - anything we concluded (requirements, defaults, normalised categories): labelled as ours.
3. **Every record says where it comes from** (`citations`) and how it was obtained (`provenance`).
4. **Stable ids.** Ids never change once published; texts link to ids.
5. **Unknown is a value.** A missing fact is `null` plus an entry in `gaps` or `uncertain_fields` - never a guess. The UI shows "not printed" / "not legible in the source".

The files produced by this analysis (`analysis/data/`, described in `data/README.md`) are the raw material. The app's `content/` files are derived from them in Phase 2 by adding the Czech and English texts and the ids used for linking.

### 14.2 Shared building blocks

```jsonc
// Localised text. Both languages are separate original texts, not machine pairs.
// null = not written yet -> the app falls back to the other language and shows a "not translated yet" tag.
"LocalizedText": { "cs": "Výrobní kolo", "en": "Resource round" }

// Citation: document id from sources.json + page (PDF page = printed page).
"Citation": { "doc": "rulebook", "page": 30, "to_page": 31, "note": "Combat terminology" }

// Short verbatim quote - only where exact words matter. Checked by the pipeline: length limit, must sit in this field.
"Quote": { "text": "is attacked or takes any damage", "lang": "en", "doc": "rulebook", "page": 30, "why": "shows the contradiction with the later texts" }

// How a field group was obtained.
"Provenance": {
  "facts": "extracted",            // extracted | inferred
  "text": "summarised",            // summarised (our words) | quote
  "read_from": "text layer",       // text layer | page picture | owner record
  "checked_on": "2026-12-30",
  "uncertain_fields": []
}
```

Text fields use a small Markdown subset (paragraphs, lists, bold) plus two link forms: `[[rules/combat/retaliation]]` (link to an id) and `{{term:retaliation}}` (insert the official term from the glossary in the current language).

Enumerations used across files:

| Field | Values |
|---|---|
| `product` | `core`, `tower-sg`, `rampart`, `fortress`, `inferno`, `battlefield`, `stronghold`, `conflux`, `cove`, `naval-battles`, `sg-regular`, `sg-crystal` |
| `status` (rules, FAQ) | `official`, `official-later-text`, `official-conflict`, `undefined`, `scenario-slip`, `our-reading` |
| `confidence` (storage) | `photo`, `inventory`, `inferred`, `unknown`, `user` |
| `tier` | `bronze`, `silver`, `gold`, `azure` |
| `unit_type` | `ground`, `flying`, `ranged` |
| `mode` | `clash`, `cooperative`, `campaign`, `alliance`, `solo`, `tournament`, `battlefield`, `tutorial` |

### 14.3 Example schemas

All example values are real data from `analysis/data/`; Czech strings in the examples are illustrative drafts to be reviewed.

**Source document** (`sources.json`) - facts only:

```json
{
  "id": "rulebook",
  "title": "Core Rulebook",
  "product": "core",
  "url": "https://archon-studio.com/files/manuals/homm/homm-rulebook_EN.pdf",
  "pages": 40,
  "version_printed": "1.0 ENG",
  "copyright_year_printed": "2022",
  "printed_page_equals_pdf_page": true,
  "czech_companion": { "url": "https://archon-studio.com/files/manuals/homm/HoMM-Rulebook_CZ.pdf" }
}
```

**Rules article** (`rules/rounds/round-types.json`) - our text + citations:

```json
{
  "id": "rules/rounds/round-types",
  "group": "C",
  "title": { "cs": "Typy kol a příjem", "en": "Round types and income" },
  "summary": {
    "cs": "Střídá se Výrobní kolo a Hvězdářské kolo. V 1. kole se příjem nevybírá.",
    "en": "Resource rounds and Astrologers' rounds alternate. Round 1 pays no income."
  },
  "body": [
    { "type": "list", "items": [
      { "cs": "Sudá kola jsou Hvězdářská: na začátku se lízne a vyhodnotí jedna hvězdářská vyhláška.",
        "en": "Even rounds are Astrologers' rounds: draw and resolve one Astrologers Proclaim card at the start." },
      { "cs": "Lichá kola od 3. kola jsou Výrobní: na začátku si každý hráč vezme příjem.",
        "en": "Odd rounds from round 3 on are Resource rounds: every player collects income at the start." }
    ] }
  ],
  "facts": { "first_round_income": false, "astrologers_rounds": "even", "first_income_round": 3 },
  "citations": [
    { "doc": "rulebook", "page": 9 },
    { "doc": "astrologers-answer", "page": 3 },
    { "doc": "intro-scenario", "page": 19 }
  ],
  "quotes": [],
  "status": "official-later-text",
  "findings": ["R-05"],
  "products": ["core"],
  "related": ["rules/turn/start-of-turn", "faq/AA-p03-02"],
  "provenance": { "facts": "extracted", "text": "summarised", "read_from": "text layer", "checked_on": "2026-12-30", "uncertain_fields": [] }
}
```

**FAQ entry** (`faq/astrologers-answer.json`) - summarised question and answer:

```json
{
  "id": "faq/AA-p06-02",
  "question": {
    "cs": "Platí schopnost „ignoruje odvetný útok“ pro všechny útoky jednotky, nebo jen pro první?",
    "en": "Does an ability that ignores the Retaliation Attack cover all of the unit's attacks or only the first?"
  },
  "answer": { "cs": "Pro všechny útoky jednotky.", "en": "All of the unit's attacks." },
  "status": "official-conflict",
  "relation_to_core_rulebook": "conflicts",
  "citations": [ { "doc": "astrologers-answer", "page": 6 } ],
  "compare": [
    { "doc": "rulebook", "page": 27, "says": { "cs": "Schopnosti typu „akce útoku“ se při více útocích vyhodnotí jen při prvním.", "en": "Attack Action abilities resolve only on the first attack when a unit attacks more than once." } },
    { "doc": "intro-scenario", "page": 25, "says": { "cs": "Totéž co pravidla.", "en": "Same as the Rulebook." } }
  ],
  "findings": ["R-02"],
  "tags": ["combat", "retaliation", "special-ability"],
  "provenance": { "facts": "extracted", "text": "summarised", "read_from": "text layer", "checked_on": "2026-12-30", "uncertain_fields": [] }
}
```

**Open ruling** (`rulings.json`) - options the table can choose from:

```json
{
  "id": "ruling/R-03",
  "title": { "cs": "Ztráta všech jednotek proti neutrálním jednotkám", "en": "All units lost against Neutral Units" },
  "status": "official-conflict",
  "options": [
    { "id": "combined", "text": { "cs": "Zbývají-li hráči jiné jednotky, hrdina ustoupí na políčko, odkud přišel. Nezbývá-li žádná, přesune se do vlastního města nebo osady a hráč si vezme startovní jednotky.", "en": "If the player still owns other units, the Hero retreats to the field it came from. If none is left, the Hero goes to an own Town or Settlement and the player takes the starting units." },
      "citations": [ { "doc": "intro-scenario", "page": 24 }, { "doc": "astrologers-answer", "page": 6 } ] },
    { "id": "faq-literal", "text": { "cs": "Hrdina se přesune do vlastního města nebo osady; hráč si vezme startovní jednotky.", "en": "Hero goes to an own Town or Settlement; take the starting units." },
      "citations": [ { "doc": "astrologers-answer", "page": 6 } ] },
    { "id": "tutorial-literal", "text": { "cs": "Hrdina ustoupí na políčko, odkud přišel.", "en": "The Hero retreats to the field it came from." },
      "citations": [ { "doc": "intro-scenario", "page": 24 } ] }
  ],
  "default_option": "combined",
  "default_is": "our-recommendation",
  "findings": ["R-03"]
}
```

**Unit** (`units.json`) - facts from the card picture, ability in our words:

```json
{
  "id": "core/castle/griffins",
  "name": "Griffins",
  "name_cs": null,
  "kind": "faction_unit",
  "faction": "Castle",
  "product": "core",
  "tier": "bronze",
  "unit_type": "flying",
  "side_shown": "few",
  "attack": 2, "defense": 0, "hp": 4, "initiative": 6,
  "recruit_cost": { "gold": 4, "valuables": 0 },
  "reinforce_cost": { "gold": 6, "valuables": 0 },
  "ability": {
    "symbol": null,
    "summary": { "cs": null, "en": "May perform an unlimited number of Retaliation Attacks." }
  },
  "pack_side": null,
  "copies": 1,
  "citations": [ { "doc": "cg-core", "page": 14 } ],
  "provenance": { "facts": "extracted", "text": "summarised", "read_from": "page picture", "checked_on": "2026-12-30", "uncertain_fields": [] }
}
```

`name_cs`, `ability.symbol` and `pack_side` are `null` today: the Czech card names, the ability symbols and the Pack sides were not available in the sources (REVIEW.md section 7).

**Scenario** (`scenarios/mb-core.json`, abridged) - facts + our wording of the special rules:

```json
{
  "id": "mb-core/monks-retreat",
  "title": "Monk's Retreat",
  "book": "mb-core",
  "pages": [5, 6],
  "mode": "clash",
  "players": { "min": 2, "max": 2 },
  "length_rounds": 7,
  "map": {
    "tiles": [
      { "type": "starting", "back": "I", "count": 2, "ids": [] },
      { "type": "far", "back": "II-III", "count": 2, "ids": [] },
      { "type": "near", "back": "IV-V", "count": 2, "ids": [] }
    ],
    "layout_page": 6
  },
  "starting_resources": { "gold": 15, "building_materials": 4, "valuables": 2 },
  "starting_income": { "gold": 15, "building_materials": 2, "valuables": 1 },
  "starting_buildings": ["Bronze Dwelling", "Citadel", "Mage Guild"],
  "additional_rules": [
    { "text": { "cs": null, "en": "Players may not recruit a Secondary Hero." }, "timing": "during", "spoiler": false, "overrides_core": true }
  ],
  "victory": [ { "cs": null, "en": "Defeat the enemy Hero in Combat." } ],
  "products": { "stated": [], "derived": ["core"], "pools": [] },
  "known_slips": [],
  "gaps": [ "How the starting player is chosen is not stated." ],
  "provenance": { "facts": "extracted", "text": "summarised", "read_from": "text layer + page picture", "checked_on": "2026-12-30", "uncertain_fields": [] }
}
```

**Setup step with location** (generated at run time from `setup/core-steps.json` + scenario + storage profile):

```json
{
  "step": 21,
  "title": { "cs": "Figurka hrdiny na políčko města", "en": "Hero model on the Town field" },
  "take": [ { "component": "hero-model", "faction": "Necropolis", "count": 1 } ],
  "locations": [ { "box": "B1", "unit": "B1/TM1", "cavity": "N8", "confidence": "photo" } ],
  "citations": [ { "doc": "rulebook", "page": 9 }, { "doc": "trays-b1", "page": 1 } ],
  "warnings": []
}
```

**Storage location** (`storage/<profile>.json`) - owner records, not official data:

```json
{
  "family": "Fortification cards: 3 Walls, 1 Gate, 1 Arrow Tower",
  "products": ["core"],
  "box": "B1",
  "storage_unit": "B1/CT",
  "compartment": null,
  "confidence": "photo",
  "how_to_recognise": { "cs": null, "en": "green fortification art; the Arrow Tower card shows a tower" },
  "note": { "cs": null, "en": "Compartment not recorded." },
  "provenance": { "facts": "extracted", "text": "summarised", "read_from": "owner record", "checked_on": "2026-12-30", "uncertain_fields": ["compartment"] }
}
```

### 14.4 Field groups: extracted or rewritten

| Content | Field group | Status | Remark |
|---|---|---|---|
| Sources | urls, page counts, versions, hashes | extracted | URLs from the skill's registry, re-checked 2026-12-30 |
| Glossary | Czech and English terms | extracted (official terms as printed) | pairing of the two terms is ours |
| Rules articles | titles, summaries, bodies | **rewritten by us** (CZ and EN) | never the rulebook's sentences |
| Rules articles | numbers, table cells, limits (`facts`) | extracted | for example the Field Difficulty table, level table, Trade Table |
| Rules articles | `status`, `findings`, defaults | inferred by us | from REVIEW.md |
| FAQ | question and answer texts | **rewritten by us** | the booklet's wording is not reproduced |
| FAQ | relation to the Rulebook, comparison notes | inferred by us | |
| Rulings | options | rewritten by us from the cited texts | default = our recommendation, labelled |
| Units | name, tier, type, Attack, Defense, HP, Initiative, costs, copies | extracted from card pictures | 15 uncertain values flagged |
| Units | ability summary | **rewritten by us** | a reading aid until checked on the physical card |
| Heroes | name, class, statistics, starting Ability, Specialty name | extracted from card pictures | |
| Town buildings | names, costs | extracted from board pictures | effects not available |
| Map tiles | id, product, type, back | extracted (captions and pictures) | caption slips corrected and noted |
| Scenarios | title, mode, players, rounds, pages, tiles, starting values, AI setup numbers | extracted | "not printed" kept as null |
| Scenarios | special rules, goals, events | **rewritten by us** | story text not reproduced; spoilers flagged |
| Scenarios | required products (derived), known slips | inferred by us | labelled |
| Components | names, counts, sizes, pages | extracted (captions) | corrections recorded |
| Trays | cavity codes and names | extracted | product assignment is ours |
| Storage profile | locations, sequence, confidence | summarised from the owner's records | not official; private unless Pavel publishes it |
| Icons and diagrams | all | **drawn by us** | COMPONENTS.md section 9 |

### 14.5 Localisation

* **UI strings**: Android string resources, `values/` (English, default) and `values-cs/`. Plurals with Android plural rules (Czech needs the one / few / other forms).
* **Content**: `LocalizedText` objects in JSON, both languages in the same record so that they cannot drift apart unnoticed. A content check lists every record with a missing language.
* **Official terms** are not translated freely. The Czech form comes from the official Czech companion PDFs through `glossary.json`; a term without a verified Czech form stays English and is marked (section 7.4).
* **Names** of units, Heroes, cards, locations and scenarios are shown in the language of the user's physical game where known; today only English names are in the data. Czech names would have to be extracted from the Czech companions (future work, R-40).
* Language can be switched at any time without restarting the session.

### 14.6 User data (not part of `content/`)

| Data | Storage | Notes |
|---|---|---|
| Settings (languages, owned products, theme) | DataStore | small key-value data |
| Session (scenario, players, round, trackers, wizard progress, combat state) | Room database | one current session + history |
| Table rulings | Room | per ruling id |
| Storage profile edits, recorded locations | Room | exportable as JSON |
| Campaign progress, notes | Room | |

User data never leaves the device unless the user exports a file. Android's automatic device backup may be left on (it is the user's own backup) or switched off [open].

## 15. Technology proposal

### 15.1 Stack

[design]

| Area | Choice | Why |
|---|---|---|
| Language | Kotlin | standard for Android; requested |
| UI | Jetpack Compose with Material 3 | requested; one code path for phones of all sizes; good text scaling |
| Architecture | single activity; Navigation for Compose; ViewModel + immutable UI state (StateFlow); unidirectional data flow | simple, testable |
| Content loading | bundled JSON in app assets, parsed with kotlinx.serialization into immutable models | offline; content is diffable text in the repository |
| Search | Room FTS4 table (unicode61 tokenizer, diacritics removed) filled once per content version; prefix queries | reliable on all Android versions; fallback: a small in-memory index, the corpus is only a few megabytes |
| User data | Room (sessions, trackers, rulings, storage edits), DataStore (settings) | section 14.6 |
| Dependency injection | constructor injection with one small app container (no framework) | few moving parts for a one-person project; can be replaced later |
| Icons and diagrams | own vector drawables and Compose Canvas drawings | [decision PD-5] |
| Links | `ACTION_VIEW` intents to the browser or PDF viewer | the app needs **no INTERNET permission** |

Library versions are not fixed here; use the current stable releases when implementation starts.

### 15.2 Modules

| Module | Content | Android-free? |
|---|---|---|
| `content-model` | data classes, JSON schemas, loaders, validators, id resolver | yes (plain Kotlin, JVM tests) |
| `rules-engine` | pure functions: round type, level table, Experience steps, neutral draw table, trade conversions, setup-step generator, requirement filter | yes |
| `app` | Compose UI, navigation, Room, DataStore, search index | no |
| `tools` | content pipeline scripts (section 16) | Python or Kotlin scripts, run locally |

Keeping the model and the engine free of Android makes nine tenths of the logic testable with fast local JVM tests.

### 15.3 Offline and start-up

* Everything is in the APK: content JSON, icons, strings. First start builds the search index (once per content version) and shows a progress line.
* No network calls. Opening an official PDF is the only action that needs a connection, and it happens in the browser.
* Content version and app version are separate numbers; both are shown on the About screen.

### 15.4 Devices

* Phones, portrait first; layouts adapt to width (small phones to large ones such as the Pixel 10 Pro) and do not break in landscape or on tablets.
* Minimum Android version: one that still covers practically all phones in use when implementation starts (proposal: Android 8.0, API 26) [open]. Target: the current API level.
* Per-app language through Android's app-language setting, with the in-app switch for older versions.
* Edge-to-edge, dark theme, dynamic text size up to 200 %, TalkBack labels on every icon; colour is never the only carrier of meaning (tiers are also named in text).
* "Keep screen on" in the Play tab; large touch targets; one-hand reach for the Next button.

### 15.5 Privacy and security

No accounts, no analytics, no ads, no network permission, no third-party SDK that phones home. Export and import go through the system file picker. Photos a user attaches to storage locations stay in app-private storage.

### 15.6 Build and release

[decision PD-9] Builds are local: Gradle wrapper, `./gradlew assembleRelease` on the developer's machine, signing key kept outside the repository. No paid CI and no hosted build service is needed; the checks of sections 16 and 17 are Gradle tasks and local scripts, also usable as a pre-commit hook. Release channel (APK on the project's release page, an open-source app catalogue, or Google Play) is Pavel's choice [open]; each channel's own content rules have to be read before publishing, because the app shows a third party's game names.

## 16. Content pipeline

[decision PD-4] The pipeline is built around one rule: **original wording in, citation attached, copied text out.**

### 16.1 Stages

| # | Stage | Input | Output | Who / how |
|---:|---|---|---|---|
| 1 | **Source registry** | publisher's download page | `sources.json`: URL, pages, version, hash per document, Czech companion URL | script + manual check of the downloads page |
| 2 | **Extraction** (this phase) | official PDFs, read locally | `analysis/data/*.json`: facts, page references, paraphrased notes, issue logs | done for all 29 English documents; see `data/README.md` |
| 3 | **Authoring** | extraction data + the cited page open next to the editor | `content/` records with Czech and English texts | a person writes each text in their own words, in both languages, from the facts - not by editing the publisher's sentence |
| 4 | **Automatic checks** | `content/` | pass / fail report | local scripts, section 16.2 |
| 5 | **Review** | each record + its cited page | `provenance.checked_on` set | second reading against the page; for Czech: terminology against the Czech companion |
| 6 | **Packaging** | `content/` | assets in the APK + content version | Gradle task |
| 7 | **Update watch** | publisher's files | list of changed documents | before each release: compare the registry hashes with the published files; a changed file re-opens the records that cite it |

The official PDFs, their extracted text and any page images are **never committed** to the public repository. A developer who runs the checks downloads the PDFs to a local, git-ignored folder; the repository contains URLs and hashes only.

### 16.2 Automatic checks (all local)

| Check | Rule | Fails when |
|---|---|---|
| Schema | every file validates against its JSON schema | a field is missing or mistyped |
| Citations | every rules, FAQ, ruling, scenario and unit record has at least one citation; `doc` exists in `sources.json`; `page` is within the document's page count | a text has no source |
| Ids and links | every `[[id]]`, `related`, `findings`, product id and tile id resolves | a dangling link |
| Both languages | `cs` and `en` present for every text; missing ones are listed, and a release fails above an agreed number | untranslated content ships unnoticed |
| **No copied text** | each English text is compared with the locally extracted official text of the cited document: no shared run of words longer than a set limit (proposal: 8 consecutive words, game terms excluded) outside a `Quote` | a sentence was pasted |
| Quotes | a `Quote` has source and reason, stays under a length limit (proposal: 25 words) and the total per document stays small | quoting replaces summarising |
| Czech terms | official Czech terms from `glossary.json` are used where a term exists; known wrong variants are flagged | terminology drifts |
| Facts | numbers in texts match the `facts` fields and the data tables (for example unit statistics, table cells) | text and data disagree |
| Assets | no image file in the repository other than own vector icons and diagrams; no PDF | official material slipped in |
| Links | HEAD request to every URL in `sources.json` (run by hand before a release; sends no personal data) | a document moved |

The same checks run on the Czech texts against locally extracted Czech companions once those have been read (R-40).

### 16.3 Authoring rules for writers

1. Read the cited page, close it, write the entry from the facts. Then compare.
2. One idea per entry; short sentences; the official term for every game concept (from the glossary), everything else in plain words.
3. Numbers, names and ids exactly as printed. Never round, never "fix" a number - a suspected misprint goes into `known_slips` with the page.
4. If two official texts disagree, describe both neutrally and set `status`; do not pick silently.
5. Never write a rule that has no source. "Not defined by the publisher" is a valid entry.
6. Story text of scenarios is not retold; only instructions are summarised, and spoilers are flagged.
7. Czech and English are written as two texts with the same content, not as a word-for-word translation.

### 16.4 What Phase 1 already delivers to the pipeline

`sources.json` (stage 1) and the extraction files (stage 2) for every official English document; the glossary; the review with its 79 findings; the component and storage data. Missing for stage 3: Czech texts everywhere, card effects, unit ability symbols, building effects, Czech names (REVIEW.md section 7).

## 17. Testing

All tests run locally (`./gradlew test`, `./gradlew connectedAndroidTest`, and the content scripts). No hosted service is required.

| Level | What is tested | Examples |
|---|---|---|
| Content tests | section 16.2 on every change of `content/` | schema, citations, links, both languages, no copied text |
| Unit tests - rules engine (JVM) | pure functions against the extracted tables | round 1 = no income, round 2 = Astrologers', round 3 = Resource with income; hand limit and Expert uses for levels 1-7; Experience steps for lower / equal / higher difficulty; all 28 cells of the Field Difficulty table; the six Trade Table conversions; Quick Combat check; Tournament score rows |
| Unit tests - generators (JVM) | setup-step generator and requirement filter | Introduction Scenario yields the steps of section 4.3; a scenario naming F16-F18 warns about the caption slip; Naval Battles scenarios are flagged for a profile without the product; an unknown location yields "not recorded", never an empty line |
| Unit tests - search | index and query | "utok" finds "útok"; "odvet" finds Retaliation in both languages; "F16" jumps to the tile; alias "SG2" finds the Additional Content Mission Book |
| UI tests (Compose) | main flows on an emulator and on the Pixel | wizard from scenario to last step with state restored after the app is killed; language switch in the middle of a session; combat round with retaliation marks; settings change the visible scenarios |
| Offline test | airplane mode from installation on | everything works except "Open official PDF", which shows a clear message |
| Accessibility pass | TalkBack, 200 % text, dark theme, small screen | no clipped text, every icon labelled |
| Upgrade test | new content version over an old session | user data kept; rulings and storage edits survive |
| Table tests (manual, with the real game) | the app against a real session | 1. Introduction Scenario from box to last round; 2. a Clash scenario with an expansion faction; 3. a campaign scenario with an AI Hero; 4. a siege; 5. put-away with the checklist. Each run produces a list of wrong, missing or slow steps |

Content correctness is the main risk of this app, not code. The table tests and the review stage of the pipeline are therefore release criteria, not optional extras.

## 18. Phased implementation plan

No dates: the phases are ordered by dependency and each ends with something usable. Sizes are relative (S / M / L).

| Phase | Goal | Work | Size | Done when |
|---|---|---|---|---|
| 1 | Analysis (this phase) | review, component catalogue, box mapping, data extraction, this specification | - | delivered |
| 2 | **Decisions and checks** | Pavel answers the open decisions of section 20 and the physical checks of REVIEW.md section 8 (dice colours, tile IDs, Gold deck, Hero cards, Naval Battles, Player's Aid photo) | S | answers recorded; data files updated |
| 3 | **Content foundation** | repository layout with `LICENSE` and `NOTICE`; JSON schemas; check scripts; convert `analysis/data` into `content/`; own icon set v1; write groups A-D of the reference in CZ and EN | L | checks pass; first 40-50 articles reviewed |
| 4 | **Reference app (v0.1)** | app skeleton, navigation, settings (languages, products), Sources and About screens, reference browser, glossary, search, FAQ list | M | a rules question can be answered offline in CZ and EN with a page citation |
| 5 | **Scenarios and setup (v0.2)** | scenario browser and pages for the Core book and the Introduction Scenario; setup wizard; storage helper with the example profile; put-away checklist | L | table test 1 passes |
| 6 | **Round, turn and trackers (v0.3)** | round and turn guide, trackers T-1 to T-9 and T-11 to T-13, session save and restore | M | a full Clash game can be run with the app |
| 7 | **Combat (v0.4)** | combat guide for the standard board, unit browser, table rulings, combat reference; remaining reference groups E-L | L | table tests 2 and 4 pass |
| 8 | **Expansions (v0.5 - v0.8)** | per product: module rules (group M), scenarios, campaign progress; then Battlefield and Tournament | L | every owned Mission Book is browsable and settable up; table test 3 passes |
| 9 | **Public release (v1.0)** | Czech proofreading by a second reader; accessibility pass; link check; legal check of names, notices and store texts; release build and release notes | M | all checks green; notices in place; Pavel signs off |
| later | Card effects, Pack sides, building effects, Czech names, layout diagrams per scenario, Naval Battles in full | depends on reading the physical components | - | - |

Order of content work inside the phases follows what Pavel will play first: tutorial, Core, then Box 1 expansions, then Box 2.

## 19. Copyright and attribution

This section states how the project treats other people's rights. It is a working policy, not legal advice; before the public release it should be read by someone qualified, and telling Archon Studio about the project is recommended [open].

### 19.1 Who owns what

| Material | Owner | How the app uses it |
|---|---|---|
| The board game: rules texts, scenario texts, artwork, graphic design, card and component design | Archon Studio and its licensors. The books print "© 2022 Archon" / "© 2024 Archon" and a Ubisoft trademark notice (`rulebook` p38; `intro-scenario` p31) | not copied; described in our own words; linked |
| The names Heroes of Might and Magic, Might & Magic and related marks | Ubisoft (the books state that the marks are used by Archon under licence) | used only to say what the guide is about; no logo; attribution on the About screen and in `NOTICE` |
| App source code | Pavel Rypien | MIT (`LICENSE`) |
| Our summaries, translations, icons, diagrams | written and drawn for this project | shipped with the app; see 19.4 |
| Pavel's storage records | Pavel | private unless he publishes them as an example profile |

### 19.2 Rules the project follows

1. **No official artwork or scans** - no card images, no component photos, no PDF pages, no logos, no screenshots of the PDFs, not even as thumbnails. Icons and diagrams are our own simple drawings (COMPONENTS.md section 9 lists all 19 visuals and how each is drawn).
2. **No verbatim rules text.** Summaries in our own words in both languages; the pipeline blocks copied sentences (section 16.2). Short marked quotes only where the exact words are the point.
3. **Facts as data.** Unit statistics, costs, counts, ids and page numbers are stored as structured data [decision PD-6].
4. **Cite and link.** Every entry names its official source and page and can open the publisher's own PDF on the publisher's site. Nothing official is redistributed.
5. **No story text.** Campaign narrative is not retold.
6. **Clear status.** "Unofficial fan-made guide" appears on the About screen, in the README, in the store text and on the first-run screen. The app name and icon must not look like an official product: no official logo, no cover art, no title lettering imitation [open: name].
7. **No money.** No ads, no purchases, no donations inside the app [proposal; Pavel's call].
8. **Responsive to the rights holders.** The `NOTICE` invites them to ask for changes or removal; such a request is acted on promptly.
9. **Unofficial sources stay out.** Community texts are not copied either; their own licences would apply.

### 19.3 Attribution texts

* About screen: the sentence of PD-3, verbatim (section 13.1).
* `NOTICE`: section 13.3.
* Each citation chip names the official document; the Sources screen lists all documents with "published by Archon Studio" and the URL.
* Store listing and README: the same sentence, the licence split, and "You need the board game to use this guide."

### 19.4 Still to settle

* **Licence of our own texts and icons.** Pavel's decision covers the code (MIT) and states that the game content belongs to Archon Studio. It does not say under what terms other people may reuse the summaries and icons we create. Options: (a) say nothing beyond the `NOTICE` (all rights in our texts reserved by default, game content Archon's); (b) offer our own texts and icons under a Creative Commons licence "as far as they are ours". We recommend (a) until Archon's position is known [open].
* **Archon's view.** No fan-content policy of Archon Studio was among the sources we read; whether one exists should be checked on their site before release, and the project should be announced to them [open].
* **Store rules.** If the app goes to a store, that store's rules on third-party brands apply in addition.

## 20. Open decisions for Pavel

| # | Decision | Options / our recommendation |
|---:|---|---|
| 1 | App name and icon | a descriptive name that says "unofficial guide" and does not start with the game's title; own icon |
| 2 | Release channel | APK on the project page first; stores later after reading their brand rules |
| 3 | Is Pavel's storage profile public? | recommend: ship the publisher layer for everyone, keep the personal profile as an importable file; publish it as an "example" only if Pavel wants |
| 4 | Year in the MIT copyright line; plain MIT file or MIT plus scope paragraph | recommend the scope paragraph (section 13.2) |
| 5 | Licence of our own texts and icons | recommend: no extra licence for now (section 19.4) |
| 6 | Contact with Archon Studio before release | recommended |
| 7 | Naval Battles: owned or not | decides three scenarios and one rules group |
| 8 | Defaults for the open rulings (R-03, R-18, R-19, R-24, R-34, R-36) | proposals are in each finding; Pavel's table may prefer others |
| 9 | Physical checks (REVIEW.md section 8) | eleven questions; most need one look into the box |
| 10 | Minimum Android version | proposal: Android 8.0 (API 26) |
| 11 | Device backup of user data | on (default Android behaviour) or off |
| 12 | Where mistakes are reported | the repository's issue page once it exists |
| 13 | Community links in the app | recommend: a short, clearly separated "unofficial" list or none |
| 14 | Which language is authored first | recommend Czech and English together per entry, Czech terms from the official Czech PDFs |

## Appendix A - Scenario list

Generated from `data/scenario-index.json`. "Rounds" as printed (ranges and per-difficulty values where the book gives them). "Needs (derived)" is our inference: Core + the book's own product + the products of tile IDs named in the setup + products the text requires; it is a lower bound (section 9.2). "Pools / optional" lists products that only widen a random tile pool or are named as optional. "Logged points" = entries in the scenario's issue list; "R-38" marks a scenario with a known slip in its own text.

### Core Mission Book (`mb-core`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Monk's Retreat | clash | 2 | 7 | p5-6 | `core` | - | - | 3 |
| 2 | Brave New World | clash | 2-3 | 8-9 | p7-8 | `core` | - | - | 1 |
| 3 | All for One | clash | 3 | 11 | p9-10 | `core` | - | - | 4 |
| 4 | Gelea's Champions | cooperative | 2-3 | 11 | p12-14 | `core` | - | - | 2 + R-38 |
| 5 | Unholy Quest | cooperative | 2-3 | easy 8 / normal 10 / hard 12 / impossible 14 | p15-17 | `core` | - | - | 3 + R-38 |
| 6 | Homecoming | campaign (Castle 1/3) | 1 | 8 | p20-23 | `core` | - | - | 8 + R-38 |
| 7 | Guardian Angels | campaign (Castle 2/3) | 1 | 10 | p24-26 | `core` | - | - | 3 |
| 8 | Steadwick's Liberation | campaign (Castle 3/3) | 1 | 13 | p27-30 | `core` | - | - | 5 |

### Stretch Goals Mission Book (`mb-sg`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Savaging the Scavengers | campaign (Dungeon 1/3) | 1 | 11 | p4-7 | `core`, `tower-sg` | - | - | 8 |
| 2 | Blood of the Dragon Father | campaign (Dungeon 2/3) | 1 | 11 | p8-11 | `core`, `tower-sg` | - | - | 6 |
| 3 | Blood Thirsty | campaign (Dungeon 3/3) | 1 | 10 | p12-15 | `core`, `tower-sg` | - | - | 6 + R-38 |
| 4 | Target | campaign (Necropolis 1/3) | 1 | 8 | p16-19 | `core`, `tower-sg` | - | - | 6 |
| 5 | Master | campaign (Necropolis 2/3) | 1 | 10 | p20-23 | `core`, `tower-sg` | - | - | 6 + R-38 |
| 6 | Duke Alarice | campaign (Necropolis 3/3) | 1 | 11 | p24-27 | `core`, `tower-sg` | - | - | 6 + R-38 |
| 7 | Crystal Dragons | campaign (Tower 1/4) | 1 | 9 | p28-29 | `core`, `tower-sg` | - | - | 3 |
| 8 | Rust Dragons | campaign (Tower 2/4) | 1 | 11 | p30-32 | `core`, `fortress`, `tower-sg` | - | fortress required (p30) | 6 + R-38 |
| 9 | Faerie Dragons | campaign (Tower 3/4) | 1 | 13 | p33-37 | `core`, `rampart`, `tower-sg` | - | rampart required (p33) | 7 + R-38 |
| 10 | Azure Dragons | campaign (Tower 4/4) | 1 | 11 | p38-40 | `core`, `tower-sg` | - | - | 3 |

### Rampart Mission Book (`mb-rampart`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | The Challenge | alliance | 4 | 11-14 | p5-6 | `core`, `rampart` | - | - | 6 |
| 2 | Dwarven Gold | clash | 2-3 | 10 | p7-9 | `core`, `rampart` | - | - | 5 |
| 3 | Search for a Killer | campaign (Rampart 1/3) | 1 | 11 | p10-14 | `core`, `rampart` | - | - | 13 |
| 4 | Final Peace | campaign (Rampart 2/3) | 1 | 13 | p15-18 | `core`, `rampart` | - | - | 9 + R-38 |
| 5 | Agents of Vengeance | campaign (Rampart 3/3) | 1 | 12 | p19-24 | `core`, `rampart` | - | - | 12 |

### Fortress Mission Book (`mb-fortress`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Arrogance | alliance | 4 | 12 | p6-7 | `core`, `fortress` | - | - | 6 + R-38 |
| 2 | Search for the Grail | clash | 2-3 | 10-13 | p8-9 | `core`, `fortress` | - | - | 5 + R-38 |
| 3 | Farming Towns | campaign (Fortress 1/3) | 1 | 13 | p10-15 | `core`, `fortress` | - | - | 10 |
| 4 | March of the Undead | campaign (Fortress 2/3) | 1 | 12 | p16-20 | `core`, `fortress` | - | - | 8 + R-38 |
| 5 | Burning of Tatalia | campaign (Fortress 3/3) | 1 | 14 | p21-25 | `core`, `fortress` | - | - | 12 + R-38 |

### Inferno Mission Book (`mb-inferno`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Tale of Two Lands | alliance | 4 | 11-13 | p6-7 | `core`, `inferno` | - | - | 4 |
| 2 | Manifest Destiny | clash | 3 | 12-14 | p8-9 | `core`, `inferno` | - | - | 4 |
| 3 | Carpe Diem | clash | 2 | 14 | p10-11 | `core`, `inferno` | - | - | 4 |

### Stronghold Mission Book (`mb-stronghold`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | War of the Mighty | alliance | 4 | 13 | p7-8 | `core`, `stronghold` | - | - | 4 |
| 2 | Dungeon Keeper | clash | 2 | 12 | p9-10 | `core`, `stronghold` | - | - | 3 |
| 3 | Dwarven Tunnels | cooperative | 2-3 | normal 10 / hard 11 / impossible 12 | p12-13 | `core`, `stronghold` | - | - | 4 + R-38 |
| 4 | Harvest | campaign (Stronghold 1/3) | 1 | 10 | p17-21 | `core`, `stronghold` | - | - | 3 |
| 5 | Gathering the Legion | campaign (Stronghold 2/3) | 1 | 10 | p22-26 | `core`, `stronghold` | optional: `fortress`, `rampart` | fortress optional (p23); rampart optional (p23) | 5 + R-38 |
| 6 | Secrets Revealed | campaign (Stronghold 3/3) | 1 | 13 | p27-31 | `core`, `stronghold` | - | - | 6 |

### Conflux Mission Book (`mb-conflux`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | One Bad Day | alliance | 4 | 16 | p8-9 | `conflux`, `core` | - | - | 3 |
| 2 | Deluge | clash | 3 | 10 | p10-11 | `conflux`, `core` | - | - | 4 |
| 3 | Too Many Monsters | cooperative | 2-3 | easy 11 / normal 12 / hard 14 / impossible 16 | p13-15 | `conflux`, `core` | - | - | 7 + R-38 |
| 4 | Troubled Walking on Clouds | campaign (Conflux 1/4) | 1 | 13 | p19-25 | `conflux`, `core` | pools: `fortress`, `rampart`, `tower-sg` | - | 7 + R-38 |
| 5 | Dancing in Water and Fire | campaign (Conflux 2/4) | 1 | 16 | p26-31 | `conflux`, `core` | - | - | 3 |
| 6 | Hard Place | campaign (Conflux 3/4) | 1 | 10 | p32-37 | `conflux`, `core` | - | - | 6 |
| 7 | Master of the Elements | campaign (Conflux 4/4) | 1 | 14 | p38-43 | `conflux`, `core` | pools: `fortress`, `rampart`, `tower-sg`; optional: `tower-sg` | tower-sg optional (p42) | 3 + R-38 |

### Cove Mission Book (`mb-cove`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Strait of Storms | alliance | 4 | 14 | p7-8 | `core`, `cove` | - | - | 5 |
| 2 | With Sword and Fire | clash | 2 | 11 | p9-10 | `core`, `cove` | - | - | 3 |
| 3 | Blazing Archipelago | clash | 3 | 13 | p11-12 | `core`, `cove` | - | - | 7 |
| 4 | Evenmorn | campaign (Cove 1/3) | 1 | 13 | p16-22 | `core`, `cove` | - | - | 5 |
| 5 | In Search of the Horn | campaign (Cove 2/3) | 1 | 13 | p23-29 | `core`, `cove` | - | - | 6 |
| 6 | Treachery | campaign (Cove 3/3) | 1 | 12 | p30-34 | `core`, `cove` | - | - | 7 |

### Additional Content Mission Book (SG2) (`mb-sg2`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Ascension | clash | 4 | 10 | p11-12 | `core`, `sg-regular` | - | - | 4 |
| 2 | Emerald Isles | clash | 4 | 16 | p13-14 | `core`, `sg-regular` | - | - | 3 |
| 3 | Realm of Chaos | clash | 2-4 | 14 | p15-17 | `core`, `sg-regular` | - | - | 4 |
| 4 | Loss of Innocence | clash | 3 | 11 | p18-19 | `core`, `sg-regular` | - | - | 3 + R-38 |
| 5 | Crimson and Clover | clash | 2-4 | 14 | p20-21 | `core`, `sg-regular` | - | - | 4 + R-38 |
| 6 | A Devilish Plan | campaign (Inferno 1/3) | 1 | 12 | p25-30 | `core`, `inferno`, `rampart`, `sg-regular` | - | inferno required (p25); rampart required (p25) | 3 |
| 7 | Strike the Iron While It’s Cold | campaign (Inferno 2/3) | 1 | 13 | p31-35 | `core`, `inferno`, `rampart`, `sg-regular` | - | inferno required (p31); rampart required (p31) | 7 + R-38 |
| 8 | Keepers of Sorrows | campaign (Inferno 3/3) | 1 | 13 | p36-42 | `conflux`, `core`, `inferno`, `sg-regular` | - | conflux required (p36); inferno required (p36) | 7 + R-38 |

### Naval Battles Mission Book (`mb-naval`)

| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |
|---:|---|---|---|---|---|---|---|---|---:|
| 1 | Barbarian Breakout | cooperative | 2-4 | 11 | p11-13 | `core`, `naval-battles` | optional: `stronghold` | stronghold optional (p11) | 4 |
| 2 | Gorlam's Tentacle Swampland | clash | 2 | 14 | p14-15 | `core`, `naval-battles` | - | - | 4 |
| 3 | Island of Fire | solo | 1 | 16 | p16-21 | `core`, `naval-battles` | - | - | 6 + R-38 |

### Other entries of the scenario browser

| Entry | Kind | Players | Length | Source | Needs | REVIEW |
|---|---|---|---|---|---|---|
| Introduction Scenario | tutorial | 2 | no last round printed; the deciding Combat is forced at the end of round 8 at the latest (p20) | `intro-scenario` p3-30 | `core` | - |
| Last Chance | tournament-scenario | 2 | 8 rounds | `tournament-book` p5 | `core` | R-36, R-37 |
| The Great Race | tournament-scenario | 2 | 11 rounds | `tournament-book` p6 | `core` | R-36, R-37 |
| Unexpected Inheritance | tournament-scenario | 2 | 14 rounds | `tournament-book` p7-8 | `core` | R-36, R-37 |
| Adventure Mode - Small | battlefield-mode | 2 | The Adventure ends with the 9th round (rounds 1-8 with an Adventure card draw, round 9 without a draw), then one Battlefield Combat. | `battlefield-rulebook` p6 | `battlefield`, `core` | R-34, R-35 |
| Adventure Mode - Medium | battlefield-mode | 2 | The Adventure ends with the 13th round (rounds 1-12 with an Adventure card draw, round 13 without a draw), then one Battlefield Combat. | `battlefield-rulebook` p6 | `battlefield`, `core` | R-34, R-35 |
| Adventure Mode - Large | battlefield-mode | 2 | The Adventure ends with the 16th round (rounds 1-15 with an Adventure card draw, round 16 without a draw), then one Battlefield Combat. | `battlefield-rulebook` p6 | `battlefield`, `core` | R-34, R-35 |
| Skirmish Mode - LARGE | battlefield-mode | 2 | One Battlefield Combat; no round limit is printed. | `battlefield-rulebook` p10 | `battlefield`, `core` | R-34, R-35 |
| Skirmish Mode - MEDIUM | battlefield-mode | 2 | One Battlefield Combat; no round limit is printed. | `battlefield-rulebook` p10 | `battlefield`, `core` | R-34, R-35 |
| Skirmish Mode - SHORT | battlefield-mode | 2 | One Battlefield Combat; no round limit is printed. | `battlefield-rulebook` p10 | `battlefield`, `core` | R-34, R-35 |
| Battlefield in Regular Games | battlefield-mode | as scenario | Set by the scenario. A fight against Neutral Units on the Battlefield board has no round limit. | `battlefield-rulebook` p11 | `battlefield`, `core` | R-34, R-35 |

## Appendix B - Data files and the features that use them

Details, schemas and completeness per file: `data/README.md`.

| File in `analysis/data/` | Size | Used by | Completeness |
|---|---|---|---|
| `sources.json` | 29 documents, 15 Czech companions | Sources screen, citation chips, deep links | complete for English documents; Czech files not opened |
| `rules-core.json` | 22 setup steps, 26 locations, 14 optional rules, tables | reference groups A-K, wizard backbone, round and turn guide, combat guide, trackers | paraphrased overview of the Rulebook; texts to be re-authored in CZ and EN |
| `rules-intro-scenario.json` | 94 clarifications, 24 setup steps, 33 scripted steps | tutorial, combat reference, FAQ | complete for the booklet |
| `faq-astrologers-answer.json` | 104 entries | FAQ | complete; card-dependent rulings not checked against cards |
| `rules-battlefield.json` | 7 modes, 22 sections, 12 tables | Battlefield pages, combat variant | complete for the rulebook; board size not printed |
| `rules-tournament.json` | 3 scenarios, 11 VP rows | Tournament pages, score tracker | complete |
| `scenarios/*.json` | 10 books, 61 scenarios | scenario browser, wizard values, campaign progress, module rules (group M), locations | complete as text; layouts as descriptions only |
| `scenario-index.json` | 72 entries | browser list and filters | derived; requirements are a lower bound |
| `units.json` | 198 cards | unit browser, combat guide, army tracker | one side per faction unit; no ability symbols; no Czech |
| `heroes.json` | 64 faces on 32 cards | hero browser, wizard | complete as pictured; physical pairing unverified |
| `town-buildings.json` | 10 boards, 70 tiles | towns list, buildings tracker | names and costs; income tracks certain for 3 boards, best reading for 4, unreadable for 3; no building effects |
| `map-tiles.json` | 107 tiles | wizard tile pulls, tile lookup | ids, kinds, products; not the tile contents |
| `components.json` | 12 products, 260 sections | component catalogue, find a component | complete for the 12 content guides |
| `trays.json` | 5 trays, 132 cavities | tray diagrams | complete for both Trays Guides |
| `box-mapping.json` | 20 storage units, 33 families, 16 gaps | storage helper, wizard locations, put-away | owner records; 16 gaps open |
| `glossary.json` | 176 term pairs | glossary, search synonyms, Czech terminology | Rulebook terms only |

## Appendix C - Where each required topic is specified

| Required topic | Section |
|---|---|
| Goals, audience, scope (products), non-goals | 1 |
| Product decisions (public, licences, own wording, no official art, CZ/EN, offline, Android, local builds) | 2, 13, 19 |
| Content structure and navigation (screens) | 3 |
| Step-by-step setup wizard per scenario and expansion, with owned content and box locations | 4; BOX-MAPPING.md sections 6-7 |
| Turn and round flow (guided) | 5 |
| Combat: setup, rounds, resolution; guided flow and reference | 6 |
| Rules reference with full-text search (CZ + EN) and source citations | 7 |
| FAQ and edge cases (edge cases, learned notes, designers' commentary) | 8 |
| Mission and scenario browser (per book: scenarios, players, length, requirements, expansions) | 9; Appendix A |
| Trackers useful at the table - only what the rules support | 10 |
| Box and storage helper, put-away checklist | 11 |
| Settings (language, owned-expansions filter) | 12 |
| About / credits screen and licensing split (LICENSE, NOTICE) | 13 |
| Data model (JSON) with example schemas, localisation, citation fields, extracted vs rewritten | 14 |
| Tech proposal (Kotlin, Jetpack Compose, offline storage) | 15 |
| Content pipeline | 16 |
| Testing | 17 |
| Phased implementation plan | 18 |
| Copyright and attribution | 19 |
| Open decisions | 20 |
| Visuals: own icons and diagrams for board, tiles, cards, combat board, symbols, dice, tracks | COMPONENTS.md section 9 (V1-V19) |
| Official URLs, Czech companions | `data/sources.json`; section 7.5 |
