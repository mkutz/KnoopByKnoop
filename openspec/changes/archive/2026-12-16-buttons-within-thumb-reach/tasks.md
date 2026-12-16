## 1. iOS

- [x] 1.1 Probe `UIViewLayoutRegion` on the Duo's outer screen in portrait (safe area, margins and a right-edge bar region) and note what the insets say about the camera's extent; pick the layout regions or the fallback from design decision 3
- [x] 1.2 In `NetworkMapView`, beside the side panel (`besidePanel`): lead-align the column at the map's bottom left, above the MapLibre logo and info button, clear of the cutout and the home indicator
- [x] 1.3 Beside the side panel, place Navigate/Stop at the side panel's bottom right corner; keep it at the foot of the column in portrait
- [x] 1.4 Give the side panel's waypoint list and the navigation side panel a bottom content padding so the last row scrolls clear of Navigate/Stop
- [x] 1.5 In portrait with the camera at the side, pin the column below the camera's height to the screen edge + 12, and keep the gear and anything level with the camera clear of it
- [x] 1.7 Found by the maintainer while checking: a ferry's status wrapped to a second line under the "·", with the place centered between the lines; align the second line under the status's first word and the place on the first line's baseline (iOS only; Android's 360 dp panel keeps it on one line)
- [x] 1.6 Build for the Duo simulator and the iPhone 18 Pro simulator

## 2. Android

- [x] 2.1 In `PlannerScreen.kt`, remove `NavigateInHeader`; in the side-panel layout, show the Navigate/Stop floating action button at the side panel's bottom end, with the navigation bar and cutout insets
- [x] 2.2 In `NetworkMap.kt`, place the column at the map's bottom start in the side-panel layout, above the MapLibre logo
- [x] 2.3 Give the side panel's list bottom content padding for the button, while planning and navigating
- [x] 2.4 Check that the lock screen's hold-to-stop button takes Stop's new place in landscape (by the code: the side panel shows `StopFab`, which shows the hold button over the lock screen; not checked on a locked emulator)
- [x] 2.5 `./gradlew spotlessApply` and `./gradlew :apps:android:assembleDebug`

## 3. Checks

- [x] 3.1 Add to `openspec/checked-by-hand.md` under `map-planning`: "Unfolded with a route", "Navigating beside the side panel" and "Camera beside the screen", with how each is checked; update the lines of "Landscape", "Navigate in landscape" and "Stop in landscape on Android" if they name the old place
- [x] 3.2 Check on iOS with a throwaway UI test that opens the demo route: Duo fully open in portrait and folded in portrait (the maintainer clicks the postures), and the iPhone 18 Pro in landscape, planning and navigating; recheck "Navigate stands out" and "Panel pulled far up" in portrait; record the results
- [x] 3.3 Check on the Android emulator in landscape and at `wm size 1840x2208`, planning and navigating, and record the results
- [x] 3.4 Add a CHANGELOG entry under Unreleased in CHANGELOG.md, .de, .nl and .fr, saying the buttons moved in landscape
- [x] 3.5 Run `./gradlew check` and `./gradlew checkScenarios -Pchange=buttons-within-thumb-reach`
