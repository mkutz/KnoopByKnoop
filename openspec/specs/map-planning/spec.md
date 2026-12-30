# map-planning Specification

## Purpose
Lets the user see a knooppunt network on a map and plan a route on it by choosing knots, using the route planning of `route-planning`.

## Requirements

### Requirement: Show the network on the map
The map SHALL show the knots of the selected, installed network type with their numbers, and the connections between them along their actual course, over a base map. The user SHALL be able to switch between the cycling and the hiking network.

#### Scenario: Cycling network of the Netherlands
- **WHEN** the cycling network is installed and the user opens the map over the Netherlands with the cycling network selected
- **THEN** the map shows the Dutch cycling knots with their numbers and their connections, continuing without a gap into Belgium and Nordrhein-Westfalen

#### Scenario: Switching to hiking
- **WHEN** the user switches from cycling to hiking
- **THEN** the map shows the hiking network instead at the same place, zoomed in far enough that knots are shown, and the current route is discarded after the user confirms

#### Scenario: Opening the map without a route
- **WHEN** the map opens and there is no route to show
- **THEN** it is zoomed in far enough that knots are shown and can be tapped

#### Scenario: Without matching geometry
- **WHEN** an installed network has no geometry that belongs to its graph, e.g. because its download failed
- **THEN** connections and the route are drawn as straight lines between knots, and planning works unchanged

#### Scenario: No network access
- **WHEN** the device has no network access
- **THEN** the knots and connections are still shown and planning works; the base map may be missing, except around the planned route once its map is stored, see `network-sync` "Base map around the route"

#### Scenario: Riding without a connection
- **WHEN** the base map of the planned route is stored and the rider navigates it with no network access
- **THEN** streets, villages, rivers and woods are shown along the route, in the light and in the dark map

#### Scenario: Attribution
- **WHEN** the map is shown
- **THEN** the attribution required by OpenStreetMap and the base map provider is visible, except on iOS in landscape while the user types in the search with the on-screen keyboard, when the hits and the keyboard cover the map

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

### Requirement: Show the route
The app SHALL show the planned route on the map along its actual course, together with its knot sequence, its total distance and the time it takes at an assumed pace of 16 km/h cycling and 4.5 km/h hiking, rounded as in `knot-navigation` "Rounded times and distances". Unreachable legs SHALL be pointed out. The knot sequence SHALL show each knot as a badge with its number, like on the map, and SHALL make the chosen waypoints clearly stand out from the knots the route only passes.

#### Scenario: Route summary
- **WHEN** the route goes from 12 via 7 to 45 over 3.5 km, with 12 and 45 as waypoints
- **THEN** the app shows 3.5 km with "about 13 min" below it, and the badges 12, 7 and 45 in this order, with 12 and 45 highlighted as start and end and 7 shown as a passed knot

#### Scenario: Unreachable leg
- **WHEN** a waypoint cannot be reached from the previous one
- **THEN** the app marks that leg as unreachable instead of showing a route summary

#### Scenario: Hiking time
- **WHEN** a hiking route is 3.5 km long
- **THEN** the app shows 3.5 km with "about 47 min" below it

#### Scenario: Long route time
- **WHEN** a cycling route is 40.0 km long
- **THEN** the app shows 40 km with "about 2 h 30 min" below it

### Requirement: Edit the waypoint list
The app SHALL list the waypoints in order. The user SHALL be able to move any waypoint to another position and to remove any waypoint; removing one of the last two SHALL leave the other as the start. Each row SHALL show a drag handle for moving and a remove button, so neither depends on a hidden gesture; screen readers SHALL offer moving up, moving down and removing as actions on the row.

#### Scenario: Reorder
- **WHEN** the waypoints are 12, 30, 7, 45 and the user moves 7 above 30
- **THEN** the waypoints are 12, 7, 30, 45 and the route on the map follows them

#### Scenario: Remove
- **WHEN** the waypoints are 12, 30, 45 and the user removes 30
- **THEN** the waypoints are 12, 45

#### Scenario: Start over
- **WHEN** the user clears the route
- **THEN** all waypoints are removed and the next tap sets a new start

#### Scenario: Visible handle
- **WHEN** the planner lists the waypoints 12, 30 and 45
- **THEN** each row shows a drag handle at its end

#### Scenario: Moving by the handle
- **WHEN** the user drags the handle of 7 above 30, without a long press first
- **THEN** the waypoints are 12, 7, 30, 45

#### Scenario: Long press still moves
- **WHEN** the user long-presses the row of 7 and drags it above 30
- **THEN** the waypoints are 12, 7, 30, 45

#### Scenario: Visible remove button
- **WHEN** the waypoints are 12, 30 and 45
- **THEN** each row shows a remove button, and tapping the one of 30 leaves 12, 45

#### Scenario: Removing one of two waypoints
- **WHEN** only the waypoints 12 and 45 are left and the user removes 45
- **THEN** 12 is left as the start, and the next tap sets the end

#### Scenario: Reordering with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) is on the row of 30, the second of 12, 30, 45
- **THEN** it offers the actions "Move up", "Move down" and "Remove", and "Move down" makes the waypoints 12, 45, 30

### Requirement: Keep the current route
The route being planned SHALL be restored after the app is closed and opened again.

#### Scenario: Restart
- **WHEN** the user plans a route from 12 via 30 to 45 and restarts the app
- **THEN** the same route with the same knots is shown again

#### Scenario: Knot gone after an update
- **WHEN** a waypoint's knot no longer exists in updated network data
- **THEN** the route is restored without that waypoint and the user is told which one was removed

### Requirement: Zoom controls
The map SHALL offer buttons to zoom in and out, in addition to the gestures of the platform, together as one control: zoom in above zoom out, on one background, as in "Map buttons in groups".

#### Scenario: Zooming out
- **WHEN** the user taps the zoom-out button
- **THEN** the map zooms out by one level around its center

#### Scenario: Zoom buttons as one control
- **WHEN** the map is shown
- **THEN** zoom in and zoom out sit on one shared background, separated by a thin line, and a screen reader announces them as "Zoom in" and "Zoom out"

### Requirement: Route knots stand out
On the map, knots the route passes SHALL be highlighted, so the route can be followed in dense areas. Start, end and stops SHALL be distinguishable from each other and from passed knots.

A knot's badge SHALL show its plate in the colour of the knot's sign region (see `network-data` "Sign region of each knot"): red for North Rhine-Westphalia, dark green for the Netherlands, blue for Belgium, and the app's green for a knot without a region. The badge SHALL show the knot's role by its fill:
- **Waypoint** (start, stop, end or round trip): a filled plate with a white number. Knots in North Rhine-Westphalia and Belgium SHALL also have a white ring inside the plate, as on their signs. Dutch knots SHALL have none.
- **Passed knot:** white, with one ring and the number in the plate colour.
- **Knot not on the route:** a grey ring and number, whatever its region.

A small dark symbol at the corner of a waypoint's badge SHALL tell the roles apart: ▶ for the start, a flag for a stop, ■ for the end, and a circular arrow for the start and end of a round trip. The waypoint list, the progress strip and the planner panel SHALL show badges as on the map. Red SHALL NOT be used on the map or in the planner panel to mark a problem, so it never reads like a German knot.

#### Scenario: Passed knots
- **WHEN** the route from 12 to 45 passes knot 7
- **THEN** knot 7 is highlighted as part of the route, and knots the route does not pass are not

#### Scenario: Start, stop and end
- **WHEN** the route has the waypoints 12, 30 and 45
- **THEN** 12 is marked as start, 30 as stop and 45 as end, each in its own way

#### Scenario: Round trip on the map
- **WHEN** the route is a round trip with the waypoints 12, 30 and 12
- **THEN** the map marks 12 once, in a way that shows it is both start and end

#### Scenario: Route in North Rhine-Westphalia
- **WHEN** a cycling route around Troisdorf starts at 25, passes 32 and ends at 29
- **THEN** 25 and 29 are red plates with a white ring and number, 25 with ▶ and 29 with ■ at the corner, and 32 is white with a red ring and number

#### Scenario: Route in the Netherlands
- **WHEN** a cycling route in Limburg starts at 95 and passes 1
- **THEN** 95 is a dark green plate with a white number and no ring, and 1 is white with a dark green ring and number

#### Scenario: Route in Belgium
- **WHEN** a cycling route in Haspengouw starts at 150
- **THEN** 150 is a blue plate with a white ring and number

#### Scenario: Route across the border
- **WHEN** a route starts at a Dutch knot and ends at a Belgian knot
- **THEN** the start is a dark green plate and the end a blue plate

#### Scenario: Knots not on the route
- **WHEN** a route in North Rhine-Westphalia is shown and knot 77 is not on it
- **THEN** 77 has a grey ring and number, not red

#### Scenario: Knot without a region
- **WHEN** a hiking route starts at knot 12
- **THEN** 12 is a plate in the app's green

#### Scenario: Data from before sign regions
- **WHEN** the installed network data has no sign regions
- **THEN** every route knot shows the app's green, with the roles shown by fill and corner symbol as above

#### Scenario: Off route on the map
- **WHEN** the rider is off route and the map shows the line to the route or a guided way
- **THEN** the line is dark, not red

### Requirement: Return to the start
The user SHALL be able to turn a route into a round trip with one action, which adds the start as the new end.

#### Scenario: Back to start
- **WHEN** the waypoints are 12, 30 and 45 and the user chooses to return to the start
- **THEN** the waypoints are 12, 30, 45 and 12

### Requirement: Route when zoomed out
Where knots are too small to show, the route SHALL be shown as its line only, without waypoint markers. Tapping the route there SHALL zoom the map to the whole route.

#### Scenario: Zoomed out
- **WHEN** a route is planned and the map is zoomed out so far that knots are not shown
- **THEN** the route is a line without markers

