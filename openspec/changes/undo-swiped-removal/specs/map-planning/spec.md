## MODIFIED Requirements

### Requirement: Undo route edits
Undo in the panel SHALL take back the last edit of the route being planned, and each further Undo the edit before, back to the oldest edit kept; there SHALL be no redo. An edit SHALL be every change the user makes to the waypoints while planning: a tapped knot, spot or place added, with the note's choices for it counting as part of that tap, "Start here", "Add stop here" and "End here", a waypoint removed or moved, Back to start, Clear, and a route file opened on the same network (see `route-sharing` "Open a route file"). Changes the app makes by itself, such as the courses coming in or a waypoint dropped after a data update, SHALL NOT be edits, and Undo SHALL keep what they brought. At least the last 50 edits SHALL be kept, also when the app is closed and opened again. Undo SHALL be shown only when there is an edit to take back and not while navigating. Switching the network, also by opening a route file of the other network, SHALL discard the edits with the route. A knot that no longer exists SHALL be left out when an edit is taken back, as on a restart.

#### Scenario: Undo a tap
- **WHEN** the route is 12 → 45 and the user taps 30, which becomes a stop, and then chooses Undo
- **THEN** the route is 12 → 45 again

#### Scenario: Several steps back
- **WHEN** the user planned 12, then 45, then tapped 30, then removed 12, and chooses Undo three times
- **THEN** the waypoints are 12, 30, 45 after the first Undo, 12, 45 after the second, and only the start 12 after the third

#### Scenario: Undo a removal
- **WHEN** the waypoints are 12, 30, 45 and the user removes 30, then chooses Undo
- **THEN** the waypoints are 12, 30, 45

#### Scenario: Undo a swiped-away waypoint
- **WHEN** the waypoints are 12, 30, 45 and the user removes 30 by swiping its row away on Android, or with its minus control on iOS, then chooses Undo
- **THEN** the waypoints are 12, 30, 45 and stay so, and a further Undo takes back the edit before the removal

#### Scenario: Undo a move
- **WHEN** the waypoints are 12, 30, 7, 45 and the user moves 7 above 30, then chooses Undo
- **THEN** the waypoints are 12, 30, 7, 45

#### Scenario: Undo Back to start
- **WHEN** the route 12 → 45 became a round trip with Back to start and the user chooses Undo
- **THEN** the route is 12 → 45 again

#### Scenario: Undo Clear
- **WHEN** the user clears the route 12 → 30 → 45 and chooses Undo
- **THEN** the route 12 → 30 → 45 is back

#### Scenario: Nothing to undo
- **WHEN** the app was installed fresh and nothing was planned yet, or every kept edit was taken back
- **THEN** no Undo is shown

#### Scenario: Undo after a restart
- **WHEN** the user planned 12 → 45, tapped 30, closed the app, opened it again and chooses Undo
- **THEN** the route is 12 → 45

#### Scenario: Courses are not an edit
- **WHEN** the user tapped 45 after 12 and the courses came in afterwards, changing the route's line, and the user chooses Undo
- **THEN** only 12 is left, and the line of what is left keeps the courses

#### Scenario: No undo while navigating
- **WHEN** the rider is navigating
- **THEN** no Undo is shown

#### Scenario: Network switch discards the edits
- **WHEN** the user switches from cycling to hiking with a route and confirms
- **THEN** no Undo is shown on hiking, and none for the cycling route when switching back

#### Scenario: Knot gone when undoing
- **WHEN** an edit kept from before a data update brings back a waypoint whose knot no longer exists
- **THEN** that waypoint is left out and the user is told which one, as on a restart

#### Scenario: Undo with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) reaches Undo
- **THEN** it announces "Undo" as a button

#### Scenario: Opened route on the other network
- **WHEN** the user planned a cycling route by tapping and then opens a hiking route file
- **THEN** the hiking route is shown and no Undo is shown
