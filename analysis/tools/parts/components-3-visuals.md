## 9. Visuals the app needs - and how we draw them ourselves

### 9.1 Ground rules

* **No official artwork.** The app ships no card scans, no photos of components, no pages or crops of the PDFs and no redrawn copies of the game's illustrations. This follows Pavel's product decision and the licensing split in `APP-SPEC.md`.
* **Schematic, not pictorial.** Each visual below explains *structure*: where a number sits, how many spaces a board has, which pile a tile comes from. Plain shapes (hexagons, rectangles, circles), our own line icons and text labels are enough for that.
* **Every diagram links to the original.** A "See the official page" action opens the publisher's PDF at the cited page (`data/sources.json` gives the URL; the deep link is `<url>#page=<n>`). The player can compare our drawing with the real component in their hands.
* **Facts and numbers are data, drawings are ours.** Counts, sizes, IDs, statistics and costs come from the JSON files; the drawing code only lays them out.
* **Colour is used as a label.** Faction colours follow the cube colours named in the guides (Castle blue, Dungeon purple, Necropolis grey, Tower white, Rampart green, Fortress dark green, Inferno red, Stronghold light brown, Conflux pink, Cove azure). Every colour is paired with a text label or a shape so that the app stays usable for colour-blind players and in dark mode.

### 9.2 The visuals, one by one

