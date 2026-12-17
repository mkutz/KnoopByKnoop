# Design

## Context

- **Screenshot workflow:** the iOS job of `.github/workflows/screenshots.yml` creates an iPhone 17 Pro Max simulator on the `xcode-27` runner. It runs `StoreScreenshots.testScreenshots` once per language and copies the five attachments out of each result bundle with `ios-screenshots-from-results.sh`, which expects exactly five. The sheet job collects everything into the fastlane layout and draws `contact-sheet.png`, one row per platform and language.
- **Listing upload:** `release-store-listing.yml` installs the newest fastlane (`gem install fastlane`, unpinned) and runs `deliver --screenshots_path fastlane/screenshots/ios --overwrite_screenshots true`.
- **fastlane and the Duo:** since deliver 2.241.1 (2026-10-15), deliver has the display type `APP_IPHONE_DUO`. It sorts screenshots into display types by pixel size: 1398 × 2034, 2034 × 1398, 2007 × 2853 and 2853 × 2007 go to the Duo slot. frameit has had Duo frames since 2.242.0, which we don't use.
- **Duo simulator, probed locally (2026-12-16, Xcode 27.3, iOS 27.3, throwaway UI test on a fresh simulator with no DeviceHub window):**
  - It boots closed, with only the outer screen on. simctl has no posture command.
  - XCUIAutomation's `XCUIDevice.shared.hinge` (`XCUIHinge`, its `angle` in radians) opens and closes it. Setting `.pi` switches to the inner screen, and the app then shows 950.67 × 668.67 pt, wide, with the side panel. `.pi / 2` keeps the inner screen. `0` goes back to the outer screen, 466 × 678 pt.
  - Turning the device to `.landscapeLeft` while open gives the tall layout, 668.67 × 950.67 pt.
  - Apple's header says opening from closed is not supported on physical devices; it works on the simulator.
  - `XCUIScreen.main.screenshot()` returns the inner screen as 2006 × 2852 pixels in the panel's own orientation, so the wide layout comes out turned on its side. That is one pixel short of the 2007 × 2853 Apple and deliver take, apparently rounded to whole points (668.67 pt × 3).
  - Screenshotting the inactive screen fails ("Cannot screenshot inactive display"). After the hinge changed, `simctl io screenshot` timed out on both screens ("Timeout waiting for screen surfaces").
- **CI runner (checked 2026-12-16):** the `xcode-27` image (20261123.0387) has Xcode 27.0, 27.1 (default) and 27.2. Xcode 27.3 RC is in the image's toolset since 2026-12-14, without simulator runtimes, but no image with it is released; actions/runner-images #15534 says it is delayed by the newer CoreSimulator 27.3 installs. The iOS 27.1 SDK has the side camera region only as `bar(onEdge:extent:)`, and no `XCUIDevice.hinge`.
- **App layout:** the open inner screen held wide shows the side panel beside the map, with Navigate at its bottom right, as checked by hand on 2026-12-16.

## Goals / Non-Goals

**Goals:**
- Duo shots taken by the same workflow, from the same demo route, at the same fixed moment as the other shots.
- Duo shots uploaded by the same listing run as everything else.

**Non-Goals:**
- Opening the Duo on CI.
- Device frames.

## Decisions

### The open inner screen, held wide
The test sets `XCUIDevice.shared.hinge?.angle = .pi` before opening the route and keeps the device in portrait orientation, which on the open Duo is the wide layout. This is the screen the Duo is bought for, and it gives the app the most room beside the side panel.
- **Alternative: the closed outer screen in landscape (2034 × 1398).** It also shows the side panel, needs no fixing up, and comes out at Apple's size. But it is the Duo's smaller screen, and it looks like any phone held sideways.
- **Alternative: the open screen held tall.** The side panel is narrower there (about 268 pt), so the map gets less room.

### Turned upright and made 2853 × 2007
The extraction script turns each Duo shot 90° so it is upright, then adds one pixel row and column by repeating the edge, to reach 2853 × 2007. The repeated edge is the panel's background or the map's edge, which doesn't show.
- **Alternative: `simctl io screenshot --display=3`.** It gives the full 2007 × 2853, but it timed out after the hinge changed, and the test would have to signal the host when to shoot.
- **Alternative: scaling.** It would blur every text by a fraction of a pixel.

### Three shots: route, navigating, dark
Beside the map, the side panel shows the waypoint list already, so a separate waypoint shot adds nothing. The place card needs a tap at a computed spot of the map, which is fragile in a new layout. The three shots reuse the iPhone flow without the panel drag.

