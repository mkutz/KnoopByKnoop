# Tasks

## 1. Core

- [x] 1.1 Add `PlanningSession.canReverse` (a route with a start and an end exists), next to `canReturnToStart`
- [x] 1.2 Tests in `PlanningTest.kt`: `Reverse a route`, `Reverse a round trip` (start and end stay 14), `Reverse a taken suggestion` (in `RoundTripsTest`: a suggestion on the grid, reversed, same start and length), `Reverse with a route point` (a flag and a named route point swap ends and keep their names), `No Reverse without a route` (`canReverse` false with only a start)
- [x] 1.3 Test `Course for the other direction` on the synthetic 28–02 network with a course back in `RouteDirectionsTest`: 28 → 02 reversed runs on the `backward` way
- [x] 1.4 Test `Undo Reverse` in `RouteHistoryTest.kt`: the edit recorded before and after `reversed()` is taken back to 12 → 30 → 45

## 2. Android

- [x] 2.1 Add `ic_action_reverse` (Material Symbols swap_vert, 20 dp) and the string `reverse` in `values`, `values-de`, `values-nl`, `values-fr` ("Reverse", "Umkehren", "Omdraaien", "Inverser")
- [x] 2.2 `AppViewModel.reverse()`: `state.session?.takeIf { it.canReverse }?.let { edit(it.reversed()) }`
- [x] 2.3 In the `PlannerScreen.kt` action row, an `IconAction` Reverse after Back to start, shown when `session.canReverse && !state.navigating`; include it in the row's early-return condition
- [x] 2.4 Check the row at 360 dp (`wm size 1080x2400`, `wm density 480`) for a non-round route after an edit and for a round trip, also with the largest font; apply the fallbacks of design decision 4 if it overflows (2026-12-29: at 360 dp a non-round route after an edit squeezed the network symbol; a third row choice with 4 dp gaps fits all seven, checked on the emulator; the round trip fits with 8 dp)

## 3. iOS

- [x] 3.1 `AppModel.reverse()`: `change(edit: true) { $0.canReverse ? $0.reversed() : nil }`
- [x] 3.2 In `PlannerView.actionRow`, an `IconAction(title: "Reverse", systemImage: "arrow.up.arrow.down")` after Back to start, when `session.canReverse` and not navigating; include it in the row's condition
- [x] 3.3 Add "Reverse" to the string catalog with German, Dutch and French
- [x] 3.4 Check the row on a 375 pt iPhone in the simulator, non-round route after an edit and round trip (2026-12-29: no 375 pt runtime installed; on the iPhone 17e, 390 pt, a non-round route after an edit shows Back to start with its label, Reverse, Share, Clear and Undo in one row, before the download symbols came; a third choice with 4 pt gaps is there as on Android. Tapping Reverse on iOS not checked in the simulator)

## 4. Web planner

- [x] 4.1 `Planner.reverse()` through `edit`, like `returnToStart()`
- [x] 4.2 In `PlannerPage.kt`, a Reverse button in `div.actions` after Back to start, when `session.canReverse`; the text "reverse" in `website/content/{en,de,nl,fr}/planner.properties`
- [x] 4.3 Tests in `web/src/jsTest/.../PlannerTest.kt`: `Reverse in the planner` (73 → 83 → 02, Undo brings back 02 → 83 → 73) and `Reverse a round trip in the planner`

## 5. Specs checked by hand and release notes

- [x] 5.1 Add to `openspec/checked-by-hand.md`: `No Reverse while navigating`, `Reverse with a screen reader`, `Round trip on a narrow phone` (360 dp emulator, 375 pt iPhone), with how they are checked; extend the existing lines for `Icon buttons with a screen reader` and `Back to start on a narrow phone` with Reverse (`Navigate stands out` names no icon buttons in its check)
- [x] 5.2 Changelog entry under Unreleased in `CHANGELOG.md`, `.de`, `.nl`, `.fr`: a Reverse button in the panel turns the route around, round trips included, in both apps and the web planner
- [x] 5.3 `./gradlew spotlessApply` and `./gradlew check`
- [x] 5.4 Run `./gradlew checkScenarios -Pchange=reverse-route`

## 6. Found on the iPhone

- [x] 6.1 `canReverse` false for a route that reads the same both ways (A → B → A tapped Reverse and nothing happened); test `No Reverse for there and back` in `PlanningTest.kt`