#### Scenario: Tapping the route when zoomed out
- **WHEN** the map is zoomed out and the user taps the route line
- **THEN** the map zooms to show the whole route

### Requirement: Riding direction
The route line SHALL show the riding direction.

#### Scenario: Direction arrows
- **WHEN** a route is shown on the map
- **THEN** arrows along its line point from the start towards the end

### Requirement: Waypoint list with badges
The waypoint list SHALL show each waypoint in one line as a badge with its number and its role, followed by the place the knot lies in where it has one (see `network-data` "Place of each knot"), each line no higher than a touch target (48 dp on Android, 44 pt on iOS). The place SHALL be named as on its signpost, followed by its name in the app's language in brackets where that differs; a name too long for the line SHALL be cut short. While navigating, the waypoint list SHALL NOT be shown, as the route is fixed then and the knot sequence shows it.

#### Scenario: Listing waypoints
- **WHEN** the waypoints are 12, 30 and 45
- **THEN** the list shows the badges 12 (start), 30 (stop) and 45 (end), styled like their markers on the map

#### Scenario: Compact waypoint list
- **WHEN** a route without ferries has four waypoints and the user expands the panel on a phone in portrait
- **THEN** the list shows all four waypoints without scrolling, each in one line

#### Scenario: Waypoint list while navigating
- **WHEN** the rider navigates a route with waypoints 12, 30 and 45
- **THEN** the panel shows the knot sequence and any ferries, but no waypoint list

#### Scenario: Place in the waypoint list
- **WHEN** the start 06 lies in Lohmar and the end 28 in Sankt Augustin
- **THEN** the list shows "Start · Lohmar" beside 06 and "End · Sankt Augustin" beside 28

#### Scenario: Waypoint in the open
- **WHEN** the stop 02 carries no place
- **THEN** its line shows its role only

#### Scenario: Place name in the app's language
- **WHEN** the app's language is German and the end lies in Liège
- **THEN** its line shows "End · Liège (Lüttich)", in German "Ende · Liège (Lüttich)"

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

### Requirement: Map, knots and courses one after the other
On start, the app SHALL show the map right away, then the knots and connections of the selected knot network as soon as its graph is read, and then the courses of the connections once its geometry is read; where the geometry is read before the knots are drawn, the knots MAY come with their courses. Planning SHALL be possible as soon as the knots are shown.

#### Scenario: Normal start
- **WHEN** the knot networks and their geometry are installed and the user starts the app
- **THEN** the map is shown first, then the knots, with straight connections until the courses are read, then the connections along their course, and no screen without a map is shown in between

#### Scenario: Planning before the courses are shown
- **WHEN** the knots are shown and the courses are not yet
- **THEN** tapping knots plans a route, which is drawn along its course as soon as the courses are shown

#### Scenario: Courses do not move the map
- **WHEN** the courses replace the straight connections
- **THEN** the map keeps its position and zoom, and the route stays as planned

### Requirement: Startup times
In a release build, the map SHALL be shown within 1 second after the app was started, and the knots of the selected knot network within 2 seconds, also on a first start without internet access. The times SHALL be measured from the tap on the app icon on the reference devices named in the design.

#### Scenario: Normal start on the reference devices
- **WHEN** the release build is started with installed knot networks and geometry
- **THEN** the map is shown within 1 second and the knots within 2 seconds

#### Scenario: First start without internet access on the reference devices
- **WHEN** the release build is installed and started for the first time in airplane mode
- **THEN** the map is shown within 1 second and the knots of the bundled graph within 2 seconds

### Requirement: Memory use
In a release build, the app's memory, counted as anonymous memory plus swap, SHALL stay below 600 MB while it shows a knot network, while it switches between the cycling and the hiking network, and while it navigates. It SHALL be measured on the reference devices named in the design, with the networks of the Netherlands, Belgium and Germany installed.

#### Scenario: Showing a network
- **WHEN** the release build shows the cycling or the hiking network with its courses, and the user pans and zooms across the Netherlands for a minute
- **THEN** the app's memory stays below 600 MB throughout

#### Scenario: Switching networks
- **WHEN** the user switches from cycling to hiking and back five times, each time waiting until the courses are shown
- **THEN** the app's memory stays below 600 MB throughout, also at the moment of each switch, and no switch takes longer than before

#### Scenario: Navigating
- **WHEN** the release build navigates a route for ten minutes
- **THEN** the app's memory stays below 600 MB throughout

### Requirement: Long routes in the panel
The planner panel (the sheet in portrait, the side panel in landscape) SHALL stay usable for routes of any length. The route's distance, the actions to clear the route and to return to the start, and the knot sequence SHALL stay at the top of the panel; the knot sequence SHALL be one line that scrolls sideways where it does not fit. The ferries of the route and the waypoint list SHALL scroll together below them.

#### Scenario: Long route
- **WHEN** the route passes so many knots that their badges do not fit into the panel
- **THEN** the distance, Clear, Back to start and the first badges are shown at the top, the user can swipe the badges sideways to see the rest of the route, and can scroll down through the ferries to the waypoint list

#### Scenario: Editing waypoints of a long route
- **WHEN** the route is long and the user scrolls to the waypoint list
- **THEN** the user can move and remove waypoints there as on a short route

#### Scenario: Short route
- **WHEN** the badges fit into one line and the ferries and waypoints fit into the panel
- **THEN** nothing scrolls

### Requirement: Ferries on the route
The route's knot list SHALL mark every ferry between the two knots it connects, and, while planning, SHALL list the ferries of the route, each in one line with where it is on the route, the numbers of the knots on both sides in riding order, and its status, cut off with "…" at the end where it does not fit. Tapping a ferry SHALL expand it to its name, its full status, its operating times as tagged, its fee and its website as far as they are known, with a note that they are according to OpenStreetMap; tapping it again SHALL collapse it. A ferry without known operating times SHALL be listed as such, so the user knows to check it.

#### Scenario: Route over a ferry
- **WHEN** the route crosses a river by a ferry that runs "Apr-Oct: Mo-Su 07:00-19:00" for €1.50
- **THEN** the knot list shows a ferry between the two knots on both banks, and lists the ferry in one line; expanded, it shows those times and that fee

#### Scenario: Ferry without known times
- **WHEN** the route uses a ferry without operating times in OpenStreetMap
- **THEN** the ferry's line says "Operating times not known" in red, and expanded, it notes to check them before going

#### Scenario: Several ferries
- **WHEN** the route uses two ferries
- **THEN** both are listed in the order the route reaches them

#### Scenario: Route without ferries
- **WHEN** the route uses no ferry
- **THEN** the knot list shows no ferries and no ferry list

#### Scenario: Offline
- **WHEN** the device has no internet access
- **THEN** the ferries and their details are shown as online

#### Scenario: Expanding a ferry
- **WHEN** the route uses two ferries and the user taps the first one
- **THEN** the first one shows its name, status, times, fee and website and the note "according to OpenStreetMap", the second one stays one line, and tapping the first one again collapses it

#### Scenario: Where the ferry is
- **WHEN** the route goes from 76 across Renkumse Veer to 02 and on to 20
- **THEN** the ferry's line starts with "⛴ 76 → 02", and its name "Renkumse Veer" is shown when it is expanded

#### Scenario: Ferries while navigating
- **WHEN** the rider starts navigating a route with ferries
- **THEN** the ferry list is replaced by the ferries on the progress strip, see `knot-navigation` "Ferries on the strip"

### Requirement: Ferry open now
The ferry list while planning, and the popover of a passed ferry while navigating, SHALL show for each ferry with known operating times whether it is open now according to OpenStreetMap and, where that can be told too, when that changes next, in the local time of the ferry's region. The status SHALL be shown in the ferry's line and the operating times as tagged when it is expanded, and the status SHALL stay current while the list is shown. When the operating times do not allow a sure answer, the ferry SHALL show no status.

#### Scenario: Open now
- **WHEN** a ferry runs "Apr-Oct: Mo-Su 07:00-19:00" and it is Wednesday, 16 June 2027, 14:00
- **THEN** the ferry's line shows "Open until 19:00", and expanded, "Apr-Oct: Mo-Su 07:00-19:00" below it

#### Scenario: Opens later today
- **WHEN** the same ferry is shown on Wednesday, 16 June 2027, 06:15
- **THEN** it shows "Closed until 07:00"

#### Scenario: Opens tomorrow
- **WHEN** the same ferry is shown on Wednesday, 16 June 2027, 20:00
- **THEN** it shows "Closed until tomorrow 07:00"

#### Scenario: Closed for the season
- **WHEN** the same ferry is shown on Wednesday, 2 December 2026
- **THEN** it shows "Closed until 1 April 07:00"

#### Scenario: Open past midnight
- **WHEN** a ferry runs "Mo-Th 06:00-24:00; Fr-Su 06:00-01:00" and it is Saturday, 19 June 2027, 00:30
- **THEN** it shows "Open until 01:00"

#### Scenario: Open around the clock
- **WHEN** a ferry runs `24/7; "Not in ice conditions"`
- **THEN** it shows "Open", and expanded, the tagged times with the comment

#### Scenario: Public holiday
- **WHEN** a ferry runs "Mo-Sa 06:00-19:00; PH,Su 09:00-19:00" and it is Christmas Day, Friday, 25 December 2026, 08:00
- **THEN** it shows "Closed until 09:00"

#### Scenario: Holiday in only some countries
- **WHEN** the same ferry is shown on Good Friday, 26 March 2027, 08:00, a public holiday in Nordrhein-Westfalen but not in the Netherlands or Belgium
- **THEN** it shows no status, only the tagged times

#### Scenario: School holidays
- **WHEN** a ferry runs "Sa,Su,PH 09:30-19:40; Mar-Sep SH 09:30-19:40" and it is Wednesday, 16 June 2027, 10:00
- **THEN** it shows no status, only the tagged times

