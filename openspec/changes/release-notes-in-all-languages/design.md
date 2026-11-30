## Context

`release.yml` extracts the version's section of `CHANGELOG.md` with `.github/scripts/release-notes.sh` and hands it to `release-android.yml` and `release-ios.yml` as one input. Android writes it as `whatsnew-en-US`, fitted to 500 characters by `play-release-notes.sh`. iOS sets `localized_build_info` for `en-US` only. `release-store-listing.yml` runs `fastlane deliver` on `fastlane/metadata/ios` for the version given or the one being prepared, and writes no release notes. Play's listing run skips changelogs. Both scripts have shell tests run in `build.yml`. The store languages are the four folders under `fastlane/metadata/{ios,android}`: `en-US`, `de-DE`, `nl-NL`, `fr-FR`.

## Goals / Non-Goals

**Goals:**
- One source per language for every store's release notes, so a missing translation is found by Build, and at the latest before a release or listing run uploads anything.

**Non-Goals:**
- A new format: the language files have the same Markdown structure as `CHANGELOG.md`.

## Decisions

**A changelog file per language, `CHANGELOG.<lang>.md`.** Same headings ("## Unreleased", "## 1.1.0", …), entries as `- ` lines, so `release-notes.sh` reads them with the changelog path as its existing second argument. The language code maps to the store locale in one place in each workflow: `de` → `de-DE`, `nl` → `nl-NL`, `fr` → `fr-FR`.
- *Alternative: language sub-sections inside `CHANGELOG.md`.* One file is harder to read for people and harder to check by count. Rejected.
- *Alternative: `release_notes.txt` per locale in `fastlane/`, written per release.* No history, and they go stale between releases. Rejected, as the maintainer chose.

**Completeness by counting entries per section.** `changelog-languages-check.sh` lists the sections of `CHANGELOG.md` from "## Unreleased" down to "## 1.1.0", and for each language file it compares the sections and their number of `- ` entries. It names the file and the section that differ. Translations can't be compared by content; the count catches the usual miss, an entry added in English only. It runs in `specs.yml`, which runs on every push, as `build.yml` skips pushes that change only Markdown, and changelog edits are Markdown. Its test script, on small sample changelogs as `release-notes-test.sh` does, runs in `build.yml` beside the other script tests.

**Release: one input per language.** `release.yml` extracts four sections; `release-notes.sh` failing for any one stops the run in the job that extracts them, before the build jobs. The notes reach the platform workflows as `release-notes`, `release-notes-de`, `release-notes-nl`, `release-notes-fr`.
- Android writes `whatsnew-<locale>` for each, through `play-release-notes.sh`, which takes the pointer's changelog file name as a new optional argument (default `CHANGELOG.md`, as today).
- iOS passes `localized_build_info` with all four locales; `changelog` stays the English text. The log keeps listing what Apple stored, per locale.

**Store listing: `release_notes.txt` written before `deliver`.** The App Store job resolves the version: the input, or else the first `## x.y.z` heading of `CHANGELOG.md` (the newest release; "Unreleased" is skipped). It writes `release_notes.txt` into each locale folder of a copy of `fastlane/metadata/ios` in the runner's temp directory, from the four changelogs, and runs `deliver` on that copy with `--app_version` set to the resolved version, so the notes always belong to the version they are written to. The repository's `fastlane/` stays without `release_notes.txt`.
- *Alternative: write the App Store notes in the release run.* The App Store version is prepared by the listing run, not by the TestFlight upload, and the version may not exist yet when the build is uploaded. Rejected.

**Play's listing run is unchanged.** Play takes release notes with the release; its listing has none.

## Risks / Trade-offs

- [A translation drifts from its English entry while the count matches] → reviewed when written; the check can't see it. Accepted.
- [`deliver --app_version` for a version with no App Store version yet creates one] → that is what the maintainer wants before adding it for review; the log names the version.
- [Apple refuses "What's new" for an app's first version] → not the case any more (1.0.0 is out).
- [The workflows can't be run locally] → the scripts carry the logic and have tests; the workflow wiring is checked by `actionlint` in Build and by the next release and listing runs (hand checks).

## Migration Plan

1. Add the three language files with "## Unreleased" and "## 1.1.0": the 1.1.0 translations typed into App Store Connect on 30 November, and the current unreleased entries translated.
2. Scripts and checks, then the workflows.
3. The next release and listing run show the result; until then nothing changes for the stores.