| # | Visual | What it must explain | Facts we have (source) | How we draw it | Data file | Open points |
|---:|---|---|---|---|---|---|
| V1 | **Table layout at setup** | where the personal area (Town board, Hero card, deck, units) and the shared area (map, decks, Combat board, Round tracker) go | 22 setup steps, Rulebook pp8-9 (with a numbered setup picture) | two labelled zones with rectangles for boards and decks; step numbers light up as the wizard advances | `rules-core.json` -> `setup_steps` | positions in the printed picture are not transcribed; our layout is our own |
| V2 | **Map tile anatomy** | a tile has 7 fields; what an empty field, a location, a blocked field, a border and a difficulty numeral look like | 7 hexagonal fields; Roman numeral I-VII = field difficulty; solid yellow edge = blocked field (Rulebook p18) | a "flower" of 7 hexagons; sample field types drawn as hexagon + icon + label | `rules-core.json` -> `map` | - |
| V3 | **Tile backs** | which pile a tile belongs to | backs I (Starting), II-III (Far), IV-V (Near), VI-VII (Center) (Rulebook p18); separate Sea and Subterranean backs (Cove guide p20; Stronghold guide p21; SG Regular guide pp24-26) | hexagon-flower chip with the numeral range as text; wave and cave line icons for Sea and Subterranean | section 5 of this file; `components.json` | exact wording on Sea / Subterranean backs not transcribed |
| V4 | **Scenario map layout** | which tiles are placed where, face up or face down | each scenario's MAP SETUP list and layout picture (Mission Books) | tile chips on a hex-cluster grid, labelled with tile type or ID; face-down tiles shown as backs | `scenarios/*.json` -> `map` | layout coordinates exist only where the extraction recorded them; several scenarios print no tile IDs (random draw from a pile) |
| V5 | **Tile placement rule** | a newly placed tile must touch the hero's tile and at least two tiles | Rulebook p19 | three hexagon-flowers: allowed and not allowed position | `rules-core.json` -> `map.placement_rule` | - |
| V6 | **Deck card anatomy** | what the parts of an Ability / Statistic, Artifact and Spell card mean | Ability and Statistic: name, Basic effect, Expert effect, faction-specific mark (Rulebook p13); Artifact: name, effect, flavour text; levels Minor / Major / Relic (p14); Spell: name, Magic School symbol, effect, alternative effect (p14) | portrait rectangle with numbered zones and a legend | `rules-core.json` -> `cards` | individual card texts are not transcribed (gap G-4) |
| V7 | **Unit card (Few / Pack)** | where each number is and what differs between the two sides | 11 numbered parts: name, tier, type, Attack, Defense, HP, Initiative, Recruitment cost, Reinforcement cost, Pack symbol, special ability (Rulebook p26) | portrait rectangle: name bar on top, tier star top right, four statistic rows down the left side, cost bar and ability box at the bottom; a Few / Pack switch | `units.json` | Pack-side values are missing for all faction units (gap G-1) |
| V8 | **Hero card** | statistics, starting ability, specialty and the level track | 11 numbered parts (Rulebook p11); level track 1-7; hand limit 4 / 5 / 6 / 7 from levels 1 / 3 / 5 / 7; Expert uses 1 / 2 / 3 from levels 2 / 4 / 6; gold levels 1, 4, 6 give Specialty cards, silver levels a Search (2) of the Ability deck (p12) | landscape rectangle with four statistic boxes and a seven-step track; the tracker screen highlights the current level and its effects | `heroes.json`, `rules-core.json` -> `level_effects` | half-level steps between levels are drawn on the card; we show them as 13 steps (7 levels + 6 half steps) - our reading of the card picture |
| V9 | **Town board** | income track, the three action tokens, building slots and costs | three income tracks: Gold 10-45 in steps of 5, Building Materials 0-14 in steps of 2, Valuables 0-7 (read from the board pictures, second-wave guides p18/p19); spots for Build, Population and Spell Book tokens; 7 building tiles per faction (Rulebook pp8, 17) | landscape rectangle: three horizontal tracks, three token spots, seven tile slots listed with name and cost | `town-buildings.json` | text printed on the boards (building effects) is not legible in the guides (gap G-2) |
| V10 | **Combat board** | rows, sides, where units may be placed | five rows of four spaces: backline, frontline, centre line, frontline, backline (Introduction Scenario pp12-13); units deploy on their own backline and frontline, never on the centre line (p12); Rulebook p29 calls the board "4 x 5" | 4 x 5 grid of card-shaped cells, rows labelled, the two sides tinted | `rules-core.json` -> `combat.board` | - |
| V11 | **Siege layout** | where Walls, Gate and Arrow Tower go | Wall and Gate cards on the four centre-line spaces, the defender chooses the Gate's space (Astrologers Answer p5); Arrow Tower stays off the board (Introduction Scenario p25) | the V10 grid with four fortification cells on the centre line and a tower marker beside the board | `rules-core.json` | - |
| V12 | **Adjacency and movement in combat** | what "adjacent" means; ranged penalties | adjacent = one space away orthogonally, never diagonally (Rulebook p30); movement on the board is orthogonal (Introduction Scenario p13) | small grid with a "+" shaped highlight; second panel for the backline-to-backline ranged penalty (Rulebook p27) | `rules-core.json` -> `combat.terms`, `units.types` | - |
| V13 | **Battlefield board** | hex grid, deployment zones, obstacles | hex board for the Battlefield expansion; 9 rows x 13 hexes and 18-hex deployment zones were *counted on the pictures*, not printed (Battlefield Rulebook) | hex grid with two tinted zones | `rules-battlefield.json` | grid size is a count from a picture - verify on the physical board |
| V14 | **Round tracker** | which round it is and what kind | 16 numbered spaces in two rows, odd rounds in the upper row and even rounds in the lower row (Core guide p26 picture); the tutorial identifies the lower row as Astrologers' rounds and the upper row as Resource rounds (Introduction Scenario p19); no income in round 1 (Astrologers Answer p3) | two rows of eight circles with a marker; row icons for "income" and "astrologers" | `rules-core.json` -> `rounds` | - |
| V15 | **Dice** | what each face means | Resource die: 2 or 4 Building Materials, 1 or 2 Valuables, 3 or 6 Gold (Rulebook p16); Treasure die: Resource die, 2 x Resource die, half Experience level, Artifact (p18); Attack die: -1, 0, +1 (p30). Colours: Attack red, Resource yellow, Treasure grey (Core guide p34) | square die faces with our resource icons and numbers; an optional dice roller is **not** planned for the Attack and Treasure dice because their face distribution is unknown | `rules-core.json` -> `resources` | how many faces show each Treasure and Attack result is not stated anywhere (gap G-5) |
| V16 | **Tokens** | recognise each token and its two sides | resource tokens 1 / 3 / 10 (Gold) and 1 / 3 (Building Materials, Valuables); Damage 1/2 and 3/5; Defense / Paralysis double-sided; Morale positive / negative; Movement; Build, Population, Spell Book (Core guide pp20-26) | circles and squares with our icons; a "flip" interaction shows the other side | `components.json` | - |
| V17 | **Symbol legend** | every symbol used on cards, tiles and in the books | Rulebook p40 (symbol summary) plus the expansion books | table in section 10, with our own icon set | `rules-core.json` -> `symbols_legend`, `glossary.json` | symbols of second-wave cards were not all seen at legible size |
| V18 | **Box and tray maps** | where a component is stored | photographed unpacking order and tray audits (Pavel's records); cavity codes (Trays Guides) | stacked-layer diagram per box; per tray a list grouped by faction with the cavity code as a badge | `box-mapping.json`, `trays.json` | cavity *positions* inside a tray are not transcribed, so a true-to-shape tray drawing needs a manual pass (gap G-7) |
| V19 | **Quick-reference cards** | our own replacement for the printed Player's Aid | the Rulebook's back cover (p40) summarises card actions, unit actions, Morale actions and map symbols | four short reference screens written by us | `rules-core.json` | the body text of the physical Player's Aid sheets is illegible in the guides (gap G-3) |

### 9.3 What the diagrams deliberately leave out

* Illustrations, textures, frames, fonts and the look of the map.
* Card texts. Abilities, spells and artifacts are described in our own words in the reference section, with a citation; a card's exact wording stays on the card.
* True-to-scale drawings. Sizes are given as numbers (section 4) where they help to recognise a component.

## 10. Symbol and icon legend

Official meaning of each symbol, where it is defined, and the neutral icon we would draw instead. Names in angle brackets are the placeholders that the official PDFs use in their text layer for inline icons (useful for the content pipeline).

| Group | Symbol (official meaning) | Defined in | Text-layer placeholder | Our icon |
|---|---|---|---|---|
| Card effect type | **Instant** - resolves immediately | Rulebook pp13, 40 | `<Instant>` | lightning bolt |
| | **Activation** - played during the activation of one of your units | Rulebook pp13, 40 | `<Activation>` | play triangle |
| | **Map** - cannot be used during Combat | Rulebook pp13, 40 | `<Map>` | folded map |
| | **Ongoing** - lasts until used up or until its owner's next turn starts | Rulebook pp13, 40 | `<Ongoing>` | circular arrow |
| | **Permanent** - stays in play (expansions; printed as an infinity sign) | Rampart MB p3; Stretch Goals MB p3; Conflux MB p6; Cove MB p5; Additional Content MB p8 | `<Perm>` | infinity sign |
| Unit ability type | **Activation** - when the unit activates | Rulebook p40 | `<Activation>` | play triangle |
| | **Attack action** - when the unit attacks (first attack only) | Rulebook p40 | `<AAction>` | sword |
| | **Other action** - instead of the regular actions | Rulebook p40 | `<OAction>` | star in a circle |
| | **Passive** - whenever its condition is met | Rulebook p40 | `<Passive>` | eye |
| | **Retaliate** - when the unit performs a Retaliation Attack | Rulebook p40 | `<Retaliate>` | return arrow |
| Unit type | **Ground**, **Flying**, **Ranged** | Rulebook p27 | `<Ground>`, `<Ranged>` | boot, wing, bow |
| Unit tier | **Bronze, Silver, Gold, Azure** star | Rulebook pp9, 28 | `UnitBronze>`, `UnitSilver>`, `UnitGold>`, `UnitAzure>` | star in four fills, with the letter B / S / G / A |
| Unit statistics | **Attack, Defense, HP, Initiative** | Rulebook p26 | - | crossed swords, shield, heart, feather |
| Hero statistics | **Attack, Defense, Power, Knowledge** | Rulebook pp11-12 | - | sword, shield, wand, book |
| Hero level track | **Expert** uses per round (crowns), **hand limit** (cards) | Rulebook p12 | `<Expert>`, `<Limit>` | crown, stacked cards |
| Resources | **Gold, Building Materials, Valuables** | Rulebook pp16, 40 | `Gold>`, `BuildMat>`, `Valuable>` | coin, plank and stone, gem |
| Dice | **Resource die**, **Treasure die**, **Attack die** | Rulebook pp16, 18, 30 | `<ReDie>`, `<TreDie>` | die with a coin, a chest, a sword |
| Map symbols | Roman numeral **I-VII** - field difficulty | Rulebook pp18, 40 | - | numeral in a hexagon |
| | **Experience** - half an Experience level | Rulebook pp18, 40 | `<Exp>` | half-filled star |
| | **Spell** - Search (2) the Spell deck | Rulebook p40 | `<Spell>` | scroll |
| | **Artifact** - Search (2) the Artifact deck | Rulebook pp18, 40 | `<Artifact>` | chalice |
| | **Positive / Negative Morale** | Rulebook pp10, 40 | `<Morale>`, `<NegMorale>` | flag up / flag down |
| | **Movement** - one extra Movement Point | Rulebook p40 | `<Movement>` | horseshoe |
| | **?** - location with a special effect, look it up | Rulebook p40 | - | question mark |
| | **+ resource** - gain it at once; **ongoing + resource** - raise that income (and gain it once on the first flag); **pay + resource** - a cost | Rulebook p40 | `<Pay>` | plus sign, circular arrow, hand with coin |
| | **2 + symbol** - do the action twice | Rulebook p40 | - | "2x" |
| Combat markers | **Damage**, **Defense**, **Paralysis** | Rulebook pp26, 30 | `<Damage>`, `<Shield>`, `<Paral>` | drop, shield, chain |
| Town action tokens | **Build** (hammer), **Population**, **Spell Book** (book) | Rulebook p10; token pictures, Core guide pp20-22 | - | hammer, people, book |
| Faction mark | faction-specific card (for example the Necropolis symbol) | Rulebook p13 | `<Necropolis>` | faction initial in a shield |
| Schools of Magic | **Fire, Water, Air, Earth** | Fortress MB p4; Inferno MB p4; Stretch Goals MB p3; Conflux MB p6; Additional Content MB p8 | - | flame, drop, cloud, mountain |

Notes

* The official icons themselves are artwork and are **not** copied; the right-hand column names simple pictograms we draw ourselves. The legend screen shows our icon, the official name in English and Czech, a one-line explanation in our words and the page reference.
* The Czech names of the core terms are verified in the Czech rulebook (`glossary.json`, 176 pairs). Expansion-only terms (Permanent, Schools of Magic, War Machines ...) have no verified Czech form yet, because only the Czech *rulebook* text was read (gap G-8).

## 11. Gaps

| Id | Gap | Why it is a gap | What would close it |
|---|---|---|---|
| G-1 | **Pack side of faction Unit cards** (statistics, ability, any cost) | Content Guides picture the Few side only; no official PDF shows the Pack side | photograph or type in the 71 Pack sides from Pavel's cards (10 factions x 7, plus the alternative Manticores card of the Stretch Goals box, `cg-sg-regular` p8) |
| G-2 | **Text printed on Town boards** (building effects, some labels and costs printed in the slots) | board pictures are 203 x 145 px (first wave) or 316 x 227 px (second wave) | read the ten boards from the physical components; tile names and costs on the tile backs are already transcribed |
| G-3 | **Player's Aid sheets** (body text of both sides) | the picture in the guides is 145 x 206 px; only headings are readable | read one physical sheet; until then the app's quick reference is written from the Rulebook |
| G-4 | **Card texts** of Ability, Artifact, Spell, Specialty, Statistic, Astrologers Proclaim, Event, War Machine and other deck cards | pictures show the cards, but effect texts are mostly too small to read reliably, and we do not want verbatim card text in the app anyway | a per-card summary written by us from the physical cards (names and counts are already in the catalogue) |
| G-5 | **Face distribution of the Attack die and the Treasure die** | Rulebook lists possible results only (pp18, 30); the Core guide p34 pictures do not show all faces | look at the physical dice |
| G-6 | **Magic School of each Spell card** | printed on the cards, not in captions | read from the cards |
| G-7 | **Positions of cavities inside the trays** | codes and contents are transcribed, coordinates are not | one manual pass over the four Trays Guide pages, or over the trays themselves |
| G-8 | **Czech names of expansion components and terms** | only the Czech rulebook text was read; fifteen Czech companion PDFs exist (`sources.json`) | read the Czech mission books and guides in Phase 2 |
| G-9 | **Unit models of Castle, Dungeon and Necropolis** in a Content Guide | the Core guide (p36) pictures only the six hero models | none needed: the Trays Guide names all 21 models |
| G-10 | **Copies per neutral Unit card in the second wave**, and the split of the 12 Monolith tokens by type | captions give counts per name, but the Conflux Mission Book and guide do not split Monolith types | check the physical tokens |
| G-11 | **Naval Battles** ownership and its number of Combat boards (guide p7: 1; Mission Book p2: 2) | sources disagree, and the product was not found in the audit | the owner's confirmation |
| G-12 | **Battlefield board dimensions** | counted on a picture (9 x 13 hexes), not printed | count on the physical board |

Everything else in this document is either a direct extraction from a cited page or is marked as our reading or inference where it occurs.