#### Scenario: Unreadable times
- **WHEN** a ferry's operating times are tagged as "April-October"
- **THEN** it shows no status, only the tagged times

#### Scenario: Phone in another time zone
- **WHEN** a ferry runs "Apr-Oct: Mo-Su 07:00-19:00" and the phone is set to London time, where it is 18:30 on Wednesday, 16 June 2027 (19:30 in the Netherlands)
- **THEN** it shows "Closed until tomorrow 07:00"

#### Scenario: Closing while shown
- **WHEN** the ferry list is shown at 18:59 for a ferry that closes at 19:00
- **THEN** its status changes to closed within a minute after 19:00, without any action

#### Scenario: Offline status
- **WHEN** the device has no internet access
- **THEN** the status, including public holidays, is shown as online

### Requirement: Clear of the system bars
The map SHALL extend behind the system's status bar and navigation bar, while the status bar's and navigation bar's icons SHALL stay readable on it in light and dark appearance. The controls over the map, including the map's compass, and the planner panel SHALL stay clear of the system bars and the display cutout, so all of their area can be tapped and the status icons stay visible.

#### Scenario: Status bar on the light map
- **WHEN** the app shows the light map
- **THEN** the clock, the status icons and the notification icons are visible in dark colors above the map

#### Scenario: Status bar in dark mode
- **WHEN** the system is in dark mode, also after switching to it while the app is open
- **THEN** the status bar's and navigation bar's icons are light

#### Scenario: Tapping the top of the search field
- **WHEN** the user taps the search field near its upper edge
- **THEN** the search field gets the focus and the keyboard opens

#### Scenario: Landscape with a display cutout
- **WHEN** the phone is in landscape with the camera cutout on the left or the right
- **THEN** the search field, the network switch, the zoom buttons, the attribution and the side panel are not covered by the cutout or the navigation bar

#### Scenario: Compass below the status bar
- **WHEN** the map is rotated, so its compass button shows
- **THEN** the compass is below the search field, and the clock and the status icons, the battery among them, are not covered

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

### Requirement: Light and dark appearance
The app SHALL follow the appearance chosen in the info sheet, by default the system's light or dark appearance: the base map, the planner panel and the controls over the map SHALL all be light or all be dark. The dark base map SHALL show the same details as the light one, with water in blue and paths and roads visible against the land. Switching the appearance while the app is open SHALL switch the app without moving the map or changing the route, and without interrupting navigation. On Android, an appearance chosen in the info sheet SHALL reach the base map when the sheet closes, so the sheet's own switch stays smooth. The knots, the route and the highlighted knots SHALL stay distinguishable on the dark map.

#### Scenario: Dark mode
- **WHEN** the system is set to dark mode and the user opens the app
- **THEN** the base map, the planner panel, the search, the network switch and the zoom controls are dark

#### Scenario: Light mode
- **WHEN** the system is set to light mode
- **THEN** the app looks as before this change

#### Scenario: Switching while the app is open
- **WHEN** the user plans a route, zooms into it and switches the system to dark mode
- **THEN** the app turns dark, and the map shows the same area with the same route and waypoints

#### Scenario: Returning to the app
- **WHEN** the system is in dark mode and the user switches to another app and back, again and again
- **THEN** the map stays dark every time

#### Scenario: Switching while navigating
- **WHEN** the rider is navigating and the system switches to dark mode, e.g. automatically at sunset
- **THEN** navigation keeps running and announcing knots, and the app turns dark

#### Scenario: Route on the dark map
- **WHEN** a route with start, stops, end and ferries is shown on the dark map
- **THEN** start, stops, end, the passed knots, the ferries and the route line are as distinguishable as on the light map

#### Scenario: Offline in dark mode
- **WHEN** the base map cannot be loaded, e.g. offline on first start, and the system is in dark mode
- **THEN** the map shows the knot network on a dark background

#### Scenario: Lock screen in dark mode
- **WHEN** the rider navigates with the screen locked and the system is in dark mode
- **THEN** the navigation's notification or Live Activity on the lock screen is dark, with the number to follow readable

#### Scenario: Slow base map
- **WHEN** the app is online but the base map takes longer to load than the app waits for it, e.g. on the first start in dark mode
- **THEN** the map shows the knot network on the plain background first, and the base map replaces it as soon as it has loaded, without moving the map

#### Scenario: Details on the dark map
- **WHEN** the dark map shows an area with a river, a park, footpaths and cycleways
- **THEN** the river is blue, the park is green, and the footpaths and cycleways are drawn as on the light map, in colors visible on the dark land

#### Scenario: Choosing light
- **WHEN** the system is in dark mode and the user chooses Light in the info sheet
- **THEN** the base map, the planner panel, the controls and the status bar turn light, without moving the map or changing the route

#### Scenario: Choosing dark
- **WHEN** the system is in light mode and the user chooses Dark
- **THEN** the app turns dark

#### Scenario: Back to the system
- **WHEN** the user chooses System again
- **THEN** the app follows the system's appearance, also when it switches later

#### Scenario: Choice kept
- **WHEN** the user chose Light and starts the app again
- **THEN** the app is light, whatever the system's appearance

#### Scenario: Off route in dark mode
- **WHEN** the rider is off route in dark mode
- **THEN** the panel's header is light with dark text and arrow, and the rider's dot on the strip is a ring with ✕, readable on the dark panel, and none of them is red

#### Scenario: Off route in light mode
- **WHEN** the rider is off route in light mode
- **THEN** the panel's header is dark with white text and arrow, and the knot badges in it keep their plate colours

#### Scenario: Knots on the dark map
- **WHEN** a route in North Rhine-Westphalia is shown on the dark map
- **THEN** the waypoints are red plates, the passed knots white with a red ring, and the knots not on the route a grey ring and number on a dark disc

#### Scenario: Choosing the appearance in the info sheet
- **WHEN** the user opens the info sheet on Android and switches between Light and Dark several times
- **THEN** the sheet turns light or dark at once without stalling, and the base map follows the last choice when the sheet closes, showing the same area and route

### Requirement: Show my position
While planning, the map SHALL offer a button, in one group with the nearest knots button above the zoom buttons, see "Map buttons in groups", that centers the map on the rider's current position, at least at the zoom where knots are shown, and marks it with a dot that does not follow the rider. Location access SHALL be asked for on the first tap, and on the very first start of the app, when there is neither a saved map position nor a route. The position SHALL be found once per request, without updates afterwards.

#### Scenario: Centering on my position
- **WHEN** location access is allowed and the user taps the position button
- **THEN** the map centers on the user's position with the knots visible, and a dot marks the position

#### Scenario: First tap asks
- **WHEN** location access was never asked for and the user taps the position button
- **THEN** the app asks for access while using the app, and centers on the position once it is allowed

#### Scenario: First start
- **WHEN** the app starts for the first time, with no saved map position and no route
- **THEN** it asks for location access and, if allowed, centers on the user's position

#### Scenario: Later starts
- **WHEN** the app starts with a saved map position or a route
- **THEN** it does not ask for location access and shows the saved map position or the route as before

#### Scenario: Access denied
- **WHEN** location access is denied and the user taps the position button
- **THEN** the map does not move and the app says that it needs location access to show the position, and where to allow it

#### Scenario: No position found
- **WHEN** no position is found within 15 seconds
- **THEN** the map does not move and the app says that the position could not be found

#### Scenario: No tracking while planning
- **WHEN** the map was centered on the position and the user moves on
- **THEN** the dot stays where it was, the app takes no further positions, and the system shows no location indicator after the position was found

#### Scenario: Not while navigating
- **WHEN** the rider is navigating
- **THEN** the position button is not shown, as the map follows the rider and offers its recenter button

### Requirement: Export the route as GPX
The app SHALL export a complete planned route as a GPX 1.1 file and offer it in the system share sheet, through the choice "GPX for other apps" of Share in the panel (see `route-sharing` "Share the route"). The file SHALL contain the route's line along the knot network as one track, and each knot passed, in riding order, as a waypoint named with its number and typed as start, stop, end or knot. Export SHALL be offered only for a complete route whose line is known, not while navigating, and also offline.

#### Scenario: Export a route
- **WHEN** the user plans a cycling route from knot 12 through stop 40 to knot 34 and chooses Share and "GPX for other apps"
- **THEN** the share sheet opens with a file `knoop-by-knoop-cycling-12-34.gpx`

#### Scenario: Track along the network
- **WHEN** the exported file of a route is read
- **THEN** it is valid GPX 1.1 with one track whose points follow the route's line along the network from the start knot to the end knot

#### Scenario: Knots as waypoints
- **WHEN** the exported file of a route from 12 through 40 to 34 is read
- **THEN** it has a waypoint for every knot passed, in riding order, named with its number, and 12 is typed as start, 40 as stop and 34 as end

#### Scenario: Round trip
- **WHEN** a round trip from knot 12 back to 12 is exported
- **THEN** the first waypoint is 12 typed as start, the last is 12 typed as end, and the track starts and ends at knot 12

#### Scenario: No export without a complete route
- **WHEN** only a start is set, or the route's line is not loaded yet
- **THEN** "GPX for other apps" is not offered

#### Scenario: No export while navigating
- **WHEN** the rider is navigating
- **THEN** neither Share nor "GPX for other apps" is shown

#### Scenario: Export while offline
- **WHEN** the device is offline and a complete route with its line is planned
- **THEN** "GPX for other apps" opens the share sheet with the file

### Requirement: Knot badges at large text sizes
The knot badges in the panel SHALL show their numbers at the same size whatever the system text size, like the badges on the map, so a number always fits within its badge.

#### Scenario: Badge at the largest text size
- **WHEN** the system text size is at its largest and the panel shows the badge of knot 94
- **THEN** the badge shows "94" completely within its circle, at the same size as at the default text size