### One folder, told apart by size
The Duo shots go to `fastlane/screenshots/ios/<locale>/` as `duo-1-route.png`, `duo-2-navigate.png` and `duo-3-dark.png`. deliver puts them in the Duo slot by size and sorts each slot by file name, so the store order holds in both slots.
- **Alternative: a folder of its own.** deliver reads one `screenshots_path`, so a second folder would need a second deliver call. With `--overwrite_screenshots`, that second call would delete what the first one uploaded.

`store-listing-check.sh` therefore counts the PNGs of `screenshots/ios/<locale>` by size:
- five of 1320 × 2868
- three of 2853 × 2007
- any other size is named as one the store doesn't take

### A job of its own
The new job `ios-duo` runs beside `ios` on the same runner type and builds the same scheme. It runs `StoreScreenshots.testDuoScreenshots`, a second test method in the same class that shares the helpers (launch, `openRoute`, `shot`, `noClosedFerry`, `allowSystemAlert`). It opens the hinge with `XCUIDevice.shared.hinge` before launching the app and fails right away when the device has no hinge.
- **Why not the same job:** a second simulator in the existing job would add about 15 minutes to a job that already takes about 40, while a parallel job keeps the run's wall clock the same.
- **Shared steps:** the steps for the clock, seeding the networks and the status bar are copied rather than abstracted into a composite action, because the workflow is short and run by hand.
- **Device type check:** the job's first step fails with a clear message when the runner has no `com.apple.CoreSimulator.SimDeviceType.iPhone-Duo` on its newest iOS runtime.
- **Extraction script:** `ios-screenshots-from-results.sh` gets the expected count and a file prefix as optional arguments: 5 and none for the iPhone, 3 and `duo-` for the Duo.
- **Newest Xcode:** the job selects the newest `/Applications/Xcode_*.app`. Below 27.3, or without an iOS 27.3 or newer simulator runtime that runs the Duo, it warns and skips its other steps, so the run stays green. The runtime is found by `simulator-runtime.sh`, by the device types each runtime supports.

### Until the runner has Xcode 27.3: a script on the Mac
`.github/scripts/ios-duo-screenshots.sh` does on the maintainer's Mac what the job does: a fresh Duo simulator on the newest runtime, the networks seeded, the test per language, the shots extracted into `fastlane/screenshots/ios/<locale>/`. The contact sheet job runs whenever the Android and iPhone jobs succeeded, with Duo rows only where Duo shots exist.
- **The clock:** the script can't move the Mac's clock, so it runs at the real time: the maintainer runs it when the demo route's ferries are open, and the status bar shows the real time instead of 12:00.
- **The test target on older Xcodes:** the test finds the hinge by name at runtime (`XCUIDevice.value(forKey: "hinge")`), so the screenshot target still builds with Xcode 27.1 for the iPhone job.
- **Alternative: keep the Duo job required.** No contact sheet and a red Build until the image has 27.3, with no date for it.

### fastlane at 2.241.1 or newer
`release-store-listing.yml` installs `fastlane -v '>= 2.241.1'`. An older cached or pinned fastlane would fail on the Duo shots instead of uploading them.

## Risks / Trade-offs

- **[The `xcode-27` runner lacks Xcode 27.3]** → It does as of 2026-12-16. The job skips with a warning, and the script takes the set on the Mac.
- **[The image's Xcode 27.3 comes without the iOS 27.3 runtime]** → Happened on 2026-12-17: Xcode 27.3 RC with iOS 27.2 and the Duo's own `iOS-27-2-iPhone19-4`, on which the Duo doesn't open: checked on the Mac the same day with a throwaway UI test, the Duo boots there and the app runs on the outer screen, but setting the hinge fails with "Setting hinge angle is unsupported on this device"; on iOS 27.3 the same test opens the inner screen, 951 × 669 pt. The job skips with a warning then, as below Xcode 27.3, and the script stays the way.
- **[A later Xcode returns 2007 × 2853, or another size]** → The script pads only what is missing and fails on any size it can't bring to 2853 × 2007, so a change shows up as a failed run, not as a wrong upload.
- **[The hinge opens, but the app keeps the outer screen's layout for a moment]** → The test waits until the side panel shows (a waypoint row hittable without a drag) before each shot.
- **[A listing run before the Duo set is committed]** → None in the repository means none uploaded. The Duo slot stays empty, as it is today.
- **[The demo route's place card or waypoint shot is missed on the Duo]** → Accepted. The three shots carry the layout difference, and the 6.9-inch set covers the rest.

## Migration Plan

1. Land the change.
2. Start **Store screenshots**, review the Duo rows, and commit the shots.
3. Start **Release store listing**.
- **Rollback:** delete the `duo-*.png` files and the job. The next listing run removes the Duo set from the App Store.
