## ADDED Requirements

### Requirement: Keep adding at the end
The note after a tap (see "Changing what a tapped knot became") SHALL offer a lock next to its end button, "Keep adding at the end", unless the route is a round trip. Turning it on SHALL make the tapped knot the end if it is not, as one edit Undo takes back. While it is on, every tapped knot, and every spot or place added with "Add to route", SHALL become the new end, with the old end a stop, and the note SHALL show the end selected and the lock on. While it is on, the panel SHALL show "Adding at the end" with a button to unlock. The lock SHALL end when the user unlocks it, clears the route, opens a route file or link, makes the route a round trip, switches the network, or chooses Navigate, and SHALL NOT be kept when the app is closed.

#### Scenario: Lock turned on
- **WHEN** 13 was added as a stop between 27 and 15 of 02 → 28 → 27 → 15 → 12 and the user turns on "Keep adding at the end" in the note
- **THEN** 13 is the end after 12, the note shows the end selected and the lock on, and the panel shows "Adding at the end"

#### Scenario: Taps go to the end while locked
- **WHEN** the lock is on with the route ending at 13, and the user taps 14, then 30, then 29
- **THEN** the waypoints end with 13, 14 and 30 as stops and 29 as the end, although each of them would add less distance as a stop on the way out

#### Scenario: A single stop while locked
- **WHEN** the lock is on and the tapped knot 30 became the end, and the user chooses the stop button in the note
- **THEN** 30 is a stop where it adds the least distance, the end is the knot before it again, and the lock stays on

#### Scenario: Unlocked from the panel
- **WHEN** the lock is on and the user chooses unlock beside "Adding at the end"
- **THEN** the line goes away and the next tapped knot is added where it fits

#### Scenario: Lock ends with the route
- **WHEN** the lock is on and the user clears the route, chooses Back to start, or chooses Navigate
- **THEN** the lock is off, and after a new route the next tapped knot is added where it fits

#### Scenario: No lock on a round trip
- **WHEN** the route is the round trip 12 → 45 → 12 and the user taps 28, which becomes a stop
- **THEN** the note has no "Keep adding at the end"
