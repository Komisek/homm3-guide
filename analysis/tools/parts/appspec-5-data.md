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
