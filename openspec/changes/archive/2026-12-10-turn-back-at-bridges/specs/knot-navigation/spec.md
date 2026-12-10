## ADDED Requirements

### Requirement: Turn-back notice on the route
About 100 m before a turn-back on the route (see "Turn-backs on the route"), the app SHALL say once "In 100 m, turn back". When the course is on a bridge within the 50 m before the turn-back, it SHALL say "After the bridge, turn back" instead. Starting a leg closer than that, it SHALL say "Turn back now". Not off route. It is spoken in the app's language, as every notice.

#### Scenario: Turn-back right after a knot
- **WHEN** the rider passes 45, and the course to 12 turns back 60 m after 45
- **THEN** the app says the notice for 45, then "Turn back now"

#### Scenario: Turn-back after a bridge
- **WHEN** the rider heading to 83 is 100 m before the turn-back at the end of the bridge
- **THEN** the app says "After the bridge, turn back" once

#### Scenario: Turn-back without a bridge
- **WHEN** the rider is 100 m before a turn-back on a path with no bridge
- **THEN** the app says "In 100 m, turn back" once

#### Scenario: Off route before a turn-back
- **WHEN** the rider is off route 100 m before a turn-back on the route
- **THEN** the app doesn't say the turn-back notice
