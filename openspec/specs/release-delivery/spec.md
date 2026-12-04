# release-delivery Specification

## Purpose
Lets the maintainer ship a version of the apps to the stores' test tracks from GitHub Actions with a single manual trigger.

## Requirements

### Requirement: One trigger releases the apps
Releasing a version SHALL be started manually with the version as input and SHALL deliver both the Android and the iOS app.

#### Scenario: Successful release
- **WHEN** the maintainer starts a release for version 0.2.0
- **THEN** a signed Android App Bundle with version name 0.2.0 is uploaded to the Google Play internal testing track
- **AND** a signed iOS build with marketing version 0.2.0, including the Live Activity widget, is uploaded to TestFlight

#### Scenario: Build numbers increase
- **WHEN** two releases are started one after the other
- **THEN** the second release has a higher build number on both platforms than the first

### Requirement: Releases only from a green main
A release SHALL only be built from a commit on `main` whose checks passed.

#### Scenario: Failing checks
- **WHEN** the latest checks on `main` failed
- **THEN** the release stops before anything is uploaded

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

### Requirement: Secrets stay secret
Signing keys and store credentials SHALL only come from repository secrets and SHALL never appear in logs or artifacts.

#### Scenario: Pull requests from forks
- **WHEN** a workflow runs for a pull request from a fork
- **THEN** it has no access to signing keys or store credentials

### Requirement: Platforms without store credentials are skipped
A release SHALL skip a platform whose store credentials are not set, say so in the run, and still deliver the other platform.

#### Scenario: No App Store Connect credentials
- **WHEN** the maintainer starts a release and the App Store Connect secrets are not set
- **THEN** the Android app is delivered, the iOS release is skipped with a notice that its credentials are missing, and the release run succeeds

#### Scenario: Credentials set
- **WHEN** the maintainer starts a release and the secrets of both platforms are set
- **THEN** no platform is skipped

### Requirement: Changelog in every store language
`CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md` SHALL have every section that `CHANGELOG.md` has from version 1.1.0 on, "Unreleased" included, with the same number of entries in each section, translating the English entries. The checks of `main` SHALL fail when one doesn't.

#### Scenario: Entry not translated
- **WHEN** an entry is added under "## Unreleased" in `CHANGELOG.md` but not in `CHANGELOG.fr.md`
- **THEN** the checks fail, naming the French changelog and the section

#### Scenario: Older versions
- **WHEN** `CHANGELOG.md` has sections for versions before 1.1.0 that the other changelogs don't have
- **THEN** the checks pass

### Requirement: Releases leave no development certificate behind
The iOS release SHALL revoke the Apple Development certificate that its signing made during the run, also when the release fails after it was made. It SHALL leave all other certificates alone. A failure to revoke SHALL NOT fail the release, but SHALL show a warning naming the certificate.

#### Scenario: Release revokes its development certificate
- **WHEN** an iOS release run makes an Apple Development certificate while archiving
- **THEN** that certificate is revoked by the end of the run, and the team's certificate list has no new development certificate from it

#### Scenario: Failed release revokes its development certificate
- **WHEN** an iOS release run fails after its development certificate was made
- **THEN** that certificate is revoked all the same

#### Scenario: Other certificates stay
- **WHEN** the runner's keychain had development certificates before the archive
- **THEN** only certificates that came in during the run are picked for revoking

#### Scenario: Revoking fails
- **WHEN** revoking the run's development certificate fails
- **THEN** the release's result is unchanged, and the run shows a warning with the certificate's serial number
