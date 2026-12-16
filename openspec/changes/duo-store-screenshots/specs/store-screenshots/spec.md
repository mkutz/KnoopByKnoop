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
- **THEN** the run has one artifact with 40 screenshots, and 12 more of the iPhone Duo where the runner can open it, in the folders of the store listing (`fastlane/metadata/android/<locale>/images/phoneScreenshots/` and `fastlane/screenshots/ios/<locale>/`) and a contact sheet showing them side by side, one row per platform, device and language

#### Scenario: Screenshot in the wrong language
- **WHEN** a screenshot is taken for German
- **THEN** the app's texts on it are German, also on the iPhone, whose system language may differ

## ADDED Requirements

### Requirement: Screenshots on the iPhone Duo
Three iPhone Duo screenshots per language SHALL be taken on the Duo's inner screen, fully open and held wide, at 2853 × 2007, with the app set to the screenshot's language: the planned route, navigating between knots 03 and 21, and the route in dark mode, each with the side panel beside the map. The workflow SHALL take them where its runner can open the Duo; elsewhere a script SHALL take them on the maintainer's Mac.

#### Scenario: Duo screenshots beside the map
- **WHEN** the workflow takes the Duo screenshots
- **THEN** each is 2853 × 2007, upright, and shows the map with the side panel beside it, not the sheet

#### Scenario: Runner cannot open the Duo
- **WHEN** the workflow runs on a runner whose newest Xcode cannot open the Duo
- **THEN** the run still has the other 40 screenshots and the contact sheet, without Duo rows, and says that the Duo screenshots were not taken
