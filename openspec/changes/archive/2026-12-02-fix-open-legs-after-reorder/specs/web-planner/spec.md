# Spec Delta

## MODIFIED Requirements

### Requirement: Route summary in the planner
The panel SHALL show the route's total distance as soon as the route is complete, and in the route list each waypoint's distance from the start. Between two waypoints, the list SHALL show the leg's length and the knots it passes, in riding order, folded into one line that opens to a row for each with its distance from the start. An opened leg SHALL stay open as long as the same two waypoints follow each other, and no leg SHALL open unless the visitor opens it.

#### Scenario: Distance and knots
- **WHEN** the route 02 → 83 is complete
- **THEN** the panel shows its distance in kilometres, and between 02 and 83 the leg's length and the knots it passes in riding order

#### Scenario: Distance to a waypoint
- **WHEN** the route 02 → 83 → 73 is complete
- **THEN** 83 shows the length of the leg 02 → 83 as its distance from the start, and 73 the whole route's

#### Scenario: Opened leg after a reorder
- **WHEN** the route is 02 → 83 → 73, the visitor opens the leg 02 → 83, and then moves 73 above 83
- **THEN** no leg is open, as 02 and 83 no longer follow each other; moving 73 back opens the leg 02 → 83 again
