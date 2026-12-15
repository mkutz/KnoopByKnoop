# Design

## Context

- **Merged knots:** a knot tagged on several nodes within 500 m has one main position (the node with the lowest ID) and its `otherNodes`. The pipeline extends each course that ends at another node in a straight line to the main position (`NetworkExtraction`, see `pass-merged-knots`), so every course of the knot starts or ends there.
- **Passing:** near a node where no course of the leg ends, `reachedAlongCourse` doesn't decide, and coming within 30 m of any node passes the knot (`passedRouteIndex`, "Passing a merged knot at its other node"). `passKnot` keeps `passedKnot` and `passedAtMillis`, but not where along the course the knot was passed.
- **Wrong way on the previous course:** `watchingBack` measures the rider's place along the previous leg's course. Coming onto it, it starts a `DirectionWatch` at the knot's place, `route.offsets[leg + 1]` (the end of the course), with a made-up fix at the knot's main position. A rider at B is then 267 m "behind" the knot, and 267 m from that fix.
- **Measured at 79** (data of 2026-12-07): the course 80 → 79 is 1349 m long. It comes within 11 m of B at 1082 m, then runs 267 m straight to A, which is the extension. 79 → 01 and 79 → 80 start at A.

## Goals / Non-Goals

**Goals:**
- No wrong-way warning while riding on from a merged knot's other node along the rest of the previous course.
- A real wrong way from there is still told.
- Knots passed at the end of their course behave exactly as now, and their recordings don't change.

**Non-Goals:**
- **Passing:** no change to where or when knots are passed.
- **The pipeline's straight extension:** stays as it is.

## Decisions

### 1. Keep where along the previous course the knot was passed

**Approach:**
- `passKnot` stores `passedPlace` in `NavigationState`: the place along the route where the rider was when passing. That is the nearest place on the passed leg's course to the passing fix, or the course's end when the rider is within 30 m of it.
- The pass fix is kept with it.

**Why not recompute it in `watchingBack`:** by then the rider may be anywhere on the rest of the course, and the place at passing is gone.

### 2. The previous-course watch starts from there

**Approach:** in `watchingBack`, the first `DirectionWatch` on the previous course uses `passedPlace` and the pass fix, instead of the course's end and the knot's main position.

**Effect:**
- **Riding on from B towards A:** places rise above `passedPlace`, so the watch moves its furthest place along and says nothing.
- **Onto the next leg's course:** the current-leg watch takes over, as now.
- **Riding back from B by 150 m and 100 m in a straight line:** warned, as "Riding back from a merged knot's other node" asks.

**The first fix after passing (found on the real ride through 79):** the watch on the current leg used to start at the first fix after passing, at the place that fix projects to on the leg's course, even when the rider was still far from it. At 79 that place lies a little way along the course to 01, beyond the knot, so the previous-course watch never started from where 79 was passed. Now a watch that hasn't started, with the rider more than 30 m from the current course, starts at the knot and goes straight to the previous-course watch. The unit test's next leg runs straight away from 45, so the projection lands exactly on the knot there, and only the real ride shows the difference.

**Knots passed at the end:** `passedPlace` is the course's end there, so nothing changes. Passing within 30 m of the end counts as the end, so the threshold of "Just past a knot and back" doesn't shift by up to 30 m. The replay and real-ride recordings are the check.

**Alternative:** only pass a merged knot at the end of the course when a course of the leg ends at another of its nodes. Rejected: the course to 02 in Siegburg passes its other node and is extended to a main node riders never come near, so 02 would never pass again (the bug `pass-merged-knots` fixed).

### 3. The real ride on a cut-out with its own data date

**Approach:**
- A cut-out `bonn-79` around 79, 80 and 01 (about 50.728, 7.095 to 50.742, 7.12), from the currently published data. The area box goes into `real-areas/NOTICE`.
- A ride `79-from-80` along the drawn courses from 80 through 79 towards 01, recorded as text.
- The test "every area reads as the apps read it" checks each area's data date against the date listed for it in `NOTICE`, instead of 2026-11-08 for all of them.

**Why a new cut-out:** none of the existing areas reaches 79 (the Rhine area ends at 7.135 east and 50.755 north).

## Risks / Trade-offs

- **[Risk]** Another merged knot passed at its other node, where the rider then turns back along the course on purpose (e.g. a short out-and-back to the main position), is now warned only after 150 m from the other node. → That is what the requirement asks for any knot.
- **[Risk]** The published data needs to be downloaded for the cut-out. → Ask the maintainer before downloading. The data is the project's own publication.