### Requirement: Route summary at large text sizes
At large system text sizes, the planner panel SHALL show the route's distance and time each in one line and completely. Where they do not fit next to the panel's actions, the actions SHALL be shown below them.

#### Scenario: Route summary at the largest text size
- **WHEN** the system text size is at its largest and the route is 4.1 km, about 15 min
- **THEN** the panel shows "4.1 km" and "about 15 min" each in one line and completely, with the actions below them

#### Scenario: Route summary at the default text size
- **WHEN** the system text size is the default
- **THEN** the distance and time are next to the actions, as before

### Requirement: Nearest knots
While planning, when the map shows no knots of the selected network, because there are none in its area or it is zoomed out too far for knots to show, the map SHALL offer a button below the position button, in the same group, that shows the nearest knots. With no waypoints set, the panel's hint SHALL say that no knots are in view and its "Nearest knots" button SHALL be the prominent action, see "Panel before a route".

#### Scenario: No knots in the area
- **WHEN** the map shows an area without knots and no waypoints are set
- **THEN** the map shows the button, and the panel's hint says "No knots in view" with "Nearest knots" as the prominent button

#### Scenario: Zoomed out too far
- **WHEN** the map is zoomed out so far that knots are not shown
- **THEN** the map shows the button

#### Scenario: Knots in view
- **WHEN** the map shows at least one knot
- **THEN** it does not show the button, and with no waypoints set, the panel's hint says "Tap a numbered knot on the map for the start."

#### Scenario: With waypoints set
- **WHEN** a start is set and the user moves the map to an area without knots
- **THEN** the map shows the button, and the panel still shows the route's state

#### Scenario: From the rider's position
- **WHEN** location access is allowed, the rider is 8 km from the nearest knot, and they tap the button
- **THEN** the map shows both their position, marked with a dot, and that knot, with the knots shown

#### Scenario: Clear of the controls
- **WHEN** the map moves to show the rider's position and the nearest knot
- **THEN** neither is hidden behind the search field, the network switch or the panel, and the button is gone, as a knot is in view

#### Scenario: Without location access
- **WHEN** location access was not allowed and the user taps the button
- **THEN** the app does not ask for it, and the map shows the knot nearest to the middle of the map

#### Scenario: No position found
- **WHEN** location access is allowed but no position is found within 15 seconds
- **THEN** the map shows the knot nearest to the middle of the map

#### Scenario: Far from the network
- **WHEN** the rider is so far from the nearest knot that the knots would not show with both in view
- **THEN** the map shows that knot, with the knots shown

#### Scenario: Other network
- **WHEN** hiking is selected and the nearest knot is sought
- **THEN** the map shows the nearest hiking knot, not a cycling one

#### Scenario: Not while navigating
- **WHEN** the rider is navigating
- **THEN** the button is not shown

#### Scenario: Nearest knots with a screen reader
- **WHEN** a screen reader reaches the button
- **THEN** it announces "Show the nearest knots" as a button

### Requirement: Icons on the network switch
Each choice of the network switch SHALL show an icon next to its word: a bike for cycling and a hiker for hiking. The icon SHALL have the color of the word. The switch SHALL behave as without the icons.

#### Scenario: The icons
- **WHEN** the network switch is shown
- **THEN** cycling shows a bike next to its word, and hiking a hiker next to its word

#### Scenario: Selected network
- **WHEN** the user switches from cycling to hiking without a route
- **THEN** hiking shows as selected, with its icon and word, and cycling as not selected

#### Scenario: Switching with a route
- **WHEN** a route exists and the user taps the other network
- **THEN** the app asks first, and the selection only changes after the user confirms

#### Scenario: On a narrow phone
- **WHEN** the switch is shown on a phone 360 dp wide, in English, German, Dutch or French
- **THEN** both words and icons and the info button show in full, on one row

#### Scenario: Larger text
- **WHEN** the text is at 130% on a phone 360 dp wide, in German and in French
- **THEN** both words can be read in full, and the info button can be reached

#### Scenario: Very large text
- **WHEN** the text is larger than 130%, up to the largest size, on a phone 360 dp wide in German
- **THEN** both words stay on one line, and the info button can be reached, by scrolling the switch if it does not fit

#### Scenario: In landscape
- **WHEN** the app is in landscape
- **THEN** the switch shows the icons and does not cover the search field or the side panel

#### Scenario: Screen reader
- **WHEN** a screen reader reaches the switch
- **THEN** it announces the words of the two choices and which one is selected, and not the icons

#### Scenario: Readable in both appearances
- **WHEN** the switch is measured in light and in dark appearance
- **THEN** its words and icons have a contrast of at least 4.5:1 to what they are shown on

### Requirement: Knots signposted at several places
A knot signposted at several places of one junction (see `network-data` "One knot per signposted junction") SHALL have its badge on the map at every one of them. The badges SHALL act as that one knot for tapping and highlighting; everywhere else the knot SHALL appear once. A route starting or ending at such a knot SHALL be drawn and exported from or to the signpost it uses.

#### Scenario: Badges at both signposts
- **WHEN** knot 02 is signposted at two places 195 m apart and the map shows them
- **THEN** a badge 02 is shown at each of the two places

#### Scenario: Tapping the other signpost
- **WHEN** no start is set and the user taps the badge 02 that is not the knot's main position
- **THEN** 02 becomes the start, the same knot as when tapping the other badge, and the waypoint list, the strip and the coming knots show 02 once

#### Scenario: Route through a knot with two signposts
- **WHEN** the route passes 02
- **THEN** both badges 02 are highlighted as part of the route

#### Scenario: Route starting at the other signpost
- **WHEN** the route starts at 02 and leaves it at the signpost near the L 16, 195 m from the knot's main position
- **THEN** its line starts at that signpost, without the path between the two badges, as a route leaving at the main position starts there

#### Scenario: Route ending at the other signpost
- **WHEN** the route ends at 02 and arrives at the signpost near the L 16
- **THEN** its line ends at that signpost

#### Scenario: Route through a knot between its signposts
- **WHEN** the route passes 02, arriving at one signpost and leaving at the other
- **THEN** its line includes the path between the two badges

#### Scenario: Next knot with two signposts
- **WHEN** the rider is navigating with 02 as the next knot
- **THEN** both badges 02 have the next-knot ring

#### Scenario: Knots with equal numbers on both banks
- **WHEN** two knots 30 on both banks of a river are separate knots, connected by a ferry
- **THEN** each has its own badge, and tapping one selects only that knot, as before

### Requirement: Routes through a knot with several signposts
A route passing a knot signposted at several places SHALL be drawn and exported through the signpost that fits the legs before and after it, the shortest way where several fit. Where the legs share no signpost, the line SHALL join them along the path between the signposts. The route's knots, distance and time SHALL NOT change.

#### Scenario: Through the signpost of the next leg
- **WHEN** the route goes 06 → 02 → 28, 02 → 28 leaves at the signpost near the L 16, and 06 → 02 reaches both signposts
- **THEN** its line goes straight to the signpost near the L 16 and on to 28, without the 02 by the river

#### Scenario: The other direction out of the knot
- **WHEN** the route goes 06 → 02 → 01, and 02 → 01 leaves at the 02 by the river
- **THEN** its line goes to the 02 by the river and on to 01, without the signpost near the L 16

#### Scenario: A stop at the knot
- **WHEN** 02 is a stop of the route 06 → 02 → 28
- **THEN** its line is the same as when the route only passes 02

#### Scenario: Back the same way
- **WHEN** the route goes 28 → 02 → 28, and 28 reaches 02 only at the signpost near the L 16
- **THEN** its line turns at that signpost, without the path to the 02 by the river and back

#### Scenario: No shared signpost
- **WHEN** the route goes 28 → 02 → 01, arriving at one signpost and leaving at the other
- **THEN** its line joins them along the path between the two badges

#### Scenario: Same distance
- **WHEN** the line of a route goes through another signpost than before
- **THEN** the route's distance, time and knots are the same

### Requirement: Route used in both directions
The route line SHALL be drawn beside its course, to the right in riding direction, so a stretch the route uses in both directions shows as two lines next to each other, each with its own arrows.

#### Scenario: A stretch used twice
- **WHEN** a route uses the same stretch in both directions
- **THEN** the map shows two lines next to each other there, with arrows pointing the opposite ways

#### Scenario: A stretch used once
- **WHEN** a route uses a stretch in one direction
- **THEN** the map shows one line there, slightly to the right of the course

#### Scenario: Tapping the route when zoomed out
- **WHEN** the map is zoomed out and the user taps the line beside the course
- **THEN** the map zooms to show the whole route, as before

### Requirement: Choose a route point on the map
Where knots are shown, a tap with no knot, route point or highlighted place within the tolerance SHALL offer "Add to route" at the tapped spot, and SHALL NOT change the route until it is chosen. "Add to route" SHALL add a route point at the spot as a tapped knot is added: the start if there is none, the end if there is no end, and otherwise where it adds the least distance, see "Plan by tapping knots". Once a route exists, the note of "Changing what a tapped knot became" SHALL follow. The offer SHALL be dismissible. A spot farther than 20 km on a cycling route, or 5 km on a hiking route, from every course of the network SHALL NOT be added; the user SHALL be told that the network has no knots within that distance.

#### Scenario: Knots go first
- **WHEN** the user taps a place with a knot within the tolerance
- **THEN** the knot is treated as tapped

#### Scenario: A route point goes first
- **WHEN** the user taps a place with a route point within the tolerance
- **THEN** nothing is offered and the route does not change

#### Scenario: Spot beside the route
- **WHEN** a route 25 → 32 exists and the user taps an empty spot beside its course and chooses "Add to route"
- **THEN** a route point at the spot is added as a stop, and the note offers to make it the start or the end, or to undo it

