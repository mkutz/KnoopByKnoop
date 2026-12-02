# Spec Delta

## ADDED Requirements

### Requirement: Suggested round trips
For a start, a knot or a route point, and a wanted length, the planner SHALL suggest up to three round trips from that start, the best first. Each SHALL be within 10% of the wanted length, and at most 10% of its length SHALL be on connections ridden more than once. A route point's way to the network SHALL count in the length, but not as ridden more than once.

#### Scenario: Round trips around a knot
- **WHEN** round trips of 40 km are wanted from a knot in a dense cycling network
- **THEN** one to three are suggested, each starting and ending at that knot, 36 to 44 km long, with at most 10% ridden more than once

#### Scenario: Round trip from a route point
- **WHEN** round trips are wanted from a route point 300 m away from the network
- **THEN** each suggestion starts and ends at the point, and its length includes the 300 m both ways

#### Scenario: Same suggestions again
- **WHEN** round trips of the same length are wanted twice from the same start on the same data
- **THEN** the suggestions are the same, in the same order

### Requirement: Different suggestions
Any two suggested round trips SHALL share less than half of the shorter one's length. A round trip that passes no knot twice, apart from its start, SHALL come before one that does.

#### Scenario: Clearly different loops
- **WHEN** two loops found for the same start share 60% of the shorter one's length
- **THEN** only the better one is suggested

#### Scenario: Figure of eight comes last
- **WHEN** one loop found passes knot 39 twice and another, less close to the wanted length, passes every knot once
- **THEN** the other is suggested first

### Requirement: No ferries in suggestions
A suggested round trip SHALL NOT include a ferry.

#### Scenario: Start at a river
- **WHEN** round trips are wanted from a knot next to a ferry, and the shortest loop of that length would cross the river with it
- **THEN** no suggestion uses the ferry

### Requirement: Closest round trip
Where no round trip is within 10% of the wanted length, the planner SHALL suggest only the one closest to it, marked as not fitting, still with at most 10% ridden more than once. Where there is none, it SHALL suggest nothing.

#### Scenario: Network too coarse
- **WHEN** round trips of 20 km are wanted where the smallest loop is 25 km
- **THEN** the 25 km loop is the only suggestion, marked as not fitting the wanted length

#### Scenario: Knot without a loop
- **WHEN** round trips are wanted from a knot without connections, or at the end of a dead end with no loop in reach
- **THEN** nothing is suggested

### Requirement: Suggestion as a route
A suggested round trip SHALL be a route from waypoints with the start as first and last waypoint. It SHALL have as few stops as are needed for the shortest paths between its waypoints to give exactly the suggested knots and length.

#### Scenario: Stops hold the loop
- **WHEN** a suggested round trip is planned again from its waypoints alone
- **THEN** the route has the same knots in the same order and the same length
