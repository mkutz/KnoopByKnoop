## ADDED Requirements

### Requirement: Ridden part of the route muted
While navigating, the part of the route the rider has already ridden SHALL be drawn thin and grey under the ridden track, so it does not read as route still ahead. A stretch the route rides again later in the other direction SHALL keep the route's colour until it is ridden.

#### Scenario: Way back on the same road
- **WHEN** the rider has ridden out along a road that the route rides back along later, and is now 3 km further on
- **THEN** the way out is thin grey under the blue track, and the way back beside it is still orange

#### Scenario: Muted part after navigation
- **WHEN** navigation ends
- **THEN** no part of the route is grey any more, and the route is drawn as while planning

### Requirement: Route knots above the position
While navigating, the badges of the route's knots and the next knot's ring SHALL be drawn above the rider's arrow and dot, so the rider sees the knot they are at. The arrow, larger than a badge, SHALL still show around it.

#### Scenario: At a knot
- **WHEN** the rider rides through knot 83 of the route, so their arrow lies on 83's badge
- **THEN** 83's badge is shown in full on top of the arrow, and the arrow's tip and tail show beside it

#### Scenario: Standing at the start
- **WHEN** the rider stands still at the route's start knot 27 after pressing Navigate
- **THEN** 27's badge is shown in full on top of the position dot, with the dot's blue around it

## MODIFIED Requirements

### Requirement: Ridden track
While navigating, the map SHALL show the track the rider has ridden since navigation started, as a line distinguishable from the planned route, drawn on top of it and narrower than it, so the ridden part of the route shows and the route stays visible at its edges, made from the location fixes navigation already uses. Fixes too inaccurate to place the rider SHALL NOT be part of the track. A fix SHALL be part of the track only when it is farther from the track's last point than the inaccuracies of both together, and at least 5 m. A fix that would mean riding faster than 15 m/s on a cycling route, or 4 m/s on a hiking route, since the track's last point SHALL NOT be part of the track, and a point the next fix comes straight back from SHALL be taken out of it. The track SHALL exist only while navigating.

#### Scenario: Detour
- **WHEN** the rider leaves the route for a detour and comes back to it
- **THEN** the map shows the detour as part of the ridden track, next to the planned route

#### Scenario: Inaccurate fix
- **WHEN** a fix is less accurate than 50 m
- **THEN** it is not added to the ridden track

#### Scenario: Navigation ends
- **WHEN** navigation ends by Stop or by arriving
- **THEN** the ridden track is gone from the map

#### Scenario: Screen off
- **WHEN** the rider navigates with the screen off and opens the app again
- **THEN** the ridden track includes the stretch ridden with the screen off, from the fixes taken then, without the location being sampled more often than before

#### Scenario: Riding along the route
- **WHEN** the rider has ridden the first 2 km of the route as planned
- **THEN** those 2 km show the blue track on a thin grey line with no orange beside it, and from the rider on the route is orange

#### Scenario: Standing with scattered fixes
- **WHEN** a hiker stands still for two minutes, with fixes accurate to 20 m that scatter up to 20 m around them
- **THEN** the track gets no new point

#### Scenario: Scatter while walking slowly
- **WHEN** a hiker walks 200 m straight east at 1.3 m/s, with fixes every 10 s accurate to 30 m that scatter up to 30 m to either side
- **THEN** the track's points are at least 60 m apart, and none of them lies west of the one before

#### Scenario: Impossible jump
- **WHEN** on a hiking route a fix lies 120 m from the track's last point, 10 s after it
- **THEN** it is not added to the ridden track

#### Scenario: Spike out and back
- **WHEN** on a cycling route a fix lands 80 m north of the track while riding east, and the next fix is back on the line further east
- **THEN** the track has no point 80 m north

#### Scenario: Out and back on the same path
- **WHEN** a cyclist rides 100 m off the route and back on the same path at 5 m/s, with a fix every 10 s
- **THEN** the ridden track shows the way out to its far end and back

#### Scenario: Riding fast with good fixes
- **WHEN** a cyclist rides at 8 m/s with fixes every second accurate to 5 m
- **THEN** the track has a point at least every 16 m along the way

### Requirement: Leg ahead on the map
While navigating, the map SHALL show the course to the next knot thick and with arrows, from the furthest place the rider has reached on it, and the rest of the route thin and without arrows. The arrows SHALL stay in their places on the course, and those the rider passes SHALL go. When a knot is passed, the course to the new next knot SHALL take its place. The ridden track SHALL stay on top of the route. Starting on the route nearby on a stretch the route uses in both directions, the plan SHALL start on its first use.

#### Scenario: Which way at a fork
- **WHEN** the rider nears a fork where the route also comes back on the other branch, with 28 as the next knot
- **THEN** only the course to 28 is thick and has arrows, so the map shows which way to go now

#### Scenario: Passing a knot
- **WHEN** the rider passes 28 with 27 as the new next knot
- **THEN** the course to 27 is thick and has arrows, and the course to 28 is thin

#### Scenario: Before the first knot
- **WHEN** the rider is off route before the first knot of the route
- **THEN** no course stands out, the route is thin, and the dashed line leads to the first knot

#### Scenario: Off route
- **WHEN** the rider is off route with 28 as the next knot
- **THEN** the course to 28 stays thick with its arrows

#### Scenario: Starting on a stretch used twice
- **WHEN** the rider starts on the route nearby on the round trip 02, 27, 02, which rides 02, 28, 27, 28, 02, on the course between 02 and 28, not at a knot
- **THEN** the plan starts there on the way out and 28 is the next knot, not 02 on the way back

#### Scenario: Ending navigation
- **WHEN** navigation ends
- **THEN** the route is drawn as while planning, with arrows along all of it

#### Scenario: Halfway along a leg
- **WHEN** the rider has ridden 1 km of the 2.5 km course to 28
- **THEN** the 1.5 km ahead are thick and orange with arrows, and the 1 km behind is thin grey under the blue track

#### Scenario: Turned back on a leg
- **WHEN** the rider has ridden 1 km toward 28 and then 200 m back along the course
- **THEN** the course stays thick from the furthest place reached, 1 km along it, and the 200 m back do not make it thick again

#### Scenario: Arrows stay on the course
- **WHEN** the rider rides 30 m further along the course to 28
- **THEN** the arrows ahead are at the same places on the course as before, and only the arrows within those 30 m are gone