#### Scenario: Spot beyond the end
- **WHEN** a route 25 → 32 exists and the user taps an empty spot beyond 32 seen from 25 and chooses "Add to route"
- **THEN** the route point is the new end, and 32 a stop

#### Scenario: Offer and dismiss
- **WHEN** the user taps an empty spot or a highlighted place and closes the offer without choosing "Add to route"
- **THEN** the route is unchanged

#### Scenario: Offer without a route
- **WHEN** there is no waypoint yet and the user adds an empty spot with "Add to route", and then taps knot 28
- **THEN** the route goes from the spot to 28, and no note is shown

#### Scenario: Zoomed out
- **WHEN** knots are not shown and the user taps the map
- **THEN** nothing is offered

#### Scenario: Too far from the network
- **WHEN** hiking is chosen and the user taps a place 70 km from the nearest hiking course
- **THEN** nothing is offered, the route does not change, and the user is told there are no hiking knots within 5 km

### Requirement: What a chosen route point does
"Start here", "Add stop here" and "End here" are the start, stop and end buttons of the note for a route point. "Start here" SHALL make the route point the new start, "End here" the new end, and "Add stop here" a stop in the leg where it adds the least distance. A waypoint that was the start or end before SHALL become a stop, whether it is a knot or a route point.

#### Scenario: First waypoint
- **WHEN** there are no waypoints and the user adds an empty spot with "Add to route", then taps 28
- **THEN** the route goes from the point to 28

#### Scenario: End before the start
- **WHEN** 28 is the only waypoint and the user adds a place with "Add to route"
- **THEN** 28 is the start and the place the end

#### Scenario: Before an existing start
- **WHEN** the route is 02 → 28, a route point was added, and the user chooses "Start here"
- **THEN** the waypoints are the point, 02 as a stop, and 28

#### Scenario: After an existing end
- **WHEN** the route is 28 → 02, a route point was added, and the user chooses "End here"
- **THEN** the waypoints are 28, 02 as a stop, and the point

#### Scenario: An earlier route point
- **WHEN** the start is a route point and the user chooses "Start here" for another one
- **THEN** the new place is the start and the earlier point a stop, which the user can remove

#### Scenario: A round trip stops being one
- **WHEN** the route is a round trip from 12 and the user chooses "End here" for a route point
- **THEN** the waypoints keep 12 as start and as a stop, and the point is the end

### Requirement: A route point on a course
A tap with a course of the network within the tolerance SHALL put the route point at the nearest place on that course. Connections with a ferry SHALL be left out, as the data does not say where on the course the ferry is.

#### Scenario: On a course
- **WHEN** the user chooses "Start here" on the course of 02-06
- **THEN** the point is on the course, and the line begins there

#### Scenario: Through the fitting signpost
- **WHEN** the route starts at a route point on 02-06 before its branches to the two signposts of 02, and goes on to 28
- **THEN** its line goes straight to the signpost that fits 02 → 28, as in "Routes through a knot with several signposts"

#### Scenario: On a ferry connection
- **WHEN** the user chooses a place on the course of a connection with a ferry
- **THEN** the point is treated as away from the network

### Requirement: A route point away from the network
On a cycling route, a route point with no course within the tolerance SHALL connect to a nearby place on a course without a ferry, by a way found on the device from the path data, see `path-routing`. Otherwise, and on a hiking route, it SHALL connect by a straight line to the nearest place on a course, which SHALL be replaced by a way once the path data allows, only while planning. Planning SHALL never wait for a way, and the point's position SHALL NOT be sent anywhere.

#### Scenario: A way is found
- **WHEN** the user chooses a place 400 m from the network on a cycling route, with the squares around it installed
- **THEN** the point connects along a way on suitable paths, and the route's length and time include it

#### Scenario: Joining a nearby course
- **WHEN** the nearest course is across a river with no bridge nearby, and another course on the same side is a little further
- **THEN** the way joins the course on the same side, if its way is shorter

#### Scenario: While the path data loads
- **WHEN** the user chooses a place away from the network and the squares around it are not installed yet
- **THEN** the route is shown at once with a straight line, and the line is replaced by a way when the squares have arrived

#### Scenario: No path data
- **WHEN** the squares around the place can't be downloaded, e.g. without internet access, or the user deleted the ways
- **THEN** the point connects by a straight line, the planner says that its way and length are only straight, and planning keeps working

#### Scenario: No way found
- **WHEN** the installed squares don't connect the place to a course, e.g. as it is in a closed area
- **THEN** the point connects by a straight line, as without path data

#### Scenario: A hiking route
- **WHEN** the user chooses a place away from the network on a hiking route
- **THEN** the point connects by a straight line, and no path data is requested

#### Scenario: Nothing leaves the device
- **WHEN** the user chooses a place away from the network
- **THEN** no request contains the place, and only the squares around the route's course are requested, as for any cycling route

#### Scenario: The line on the map
- **WHEN** a route has a way to a point away from the network
- **THEN** that way is drawn differently from the route on the network, and a straight line differently from a way along paths

### Requirement: Route points on the map and in the list
A route point SHALL be shown as a flag instead of a number badge, on the map and in the waypoint list and knot sequence, with the word for start, stop or end for screen readers.

#### Scenario: On the map
- **WHEN** a waypoint is a route point
- **THEN** a flag marks its place

#### Scenario: In the list
- **WHEN** a waypoint is a route point
- **THEN** its row shows the flag, the word for its role, a handle and a remove button

#### Scenario: Removing the route point
- **WHEN** the waypoints are a route point, 02 and 28, and the user removes the route point
- **THEN** the route is 02 → 28

### Requirement: Round trips from a route point
The action to return to the start SHALL also be available when the start is a route point, and SHALL make the same place the end.

#### Scenario: Out and back from home
- **WHEN** the waypoints are a route point and 28, and the user returns to the start
- **THEN** the route goes from the point to 28 and back to the same point

### Requirement: Keeping route points
Route points and their ways SHALL be kept with the route across restarts, also before the courses are loaded, without path data and without internet access. A route point whose connection no longer exists after a data update SHALL connect anew to the nearest course. A route stored before route points existed SHALL still be restored.

#### Scenario: After a restart
- **WHEN** a waypoint is a route point with a way along paths, and the app is restarted without internet access
- **THEN** the same place and the same way are in the route, and its length is unchanged

#### Scenario: Connection gone
- **WHEN** a data update removed the connection of a route point
- **THEN** the point stays in the route and connects to the nearest course, as a newly chosen one does

#### Scenario: Older route
- **WHEN** a route stored by an earlier version is restored
- **THEN** its knots are restored as before

### Requirement: Route points in the GPX export
The GPX export SHALL contain a route point as a waypoint named for its role, and the track SHALL run along its way.

#### Scenario: Start point in the file
- **WHEN** a route starting at a route point is exported
- **THEN** the first waypoint is named "Start", has the type start, and the track begins at its position

#### Scenario: A stop in the file
- **WHEN** a route with a route point as a stop is exported
- **THEN** that waypoint is named "Stop" and has the type stop

### Requirement: Route points from a place
A route point chosen from a tapped highlighted place SHALL keep the place's kind and name. On the map, in the waypoint list and on the strip it SHALL show the place's icon instead of the flag, with the corner symbol of its role as on knots. The waypoint list SHALL show the role followed by the place's name, or by the kind's name when the place has none, and screen readers SHALL read the same. The kind and the name SHALL be kept with the route across restarts. Route points from a spot without a place SHALL keep the flag.

#### Scenario: Café as a stop
- **WHEN** the user taps "Eiscafé Riviera" and chooses "Add stop here"
- **THEN** the stop shows the food icon with the stop's corner symbol on the map and on the strip, and the waypoint list shows "Stop · Eiscafé Riviera"

#### Scenario: Place without a name as the end
- **WHEN** the user taps a drinking water point without a name and chooses "End here"
- **THEN** the end shows the water icon with the end's corner symbol, and the list shows "End · Drinking water"

#### Scenario: Start that becomes a stop
- **WHEN** the start is a café and the user chooses "Start here" at another spot
- **THEN** the café becomes a stop and keeps its icon and name

#### Scenario: Kept after a restart
- **WHEN** the route has a supermarket as a stop and the app is started again
- **THEN** the stop still shows the supermarket icon and its name

#### Scenario: Route saved before
- **WHEN** a route with a route point was saved before this change and is loaded
- **THEN** its route point shows the flag, as before

#### Scenario: Spot without a place
- **WHEN** the user taps an empty spot and chooses "End here"
- **THEN** the end shows the flag, as before

#### Scenario: Places switched off
- **WHEN** a café is a stop and the user turns the places off in the info sheet
- **THEN** the stop keeps the food icon

#### Scenario: Screen reader in the list
- **WHEN** a screen reader reaches the café stop in the waypoint list
- **THEN** it reads "Stop, Eiscafé Riviera" and offers to move and remove it by that name

### Requirement: Places useful on a ride
The map SHALL draw places from the base map that matter on a ride, each kind with its own icon and colour:
- **food and drink:** restaurants, cafés, fast food, bars, pubs, beer gardens and ice cream
- **supermarkets**
- **bicycle shops,** including bicycle repair, and bicycle repair stations where the base map has them
- **railway stations** and halts
- **water and toilets:** drinking water and public toilets
- **campsites,** not those for motorhomes only
- **hotels and guest houses:** hotels, motels, hostels and guest houses, not holiday homes

Like knots, places SHALL show one of three states and SHALL never draw more attention than the knots. A place close to the route SHALL be a small dot without icon at zoom 14; from zoom 15 a disc with its kind's icon, a size smaller than a knot badge, white or dark as the knots off the route; from zoom 16 with its name. A place away from the route, and any place without a route, SHALL take each of these steps one zoom later: a dot at zoom 15, a disc with its icon from zoom 16, its name from zoom 17, so places do not bury the network in town centres:
- **Away from the route, or without a route:** dot, ring and icon in the grey of the knots off the route.
- **Close to the route:** dot, ring and icon in the kind's colour.
- **A route point at a place, and the place whose card is open:** filled in the kind's colour with a white edge and icon, the size of a knot badge, at any zoom.

