# Spec Delta

## ADDED Requirements

### Requirement: Round trip from a length
With only a start set, "Round trip" in the panel SHALL offer lengths to choose from, 20, 30, 40 and 60 km for cycling and 5, 10, 15 and 20 km for hiking. Choosing one SHALL show the suggested round trips (see `route-planning` "Suggested round trips"), without internet access and without sending the start anywhere.

#### Scenario: Cycling lengths
- **WHEN** the start 02 is set on the cycling network and the user chooses "Round trip"
- **THEN** the panel offers 20, 30, 40 and 60 km

#### Scenario: Hiking lengths
- **WHEN** a start is set on the hiking network and the user chooses "Round trip"
- **THEN** the panel offers 5, 10, 15 and 20 km

#### Scenario: Round trip offline
- **WHEN** the phone has no internet access, the network is installed and the user chooses 40 km
- **THEN** the suggestions are shown

#### Scenario: Suggestions come quickly
- **WHEN** the user chooses 60 km in a dense part of the network on a phone
- **THEN** the first suggestion shows within one second, and the app reacts to touches meanwhile

### Requirement: Choosing a suggested round trip
The app SHALL show one suggestion at a time, its line on the whole visible map, and in the panel its distance, time and knots and which one of how many it is. The user SHALL be able to go to the next and the previous one, choose another length, take the one shown, or close the suggestions. Until one is taken, the plan SHALL stay the start alone, and Navigate, Share and Undo SHALL NOT be shown.

#### Scenario: Next suggestion
- **WHEN** three suggestions of about 40 km were found and the user goes to the next one
- **THEN** the map shows the second loop as a whole, and the panel says "2 of 3" with its distance, time and knots

#### Scenario: Another length
- **WHEN** suggestions for 40 km are shown and the user chooses 30 km
- **THEN** the suggestions for 30 km replace them

#### Scenario: Suggestions closed
- **WHEN** suggestions are shown and the user closes them, taps the map or goes back on Android
- **THEN** they are gone, the start is still the only waypoint, and the tap adds nothing

#### Scenario: App closed during suggestions
- **WHEN** suggestions are shown and the app is closed and opened again
- **THEN** the start is the only waypoint and no suggestion is shown

#### Scenario: Suggestions with a screen reader
- **WHEN** a screen reader is on and the user goes to the second of three suggestions
- **THEN** it announces "2 of 3" with the distance, and the controls are announced by name

### Requirement: Taking a suggested round trip
A taken suggestion SHALL become the planned route, a round trip like any other, as one edit that Undo takes back.

#### Scenario: Taken round trip
- **WHEN** the user takes a suggestion of 39.7 km from 02
- **THEN** the route is a round trip from 02 with that distance, and its stops can be moved and removed, and it can be shared and navigated

#### Scenario: Undo a taken round trip
- **WHEN** the user took a suggestion from 02 and chooses Undo
- **THEN** 02 is the only waypoint

### Requirement: No fitting round trip
Where only a round trip of another length was found, the app SHALL say that it is the closest one to the wanted length. Where none was found, it SHALL say that there is none of about the wanted length, as another length may have one, and keep offering the lengths.

#### Scenario: Closest round trip shown
- **WHEN** the user chooses 20 km and the closest round trip is 25 km
- **THEN** the panel shows it with 25 km and says that it is the closest to 20 km

#### Scenario: No round trip found
- **WHEN** the user chooses 20 km and no round trip was found
- **THEN** the panel says "No round trip of about 20 km from here.", and the lengths can still be chosen

## MODIFIED Requirements

### Requirement: Panel before a route
With fewer than two waypoints, the panel SHALL show "Plan a ride", a start and an end slot with their labels, one hint line, and buttons "Search a place" and "Nearest knots". An empty slot SHALL look empty; the slot the next tap fills SHALL stand out. A set waypoint SHALL fill its slot with its badge and its label SHALL name its place. With a waypoint set, Clear SHALL replace "Nearest knots", and with a start set, "Round trip" SHALL be shown before Clear, see "Round trip from a length". After an edit, Undo SHALL follow them, also with no waypoint left, so a cleared route can be brought back.

#### Scenario: Nothing planned
- **WHEN** no waypoint is set and knots are in view
- **THEN** the panel shows "Plan a ride", two empty slots labelled "Start" and "End", the start slot standing out, "Tap a numbered knot on the map for the start.", and the buttons "Search a place" and "Nearest knots"

#### Scenario: Start set
- **WHEN** the user taps 48 in De Rips with nothing planned
- **THEN** the start slot shows the badge 48, labelled "Start · De Rips", the end slot stands out, the hint says "Now tap a knot for the end.", and the buttons are "Search a place", "Round trip" and Clear

#### Scenario: End chosen first
- **WHEN** an end was chosen before any start
- **THEN** the end slot shows its badge, the start slot stands out, the hint says "Now tap a knot for the start.", and there is no "Round trip" button

#### Scenario: Route point in a slot
- **WHEN** the start is a route point from a tapped spot
- **THEN** the start slot shows the flag badge of route points

#### Scenario: Next slot without motion
- **WHEN** the phone is set to reduce motion or to remove animations
- **THEN** the slot that stands out does so without pulsing

#### Scenario: Search from the panel
- **WHEN** the user chooses "Search a place" in the panel
- **THEN** the place search opens as from the map's search button

#### Scenario: Nearest knots from the panel
- **WHEN** the user chooses "Nearest knots" in the panel
- **THEN** the map shows the nearest knots as the map's nearest knots button does

#### Scenario: Into the route
- **WHEN** the start is set and the user taps a knot for the end
- **THEN** the slots give way to the route's distance, time, knots and actions

#### Scenario: Slots with a screen reader
- **WHEN** a screen reader reaches the slots with only the start 48 set
- **THEN** it reads "Start, 48, De Rips" and "End, not set yet"

#### Scenario: Empty panel at large text sizes
- **WHEN** the largest text size is set and nothing is planned
- **THEN** the title, labels, hint and buttons are fully readable, and the buttons wrap to a second line rather than being cut

#### Scenario: Undo in the empty panel
- **WHEN** the user cleared the route 12 → 45
- **THEN** the panel shows "Plan a ride" with the buttons "Search a place", "Nearest knots" and Undo, and Undo brings back 12 → 45
