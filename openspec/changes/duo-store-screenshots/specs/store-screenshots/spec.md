# Spec Delta

## MODIFIED Requirements

### Requirement: Screenshots taken by a workflow
The maintainer SHALL start one workflow by hand that takes the store screenshots of both apps in English, German, French and Dutch from the demo route `fastlane/screenshots/demo-route.knoop`. These are five per platform and language, in this order:
1. the planned route with the panel
2. navigating between knots 03 and 21
3. the waypoint list
4. a tapped place with its details
5. the route in dark mode

They SHALL be taken on Android at 1080 × 1920 and on iPhone at 1320 × 2868, with the app set to the screenshot's language.

#### Scenario: Screenshots for review
- **WHEN** the maintainer starts the screenshot workflow
- **THEN** the run has one artifact with 52 screenshots, the 12 of the iPhone Duo among them, in the folders of the store listing (`fastlane/metadata/android/<locale>/images/phoneScreenshots/` and `fastlane/screenshots/ios/<locale>/`) and a contact sheet showing them side by side, one row per platform, device and language

#### Scenario: Screenshot in the wrong language
- **WHEN** a screenshot is taken for German
- **THEN** the app's texts on it are German, also on the iPhone, whose system language may differ

## ADDED Requirements

### Requirement: Screenshots on the iPhone Duo
The workflow SHALL also take three iPhone Duo screenshots per language, on the Duo's inner screen, fully open and held wide, at 2853 × 2007, with the app set to the screenshot's language: the planned route, navigating between knots 03 and 21, and the route in dark mode, each with the side panel beside the map.

#### Scenario: Duo screenshots beside the map
- **WHEN** the workflow takes the Duo screenshots
- **THEN** each is 2853 × 2007, upright, and shows the map with the side panel beside it, not the sheet
