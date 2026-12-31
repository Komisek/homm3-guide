# Czech translation guide

Texts that come from `analysis/data` (scenarios, FAQ, tutorial, unit abilities) are English. Their Czech versions live
in `content/cs/<scope>.txt`. A text without a translation is shown in English, so a partial file is fine.

## File format

An English line exactly as in the data, then its Czech version after `~ `. Lines with `#` are comments.

```
# mb-core/monks-retreat win 1
Capture the enemy Town.
~ Dobuďte soupeřovo město.
```

Nobody has to type the English lines. `tools/cs_todo.py` numbers the texts of a scope and writes the file:

```
python3 tools/cs_todo.py                        # how much is open, per scope
python3 tools/cs_todo.py mb-core                # the open texts of one scope, each with its number
python3 tools/cs_todo.py --fill mb-core FILE    # takes lines "NUMBER ~ Czech text" into content/cs/mb-core.txt
python3 tools/cs_todo.py --check mb-core        # unknown lines, different numbers, open texts
python3 tools/cs_todo.py --all mb-core          # everything with its Czech version, for proofreading
```

A line that is filled in again replaces the older version. `content/cs/common.txt` holds the texts that occur in more than
one scope. After a change run `python3 tools/build_content.py`.

Never change the English line: it is the key. One English text has one Czech version everywhere in the app.

## Style

