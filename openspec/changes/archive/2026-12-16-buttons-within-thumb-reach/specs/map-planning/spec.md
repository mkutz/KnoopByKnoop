## MODIFIED Requirements

### Requirement: Map buttons in groups
The buttons over the map SHALL stand in one column, in groups that belong together: search, then position with nearest knots, then zoom in with zoom out. In portrait the column SHALL stand at the right edge. Wherever the panel is beside the map (see "Landscape layout"), the column SHALL stand at the map's bottom left, where the left thumb reaches it when the phone is held with both hands, and the side panel SHALL be clear of it. At the right edge, the column SHALL be as far from the screen's edge as on a phone with the camera at the top, also where the camera sits at the screen's side, as on the outer screen of a foldable phone in portrait: then only the controls level with the camera SHALL keep clear of it. Each group SHALL share one background, Liquid Glass on iOS and a card on Android. In portrait the column SHALL stand on the planner panel's top edge and move with it. Where it does not fit, the zoom group SHALL be left out first, then the position group.

#### Scenario: Groups on the map
- **WHEN** a route is planned and the map shows no knots
- **THEN** the column shows search, then the position and nearest knots buttons on one background, then zoom in and zoom out on one background

#### Scenario: Moving with the panel
- **WHEN** the user pulls the panel up
- **THEN** the column moves up with it, staying on its top edge

#### Scenario: Above Navigate on Android
- **WHEN** a complete route is planned on Android in portrait
- **THEN** the column stands directly above the Navigate button and none of its buttons is covered by it

#### Scenario: Above Stop on Android
- **WHEN** the rider is navigating on Android in portrait
- **THEN** the column stands directly above the Stop button, as above Navigate while planning, and none of its buttons is covered by it

#### Scenario: Panel pulled far up
- **WHEN** the panel is pulled up so far that the column does not fit below the network switch
- **THEN** the zoom group is left out first, then the position group, and search stays

#### Scenario: Glass on iOS
- **WHEN** the map is shown on iOS 26
- **THEN** each group of buttons has the Liquid Glass background of the map's other floating controls

#### Scenario: Note on the panel's edge
- **WHEN** the note after a tap shows
- **THEN** it stands on the panel's top edge, the column stands on top of the note, on Android Navigate between the note and the column, and both drop back when the note goes

#### Scenario: Note on a small phone
- **WHEN** the note shows and the column no longer fits above it
- **THEN** the zoom group is left out while the note shows, and comes back when it goes

#### Scenario: Buttons with a screen reader
- **WHEN** a screen reader moves through the column
- **THEN** it announces each button by its name, as before, in the column's order

#### Scenario: Landscape
- **WHEN** the phone is in landscape
- **THEN** the column stands at the bottom left of the map, clear of the cutout and the navigation bar

#### Scenario: Unfolded with a route
- **WHEN** the route 14 → 04 → 62 → 14 is planned on the unfolded inner screen of a foldable phone, 669 points wide, in portrait
- **THEN** the column stands at the map's bottom left, at the screen's left edge, and Navigate at the bottom right corner of the side panel

#### Scenario: Navigating beside the side panel
- **WHEN** the rider navigates in landscape and moves the map away from their position
- **THEN** zoom and recenter stand at the map's bottom left, and Stop at the bottom right corner of the side panel

#### Scenario: Camera beside the screen
- **WHEN** a route is planned in portrait on a phone whose camera sits at the screen's right edge, as on the outer screen of a foldable phone
- **THEN** the column below the camera's height is as far from the screen's right edge as on a phone with the camera at the top, and neither the gear nor any of the column's buttons is covered by the camera or the status icons beside it

### Requirement: Clear actions in the planner panel
Navigate SHALL be the most prominent action, filled, with the navigation arrow and without a label: on iOS a round button of 56 pt, and on Android a Material floating action button, a rounded square of 56 dp. In portrait it SHALL stand at the panel's top right edge over the map, below the map's buttons and moving with the panel. Wherever the panel is beside the map, it SHALL stand at the bottom right corner of the side panel, where the right thumb reaches it when the phone is held with both hands, and the side panel's last row SHALL stay visible and tappable above it. While navigating, Stop SHALL take Navigate's place, shape and size, filled red with the stop icon. Where Stop is not in the header, the header row SHALL have the panel's whole width, so the next knot sits in its middle (see `knot-navigation` "Number to follow"). Stop SHALL have the same size in every app language, and SHALL be announced as "Stop" to screen readers and show its name on a long press on Android. Back to start, with an icon and its label, Share, Clear and Undo, as icon buttons, SHALL be shown in one row in the panel below the route's knots, each only when available, with the download symbols at the row's end (see `network-sync` "Base map ready for the ride"); there SHALL be no "More actions" menu. Where the row does not fit, Back to start SHALL show its icon only, still named "Back to start" to screen readers and on a long press on Android. The header SHALL stay one row on phones 360 dp wide. Icon buttons SHALL be announced by name to screen readers. In light and in dark appearance, the labels of all these actions SHALL have a contrast of at least 4.5:1, and their icons at least 3:1, against what they are shown on.

#### Scenario: Navigate stands out
- **WHEN** a complete route is planned in portrait
- **THEN** Navigate shows as a filled button with the navigation arrow, without a label, at the panel's top right edge over the map: round on iOS, and on Android a floating action button, a rounded square; below the knots, the panel shows Back to start with its label, if the route is not a round trip yet, then Share, Clear and, after an edit, Undo as icon buttons, and the download symbols at the end, in one row, also 360 dp wide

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
- **THEN** Navigate stands at the bottom right corner of the side panel, round on iOS and the floating action button on Android, and the last waypoint can be scrolled clear of it and tapped

#### Scenario: Back to start on a narrow phone
- **WHEN** a complete cycling route that is not a round trip is planned on a phone 360 dp wide, after an edit
- **THEN** the row shows Back to start as an icon only, Share, Clear, Undo and the map and network symbols in one row, and a screen reader announces "Back to start" as a button

#### Scenario: Stop in landscape on Android
- **WHEN** the rider is navigating on Android in landscape
- **THEN** Stop is the red floating action button at the bottom right corner of the side panel, in Navigate's place, and the side panel's header shows no Stop
