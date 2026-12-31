# Content pipeline

The app shows no hand-written screens of rules. Everything it knows comes from generated JSON files:

```
analysis/data/*.json   facts (tiles, units, scenarios, page references ...), read-only input from phase 1
content/**/*.txt       our own texts, English and Czech
        │
        ▼   tools/build_content.py
app/src/main/assets/content/*.json   generated, committed
        │
        ▼   content-model (Kotlin)
app
```

The generated files are committed, so a clean checkout builds without Python. After a change in `content/` or
`analysis/data/` run:

```
./gradlew generateContent     # or: python3 tools/build_content.py
./gradlew checkContent        # or: python3 tools/check_content.py
```

Python 3.12 with its standard library is enough. The generator is deterministic: the same input gives the same bytes.
`manifest.json` carries a version made from all files; the app rebuilds its search index when that version changes.

**Never edit the generated files by hand.** The check fails when they do not match their sources.

## What stops the build

A broken input stops the generator with file and line: an unknown citation, a page that the document does not have, a link
to something that does not exist, an unknown product or tile type, a missing Czech line in an authored file, a Czech line
whose English original no longer exists.

`tools/check_content.py` then checks the result:

* the committed files are up to date;
* no private remarks, file paths or quotes from the working files got in;
* every English and Czech pair holds the same numbers. Reviewed exceptions are listed in `content/number-exceptions.txt`;
* all links lead somewhere;
* no Czech text uses a word of `content/wrong-terms.txt`, for which the official Czech Rulebook has another one;
* every unit, hero, town, tile, location, symbol, tray and part of the catalogue has a picture reference, every rectangle lies on an
  existing page of an official document, and every scenario with a printed map has a drawn one (see [pictures.md](pictures.md));
* the project holds no PDF, scan, photo or font. Screenshots of the app itself in `docs/screenshots` are the only pictures.

With `--against DIR… --run N` it also compares our texts with the plain text of the official books and lists runs of N or
more equal words. The books are not part of this repository, so this check only works on a machine that has them.

`tools/check_links.py` is separate, because it goes online. It asks the servers whether the linked documents still exist and have
the size and date of the registry. Run it by hand before a release; it sends nothing but the requests themselves.

## Authored files

A file holds records. A record starts with `=== id`, then header lines, an empty line and the body:

```
=== rules/combat/retaliation
title: Retaliation
title.cs: Odvetný útok
cites: RB30 AA4
related: rules/combat/attack
terms: retaliation

s A unit that is hit by an adjacent unit strikes back once per Combat round. @@ RB30
~ Jednotka zasažená sousední jednotkou ...
- Ranged attacks from a distance are not answered.
~ Na střelbu z dálky ...
```

(The example only shows the format.)

Body marks. Each English line is followed by its Czech version after `~ `.

| Mark | Meaning | Mark | Meaning |
|---|---|---|---|
| `s ` | summary, the short answer | `T ` | table (id from `content/tables.txt`) |
| `p ` | paragraph | `D ` | drawing of the app: the name of a diagram, or any id of a drawing (see [pictures.md](pictures.md)) |
| `- ` | bullet | `c CITE ` | what one official text says (rulings) |
| `1 `, `2 ` … | numbered step | `@ option [cites]` | one reading that a table can choose (rulings) |
| `# ` | subheading | `n ` | note |
| `! ` | caution | `# --` | comment, not shipped |
| `> ` | something that a player may do, see below | | |

A step or a bullet may start with a sign of the app: `1 [clock] Move the black cube ...`. The steps of a procedure then read like a picture of it. The names are those
of `GuideIcons`; a test knows them all.

An action names its sign, optionally the picture of its token, then the action, its price and its rule. The Czech line has the first two parts. Actions that follow each
other share one grid of tiles:

```
> [hammer cg-core/21/build-castle] Build one building | Build token, once per round | rules/town/build
~ Postavit jednu budovu | žeton výstavby, jednou za kolo
```

Header keys: `title`, `title.cs`, `cites`, `status`, `findings`, `terms`, `related`, `aliases`, `products`, `default`. Setup steps
also have the repeatable `take: component family | count or ? | English | Czech` and `modes`, the kinds of games with this step
(`standard`, `adventure`, `skirmish`; without it only standard games).

