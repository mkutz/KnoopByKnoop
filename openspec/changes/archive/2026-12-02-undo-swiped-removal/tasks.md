# Tasks

## 1. Android

- [x] 1.1 Confirm the cause: on the emulator, with a temporary `Log.d` in the rows' `onDismiss`, plan 3 waypoints, swipe the middle one away and choose Undo. Verify: the log shows `onDismiss` a second time right after Undo, for the restored row. Remove the log afterwards. If it doesn't fire twice, stop and revisit `design.md` before 1.2.
- [x] 1.2 `PlannerScreen.kt`: create each row's `SwipeToDismissBoxState` with `remember`, starting settled, instead of `rememberSwipeToDismissBoxState()`, keeping the row key and the dismiss directions as they are. Verify: `./gradlew :apps:android:assembleDebug`, then on the emulator (installed with `./gradlew :apps:android:installDebug`): with 12, 30, 45 (or any 3 waypoints), swipe the middle one away, choose Undo, it is back and stays; a second Undo takes back the edit before. The same for a place on the route.
- [x] 1.3 No crash from rows taking over swipe state: on the emulator, with 4 or more waypoints, swipe away the first, a middle and the last row one after another, then Undo three times. Verify: no crash (`adb logcat -b crash` empty) and the route is back as it was.

## 2. iOS

- [x] 2.1 In the simulator, plan 3 waypoints, delete the middle one with the row's minus control and Delete (the list is always in edit mode, so there is no swipe), choose Undo. Verify: it is back and stays. If not, find the cause in `PlannerView`/`AppModel`, fix it here, and check again.

## 3. Hand checks, release notes and checks

- [x] 3.1 `openspec/checked-by-hand.md` under `map-planning`: "Undo a swiped-away waypoint — on the emulator and in the simulator: plan 3 waypoints, remove the middle one (swipe on Android, minus control and Delete on iOS), Undo, it is back and stays; a second Undo takes back the edit before". Verify: `./gradlew checkScenarios -Pchange=undo-swiped-removal` lists no missing scenario.
- [x] 3.2 A line under "## Unreleased" in `CHANGELOG.md` (create the section if missing), and the same in `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md`: on Android, Undo now brings back a waypoint removed by swiping its row away. Verify: `./gradlew check` passes the changelog check in Specs.
- [x] 3.3 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 3.4 Run `./gradlew checkScenarios -Pchange=undo-swiped-removal`. Verify: it passes.
