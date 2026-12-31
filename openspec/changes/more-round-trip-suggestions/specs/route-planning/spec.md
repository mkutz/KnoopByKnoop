# Spec Delta

## MODIFIED Requirements

### Requirement: Suggested round trips
For a start, a knot or a route point, and a wanted length, the planner SHALL suggest up to three round trips from that start, the best first. Those within 10% of the wanted length SHALL come first. Where they are fewer than three, others within 30% SHALL follow, the closest to the wanted length first except as in "Different suggestions", marked as not fitting. At most 10% of each one's length SHALL be on connections ridden more than once. A route point's way to the network SHALL count in the length, but not as ridden more than once.

#### Scenario: Round trips around a knot
- **WHEN** round trips of 40 km are wanted from a knot in a dense cycling network
- **THEN** one to three are suggested, each starting and ending at that knot, 28 to 52 km long, those of 36 to 44 km first, with at most 10% ridden more than once

#### Scenario: Round trip from a route point
- **WHEN** round trips are wanted from a route point 300 m away from the network
- **THEN** each suggestion starts and ends at the point, and its length includes the 300 m both ways

#### Scenario: Same suggestions again
- **WHEN** round trips of the same length are wanted twice from the same start on the same data
- **THEN** the suggestions are the same, in the same order

#### Scenario: Filled up with other lengths
- **WHEN** round trips of 20 km are wanted, and clearly different loops of 20, 24 and 25 km are found
- **THEN** all three are suggested in this order, and those of 24 and 25 km are marked as not fitting

#### Scenario: Enough that fit
- **WHEN** three clearly different loops within 10% of the wanted length are found, and another that is 15% longer
- **THEN** only the three are suggested

#### Scenario: Too far off to fill up
- **WHEN** round trips of 20 km are wanted, and only loops of 20 and 27 km are found
- **THEN** only the one of 20 km is suggested

### Requirement: Different suggestions
Any two suggested round trips SHALL share less than half of the shorter one's length. Among those that fit the wanted length, and among those that don't, a round trip that passes no knot twice, apart from its start, SHALL come before one that does.

#### Scenario: Clearly different loops
- **WHEN** two loops found for the same start share 60% of the shorter one's length
- **THEN** only the better one is suggested

#### Scenario: Figure of eight comes last
- **WHEN** one loop found passes knot 39 twice and another, less close to the wanted length but within 10% of it, passes every knot once
- **THEN** the other is suggested first

#### Scenario: Fitting figure of eight before another length
- **WHEN** round trips of 20 km are wanted, one loop found is 20 km long and passes knot 39 twice, and another is 24 km long and passes every knot once
- **THEN** the one of 20 km is suggested first

### Requirement: Closest round trip
Where no round trip is within 30% of the wanted length, the planner SHALL suggest only the one closest to it, marked as not fitting, still with at most 10% ridden more than once. Where there is none, it SHALL suggest nothing.

#### Scenario: Network too coarse
- **WHEN** round trips of 20 km are wanted where the smallest loop is 27 km
- **THEN** the 27 km loop is the only suggestion, marked as not fitting the wanted length

#### Scenario: Knot without a loop
- **WHEN** round trips are wanted from a knot without connections, or at the end of a dead end with no loop in reach
- **THEN** nothing is suggested
