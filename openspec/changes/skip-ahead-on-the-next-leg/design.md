# Design

## Context

- **On route:** `distanceToCourse` measures to the courses of the current leg and its neighbors, signpost branches included. A rider on the leg after the next knot is therefore on route: no off-route notice, and no guided way.
- **Passing and skipping:** only coming within 30 m of a knot (`passedRouteIndex`, `entered`) moves navigation on. Passing a later knot skips ahead.
- **The header on the next leg:** the distance to the next knot is the route's distance from the rider's place on the current leg. Beyond the leg's end it is 0 m.
- **Off route:** coming back within 30 m of any of those courses gives "Back on route, next <next knot>" (`followCourse`).
- **Notices for passing:** `passKnot` gives `nextNotice` for the knot after the passed one. Stops are waypoints with `WaypointRole.STOP`, either knots or route points (`spotAt`, `isRoutePoint`).

## Goals / Non-Goals

**Goals:**
- Riding along the leg after the next knot moves navigation on within 50 m.
- Skipped stops are said, whichever way they were skipped.

**Non-Goals:**
- **Skipping more than one knot on a leg's course:** riding 50 m along a leg further ahead is off route anyway, and the guided way leads back.
- **Changing what counts as on route.**

## Decisions

### 1. A watch on the next leg's course

**Approach:** a small state in `NavigationState`, `nextLegPlace`: the place along the next leg's course (the leg from the next knot to the one after it) where the rider first came within 30 m of it.
- **Watching:** while the rider is within 30 m of that course and more than 30 m from the current leg's course and its signpost branches, each fix compares their place along it with `nextLegPlace`.
- **Skipping:** at 50 m or more ahead of it, the next knot counts as passed (`passKnot(nextIndex, fix)`), with the notice for the knot after it.
- **Starting anew:** coming away from the course (more than 30 m), or back near the current leg's course, clears it. A place that falls below `nextLegPlace` starts it anew from there, so riding the other way never adds up to 50 m.
- **Not before the start** (`onTheWayToStart`) and not on the last leg; route points' straight lines have no course to watch.

**Why 50 m and "away from the current leg's course":**
- 50 m rules out crossing the next leg or a fix that jumps onto it, as the scenario "Shortly on the next leg" asks.
- Where the next leg runs along the current one (out-and-back legs, or a knot in the middle of a road), the rider is near the current course, so nothing is skipped. They pass the knot as now.

**Alternative:** treat the next leg as off route, so the guided way leads back to 80. Rejected: the maintainer wants a missed knot that is only passed through to be skipped, not to be led back to it.

### 2. Off route: wait for the skip instead of "Back on route"

**Approach:** in `followCourse`, coming back within 30 m of the next leg's course only, away from the current leg's course, doesn't end being off route. The watch of decision 1 runs, and the skip then ends being off route with its notice. Leaving the course again before 50 m keeps the rider off route, as before.

**Trade-off:** the off-route header and the guided way stay up to about 10 s longer there. In return, there are no two notices ("Back on route, next 80", then "Next 79") in a row.

### 3. The skipped stop's words lead the notice

**Approach:**
- `passKnot` knows the knots between the old next knot and the passed one. If any of them is a stop, the notice's text and speech start with "Stop 80 skipped." ("Stop skipped." for a route point), followed by the usual notice.
- With two skipped stops, the first is named, which is rare enough.
- New `Texts` and `Speech` entries in English, German, Dutch and French. The notice's kind stays `NEXT`, so the apps show and speak it as before.

**Why one notice:** two notices queue behind each other and the second may come late. One sentence says both things at once.

**Recordings that changed (task 1.4):** two navigation replays on the synthetic network change, and both now do what this requirement asks.
- `detour`: the rider comes back onto the route after 12, on the leg 12 → 31. Before, the app said "Back on route, next 12" there and kept 12 as the next knot until arriving at 31. Now the rider stays off route for two more fixes, then gets "Next 31" and the reminder for 31.
- `repeated-and-gaps`: after a minute without positions, the next fix lands 100 m beyond 45, which the line from the last fix no longer passes. Before, 45 stayed next with "At 45 follow 12, 0 m" up to the end of the ride. Now 45 is skipped 80 m along the leg 45 → 12 with "Next 12, then 31".

**Passing a later knot while off route:** a skipped stop then leads the usual "Back on route" notice, e.g. "Stop 45 skipped. Back on route, next 31". The scenario's "Stop 80 skipped. Next 01" is the case on route, e.g. after a gap in positions, which the test uses.

## Risks / Trade-offs

- **[Risk]** A rider who leaves the route on purpose and rides 50 m along the next leg's course, meaning to go back to 80, gets 80 skipped. → For knots only passed through, that is the wish. For stops, the notice says so. There's no way back to a skipped knot short of planning again.
- **[Risk]** A loop whose next leg crosses the current leg at a sharp angle. → The rider is near the current course at the crossing, and 50 m along the next leg away from it would take them off the current one anyway.
- **[Risk]** Recordings: no replay or real ride joins the next leg without passing its knot, so none should change. Any that does shows a case to check.
