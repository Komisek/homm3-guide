# Phase 2 - progress log

Building the Android app "HoMM3 Board Game Guide (unofficial)" from `analysis/APP-SPEC.md`.
Newest milestone at the bottom. Times are not logged; the git history has them.

## Design decisions taken in this phase

- **Modules:** `content-model` (models, loader, validator, text normalisation) and `rules-engine` (pure game logic,
  setup-step generator, combat, trackers) are plain Kotlin and run in fast JVM tests; `app` holds Compose UI, Room, DataStore.
- **Content pipeline:** `tools/build_content.py` reads `analysis/data/` (never writes there) and our own texts in `content/`,
  and writes `app/src/main/assets/content/`. The generated assets are committed, so a clean checkout builds without Python.
- **Languages:** every text is `{en, cs}`. A missing Czech text falls back to English and is marked in the app. Official Czech
  terms come only from `glossary.json`; expansion terms without a verified Czech form stay English.
- **Rulings:** defaults from REVIEW.md, all documented readings offered, the table's choice is stored and labelled
  "table ruling - not official".
- **No emulator on this machine** (ARM64 WSL, no KVM). The app is exercised on the JVM with Robolectric's native runtime
  (real SQLite/FTS, real rendering), which supports ARM64 Linux since 4.18.
- **Not shipped in the app:** quotes from the issue logs, private file paths, notes about the owner's private records.

## Milestones

- [done] Read APP-SPEC, REVIEW, COMPONENTS, BOX-MAPPING, data/README and all data files.
- [done] First commit: `analysis/` + `.gitignore` (checked: only .md/.json/.py, no official files, no secrets). Pushed.
- [done] Project skeleton: Gradle wrapper 8.11.1, three modules, version catalog, `LICENSE` (MIT + scope paragraph), `NOTICE`,
  own launcher icon, manifest without any permission, both build scripts, first test. `./gradlew testDebugUnitTest assembleDebug`: passes.
  - The planned copy of the wrapper from `wifi-analyzer` was part of a command that this non-interactive session refused (it needed an
    approval nobody could give). Nothing of it ran. The wrapper was generated with Gradle's own `wrapper` task instead.
  - `.gitignore` had `keystore*`, which also hid the required example file; one line `!keystore.properties.example` was added.
  - Checked on this machine: Robolectric renders real screens and runs real SQLite FTS4, so UI and search can be tested without an emulator.
