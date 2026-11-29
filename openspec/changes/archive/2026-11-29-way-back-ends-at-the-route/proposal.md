## Why

On the ride of 29 November the maintainer left the route near Rheidt, on the leg 19 → 15, towards the Rhine bank. The app told them to turn back, then left, where right was correct. A replay on the real data of the area confirms it. The guided way back goes to a fixed point: the point of the course nearest to the rider in a straight line. From the bank, only paths heading south lead back. So the way follows a road beside the route, meets the route further ahead, and then turns left back north for 400–600 m beside the route to that fixed point. The rider is sent against the riding direction and isn't told to turn onto the route where they meet it.

## What Changes

- While off route, the guided way back ends where it first reaches the course of the leg ahead of the last place on the route. It no longer ends at the point picked by straight-line nearness. Among the points where it can reach the course, the way takes the one where the way plus the course from there to the next knot is shortest.
- Where the guided way meets the course, the turn onto the course in the riding direction is told like any turn on the way, e.g. "In 90 m, turn right", before "Back on route".
- The replayed ride near Rheidt becomes a recorded real ride (`RealRideTest`) that pins the new behaviour.

## Out of scope

- The dashed straight line while there is no guided way: its target stays as in "Way to the route on the map".
- The way to the start, the way of a route point, and the way to the next knot without courses. They keep going to their point.
- Hiking routes, which have no guided way.
- Planning the route anew while off route.
- Telling the rider the joining point's name or distance along the route.

## Capabilities

### New Capabilities

### Modified Capabilities
- `knot-navigation`: "Guided way back to the route" ends the way where it reaches the course ahead, and tells the turn onto it.
- `path-routing`: a way can end on any of a stretch of course points instead of one point.

## Impact

- `modules/core`: `PathRouter` gets a search to a stretch of course, with each target point weighted by the course from there to the next knot. `WayGuide`/`NavigationSession` ask for it while off route with courses. The way gets the first metres of the course appended, so `turns` tells the turn onto it.
- `WaySearch` carries the course stretch; the apps run the search through the same core call, so `AppViewModel` and `AppModel` need at most a signature change.
- Tests: `PathRouterTest`, `NavigationSessionTest`, and a new real ride `rhine-rheidt-bank` on the `rhine-luelsdorf` cut-out. Existing real rides that go off route may record different ways and must be reviewed.
