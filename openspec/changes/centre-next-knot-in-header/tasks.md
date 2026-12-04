# Tasks

## 1. Core

- [ ] 1.1 Add `time` to `HeaderRow.Far` and `HeaderRow.End`, from the navigation's pace and `RouteProgress.formatDuration`; none on `Close`
- [ ] 1.2 Screen-reader texts in English, German, Dutch and French: far "Next 83, 1.6 km, about 6 min" without the knot after next, the end "31 is the end, 900 m, about 3 min"
- [ ] 1.3 Tests in `NavigationTest` for "Far from the next knot", "Next knot is the end", "Coming close" (no time when close), "Far from the next knot with a screen reader" and "End with a screen reader"; check that "Next knot in the middle of the route", "Knot right after the last one" and "Distance to the first knot" still pass
- [ ] 1.4 Check that the notification and the Live Activity still show the knot after next (`far from the next knot outside the app in every language` stays green)

## 2. Android

- [ ] 2.1 `HeaderRowView.kt`: three slots, with the distance right-aligned on the left and the time below it, the next knot centred at one size, the arrow and sign plate on the right only when close
- [ ] 2.2 Large text sizes: the existing fallback with the distance and time below the badges
- [ ] 2.3 Check on the emulator with a replayed ride: the knot stays in place from far to close, in English and German, at default and largest text

## 3. iOS

- [ ] 3.1 `HeaderRowView.swift`: the same layout, with digits of equal width
- [ ] 3.2 `ViewThatFits` fallback for the largest text sizes
- [ ] 3.3 Check in the simulator with a replayed ride, as on Android, and with VoiceOver

## 4. Scenarios, changelog and finish

- [ ] 4.1 `openspec/checked-by-hand.md`: "Next knot stays in place", "Same layout in every language", "Next knot at the largest text size", "Number to follow at the largest text size" and "Number to follow at the default text size", with how each is checked
- [ ] 4.2 Changelog entry under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [ ] 4.3 `./gradlew check` and `./gradlew checkScenarios -Pchange=centre-next-knot-in-header`
