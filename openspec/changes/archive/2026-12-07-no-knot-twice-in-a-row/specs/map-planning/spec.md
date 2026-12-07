## ADDED Requirements

### Requirement: No waypoint twice in a row
A route SHALL never have the same waypoint twice in a row: whatever puts a waypoint next to itself, an edit, a route file or link, or a restored route, SHALL keep it once and keep the rest. A waypoint that comes back with others in between SHALL stay.

#### Scenario: End of a round trip moved to the top
- **WHEN** the route is the round trip 07 → 92 → 69 → 07 and the user moves the last 07 above the first
- **THEN** the waypoints are 07, 92 and 69, and the app keeps running

#### Scenario: Only stop of a round trip removed
- **WHEN** the route is the round trip 07 → 92 → 07 and the user removes 92
- **THEN** 07 is left as the only waypoint, the start

#### Scenario: Stop between equal waypoints removed
- **WHEN** the route is 42 → 98 → 42 → 43 and the user removes 98
- **THEN** the waypoints are 42 and 43

#### Scenario: Route link with a knot twice in a row
- **WHEN** the user opens a route link that lists the waypoints 07, 07 and 92
- **THEN** the route 07 → 92 is shown and the app keeps running

#### Scenario: Stored route with a knot twice in a row
- **WHEN** the app starts with a stored route 07, 07, 92, 69, as an earlier version could save
- **THEN** the route 07 → 92 → 69 is shown and the app keeps running

#### Scenario: Knot gone between two equal waypoints
- **WHEN** the stored route is 07 → 30 → 07 → 45 and knot 30 no longer exists after a data update
- **THEN** the waypoints are 07 and 45, and the user is told that 30 was left out

#### Scenario: Round trip stays
- **WHEN** the route is the round trip 12 → 30 → 12
- **THEN** the waypoints stay 12, 30 and 12
