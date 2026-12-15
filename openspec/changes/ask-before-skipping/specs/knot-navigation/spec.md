# Spec Delta

## MODIFIED Requirements

### Requirement: Skipping ahead on the next leg
With the network's courses, a rider who has ridden at least 50 m along the course of the leg after the next knot, in the route's direction, within 30 m of it and away from the current leg's course, SHALL be asked whether to skip the next knot, also when off route, see "Question before skipping". Only the meters ridden SHALL count: where the place along the next leg's course jumps much further than the rider moved, the 50 m SHALL start anew from there. Before the start of the route is reached, this SHALL NOT apply.

#### Scenario: Joining the next leg
- **WHEN** the rider heading to 80 on the route 81, 80, 79, 01 comes onto the course of 80 → 79 without passing 80, rides 50 m along it towards 79, and doesn't answer the question
- **THEN** the app asks "Skip 80?", and 10 s later 79 becomes the next knot and the app says "Next 79, then 01"

#### Scenario: Joining the next leg from off route
- **WHEN** the rider heading to 80 is off route, comes back within 30 m of the course of 80 → 79, rides 50 m along it towards 79, and doesn't answer the question
- **THEN** the app asks "Skip 80?", and 10 s later 79 becomes the next knot and the app says "Next 79, then 01", without "Back on route, next 80"

#### Scenario: Shortly on the next leg
- **WHEN** the rider heading to 80 crosses the course of 80 → 79, or rides 30 m along it and leaves it again, without passing 80
- **THEN** 80 stays the next knot and the app doesn't ask

#### Scenario: On the next leg the other way
- **WHEN** the route goes 02 → 01 → 02 on the same road, and the rider heading to 01 rides along the road towards 01
- **THEN** 01 stays the next knot until they pass it, as the leg 01 → 02 runs the other way

#### Scenario: Not before the start
- **WHEN** the rider heading for the first knot 24 of the route 24, 45, 12 rides 50 m along the course of 24 → 45 without passing 24
- **THEN** 24 stays the next knot and the app doesn't ask, as "Start on the route nearby" and the way to the start decide there

#### Scenario: Jumping along the next leg
- **WHEN** the course of the leg after 80 passes close to itself, and between two positions a few meters apart the nearest place on it jumps from 32 m to 326 m along it
- **THEN** the app doesn't ask until the rider has ridden 50 m along the course from there

## ADDED Requirements

### Requirement: Question before skipping
When the rider may have skipped the next knot on the next leg's course, the app SHALL ask whether to skip it, on the screen with the choices to skip or keep it, and spoken. Without an answer it SHALL skip 10 s after asking. Coming back to the current leg's course, or passing a knot, first SHALL end the question without skipping. A kept knot SHALL NOT be asked about again until passed.

#### Scenario: Skipping without an answer
- **WHEN** the app has asked "Skip 80?" and the rider doesn't answer while riding on along the course of 80 → 79
- **THEN** 10 s after asking, 79 becomes the next knot with the usual notice, e.g. "Next 79, then 01", or "Stop 80 skipped. Next 79, then 01" where 80 is a stop

#### Scenario: Choosing to skip
- **WHEN** the app has asked "Skip 80?" and the rider chooses "Skip"
- **THEN** 79 becomes the next knot at once, with the usual notice

#### Scenario: Choosing to keep the knot
- **WHEN** the app has asked "Skip 80?" and the rider chooses "Keep 80", then rides on along the course of 80 → 79
- **THEN** 80 stays the next knot, and the app doesn't ask about 80 again until it is passed

#### Scenario: Back on the current leg before the answer
- **WHEN** the app has asked "Skip 80?" and, before the 10 s are up, the rider's position comes back within 30 m of the course of 81 → 80
- **THEN** the question goes away, and 80 stays the next knot

#### Scenario: Drifting beside a parallel next leg
- **WHEN** at 02 in the Netherlands on the route 51, 02, 07, the rider's positions drift 32 m off the course of 51 → 02 onto the parallel course of 02 → 07 for 50 m, the app asks "Skip 02?", and the rider chooses "Keep 02"
- **THEN** 02 stays the next knot, and the rider gets no "Wrong direction" while riding on to 02 as planned

#### Scenario: Question in the app's language
- **WHEN** the app is in German, Dutch or French and asks about 80
- **THEN** the question is "80 auslassen?", "80 overslaan?" or "Sauter le 80 ?", with the choices in the same language

#### Scenario: Question on the screen
- **WHEN** the app asks about 80 while the navigation screen is shown, on Android or iOS
- **THEN** the screen shows the question with "Skip" and "Keep 80" in the platform's own style, without covering the number to follow, and it goes away when the question ends
