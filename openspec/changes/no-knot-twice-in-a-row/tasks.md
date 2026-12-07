# Tasks

## 1. Core

- [x] 1.1 `PlanningSession`: a private `withoutRepeats` that drops a waypoint equal to the one before. Apply it in `planned` (at the top), `removeWaypoint` and the companion's `start`, and let `moveWaypoint` go through `planned` (`copy` only ever gets fewer than two waypoints).
- [x] 1.2 `MapFeatures.closeLine`: leave out lines with fewer than two distinct points, and return `null` when none is left.

## 2. Tests

- [x] 2.1 `PlanningTest`: tests named after "End of a round trip moved to the top", "Only stop of a round trip removed", "Stop between equal waypoints removed" and "Round trip stays".
- [x] 2.2 `PlanningTest` (or the `RouteSnapshot` tests): "Stored route with a knot twice in a row", restored from the JSON the exploration saved (07, 07, 92, 69), and "Knot gone between two equal waypoints", including that 30 is reported as left out.
- [x] 2.3 Route link test: "Route link with a knot twice in a row", reading the exploration's link text `# Test / - 07 <id> / - 07 / - 92` through `RouteLink` and `RouteFile`, which gives 07 → 92.
- [x] 2.4 A test of many random edits (taps, moves, removes, reverse, back to start) on a small network, checking that no two neighbouring waypoints are equal.
- [x] 2.5 A `MapFeatures` test: `closeLine` of a route with a leg from a knot to itself writes no line with fewer than two points.
- [x] 2.6 Run the existing reorder and Undo tests unchanged.

## 3. Checks

- [x] 3.1 iOS simulator: drag the end of a round trip to the top, and open the link `https://knoopbyknoop.com/route/#%23%20Test%0A-%2007%2026811827%0A-%2007%0A-%2092%0A` with `xcrun simctl openurl`. The app keeps running and shows the route without the repeat.
- [x] 3.2 iOS simulator: start the app with the stored route 07, 07, 92, 69 saved by the exploration. It starts and shows 07 → 92 → 69.
- [x] 3.3 Android emulator and web planner: open the same link. The route is 07 → 92 and nothing crashes.
- [x] 3.4 `openspec/checked-by-hand.md`: nothing to add, as every scenario has a test; the app running on the devices is recorded in 3.1 to 3.3 (checked 2026-12-07: the drag and the stored route in the simulator, a Köln link `- 96 <id> / - 96 / - 51` on the emulator; `simctl openurl` now opens links in Safari, where the live web planner showed 07 → 92)
- [x] 3.5 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`: a route with a knot twice in a row, from a link, a file or a drag, no longer crashes the app.
- [x] 3.6 `./gradlew check` and `./gradlew checkScenarios -Pchange=no-knot-twice-in-a-row`.
