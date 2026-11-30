## Why

On the ride of 29 November, the app counted 83 as passed while the maintainer was still on the bridge above it: "reached it horizontally, but not vertically". It said "Next 15" before they had come down to the knot. They named 15 and "similar knots" as having the same problem. The iPhone log has "83 ahead" at 14:28:58 and "Next 15, then 19" at 14:29:24.

"Passing a knot" counts the next knot as passed within 30 m of it, measured on the flat map. A bridge or a ramp passing over or right beside a knot is within 30 m, so the knot is passed early, and the notices and the strip move on while the rider still has to get there.

## What Changes

- With the network's courses, the next knot counts as passed only when the rider is within 30 m of it **and** has come along the leg's course to within 30 m of its end. The course is followed continuously, as for "Riding the wrong way", so a place that jumps from the bridge to the course below does not count.
- Off route, without courses, and for skipping ahead to a later knot, passing stays as now: within 30 m.
- A knot with several signposts is passed at the end of any of its signpost courses, as now.

## Out of scope

- Using bridge and tunnel data from the pipeline (the parked `show-route-on-bridges`).
- Knots not on the route passed from a bridge, which can give a false "Off route". It is noted, and judged after riding with this change.
- Arrival at the end, and route points: the same rule applies to them through "Navigating with route points", but no new scenarios are added for them.
- Changing the 30 m radius.

## Capabilities

### New Capabilities

### Modified Capabilities
- `knot-navigation`: "Passing a knot" needs progress along the course with courses.

## Impact

- `modules/core` `Navigation`: the pass check for the next knot (`passKnot`/`entered`) also requires the continuous place on the current course to be within 30 m of the leg's end, or of a signpost course's end. It reuses the place tracking and jump guard of `watchingDirection`.
- `pipeline cut` of a new or wider real area with 83 and the bridge, if `rhine-luelsdorf` doesn't hold the leg 27 → 83 with the bridge. A real ride reproduces the early pass first.
- Recorded rides in `RealRideTest` and `NavigationReplayTest` may change where a knot is passed a few metres later. These are reviewed.
