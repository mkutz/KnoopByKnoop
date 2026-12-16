# Spec Delta

## ADDED Requirements

### Requirement: Screenshots for the iPhone Duo
The repository SHALL hold three iPhone Duo screenshots for every app language, next to the iPhone screenshots, 2853 × 2007 pixels, landscape, the size Apple takes for the Duo's inner screen. The build check SHALL fail on a missing Duo screenshot or a size the store does not take. The store listing workflow SHALL bring them to the App Store's iPhone Duo screenshots.

#### Scenario: Missing Duo screenshot
- **WHEN** the French Duo screenshots are only two
- **THEN** the check fails and names the French Duo screenshots

#### Scenario: Wrong Duo screenshot size
- **WHEN** a Dutch screenshot in the iPhone folder is 2000 × 1400
- **THEN** the check fails, naming it, its size and the sizes the store takes

#### Scenario: Duo screenshots in the store
- **WHEN** the maintainer starts the store listing workflow
- **THEN** the App Store's version being prepared shows the three Duo screenshots of each language under iPhone Duo, and the five iPhone screenshots under the largest iPhone size
