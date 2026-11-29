## ADDED Requirements

### Requirement: A way to a stretch of course
The router SHALL find a way from a place to any one of the points of a stretch of course, each point weighted by how far the route goes on from it, and SHALL end the way at the point where the way's cost plus that weight is lowest. It SHALL end where the way first reaches that point, without passing it and coming back along the course.

#### Scenario: Meeting the course ahead
- **WHEN** the only paths from the rider lead to a road that meets the stretch 500 m beyond its point nearest the rider, and the stretch goes on in the same direction
- **THEN** the way ends where the road meets the stretch

#### Scenario: Weighted by the rest of the route
- **WHEN** one point of the stretch is 100 m nearer by path than another but the route goes on 400 m further from it
- **THEN** the way ends at the other point

#### Scenario: Stretch out of reach
- **WHEN** no point of the stretch is within 200 m of a usable path connected to the rider
- **THEN** no way is found, as in "No way found"
