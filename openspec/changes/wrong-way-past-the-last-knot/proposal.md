## Why

On the ride of 29 November, the Lülsdorf ferry (20 → 21) wasn't running. The maintainer turned back at 20 and rode back the way they came, along the course 19 → 20. The iPhone, still navigating the old route, said nothing for 23 minutes (15:14–15:37). It only said "Off route" once they left that course.

The cause is in the spec, and the code follows it:
- "Riding the wrong way" only watches the course of the current leg, which was the ferry 20 → 21.
- "Off route" counts the previous and the next leg's courses as on route, so the app doesn't flicker near a knot.

Riding back past the knot just passed therefore matches neither rule. It happens whenever a rider turns back right after a knot: a closed ferry, a blocked path, a café left behind.

## What Changes

- "Riding the wrong way" also applies on the course of the previous leg, right after passing a knot. Riding at least 150 m back along it, away from the knot just passed, and moving at least 100 m in a straight line from the furthest place reached, gives the same warning: "Wrong direction, turn around, next 21". The thresholds are those of the current leg.
- The warning ends as now: when the rider turns around and rides 50 m towards the knot, passes the next knot, or gets more than 100 m from the courses and is told they are off route.
- An out-and-back route (02 → 01 → 02), where the current leg runs back along the previous one, is still not warned about.

## Out of scope

- Legs before the previous one: riding back further than one knot is off route by distance, as now.
- Planning the route anew or offering to drop the closed ferry.
- Changing the thresholds of 150 m, 100 m and 50 m.
- Coarse positions with the screen off: the watch works with what positions arrive, as on the current leg.

## Capabilities

### New Capabilities

### Modified Capabilities
- `knot-navigation`: "Riding the wrong way" also covers the course of the previous leg after passing a knot.

## Impact

- `modules/core` `Navigation`: `watchingDirection` watches the previous leg's course too, while the rider is near it and not within 30 m of the current leg's course. `DirectionWatch` records which course it measures on.
- Precision: the wrong-way state already asks for FINE positions.
- Tests in `NavigationTest` (synthetic) and a real ride on `rhine-luelsdorf`: turning back at 20 along 19 → 20 with the ferry next.
- The apps show and speak the existing wrong-way notice and header, so they need no change.
