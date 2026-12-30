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
