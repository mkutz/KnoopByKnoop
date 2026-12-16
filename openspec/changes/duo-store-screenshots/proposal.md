# Proposal

## Why

App Store Connect takes iPhone Duo screenshots, and Apple shows an "optimized for iPhone Duo" badge on product pages that have them. Since side-panel-on-wide-screens and buttons-within-thumb-reach, the app uses the Duo's wide screens with a side panel beside the map, but the store shows only the 6.9-inch portrait shots. fastlane deliver uploads Duo screenshots since 2.241.1, so a Duo set can go through the existing listing upload.

## What Changes

- The workflow **Store screenshots** also takes three iPhone Duo screenshots per language, in English, German, French and Dutch:
  - the planned route
  - navigating
  - the route in dark mode
- They are taken on the Duo's inner screen, fully open and held wide, 2853 × 2007, where the side panel shows beside the map. The test opens the simulator with `XCUIDevice.shared.hinge` (XCUIAutomation, Xcode 27.3), which works on a simulator booted without DeviceHub.
- The Duo shots sit next to the iPhone shots in `fastlane/screenshots/ios/<locale>/`. They are on the contact sheet in rows of their own.
- **Release store listing** uploads them with the iPhone shots. deliver puts them in the Duo slot by their size. The workflow requires a fastlane version that knows the Duo.
- The build check also checks the Duo shots: three per language, each 2853 × 2007.

Out of scope:
- The Duo's outer screen and the tall, open posture. One Duo set shows the layout difference best on the wide inner screen.
- Device frames from frameit. The store shots stay unframed.
- Android tablet or foldable screenshots for Google Play.
- Changes to the app itself.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `store-screenshots`: the workflow also takes the Duo set (three per language on the open Duo's inner screen). A run gives 52 screenshots instead of 40, with the Duo rows on the contact sheet.
- `store-listing`: the repository holds the Duo set next to the iPhone shots. The build check checks its count and size, and the listing upload brings it to the App Store's Duo slot.

## Impact

- `.github/workflows/screenshots.yml`: a job `ios-duo` with the Duo device type on the newest iOS runtime, and the Duo shots in the collect step.
- `apps/ios/KnoopByKnoopScreenshots/StoreScreenshots.swift`: a Duo test that opens the hinge and takes three shots.
- `.github/scripts/ios-screenshots-from-results.sh`: a configurable expected count and file prefix, and for the Duo turning the shots upright and bringing them to 2853 × 2007.
- `.github/scripts/contact-sheet.sh`: Duo rows.
- `.github/scripts/store-listing-check.sh` and its test: the iPhone and the Duo shots in one folder, told apart by size.
- `.github/workflows/release-store-listing.yml`: fastlane at 2.241.1 or newer.
- `CONTRIBUTING.md`: the Duo set.
- The CI runner `xcode-27` needs Xcode 27.3 or newer with the iPhone Duo device type, which I haven't checked.
