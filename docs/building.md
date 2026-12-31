# Building

Everything happens on your own machine. This project uses no build server and no GitHub Actions.

## What you need

| | |
|---|---|
| JDK | 17 or newer. The project is built and tested with 17. |
| Android SDK | platform 36 and build tools 35: `sdkmanager "platforms;android-36" "build-tools;35.0.0"` |
| Memory | 8 GB. With less, add `--max-workers=2` to the Gradle commands. |
| Python | 3.12, only for changes of the content ([content-pipeline.md](content-pipeline.md)) and for the link check. No packages, except for measuring the pictures of the official PDFs again ([pictures.md](pictures.md)). |

Set `JAVA_HOME` and `ANDROID_HOME`. The two scripts below also look in the usual places and write `local.properties` for you.

The first build downloads Gradle and the libraries. The first test run also fetches the system files of Android 8 and
Android 15 for Robolectric, about 290 MB, into `~/.m2`. After that everything works offline.

## A test version for your phone

```
./scripts/build-apk.sh
adb install -r dist/homm3-guide-debug.apk
```

The script runs all tests, builds the debug APK, makes sure that no picture of the game is in it, and copies it to `dist/`. The debug version is larger and slower
than a release.

## Gradle commands

| Command | What it does |
|---|---|
| `./gradlew testDebugUnitTest assembleDebug` | all tests of all modules and the debug APK |
| `./gradlew testDebugUnitTest` | only the tests, a minute or two |
| `./gradlew :rules-engine:testDebugUnitTest` | the tests of one module |
| `./gradlew :app:testDebugUnitTest --tests '*CombatScreensTest'` | one test class |
| `./gradlew :app:lintDebug` | Android lint; the report is `app/build/reports/lint-results-debug.txt` |
| `./gradlew generateContent checkContent` | makes and checks the content files (needs Python) |

Lint must show no error. Its remaining warnings are known: newer versions of libraries (the versions in
`gradle/libs.versions.toml` are pinned on purpose), and "should be a plural" for sentences that are worded so that they fit any number.

## Tests without a phone

The tests of the `app` module run the real app on the JVM with Robolectric: the real activity, SQLite with full-text search and
the real drawing code. They need no emulator.

* `EveryPageTest` opens every page of the app, more than 1200, in five looks: in both languages, on a small phone, with doubled text size and with the pictures of the game on
  the device. It does the same with the pages of a running game, with everything unfolded. It fails for crashes, empty pages, leftovers such as `null` or
  `{name}`, cut texts, and buttons or pictures to tap that have no name for screen readers.
* The other screen tests play: setup, rounds, Combat, sieges, putting away, boxes, settings.
* `OldAndroidTest` repeats the main paths on Android 8, the oldest supported version.
* `EdgesTest` turns the phone: cameras, system buttons and low windows with the largest letters.
* `WithoutDrawingTest` opens every kind of page without the test rule of Compose. That rule lays out a page before its effects run and so
  hides mistakes in the order.
* `PictureDownloadTest`, `PictureScreensTest` and `PictureSystemTest` load pictures from a server on the same machine that breaks off, answers slowly, sends wrong files or
  holds a newer edition. The documents are invented. No test asks a real site.
* `DrawingsTest` goes through our own drawings: there is a map for every scenario with a printed one, no two tiles cover each other, every drawing says in words what it
  shows, and long words with large letters stay inside their room.
* `SavedDataTest` reads the backups that versions 0.8.0 and 0.9.0 wrote, with a value in every field. An update must still be able to read them, so never
  change these files. When saved data gets new fields, add another file from the new version.

The tests save pictures of the screens to `app/build/screens`. Look at them after a change of the user interface.

The pictures in `docs/screenshots`, eight for each language, come from `ReadmePicturesTest`. When these screens change, copy its `readme-*` files there without the prefix, reduced to
128 colours to keep them small. They show the app without a download. A screenshot with a picture of the game must never get into the repository.

## ARM64 Linux

Google ships `aapt2` for Linux only for x86-64. On an ARM64 machine, point Gradle to a version that runs there. This belongs in your
own `~/.gradle/gradle.properties`, not in the project:

```
android.aapt2FromMavenOverride=/path/to/aapt2
```

## A signed release

The release build is optimised (R8, about 3 MB) and must be signed with your own key. The key never goes into the repository.

1. **Once: make a key** outside the project folder and keep a copy in a safe place. Android installs an update only when it has the same
   signature. Whoever loses the key cannot publish updates any more.

   ```
   mkdir -p ~/.homm3-guide-release
   keytool -genkeypair -keystore ~/.homm3-guide-release/release.keystore -alias homm3-guide -keyalg RSA -keysize 4096 -validity 10000
   ```

2. **Tell the build about it.** Either copy `keystore.properties.example` to `keystore.properties` (ignored by Git) and fill it in, or set
   these variables, which win over the file:

   | Variable | Value |
   |---|---|
   | `HOMM3_GUIDE_KEYSTORE` | path of the key file |
   | `HOMM3_GUIDE_STORE_PASSWORD` | its password |
   | `HOMM3_GUIDE_KEY_ALIAS` | name of the key, above `homm3-guide` |
   | `HOMM3_GUIDE_KEY_PASSWORD` | password of the key |

3. **Build.**

   ```
   ./scripts/build-release.sh
   ```

   It runs the tests, builds and signs the APK, verifies the signature, writes `dist/homm3-guide-<version>.apk` and prints its SHA-256.
   Without signing values it stops before it builds anything.

## Before a release is published

The script publishes nothing. These steps are done by hand:

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts` and describe the changes in `CHANGELOG.md`.
2. `python3 tools/check_content.py` must report 0 problems.
3. `python3 tools/check_links.py` asks whether the official documents still exist and are unchanged. For a changed document, check the
   texts that cite it, and measure its pictures again ([pictures.md](pictures.md)); until then the app takes only the ones that look the same, or refuses the document. A few
   pages refuse such requests; open them in a browser. `tools/measure_wiki.py EMPTY_FOLDER --fetch --check` does the same for the pictures of the wiki.
4. Install the release APK on a real phone and walk through one game: setup, a round, a Combat, a search, a backup and back. Download the pictures of one product.
   R8 changes the code, and the tests run without it.
5. Upload the APK to GitHub Releases with its SHA-256 and the sentence from `NOTICE`.

[ROADMAP.md](ROADMAP.md) lists what is still open before version 1.0.
