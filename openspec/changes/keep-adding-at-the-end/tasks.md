# Tasks

## 1. Core

- [ ] 1.1 `PlanningSession.tap(knot, atEnd)` and `placed(point, atEnd)`: with `atEnd` on a route that is not a round trip, the knot or point becomes the new end (`endAt`); otherwise as now. `TapOptions.canLock`, false for a round trip. Tests in `PlanningTest`: `// Scenario: Taps go to the end while locked` (three taps that "where it fits" makes stops become the ends in turn), `// Scenario: No lock on a round trip`, and a tap on a waypoint while locked changes nothing. Verify: `./gradlew :modules:core:jvmTest`.

## 2. Android

- [ ] 2.1 `AppViewModel`: `addingAtEnd` in the state. The lock in the note runs the end choice if needed, then sets it. Taps and "Add to route" pass it to the core. It is cleared on unlock, Clear, opening a route, Back to start or a round trip after an edit, a network switch, and Navigate. Verify: `./gradlew :apps:android:assembleDebug`.
- [ ] 2.2 `PlannerScreen`: the lock toggle right of End in `TapNoteCard` (hidden without `canLock`), and the panel line "Adding at the end" with ✕ above the knots. Strings in `values`, `values-de`, `values-nl`, `values-fr`. Verify: on the emulator, plan 02 → 28 → 27 → 15 → 12 near Siegburg/Bonn, tap 13, lock, tap 14, 30, 29. The waypoints end 12, 13, 14, 30, 29, and the panel line is shown until ✕.

## 3. iOS

- [ ] 3.1 `AppModel` and `PlannerView`: the same as 2.1 and 2.2, with `lock`/`lock.open` symbols in the note's glass and texts in `Localizable.xcstrings` (four languages). Verify: `xcodegen`, `xcodebuild build` for the simulator, and the same taps in the simulator.

## 4. Web planner

- [ ] 4.1 `Planner.addingAtEnd`, cleared as in 2.1 and on reload (never saved). `PlannerPage`: the lock button with `aria-pressed` in the note, and the panel line with its unlock button. Texts in `website/content/{en,de,nl,fr}/planner.properties`. Tests in `PlannerTest`: `Locked in the planner - …` and `Lock gone after a reload - …`. Verify: `./gradlew :web:jsTest` and `./gradlew :website:test`.

## 5. Hand checks, release notes and checks

- [ ] 5.1 `openspec/checked-by-hand.md` under `map-planning`: "Lock turned on", "A single stop while locked", "Unlocked from the panel" and "Lock ends with the route", on the emulator, in the simulator and on the phones. Verify: `./gradlew checkScenarios -Pchange=keep-adding-at-the-end` lists no missing scenario.
- [ ] 5.2 A line under "## Unreleased" in `CHANGELOG.md` (create the section if missing): after a tap, the note's lock keeps adding knots at the end, for planning a way back in riding order, in the apps and the web planner. Verify: `grep -n "Unreleased" -A6 CHANGELOG.md`.
- [ ] 5.3 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [ ] 5.4 Run `./gradlew checkScenarios -Pchange=keep-adding-at-the-end`. Verify: it passes.

## Workflow follow-up

- Apply after `add-planner-tap-note`, as the web planner part builds on its note. Archive `add-project-website`, `add-web-planner` and `add-planner-tap-note` before this change.
