# COMPONENTS - components and visuals

Phase 1 analysis, written 2026-12-30. Machine-readable twins of this document: `data/components.json` (catalogue), `data/trays.json` (tray cavity codes), `data/units.json`, `data/heroes.json`, `data/town-buildings.json` (values read from the card pictures) and `data/glossary.json` (Czech/English terms). This file is assembled by `tools/build_components_md.py`; every table that can be derived from `components.json` is generated, so the document and the data agree.

## 1. Scope, method and limits

**What was read**

* The twelve official English **Content Guides** (v1.0 ENG): Core Game, Tower + Stretch Goals, Rampart, Fortress, Inferno, Battlefield, Stronghold, Conflux, Cove, Naval Battles, Stretch Goals Regular, Stretch Goals Crystal. Every page was read as text **and** looked at as a picture, because the guides are picture catalogues with short captions.
* The component lists printed in the Core Rulebook (pp3-5), in the expansion Mission Books (p2 or p3 of each book) and in the Battlefield Rulebook (p3).
* The two official **Trays Guides** (Box 1: two pages, text layer + pictures; Box 2: two pages, pictures only).
* The printed contents lists of Pavel's two boxes, as recorded in his skill (`owned-content.md`) - used only for cross-checks (section 7).

**How the catalogue was built**

* Names, counts, sizes and page numbers are **directly extracted** from the captions in the text layer (`tools/parse_content_guides.py`). Each heading prints an "IN TOTAL" number; the tool re-adds the captions under the heading and compares. All mismatches were resolved by looking at the page picture (section 8).
* Product ids, the "type" column, tile back groups and corrected tile ids are **our normalisation**.
* Content Guides print the same page number as the PDF page index, so one page number is enough everywhere.

**Limits - read these before relying on a number**

* The guides show **one picture per distinct card**, not every physical copy, and for double-sided Unit cards only the **"Few" side**. The "Pack" side of every faction unit is therefore not documented in any official PDF we have (gap G-1).
* Card pictures are small (first-wave guides 145 x 202 px, second-wave guides 226 x 316 px). Statistics could be read from them; fine print on Town boards, Player's Aids and many ability texts could not (gaps G-2, G-3).
* A Content Guide lists what the **product** contains. It does not prove what is physically in Pavel's boxes; that is covered by `BOX-MAPPING.md`.
* We bundle **no artwork**. Nothing in this folder contains a scan, photo or page image of an official component. Work renders used for reading stay outside the output folder.

## 2. Products at a glance

Counts are the "IN TOTAL" numbers printed in the guides, added up per type. "Deck cards" includes the 20 AI cards of the Core Game; "Cardboard tokens" includes the 24 Creature Bank location tiles of Naval Battles; "Plastic models and pieces" includes hero, unit and town models, plastic map elements and plastic tokens.

| Product (our id) | Factions | Wave | Pavel's box | Guide pages | Deck cards | Hero cards | Town boards | Map tiles | Cardboard tokens | Plastic models and pieces | Cubes | Dice |
|---|---|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Core Game (`core`) | Castle, Dungeon, Necropolis | 1 | B1 | 37 | 256 | 3 | 3 | 20 | 120 | 6 | 100 | 8 |
| Tower expansion + first-campaign Stretch Goals (`tower-sg`) | Tower | 1 | B1 | 30 | 117 | 7 | 1 | 15 | 54 | 131 | 30 | - |
| Rampart expansion (`rampart`) | Rampart | 1 | B1 | 20 | 69 | 1 | 1 | 7 | 23 | 9 | 30 | - |
| Fortress expansion (`fortress`) | Fortress | 1 | B1 | 21 | 78 | 1 | 1 | 7 | 23 | 9 | 30 | - |
| Inferno expansion (`inferno`) | Inferno | 1 | B1 | 21 | 71 | 2 | 1 | 7 | 29 | 9 | 30 | - |
| Battlefield expansion (`battlefield`) | - | 1 | B1 | 13 | 70 | - | - | - | 11 | - | - | - |
| Stronghold expansion (`stronghold`) | Stronghold | 2 | B2 | 25 | 70 | 2 | 1 | 12 | 101 | 10 | 30 | - |
| Conflux expansion (`conflux`) | Conflux | 2 | B2 | 24 | 80 | 2 | 1 | 12 | 86 | 10 | 30 | - |
| Cove expansion (`cove`) | Cove | 2 | B2 | 24 | 58 | 2 | 1 | 12 | 86 | 10 | 30 | - |
| Second-campaign Stretch Goals - Regular (Additional Content) (`sg-regular`) | - | 2 | B2 | 32 | 197 | 12 | - | 15 | 31 | 67 | - | - |
| Second-campaign Stretch Goals - Crystal (miniatures) (`sg-crystal`) | - | 2 | B2 | 5 | - | - | - | - | - | 34 | - | - |
| Naval Battles expansion (`naval-battles`) | - | 2 | not confirmed as owned | 10 | 82 | - | - | - | 43 | - | - | 4 |
| **All twelve guides** | | | | | **1148** | **32** | **10** | **107** | **607** | **295** | **310** | **12** |

Notes

* Two headings carry a printed total that the pictures contradict (Inferno miniatures: 9 printed, 10 shown; Stretch Goals Regular miniatures: 67 printed, 69 shown). The table uses the printed numbers; see section 8.
* Products without their own Content Guide: the **Tournament Book** (listed as a book of the Core Game, Core guide p33) and the **Introduction Scenario** booklet ("Rulebook Supplement"), which uses Core components only.
* **Naval Battles** has a Content Guide and a Mission Book, but none of its distinctive parts was found in Pavel's audit. Ownership is unresolved (see `BOX-MAPPING.md` section 2).
* The ten factions and their products: Castle, Dungeon, Necropolis (`core`); Tower (`tower-sg`); Rampart; Fortress; Inferno; Stronghold; Conflux; Cove.

## 3. Component families

One row per family of components. "Explained in" names the official page that tells players what the component does. The last two columns add up the guide counts for the products that Pavel keeps in each box (they are **product totals from the guides**, not a physical count of the boxes).

