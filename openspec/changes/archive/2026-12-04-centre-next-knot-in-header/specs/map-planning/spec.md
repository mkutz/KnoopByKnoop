## MODIFIED Requirements

### Requirement: Clear actions in the planner panel
Navigate SHALL be the most prominent action, filled, with the navigation arrow and without a label, at the panel's top right edge over the map, below the map's buttons and moving with the panel: on iOS a round button of 56 pt, and on Android in portrait a Material floating action button, a rounded square of 56 dp. In landscape on Android it SHALL be a round icon button at the end of the side panel's header. While navigating, Stop SHALL take Navigate's place, shape and size, filled red with the stop icon. Where Stop is not in the header, the header row SHALL have the panel's whole width, so the next knot sits in its middle (see `knot-navigation` "Number to follow"). Stop SHALL have the same size in every app language, and SHALL be announced as "Stop" to screen readers and show its name on a long press on Android. Back to start, with an icon and its label, Share, Clear and Undo, as icon buttons, SHALL be shown in one row in the panel below the route's knots, each only when available, with the download symbols at the row's end (see `network-sync` "Base map ready for the ride"); there SHALL be no "More actions" menu. Where the row does not fit, Back to start SHALL show its icon only, still named "Back to start" to screen readers and on a long press on Android. The header SHALL stay one row on phones 360 dp wide. Icon buttons SHALL be announced by name to screen readers. In light and in dark appearance, the labels of all these actions SHALL have a contrast of at least 4.5:1, and their icons at least 3:1, against what they are shown on.

#### Scenario: Navigate stands out
- **WHEN** a complete route is planned
- **THEN** Navigate shows as a filled button with the navigation arrow, without a label, at the panel's top right edge over the map: round on iOS, and on Android a floating action button, a rounded square; below the knots, the panel shows Back to start with its label, if the route is not a round trip yet, then Share, Clear and, after an edit, Undo as icon buttons, and the download symbols at the end, in one row, also 360 dp wide

#### Scenario: Stop stands out
- **WHEN** the rider is navigating
- **THEN** Stop shows as a filled red button with the stop icon, without a label, at the panel's top right edge over the map: round on iOS, and on Android the floating action button in Navigate's shape and size, while the header row shows no Stop

#### Scenario: Stop in every language
- **WHEN** the rider navigates with the app in English and then in German
- **THEN** Stop has the same size and place

#### Scenario: Stop with a screen reader
- **WHEN** a screen reader reaches Stop while navigating
- **THEN** it announces "Stop" as a button

#### Scenario: Icon buttons with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) moves through the panel of a route planned by tapping
- **THEN** it announces "Navigate", "Back to start", "Share", "Clear" and "Undo" as buttons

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
- **THEN** Navigate is the round icon button at the end of the side panel's header on Android, and over the map at the side panel's edge on iOS

#### Scenario: Back to start on a narrow phone
- **WHEN** a complete cycling route that is not a round trip is planned on a phone 360 dp wide, after an edit
- **THEN** the row shows Back to start as an icon only, Share, Clear, Undo and the map and network symbols in one row, and a screen reader announces "Back to start" as a button

#### Scenario: Stop in landscape on Android
- **WHEN** the rider is navigating on Android in landscape
- **THEN** Stop is the round red icon button at the end of the side panel's header

### Requirement: Changing what a tapped knot became
After a tapped knot, a tapped spot or a place was added to an existing route, the app SHALL show a short note: one line saying what it became, three buttons in the fixed order start, stop and end, each previewing that role with badges; it SHALL have no Undo of its own, as Undo in the panel takes the tap back (see "Undo route edits"). The note SHALL show on the map just below the tapped knot, spot or place and follow it while the map moves, kept between the controls at the top and the panel, and left of the map's buttons, so Navigate, Stop and Recenter stay free. The button of the role it got SHALL show as selected and inactive. The buttons SHALL act as "Start here", "Add stop here" and "End here" do. A choice SHALL keep the note open with the chosen role selected, so a mistap can be put right, and start its 6 seconds again; Undo in the panel SHALL close it. The note SHALL go away after 6 seconds, with the next tap, or at once when the user chooses Navigate, since planning tools are not needed while the route is ridden, but not by itself while a screen reader is on.


#### Scenario: Note below the tapped knot
- **WHEN** the user taps 27 next to the map's buttons and it is added to the route
- **THEN** the note shows just below 27, left of the map's buttons, and Navigate stays free and can be tapped

#### Scenario: Note follows the knot
- **WHEN** the note for 27 shows and the user moves the map
- **THEN** the note moves with 27
#### Scenario: Note after a tap
- **WHEN** a route 12 → 14 → 15 exists and the user taps 27, which becomes a stop between 14 and 15
- **THEN** the note says "27 added as a stop" and shows the buttons 27 before 12 for the start, 14, 27 and 15 for the stop, selected, and 15 before 27 for the end, and no Undo of its own

#### Scenario: Note for a new start
- **WHEN** a tapped knot 60 became the new start before 05
- **THEN** the note says "60 added as the start", and the start button shows 60 before 05 and is selected

#### Scenario: Note for a new end
- **WHEN** a tapped knot 22 became the new end after 15
- **THEN** the note says "22 added as the end", the end button shows 15 before 22 and is selected, and the stop button shows 22 with the knots around it where it would be a stop

#### Scenario: Note for a place
- **WHEN** a route 25 → 32 exists and the user adds "Eiscafé Riviera", which becomes a stop
- **THEN** the note says "Eiscafé Riviera added as a stop", and the buttons preview the café with its icon

#### Scenario: Note for a spot
- **WHEN** a route 25 → 32 exists and the user adds an empty spot beyond 32 with "Add to route"
- **THEN** the note says "Added as the end", and the buttons preview the spot with the flag

#### Scenario: Make it the start
- **WHEN** 30 was added as a stop to 12 → 45 and the user chooses the start button
- **THEN** the waypoints are 30, 12 as a stop, and 45

#### Scenario: Make it the end
- **WHEN** 30 was added as a stop to 12 → 45 and the user chooses the end button
- **THEN** the waypoints are 12, 45 as a stop, and 30

#### Scenario: Make it a stop
- **WHEN** 28 was added as the new end of 12 → 45 and the user chooses the stop button
- **THEN** 28 is a stop where it adds the least distance, and 45 is the end again

#### Scenario: Note stays after a choice
- **WHEN** 30 was added as a stop to 12 → 45 and the user chooses the start button
- **THEN** the note stays, says "30 added as the start" with the start button selected, and goes away 6 seconds later unless the user chooses again, chooses Undo in the panel or taps the map

#### Scenario: Undo the tap
- **WHEN** 30 was added as a stop to 12 → 45, made the start in the note, and the user chooses Undo in the panel
- **THEN** the waypoints are 12 and 45 again and the note is gone, since the note's choices belong to the tap

#### Scenario: Note goes away
- **WHEN** the note is shown and the user does nothing for 6 seconds, or taps another knot
- **THEN** the note is gone, and for the other knot a new note is shown

#### Scenario: Note with a screen reader
- **WHEN** a screen reader is on and 27 was added as a stop between 14 and 15
- **THEN** it reads the line "27 added as a stop", the buttons as "As the start", "As a stop, selected" and "As the end", and the note stays until Undo in the panel or the next tap

#### Scenario: No note for the first two taps
- **WHEN** the user taps the start and then the end of a new route
- **THEN** no note is shown

#### Scenario: Navigate closes the note
- **WHEN** the note says "30 added as a stop" and the user chooses Navigate
- **THEN** the note goes away at once, before the position is found
