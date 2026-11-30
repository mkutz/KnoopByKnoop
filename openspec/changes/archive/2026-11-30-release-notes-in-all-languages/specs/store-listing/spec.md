## ADDED Requirements

### Requirement: What's new in every store language
The store listing workflow SHALL write the App Store version's "What's new in this version" in English, German, Dutch and French, from that version's section of the changelog of each language (see `release-delivery` "Release notes from the changelog"). It SHALL update the version given when it is started, or else the newest released version in `CHANGELOG.md`. It SHALL stop before uploading anything when a language's changelog has no section for that version.

#### Scenario: Update ready for review
- **WHEN** version 1.2.0 is released, its sections are in all four changelogs, and the maintainer starts the store listing workflow without a version
- **THEN** the App Store version 1.2.0 has "What's new in this version" in all four languages, and it can be added for review without typing any of them

#### Scenario: Translation missing for the listing
- **WHEN** the maintainer starts the store listing workflow for 1.2.0 and `CHANGELOG.de.md` has no section for 1.2.0
- **THEN** the run stops before uploading anything, naming the German changelog
