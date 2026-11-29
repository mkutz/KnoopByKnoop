# Tasks

## 1. Router

- [x] 1.1 `PathRouter`: a way to a stretch of course (points with their distance along and the leg's length), with targets on the path segments near points every 25 m. Each target's offset cost adds the rest of the leg from there. Tests in `PathRouterTest` on a small synthetic network: `Meeting the course ahead - …`, `Weighted by the rest of the route - …` and `Stretch out of reach - …`. Verify: `./gradlew :modules:core:jvmTest --tests 'com.knoopbyknoop.core.PathRouterTest'`.
- [x] 1.2 The found way gets the first 40 m of the course in the riding direction appended, so its turns include the turn onto the course, without counting the stretch in its remaining distance. Test in `PathRouterTest`: a way meeting a southward course from the west has RIGHT as its last turn.

## 2. Navigation

- [x] 2.1 `WaySearch` carries the course stretch after the last place on the route (`Navigation`/`RouteProgress` give it with the leg), off route with courses and after the first knot. Otherwise it carries none, and the point as now. `WayFinder.way` passes it on. `SearchBounds` cover the stretch up to the `rejoinAhead` point plus 1 km. Tests in `NavigationSessionTest`: `Road beside the route - …` on a synthetic network, `Turn onto the route - …` (the notice "In 90 m, turn right", then "Back on route") and `Shortest way plus route - …`. Verify: `./gradlew :modules:core:jvmTest`.
- [x] 2.2 Real ride `rhine-rheidt-bank.ride` on `rhine-luelsdorf`: route 19 (252053445) → 15 (248902813), the course up to 3.7 km before 15, then by path to the bank (50.79537, 7.03303), south-east along it (50.79300, 7.03450; 50.79150, 7.03600) and back by the way given. Test `Rhine at Rheidt along the bank` in `RealRideTest`, marked `// Scenario: Road beside the route`. Record it, and check that no way has a LEFT back north beside the course. Verify: `./gradlew :modules:core:jvmTest --tests 'com.knoopbyknoop.core.RealRideTest'`.
- [x] 2.3 Record the other real rides again where they change. Review each difference: only where ways end and an added last turn are expected. Note the reviewed rides in the commit message.

## 3. Apps

- [x] 3.1 Android `NavigationService` and iOS `Navigator.swift` build with the new `WaySearch`. Verify: `./gradlew :apps:android:assembleDebug`, and `xcodegen --spec apps/ios/project.yml` plus `xcodebuild build` for the simulator.
- [x] 3.2 Hand check in `openspec/checked-by-hand.md` under `knot-navigation`: a mocked ride on the emulator (the Rheidt fixes of the real ride sent with `adb emu geo fix`), the guided way meets the route and the notification says the turn onto it. Next ride: the maintainer leaves the route towards a river bank once. Done 2026-11-29 on the emulator: along the bank path the notification showed ↱ onto the route ahead ("↱ 730 m · 810 m"), never a turn back north. Its scenarios all have tests, so no line in `checked-by-hand.md`, which only takes scenarios of the main specs.

## 4. Release notes and checks

- [x] 4.1 A line under "## Unreleased" in `CHANGELOG.md` (create the section if missing): off route, the way back now ends where it meets the route ahead and tells the turn onto it, instead of leading back along the route to its nearest point. Verify: `grep -n "Unreleased" -A6 CHANGELOG.md`.
- [x] 4.2 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 4.3 Run `./gradlew checkScenarios -Pchange=way-back-ends-at-the-route`. Verify: it passes.
