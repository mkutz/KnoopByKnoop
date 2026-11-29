## Context

While off route, `WayGuide.onFix` asks for a way to `Navigation.wayToRoute(fix)`. That is `RouteProgress.rejoinAhead`, a single point on the leg's course after the last place on the route, picked by straight distance (with a 100 m / 50 m preference for points that save more). `WaySearch(from, to, heading)` goes to the apps' threads. There, `WayFinder.way` runs `PathRouter.way(from, to, heading)`. The router starts from `candidates(from)` and ends at `candidates(to)`: the path segments within 200 m of that one point.

A replay on `rhine-luelsdorf`, on the leg 19 → 15 near Rheidt, with the rider leaving 3.7 km before 15 towards the bank, shows what happens. The way follows a road beside the route, reaches the course 400–600 m beyond the straight-line point, and turns left back north beside it to that point, e.g. "way 1468 m, LEFT at 498 m, LEFT at 916 m". The way's `turns` are computed along its own geometry, so the turn back is told correctly as the way goes. The way itself is wrong.

## Goals / Non-Goals

**Goals:**
- The guided way back ends where it first gets onto the course ahead, cheapest by way plus rest of the leg.
- The turn onto the course is told.
- The same search runs on both apps' way threads, unchanged in how often or where it runs.

**Non-Goals:**
- Changing the dashed line's target (`rejoinAhead`) without a guided way.
- Ways to the start, to route points, or without courses.

## Decisions

**The router searches to a stretch of course, not to a point.** `WaySearch` gets an optional `course: List<GeoPoint>` with `alongMeters` per point, and the remaining leg length. For it, `PathRouter` builds its targets from the path segments within `CONNECT_METERS` of the course points after the last place. It samples every 25 m, like the rejoin's candidates. Each target's `offsetCost` adds the course remaining from that point to the next knot. The router's search already stops at the cheapest settled target, so the way ends where way plus rest is lowest. It can't pass the course and come back, as that is never cheaper than ending at the first meeting.
- *Alternative: cut the found way where it first comes near the course.* Simpler, but the road beside the route runs within 30 m of the course for long stretches. A distance cut would end the way on that road, short of a real junction, and it can't pick a better joining point. Rejected.
- *Alternative: weight by straight distance as `rejoinAhead` does.* It is the cause. Rejected.

**Ties go to the first meeting, and the old target stays in.** The rest of the leg is weighted 0.9 per metre, below any path's cost per metre. Riding on along the course to a later point therefore never costs the same as ending where the way meets it, and the way ends at the first meeting. The `rejoinAhead` point's own targets (paths within 200 m, as before) are added with their rest. Where the path data lies more than 10 m off the drawn course, as near 02 in `siegburg-way-behind`, the way is never worse than the old way to that point. Such a way ends at the point without the course appended.

**`rejoinAhead` stays for the dashed line and for the search's bounds.** Its point is still the end of the dashed line before a way is found. It also seeds `SearchBounds`, so the search area doesn't grow along the whole leg: the bounds take the stretch from the last place to that point plus 1 km.

**The turn onto the course comes from the way itself.** The found way gets the first 40 m of the course in the riding direction appended, so `PathRouter.turns` sees the junction and tells, e.g., "In 90 m, turn right". "Back on route" still comes from `Navigation` within 30 m of the course, as now. The appended stretch is not counted in `remainingMeters` beyond the meeting point.

**The apps pass the search through.** `WayFinder.way(search)` already takes the `WaySearch`, so `NavigationService` (Android) and `Navigator.swift` (iOS) need no logic, only a rebuild.

## Risks / Trade-offs

- [More targets make each search slower] → targets are capped as `MAX_CANDIDATES` per sample point and sampled every 25 m within the bounds. Measured on the Rheidt replay with `visitedSteps` before and after; the ride's way searches must stay under 100 ms on the JVM.
- [Recorded real rides change] → every off-route ride in `real-rides/` is recorded again and its difference reviewed in the PR. Differences only in where ways end and in an added last turn are expected.
- [A course point reachable only over a path the course itself uses] → that is the normal case, the course runs on paths. The target partials are on those segments.