| Family | Used for | Explained in | Count per product (as printed in the guides) | Box 1 | Box 2 |
|---|---|---|---|---:|---:|
| Ability cards | Hero skills with a Basic and an Expert effect; one shared Ability deck | Rulebook p13 | core 30, tower-sg 11, rampart 4, fortress 4, inferno 5, stronghold 3, conflux 15, cove 6, sg-regular 25 | 54 | 49 |
| Artifact cards | Minor / Major / Relic artifacts in one shared deck | Rulebook p14 | core 32, tower-sg 11, rampart 8, fortress 8, inferno 4, stronghold 4, conflux 8, cove 6, sg-regular 9 | 63 | 27 |
| Spell cards | Shared Spell deck; includes the Magic Arrow copies used in starting decks | Rulebook pp9, 14-15 | core 46, tower-sg 7, rampart 20, fortress 20, inferno 6, stronghold 6, conflux 10, cove 6, sg-regular 21 | 99 | 43 |
| Specialty cards | Three per hero (levels I, IV, VI) | Rulebook pp11-12 | core 18, tower-sg 42, rampart 6, fortress 6, inferno 12, stronghold 12, conflux 12, cove 12, sg-regular 72 | 84 | 108 |
| Statistics cards | Attack / Defense / Power / Knowledge cards that form the starting deck | Rulebook pp9, 12-13 | core 24, tower-sg 7, rampart 7, fortress 8, inferno 7, stronghold 7, conflux 9, cove 7 | 53 | 23 |
| Empowered Statistics cards | Statistic cards with a single stronger effect that does not use up an Expert use (Inferno) | Inferno Mission Book p3 | inferno 20 | 20 | - |
| Faction Unit cards (Few / Pack) | Seven double-sided cards per faction | Rulebook pp26-28 | core 21, tower-sg 7, rampart 7, fortress 7, inferno 7, stronghold 7, conflux 7, cove 7, sg-regular 1 | 49 | 22 |
| Neutral Unit cards | Four tier decks: Bronze, Silver, Gold, Azure | Rulebook pp9, 28, 35 | core 41, tower-sg 28, rampart 2, fortress 2, inferno 7, stronghold 8, conflux 8, cove 7, sg-regular 13 | 80 | 36 |
| Summoned Unit cards | Own deck of units fetched by Summon spells (Conflux) | Conflux Mission Book p5 | conflux 8 | - | 8 |
| Astrologers Proclaim cards | One is drawn at the start of every Astrologers' round | Rulebook p9 | core 19, tower-sg 4, rampart 3, fortress 3, inferno 3, stronghold 3, conflux 3, cove 3, sg-regular 8 | 32 | 17 |
| AI cards | Solo / campaign enemy hero deck (Attack, Defense, Cast a spell, Use a skill; variants A and B) | Rulebook p33; Core Mission Book p19 | core 20 | 20 | - |
| Wall and Gate cards | Siege obstacles placed on the centre line of the Combat board | Rulebook pp17, 30; Astrologers Answer p5 | core 4 | 4 | - |
| Arrow Tower card | Extra ranged defender in a siege; stays off the board | Rulebook p17; Introduction Scenario pp25-26 | core 1 | 1 | - |
| Event cards | One drawn in every Resource round except the first (Fortress) | Fortress Mission Book p3 | fortress 20 | 20 | - |
| Spell Scroll cards | Half are mixed into the Artifact deck, the rest form a Spell Scroll deck (Stronghold) | Stronghold Mission Book p5 | stronghold 20 | - | 20 |
| War Machine cards | Shared deck of purchasable cards: Ballista, Catapult, First Aid Tent, Ammo Cart, Cannon | Rampart Mission Book p3; Cove Mission Book p5; Additional Content Mission Book p7 | rampart 12, cove 4, sg-regular 18 | 12 | 22 |
| Pandora's Box cards | Optional alternative outcome deck for the Pandora's Box location | Additional Content Mission Book p7 | sg-regular 20 | - | 20 |
| Random Town cards | One card per faction (the book calls them Town cards); randomise factions and the Random Town garrison | Additional Content Mission Book pp6-7; Inferno Mission Book p3 | sg-regular 10 | - | 10 |
| Battlefield Adventure cards | Battlefield Adventure mode deck | Battlefield Rulebook (see rules-battlefield.json) | battlefield 50 | 50 | - |
| Battlefield Morale cards | Battlefield morale decks, 10 positive + 10 negative | Battlefield Rulebook p3 | battlefield 20 | 20 | - |
| Creature Bank Unit cards | Face-up deck of the units guarding Creature Banks (Naval Battles) | Naval Battles Mission Book pp5-6 | naval-battles 50 | - | - |
| Empowered Ability cards | Stronger versions of Ability cards (Naval Battles) | Naval Battles Mission Book p4 | naval-battles 32 | - | - |
| Hero cards (double-sided) | One card = two heroes of a faction; level track on the card | Rulebook pp8, 11-12 | core 3, tower-sg 7, rampart 1, fortress 1, inferno 2, stronghold 2, conflux 2, cove 2, sg-regular 12 | 14 | 18 |
| Town boards + building tiles | One board and 7 building tiles per faction; income track and three action-token spots | Rulebook pp8, 10, 17 | core 3, tower-sg 1, rampart 1, fortress 1, inferno 1, stronghold 1, conflux 1, cove 1 | 7 | 3 |
| Map tiles | 7-field tiles: Starting, Far, Near, Center (+ Sea, Subterranean, Elemental) | Rulebook pp18-19 | core 20, tower-sg 15, rampart 7, fortress 7, inferno 7, stronghold 12, conflux 12, cove 12, sg-regular 15 | 56 | 51 |
| Creature Bank location tiles | Small tiles (the book calls them Creature Bank tokens) that turn a blocked field into a guarded treasure location | Naval Battles Mission Book p5 | naval-battles 24 | - | - |
| Combat boards | 5 rows x 4 spaces for unit cards | Rulebook p29; Introduction Scenario pp12-13 | core 1, sg-regular 1, naval-battles 1 | 1 | 1 |
| Battlefield board | Large hex board for the Battlefield expansion | Battlefield Rulebook | battlefield 1 | 1 | - |
| Round tracker | 16 spaces in two rows; black cube marks the round | Rulebook p9; Introduction Scenario p19 | core 1 | 1 | - |
| Dice | Attack (red), Resource (yellow), Treasure (grey) | Rulebook pp3, 16, 18, 30 | core 8, naval-battles 4 | 8 | - |
| Acrylic cubes | Faction cubes (flags, level, income, activation) and black cubes (round, visited fields) | Rulebook pp5, 8-9, 19 | core 100, tower-sg 30, rampart 30, fortress 30, inferno 30, stronghold 30, conflux 30, cove 30 | 220 | 90 |
| Gold tokens | Values 1 / 3 / 10 | Rulebook p16 | core 33, tower-sg 12, rampart 9, fortress 9, inferno 9, stronghold 18, conflux 18, cove 18 | 72 | 54 |
| Building Materials tokens | Values 1 / 3 | Rulebook p16 | core 21, tower-sg 9, rampart 6, fortress 6, inferno 7, stronghold 14, conflux 14, cove 14 | 49 | 42 |
| Valuables tokens | Values 1 / 3 | Rulebook p16 | core 16, tower-sg 8, rampart 4, fortress 4, inferno 5, stronghold 9, conflux 9, cove 9 | 37 | 27 |
| Damage tokens | Double-sided 1/2 and 3/5 | Rulebook p26 | core 15, tower-sg 10, inferno 4, stronghold 8, conflux 8, cove 8 | 29 | 24 |
| Movement tokens | Flipped to count spent Movement Points | Rulebook p10 | core 17, tower-sg 5, stronghold 5, conflux 5, cove 6 | 22 | 16 |
| Defense / Paralysis tokens | Double-sided: Defense on one side, Paralysis on the other | Rulebook p30; Introduction Scenario p25 | core 6, tower-sg 6 | 12 | - |
| Morale tokens | Positive on one side, Negative on the other (one per faction in the expansions) | Rulebook p10 | core 2, tower-sg 1, rampart 1, fortress 1, inferno 1, stronghold 1, conflux 1, cove 1 | 6 | 3 |
| Build / Population / Spell Book tokens | Three town-action tokens per faction | Rulebook p10 | core 9, tower-sg 3, rampart 3, fortress 3, inferno 3, stronghold 3, conflux 3, cove 3 | 21 | 9 |
| Grail token | Scenario objective marker | Rulebook p23 | core 1 | 1 | - |
| Time tokens | Optional countdown markers for effects that last several rounds | Stronghold MB p4; Conflux MB p4; Cove MB p4; Additional Content MB p6 | stronghold 11, conflux 6, cove 14, sg-regular 5 | - | 36 |
| Attack tokens | Double-sided: raise a unit's Attack by 1 or 2 | Stronghold MB p5; Additional Content MB p6 | stronghold 8, sg-regular 5 | - | 13 |
| Weakness tokens | Double-sided: lower a unit's Attack by 1 or 2 | Cove MB p3; Additional Content MB p6 | cove 6, sg-regular 5 | - | 11 |
| Corrosion tokens | Lower a unit's Defense for the rest of a Combat | Stronghold MB p5 | stronghold 6 | - | 6 |
| Quicksand tokens | Hidden traps of the Quicksand spell, half of them real | Stronghold MB p5 | stronghold 12 | - | 12 |
| Subterranean Gate tokens | Two-hex token laid across the border of a surface tile and a Subterranean tile: the way underground | Stronghold MB p4; Additional Content MB p4 | stronghold 6 | - | 6 |
| Monolith tokens | Mark linked map fields (One-way entrance / exit, Two-way) | Conflux MB p4 | conflux 12 | - | 12 |
| Summon tokens | Mark which units in a Combat were summoned | Conflux MB p6 | conflux 8 | - | 8 |
| Fire Wall tokens | Stand-ins for the hero Luna's Fire Wall cards on the Battlefield board | Conflux MB p5 | conflux 2 | - | 2 |
| Whirlpool tokens | Mark linked sea fields | Cove MB p3 | cove 3 | - | 3 |
| Clone tokens | Mark the copy created by the Clone spell | Cove MB p4 | cove 4 | - | 4 |
| Landmine tokens | Real and dummy mines of the Land Mine spell | Additional Content MB p8 | sg-regular 12 | - | 12 |
| Force Field tokens | Marks the Force Field spell; acts as an obstacle | Additional Content MB p7 | sg-regular 4 | - | 4 |
| Battlefield Initiative token | Marks who acts first | Battlefield Rulebook p3 | battlefield 1 | 1 | - |
| Battlefield Obstacle tokens | 10 double-sided obstacles for the hex board | Battlefield Rulebook p3 | battlefield 10 | 10 | - |
| Naval Battles tokens | 10 Empowered Ability + 9 Stack tokens | Naval Battles MB pp4-5 | naval-battles 19 | - | - |
| Hero, unit and town models | Plastic models; the guide's MINIATURES headings also include plastic map elements and plastic tokens | Trays Guides; Stretch Goals MB p3 | core 6, tower-sg 31, rampart 9, fortress 9, inferno 9, stronghold 10, conflux 10, cove 10, sg-regular 67, sg-crystal 34 | 64 | 131 |
| Plastic resource tokens | Plastic replacements for Gold, Building Materials, Valuables and Morale | Tower + SG Content Guide pp28-29 | tower-sg 90 | 90 | - |
| Plastic map replacements | Grail, Treasure Chests, Campfires, Hourglass | Tower + SG Content Guide p28 | tower-sg 10 | 10 | - |
| Books | Rulebook, Mission Books, Tournament Book, Astrologers Answer | sources.json | core 4, tower-sg 1, rampart 1, fortress 1, inferno 1, battlefield 1, stronghold 1, conflux 1, cove 1, sg-regular 1, naval-battles 1 | 9 | 4 |
| Player's Aids | A5 summary sheets | - | core 3, tower-sg 1, rampart 1, fortress 1, inferno 1, battlefield 2, stronghold 1, conflux 1, cove 1, sg-regular 1 | 9 | 4 |
| Leaflets | Unit, location and HotA leaflets of the second wave | SG Regular Content Guide pp28-30 | cove 1, sg-regular 9 | - | 10 |

Things worth knowing about the families

* **Two physical formats of "token".** The first wave ships cardboard resource and damage tokens; the Tower + Stretch Goals set adds plastic replacements for resources (90 pieces, guide pp28-29) and the second-wave Stretch Goals add plastic Wound, Paralyze/Defense and Retaliation tokens (32 pieces, SG Regular guide p31). Rules never distinguish cardboard from plastic.
* **"Retaliation tokens" exist only as plastic** (14 pieces, SG Regular guide p31). The Core Game has no such token: the Rulebook tells players to mark a unit that has retaliated with a black cube (p30). The app should treat a retaliation marker as optional.
* **Fortification cards**: the Core guide prints two headings, "GATES & WALLS CARD" (4) and "ARROW TOWER" (1); the Rulebook counts them as 3 Wall + 1 Gate + 1 Arrow Tower (p4). Same five cards.
* **Hero cards are double-sided and one card carries two different heroes.** Which two heroes share a card matters for setup (both cannot be in play). The pairing printed in the guides is recorded in `data/heroes.json`; it is not yet verified against Pavel's physical cards (see `REVIEW.md`, finding S-06).
* **Spell cards per school.** Expansion books add "School of Magic" rules (Fortress MB p4, Inferno MB p4, Stretch Goals MB p3, Conflux MB p6, Additional Content MB p8). The guides do not print the school per card in the captions; schools are on the cards themselves and were not transcribed (gap G-6).
* **Dice.** Eight dice in the Core Game: 2 Attack (red), 3 Resource (yellow), 3 Treasure (grey) - colours as shown in the pictures of the Core guide p34 and of the Rulebook p3. Naval Battles adds 4 more Attack dice (guide p9). The Introduction Scenario booklet describes the dice colours differently in two places (see `REVIEW.md`).
* **Cubes.** Core: 20 per faction (blue Castle, purple Dungeon, grey Necropolis) and 40 black (Rulebook p5). Every faction expansion adds 30 cubes: 20 in the faction colour + 10 black. Colours as captioned in the guides: Tower white, Rampart green, Fortress dark green, Inferno red, Stronghold light brown, Conflux pink, Cove "lazur" (azure).

## 4. Catalogue per product

One table per Content Guide, in the order of the guide. "Count" is the number printed after "IN TOTAL" in the heading; where the captions add up differently, both numbers are shown. "Items" lists the captions under the heading; a caption without "(xN)" counts as one piece. Reverse-side pictures are left out. Double-sided cards and tokens are listed once.

How to read a line: `ABILITY CARD | card | 30 | 63x88 | Offense x2; ... | pp3-4` means the Core guide shows the Ability cards on pages 3-4, says there are 30 of them, 63 x 88 mm, and captions two copies of "Offense".

### Core Game  (`core`)