`@@ RB30 AA4` at the end of a line gives its sources. The code names the document (`content/sources.txt`), the number is the
page of the PDF. Examples: `RB30` Core Rulebook p. 30, `AA3` Astrologers Answer p. 3, `BF7` Battlefield p. 7.

| Status of an article | Meaning in the app |
|---|---|
| `official` | the official texts agree |
| `official-later-text` | a later official text clarifies or changes the older one |
| `official-conflict` | official texts differ; the article links to the ruling |
| `undefined` | the publisher does not define it |
| `scenario-slip` | an obvious slip in one scenario |
| `our-reading` | our own reading, marked as such |

| Files | Content |
|---|---|
| `rules/*.txt` | rule articles, one file per group |
| `rulings.txt` | open points: what each text says, the possible readings, the preselected one |
| `setup.txt`, `phrases.txt` | steps of the setup wizard and the sentences the engine fills in |
| `storage.txt` | the example storage profile, see below |
| `component-names.txt`, `tray-names.txt` | names of the headings in the Content Guides and of the tray groups, and the storage family they belong to; names of parts whose printed caption is wrong |
| `component-slips.txt` | what is wrong on a page of a Content Guide |
| `pictures/*` | where the pictures of the components are printed, maps of the scenarios, illustrations; described in [pictures.md](pictures.md) |
| `locations.txt`, `symbols.txt` | map locations and symbols |
| `products.txt`, `sources.txt`, `links.txt`, `groups.txt`, `tables.txt` | names and labels |
| `unit-abilities.txt` | abilities whose printed icons were identified with the Rulebook; what stays unreadable on the official pictures |
| `modules.txt` | what an expansion adds to the table when its rules are used |
| `scenario-extras.txt`, `tutorial-takes.txt` | facts from a scenario's text in a form the app can calculate with (levels, rounds, `start` for a different starting position); what the Introduction Scenario takes from the boxes |
| `combat-parts.txt` | what comes on the table only for a siege or for the Battlefield board |
| `scenario-parts.txt` | the parts that only one scenario needs, with their numbers; described in [pictures.md](pictures.md) |
| `aliases.txt`, `glossary-extra.txt` | other words for the search; expansion terms without a verified Czech form |
| `number-exceptions.txt`, `wrong-terms.txt` | lists for the checks: texts whose numbers may differ between the languages; Czech words to avoid |
| `slips.txt`, `en-fixes.txt` | known slips in scenarios; corrected or dropped English texts of the data |
| `cs/*.txt` | Czech texts for everything that comes from `analysis/data` |

### Storage profile

`content/storage.txt` describes one owner's two big boxes. Its records are:

| Record | Meaning |
|---|---|
| `box B1` | a box, with its products |
| `unit B1/TM1` | a tray, bag or layer of the box: `layer` counts from the top (0 = no layer), `confidence`, `state: sealed` or `unpunched`, `tray` for a tray with codes |
| `component dice` | a family of components in general: a name and how to recognise it, true for every collection |
| `family dice B1` | where this family lies in this box. `map` is the number of the entry in `box-mapping.json`; `inferred` names a unit whose record says that the contents are a conclusion |
| `put-away B1` | the packing order, from the bottom to the top |
| `gap 0` | an open point, by its number in `box-mapping.json` |

The build stops when a family has no general name, when an entry of `box-mapping.json` is missing, or when a part of a Content
Guide belongs to an unknown family.

### Names of components

The Content Guides exist only in English. `tools/h3g/parts.py` builds Czech names for parts whose words all have an official
Czech form, for example "Near Tile". Every other part keeps its printed name.

## Czech texts

* Authored records always have both languages.
* Texts from `analysis/data` are English. `content/cs/<scope>.txt` holds pairs of an English line and its Czech version.
  A text without a pair stays English in the app. See [translation-guide.md](translation-guide.md).
* Official Czech terms come only from `analysis/data/glossary.json` and the Czech Rulebook.

`python3 tools/cs_todo.py` shows how much is still open.

## Rules for content

* All texts are our own wording. Facts, numbers and names may be used, sentences of the rulebooks may not. Short quotes
  only where the exact word decides, marked as quotes.
* No official artwork, card images, scans, component photos, PDF pages or logos. The content only says where the official documents
  show a component; the app cuts the pictures out on the device when the user wants them.
* Nothing is guessed. What the data marks as unknown or uncertain is shown that way.
* The storage profile never says more than the records of phase 1.
