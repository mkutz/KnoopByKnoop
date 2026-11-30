## Why

On 30 November the App Store refused to take version 1.1.0 for review: "What's new in this version" was missing in German, Dutch and French. For an update, Apple wants that text in every language of the listing, but nothing sends it: the store listing run uploads no release notes, and the release gives only TestFlight's English "What to Test" and Play's English notes. The maintainer had to type three translations by hand, and every update will need the same.

## What Changes

- The changelog gets a file per store language next to `CHANGELOG.md`: `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md`, with the same version sections and the same number of entries in each, translated when the English entries are written. They start at 1.1.0, with the "## Unreleased" section.
- A check in Build fails when a language file is missing a version section of `CHANGELOG.md` from 1.1.0 on, or has a different number of entries in one.
- A release takes each language's section, and stops before building when one is missing:
  - Google Play gets release notes in all four languages, each fitted into 500 characters, with the pointer to that language's changelog.
  - TestFlight's "What to Test" gets all four languages.
- The store listing run writes "What's new in this version" in all four languages for the App Store version it updates, from that version's sections. The version is the one given, or else the newest released version in `CHANGELOG.md`, so the notes and the version always match.

## Out of scope

- Translating the changelog of versions before 1.1.0.
- Machine translation: the translations are written by hand (or by Claude) with the English entries.
- Release notes for Play's main listing: Play shows them with the release, as now.
- Submitting the App Store version for review, which stays a step by hand.
- Languages beyond the store's four (English, German, Dutch, French).

## Capabilities

### New Capabilities

### Modified Capabilities
- `release-delivery`: "Release notes from the changelog" takes the notes from the changelog of every store language, for Google Play and TestFlight; a new requirement "Changelog in every store language" keeps the language files complete.
- `store-listing`: a new requirement "What's new in every store language" for the App Store version the listing run updates.

## Impact

- New `CHANGELOG.de.md`, `CHANGELOG.nl.md`, `CHANGELOG.fr.md`, starting with "## Unreleased" and "## 1.1.0" (the translations typed into App Store Connect for 1.1.0).
- `.github/scripts/release-notes.sh` (a changelog per language), `play-release-notes.sh` (the pointer per language), a new `changelog-languages-check.sh` with its test, run in `build.yml`.
- `.github/workflows/release.yml`, `release-android.yml` (`whatsnew-<locale>` per language), `release-ios.yml` (`localized_build_info` per language), `release-store-listing.yml` (`release_notes.txt` per locale for `deliver`, and the version).
- `CONTRIBUTING.md`: entries are added to all four changelogs.
