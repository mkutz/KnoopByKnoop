## MODIFIED Requirements

### Requirement: Passing a knot
A knot SHALL count as passed when the rider comes within 30 m of it, of any of the nodes it is tagged on. With the network's courses, while on route, the next knot SHALL count as passed only once the rider has also come along the course of the leg to it, or of one of its signposts, to within 30 m of the course's end, where that end is at the node they came near; the place along the course SHALL be followed as the rider rides, so being near the knot on a bridge or ramp above or beside it does not count. Passing the next knot SHALL make the knot after it the next knot and SHALL be announced with the next two knots, e.g. "Next 12, then 31". When the rider comes within 30 m of several consecutive knots of the route at once, all of them SHALL count as passed, and one announcement SHALL name the knot after the last of them.

#### Scenario: Passing the next knot
- **WHEN** the rider heading to 45 on the route 24, 45, 12, 31 comes within 30 m of 45
- **THEN** 12 becomes the next knot and the app says "Next 12, then 31"

#### Scenario: Riding close to a knot without passing it
- **WHEN** the rider passes 80 m away from the next knot on a parallel road
- **THEN** the knot does not count as passed

#### Scenario: Round trip
- **WHEN** the route is a round trip 24, 45, 12, 24 and the rider starts navigation at 24
- **THEN** 45 is the next knot, and reaching 24 again only counts as arriving after 45 and 12 were passed

#### Scenario: Passing a double knot
- **WHEN** the rider heading to 45 on the route 24, 45, 46, 12, with 46 10 m after 45, comes within 30 m of both 45 and 46 at once
- **THEN** both count as passed, 12 becomes the next knot, and the app says "Next 12" once, without a notice for 46

#### Scenario: Riding on after a double knot
- **WHEN** the rider passed the double knot 45, 46 and rides on towards 12
- **THEN** the distance to 12 counts down and the rider's place on the progress strip moves on

#### Scenario: Passing a merged knot at its other node
- **WHEN** knot 45 of the route 24, 45, 12, 31 is tagged on two nodes 195 m apart, and the rider heading to 45 comes within 30 m of the node that is not the knot's position on the map
- **THEN** 12 becomes the next knot and the app says "Next 12, then 31"

#### Scenario: Passing a merged knot that is not on the route
- **WHEN** knot 77, not on the route, is tagged on two nodes, and the rider heading to 45 comes within 30 m of the node that is not 77's position on the map
- **THEN** the app says "Off route, next 45" with the distance and direction to 45

#### Scenario: On the bridge above the knot
- **WHEN** the rider heading to 83 rides over a bridge that passes within 20 m of 83, and the course goes on over the bridge and down a ramp to 83
- **THEN** 83 does not count as passed on the bridge, and counts as passed when they come down the ramp to it, with "Next 15" then

#### Scenario: Passing on the course
- **WHEN** the rider heading to 45 follows the course of the leg and comes within 30 m of 45
- **THEN** 45 counts as passed as before

#### Scenario: Passing off route
- **WHEN** the rider is off route and comes within 30 m of the next knot 45 by another way
- **THEN** 45 counts as passed, as it is not on the course that is followed
