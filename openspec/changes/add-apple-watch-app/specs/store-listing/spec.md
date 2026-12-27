# Spec Delta

## MODIFIED Requirements

### Requirement: The iOS app is for iPhone
The iOS app SHALL be built for iPhone only, with an app for the Apple Watch beside it. On an iPad, the App Store SHALL offer it as an iPhone app, running in iPhone mode.

#### Scenario: iPhone only
- **WHEN** the iOS app is built
- **THEN** its device family is iPhone only, and only the watch app's is Apple Watch

#### Scenario: Installed on an iPad
- **WHEN** the app is installed on an iPad
- **THEN** it runs in iPhone mode, with the same layout as on an iPhone

## ADDED Requirements

### Requirement: Screenshots for the Apple Watch
The repository SHALL hold three Apple Watch screenshots for every app language: close to a knot, far from the next knot, and off route. They SHALL all have the same size, one that Apple accepts, and show the watch app alone, without a drawn watch around it. The build check SHALL fail on a missing screenshot or a different size, and the store listing workflow SHALL upload them with the iPhone's.

#### Scenario: Missing watch screenshot
- **WHEN** the French Apple Watch screenshots are only two
- **THEN** the check fails and names the French Apple Watch screenshots

#### Scenario: Watch screenshots of different sizes
- **WHEN** one Dutch Apple Watch screenshot has another size than the rest
- **THEN** the check fails and names it with its size

#### Scenario: Watch screenshots in the store
- **WHEN** the maintainer starts the store listing workflow
- **THEN** App Store Connect shows three screenshots under Apple Watch in each language, and the iPhone's as before
