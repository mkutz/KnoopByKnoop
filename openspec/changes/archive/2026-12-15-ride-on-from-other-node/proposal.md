# Proposal

## Why

On the route Siegburg → Bonn, riding on correctly after knot 79 gives a false "Wrong direction, turn around, next 01", and "Back on route, next 01" about 60 m later. A scripted ride along the planned course on the data of 2026-11-29 shows it (found 2026-12-11, before the maintainer's test ride):
- **79 is a merged knot:** it is tagged on two nodes about 265 m apart. The node on the map is A, to the south; B is to the north.
- **The course from 80 really ends at B**, the signpost for that direction. As the pipeline draws merged knots, it is extended in a straight line from B to A, where the courses on to 01 and to 80 start.
- **At B, 79 counts as passed**, as "Passing a merged knot at its other node" asks, and the app says "Next 01, then 73". That is right: at 02 in Siegburg, riders never come near the knot's main node.
- **The wrong-way check then starts from A, not from B.** While the rider rides on from B towards A, still on the previous course, they are counted as up to 267 m back from the knot just passed. After about 100 m the app says they ride the wrong way.

"Riding the wrong way" only asks for the warning when the rider has ridden back away from the knot just passed. Riding on from B towards A is not that, so the code is wrong against the spec, which doesn't say where a merged knot counts as passed.

## What Changes

- **On the previous course, the wrong-way check counts from where the rider passed the knot**, not from the end of the course. At a merged knot's other node, that is the place along the previous course where it was passed.
- **Riding on along the rest of that course** towards the knot's main node, or onto the next leg, is not riding the wrong way.
- **Riding back from the other node** along the previous course by 150 m or more is still told as the wrong way.
- **Unchanged:**
  - where and when a knot counts as passed, and its notice ("Next 01, then 73" at B);
  - knots passed at the end of the course, as most are.

Out of scope:
- **The straight extension from a merged knot's other node to its main node** in the pipeline's courses. It stays, because the courses of the next legs start at the main node and the map draws the route through it.
- **Which node of a merged knot the map shows**, the reminder distance, and the distance to the next knot, which still count to the main node.
- **The reminder "79 ahead"** before B, which already counts to the nearest node.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`: "Riding the wrong way" gets a scenario for riding on from a merged knot's other node, and its wording says the previous course counts back from where the knot was passed.

## Impact

- **Core:** `Navigation.watchingBack`, and where the place of passing a knot is kept (`passKnot`, `NavigationState`).
- **Tests:**
  - a unit test in `NavigationTest` on the merged-knot network of "Passing a merged knot at its other node", riding on along the extended course;
  - a scripted real ride through 79 Siegburg → Bonn in `RealRideTest`, on a new cut-out of the published data.
  - The other real-ride and navigation-replay recordings should not change.
- **Apps:** no changes; the header and notices come from the core.
