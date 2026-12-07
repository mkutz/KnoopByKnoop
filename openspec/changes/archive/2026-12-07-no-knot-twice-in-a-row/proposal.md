# Proposal

## Why

Exploring the iOS planner on 2026-12-06 crashed the app. A route ended up with one waypoint twice in a row (07, 07, 92, …), and the app then crashed on every launch, because the route is restored at startup. The crash is in the filter that splits places into near-route and far ones: a leg from a knot to itself has a line with fewer than two points, and MapLibre cannot parse the filter built from it.

There are three ways in:
- dragging a round trip's end to the top of the list;
- removing the only stop between two equal waypoints, such as 92 from 07 → 92 → 07;
- opening a route file or route link that lists a knot twice in a row.

The link case is the worst: one tap on a link anyone can send puts the receiving app in a crash loop, and only a reinstall gets it out. That throws away the planned route. The place filter shipped in 1.2.0, which is still on the test tracks, so this has to be fixed before 1.2.0 is promoted.

## What Changes

- A route never has the same waypoint twice in a row. When an edit would put a waypoint next to itself, it is kept once. This covers moving a waypoint, removing one, opening a route file or link, restoring the stored route at startup, and taking an edit back with Undo.
- The fix lives in the shared core, so Android and the web planner are covered too, wherever a doubled waypoint reaches them.
- A route already stored with a waypoint twice in a row is repaired when the app starts. An app that is crash-looping now recovers with the update.
- The line used for the places filter leaves out legs that have no length. A route with such a leg can no longer crash the map, whatever produced it.
- Nothing changes when a knot appears twice but not in a row. A round trip 07 → … → 07 and a route through the same knot twice stay as they are.

## Out of scope

- Telling the user that a doubled waypoint was merged. The route just shows the waypoint once.
- Keeping a round trip a round trip when its end is dragged to the top. The result is the route that is left: 07, 92, … without the way back.
- Other observations from the same exploration: the search marker opening a neighbouring place, the order of search hits, round-trip roles in the note after a tap, and Undo after opening an identical file. These stay in the exploration log as candidates for changes of their own.
- Checking route files for other kinds of bad content.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `map-planning`: a new requirement, "No waypoint twice in a row". It covers moving, removing, restoring, Undo and opening a route file or link, and leaves a knot that comes back later in the route alone.

## Impact

- `modules/core`:
  - `PlanningSession`: every way waypoints are set (`start`, `planned`, `moveWaypoint`, `removeWaypoint`) drops a waypoint that repeats the one before.
  - `MapFeatures.closeLine` skips lines with fewer than two distinct points.
- Tests: `PlanningTest` and a `MapFeatures` test.
- iOS, Android and web get the fix through the core. No platform code changes are expected, apart from checking that the iOS crash is gone.
- Changelogs in four languages.
