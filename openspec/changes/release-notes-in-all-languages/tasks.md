# Tasks

## 1. Changelogs per language

- [x] 1.1 `CHANGELOG.de.md`, `CHANGELOG.nl.md`, `CHANGELOG.fr.md`, each with a one-line header like `CHANGELOG.md`'s, "## Unreleased" with the current English unreleased entries translated, and "## 1.1.0" with the translations typed into App Store Connect on 2026-11-30 (German "Zwischenstopp"/"Ende", Dutch "tussenstop"/"einde", as the apps say). Verify: each section has as many `- ` entries as in `CHANGELOG.md`.
- [x] 1.2 `.github/scripts/changelog-languages-check.sh`: for each language file, the sections of `CHANGELOG.md` from "## Unreleased" down to "## 1.1.0" with the same number of entries; on a difference it names the file and the section and fails. `changelog-languages-check-test.sh` on sample changelogs, with `# Scenario: Entry not translated` and `# Scenario: Older versions`. The check runs in `specs.yml`, which also runs on Markdown-only pushes that `build.yml` skips; the test runs in `build.yml`. Verify: `sh .github/scripts/changelog-languages-check-test.sh` and `sh .github/scripts/changelog-languages-check.sh` pass.
- [x] 1.3 `CONTRIBUTING.md`: entries go into all four changelogs, translated, and the check that enforces it. Verify: `grep -n "CHANGELOG.de.md" CONTRIBUTING.md`.

## 2. Release notes in the release

- [x] 2.1 `release-notes.sh` names the changelog file when its section is missing (it already takes the file as second argument). `release-notes-test.sh`: `# Scenario: Release notes in every store language` (four sample changelogs, each language's entries) and `# Scenario: Missing translation` (the Dutch file without the section fails, naming `CHANGELOG.nl.md`). Verify: `sh .github/scripts/release-notes-test.sh`.
- [x] 2.2 `play-release-notes.sh` takes the pointer's changelog file as an optional second argument, default `CHANGELOG.md`. `play-release-notes-test.sh`: `# Scenario: Long release notes in German` (a German section over 500 characters ends with the pointer to `CHANGELOG.de.md`). Verify: `sh .github/scripts/play-release-notes-test.sh`.
- [x] 2.3 `release.yml` extracts the four sections and fails before the build jobs when one is missing; `release-android.yml` writes `whatsnew-en-US`, `-de-DE`, `-nl-NL`, `-fr-FR`; `release-ios.yml` sets `localized_build_info` for the four locales. Verify: `actionlint` passes in Build. The next release run is the end-to-end check: "Release notes in every store language" is covered by the script test, and the run's log lists four "What to Test" locales.

## 3. What's new in the App Store

- [x] 3.1 `.github/scripts/app-store-release-notes.sh <version or empty> <metadata folder>`: resolves the version (given, or the first `## x.y.z` of `CHANGELOG.md`), prints it, and writes `release_notes.txt` into each locale folder from the four changelogs; fails naming the file when a section is missing, before writing anything. `app-store-release-notes-test.sh` with `# Scenario: Translation missing for the listing`, and the version resolved without input. Run in `build.yml`. Verify: `sh .github/scripts/app-store-release-notes-test.sh`.
- [x] 3.2 `release-store-listing.yml`: copies `fastlane/metadata/ios` to the runner's temp folder, runs the script on it, and runs `deliver` on the copy with `--app_version` set to the resolved version. Verify: `actionlint` passes in Build.
- [x] 3.3 "Update ready for review" into `openspec/checked-by-hand.md` under `store-listing`: by the next store listing run after a release, the App Store version shows "What's new" in all four languages and "Add for review" asks for none. Verify: `./gradlew checkScenarios -Pchange=release-notes-in-all-languages` lists no missing scenario for it.

## 4. Release notes and checks

- [x] 4.1 A line under "## Unreleased" in `CHANGELOG.md` and its translations in the three language files: the store release notes are now in English, German, Dutch and French. Verify: `sh .github/scripts/changelog-languages-check.sh`.
- [x] 4.2 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 4.3 Run `./gradlew checkScenarios -Pchange=release-notes-in-all-languages`. Verify: it passes.
