## ADDED Requirements

### Requirement: Reverse the route
Reverse in the panel SHALL turn the route around: the waypoints in reverse order, each leg planned again for its new riding direction. A round trip SHALL stay a round trip from the same start, with its stops in reverse order; any other route SHALL start at its old end. Route points SHALL keep their places and names. Reverse SHALL be shown for every route with a start and an end that turning around changes, and not while navigating; a route that reads the same both ways, such as there and back 12 → 30 → 12, SHALL show no Reverse.

#### Scenario: Reverse a route
- **WHEN** the route is 12 → 30 → 45 and the user chooses Reverse
- **THEN** the route is 45 → 30 → 12

#### Scenario: Reverse a round trip
- **WHEN** the route is the round trip 14 → 61 → 62 → 14 and the user chooses Reverse
- **THEN** the route is the round trip 14 → 62 → 61 → 14, still starting and ending at 14

#### Scenario: Reverse a taken suggestion
- **WHEN** the user took a suggested round trip from 14 and chooses Reverse
- **THEN** the route is that round trip from 14 ridden the other way, with the same length when every leg has the same course in both directions

#### Scenario: Course for the other direction
- **WHEN** the leg from 28 to 02 at the Sieg bridge in Siegburg-Zange runs on a `forward` way, the way back on a `backward` way, and the user reverses the route 28 → 02
- **THEN** the route 02 → 28 runs on the `backward` way

#### Scenario: Reverse with a route point
- **WHEN** the route runs from a flag at home through 02 and 28 to the café "Eiscafé Riviera" and the user chooses Reverse
- **THEN** the route starts at the café, passes 28 and 02 and ends at the flag at home, both with their names

#### Scenario: No Reverse without a route
- **WHEN** only a start is chosen
- **THEN** no Reverse is shown

#### Scenario: No Reverse for there and back
- **WHEN** the route is 12 → 30 → 12, or another route that reads the same both ways
- **THEN** no Reverse is shown

#### Scenario: No Reverse while navigating
- **WHEN** the rider is navigating
- **THEN** no Reverse is shown

#### Scenario: Reverse with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) reaches Reverse
- **THEN** it announces "Reverse" as a button

## MODIFIED Requirements

### Requirement: Clear actions in the planner panel
Navigate SHALL be the most prominent action, filled, with the navigation arrow and without a label: on iOS a round button of 56 pt, and on Android a Material floating action button, a rounded square of 56 dp. In portrait it SHALL stand at the panel's top right edge over the map, below the map's buttons and moving with the panel. Wherever the panel is beside the map, it SHALL stand at the bottom right corner of the side panel, where the right thumb reaches it when the phone is held with both hands, and the side panel's last row SHALL stay visible and tappable above it. While navigating, Stop SHALL take Navigate's place, shape and size, filled red with the stop icon. Where Stop is not in the header, the header row SHALL have the panel's whole width, so the next knot sits in its middle (see `knot-navigation` "Number to follow"). Stop SHALL have the same size in every app language, and SHALL be announced as "Stop" to screen readers and show its name on a long press on Android. Back to start, with an icon and its label, Reverse, Share, Clear and Undo, as icon buttons, SHALL be shown in one row in the panel below the route's knots, each only when available, with the download symbols at the row's end (see `network-sync` "Base map ready for the ride"); there SHALL be no "More actions" menu. Where the row does not fit, Back to start SHALL show its icon only, still named "Back to start" to screen readers and on a long press on Android. The header SHALL stay one row on phones 360 dp wide. Icon buttons SHALL be announced by name to screen readers. In light and in dark appearance, the labels of all these actions SHALL have a contrast of at least 4.5:1, and their icons at least 3:1, against what they are shown on.

