# Spec Delta

## ADDED Requirements

### Requirement: Skipping ahead on the next leg
With the network's courses, a rider who has ridden at least 50 m along the course of the leg after the next knot, in the route's direction, within 30 m of it and away from the current leg's course, SHALL be taken on as if the next knot was passed, also when off route. Before the start of the route is reached, this SHALL NOT apply.

#### Scenario: Joining the next leg
- **WHEN** the rider heading to 80 on the route 81, 80, 79, 01 comes onto the course of 80 → 79 without passing 80, and rides 50 m along it towards 79
- **THEN** 79 becomes the next knot and the app says "Next 79, then 01"

#### Scenario: Joining the next leg from off route
- **WHEN** the rider heading to 80 is off route, comes back within 30 m of the course of 80 → 79 and rides 50 m along it towards 79
- **THEN** 79 becomes the next knot and the app says "Next 79, then 01", without "Back on route, next 80"

#### Scenario: Shortly on the next leg
- **WHEN** the rider heading to 80 crosses the course of 80 → 79, or rides 30 m along it and leaves it again, without passing 80
- **THEN** 80 stays the next knot

#### Scenario: On the next leg the other way
- **WHEN** the route goes 02 → 01 → 02 on the same road, and the rider heading to 01 rides along the road towards 01
- **THEN** 01 stays the next knot until they pass it, as the leg 01 → 02 runs the other way

#### Scenario: Not before the start
- **WHEN** the rider heading for the first knot 24 of the route 24, 45, 12 rides 50 m along the course of 24 → 45 without passing 24
- **THEN** 24 stays the next knot, as "Start on the route nearby" and the way to the start decide there

### Requirement: Skipped stops told
When a stop of the route is skipped, by passing a later knot or on the next leg's course, the notice for the knot after it SHALL start by saying that the stop was skipped, naming its number where it is a knot.

#### Scenario: Skipping a stop
- **WHEN** 80 is a stop of the route 81, 80, 79, 01, and the rider skips it by joining the course of 80 → 79, or by passing 79 without passing 80
- **THEN** the app says "Stop 80 skipped. Next 79, then 01", or "Stop 80 skipped. Next 01" after passing 79

#### Scenario: Skipping a stop at a route point
- **WHEN** the stop is a route point between 81 and 79, and the rider skips it by joining the course from it to 79
- **THEN** the app says "Stop skipped. Next 79, then 01"

#### Scenario: Skipped stop in the app's language
- **WHEN** the app is in German, Dutch or French and the rider skips the stop 80
- **THEN** the app says "Zwischenstopp 80 ausgelassen.", "Tussenstop 80 overgeslagen." or "Étape 80 sautée." before the usual notice
