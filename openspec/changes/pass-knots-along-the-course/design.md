## Context

`Navigation.passKnot`/`entered(fix, knot)` count the next knot as passed when the line from the previous precise fix to this fix comes within `PASS_RADIUS_METERS` (30 m) of any of the knot's `reachPositions`. It is purely 2-D. `watchingDirection` already follows a continuous place on the current leg's course, with a guard against jumps (`PLACE_JUMP_RATIO`, `PLACE_JUMP_METERS`) where a course doubles back past itself.

The iPhone log of 29 November has "83 ahead" at 14:28:58 and "Next 15, then 19" 26 s later, while the maintainer was on the bridge above 83. The geometry of that leg still has to be seen in the data: which bridge, and how the course reaches 83.

## Goals / Non-Goals

**Goals:**
- Don't pass the next knot from a bridge or ramp near it while the course still has to get there.
- Keep every current passing case: on the course, off route, skipping ahead, merged knots, signposts.

**Non-Goals:**
- Bridge or tunnel data, or heights.
- Off-route knots passed from a bridge.

## Decisions

**Passing the next knot needs the continuous course place near the end.** While on route with courses, `entered` for the next knot also requires that the followed place on the leg's course is within `PASS_RADIUS_METERS` of the course's length. The same applies to the signpost course whose end is at the node the rider came near. On a bridge above the knot, the nearest point of the course jumps from the bridge stretch to the end below. The jump guard keeps the followed place on the bridge stretch, so the knot isn't passed until the rider rides down to it.
- *Alternative: compare along-course distance with the straight distance.* It needs a threshold per geometry and is fragile at hairpins. Rejected.
- *Alternative: the pipeline's bridge stretches.* Exact, but it needs a data format change and new data on the phones first. Kept for `show-route-on-bridges`.

**A followed place, not the nearest place.** Today `place` is the nearest point on the course, filtered for jumps only in the direction watch. The pass check uses the direction watch's filtered place, which moves into `Navigation` state as `coursePlace`. It is kept for the current leg and reset at each knot.

**Unchanged where there's nothing to follow:**
- off route (no course followed),
- without courses,
- before the first knot,
- for later knots (skipping ahead),
- for a merged knot's other node, when the course doesn't end there.

**Reproduce first.** Task 1.1 cuts or reuses an area holding the leg to 83 and the bridge. It replays the ride from the course point before the bridge and records where 83 is passed today. If the course there doesn't pass under or over the knot as assumed, the change stops and the finding is reported.

## Risks / Trade-offs

- [A course whose end is more than 30 m from the knot's node, e.g. a knot node set beside the path] → only nodes at the course's end get the extra check; the 30 m around the end covers usual offsets. Checked across all knots of the published cycling data of 2026-11-23 in task 1.2: none of the 63,854 course ends of its 20,586 knots lies more than 30 m from all of its knot's nodes.
- [Coarse positions with the screen off, 100 m apart] → the followed place can lag. The check uses the line between fixes like `entered`, so a fix after the knot on the next leg's course also counts, via "Passing a double knot"-like handling: the knot is passed when the rider is on the next leg's course beyond it.
- [Recorded rides change] → reviewed; a pass a few metres later is expected.
