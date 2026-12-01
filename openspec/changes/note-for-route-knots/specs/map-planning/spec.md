## MODIFIED Requirements

### Requirement: Plan by tapping knots
Tapping a knot SHALL make it the start if there is no start yet, the end if there is no end yet, and otherwise add it where it adds the least distance: as a stop in one of the legs, before the start, making it the new start and the old start a stop, or after the end, making it the new end and the old end a stop. A round trip SHALL stay one, so its knots are only added as stops. A knot that cannot be reached from the route SHALL be added before the end, so the route reports the leg as unreachable. Tapping a knot that already is a waypoint SHALL not change the route by itself, so an accidental double tap does not create a round trip and the start does not turn into a stop; on a route it SHALL open the note of "Note for a tapped waypoint" instead. Round trips are made with the action to return to the start, or with the end button in the start's note. A tap SHALL select the knot nearest to the tapped position, within a tolerance that keeps knots easy to hit.

#### Scenario: Start and end
- **WHEN** the user taps knot 12 and then knot 45
- **THEN** 12 is the start, 45 the end, and the route between them is shown on the map

#### Scenario: Adding a stop
- **WHEN** a route from 12 to 45 exists and the user taps knot 30, which lies beside it
- **THEN** 30 is added as a stop where it adds the least distance, and the route passes through it

#### Scenario: Beyond the end
- **WHEN** a route from 12 to 45 exists and the user taps knot 28, which lies beyond 45 seen from 12
- **THEN** the waypoints are 12, 45 and 28, with 28 as the end and 45 as a stop

#### Scenario: Before the start
- **WHEN** a route from 05 in Amsterdam to 76 in Zandvoort exists and the user taps 60, which lies on the far side of 05 seen from 76
- **THEN** the waypoints are 60, 05 and 76, with 60 as the start and 05 as a stop

#### Scenario: Extending step by step
- **WHEN** the user taps 12, 45, 28 and 7, each further along in the same direction
- **THEN** the waypoints are 12, 45, 28 and 7 in that order

#### Scenario: Knot beyond the end of a round trip
- **WHEN** the waypoints are 12, 45 and 12 and the user taps knot 28
- **THEN** 28 becomes a stop where it adds the least distance, neither the new start nor the new end, and the route stays a round trip from 12

#### Scenario: Tapping a knot that cannot be reached
- **WHEN** a route from 12 to 45 exists and the user taps a knot that cannot be reached from it
- **THEN** it is added before 45, and the route reports the leg as unreachable

#### Scenario: Tapping the last waypoint again
- **WHEN** only the start 12 is set and the user taps 12 again
- **THEN** 12 stays the only waypoint, and the next tapped knot becomes the end

#### Scenario: Tapping the start of a route again
- **WHEN** a route from 12 to 45 exists and the user taps 12 again
- **THEN** the waypoints stay 12 and 45, and the note for the start 12 opens

#### Scenario: Tapping next to the network
- **WHEN** the user taps where no knot is within the tolerance
- **THEN** the route does not change

#### Scenario: Knots with equal numbers
- **WHEN** two knots 30 are close to each other, e.g. on both banks of a river, and the user taps one of them
- **THEN** exactly the tapped knot becomes part of the route

## ADDED Requirements

### Requirement: Note for a tapped waypoint
Tapping a knot, spot or place that is a waypoint of a route SHALL open the note of "Changing what a tapped knot became" without changing the route: the line says what it is, its role is selected, the others can be chosen. The note SHALL also offer "Remove from route", a trash button, which acts as removing it from the list. Each choice SHALL be one edit that Undo takes back. A role choice keeps the note open, Remove closes it.

#### Scenario: Note for a tapped stop
- **WHEN** the route is 12 → 30 → 45 and the user taps 30
- **THEN** the route stays the same, and the note says "30 is a stop", shows the stop button selected, and offers the start, the end and "Remove from route"

#### Scenario: Stop made the end
- **WHEN** the route is 12 → 30 → 45, the user taps 30 and chooses the end
- **THEN** the waypoints are 12, 45 as a stop, and 30; the note stays with the end selected, and Undo brings back 12 → 30 → 45

#### Scenario: Start made a stop
- **WHEN** the route is 12 → 30 → 45, the user taps 12 and chooses the stop
- **THEN** 12 becomes a stop where it adds the least distance, and 30 is the start

#### Scenario: Remove a stop from the note
- **WHEN** the route is 12 → 30 → 45, the user taps 30 and chooses "Remove from route"
- **THEN** the waypoints are 12 and 45, the note is gone, and Undo brings back 30

### Requirement: Waypoint note on short routes and round trips
With only a start and an end, the note for one of them SHALL leave out the stop button, and Remove SHALL leave the other knot as the only waypoint, the start. On a round trip, a stop's note SHALL offer only Remove beside its selected stop button. The note for the knot that is both start and end SHALL show the round trip selected and offer "start only", which ends the route at the waypoint before, without Remove.

#### Scenario: Remove from a route of two knots
- **WHEN** the route is 12 → 45 and the user taps 45
- **THEN** the note offers the start and "Remove from route" but no stop, and choosing Remove leaves 12 as the only waypoint, the start, as after the first tap

#### Scenario: Stop of a round trip
- **WHEN** the route is the round trip 12 → 30 → 12 and the user taps 30
- **THEN** the note shows the stop selected and offers only "Remove from route"

#### Scenario: Start and end of a round trip
- **WHEN** the route is the round trip 12 → 30 → 45 → 12 and the user taps 12
- **THEN** the route stays the same, and the note says "12 is the start and end", shows the round trip selected, and offers the start only, which gives 12 → 30 → 45

### Requirement: Round trip from the start's note
In the note for the start of a route that is no round trip, the end button SHALL make the route return to the start, so a tap on the start, e.g. the home address, makes a round trip.

#### Scenario: Start made the end
- **WHEN** the route is 12 → 30 → 45, the user taps 12 and chooses the end
- **THEN** the route returns to the start: the waypoints are 12, 30, 45 and 12

#### Scenario: Spot made a round trip
- **WHEN** the route starts at the spot "home" and goes on to 30, and the user taps "home" and chooses the end
- **THEN** the waypoints are home, 30 and home, a round trip

### Requirement: Reverse from the end's note
In the note for the end of a route that is no round trip, the start button SHALL turn the route around: the end becomes the start, and the stops follow in reverse order.

#### Scenario: End made the start
- **WHEN** the route is 12 → 30 → 45, the user taps 45 and chooses the start
- **THEN** the waypoints are 45, 30 and 12
