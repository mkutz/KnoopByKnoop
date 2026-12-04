# Tasks

## 1. Core

- [x] 1.1 Add `time` to `HeaderRow.Far` and `HeaderRow.End`, from the navigation's pace and `RouteProgress.formatDuration`; none on `Close`
- [x] 1.2 Screen-reader texts in English, German, Dutch and French: far "Next 83, 1.6 km, about 6 min" without the knot after next, the end "31 is the end, 900 m, about 3 min"
- [x] 1.3 Tests in `NavigationTest` for "Far from the next knot", "Next knot is the end", "Coming close" (no time when close), "Far from the next knot with a screen reader" and "End with a screen reader"; check that "Next knot in the middle of the route", "Knot right after the last one" and "Distance to the first knot" still pass
- [x] 1.4 Check that the notification and the Live Activity still show the knot after next (`far from the next knot outside the app in every language` stays green)

## 2. Android

- [x] 2.1 `HeaderRowView.kt`: three slots, with the distance right-aligned on the left and the time below it, the next knot centred at one size, the arrow and sign plate on the right only when close
- [x] 2.2 Large text sizes: the existing fallback with the distance and time below the badges
- [x] 2.3 Check on the emulator with a replayed ride: the knot stays in place from far to close, in English and German, at default and largest text

## 3. iOS

- [x] 3.1 `HeaderRowView.swift`: the same layout, with digits of equal width
- [x] 3.2 `ViewThatFits` fallback for the largest text sizes
- [x] 3.3 Check in the simulator with a replayed ride, as on Android, and with VoiceOver

- [x] 3.4 Navigate (green) and Stop (red) as one round button at the foot of the map's button column, the panel without them (`NetworkMapView.swift`, `PlannerView.swift`, `PlannerActions.swift`)
- [x] 3.5 Check in the simulator: the knot in the middle, the plate with room, Navigate and Stop working, VoiceOver says "Navigate" and "Stop", the store screenshot test still finds `navigate` and `stop`
- [x] 3.6 The tap note below its knot, following it, left of the map's buttons, in both apps; the place card also left of them on iOS (`PlannerView.swift`, `NetworkMapView.swift`, `AppModel.swift`, `PlannerScreen.kt`, `NetworkMap.kt`, `AppViewModel.kt`)
- [x] 3.7 The same on the iPhone, on the maintainer's next ride
- [x] 3.8 Recenter's hidden state set only when it changes, after Recenter was seen drawn under Stop now and then (`NetworkMapView.swift`)

## 4. Scenarios, changelog and finish

- [x] 4.1 `openspec/checked-by-hand.md`: "Next knot stays in place", "Same layout in every language", "Next knot at the largest text size", "Number to follow at the largest text size" and "Number to follow at the default text size", with how each is checked
- [x] 4.2 Changelog entry under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [x] 4.3 `./gradlew check` and `./gradlew checkScenarios -Pchange=centre-next-knot-in-header`