Source: `HoMM-Core-Game-Content-Guide_EN.pdf` (37 pages, v1.0 ENG) · release wave 1 · Pavel's box: **B1**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 30 | 63×88 | Offense ×2; Armorer ×2; Sorcery ×2; Mysticism ×2; Resistance ×2; Estates ×2; Luck ×2; Intelligence ×2; Archery ×2; Leadership ×2; Logistics ×2; Tactics ×2; Diplomacy ×2; Wisdom ×2; Necromancy ×2 | pp3-4 |
| ARTIFACT CARD | card | 32 | 63×88 | Blackshard of the Dead Knight; Centaur’s Axe; Ogre’s Club of Havoc; Red Dragon Flame Tongue; Sword of Judgement; Titan’s Gladius; Dragon Scale Shield; Sentinel’s Shield; Shield of the Dwarven Lords; Shield of the Yawning Dead; Targ of the Rampaging Ogre; Armor of Wonder; Breastplate of Petrified Wood; Dragon Scale Armor; Rib Cage; Titan’s Cuirass; Tunic of the Cyclops King; Angel Wings; Dragon Wing Tabard; Everflowing Crystal Cloak; Charm of Mana; Endless Bag of Gold; Endless Sack of Gold; Everpouring Vial of Mercury; Head of Legion; Hourglass of the Evil Hour; Inexhaustible Cart of Lumber; Legs of Legion; Loins of Legion; Shackles of War; Speculum; Vial of Lifeblood | pp4-6 |
| AI HERO CARD | hero card | 20 | 63×88 | Attack (A) ×2; Attack (B) ×2; Defense (A) ×2; Defense (B) ×2; Cast a spell (A) ×4; Cast a spell (B) ×4; Use a skill (A) ×2; Use a skill (B) ×2 | p7 |
| NEUTRAL UNIT | card | 41 | 63×88 | Peasants; Halflings ×2; Rogues; Boars; Halberdiers; Marksmen; Griffins; Skeletons; Zombies; Wraiths; Troglodytes; Harpies; Evil Eyes; Nomads ×2; Mummies ×2; Sharpshooters; Crusaders; Zealots; Vampires; Liches; Medusas; Minotaurs; Trolls; Gold Golems ×2; Diamond Golems ×2; Enchanters; Champions; Archangels; Dread Knights; Ghost Dragons; Manticores; Black Dragons; Crystal Dragons ×2; Azure Dragons ×2 | pp8-10 |
| SPECIALTY CARD | card | 18 | 63×88 | Catherine - Crusaders I; Catherine - Crusaders IV; Catherine - Crusaders VI; Rion - Battlefield Medic I; Rion - Battlefield Medic IV; Rion - Battlefield Medic VI; Tamika - Dread Knights I; Tamika - Dread Knights IV; Tamika - Dread Knights VI; Sandro - Cloak of the Undead King I; Sandro - Cloak of the Undead King IV; Sandro - Cloak of the Undead King VI; Mutare - Dragons I; Mutare - Dragons IV; Mutare - Dragons VI; Alamar - Resurrection I; Alamar - Resurrection IV; Alamar - Resurrection VI | pp11-12 |
| SPELL CARD | card | 46 | 63×88 | Bloodlust ×2; Curse ×2; Blind ×2; Fireball ×2; Fire Shield ×2; Haste ×2; Disrupting Ray ×2; Lightning Bolt ×2; Counterstrike ×2; Chain Lightning ×2; Stone Skin ×2; Slow ×2; Anti-Magic ×2; Resurrection ×2; Town Portal ×2; Bless ×2; Cure ×2; Weakness ×2; Teleport ×2; Prayer ×2; Magic Arrow ×6 | pp12-14 |
| UNIT CARD (double-sided) | card | 21 | 63×88 | Castle - Halberdiers; Castle - Marksmen; Castle - Griffins; Castle - Crusaders; Castle - Zealots; Castle - Champion; Castle - Archangels; Necropolis - Skeleton; Necropolis - Zombies; Necropolis - Wraiths; Necropolis - Vampires; Necropolis - Liches; Necropolis - Dread Knights; Necropolis - Ghost Dragons; Dungeon - Troglodytes; Dungeon - Harpies; Dungeon - Evil Eyes; Dungeon - Medusas; Dungeon - Minotaurs; Dungeon - Manticores; Dungeon - Black Dragons | pp14-15 |
| ASTROLOGERS PROCLAIM | card | 19 | 88×63 | Groovy Satyr; Fluffy Rabbit; White Raven; Magic Tortoise; Battalion’s Stallion; Isra’s Friends; Crazy Wizard; Grim Warlock; Profuse Growth; Terrible Plague; Gold Dragon; Wild Debauchery; Dead Silence; Annoying Lizard; Friendly Beaver; Swift Weasel; Fancy Pixie; Greedy Dragon; Merry Leprechaun | pp16-17 |
| GATES & WALLS CARD | card | 4 | 63×88 | Gate; Wall 1; Wall 2; Wall 3 | p18 |
| STATISTICS CARD | card | 24 | 63×88 | Attack ×5; Defense ×6; Power ×7; Knowledge ×6 | p19 |
| ARROW TOWER | card | 1 | 63×88 | Arrow Tower | p20 |
| SPELL BOOK TOKEN | cardboard token | 3 | 21×23 | Spell Book Castle; Spell Book Dungeon; Spell Book Necropolis | pp20-21 |
| BUILD TOKEN | cardboard token | 3 | 20×20 | Build Castle; Build Dungeon; Build Necropolis | p21 |
| POPULATION TOKEN | cardboard token | 3 | 20×20 | Population Castle; Population Dungeon; Population Necropolis | p22 |
| DAMAGE TOKEN | cardboard token | 15 | 20×20 | Damage 1/2 ×10; Damage 3/5 ×5 | p22 |
| GOLD TOKEN | cardboard token | 33 | 20×20 | Gold 1 ×10; Gold 3 ×13; Gold 10 ×10 | p23 |
| VALUABLES | cardboard token | 16 | 20×20 | Valuable 1 ×10; Valuable 3 ×6 | p23 |
| BUILDING MATERIALS | cardboard token | 21 | 20×20 | Building Material 1 ×9; Building Material 3 ×12 | p24 |
| MOVEMENT TOKEN | cardboard token | 17 | 22,5×22,5 | Movement ×17 | p24 |
| DEFENSE / PARALYSIS | cardboard token | 6 | 20×20 | Defense / Paralysis ×6 | p25 |
| MORALE TOKEN | cardboard token | 2 | 35×27,5 | Morale ×2 | p25 |
| GRAIL TOKEN | cardboard token | 1 | 34×32 | Grail | p26 |
| ROUND TRACKER | board | 1 | 135×50 | Round Tracker | p26 |
| HERO CARD | hero card | 3 | 135×96 | Castle Hero; Necropolis Hero; Dungeon Hero | p27 |
| TOWN BOARD + TILES | town board + building tiles | 3 | 192×140 | Castle Town Board; Necropolis Town Board; Dungeon Town Board; Castle Town Board Tiles (no count printed); Necropolis Town Board Tiles (no count printed); Dungeon Town Board Tiles (no count printed) | pp28-29 |
| COMBAT BOARD | board | 1 | 290×580 | Combat Board | p30 |
| MAP TILE | map tile | 20 | 113,5×109 | Castle Starting Tile (S3); Dungeon Starting Tile (S2); Necropolis Starting Tile (S1); Castle Near Tile (N3); Castle Near Tile (N6); Dungeon Near Tile (N2); Dungeon Near Tile (N5); Necropolis Near Tile (N1); Necropolis Near Tile (N4); Castle Far Tile (F9); Castle Far Tile (F6); Castle Far Tile (F3); Dungeon Far Tile (F2); Dungeon Far Tile (F8); Dungeon Far Tile (F5); Necropolis Far Tile (F1); Necropolis Far Tile (F4); Necropolis Far Tile (F7); Center Tile (C1); Center Tile (C2) | pp30-32 |
| BOOKS | book | 3 | 198×280 | Rulebook; Mission Book; Tournament Book | p33 |
| DESIGNER’S COMMENTARY | book | 1 | 198×280 | Designer’s Commentary | p33 |
| PLAYER’S AID | player's aid | 3 | 148×210 | Player’s Aid ×3 | p34 |
| DICE | die | 8 | 16×16×16 | Attack Dice (D6) ×2; Resource Dice (D6) ×3; Treasure Dice (D6) ×3 | p34 |
| ACRYLIC CUBES | cube | 100 | 8×8×8 | Castle Acrylic Cubes ×20; Necropolis Acrylic Cubes ×20; Dungeon Acrylic Cubes ×20; Neutral Acrylic Cubes ×40 | p35 |
| HERO MODEL | plastic model | 6 | - | Castle Hero Miniature (A); Castle Hero Miniature (B); Dungeon Hero Miniature (A); Dungeon Hero Miniature (B); Necropolis Hero Miniature (A); Necropolis Hero Miniature (B) | p36 |

### Tower expansion + first-campaign Stretch Goals  (`tower-sg`)

