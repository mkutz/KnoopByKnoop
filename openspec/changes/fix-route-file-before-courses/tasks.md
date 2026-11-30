# Tasks

## 1. Core

- [x] 1.1 `RouteFile.differsFrom` returns `false` for a route that isn't `RouteSummary.Complete`; update its KDoc. Test `// Scenario: Incomplete route not compared` in `RouteFileTest`: a file home flag → 02 → 28 → home flag, restored without reattaching (so the flags can't join), is not reported as differing. The existing "Route different from the list" test still passes. Verify: `./gradlew :modules:core:jvmTest --tests 'com.knoopbyknoop.core.RouteFileTest'`.

## 2. Apps

- [x] 2.1 Android `AppViewModel`: `openPendingRouteFile` waits while the loaded network has no courses but `state.status.hasGeometry` says they are installed. `addCourses` calls it after its reattach, and also where reading the courses fails. Verify: `./gradlew :apps:android:assembleDebug`, then on the emulator: plan cycling, `am force-stop`, then open a `.knoop` file with a home flag at both ends (as in the maintainer's file of 29 November) with `am start`. The whole route shows with no message.
- [x] 2.2 iOS `AppModel`: the same in `openPendingRouteFile` and `addCourses` (courses installed: `status.hasGeometry`). Verify: `xcodegen` and `xcodebuild build` for the simulator. Then `simctl terminate` and `simctl openurl` with the same file as a route link: the whole route shows with no message.
- [x] 2.3 Add "Opened before the courses" to `openspec/checked-by-hand.md` under `route-sharing`: on the emulator and in the simulator as in 2.1 and 2.2, and on the iPhone (or the iOS app on the Mac) by opening a file with a home flag while the app is closed. Verify: `./gradlew checkScenarios -Pchange=fix-route-file-before-courses` lists no missing scenario.

## 3. Release notes and checks

- [x] 3.1 Add a line under "## Unreleased" in `CHANGELOG.md` (create the section if it is missing): a route file or link starting or ending at a flag, opened while the app was closed, no longer says the route differs from the file's list or shows "No route" first. Verify: `grep -n "Unreleased" -A5 CHANGELOG.md` shows it.
- [x] 3.2 `./gradlew check` passes.
- [x] 3.3 Run `./gradlew checkScenarios -Pchange=fix-route-file-before-courses`. Verify: it passes.
