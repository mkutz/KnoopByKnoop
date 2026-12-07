# Design

## Context

`PlanningSession` in the core holds the waypoints. The apps and the web planner never build a waypoint list themselves.

There are two ways in:
- Edits: `tap`, `startAt`, `endAt`, `stopAt`, `moveWaypoint`, `removeWaypoint`, `reversed`, `returnToStart` and others. Most go through the private `planned`. `moveWaypoint` goes through `Route.moveWaypoint` → `withRoute`. `removeWaypoint` goes through `planned`, or through `copy` when fewer than two waypoints are left.
- Routes from outside: the stored route at startup, Undo (`RouteHistory`), route files and links. All of them become a `RouteSnapshot`, and `RouteSnapshot.restore` hands them to `PlanningSession.start`. This is also where knots that no longer exist are left out.

Nothing removes a repeated waypoint today. `Route.plan` routes a leg from 07 to 07 as a path of one node.

`MapFeatures.closeLine` writes each leg's course as one line of a GeoJSON MultiLineString. That line goes into the place filter's `distance` expression, which iOS and Android apply. On iOS, `NSPredicate(mglJSONObject:)` throws on the one-point line and the app aborts. Android and the web planner were not tried.

## Goals / Non-Goals

**Goals:**
- One rule in the core: no waypoint equals the one before it, after any edit and after any restore.
- A stored route or Undo entry that already has a repeat, saved by 1.2.0, opens repaired instead of crashing.
- The places filter cannot be broken by a zero-length leg, whatever produced it.

**Non-Goals:**
- Telling the user about the merge, or keeping a round trip when its end is moved to the top.
- Changing how route files are written, or rejecting files.

## Decisions

### Drop repeats where waypoints are set, not where they are drawn

A private `withoutRepeats(waypoints)` in `PlanningSession` keeps a waypoint only if it differs from the one before. "Differs" uses `Knot` equality, so a route point counts as itself.

It is applied in:
- `planned`, at the top, so the "fewer than two" branch sees the result;
- `copy`;
- the companion's `start`, which covers restore, Undo, files and links;
- `moveWaypoint`, which goes through `planned` instead of `withRoute(route.moveWaypoint(...))`. `planned` already reuses the legs between unchanged waypoints through `Route.withWaypoints`, so known legs are not routed again.

If fewer than two waypoints are left, the session has no route and the one waypoint is the start. This matches "Removing one of two waypoints".

Alternatives considered:
- Rejecting the edit, e.g. refusing the drop. That would need platform code in three planners for a rare move, and it does nothing for files, links and stored routes.
- Doing it in `Route.plan`. `Route.plan` requires two waypoints and could be left with one, and the session's `waypoints` would still hold the repeat while the route is null.

### Make `closeLine` skip legs without length

`closeLine` leaves out a line with fewer than two distinct points. If no line is left, it returns `null`, which already means "no close places". This is a second guard: with the rule above no such leg should exist, but a crash loop is too costly to rest on one guard. A spot placed exactly on a knot could also make a leg without length.

### Tests in the core

- `PlanningTest` gets one test per scenario, named after it. The stored-route and link scenarios go through `RouteSnapshot` and `RouteFile` and `RouteLink`, as the apps use them.
- A further test runs many random edits (taps, moves, removes, reverse, back to start) on a small network and checks that no two neighbouring waypoints are equal.
- A `MapFeatures` test shows that `closeLine` writes no line with fewer than two points.
- The iOS crash itself is checked by hand: the link from the exploration, and the drag, in the simulator.

## Risks / Trade-offs

- **Moving the end of a round trip to the top silently ends the round trip.** It now gives 07, 92, 69. The rider sees the shorter route and can use Undo. A smarter reading, such as keeping it a round trip, is left out on purpose.
- **Changing `moveWaypoint` to `planned` affects every move.** The reorder tests in `PlanningTest` cover it, and the legs are still reused.
- **Android and web may never have crashed.** They get the same rule anyway, so all three planners agree on the waypoints a file or link gives.
