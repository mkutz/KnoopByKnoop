## ADDED Requirements

### Requirement: View kept on another width
When the map's width changes while planning, e.g. by rotating, folding or unfolding the phone, the map SHALL show at least the part that was in view before, zooming out if needed. When only the map's height changes, e.g. because the panel's hint takes another number of lines or the keyboard opens, the map SHALL keep its position and zoom, except while the panel comes to rest after a change of width.

#### Scenario: Hint on two lines at the knot zoom
- **WHEN** the app is in German on a phone in portrait, no waypoints are set, and the map is at the zoom where knots start to show, so the hint takes two lines with knots in view and one line without
- **THEN** the knots and the hint stay as they are while nobody touches the map, and do not switch back and forth

## MODIFIED Requirements

### Requirement: Landscape layout
In landscape, the app SHALL show the map and the waypoint list side by side, so both can be seen and used at the same time. While searching, the search field and its hits SHALL be at the top of the side panel, on both apps, see `place-search`, and the map SHALL keep its width. In portrait, the waypoint list SHALL stay a sheet over the map, except on a screen at least 600 points (iOS) or 600 dp (Android) wide, such as the unfolded inner screen of a foldable phone: such a screen SHALL be laid out as in landscape, and what these specs say about landscape SHALL apply to it.

How the map keeps what was in view when it gets another size is in "View kept on another width". In the side panel, the waypoints' remove controls, the ferries and the coming knots SHALL keep the same margin from the panel's edge as the summary above them, and a ferry's state, a waypoint's name and a coming knot's place SHALL take a second line rather than be cut off.

#### Scenario: Planning in landscape
- **WHEN** the device is in landscape and the user taps knots 12 and 45 on the map
- **THEN** the map and the waypoint list are visible next to each other, and the list shows 12 as start and 45 as end right away

#### Scenario: Rotating with a route
- **WHEN** a route from 12 via 30 to 45 is planned and the user rotates the device between portrait and landscape
- **THEN** the route, the map's position and the selected network stay as they were

#### Scenario: Map controls in landscape
- **WHEN** the device is in landscape
- **THEN** the network switch, the zoom buttons, the magnifier button, the info button and the attribution stay visible on the map, also while the user types in the search

#### Scenario: Typing in the search in landscape
- **WHEN** an Android device is in landscape with a route planned, and the user taps the magnifier button and types "Amsterdam" with the on-screen keyboard
- **THEN** the field and the hits show at the top of the side panel, the map keeps its width with the route on it, and picking a hit or Cancel brings the waypoints back with the same route

#### Scenario: Unfolded in portrait
- **WHEN** a route is planned on a foldable phone whose unfolded inner screen is 669 points wide, and the phone is unfolded and held in portrait
- **THEN** the map and the side panel are shown side by side, as in landscape, and not a sheet over the map

#### Scenario: Phone in portrait
- **WHEN** a route is planned on a phone whose screen is 440 points wide, held in portrait
- **THEN** the waypoint list is a sheet over the map

#### Scenario: Folding with a route
- **WHEN** the route 14 → 04 → 62 → 14 is planned and shown whole on the unfolded inner screen, and the user folds the phone
- **THEN** the outer screen shows the whole route, including 14 and 61 at its west end, with the same route and network

#### Scenario: Margins in the side panel
- **WHEN** a route with a ferry is planned in landscape
- **THEN** the ferry rows and the waypoints' remove controls are as far from the side panel's left edge as the route's length above them

#### Scenario: Narrow side panel
- **WHEN** the route 14 → 04 → 62 → 14 with the ferry 61 → 03 closed until 12:00 is planned on the unfolded inner screen in portrait, where the side panel is 268 points wide
- **THEN** the ferry row shows "Closed until 12:00" and the waypoint row "Start · Kinderdijk" in full, on two lines where needed
