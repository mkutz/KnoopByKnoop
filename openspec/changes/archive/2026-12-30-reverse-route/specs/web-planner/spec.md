## MODIFIED Requirements

### Requirement: Edit the waypoints
The panel SHALL list the waypoints in riding order with their badges drawn as on the map, their numbers and towns. The visitor SHALL be able to remove a waypoint, move it to another place in the list by dragging its handle or with the arrow keys on it, return to the start for a round trip, reverse the route as in the apps (see `map-planning` "Reverse the route"), and clear the route. While a waypoint is dragged, the others SHALL slide aside to show where it lands.

#### Scenario: Reorder by dragging
- **WHEN** the route is 02 → 83 → 73 and the visitor drags 73 above 83
- **THEN** the route becomes 02 → 73 → 83

#### Scenario: Reorder by keys
- **WHEN** the route is 02 → 83 → 73 and the visitor presses the up arrow on the handle of 73
- **THEN** the route becomes 02 → 73 → 83

#### Scenario: Round trip in the planner
- **WHEN** the visitor chooses to return to the start on the route 02 → 83
- **THEN** the route becomes the round trip 02 → 83 → 02

#### Scenario: Reverse in the planner
- **WHEN** the route is 02 → 83 → 73 and the visitor chooses Reverse
- **THEN** the route becomes 73 → 83 → 02, and Undo brings back 02 → 83 → 73

#### Scenario: Reverse a round trip in the planner
- **WHEN** the route is the round trip 02 → 83 → 73 → 02 and the visitor chooses Reverse
- **THEN** the route becomes the round trip 02 → 73 → 83 → 02
