## MODIFIED Requirements

### Requirement: Plan by clicking knots
Clicking a knot SHALL change the route as tapping it does in the apps (see `map-planning` "Plan by tapping knots"), with the route computed by the same rules as in the apps, so the same waypoints on the same data give the same route in the planner and in the apps.

#### Scenario: Start, end and a stop
- **WHEN** the visitor clicks 02 in Siegburg, then 73, then 83, which lies between them
- **THEN** the route goes 02 → 83 → 73, along the same knots the apps find for these waypoints

#### Scenario: Double click on a waypoint
- **WHEN** the visitor clicks the start knot twice
- **THEN** the route stays as it was, and the note for the start opens

## ADDED Requirements

### Requirement: Note for a clicked waypoint
Clicking a knot, spot or place that is a waypoint of a route SHALL open the planner's note for it as the apps do (see `map-planning` "Note for a tapped waypoint"), without changing the route: the role it has selected, the other roles, and "Remove from route". Each choice SHALL be one edit that Undo takes back; Remove SHALL close the note. The note SHALL go away as the note after a click does.

#### Scenario: Note for a clicked stop
- **WHEN** the route is 02 → 83 → 73 and the visitor clicks 83
- **THEN** the route stays the same, and the note says "83 is a stop" and offers the start, the end and "Remove from route"

#### Scenario: Remove in the planner's note
- **WHEN** the route is 02 → 83 → 73, the visitor clicks 83 and chooses "Remove from route"
- **THEN** the waypoints are 02 and 73, the note is gone, and Undo brings back 02 → 83 → 73