A place SHALL be close to the route when a detour there and back would take about five minutes at 16 km/h cycling or 4.5 km/h hiking, reckoning twice its straight-line distance from the route's course plus 30 %: about 500 m cycling and 150 m hiking. On the dark map, dots, rings and icons SHALL use a lighter tint of the kind's colour; the filled discs SHALL have the same colours on both maps. The kinds' colours SHALL differ from the knots' sign colours and from the route. The base map SHALL NOT draw these places a second time in its own style. The places close to the route SHALL be shown from zoom 14 and their names from zoom 16; the others from zoom 15 and their names from zoom 17. The knots, the route, the waypoints and the rider's position SHALL be drawn above them, and where a place's icon would overlap a knot's badge, the badge SHALL be shown and the place left out. The places SHALL be shown on the light and the dark map, for both network types, while planning and while navigating. They come with the base map, so where the base map is missing they are missing too; nothing beyond the base map SHALL be loaded to draw them.

#### Scenario: Places in a town
- **WHEN** there is no route and the map shows the centre of Troisdorf at zoom 16
- **THEN** cafés and restaurants, supermarkets, the bicycle shops and Troisdorf station each show their kind's icon in grey on a white disc with a grey ring, smaller than the knots' badges, without names

#### Scenario: Names close up
- **WHEN** the user zooms in to zoom 16 over a café close to the route
- **THEN** its name is shown next to its icon, while a café away from the route shows its name from zoom 17

#### Scenario: Places close to a cycling route
- **WHEN** a cycling route runs through Troisdorf, a café is 300 m from its course and a supermarket 1 km from it, at zoom 15
- **THEN** the café's ring and icon are in the food colour, and the supermarket's are grey

#### Scenario: Places close to a hiking route
- **WHEN** a hiking route passes a café 100 m from its course and a bakery 300 m from it
- **THEN** the café is in the food colour and the bakery grey

#### Scenario: Colours follow the route
- **WHEN** the user moves a stop, so the route no longer passes the café it passed before
- **THEN** the café turns grey, and the places along the new way get their colours

#### Scenario: Dots at zoom 14
- **WHEN** a cycling route runs through Troisdorf and the map shows it at zoom 14
- **THEN** each highlighted place close to the route is a small dot without icon in its kind's colour, the places away from it are not shown, and the knots are the only badges

#### Scenario: Place on the route filled
- **WHEN** a route has a stop at a café and the map shows it at zoom 14 or closer
- **THEN** the café is a filled disc in the food colour with a white icon and edge, the size of a knot badge, with the stop's corner symbol, while the cafés beside it are dots or outlined discs

#### Scenario: Zoomed out
- **WHEN** the map is at zoom 13
- **THEN** no highlighted places are shown

#### Scenario: Shown once
- **WHEN** a supermarket is highlighted
- **THEN** the base map's grey shop icon is not drawn at the same place

#### Scenario: Other places unchanged
- **WHEN** the map shows a pharmacy, a bank or a bike rental
- **THEN** they are drawn in the base map's own style, as before this change

#### Scenario: Knot next to a café
- **WHEN** a café is a few metres from a knot, so their icons would overlap
- **THEN** the knot's badge is shown in full and the café's icon is left out

#### Scenario: Under the route
- **WHEN** the route runs past a restaurant
- **THEN** the route line is drawn above the restaurant's icon

#### Scenario: Distinct from knots
- **WHEN** highlighted places are shown among Dutch, Belgian and German knots
- **THEN** no place close to the route has the colour of a knot's sign, and each kind can be told from the others by its icon, and close to the route also by its colour

#### Scenario: Places on the dark map
- **WHEN** the app is dark and the map shows highlighted places along a route at zoom 15
- **THEN** each is a dark disc, with a grey ring and icon away from the route and a light tint of its kind's colour close to it, as readable as on the light map, and a place on the route is filled in the same colour as on the light map

#### Scenario: Places while navigating
- **WHEN** the rider navigates through a town at zoom 15 or closer
- **THEN** the highlighted places are shown along the way, below the route and the rider's arrow, in their kinds' colours close to the route

#### Scenario: Places on a hiking map
- **WHEN** the hiking network is selected
- **THEN** the same places are highlighted

#### Scenario: Without the base map
- **WHEN** the base map cannot be loaded, e.g. offline on first start
- **THEN** the network is shown as before and no places are shown

#### Scenario: Campsites near Renesse
- **WHEN** a route runs through the dunes east of Renesse and the map shows them at zoom 15
- **THEN** the campsites show the campsite icon and the hotels and guest houses the hotel icon, each kind in its own colour where close to the route

#### Scenario: Motorhome sites and holiday homes
- **WHEN** the map shows a site for motorhomes only or a holiday home in a park
- **THEN** they are drawn in the base map's own style, as before this change

#### Scenario: Town centre without a route
- **WHEN** there is no route and the map shows the centre of Utrecht at zoom 15
- **THEN** the places are small grey dots without icons, and at zoom 14 no places are shown, so the network and its knots stand out

#### Scenario: Town centre with a route
- **WHEN** a cycling route runs through the centre of Utrecht and the map shows it at zoom 15
- **THEN** the places within about 500 m of the route show their icons in their kinds' colours, and the places further away are grey dots

### Requirement: Switch for places on the map
A switch in the info sheet SHALL turn the highlighted places off and on again. It SHALL be on by default, and the choice SHALL be kept across restarts. With the switch off, the map SHALL look as before the places were highlighted.

#### Scenario: Turning the places off
- **WHEN** the user turns the places off in the info sheet
- **THEN** the map shows no highlighted places, and the base map draws all its places in its own style as before this change

#### Scenario: Choice kept for places
- **WHEN** the user turned the places off and starts the app again
- **THEN** the places are still off

#### Scenario: Switch by default
- **WHEN** the app is started for the first time after this change
- **THEN** the switch is on and the places are shown

### Requirement: Route on the side of its direction
The route on the map, the line ahead while navigating, and the course navigation follows SHALL use, for each connection, the course of the direction the route takes it in.

#### Scenario: Route on its side of the road
- **WHEN** the route goes from 28 to 02 at the Sieg bridge in Siegburg-Zange, where each side of the road has its own way
- **THEN** the route on the map runs on the way for that direction, without crossing the road to the other side and back

#### Scenario: Out and back
- **WHEN** the route goes from 28 to 02 and back to 28
- **THEN** the map shows the way there and the way back on their own sides of the road

#### Scenario: Line ahead and off route
- **WHEN** the rider navigates from 02 to 28 on the way for that direction
- **THEN** the line ahead follows that way, and the rider is not told they are off route

#### Scenario: From a route point on the way back
- **WHEN** a stop lies on the connection between 02 and 06 and the route goes on from it to 02
- **THEN** the route from the stop to 02 follows the course from 06 to 02, not the course from 02 to 06 reversed

#### Scenario: Geometry without courses back
- **WHEN** the installed geometry file has no courses back, e.g. because it was published before this change
- **THEN** the route is drawn and followed as before

### Requirement: Route and bridges
When the geometry has bridge stretches, the map SHALL draw the base map's bridges, road, path and railway bridges with their outlines, over the route and the network's connections, with the same transparency everywhere, so the lines stay visible below them. The stretches of the route and of the connections that run on a bridge SHALL be drawn above the bridges. The route and the connections SHALL look the same below a bridge as anywhere else.

#### Scenario: Route under a bridge
- **WHEN** the planned route passes under a motorway bridge
- **THEN** the bridge is drawn semi-transparent over the route, and the route is visible below it

#### Scenario: Route over a bridge
- **WHEN** the planned route between 28 and 29 runs over a bridge
- **THEN** the route is drawn on top of that bridge

#### Scenario: Over and under the same bridge
- **WHEN** an out-and-back route runs over a bridge on the way out, and under that bridge on the way back
- **THEN** the route is drawn on top of the bridge where it runs over it, and below the semi-transparent bridge where it passes under it

#### Scenario: Connections and bridges
- **WHEN** a connection of the network passes under a bridge, and another one runs over it
- **THEN** the first is drawn below the semi-transparent bridge and the second on top of it

#### Scenario: Same transparency everywhere
- **WHEN** a bridge is near the route and another one is far from it
- **THEN** both are drawn with the same transparency, and the route keeps its colour and width below the bridge

#### Scenario: Dark map
- **WHEN** the route passes under a bridge on the dark map
- **THEN** the bridge is drawn semi-transparent in the dark map's colours over the route

#### Scenario: Offline map
- **WHEN** the base map cannot be loaded and the offline map is shown
- **THEN** no bridges are drawn, and the route is drawn as before

#### Scenario: Geometry without bridge stretches
- **WHEN** the installed geometry file has no bridge stretches, e.g. because it was published before this change
- **THEN** no bridges are drawn over the route or the connections

### Requirement: Quiet roads on the base map
The base map SHALL draw motorways and trunk, primary, secondary and tertiary roads, with their links, bridges and tunnels, in neutral greys and white instead of orange and yellow, on the light and the dark map, so the route line is the only orange line on the map. The roads SHALL keep their widths, names and number shields, and a bigger road SHALL still look wider than a smaller one. The copies of bridges over the route (see "Route and bridges") SHALL have the same quiet colours.

#### Scenario: Route along a motorway
- **WHEN** a route runs next to the A1 and crosses a Bundesstraße on the light map
- **THEN** the A1 and the Bundesstraße are light grey and white with a grey edge, the route is the only orange line, and the A1's number shield still shows

