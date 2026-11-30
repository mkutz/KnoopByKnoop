## Context

`Navigation.watchingDirection(place, fix)` takes the current leg's course `courses[nextIndex - 1]` and keeps a `DirectionWatch`:
- `furthestPlace` and `furthestFix`: the furthest place reached on that course.
- `lowestPlace`, used once the warning is on.
- `wrongWay`.

If the fix is more than `ON_COURSE_METERS` (30 m) from that course, the watch does nothing. `followCourse` counts the previous, current and next leg's courses as on route (`distanceToCourse`), so a rider riding back along the previous leg is neither warned nor off route.

The iPhone's log of 29 November shows it:
- 15:13:15 "Wrong direction": the rider was still on the ferry leg's start.
- 15:13:55 "Back on route".
- Silence until 15:37 "Off route, 3.3 km to the west", while they rode back along 19 → 20 at COARSE precision.

## Goals / Non-Goals

**Goals:**
- Warn about riding back along the previous leg, with the current leg's thresholds and texts.
- Keep out-and-back routes and short turn-backs at a signpost quiet.

**Non-Goals:**
- Watching legs further back.
- New notices, headers or texts.

## Decisions

**A second watch on the previous leg, measured backwards from the knot just passed.** When the rider passes a knot, a `DirectionWatch` for the previous course starts at its end (the knot's place on it) with `furthestPlace` = its length. The current watch's rule is mirrored on the previous course. Riding back along it lowers the place. When the place is `WRONG_WAY_METERS` below `furthestPlace`, with `WRONG_WAY_MOVED_METERS` straight from `furthestFix`, the wrong-way notice for the next knot is given. It is the same `wrongWayNotice()`, and `wrongWay` turns on, so header, outside-the-app views and precision work unchanged. "Turned around" is `place >= lowestPlace + TURNED_AROUND_METERS` on that course and gives `backOnRouteNotice(nextIndex)`, as now.
- *Alternative: count the previous course as off route.* That brings back the flicker at knots that `distanceToCourse` avoids, and it says "Off route" when the rider is on the route's path. Rejected.

**Only where the current course isn't close.** The previous watch acts only while the fix is more than 30 m from the current leg's course. On an out-and-back route the two courses lie on each other, so the current leg wins, as in "On the way back of an out-and-back route". Near the knot, where both courses meet, the current watch decides too.

**It starts at the knot just passed.** Coming onto the previous course, the furthest place is the knot's own place and position, so the first position after the knot already counts towards the 150 m.

**Its lifetime.** The previous watch is dropped:
- when the rider gets onto the current course and has ridden 50 m along it,
- when they pass the next knot,
- and on off route, as `directionWatch = null` does now.

It keeps the place-jump guard (`PLACE_JUMP_RATIO`) of the current watch for courses that double back.

## Risks / Trade-offs

- [A course leaving a knot the way it came in for a few metres, e.g. a signpost across the road] → the 150 m and 100 m thresholds stay. "Just past a knot and back" pins 100 m as quiet.
- [Coarse fixes with the screen off, 100 m apart] → the first coarse fix after riding back 150 m warns. The warning asks for FINE precision. The ride of 29 November had COARSE fixes every 100 m, enough to trigger it within the first few minutes.
- [Real rides recorded before] → `RealRideTest` texts change only where a rider rides back past a knot. Reviewed one by one.