#### Scenario: Navigate stands out
- **WHEN** a complete route is planned in portrait
- **THEN** Navigate shows as a filled button with the navigation arrow, without a label, at the panel's top right edge over the map: round on iOS, and on Android a floating action button, a rounded square; below the knots, the panel shows Back to start with its label, if the route is not a round trip yet, then Reverse, Share, Clear and, after an edit, Undo as icon buttons, and the download symbols at the end, in one row, also 360 dp wide

#### Scenario: Stop stands out
- **WHEN** the rider is navigating in portrait
- **THEN** Stop shows as a filled red button with the stop icon, without a label, at the panel's top right edge over the map: round on iOS, and on Android the floating action button in Navigate's shape and size, while the header row shows no Stop

#### Scenario: Stop in every language
- **WHEN** the rider navigates with the app in English and then in German
- **THEN** Stop has the same size and place

#### Scenario: Stop with a screen reader
- **WHEN** a screen reader reaches Stop while navigating
- **THEN** it announces "Stop" as a button

#### Scenario: Icon buttons with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) moves through the panel of a route planned by tapping
- **THEN** it announces "Navigate", "Back to start", "Reverse", "Share", "Clear" and "Undo" as buttons

#### Scenario: Name of an icon button on Android
- **WHEN** the user long-presses Clear on Android
- **THEN** the name "Clear" is shown

#### Scenario: Readable actions
- **WHEN** the actions are measured against the panel's background
- **THEN** the icons of Navigate and Stop have a contrast of at least 3:1 to their fill, the label of Back to start at least 4.5:1, and the icons of the icon buttons at least 3:1 to their background

#### Scenario: Readable actions in dark mode
- **WHEN** the actions are measured against the dark panel's background
- **THEN** the icons of Navigate and Stop have a contrast of at least 3:1 to their fill, the label of Back to start at least 4.5:1, and the icons of the icon buttons at least 3:1 to their background

#### Scenario: Navigate in landscape
- **WHEN** a complete route is planned in landscape
- **THEN** Navigate stands at the bottom right corner of the side panel, round on iOS and the floating action button on Android, and the last waypoint can be scrolled clear of it and tapped

#### Scenario: Back to start on a narrow phone
- **WHEN** a complete cycling route that is not a round trip is planned on a phone 360 dp wide, after an edit
- **THEN** the row shows Back to start as an icon only, Reverse, Share, Clear, Undo and the map and network symbols in one row, and a screen reader announces "Back to start" as a button

#### Scenario: Stop in landscape on Android
- **WHEN** the rider is navigating on Android in landscape
- **THEN** Stop is the red floating action button at the bottom right corner of the side panel, in Navigate's place, and the side panel's header shows no Stop

#### Scenario: Round trip on a narrow phone
- **WHEN** a cycling round trip is planned on a phone 360 dp wide, after an edit
- **THEN** the row shows Reverse, Share, Clear, Undo and the map and network symbols in one row, without Back to start

### Requirement: Undo route edits
Undo in the panel SHALL take back the last edit of the route being planned, and each further Undo the edit before, back to the oldest edit kept; there SHALL be no redo. An edit SHALL be every change the user makes to the waypoints while planning: a tapped knot, spot or place added, with the note's choices for it counting as part of that tap, "Start here", "Add stop here" and "End here", a waypoint removed or moved, Back to start, Reverse, Clear, and a route file opened on the same network (see `route-sharing` "Open a route file"). Changes the app makes by itself, such as the courses coming in or a waypoint dropped after a data update, SHALL NOT be edits, and Undo SHALL keep what they brought. At least the last 50 edits SHALL be kept, also when the app is closed and opened again. Undo SHALL be shown only when there is an edit to take back and not while navigating. Switching the network, also by opening a route file of the other network, SHALL discard the edits with the route. A knot that no longer exists SHALL be left out when an edit is taken back, as on a restart.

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

#### Scenario: Undo Reverse
- **WHEN** the route 12 → 30 → 45 was turned around with Reverse and the user chooses Undo
- **THEN** the route is 12 → 30 → 45 again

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
