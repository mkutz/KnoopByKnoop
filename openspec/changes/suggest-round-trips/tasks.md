# Tasks

## 1. Core

- [x] 1.1 `RoundTrips.kt`: the search of design.md (circles, penalised paths without ferries, cut spurs, ranking) giving up to three loops for a start and a length, or the closest one marked as not fitting. Tests in `RoundTripsTest` on small synthetic networks for the scenarios "Round trip from a route point", "Same suggestions again", "Clearly different loops", "Figure of eight comes last", "Start at a river", "Network too coarse" and "Knot without a loop". Verify: `./gradlew :modules:core:jvmTest :modules:core:iosSimulatorArm64Test`.
- [x] 1.2 Turn a loop into the fewest waypoints, check it against `Route.plan`, and give the `PlanningSession` for a suggestion. Tests: "Stops hold the loop", "Taken round trip" (a session that is a round trip, with movable stops) and "Undo a taken round trip" with `RouteHistory`. Verify: `./gradlew :modules:core:jvmTest`.
- [x] 1.3 A JVM test on the real area `lohmar-siegburg` for "Round trips around a knot" (`veluwe-43` has no loop), with a length that fits inside the cut-out if 40 km does not, marked `// Scenario: Round trips around a knot`. Verify: `./gradlew :modules:core:jvmTest`.

## 2. Android

- [x] 2.1 `AppViewModel`: `roundTrips` state (lengths offered, suggestions, which one is shown), searched off the main thread, with an older search discarded. It ends on take, close, map tap, back, Clear, Undo, network switch and opening a route. Taking goes through the normal edit. Verify: `./gradlew :apps:android:assembleDebug`, and on the emulator take a 40 km loop from 02 in Siegburg, then Undo.
- [x] 2.2 `PlannerScreen`: the "Round trip" button of the panel with a start, the lengths, the suggestion with next, previous, take and close, and the messages for closest and none. Strings in `values`, `values-de`, `values-nl`, `values-fr`. Verify: on the emulator in all four languages, at 360 dp and the largest text size.

## 3. iOS

- [x] 3.1 `AppModel` and `PlannerView`: the same as 2.1 and 2.2 in the sheet, with texts in `Localizable.xcstrings` (four languages). Verify: `xcodegen --spec apps/ios/project.yml`, a simulator build, and the same steps in the simulator.

## 4. Hand checks and release notes

- [x] 4.1 `openspec/checked-by-hand.md` under `map-planning`: how each scenario of "Round trip from a length", "Choosing a suggested round trip" and "No fitting round trip" is checked on the devices, and the changed "Start set" and "End chosen first" where they are listed. Verify: `./gradlew checkScenarios -Pchange=suggest-round-trips` lists nothing missing.
- [ ] 4.2 Measure the time from choosing 60 km to the first suggestion on the Pixel and the iPhone, in a dense area, for cycling and hiking (20 km). Verify: under one second each, and the numbers noted in design.md.
- [x] 4.3 An entry under "Unreleased" in `CHANGELOG.md`, `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md` (create the section if missing). Verify: `./gradlew check`.

## 5. Final checks

- [x] 5.1 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 5.2 Run `./gradlew checkScenarios -Pchange=suggest-round-trips`. Verify: it passes.

## Workflow follow-up

- Ride or walk at least one suggestion before archiving, to judge shared stretches and how nice the loops are.
- Then consider the web planner as its own change.