* Short, plain sentences. Address the players politely in the plural (vykání): *Položte*, *Smíte*, *Získáte*.
* Say what to do, in the order in which it happens. Split long sentences. Leave nothing out and add nothing.
* **Never invent a rule, a number or an official Czech name.** Keep every number and every ID (F16, #S1, C1, N5) as it is.
  Digits stay digits. Do not turn "two" into something without a number.
* Czech quotation marks „ “, a real minus is not needed (`-1` is fine), `2 ×` or `2 x` as in the English line.
* Heroes and characters: avoid pronouns and verb forms that guess a gender where the text does not say it
  (*hrdina Mutare*, *armáda hrdiny Isra*). Names stay in the nominative after a noun: *hrdina Tarnum*, *scénář Homecoming*.
* Titles of scenarios and of story sections, names of cards, artifacts, spells, abilities, Heroes and expansions stay
  English. Exceptions are the official Czech words below. Write a noun before an English name when it helps with
  declension: *karta Curse*, *jednotka Phoenixes*, *dílek Rampart*.
* Remarks such as "not stated in the book" become *kniha to neuvádí*.
* Lists of armies keep their order and numbers: *2 x tlupa jednotky Vampires (upíři)* is not needed, *2 x tlupa upírů* is
  fine for the 21 units with an official Czech name, *2 x tlupa jednotky Pikemen* for all others.
* Ordinals: *3. kolo*, *na začátku 3. kola*, *ve 3. kole*. Never write a number as a word when the English line has a digit.

## Official Czech words

Take them from `analysis/data/glossary.json` (checked against the Czech Rulebook). The most important ones:

| English | Czech |
|---|---|
| Combat / Combat round | souboj / klání |
| round, turn | kolo, tah |
| Resource round / Astrologers' round | Výrobní kolo / Hvězdářské kolo |
| Astrologers Proclaim card | hvězdářská vyhláška |
| Main Hero, Secondary Hero | hlavní hrdina, sekundární hrdina |
| Enemy Hero, AI Hero | nepřátelský hrdina, hrdina AI |
| Hero of Might / of Magic | hrdina síly / hrdina magie |
| Few / Pack | hrstka / tlupa: *hrstka jednotky Marksmen*, *tlupa jednotky Vampires* |
| Recruit / Reinforce | naverbovat / posílit |
| Recruitment cost, Reinforcement cost | cena naverbování, cena posílení |
| Neutral Unit, Neutral Army | neutrální jednotka, neutrální armáda |
| Bronze, Silver, Gold, Azure (tier) | bronzový, stříbrný, zlatý, azurový (stupeň) |
| Bronze Dwelling, Silver Dwelling, Gold Dwelling | bronzový, stříbrný, zlatý příbytek |
| City Hall, Citadel, Mage Guild | Radnice, Citadela, Cech mágů |
| Search (2) the Artifact deck | Nahlédněte (2) do balíčku artefaktů |
| Remove a card / discard | vyřadit kartu / odhodit |
| draw | dobrat, vzít |
| Ability, Artifact, Spell, Specialty, Statistic card | karta dovednosti, artefaktu, kouzla, zaměření, základní karta |
| deck of Might and Magic | balíček síly a magie |
| hand limit, discard pile | limit karet v ruce, odhazovací hromádka |
| Expert effect | pokročilý efekt |
| Movement Point(s), MP | bod(y) pohybu |
| Positive / Negative Morale | pozitivní / negativní morálka |
| Starting, Far, Near, Center tile | startovní, daleký, blízký, středový dílek |
| face down / face up | lícem dolů / lícem nahoru |
| discover a tile, place a tile | objevit dílek, umístit dílek |
| field | políčko; space on the Combat board: pole |
| flag a field, faction cube, black cube | obsadit políčko, kostička frakce, černá kostička |
| Town, Settlement, Mine, Obelisk, Grail | město, Osada, důl, Obelisk, Grál |
| Trading Post, Dragon Utopia, Sanctuary | Tržiště, Dračí utopie, Kostel |
| Gold, Building Materials, Valuables | zlato (*5 zlatých*), stavební materiály, cennosti |
| income, starting resources | příjem, startovní suroviny |
| Attack die, Resource die, Treasure die | kostka útoku, kostka surovin, kostka pokladu |
| Ground, Flying, Ranged unit | pozemní, létající, střílející jednotka |
| Attack, Defense, HP, Initiative | útok, obrana, HP, iniciativa |
| Retaliation, Paralysis, combat penalty | odvetný útok, ochromení, bojový postih |
| Wall, Gate, Arrow Tower, siege | hradba, brána, střílna, obléhání |
| surrender / retreat | vzdát se / ustoupit |
| Quick Combat | Rychlý souboj |
| level, Experience | úroveň, zkušenost |
| Easy, Normal, Hard, Impossible | Snadná, Normální, Obtížná, Nemožná |
| Castle, Dungeon, Necropolis | Hrad, Kobky, Nekropole |
| Tower, Rampart, Fortress, Inferno, Stronghold, Conflux, Cove | stay English |
| Mission Book, Rulebook, Player's Aid | Kniha misí, pravidla, přehledová karta |
| timed event, additional rule | časovaná událost, další pravidlo |
| Magic Arrow | Magický šíp |
| Wall card, Gate card, Arrow Tower card | karta hradeb, karta brány, karta střílny |
| AI card, AI deck, AI Spell deck | karta AI, balíček AI, balíček kouzel AI |
| Might / Magic / Skill (AI cards) | karty síly / magie / dovedností |
| enemy army, guards | nepřátelská armáda, stráže |
| starting deck, starting Ability | startovní balíček, startovní dovednost |
| Hero card, Hero model | karta hrdiny, figurka hrdiny |
| Resource Pool | zásoba surovin |
| Player Setup, AI setup | příprava hráče, příprava AI |
| Core Rulebook, Core Game Mission Book | pravidla základní hry, Kniha misí základní hry |
| p. 19 | s. 19 |

`content/wrong-terms.txt` lists words that come to mind first but are not the official ones, such as *zranění* for damage.
`tools/check_content.py` reports them.

Only the 21 units of Castle, Dungeon and Necropolis have official Czech names in the glossary (Skeletons = kostlivci,
Vampires = upíři, Black Dragons = černí draci ...). Use them, declined as needed. All other units stay English.
Words of the expansions without an official Czech name (War Machine, Spell Scroll, Monolith, Whirlpool, Creature Bank,
Subterranean Gate, Time token ...) stay English in the first mention. A short Czech explanation in brackets is welcome.
