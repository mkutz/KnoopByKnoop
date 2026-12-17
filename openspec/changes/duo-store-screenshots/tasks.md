# Tasks

## 1. Duo screenshots in the repository's check

- [x] 1.1 In `.github/scripts/store-listing-check.sh`, count the PNGs of `screenshots/ios/<locale>` by size: five of 1320 × 2868 ("iPhone screenshots, needs 5"), three of 2853 × 2007 ("Duo screenshots, needs 3"); name any other file with its size and both sizes the store takes; update the header comment
- [x] 1.2 In `.github/scripts/store-listing-check-test.sh`, add three 2853 × 2007 `duo-*.png` per language to `reset`, and cases `# Scenario: Missing Duo screenshot` (French with two) and `# Scenario: Wrong Duo screenshot size` (a Dutch 2000 × 1400, named with its size); verify the test passes, still passes its existing cases, and fails when the Duo part of 1.1 is removed

## 2. Taking the Duo screenshots

- [x] 2.1 In `StoreScreenshots.swift`, add `testDuoScreenshots`: open the hinge via `XCUIDevice.shared.hinge` (fail when there is none), then `1-route`, `2-navigate` (start nearby, no closed ferry, Stop afterwards) and `3-dark`, reusing the helpers; fail when no side panel shows (e.g. the waypoint row "Kinderdijk" hittable without a drag); verify by running it locally on an `iPhone-Duo` iOS 27.3 simulator booted without DeviceHub and looking at the three attachments
- [x] 2.2 Give `.github/scripts/ios-screenshots-from-results.sh` an optional expected count (default 5) and file prefix (default none); for the `duo-` prefix, turn each shot upright and pad the missing edge pixels to 2853 × 2007, failing on any size it can't bring there; verify it with the local Duo result bundle from 2.1 (3 upright shots of 2853 × 2007) and an iPhone one (5 unchanged)
- [x] 2.3 Add the job `ios-duo` to `.github/workflows/screenshots.yml`: fail with a clear message when the newest iOS runtime has no `iPhone-Duo` device type, then build, set the clock, seed the networks, set the status bar, run `testDuoScreenshots` per language and upload `ios-duo-screenshots`; verify `sh .github/scripts/screenshots-workflow-test.sh` still passes (read-only, no secrets)
- [x] 2.4 Make the sheet job depend on `ios-duo`, copy the Duo shots into `fastlane/screenshots/ios/<locale>/`, and give `contact-sheet.sh` the iPhone and Duo shots of a folder in separate rows (by file name `duo-*`); verify the sheet locally with ImageMagick on the 2.1 shots next to iPhone shots
- [x] 2.5 Update `checked-by-hand.md` under `store-screenshots`: "Screenshots for review" with 52 screenshots and the Duo rows; add "Duo screenshots beside the map" (contact sheet of a run: upright, 2853 × 2007, side panel beside the map)

## 3. Listing upload

- [x] 3.1 In `.github/workflows/release-store-listing.yml`, install fastlane `>= 2.241.1`; verify the workflow file still parses (`actionlint` if available, or a YAML load)
- [x] 3.2 Add to `checked-by-hand.md` under `store-listing`: "Duo screenshots in the store" (by a run of Release store listing: App Store Connect shows three under iPhone Duo and five under the largest iPhone, per language)
- [x] 3.3 Update CONTRIBUTING.md "Store listing" and "To retake them": the three `duo-*.png` per language at 2853 × 2007 on the open Duo's inner screen, 52 screenshots per run, the Duo rows on the contact sheet

## 4. Runners without Xcode 27.3

- [x] 4.1 Make the iOS app and the screenshot target build with Xcode 27.1: the side camera region with an extent, the hinge found at runtime; verify the Build workflow's iOS job passes
- [x] 4.2 In `ios-duo`, select the newest Xcode and skip with a warning below 27.3; run the sheet job whenever Android and iPhone succeeded, copying Duo shots only where present, and `contact-sheet.sh` without Duo rows when there are none; verify actionlint, `screenshots-workflow-test.sh` and the contact sheet with and without Duo shots
- [x] 4.3 Add `.github/scripts/ios-duo-screenshots.sh` and take the Duo set with it into `fastlane/screenshots/ios/<locale>/`; verify three upright 2853 × 2007 shots per language and `store-listing-check.sh` passes
- [x] 4.4 Add "Runner cannot open the Duo" to `checked-by-hand.md` and the script to CONTRIBUTING.md
- [x] 4.5 Found on 2026-12-17: the runner's Xcode 27.3 RC has no iOS 27.3 runtime, and its newest, `iOS-27-2-iPhone19-4`, can run the Duo only. Add `.github/scripts/simulator-runtime.sh` (the newest runtime supporting a device type, optionally from a minimum iOS version) with `simulator-runtime-test.sh` in the Build workflow; the iPhone job and the script take their runtime from it, and `ios-duo` skips with a warning without an iOS 27.3 or newer runtime for the Duo; verify the tests and a Store screenshots run

## 5. Wrap-up

- [x] 5.1 Run `./gradlew check` and `npx @fission-ai/openspec validate duo-store-screenshots`, and verify both pass
- [x] 5.2 Run `./gradlew checkScenarios -Pchange=duo-store-screenshots` and verify every scenario has a test or a hand-check entry

## Workflow follow-up

- Start **Store screenshots** by hand; review the Duo rows on the contact sheet; commit the shots.
- Start **Release store listing** and check the Duo slot in App Store Connect.
- Archive the change after the run.
