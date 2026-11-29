## MODIFIED Requirements

### Requirement: Guided way back to the route
While navigating a cycling route and off route, the app SHALL find a way along suitable paths from the rider back to the route, as soon as the path data allows. With the network's courses and after the first knot, the way SHALL end on the course of the leg to the next knot, after the last place the rider was on the route, at the point where the way plus the course from there to the next knot is shortest; it SHALL NOT pass the course there and come back along it to another point. Where the way meets the course, the turn onto the course in the riding direction SHALL be told like any turn on the way. Without the courses or before the first knot, the way SHALL end at the end of the line in "Way to the route on the map". It SHALL NOT change the planned route and SHALL NOT need network access at that moment.

#### Scenario: Starting away from the route
- **WHEN** the rider starts navigating at home, off route, with the squares installed and 24 as the first knot
- **THEN** the app finds a way to 24 along suitable paths and guides the rider along it

#### Scenario: Wrong turn
- **WHEN** the rider left the course of the leg to 45 and is off route with the squares installed
- **THEN** the app finds a way to the course ahead of where they left it

#### Scenario: Road beside the route
- **WHEN** the rider on the leg 19 → 15 near Rheidt left the course towards the Rhine bank and rides south-east along the bank path, 250 m from the course, and the only paths back lead south along a road that meets the course 500 m further ahead
- **THEN** the way follows that road and ends where it meets the course, and does not turn left there to lead back north beside the route to the course point nearest the rider

#### Scenario: Turn onto the route
- **WHEN** the guided way meets the course from the west and the route goes on to the south
- **THEN** the app says "In 90 m, turn right" for that turn, once and about 100 m before it as for any turn on the way, and then "Back on route" as in "Off route"

#### Scenario: Shortest way plus route
- **WHEN** the way back could reach the course after 300 m at a point 2.0 km before the next knot, or after 200 m at a point the course reaches only after a 1.5 km loop, 2.6 km before the next knot
- **THEN** the way ends at the first point, as 300 m plus 2.0 km is shorter than 200 m plus 2.6 km

#### Scenario: Without courses
- **WHEN** the network's courses aren't installed and the rider is off route with the squares installed
- **THEN** the app finds a way to the next knot

#### Scenario: Path data arrives on the way
- **WHEN** the rider is off route without a way, and the squares between them and the target finish downloading
- **THEN** the app finds a way at the next location fix and guides the rider along it

#### Scenario: No way, no path data, far away or hiking
- **WHEN** no way can be found, the squares aren't installed, the target is more than 20 km away, or the route is a hiking route
- **THEN** off route works without a guided way, with the straight line, distance and compass direction

#### Scenario: Beyond the path data
- **WHEN** the rider is off route where no squares are installed, e.g. after starting 6 km from the route
- **THEN** off route works without a guided way, with the straight line, distance and compass direction

#### Scenario: Reaching the path data
- **WHEN** the same rider gets to where the squares are installed
- **THEN** the app finds a way and guides the rider along it, within 10 seconds

#### Scenario: Back on route with a guided way
- **WHEN** the rider following a guided way comes within 30 m of the course
- **THEN** the guided way ends, and the app says they are back on route, as in "Off route"

#### Scenario: Skipping ahead on the guided way
- **WHEN** the rider left the route on the leg to 45 and, following a guided way back, passes 12, a later knot of the route
- **THEN** the guided way ends and navigation continues from 12, as when skipping ahead; on a guided way to the start, passing a later knot does not skip ahead, see "Skipping ahead"