Source: `HoMM-Tower+SG-Content-Guide_EN.pdf` (30 pages, v1.0 ENG) · release wave 1 · Pavel's box: **B1**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 11 | 63×88 | Pathfinding ×2; Scouting ×2; Fire Magic; Earth Magic ×2; Air Magic ×2; Water Magic ×2 | p3 |
| ARTIFACT CARD | card | 11 | 63×88 | Ring of the Wayfarer; Cards of Prophecy; Mystic Orb of Mana; Spellbinder’s Hat; Helm of the Alabaster Unicorn; Glyph of Gallantry; Equestrian’s Gloves; Surcoat of Counterpoise; Pendant of Second Sight; Boots of Polarity; Orb of Inhibition | p4 |
| NEUTRAL UNIT | card | 28 | 63×88 | Gremlins; Gargoyles; Iron Golems; Gnolls; Lizardmen ×2; Dragon Flies; Centaurs ×2; Dwarves; Elves ×2; Magi ×2; Genies; Basilisks; Gorgons ×2; Pegasi; Dendroids; Nagas; Wyverns ×2; Unicorns; Titans ×2; Hydras; Gold Dragons | pp5-6 |
| SPECIALTY CARD | card | 42 | 63×88 | Solmyr - Chain Lightning I; Solmyr - Chain Lightning IV; Solmyr - Chain Lightning VI; Dracon - Enchanters I; Dracon - Enchanters IV; Dracon - Enchanters VI; Iona - Genies I; Iona - Genies IV; Iona - Genies VI; Josephine - Golems I; Josephine - Golems IV; Josephine - Golems VI; Adelaide - Frost Ring I; Adelaide - Frost Ring IV; Adelaide - Frost Ring VI; Lord Haart - Estates Iness; Lord Haart - Estates IV; Lord Haart - Estates VI; Vidomina - Necromancy I; Vidomina - Necromancy IV; Vidomina - Necromancy VI; Lord Haart - Dread Knights I; Lord Haart - Dread Knights IV; Lord Haart - Dread Knights VI; Jeddite - Mysterious Warlock I; Jeddite - Mysterious Warlock IV; Jeddite - Mysterious Warlock VI; Deemer - Meteor Shower I; Deemer - Meteor Shower IV; Deemer - Meteor Shower VI; Mephala - Armorer I; Mephala - Armorer IV; Mephala - Armorer VI; Clancy - Unicorns I; Clancy - Unicorns IV; Clancy - Unicorns VI; Bron - Basilisks I; Bron - Basilisks IV; Bron - Basilisks VI; Tazar - War Hero I; Tazar - War Hero IV; Tazar - War Hero VI | pp7-9 |
| SPELL CARD | card | 7 | 63×88 | Berserk; View Air ×2; Shield ×2; Dispel ×2 | p10 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Tower - Gremlins; Tower - Gargoyles; Tower - Iron Golems; Tower - Magi; Tower - Genies; Tower - Nagas; Tower - Titans | p11 |
| ASTROLOGERS PROCLAIM | card | 4 | 88×63 | Blue Sky; Scorched Ground; Society; Unexpected Reinforcements | p12 |
| STATISTICS CARD | card | 7 | 63×88 | Attack; Defense; Power ×2; Knowledge ×3 | p13 |
| SPELLS BOOK TOKEN | cardboard token | 1 | 21×23 | Spells Book Tower | p14 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Tower | p14 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Tower | p15 |
| GOLD TOKEN | cardboard token | 12 | 20×20 | Gold 1 ×4; Gold 3 ×4; Gold 10 ×4 | p15 |
| BUILDING MATERIALS | cardboard token | 9 | 20×20 | Building Material 1 ×5; Building Material 3 ×4 | p16 |
| VALUABLES | cardboard token | 8 | 20×20 | Valuable 1 ×4; Valuable 3 ×4 | p16 |
| DAMAGE TOKEN | cardboard token | 10 | 20×20 | Damage 1/2 ×5; Damage 3/5 ×5 | p17 |
| MOVEMENT TOKEN | cardboard token | 5 | 22,5×22,5 | Movement ×5 | p17 |
| DEFENSE / PARALYSIS | cardboard token | 6 | 20×20 | Defense / Paralysis ×6 | p18 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p18 |
| HERO CARD | hero card | 7 | 135×96 | SG Castle Hero; SG Necropolis Hero; SG Dungeon Hero; SG Rampart Hero; SG Fortress Hero; Tower Hero (A); Tower Hero (B) | pp19-20 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Tower Town Board; Tower Town Board Tiles (no count printed) | p21 |
| MAP TILE | map tile | 15 | 113,5×109 | Tower Starting Tile (#S1); Tower Near Tile (#N1); Tower Near Tile (#N2); Stretch Goals Near Tile (#N3); Tower Far Tile (#F1); Tower Far Tile (#F2); Tower Far Tile (#F3); Stretch Goals Far Tile (#F4); Stretch Goals Far Tile (#F5); Stretch Goals Far Tile (#F6); Stretch Goals Far Tile (#F8); Stretch Goals Far Tile (#F9); Stretch Goals Far Tile (#F7); Stretch Goals Far Tile (#F10); Tower Center Tile (#C1) | pp22-23 |
| BOOK | book | 1 | 198×280 | SG Mission Book | p24 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p24 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Tower Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p25 |
| MINIATURES | plastic model | 24 | - | Tower Hero Miniature (A); Tower Hero Miniature (B); Gremlin Miniature; Gargoyle Miniature; Iron Golem Miniature; Mage Miniature; Genie Miniature; Naga Miniature; Titan Miniature; Azure Dragon Miniature; Rust Dragon Miniature; Crystal Dragon Miniature; Faerie Dragon Miniature (A); Boar Miniature; Nomad Miniature; Troll Miniature; Gold Golem Miniature; Diamond Golem Miniature; Enchanter Miniature; Mummy Miniature; Rogue Miniature; Sharpshooter Miniature; Peasant Miniature; Halfling Miniature | pp25-27 |
| TOWN MINIATURES | plastic model | 7 | - | Castle Town Miniature; Necropolis Town Miniature; Dungeon Town Miniature; Rampart Town Miniature; Fortress Town Miniature; Tower Town Miniature; Dragon Utopia Miniature | p27 |
| MAP REPLACEMENTS | plastic piece | 10 | - | Grail Miniature; Treasure Chest Miniature ×4; Campfire Miniature ×4; Hourglass Miniature | p28 |
| PLASTIC TOKENS | plastic piece | 90 | - | Building Material 1 ×9; Building Material 3 ×12; Building Material 10 ×5; Valuable 1 ×10; Valuable 3 ×6; Valuable 5 ×5; Gold 1 ×10; Gold 3 ×13; Gold 10 ×10; Gold 20 ×5; Morale Miniature ×5 | pp28-29 |

### Rampart expansion  (`rampart`)

Source: `HoMM-Rampart-Content-Guide_EN.pdf` (20 pages, v1.0 ENG) · release wave 1 · Pavel's box: **B1**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 4 | 63×88 | Offense ×2; Armorer ×2 | p3 |
| NEUTRAL UNIT | card | 2 | 63×88 | Faerie Dragons ×2 | p3 |
| ARTIFACT CARD | card | 8 | 63×88 | Inexhaustible Cart of Ore; Greater Gnoll’s Flail; Torso of Legion; Buckler of the Gnoll King; Ambassador’s Sash; Golden Bow; Cape of Velocity; Orb of Vulnerability | p4 |
| SPECIALTY CARD | card | 6 | 63×88 | Gelu - Sharpshooters I; Gelu - Sharpshooters IV; Gelu - Sharpshooters VI; Gem - First Aid I; Gem - First Aid IV; Gem - First Aid VI | p5 |
| SPELLS CARD | card | 20 | 63×88 | Fire Wall ×2; Slayer ×2; Precision ×2; Dimension Door ×2; Earthquake ×2; Sorrow ×2; Forgetfulness ×2; Mirth ×2; Magic Arrow ×4 | p6 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Rampart - Centaurs (no count printed); Rampart - Dwarves; Rampart - Elves ×2; Rampart - Pegasi; Rampart - Dendroids; Rampart - Unicorns; Rampart - Gold Dragons | p7 |
| ASTROLOGERS PROCLAIM | card | 3 | 88×63 | McGiver; Charlie and his Circus; Ammo Cart | p8 |
| WAR MACHINES | card | 12 | 63×88 | Ballista ×4; First Aid Tent ×4; Ammo Cart ×4 | p9 |
| STATISTICS CARD | card | 7 | 63×88 | Attack; Defense ×3; Power; Knowledge ×2 | p10 |
| SPELL BOOK TOKEN | cardboard token | 1 | 21×23 | Spell Book Rampart | p11 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Rampart | p11 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Rampart | p12 |
| GOLD TOKEN | cardboard token | 9 | 20×20 | Gold 1 ×3; Gold 3 ×3; Gold 10 ×3 | p12 |
| BUILDING MATERIALS | cardboard token | 6 | 20×20 | Building Material 1 ×3; Building Material 3 ×3 | p13 |
| VALUABLES | cardboard token | 4 | 20×20 | Valuable 1 ×3; Valuable 3 | p13 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p14 |
| HERO CARD | hero card | 1 | 135×96 | Rampart Hero | p14 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Rampart Town Board; Rampart Town Board Tiles (no count printed) | p15 |
| MAP TILE | map tile | 7 | 113,5×109 | Rampart Starting Tile (S4); Rampart Near Tile (N7); Rampart Near Tile (N8); Rampart Far Tile (F10); Rampart Far Tile (F11); Rampart Far Tile (F12); Rampart Center Tile (C3) | pp16-17 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Rampart Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p17 |
| BOOK | book | 1 | 198×280 | Rampart Mission Book | p18 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p18 |
| MINIATURES | plastic model | 9 | - | Rampart Hero Miniature (A); Rampart Hero Miniature (B); Centaur Miniature; Dwarf Miniature; Elf Miniature; Pegasus Miniature; Dendroid Miniature; Unicorn Miniature; Gold Dragon Miniature | p19 |

### Fortress expansion  (`fortress`)

Source: `HoMM-Fortress-Content-Guide_EN.pdf` (21 pages, v1.0 ENG) · release wave 1 · Pavel's box: **B1**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 4 | 63×88 | Eagle Eye ×2; Learning ×2 | p3 |
| NEUTRAL UNITS | card | 2 | 63×88 | Rust Dragons ×2 | p3 |
| ARTIFACT CARD | card | 8 | 63×88 | Crest of Valor; Spirit of Oppression; Scales of the Greater Basilisk; Endless Purse of Gold; Recanter’s Cloak; Sword of Hellfire; Arms of Legion; Helm of Heavenly Enlightenment | p4 |
| SPECIALTY CARD | card | 6 | 63×88 | Wystan - Lizardmen I; Wystan - Lizardmen IV; Wystan - Lizardmen VI; Adrienne - Fire Magic I; Adrienne - Fire Magic IV; Adrienne - Fire Magic VI | p5 |
| SPELLS CARD | card | 20 | 63×88 | Misfortune ×2; Frenzy ×2; Fortune ×2; Fly ×2; View Earth ×2; Implosion ×2; Remove Obstacle ×2; Frost Ring ×2; Magic Arrow ×4 | p6 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Fortress - Gnolls; Fortress - Lizardmen; Fortress - Dragon Flies; Fortress - Basilisks; Fortress - Gorgons; Fortress - Wyverns; Fortress - Hydras | p7 |
| EVENT CARD | card | 20 | 88×63 | Mercenary Camp; Market of Time; School of Magic / War; Magical Forest; Artifact Merchant; Cursed Swamp; Crypt; Messenger with Supplies; Library of Enlightenment; Garden of Revelation; Mischievous Leprechaun; Shrine of the Magic Thought; Marketplace; Prison; Withered Hermit; The Villagers’ Plea; Stables; Mage Laboratory; A Shady Auction; Den of Thieves | pp8-9 |
| ASTROLOGERS PROCLAIM | card | 3 | 88×63 | Plane Between Planes; Big Cleanup; Forty Thieves | p10 |
| STATISTICS CARD | card | 8 | 63×88 | Defense ×4; Power ×2; Knowledge ×2 | p11 |
| SPELL BOOK TOKEN | cardboard token | 1 | 21×23 | Spell Book Fortress | p11 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Fortress | p12 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Fortress | p12 |
| GOLD TOKEN | cardboard token | 9 | 20×20 | Gold 1 ×3; Gold 3 ×3; Gold 10 ×3 | p13 |
| BUILDING MATERIALS | cardboard token | 6 | 20×20 | Building Material 1 ×3; Building Material 3 ×3 | p14 |
| VALUABLES | cardboard token | 4 | 20×20 | Valuable 1 ×3; Valuable 3 | p14 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p15 |
| HERO CARD | hero card | 1 | 135×96 | Fortress Hero | p15 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Fortress Town Board; Fortress Town Board Tiles (no count printed) | p16 |
| MAP TILE | map tile | 7 | 113,5×109 | Fortress Starting Tile (S5); Fortress Near Tile (N9); Fortress Near Tile (N10); Fortress Far Tile (F13); Fortress Far Tile (F14); Fortress Far Tile (F15); Fortress Center Tile (C4) | pp17-18 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Fortress Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p18 |
| BOOK | book | 1 | 198×280 | Fortress Mission Book | p19 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p19 |
| MINIATURES | plastic model | 9 | - | Fortress Hero Miniature (A); Fortress Hero Miniature (B); Gnoll Miniature; Lizardman Miniature; Dragon Fly Miniature; Basilisk Miniature; Gorgon Miniature; Wyvern Miniature; Hydra Miniature | p20 |

### Inferno expansion  (`inferno`)

Source: `HoMM-Inferno-Content-Guide_EN.pdf` (21 pages, v1.0 ENG) · release wave 1 · Pavel's box: **B1**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 5 | 63×88 | Scouting; Scholar ×2; Ballistics ×2 | p3 |
| SPELLS CARD | card | 6 | 63×88 | Visions ×2; Inferno ×2; Magic Arrow ×2 | p3 |
| SPECIALTY CARD | card | 12 | 63×88 | Fiona - Cerberi I; Fiona - Cerberi IV; Fiona - Cerberi VI; Rashka - Efreet I; Rashka - Efreet IV; Rashka - Efreet VI; Xyron - Inferno I; Xyron - Inferno IV; Xyron - Inferno VI; Zydar - Sorcery I; Zydar - Sorcery IV; Zydar - Sorcery VI | pp4-5 |
| ARTIFACT CARD | card | 4 | 63×88 | Crown of Dragontooth; Shield of the Damned; Boots of Speed; Breastplate of Brimstone | p5 |
| NEUTRAL UNIT | card | 7 | 63×88 | Familiars; Magogs; Cerberi; Demons; Pit Lords; Efreet; Arch Devils | p6 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Inferno - Familiars; Inferno - Magogs; Inferno - Cerberi; Inferno - Demons; Inferno - Pit Lords; Inferno - Efreet; Inferno - Arch Devils | p7 |
| ASTROLOGERS PROCLAIM | card | 3 | 88×63 | Dancing Imp; Hero; Explorers | p8 |
| STATISTICS CARD | card | 7 | 63×88 | Attack ×2; Defense ×2; Power ×2; Knowledge | p9 |
| EMPOWERED STATISTICS | card | 20 | 63×88 | Attack ×5; Defense ×5; Power ×5; Knowledge ×5 | p10 |
| SPELLS BOOK TOKEN | cardboard token | 1 | 21×23 | Spells Book Inferno | p11 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Inferno | p11 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Inferno | p12 |
| GOLD TOKEN | cardboard token | 9 | 20×20 | Gold 1 ×3; Gold 3 ×3; Gold 10 ×3 | p12 |
| BUILDING MATERIALS | cardboard token | 7 | 20×20 | Building Material 1 ×3; Building Material 3 ×4 | p13 |
| VALUABLES | cardboard token | 5 | 20×20 | Valuable 1 ×3; Valuable 3 ×2 | p13 |
| DAMAGE TOKEN | cardboard token | 4 | 20×20 | Damage 1/2 ×2; Damage 3/5 ×2 | p14 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p14 |
| HERO CARD | hero card | 2 | 135×96 | Inferno Hero (A); Inferno Hero (B) | p15 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Inferno Town Board; Inferno Town Board Tiles (no count printed) | p16 |
| MAP TILE | map tile | 7 | 113,5×109 | Inferno Starting Tile (S6); Inferno Near Tile (N11); Inferno Near Tile (N12); Inferno Far Tile (F13) [caption says F13; tile shows F16]; Inferno Far Tile (F14) [caption says F14; tile shows F17]; Inferno Far Tile (F15) [caption says F15; tile shows F18]; Inferno Center Tile (C5) | pp17-18 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Inferno Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p18 |
| BOOK | book | 1 | 198×280 | Inferno Mission Book | p19 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p19 |
| MINIATURES | plastic model | 9 (captions add to 10) | - | Inferno Hero Miniature (A); Inferno Hero Miniature (B); Familiar Miniature; Magog Miniature; Cerberus Miniature; Demon Miniature; Pit Lor Miniature; Efreeti Miniature; Arch Devil Miniature; Inferno Town Miniature | p20 |

### Battlefield expansion  (`battlefield`)

Source: `HoMM-Battlefield-Content-Guide_EN.pdf` (13 pages, v1.0 ENG) · release wave 1 · Pavel's box: **B1**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ADVENTURES CARD | card | 50 | 63×88 | Trading Post (A); Trading Post (B); Trading Post (C); Trading Post (D); Trading Post (E); Trading Post (F); Temple (A); Temple (B); Campfire (A); Campfire (B); Corpse (A); Corpse (B); Learning Stone (A); Learning Stone (B); Magic Spring (A); Magic Spring (B); Obelisk (A); Obelisk (B); Obelisk (C); Obelisk (D); Pandora’s Box (A); Pandora’s Box (B); Spell Scroll (A); Spell Scroll (B); Shrine of Magic Gesture(A); Shrine of Magic Gesture(B); Treasure Chest (A); Treasure Chest (B); Tree of Knowledge (A); Tree of Knowledge (B); Warrior’s Tomb (A); Warrior’s Tomb (B); Water Wheel (A); Water Wheel (B); Windmill (A); Windmill (B); Witch Hut (A); Witch Hut (B); Scholar (A); Scholar (B); Crypt (A); Crypt (B); Dwarven Treasury (A); Dwarven Treasury (B); Imp Cache (A); Imp Cache (B); Cyclops Stockpile (A); Cyclops Stockpile (B); Dragon Utopia (A); Dragon Utopia (B) | pp3-6 |
| POSITIVE MORALE CARD | card | 10 | 63×88 | Positive Morale (A); Positive Morale (B) ×2; Positive Morale (C); Positive Morale (D) ×2; Positive Morale (E); Positive Morale (F); Positive Morale (G); Positive Morale (H) | p7 |
| NEGATIVE MORALE CARD | card | 10 | 63×88 | Negative Morale (A); Negative Morale (B); Negative Morale (C) ×2; Negative Morale (D); Negative Morale (E) ×2; Negative Morale (F); Negative Morale (G); Negative Morale (H) | p8 |
| BATTLEFIELD BOARD | board | 1 | 762×508 | Battlefield Board | p9 |
| INITIATIVE TOKEN | cardboard token | 1 | 35×35 | Initiative | p9 |
| OBSTACLE TOKEN | cardboard token | 10 | - | 5-hex obstacle; 4-hex obstacle; 3-hex obstacle (A); 3-hex obstacle (B); 2-hex obstacle (A); 2-hex obstacle (B); 1-hex obstacle (A); 1-hex obstacle (B); Fire Wall ×2 | pp10-11 |
| BOOK | book | 1 | 198×280 | Rulebook | p12 |
| PLAYER’S AID | player's aid | 2 | 148×210 | Player’s Aid ×2 | p12 |

### Stronghold expansion  (`stronghold`)

Source: `HoMM-Stronghold-Content-Guide_EN.pdf` (25 pages, v1.0 ENG) · release wave 2 · Pavel's box: **B2**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 3 | 63×88 | Offense; Scouting; Wisdom | p3 |
| SPELL CARD | card | 6 | 63×88 | Magic Mirror ×2; Quicksand ×2; Magic Arrow ×2 | p3 |
| ARTIFACT CARD | card | 4 | 63×88 | Thunder Helmet; Quiet Eye of the Dragon; Diplomat’s Ring; Bowstring of the Unicorn’s Mane | p4 |
| NEUTRAL UNIT | card | 8 | 63×88 | Goblins; Wolf Raiders; Orcs; Ogres; Thunderbirds; Cyclopes ×2; Behemoths | p5 |
| SPECIALTY CARD | card | 12 | 63×88 | Crag Hack - Offense I; Crag Hack - Offense IV; Crag Hack - Offense VI; Yog - Cyclopes I; Yog - Cyclopes IV; Yog - Cyclopes VI; Gundula - Slow I; Gundula - Slow IV; Gundula - Slow VI; Shiva - Thunderbirds I; Shiva - Thunderbirds IV; Shiva - Thunderbirds VI | pp6-7 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Stronghold - Goblins; Stronghold - Wolf Raiders; Stronghold - Orcs; Stronghold - Ogres; Stronghold - Thunderbirds; Stronghold - Cyclopes; Stronghold - Behemoths | p7 |
| ASTROLOGERS PROCLAIM | card | 3 | 88×63 | Offense; Judge Dread; Crag Hack | p8 |
| STATISTICS CARD | card | 7 | 63×88 | Attack ×4; Defense; Power; Knowledge | p9 |
| SPELL SCROLL CARD | card | 20 | 63×88 | Spell Scroll ×20 | p10 |
| SPELL BOOK TOKEN | cardboard token | 1 | 21×23 | Spell Book Stronghold | p11 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Stronghold | p11 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Stronghold | p12 |
| GOLD TOKEN | cardboard token | 18 | 20×20 | Gold 1 ×6; Gold 3 ×6; Gold 10 ×6 | p12 |
| BUILDING MATERIALS | cardboard token | 14 | 20×20 | Building Material 1 ×6; Building Material 3 ×8 | p13 |
| VALUABLES | cardboard token | 9 | 20×20 | Valuable 1 ×6; Valuable 3 ×3 | p13 |
| DAMAGE TOKEN | cardboard token | 8 | 20×20 | Damage 1/2 ×4; Damage 3/5 ×4 | p14 |
| MOVEMENT TOKEN | cardboard token | 5 | 22,5×22,5 | Movement ×5 | p14 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p15 |
| TIME TOKEN | cardboard token | 11 | 20×20 | Time ×11 | p15 |
| ATTACK TOKEN | cardboard token | 8 | 20×20 | Attack ×8 | p16 |
| CORROSION TOKEN | cardboard token | 6 | 20×20 | Corrosion ×6 | p16 |
| SUBTERRANEAN GATE TOKEN | cardboard token | 6 | 75,6×43,6 | Subterranean Gate ×6 | p17 |
| QUICKSAND TOKEN | cardboard token | 12 | 41×41 | Quicksand blue ×3; Quicksand Empty blue ×3; Quicksand red ×3; Quicksand Empty red ×3 | p17 |
| HERO CARD | hero card | 2 | 135×96 | Stronghold Hero ×2 | p18 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Stronghold Town Board; Stronghold Town Board Tiles (no count printed) | p19 |
| MAP TILE | map tile | 12 | 113,5×109 | Stronghold Starting Tile (S7); Stronghold Far Tile (F19); Stronghold Far Tile (F20); Stronghold Far Tile (F21); Stronghold Near Tile (N13); Subterranean Near (U1); Subterranean Near (U2); Subterranean Near (U3); Subterranean Near (U4); Subterranean Near (U5); Subterranean Near (U6); Subterranean Center (U7) | pp20-21 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Stronghold Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p22 |
| BOOK | book | 1 | 198×280 | Stronghold Mission Book | p22 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p23 |
| MINIATURES | plastic model | 10 | - | Stronghold Hero Miniature (A); Stronghold Hero Miniature (B); Goblin Miniature; Wolf Rider Miniature; Orc Miniature; Ogre Miniature; Thunderbird Miniature; Cyclop Miniature; Behemoth Miniature; Stronghold Town Miniature | p24 |

### Conflux expansion  (`conflux`)

Source: `HoMM-Conflux-Content-Guide_EN.pdf` (24 pages, v1.0 ENG) · release wave 2 · Pavel's box: **B2**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 15 | 63×88 | Basic Fire Magic ×3; Basic Earth Magic ×3; Basic Air Magic ×3; Basic Water Magic ×3; Estates; Logistics; Wisdom | p3 |
| ARTIFACT CARD | card | 8 | 63×88 | Orb of Silt; Orb of the Firmament; Orb of Driving Rain; Orb of Tempestuous Fire; Tome of Earth; Tome of Air; Tome of Water; Tome of Fire | p4 |
| NEUTRAL UNIT | card | 8 | 63×88 | Sprites; Storm Elementals; Ice Elementals; Energy Elementals; Magma Elementals; Enchanters; Magic Elementals; Phoenixes | p5 |
| SPECIALTY CARD | card | 12 | 63×88 | Erdamon - Magma Elementals I; Erdamon - Magma Elementals IV; Erdamon - Magma Elementals VI; Monere - Magic Elementals I; Monere - Magic Elementals IV; Monere - Magic Elementals VI; Tarnum - Enchanters I; Tarnum - Enchanters IV; Tarnum - Enchanters VI; Luna - Fire Wall I; Luna - Fire Wall IV; Luna - Fire Wall VI | pp6-7 |
| SPELL CARD | card | 10 | 63×88 | Summon Fire Elemental ×2; Summon Air Elemental ×2; Summon Earth Elemental ×2; Summon Water Elemental ×2; Magic Arrow ×2 | p7 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Conflux - Sprites; Conflux - Storm Elementals; Conflux - Ice Elementals; Conflux - Energy Elementals; Conflux - Magma Elementals; Conflux - Magic Elementals; Conflux - Phoenixes | p8 |
| ASTROLOGERS PROCLAIM | card | 3 | 88×63 | Elementals; Mages; Spells | p9 |
| STATISTICS CARD | card | 9 | 63×88 | Attack ×3; Defense; Power ×2; Knowledge ×3 | p10 |
| SUMMONED UNITS (double-sided) | card | 8 | 63×88 | Fire Elementals ×2; Air Elementals ×2; Earth Elementals ×2; Water Elementals ×2 | p11 |
| SPELL BOOK TOKEN | cardboard token | 1 | 21×23 | Spell Book Conflux | p11 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Conflux | p12 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Conflux | p12 |
| GOLD TOKEN | cardboard token | 18 | 20×20 | Gold 1 ×6; Gold 3 ×6; Gold 10 ×6 | p13 |
| BUILDING MATERIALS | cardboard token | 14 | 20×20 | Building Material 1 ×6; Building Material 3 ×8 | p13 |
| DAMAGE TOKEN | cardboard token | 8 | 20×20 | Damage 1/2 ×4; Damage 3/5 ×4 | p14 |
| VALUABLES | cardboard token | 9 | 20×20 | Valuable 1 ×6; Valuable 3 ×3 | p14 |
| MOVEMENT TOKEN | cardboard token | 5 | 22,5×22,5 | Movement ×5 | p15 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p15 |
| TIME TOKEN | cardboard token | 6 | 20×20 | Time ×6 | p16 |
| SUMMON TOKEN (double-sided) | cardboard token | 8 | 20×20 | Summon Fire Elementals ×2; Summon Air Elementals ×2; Summon Water Elementals ×2; Summon Earh Elementals ×2 | p16 |
| MONOLITH TOKEN (double-sided) | cardboard token | 12 | 37,8×43,6 | Two-way Monolith token ×6; One-way Monolith token (Entrance) ×3; One-way Monolith token (Exit) ×3 | p17 |
| FIRE WALL TOKEN | cardboard token | 2 | 41×41 | Fire wall VI ×2 | p18 |
| HERO CARD | hero card | 2 | 135×96 | Conflux Hero ×2 | p18 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Inferno Town Board; Inferno Town Board Tiles (no count printed) | p19 |
| MAP TILE | map tile | 12 | 113,5×109 | Conflux Starting Tile (S5) [caption says S5; tile shows S8]; Conflux Far Tile (F22); Conflux Far Tile (F23); Conflux Far Tile (F24); Elemental Near Fire (N14); Elemental Near Fire (N15); Elemental Near Water (N16); Elemental Near Water (N17); Elemental Near Air (N18); Elemental Near Air (N19); Elemental Near Earth (N20); Elemental Near Earth (N21) | pp20-21 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Conflux Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p21 |
| BOOK | book | 1 | 198×280 | Conflux Mission Book | p22 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p22 |
| MINIATURES | plastic model | 10 | - | Conflux Hero Miniature (A); Conflux Hero Miniature (B); Sprite Miniature; Storm Elemental Miniature; Ice Elemental Miniature; Energy Elemental Miniature; Magma Elemental Miniature; Magic Elemental Miniature; Phoenix Miniature; Conflux Town Miniature | p23 |

### Cove expansion  (`cove`)

Source: `HoMM-Cove-Content-Guide_EN.pdf` (24 pages, v1.0 ENG) · release wave 2 · Pavel's box: **B2**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 6 | 63×88 | Interference ×3; Offense; Wisdom; Tactics | p3 |
| ARTIFACT CARD | card | 6 | 63×88 | Plate of Dying Light; Shaman’s Puppet; Shield of Naval Glory; Royal Armor of Nix; Trident of Dominion; Crown of the Five Seas | p4 |
| NEUTRAL UNIT | card | 7 | 63×88 | Oceanids; Seamen; Sea Dogs; Ayssids; Sorceresses; Nix; Haspids | p5 |
| SPECIALTY CARD | card | 12 | 63×88 | Cassiopeia - Oceanids I; Cassiopeia - Oceanids IV; Cassiopeia - Oceanids VI; Jeremy - Cannon I; Jeremy - Cannon IV; Jeremy - Cannon VI; Casmetra - Sorceresses I; Casmetra - Sorceresses IV; Casmetra - Sorceresses VI; Zilare - Forgetfulness I; Zilare - Forgetfulness IV; Zilare - Forgetfulness VI | pp6-7 |
| SPELL CARD | card | 6 | 63×88 | Water Walk ×2; Clone ×2; Magic Arrow ×2 | p7 |
| UNIT CARD (double-sided) | card | 7 | 63×88 | Cove - Oceanids; Cove - Seamen; Cove - Sea Dogs; Cove - Ayssids; Cove - Sorceresses; Cove - Nix; Cove - Haspids | p8 |
| ASTROLOGERS PROCLAIM | card | 3 | 88×63 | Wind; Whirlpool; Pirates | p9 |
| STATISTICS CARD | card | 7 | 63×88 | Attack ×3; Defense ×2; Knowledge ×2 | p10 |
| WAR MACHINES | card | 4 | 63×88 | Cannon ×4 | p10 |
| SPELL BOOK TOKEN | cardboard token | 1 | 21×23 | Spell Book Cove | p11 |
| BUILD TOKEN | cardboard token | 1 | 20×20 | Build Cove | p11 |
| POPULATION TOKEN | cardboard token | 1 | 20×20 | Population Cove | p12 |
| GOLD TOKEN | cardboard token | 18 | 20×20 | Gold 1 ×6; Gold 3 ×6; Gold 10 ×6 | p12 |
| BUILDING MATERIALS | cardboard token | 14 | 20×20 | Building Material 1 ×6; Building Material 3 ×8 | p13 |
| VALUABLES | cardboard token | 9 | 20×20 | Valuable 1 ×6; Valuable 3 ×3 | p13 |
| DAMAGE TOKEN | cardboard token | 8 | 20×20 | Damage 1/2 ×4; Damage 3/5 ×4 | p14 |
| MOVEMENT TOKEN | cardboard token | 6 | 22,5×22,5 | Movement ×6 | p14 |
| MORALE TOKEN | cardboard token | 1 | 35×27,5 | Morale | p15 |
| TIME TOKEN | cardboard token | 14 | 20×20 | Time ×14 | p15 |
| WEAKNESS TOKEN | cardboard token | 6 | 20×20 | Weakness ×6 | p16 |
| CLONE TOKEN | cardboard token | 4 | - | Clone size: 20 mm ×2; Clone size: 41 mm ×2 | p16 |
| WHIRLPOOL TOKEN | cardboard token | 3 | 37,8×43,6 | Whirpool Token (+1); Whirpool Token (0); Whirpool Token (-1) | p17 |
| HERO CARD | hero card | 2 | 135×96 | Cove Hero ×2 | p17 |
| TOWN BOARD + TILES | town board + building tiles | 1 | 192×140 | Cove Town Board; Cove Town Board Tiles (no count printed) | p18 |
| MAP TILE | map tile | 12 | 113,5×109 | Cove Starting Tile (S9); Cove Far Tile (F25); Cove Far Tile (F26); Cove Far Tile (F27); Elemental Near Fire (N22); Sea Near (W1); Sea Near (W2); Sea Near (W3); Sea Near (W4); Sea Near (W5); Sea Near (W6); Sea Center (W7) | pp19-20 |
| ACRYLIC CUBES | cube | 30 | 8×8×8 | Cove Acrylic Cubes ×20; Neutral Acrylic Cubes ×10 | p21 |
| HOTA INSERT LEAFLET | leaflet | 1 | 441×210 | Hota insert leaflet | p21 |
| BOOK | book | 1 | 198×280 | Cove Mission Book | p22 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p22 |
| MINIATURES | plastic model | 10 | - | Cove Hero Miniature (A); Cove Hero Miniature (B); Oceanid Miniature; Seaman Miniature; Sea Dog Miniature; Ayssid Miniature; Sorceress Miniature; Nix Miniature; Haspid Miniature; Cove Town Miniature | p23 |

### Naval Battles expansion  (`naval-battles`)

Source: `HoMM-Naval-Battles-Content-Guide_EN.pdf` (10 pages, v1.0 ENG) · release wave 2 · Pavel's box: **not confirmed as owned**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| CREATURE BANK CARD | card | 50 | 63×88 | Familiars ×4; Skeletons; Zombies; Wraiths ×5; Vampires; Dragon Flies ×5; Medusas ×4; Dwarves ×4; Griffins ×5; Water Elementals ×4; Gold Golems ×2; Diamond Golems ×2; Nagas ×4; Cyclopes ×4; Black Dragons; Gold Dragons; Crystal Dragons; Faerie Dragons | pp3-4 |
| EMPOWERED ABILITIES CARD | card | 32 | 63×88 | Offense; Armorer; Sorcery; Mysticism; Resistance; Estates; Luck; Intelligence; Archery; Leadership; Logistics; Tactics; Diplomacy; Wisdom; Necromancy; Pathfinding; Scouting; Fire Magic; Earth Magic; Air Magic; Water Magic; Artillery; First Aid; Eagle Eye; Learning; Scholar; Ballistics; Interference; Basic Fire Magic; Basic Earth Magic; Basic Air Magic; Basic Water Magic | pp4-6 |
| COMBAT BOARDS | board | 1 | 290×580 | Combat Boards | p7 |
| BOOK | book | 1 | 198×280 | Mission Book | p7 |
| LOCATION TILE | location tile | 24 | 37,8×43,6 | Imp Cache ×2; Crypt ×2; Shipwreck ×2; Dragon Fly Hive ×2; Medusa Stores ×2; Dwarven Treasury ×2; Griffin Conservatory ×2; Derelict Ship ×2; Pyramid ×2; Naga Bank ×2; Cyclops Stockpile ×2; Dragon Utopia ×2 | p8 |
| TOKENS | cardboard token | 19 | 20×20 | Empowered ×10; HP 1 ×2; Initiative 2 ×3; Attack ×2; Defense ×2 | p9 |
| DICE | die | 4 | 16×16×16 | Attack Dice (D6) ×4 | p9 |

### Second-campaign Stretch Goals - Regular (Additional Content)  (`sg-regular`)

Source: `HoMM-SG-Regular-Content-Guide_EN.pdf` (32 pages, v1.0 ENG) · release wave 2 · Pavel's box: **B2**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| ABILITY CARD | card | 25 | 63×88 | Offense; Armorer; Sorcery; Mysticism; Resistance; Luck; Intelligence; Archery; Leadership; Diplomacy; Necromancy; Scholar; Ballistics; Eagle Eye; Learning; Artillery ×2; First Aid; Pathfinding; Scouting; Fire Magic ×2; Earth Magic; Air Magic; Water Magic | pp3-4 |
| SPELL CARD | card | 21 | 63×88 | Land Mine ×2; Force Field ×2; Sacrifice ×2; Air Shield ×2; Protection from Air ×2; Protection from Earth ×2; Protection from Fire ×2; Protection from Water ×2; Berserk; Magic Arrow ×4 | p5 |
| ARTIFACT CARD | card | 9 | 63×88 | Skull Helmet; Necklace of Swiftness; Eversmoking Ring of Sulfur; Necklace of Dragonteeth; Pendant of Courage; Pendant of Negativity; Celestial Necklace of Bliss; Lion’s Shield of Courage; Sandals of the Saint | p6 |
| NEUTRAL UNIT | card | 13 | 63×88 | Leprechaun; Air Elemental ×2; Satyrs; Fangarm; Steel Golems; Sharpshooters; Water Elemental ×2; Fire Elemental ×2; Earth Elemental ×2 | p7 |
| UNIT CARD (double-sided) | card | 1 | 63×88 | Manticores | p8 |
| SPECIALTY CARD | card | 72 | 63×88 | Tarnum - Offense I; Tarnum - Offense IV; Tarnum - Offense VI; Dessa - Logistics I; Dessa - Logistics IV; Dessa - Logistics VI; Ciele - Magic Arrow I; Ciele - Magic Arrow IV; Ciele - Magic Arrow VI; Pasis - Elementals I; Pasis - Elementals IV; Pasis - Elementals VI; Valeska - Marksmen I; Valeska - Marksmen IV; Valeska - Marksmen VI; Ingham - Zealots I; Ingham - Zealots IV; Ingham - Zealots VI; Moandor - Liches I; Moandor - Liches IV; Moandor - Liches VI; Septienna - Death Ripple I; Septienna - Death Ripple IV; Septienna - Death Ripple VI; Lorelei - Harpies I; Lorelei - Harpies IV; Lorelei - Harpies VI; Sephinroth - Valuables I; Sephinroth - Valuables IV; Sephinroth - Valuables VI; Torosar - Ballista I; Torosar - Ballista IV; Torosar - Ballista VI; Cyra - Haste I; Cyra - Haste IV; Cyra - Haste VI; Ivor - Elves I; Ivor - Elves IV; Ivor - Elves VI; Melodia - Fortune I; Melodia - Fortune IV; Melodia - Fortune VI; Gerwulf - Ballista I; Gerwulf - Ballista IV; Gerwulf - Ballista VI; Merist - Stone Skin I; Merist - Stone Skin IV; Merist - Stone Skin VI; Octavia - Gold I; Octavia - Gold IV; Octavia - Gold VI; Ash - Bloodlust I; Ash - Bloodlust IV; Ash - Bloodlust VI; Miriam - Scouting I; Miriam - Scouting IV; Miriam - Scouting VI; Astra - Cure I; Astra - Cure IV; Astra - Cure VI; Tarnum - Ballista I; Tarnum - Ballista IV; Tarnum - Ballista VI; Tarnum - Sharpshooters I; Tarnum - Sharpshooters IV; Tarnum - Sharpshooters VI; Tarnum - Basilisks I; Tarnum - Basilisks IV; Tarnum - Basilisks VI; Tarnum - Dragons I; Tarnum - Dragons IV; Tarnum - Dragons VI | pp8-13 |
| ASTROLOGERS PROCLAIM | card | 8 | 88×63 | Disruption; Sanctuary; Destruction; Wandering Merchant; Plastic Tray; Rulebook; Multilingual Bron; Restart | p14 |
| PANDORA CARD | card | 20 | 63×88 | Pandora Box ×20 | pp15-16 |
| RANDOM TOWN CARD | card | 10 | 63×88 | Castle; Necropolis; Dungeon; Rampart; Fortress; Tower; Inferno; Stronghold; Conflux; Cove | p17 |
| WAR MACHINES | card | 18 | 63×88 | Catapult ×6; Ballista ×6; First Aid Tent ×2; Ammo Cart ×2; Cannon ×2 | p18 |
| LANDMINE TOKEN | cardboard token | 12 | 41×41 | Landmine (A) ×6; Landmine (B) ×6 | p19 |
| FORCE FIELD TOKEN | cardboard token | 4 | 41×41 | Force field ×4 | p19 |
| TIME TOKEN | cardboard token | 5 | 20×20 | Time ×5 | p20 |
| WEAKNESS TOKEN | cardboard token | 5 | 20×20 | Weakness ×5 | p20 |
| ATTACK TOKEN | cardboard token | 5 | 20×20 | Attack ×5 | p21 |
| HERO CARD | hero card | 12 | 135×96 | SG Stronghold Hero; SG Conflux Hero; SG Castle Hero ×2; SG Necropolis Hero; SG Dungeon Hero; SG Tower Hero; SG Rampart Hero; SG Fortress Hero ×2; SG Inferno Hero; SG Cove Hero | pp21-24 |
| MAP TILE | map tile | 15 | 113,5×109 | Stretch Goals Near Tile (#F11); Stretch Goals Near Tile (#F12); Stretch Goals Near Tile (#F13); Sea Near Tile (#N8); Sea Near Tile (#N9); Sea Near Tile (#N10); Sea Near Tile (#N11); Sea Center Tile (#C4); Sea Center Tile (#C5); Subterrain Near (#N4); Subterrain Near (#N5); Subterrain Near (#N6); Subterrain Near (#N7); Subterrain Center (#C2); Subterrain Center (#C3) | pp24-26 |
| COMBAT BOARD | board | 1 | 290×580 | Combat Board | p26 |
| BOOK | book | 1 | 198×280 | Stronghold Mission Book | p27 |
| PLAYER’S AID | player's aid | 1 | 148×210 | Player’s Aid | p27 |
| HOTA INSERT LEAFLET | leaflet | 1 | 441×210 | Hota insert leaflet | p28 |
| LOCATION LEAFLET | leaflet | 1 | 198×280 | Location leaflet | p28 |
| UNIT LEAFLET | leaflet | 7 | 280×198 | Castle Unit leaflet; Necropolis Unit leaflet; Dungeon Unit leaflet; Rampart Unit leaflet; Fortress Unit leaflet; Inferno Unit leaflet; Tower Unit leaflet | pp29-30 |
| MINIATURES | plastic model | 67 (captions add to 69) | - | Hero Miniature; Subterranean ×4; Negative Morale ×5; Windmill ×4; Monolith one way (entry) ×3; Monolith one way (exit) ×3; Monolith Two way ×6; Obelisk ×4; Learning Stone ×4; Witch hut ×3; Wound Tokens 1/2 ×6; Wound Tokens 3/5 ×4; Paralyze/Defense Tokens ×8; Retaliation Tokens ×14 | p31 |

### Second-campaign Stretch Goals - Crystal (miniatures)  (`sg-crystal`)

Source: `HoMM-SG-Crystal-Content-Guide_EN.pdf` (5 pages, v1.0 ENG) · release wave 2 · Pavel's box: **B2**

| Component (heading as printed) | Type | Count | Size (mm) | Items listed under the heading | Page |
|---|---|---:|---|---|---|
| MINIATURES | plastic model | 34 | - | Balista Miniature ×2; First Aid Tent Miniature ×2; Catapult Miniature ×2; Ammo Cart Miniature ×2; Cannon Miniature ×2; Ship Miniature 1 ×5; Ship Miniature 2 ×5; Air Elemental Miniature ×2; Water Elemental Miniature ×2; Fire Elemental Miniature ×2; Earth Elemental Miniature ×2; Temple of the Sea Miniature; Random City Miniature; Satyr Miniature; Leprechaun Miniature; Fangarm Miniature; Steel Golem Miniature | pp3-4 |

## 5. Map-tile registry

All 107 large map tiles of the nine products that contain tiles, by the ID printed on the tile face. IDs are what scenario setups refer to ("Place S1, N1 ..."), so the app needs this table to tell the player which pile a tile comes from.

* **Shape and backs** (Rulebook p18): a tile is a cluster of 7 hexagonal fields. The back shows the tile type as a Roman-numeral range: Starting **I**, Far **II-III**, Near **IV-V**, Center **VI-VII**. Sea and Subterranean tiles have their own backs (Cove guide p20, Stronghold guide p21, SG Regular guide pp24-26).
* **"#" prefix.** Tiles from the two Stretch Goals sets carry a "#" in front of the ID (for example #F4). No official text explains the sign; it simply keeps the Stretch Goals numbering apart from the retail numbering (F4 and #F4 are different tiles).
* **Elemental tiles** (Conflux N14-N21) are Near tiles with an element (Fire, Water, Air, Earth - two each; Conflux guide pp20-21, Conflux Mission Book p4).
* Size of every tile: 113.5 x 109 mm (as printed in all guides).

| Product | Box | Kind (back group as captioned) | Back | Tile IDs | Count | Guide page | Note |
|---|---|---|---|---|---:|---|---|
| `core` | B1 | Starting | I | Castle: S3; Dungeon: S2; Necropolis: S1 | 3 | pp30-31 |  |
| `core` | B1 | Near | IV-V | Castle: N3, N6; Dungeon: N2, N5; Necropolis: N1, N4 | 6 | p31 |  |
| `core` | B1 | Far | II-III | Castle: F9, F6, F3; Dungeon: F2, F8, F5; Necropolis: F1, F4, F7 | 9 | pp31-32 |  |
| `core` | B1 | Center | VI-VII | C1, C2 | 2 | p32 |  |
| `tower-sg` | B1 | Starting | I | Tower: #S1 | 1 | p22 |  |
| `tower-sg` | B1 | Near | IV-V | Tower: #N1, #N2; Stretch Goals: #N3 | 3 | p22 |  |
| `tower-sg` | B1 | Far | II-III | Tower: #F1, #F2, #F3; Stretch Goals: #F4, #F5, #F6, #F8, #F9, #F7, #F10 | 10 | pp22-23 |  |
| `tower-sg` | B1 | Center | VI-VII | Tower: #C1 | 1 | p23 |  |
| `rampart` | B1 | Starting | I | Rampart: S4 | 1 | p16 |  |
| `rampart` | B1 | Near | IV-V | Rampart: N7, N8 | 2 | p16 |  |
| `rampart` | B1 | Far | II-III | Rampart: F10, F11, F12 | 3 | p16 |  |
| `rampart` | B1 | Center | VI-VII | Rampart: C3 | 1 | p17 |  |
| `fortress` | B1 | Starting | I | Fortress: S5 | 1 | p17 |  |
| `fortress` | B1 | Near | IV-V | Fortress: N9, N10 | 2 | p17 |  |
| `fortress` | B1 | Far | II-III | Fortress: F13, F14, F15 | 3 | p17 |  |
| `fortress` | B1 | Center | VI-VII | Fortress: C4 | 1 | p18 |  |
| `inferno` | B1 | Starting | I | Inferno: S6 | 1 | p17 |  |
| `inferno` | B1 | Near | IV-V | Inferno: N11, N12 | 2 | p17 |  |
| `inferno` | B1 | Far | II-III | Inferno: F16, F17, F18 | 3 | p17 | captions print F13, F14, F15; the tiles themselves show F16, F17, F18 |
| `inferno` | B1 | Center | VI-VII | Inferno: C5 | 1 | p18 |  |
| `stronghold` | B2 | Starting | I | Stronghold: S7 | 1 | p20 |  |
| `stronghold` | B2 | Far | II-III | Stronghold: F19, F20, F21 | 3 | p20 |  |
| `stronghold` | B2 | Near | IV-V | Stronghold: N13 | 1 | p20 |  |
| `stronghold` | B2 | Subterranean Near | subterranean (own back) | U1, U2, U3, U4, U5, U6 | 6 | p21 |  |
| `stronghold` | B2 | Subterranean Center | subterranean (own back) | U7 | 1 | p21 |  |
| `conflux` | B2 | Starting | I | Conflux: S8 | 1 | p20 | captions print S5; the tiles themselves show S8 |
| `conflux` | B2 | Far | II-III | Conflux: F22, F23, F24 | 3 | p20 |  |
| `conflux` | B2 | Near | IV-V | Elemental Near Fire: N14, N15; Elemental Near Water: N16, N17; Elemental Near Air: N18, N19; Elemental Near Earth: N20, N21 | 8 | pp20-21 |  |
| `cove` | B2 | Starting | I | Cove: S9 | 1 | p19 |  |
| `cove` | B2 | Far | II-III | Cove: F25, F26, F27 | 3 | p19 |  |
| `cove` | B2 | Near | IV-V | Cove: N22 | 1 | p19 | captioned 'Elemental Near Fire' in the guide; the picture shows an ordinary Near tile |
| `cove` | B2 | Sea Near | sea (own back) | W1, W2, W3, W4, W5, W6 | 6 | p20 |  |
| `cove` | B2 | Sea Center | sea (own back) | W7 | 1 | p20 |  |
| `sg-regular` | B2 | Far | II-III | Stretch Goals: #F11, #F12, #F13 | 3 | p24 | captioned 'Near' in the guide; back and ID say Far |
| `sg-regular` | B2 | Sea Near | sea (own back) | #N8, #N9, #N10, #N11 | 4 | pp24-25 |  |
| `sg-regular` | B2 | Sea Center | sea (own back) | #C4, #C5 | 2 | p25 |  |
| `sg-regular` | B2 | Subterranean Near | subterranean (own back) | #N4, #N5, #N6, #N7 | 4 | p25 | captioned 'Subterrain' in the guide |
| `sg-regular` | B2 | Subterranean Center | subterranean (own back) | #C2, #C3 | 2 | p26 | captioned 'Subterrain' in the guide |
| **Total** | | | | | **107** | | |

Known problems with tile IDs in the guides (details in section 8): the Inferno guide captions its three Far tiles F13-F15 although the tiles themselves read F16-F18; the Conflux guide captions its Starting tile S5 although the tile reads S8; the SG Regular guide captions #F11-#F13 as "Near" tiles. The registry above uses the ID printed on the tile.

Naval Battles adds 24 small **Creature Bank location tiles** (37.8 x 43.6 mm, guide p8) which are placed on map fields; they are not map tiles and have no ID. Twelve names, two copies each: Imp Cache, Crypt, Shipwreck, Dragon Fly Hive, Medusa Stores, Dwarven Treasury (back II-III) and Griffin Conservatory, Derelict Ship, Pyramid, Naga Bank, Cyclops Stockpile, Dragon Utopia (back IV-V).

## 6. Trays (plastic inserts)

The official Trays Guides show five moulded miniature trays and print a code for every cavity; the 132 coded cavities are in `data/trays.json` and tabulated in `BOX-MAPPING.md` (sections 3.3 and 4).

| Tray (our id) | Guide, page | Coded cavities | Holds |
|---|---|---:|---|
| `B1-TM1` | Box 1 Trays Guide p1 | 42 | 27 small units and the 12 hero models of Castle, Dungeon, Necropolis, Tower, Rampart, Fortress; neutral Rogues, Sharpshooters, Enchanters; uncoded cavities with small red, yellow and black pieces |
| `B1-TM2` | Box 1 Trays Guide p2, upper picture | 16 | large models: Griffins, Champions, Manticores, Black Dragon, Dread Knights, Ghost Dragons, Titans, Unicorns, Gold Dragons, Basilisks, Gorgons, Wyverns, Hydras, Crystal Dragons, Azure Dragon, Rust Dragons |
| `B1-TM3` | Box 1 Trays Guide p2, lower picture | 28 | the 7 Inferno units and 2 heroes; 7 town models (Castle, Dungeon, Necropolis, Tower, Rampart, Fortress, Inferno) and the Dragon Utopia; Archangels, Pegasi; 9 neutral units; uncoded cavities with small yellow pieces |
| `B2-T1` | Box 2 Trays Guide p1 | 28 | 14 small units and 5 hero models of Stronghold, Conflux, Cove; First Aid Tent, Ammo Cart; 7 second-wave neutral units; uncoded cavities with map-element models and ships |
| `B2-T2` | Box 2 Trays Guide p2 | 18 | 7 large units (Wolf Raiders, Thunderbirds, Behemoths, Phoenixes, Ayssids, Nix, Haspids); Stronghold Hero II; 3 town models; Ballista, Catapult, Cannon; Fangarm, Tarnum hero, Random Town, Temple of the Sea; a cavity marked '*' for a campaign-follower gift miniature |

* **Code scheme** (printed): a letter for the faction or group (C Castle, D Dungeon, N Necropolis, T Tower, R Rampart, F Fortress, I Inferno, U neutral and first-wave Stretch Goals, S Stronghold, X Conflux, V Cove, W War Machines, G second-wave Stretch Goals) and a number: 1-7 the seven units in level order, 8 and 9 the two hero models, 10 the town model.
* **Model colours** seen in the tray pictures (our observation): Castle blue, Dungeon purple, Necropolis grey, Tower white, Rampart light green, Fortress dark green, Inferno red, neutral yellow.
* **Publisher slips**: the Box 1 guide p2 draws a cavity T10 (the Tower town model) but its legend has no T10 line; the F1 "Gnolls" legend line is printed twice on p1 (`REVIEW.md` D-13).
* The guides say **which model goes into which cavity**, not how trays are stacked in the box and not where cards, tiles and tokens go. Those answers come only from Pavel's own records.

## 7. Box contents lists checked against the guides

Pavel's two boxes print a contents list. `BOX-MAPPING.md` section 8 compares both lists line by line with the sums of the Content Guides. Summary:

| Box | Result | Lines that agree | Lines that do not |
|---|---|---|---|
| B1 "All of Erathia in one place!" | every countable line agrees | 661 cards (641 + 20 AI cards), 260 tokens (with the 11 Battlefield pieces), 220 cubes, 8 dice, 56 map tiles (7 / 28 / 15 / 6 by back), 14 Hero cards, 7 Town boards, 8 town models, 14 hero models, 90 plastic tokens, 10 map elements | none; but the 21 Castle / Dungeon / Necropolis unit models are pictured in **no** Content Guide (the Core guide p36 shows only the 6 hero models), so "64 unit models" can only be checked against the Trays Guide |
| B2 "Even more of Erathia in the second box!" | most lines agree | 405 cards, 51 map tiles, 90 cubes, 18 Hero cards, 3 Town boards, 5 town models, 7 hero models, 53 unit and machine models, 32 plastic tokens, 31 map elements, 1 Combat board | tokens: the box prints 322, the guides add up to 304 (Stronghold 101 + Conflux 86 + Cove 86 + SG Regular 31); unit leaflets 10 vs 7; Player's Aids 5 vs 4; "20 Plastic Markers" matches no guide line; the Introduction Scenario booklet is in no guide; the HotA leaflet appears in two guides |

These differences are documentation questions (the guides and the box print disagree with each other); the audit of 2026-08-29 declared both boxes complete.

## 8. Slips in the Content Guides

Nine captions or totals in the guides contradict the picture next to them. They matter for the app because tile IDs and counts come from these pages. The same list is in `components.json` -> `publisher_caption_issues`; `REVIEW.md` Part B gives them finding ids (D-01 ... D-09).

| Ref | Guide, page | What is printed | Assessment | Evidence |
|---|---|---|---|---|
| `CG-RAMPART-P7` | `rampart` p7 | 'Rampart - Centaurs' has no count; 'Rampart - Elves (×2)'; header IN TOTAL: 7 | Seven different unit cards are pictured; the header 7 is reached only because Centaurs has no count and Elves is printed as ×2. Most likely one copy of each (7 cards). | text layer p7; page picture |
| `CG-INFERNO-P20` | `inferno` p20 | MINIATURES header 'IN TOTAL: 9' | Ten miniatures are pictured and captioned ×1 each (2 heroes, 7 units, 1 town). The Big Box 1 content list needs 8 town models, which only works when the Inferno town model is counted. Header should read 10. | page picture p20 (viewed); Trays Guide code I10 |
| `CG-INFERNO-P17` | `inferno` p17 | captions 'Inferno Far Tile (F13)', '(F14)', '(F15)' | The tile faces in the same pictures are marked F16, F17 and F18. F13-F15 are the Fortress Far tiles. Use the ID printed on the tile. | thumbnails inferno p17 (viewed, IDs legible on the tile art); Fortress guide p17 |
| `CG-CONFLUX-P20` | `conflux` p20 | caption 'Conflux Starting Tile (S5)' | The pictured tile is marked S8. S5 is the Fortress starting tile. | thumbnail conflux p20 (viewed) |
| `CG-CONFLUX-P19` | `conflux` p19 | captions 'Inferno Town Board (×1)' and 'Inferno Town Board Tiles' | Copy-paste slip: the page shows the Conflux town board and tiles. | page picture p19 (viewed) |
| `CG-COVE-P19` | `cove` p19 | caption 'Elemental Near Fire (N22)' | The pictured tile N22 is an ordinary green Near tile (back IV-V); the 'Elemental Near Fire' wording comes from the Conflux guide. | thumbnail cove p19 (viewed) |
| `CG-SGREG-P24` | `sg-regular` p24 | captions 'Stretch Goals Near Tile (#F11)', '(#F12)', '(#F13)' | These three tiles have the II-III back and F-numbers, i.e. they are Far tiles; 'Near' is a caption slip. | thumbnails sg-regular p24 (viewed: back 'II-III', face '#F11') |
| `CG-SGREG-P27` | `sg-regular` p27 | BOOK section shows and names the 'Stronghold Mission Book' | The Regular Stretch Goals set belongs to the 'Additional Content' Mission Book; picture and caption were reused from the Stronghold guide. | thumbnail sg-regular p27 (viewed: cover reads STRONGHOLD MISSION BOOK) |
| `CG-SGREG-P31` | `sg-regular` p31 | MINIATURES header 'IN TOTAL: 67' | The captions add up to 69 (1+4+5+4+3+3+6+4+4+3+6+4+8+14). The itemised numbers agree with the Big Box 2 content list (31 map elements, 32 plastic tokens), so the header is the doubtful figure. | page picture p31 (viewed); Box 2 printed contents |

Corrections applied to the data while parsing (all recorded in `components.json` -> `corrections`):

* `tower-sg` p22, MAP TILE: caption 'Tower Starting Tile (#S1' lacks the closing bracket in print; bracket added (evidence: text layer).
* `stronghold` p20, MAP TILE: caption 'Stronghold Far Tile (F19' lacks the closing bracket in print; bracket added (evidence: text layer).
* `naval-battles` p9, TOKENS: 'REVERSE Stack (×9)' is the shared back of the HP/Initiative/Attack/Defense tokens (2+3+2+2 = 9), not a tenth token type; total 10 Empowered + 9 Stack = 19 as printed (evidence: page picture p9 (viewed) + arithmetic).

Further slips noticed while reading (spelling as printed): "Pit Lor" for Pit Lord, "Earh" Elemental, "Whirpool", "Balista", "Cyclop", "lazur" as a colour name, "Champion" / "Skeleton" in captions where the cards read "Champions" / "Skeletons", "Lord Haart - Estates Iness" for the level I Specialty card. The app uses the name printed on the component, not the caption.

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
