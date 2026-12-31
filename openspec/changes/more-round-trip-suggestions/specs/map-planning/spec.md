# Spec Delta

## MODIFIED Requirements

### Requirement: No fitting round trip
Where a suggestion doesn't fit the wanted length, the app SHALL say that it is shorter or longer than wanted. Where it is the only suggestion, the app SHALL say instead that it is the closest one to the wanted length. Where none was found, it SHALL say that there is none of about the wanted length, as another length may have one, and keep offering the lengths.

#### Scenario: Longer round trip shown
- **WHEN** the user chooses 20 km and goes to a suggestion of 25 km, the second of two
- **THEN** the panel shows it with 25 km and says "Longer than 20 km."

#### Scenario: Shorter round trip shown
- **WHEN** the user chooses 20 km and one of the two suggestions, of 17 km, is shown
- **THEN** the panel shows it with 17 km and says "Shorter than 20 km."

#### Scenario: Length note with a screen reader
- **WHEN** a screen reader is on and the user goes to a suggestion of 25 km for 20 km, the second of two
- **THEN** it announces "2 of 2", the distance and "Longer than 20 km."

#### Scenario: Closest round trip shown
- **WHEN** the user chooses 20 km and the only round trip suggested is 27 km
- **THEN** the panel shows it with 27 km and says that it is the closest to 20 km

#### Scenario: No round trip found
- **WHEN** the user chooses 20 km and no round trip was found
- **THEN** the panel says "No round trip of about 20 km from here.", and the lengths can still be chosen