#### Scenario: Route along a motorway in the dark
- **WHEN** the same route is shown on the dark map
- **THEN** the A1 and the Bundesstraße are grey on the dark land, and the route is the only orange line

#### Scenario: Road hierarchy kept
- **WHEN** the map shows a motorway, a primary road and a residential street close together
- **THEN** the motorway is drawn widest and the residential street narrowest, as before

#### Scenario: Stored base map
- **WHEN** the rider is offline with the base map stored around the route
- **THEN** the big roads are drawn in the same quiet colours

#### Scenario: Bridge over the route
- **WHEN** a primary road bridges the route
- **THEN** the bridge drawn over the route has the quiet colour of the road, not yellow

#### Scenario: Switching the appearance
- **WHEN** the user switches from light to dark while the map shows a motorway
- **THEN** the motorway is quiet on the dark map too, right away

### Requirement: Bridge edges on the route
When the geometry has bridge stretches, the route and the line of the route ahead SHALL get the edges of a bridge on both sides where they run on a bridge, thin and partly transparent, so a stretch over a bridge can be told apart at a glance from one under a bridge. The network's connections SHALL get no edges.

#### Scenario: Under, then onto the same bridge
- **WHEN** the route passes under a bridge and then climbs onto it
- **THEN** the map shows the semi-transparent bridge across the route first, and the route with bridge edges on the bridge itself

#### Scenario: Edges on the dark map
- **WHEN** the route runs on a bridge on the dark map
- **THEN** the edges are light enough to see

#### Scenario: Connection on a bridge
- **WHEN** a connection of the network runs on a bridge
- **THEN** it is drawn on top of the bridge without edges

### Requirement: Map content above and below bridges
Knots, route knots, the next knot, the rider's position, the way to the route and the guided way SHALL stay above the bridges drawn over the route. While navigating, the line of the route ahead SHALL be drawn like the route, with the edges of a bridge where it runs on one. The ridden track SHALL stay on top of the bridges and of the route's stretches on them, so it stays visible where the rider crossed a bridge. Tunnels SHALL be drawn as the base map draws them.

#### Scenario: Knots and position stay on top
- **WHEN** a knot or the rider's position is under a bridge
- **THEN** the knot's badge and the position are drawn above the bridge

#### Scenario: Line ahead while navigating
- **WHEN** the rider navigates a route that passes under a bridge and then runs over another one
- **THEN** the line of the route ahead is drawn below the first bridge, and on top of the second with the edges of a bridge

#### Scenario: Ridden track
- **WHEN** the rider has ridden over a bridge
- **THEN** the ridden track is visible on that bridge, on top of the route

#### Scenario: Tunnel
- **WHEN** the route runs through a tunnel
- **THEN** the route is drawn as before, and the tunnel as the base map draws it

### Requirement: Tapping a place on the map
A tap on a highlighted place, its dot or its disc, SHALL show a card at the place with its kind's icon and its name, or the kind's name when the place has none, and its details. A tap SHALL hit a place within the touch tolerance of its position, however small it is drawn. While the card shows, the place SHALL be drawn filled, see "Places useful on a ride", instead of being marked with a flag. While planning, the card SHALL offer "Add to route" below the name, which SHALL add a route point at the place's position, not at the nearest course, as an empty spot is added, see "Choose a route point on the map". Showing the card SHALL NOT change the route. A knot or a route point within the touch tolerance SHALL go first. A place beyond the distance limit of "Choose a route point on the map" (20 km cycling, 5 km hiking from every course) SHALL show its name without "Add to route". While navigating, the card SHALL show the name only and SHALL NOT change the route or the navigation. A tap beside the card or Back SHALL close it.

#### Scenario: Name of a café
- **WHEN** the user taps the icon of "Eiscafé Riviera" in Troisdorf at zoom 16
- **THEN** a card at the café shows the food icon and "Eiscafé Riviera", with "Add to route" below it, and the route does not change

#### Scenario: Tapping a dot
- **WHEN** the map is at zoom 15 and the user taps just beside the dot of "Eiscafé Riviera", within the touch tolerance
- **THEN** the card shows "Eiscafé Riviera" as for a tap on its disc, and the dot is drawn as a filled disc while the card shows

#### Scenario: Chosen place filled
- **WHEN** the user taps an outlined café at zoom 16
- **THEN** the café is drawn as a filled disc while its card shows, with no flag on it, and outlined again once the card closes without adding it

#### Scenario: Place without a name
- **WHEN** the user taps a drinking water icon that has no name in the map data
- **THEN** the card shows the water icon and "Drinking water", in the app's language

#### Scenario: Stop at a place
- **WHEN** a route 25 → 32 exists and the user taps a supermarket 300 m off the course and chooses "Add to route"
- **THEN** the supermarket is added where it adds the least distance, here as a stop, the card closes, the note follows, and the route's way leads to it

#### Scenario: Place next to a course
- **WHEN** a café is 10 m beside a course, within the touch tolerance of both, and the user taps the café and chooses "Add to route"
- **THEN** the route point is at the café, not on the course

#### Scenario: Knot before a place
- **WHEN** a café's icon is within the touch tolerance of knot 45 and the user taps there
- **THEN** 45 is tapped as before, and no card shows

#### Scenario: Place far from the network
- **WHEN** hiking is chosen and the user taps a railway station 30 km from every hiking course
- **THEN** the card shows the station's name without "Add to route"

#### Scenario: Place while navigating
- **WHEN** the rider is navigating and taps a toilet icon
- **THEN** the card shows "Toilets" or the toilet's name without "Add to route", and the navigation and the route stay as they are

#### Scenario: Closing the card
- **WHEN** the card shows and the user taps beside it
- **THEN** the card closes, and nothing else happens with that tap

#### Scenario: Grey places unchanged
- **WHEN** the user taps a pharmacy drawn in the base map's own style
- **THEN** the tap works as on an empty spot: "Add to route" is offered without a name

### Requirement: Contacts on the place card
The card of a tapped highlighted place SHALL show the place's website and phone number from OpenStreetMap below its name, each with an action: the website opens in the browser, the phone number opens the phone's dialler with the number, without calling. A detail missing in OpenStreetMap SHALL be left out, not guessed, and a place without both SHALL show the card as before. The contacts SHALL be shown for every highlighted kind, while planning and while navigating. They come from the downloaded place details (see `network-sync` "Place details around the route"); where those are not installed, the card SHALL show what it can without them and SHALL NOT wait for them before showing the name. Showing or using the contacts SHALL NOT change the route or the navigation.

#### Scenario: Campsite with website and phone
- **WHEN** the user taps a campsite that has a website and a phone number in OpenStreetMap, with its place details installed
- **THEN** the card shows the campsite's name, its website and its phone number, each with its action, and the route point choices below

#### Scenario: Opening the website
- **WHEN** the user taps the website on the card
- **THEN** the website opens in the browser, and the route and the map stay as they are when the user comes back

#### Scenario: Calling a hotel
- **WHEN** the user taps the phone number of a hotel on the card
- **THEN** the phone's dialler opens with the number, and nothing is called until the user confirms there

#### Scenario: Website without a scheme
- **WHEN** a place's website is tagged as `www.example.nl`, without `https://`
- **THEN** the card shows it and opens `https://www.example.nl`

#### Scenario: Only a phone number
- **WHEN** a café has a phone number but no website in OpenStreetMap
- **THEN** the card shows the phone number with its action and no website row

#### Scenario: No contacts
- **WHEN** a drinking water point has neither a website nor a phone number
- **THEN** the card shows the water icon and its name as before, without empty rows

#### Scenario: Contacts while navigating
- **WHEN** the rider is navigating and taps a restaurant next to the route that has a website
- **THEN** the card shows the name and the website with its action, without the route point choices, and the navigation goes on

#### Scenario: Details not installed
- **WHEN** the user taps a place whose place details are not installed and cannot be downloaded
- **THEN** the card shows the icon and the name at once, as before this change, without contacts

#### Scenario: Details arriving after the tap
- **WHEN** the user taps a place while planning and its place details are downloaded while the card is open
- **THEN** the contacts appear on the open card without tapping again

#### Scenario: Several numbers
- **WHEN** a hotel's phone is tagged with two numbers separated by `;`
- **THEN** the card shows the first number

#### Scenario: Contacts with a screen reader
- **WHEN** a screen reader reaches the website or the phone number on the card
- **THEN** it reads the website or the number and announces that it opens the website or the dialler, as a button

### Requirement: Opening hours on the place card
The card of a tapped highlighted place with opening hours in its place details SHALL show whether the place is open now according to OpenStreetMap and, where that can be told too, when that changes next, worded as for ferries (see "Ferry open now"), in the local time of the covered area, with the opening hours as tagged below it. When the opening hours don't allow a sure answer, the card SHALL show only the tagged hours. The status SHALL stay current while the card is shown. A place without opening hours SHALL show neither.

#### Scenario: Café open now
- **WHEN** the user taps a café with "Mo-Su 08:00-18:00" on Wednesday, 16 June 2027, 14:00
- **THEN** the card shows "Open until 18:00" and "Mo-Su 08:00-18:00" below it

#### Scenario: Restaurant opening later
- **WHEN** the user taps a restaurant with "Tu-Su 17:00-22:00" on Wednesday, 16 June 2027, 14:00
- **THEN** the card shows "Closed until 17:00"

#### Scenario: Restaurant closed on its rest day
- **WHEN** the user taps the same restaurant on Monday, 14 June 2027, 14:00
- **THEN** the card shows "Closed until tomorrow 17:00"

#### Scenario: Lunch and dinner
- **WHEN** the user taps a restaurant with "Mo-Su 11:30-14:00,17:30-22:00" on Wednesday, 16 June 2027, 15:00
- **THEN** the card shows "Closed until 17:30"

