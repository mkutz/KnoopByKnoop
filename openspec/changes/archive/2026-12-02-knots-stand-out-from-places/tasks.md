# Tasks

## 1. Spike and core

- [x] 1.1 Check where `["distance", <line>]` works: a throwaway page with MapLibre GL JS 6.18 colouring places near a line (layout, paint, filter and sort key work), and MapLibre Native's documentation, which names filters only; the filter split is recorded in design.md, the native filters are verified in 3.2 and 4.2, and the throwaway page is removed
- [x] 1.2 In `PlaceKind`, add `OUTLINE_ZOOM = 15.0`, `DOTS_LAYER_ID = "places-dots"`, `closeMeters(network)` from the named constants (5 min, 16 and 4.5 km/h, 1.3), `darkColour` per kind, and the icon expression per image prefix (grey or coloured) and the close/far filters for a close line (close layers empty without a route); extend `PlaceKindTest`: `names only close up` checks 14, 15 and 16; `closeMeters` gives about 513 m cycling and 144 m hiking (`// Scenario: Places close to a cycling route`, `// Scenario: Places close to a hiking route`); the icon expressions give `place-<kind>`, `place-grey-<kind>`, `place-dot-<kind>` and `place-dot-grey-<kind>` per layer, and the close and far filters hold the route's line and `closeMeters` (`// Scenario: Dots at zoom 14`, `// Scenario: Places in a town`); verify with `./gradlew :modules:core:jvmTest --tests '*PlaceKindTest*'`
- [x] 1.3 In `MapFeatures`, add the route's close line: courses joined and simplified with a 20 m tolerance; test that every course point is within 20 m of the line, that a 150 km route stays under 3000 points, and that a changed route gives a new line (`// Scenario: Colours follow the route`); verify with `./gradlew :modules:core:jvmTest`
- [x] 1.4 Extend `place discs stay clear of the knots' sign colours and the route` (Scenario: Distinct from knots) to the dark tints, and add `Places on the dark map ...`: each `darkColour` reaches 3:1 against `#2A2C2A` and each `colour` 3:1 against white; verify with the core test run

## 2. Web planner

- [x] 2.1 In `Badges.kt`, draw the grey and coloured dots, the grey and coloured outlined discs (white or `#2A2C2A`, 0.8 of the knot plate) and `place-chosen-<kind>`, and give corner symbols a 1 px white edge on both maps, as the apps have; verify by loading the local planner at zoom 14, 15 and 16 in light and dark against the "Three states" boards
- [x] 2.2 In `MapView.kt`, add the `places-dots` layer (14–15), limit `places` to 15–16, add the `-close` copies of the place layers and set their filters from the route's close line whenever the route changes, query all place layers in a 14 px box and take the nearest place by position, and let `showOffer` draw `place-chosen-<kind>` for a place and the flag for a spot; verify in the local planner: places along a route through Siegburg are coloured and the others grey, moving a stop moves the colours, clicking beside a dot at zoom 14 opens the card and fills the place until the card closes
- [x] 2.3 Run `./gradlew :web:jsTest` and `./gradlew :web:jsBrowserProductionWebpack` and verify both succeed

## 3. Android

- [x] 3.1 In `PlaceIcons.kt`, draw the grey and coloured dots and discs and the chosen bitmap per appearance from `PlaceKind`; the corner symbol already has its white edge (`drawCornerSymbol`); verify with `./gradlew :apps:android:assembleDebug`
- [x] 3.2 In `NetworkMap.kt`, add the `places-dots` layer with the same room-keeping as the other place layers, limit `places` to 15–16, add the `-close` copies and update their filters on route changes, add the dot layer to `placeAt`, and draw the chosen place instead of the flag; verify on the emulator (`ANDROID_SERIAL=emulator-5554`) in light and dark at zoom 14, 15 and 16 in Troisdorf with and without a route, tapping a dot and a disc, and panning smoothly along a 150 km route

## 4. iOS

- [x] 4.1 In `PlaceIcons.swift`, draw the grey and coloured dots and discs and the chosen image per appearance; the corner symbol already has its white edge; verify with an Xcode build of the app
- [x] 4.2 In `NetworkMapView.swift`, add the `places-dots` layer, limit `places` to 15–16, add the `-close` copies and update their filters on route changes, add the dot layer to `place(at:in:)`, and draw the chosen place instead of the flag; verify in the simulator in light and dark at zoom 14, 15 and 16 in Troisdorf with and without a route, tapping a dot and a disc

## 5. Checks, docs and release notes

- [x] 5.1 Add to `openspec/checked-by-hand.md` under `map-planning` the scenarios no unit test checks: Place on the route filled, Tapping a dot, Chosen place filled, Start on the dark map, Corner symbol on the light map — on the devices and in the planner, light and dark; keep the existing lines for Places while navigating and Knot next to a café, and drop the one for Places on the dark map, which now has a test; verify with `./gradlew checkScenarios`
- [x] 5.2 Add an entry to the Unreleased section of `CHANGELOG.md` and its German, Dutch and French versions (create the section where missing); verify `./gradlew check` passes the changelog check
- [x] 5.3 Run `./gradlew spotlessApply check` and `./gradlew checkScenarios -Pchange=knots-stand-out-from-places`, and verify both pass

## Workflow follow-up

- Check on the next ride that the coloured places along the route are the ones worth a detour, and that the grey ones are still findable; tune the five minutes if not.
- Retake the store screenshots that show places with the next release.
- Archive the change.
