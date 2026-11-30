## MODIFIED Requirements

### Requirement: Release notes from the changelog
A release SHALL take its release notes from the section for its version of the changelog of each store language: `CHANGELOG.md` for English, and `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md` for German, Dutch and French. For Google Play, which allows at most 500 characters per language, the notes of each language SHALL be the section's entries in their order, as many whole entries as fit, followed by a pointer to that language's full changelog when entries were left out; TestFlight gets the whole section in each language.

#### Scenario: Release notes
- **WHEN** the maintainer starts a release for version 0.2.0 and `CHANGELOG.md` has a section `## 0.2.0`
- **THEN** the Google Play release notes and TestFlight's "What to Test" show that section's entries

#### Scenario: Missing changelog section
- **WHEN** `CHANGELOG.md` has no section for the version
- **THEN** the release stops before anything is built or uploaded

#### Scenario: Long release notes
- **WHEN** the section for 0.10.0 has 13 entries with 2,361 characters
- **THEN** the Google Play release notes have at most 500 characters: the first entries that fit, whole, and a line pointing to the full changelog, and the upload succeeds

#### Scenario: Release notes in every store language
- **WHEN** the maintainer starts a release for version 1.2.0 and all four changelogs have a section `## 1.2.0`
- **THEN** Google Play's release notes and TestFlight's "What to Test" are in English, German, Dutch and French, each from its own changelog

#### Scenario: Long release notes in German
- **WHEN** the German section for a version is longer than 500 characters
- **THEN** the German Google Play release notes are the first German entries that fit, whole, and a line pointing to `CHANGELOG.de.md`

#### Scenario: Missing translation
- **WHEN** `CHANGELOG.md` has a section for the version, and `CHANGELOG.nl.md` has none
- **THEN** the release stops before anything is built or uploaded, naming the Dutch changelog

## ADDED Requirements

### Requirement: Changelog in every store language
`CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md` SHALL have every section that `CHANGELOG.md` has from version 1.1.0 on, "Unreleased" included, with the same number of entries in each section, translating the English entries. The checks of `main` SHALL fail when one doesn't.

#### Scenario: Entry not translated
- **WHEN** an entry is added under "## Unreleased" in `CHANGELOG.md` but not in `CHANGELOG.fr.md`
- **THEN** the checks fail, naming the French changelog and the section

#### Scenario: Older versions
- **WHEN** `CHANGELOG.md` has sections for versions before 1.1.0 that the other changelogs don't have
- **THEN** the checks pass