#### Scenario: Hours the app can't be sure of
- **WHEN** the user taps a café with "Mo-Fr 08:00-18:00; SH off" on Wednesday, 16 June 2027, 10:00
- **THEN** the card shows no status, only "Mo-Fr 08:00-18:00; SH off"

#### Scenario: Unreadable hours
- **WHEN** a café's opening hours are tagged as "summer only, ask inside"
- **THEN** the card shows no status, only the tagged text

#### Scenario: Closing while the card is shown
- **WHEN** the card of a café that closes at 18:00 is shown at 17:59
- **THEN** its status changes to closed within a minute after 18:00, without any action

#### Scenario: Place without opening hours
- **WHEN** the user taps a campsite with a website but no opening hours
- **THEN** the card shows the website and no opening status or hours

#### Scenario: Opening hours while navigating
- **WHEN** the rider is navigating and taps a café next to the route whose place details are installed
- **THEN** the card shows its opening status and hours, and the navigation goes on

#### Scenario: Opening hours with a screen reader
- **WHEN** a screen reader reaches the opening status on the card
- **THEN** it reads the status followed by the tagged hours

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

### Requirement: Glass on the map
Everything that floats over the map SHALL share one glass look: the network switch, the info button, the button groups, the note after a tap, the card of a tapped spot or place, Navigate on Android and the notes over the map. On iOS it SHALL be Liquid Glass; on Android one slightly translucent surface with a soft border and shadow. Text and icons SHALL keep a contrast of at least 4.5:1 and 3:1.

#### Scenario: Note and card in glass
- **WHEN** the note after a tap or the card of a tapped place shows over the map
- **THEN** it has the same glass look as the map's buttons, on iOS Liquid Glass

#### Scenario: One look on Android
- **WHEN** the map shows the network switch, the info button, the button groups and a note
- **THEN** all of them have the same translucent surface, border and shadow

#### Scenario: Readable on glass
- **WHEN** the texts and icons over the map are measured against their glass background, over a light and a dark map
- **THEN** texts have a contrast of at least 4.5:1 and icons of at least 3:1

### Requirement: Panel before a route
With fewer than two waypoints, the panel SHALL show "Plan a ride", a start and an end slot with their labels, one hint line, and buttons "Search a place" and "Nearest knots". An empty slot SHALL look empty; the slot the next tap fills SHALL stand out. A set waypoint SHALL fill its slot with its badge and its label SHALL name its place. With a waypoint set, Clear SHALL replace "Nearest knots". After an edit, Undo SHALL follow them, also with no waypoint left, so a cleared route can be brought back.

#### Scenario: Nothing planned
- **WHEN** no waypoint is set and knots are in view
- **THEN** the panel shows "Plan a ride", two empty slots labelled "Start" and "End", the start slot standing out, "Tap a numbered knot on the map for the start.", and the buttons "Search a place" and "Nearest knots"

#### Scenario: Start set
- **WHEN** the user taps 48 in De Rips with nothing planned
- **THEN** the start slot shows the badge 48, labelled "Start · De Rips", the end slot stands out, the hint says "Now tap a knot for the end.", and the buttons are "Search a place" and Clear

#### Scenario: End chosen first
- **WHEN** an end was chosen before any start
- **THEN** the end slot shows its badge, the start slot stands out, and the hint says "Now tap a knot for the start."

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

### Requirement: Planning tools close on Navigate
When the user chooses Navigate, every planning tool still open SHALL close at once, before the position is found, since planning tools are not needed while the route is ridden: the card of a tapped place, a tapped spot or place still being added, which SHALL then not be added, the search with the marker of a chosen hit, and a map move for "Show my position" or "Nearest knots" not yet made, which SHALL then not be made. They SHALL stay closed when the user then cancels the start question.

#### Scenario: Place card on Navigate
- **WHEN** the card of a tapped café with "Add to route" is shown and the user chooses Navigate
- **THEN** the card goes away at once and the route is unchanged

#### Scenario: Spot being added on Navigate
- **WHEN** the user tapped an empty spot, chose "Add to route", and chooses Navigate while it is still worked out where it fits
- **THEN** nothing is added and nothing shows that it is being added

#### Scenario: Search hit on Navigate
- **WHEN** the map shows the marker of the search hit "Utrecht Centraal" and the user chooses Navigate
- **THEN** the marker goes away and the search is closed

#### Scenario: Pending map move on Navigate
- **WHEN** the user chose "Nearest knots" or "Show my position" and chooses Navigate before the map moved
- **THEN** the map does not move for it once the position or the knots are found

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

### Requirement: Map buttons for screen readers
A screen reader (TalkBack, VoiceOver) SHALL reach every button on the map while it shows: search, My position, the nearest knots, zoom in, zoom out and Recenter. Each SHALL be read with its label in the app's language.

#### Scenario: Map buttons with VoiceOver
- **WHEN** VoiceOver moves through the planner of a planned route on the iPhone
- **THEN** it reaches "Search places", "My position", "Zoom in" and "Zoom out", each read with that label

#### Scenario: Map buttons with TalkBack
- **WHEN** TalkBack moves through the planner of a planned route on Android
- **THEN** it reaches "Search places", "My position", "Zoom in" and "Zoom out", each read with that label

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

### Requirement: Corner symbols with a white edge
The small dark symbol at the corner of a waypoint's badge, see "Route knots stand out", SHALL have a thin white edge on the light and the dark map, and in the panels that show badges as on the map, so it stays visible where it reaches past the badge onto the map.

#### Scenario: Start on the dark map
- **WHEN** the app or the planner is dark and the route starts at knot 25
- **THEN** the ▶ symbol at the corner of 25's badge has a thin white edge and stands out against the dark map

#### Scenario: Corner symbol on the light map
- **WHEN** the app or the planner is light and the route ends at knot 28
- **THEN** the ■ symbol at the corner of 28's badge has the same thin white edge

### Requirement: No waypoint twice in a row
A route SHALL never have the same waypoint twice in a row: whatever puts a waypoint next to itself, an edit, a route file or link, or a restored route, SHALL keep it once and keep the rest. A waypoint that comes back with others in between SHALL stay.

#### Scenario: End of a round trip moved to the top
- **WHEN** the route is the round trip 07 → 92 → 69 → 07 and the user moves the last 07 above the first
- **THEN** the waypoints are 07, 92 and 69, and the app keeps running

#### Scenario: Only stop of a round trip removed
- **WHEN** the route is the round trip 07 → 92 → 07 and the user removes 92
- **THEN** 07 is left as the only waypoint, the start

#### Scenario: Stop between equal waypoints removed
- **WHEN** the route is 42 → 98 → 42 → 43 and the user removes 98
- **THEN** the waypoints are 42 and 43

#### Scenario: Route link with a knot twice in a row
- **WHEN** the user opens a route link that lists the waypoints 07, 07 and 92
- **THEN** the route 07 → 92 is shown and the app keeps running

#### Scenario: Stored route with a knot twice in a row
- **WHEN** the app starts with a stored route 07, 07, 92, 69, as an earlier version could save
- **THEN** the route 07 → 92 → 69 is shown and the app keeps running

#### Scenario: Knot gone between two equal waypoints
- **WHEN** the stored route is 07 → 30 → 07 → 45 and knot 30 no longer exists after a data update
- **THEN** the waypoints are 07 and 45, and the user is told that 30 was left out

#### Scenario: Round trip stays
- **WHEN** the route is the round trip 12 → 30 → 12
- **THEN** the waypoints stay 12, 30 and 12

### Requirement: Map layers built within little memory
Building a knot network's knots, straight connections and courses for the map SHALL NOT need the whole layer in memory at once: the memory a build needs beyond the network itself SHALL stay about the same however large the network is. A layer SHALL be the same as before, so layers kept from an earlier version stay valid, and a build that does not finish SHALL leave no layer behind. Two builds of the same layer at once SHALL both finish with that layer.

#### Scenario: Courses after a data update
- **WHEN** the hiking network's geometry was updated and the app builds its courses on an Android phone whose apps may use 192 MB of Java heap
- **THEN** the courses are shown without the app running out of memory

#### Scenario: Same layers as before
- **WHEN** the knots, straight connections and courses of a network are built
- **THEN** each is byte for byte the same as the one built by the previous version

#### Scenario: Build that does not finish
- **WHEN** building a layer fails partway
- **THEN** no layer is kept, and the next start builds it again

#### Scenario: Same layer built twice at once
- **WHEN** a layer is built while another build of the same layer is still running
- **THEN** both builds finish, and the layer is kept once

### Requirement: One network in memory at a time
Switching between the cycling and the hiking network SHALL let go of the previous network before the new one is read, so only one network is in memory at a time. A network SHALL be read only once at a time: when the data sync reports while a switch reads its network, the app SHALL wait for that read before checking whether the network has to be read again. The map SHALL keep its place meanwhile.

#### Scenario: Switching networks on a phone with little memory
- **WHEN** the app runs on an Android phone that gives an app only 192 MB of Java heap, and the user switches between the networks ten times
- **THEN** every switch shows the new network with its courses, without the app crashing

#### Scenario: Sync report during a switch
- **WHEN** the user switches to the hiking network shortly after the start, while the data sync is still reporting, and its layers are not cached yet
- **THEN** the hiking network is read once, and the app shows its knots and courses without crashing

### Requirement: View kept on another width
When the map's width changes while planning, e.g. by rotating, folding or unfolding the phone, the map SHALL show at least the part that was in view before, zooming out if needed. When only the map's height changes, e.g. because the panel's hint takes another number of lines or the keyboard opens, the map SHALL keep its position and zoom, except while the panel comes to rest after a change of width.

#### Scenario: Hint on two lines at the knot zoom
- **WHEN** the app is in German on a phone in portrait, no waypoints are set, and the map is at the zoom where knots start to show, so the hint takes two lines with knots in view and one line without
- **THEN** the knots and the hint stay as they are while nobody touches the map, and do not switch back and forth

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
