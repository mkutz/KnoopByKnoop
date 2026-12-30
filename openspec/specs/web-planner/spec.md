# web-planner Specification

## Purpose

The route planner in the browser at knoopbyknoop.com: planning a route on the knot networks on a big screen with the apps' rules, and handing it to the phone by link, QR code or file.

## Requirements

### Requirement: Planner page in every language
The website SHALL offer the planner at `/plan/` in English and at `/de/plan/`, `/nl/plan/` and `/fr/plan/`, with every text, number and distance in the page's language. The language switch SHALL keep the route being planned.

#### Scenario: Planner in Dutch
- **WHEN** a visitor opens `/nl/plan/` and plans a route of 3.4 km
- **THEN** the planner's texts are Dutch and the distance reads "3,4 km"

#### Scenario: Language switch keeps the route
- **WHEN** a visitor plans a route on `/plan/` and chooses Deutsch
- **THEN** `/de/plan/` opens with the same route

### Requirement: Without JavaScript
A browser without JavaScript, or one too old for the planner, SHALL see a page that says the planner needs a current browser with JavaScript and links to the apps in the stores, instead of an empty map.

#### Scenario: JavaScript turned off
- **WHEN** a visitor with JavaScript turned off opens `/de/plan/`
- **THEN** the page says in German that the planner needs JavaScript and shows the App Store and Google Play badges

### Requirement: Networks on the map
The planner SHALL show the knots of the cycling or the hiking network with their numbers, and the courses between them, over a base map, as the apps draw them, with a switch between the two networks on the map. Switching SHALL keep the map where it is.

#### Scenario: Cycling network around Siegburg
- **WHEN** a visitor opens the planner and moves the map to Siegburg
- **THEN** the cycling knots, among them 02, show with their numbers, joined by their courses

#### Scenario: Switch to hiking
- **WHEN** the visitor plans a cycling route in Zutphen and switches to hiking
- **THEN** the hiking knots and courses show instead, the map stays on Zutphen, and the route is the hiking route planned before, or empty

### Requirement: Routes per network
The planner SHALL keep a route and its undo history for each network. Switching the network SHALL keep the route of the network left, and switching back SHALL bring it back with its undo history. Opening a route of the other network SHALL be an edit of that network's route.

#### Scenario: Back to cycling
- **WHEN** the visitor plans the cycling route 02 → 83, switches to hiking, plans there and switches back to cycling
- **THEN** the cycling route is 02 → 83 again, and Undo takes back its last edit

#### Scenario: Hiking file opened while cycling
- **WHEN** the visitor plans cycling, opens a hiking route file, and chooses Undo
- **THEN** the hiking route is the one planned before the file was opened, and the cycling route is kept

### Requirement: Loading shown
While the network or its courses load, the planner SHALL say so over the map, with what is loading, until it is there. A failure to show one part of the planner SHALL NOT keep the network or its courses from loading.

#### Scenario: Network still loading
- **WHEN** a visitor opens the planner for the first time and the network has not arrived yet
- **THEN** the map says that the network is loading

#### Scenario: Courses still loading
- **WHEN** the knots are in but the courses are not
- **THEN** the map says that the courses are loading, and the notice goes once they are in

#### Scenario: Kept route with a ferry
- **WHEN** the planner is opened again with a kept route that crosses the Rhine by ferry
- **THEN** the route shows in the panel with its ferry, and the courses load

### Requirement: Network data from the website
The planner SHALL read the network data only from knoopbyknoop.com: the graphs, the courses, the path data and the place details of the latest weekly publication, each file checked against the published index as the apps check it. Path data and place details SHALL be read in the squares needed, not as whole files.

#### Scenario: Data of the latest publication
- **WHEN** the network data was published on Monday and a visitor opens the planner on Tuesday
- **THEN** the planner uses Monday's data, read from knoopbyknoop.com

#### Scenario: File not matching the index
- **WHEN** a data file read by the planner does not match the index's checksum
- **THEN** the planner does not use it and says that the network data could not be loaded

### Requirement: Data updated with the weekly publication
After each weekly publication of the network data, the website SHALL serve the new data within two hours, all files from the same publication at once.

#### Scenario: New publication
- **WHEN** the weekly workflow publishes new network data
- **THEN** within two hours, knoopbyknoop.com serves the new index and its files, and no page mixes files of two publications

### Requirement: First view
Without a kept route, the planner SHALL show the area of all networks. While the map is zoomed out too far to draw the knots, a note over the map SHALL say to zoom in or search a place, with a "Zoom in" button that zooms in on the map's centre until the knots show and a "Search a place" button that opens the place search. A click on the map SHALL zoom in on the clicked spot until the knots show.

#### Scenario: Click while zoomed out
- **WHEN** a visitor opens the planner for the first time and clicks near Siegburg
- **THEN** the map zooms in on Siegburg so its knots show, and the route stays empty

#### Scenario: Hint to zoom in
- **WHEN** the map is zoomed out too far to draw the knots
- **THEN** the map says to zoom in or search a place to see the knots, with the buttons "Zoom in" and "Search a place"

#### Scenario: Zoom in from the note
- **WHEN** the map is zoomed out too far to draw the knots and the visitor chooses "Zoom in" in the note
- **THEN** the map zooms in on its centre until the knots show, the note goes away, and the route stays as it was

#### Scenario: Search from the note
- **WHEN** the visitor chooses "Search a place" in the note
- **THEN** the search field opens over the map with the keyboard focus in it, as with the search button

### Requirement: Panel before a route in the planner
Without waypoints, the panel SHALL lead with planning: "Plan a ride", the instruction to click a knot on the map, and a "Search a place" button that opens the place search. Opening a route file and the note on dropping a file SHALL follow below it, quieter than the planning part. With a waypoint set, the panel SHALL show the route as before, and a cleared route SHALL keep Undo.

#### Scenario: Nothing planned in the planner
- **WHEN** a visitor opens the planner without a kept route
- **THEN** the panel shows "Plan a ride", "Click a knot on the map to start your route", and "Search a place" first, and "Open a route file" below them as a secondary button

#### Scenario: Search from the empty panel
- **WHEN** the visitor chooses "Search a place" in the empty panel
- **THEN** the search field opens over the map with the keyboard focus in it

#### Scenario: Panel with a route
- **WHEN** the route has a start
- **THEN** the panel shows "Open a route file" at its top, with Save/Share once the route can be shared, and the route below, as before, without "Plan a ride"

#### Scenario: Cleared route
- **WHEN** the visitor clears a route
- **THEN** the panel shows "Plan a ride" again, with Undo, which brings the route back

### Requirement: Panel keeps the focus
When the route changes, the panel SHALL keep the keyboard focus on the control that was used, or on the same control of the next waypoint where its own went away, and SHALL keep its scroll position and opened lists.

#### Scenario: Moving a stop with the keyboard
- **WHEN** a keyboard user moves the stop 83 down with the arrow key on its handle
- **THEN** the focus stays on the handle of 83 in its new place, so the next key press goes on from there

### Requirement: Plan by clicking knots
Clicking a knot SHALL change the route as tapping it does in the apps (see `map-planning` "Plan by tapping knots"), with the route computed by the same rules as in the apps, so the same waypoints on the same data give the same route in the planner and in the apps.

#### Scenario: Start, end and a stop
- **WHEN** the visitor clicks 02 in Siegburg, then 73, then 83, which lies between them
- **THEN** the route goes 02 → 83 → 73, along the same knots the apps find for these waypoints

#### Scenario: Double click on a waypoint
- **WHEN** the visitor clicks the start knot twice
- **THEN** the route stays as it was, and the note for the start opens

### Requirement: Edit the waypoints
The panel SHALL list the waypoints in riding order with their badges drawn as on the map, their numbers and towns. The visitor SHALL be able to remove a waypoint, move it to another place in the list by dragging its handle or with the arrow keys on it, return to the start for a round trip, reverse the route as in the apps (see `map-planning` "Reverse the route"), and clear the route. While a waypoint is dragged, the others SHALL slide aside to show where it lands.

#### Scenario: Reorder by dragging
- **WHEN** the route is 02 → 83 → 73 and the visitor drags 73 above 83
- **THEN** the route becomes 02 → 73 → 83

#### Scenario: Reorder by keys
- **WHEN** the route is 02 → 83 → 73 and the visitor presses the up arrow on the handle of 73
- **THEN** the route becomes 02 → 73 → 83

#### Scenario: Round trip in the planner
- **WHEN** the visitor chooses to return to the start on the route 02 → 83
- **THEN** the route becomes the round trip 02 → 83 → 02

#### Scenario: Reverse in the planner
- **WHEN** the route is 02 → 83 → 73 and the visitor chooses Reverse
- **THEN** the route becomes 73 → 83 → 02, and Undo brings back 02 → 83 → 73

#### Scenario: Reverse a round trip in the planner
- **WHEN** the route is the round trip 02 → 83 → 73 → 02 and the visitor chooses Reverse
- **THEN** the route becomes the round trip 02 → 73 → 83 → 02

### Requirement: Route summary in the planner
The panel SHALL show the route's total distance as soon as the route is complete, and in the route list each waypoint's distance from the start. Between two waypoints, the list SHALL show the leg's length and the knots it passes, in riding order, folded into one line that opens to a row for each with its distance from the start. An opened leg SHALL stay open as long as the same two waypoints follow each other, and no leg SHALL open unless the visitor opens it.

#### Scenario: Distance and knots
- **WHEN** the route 02 → 83 is complete
- **THEN** the panel shows its distance in kilometres, and between 02 and 83 the leg's length and the knots it passes in riding order

#### Scenario: Distance to a waypoint
- **WHEN** the route 02 → 83 → 73 is complete
- **THEN** 83 shows the length of the leg 02 → 83 as its distance from the start, and 73 the whole route's

#### Scenario: Opened leg after a reorder
- **WHEN** the route is 02 → 83 → 73, the visitor opens the leg 02 → 83, and then moves 73 above 83
- **THEN** no leg is open, as 02 and 83 no longer follow each other; moving 73 back opens the leg 02 → 83 again

### Requirement: Route points in the planner
Clicking the map away from any knot SHALL offer to add a route point there. A route point SHALL join the network and find its way as in the apps (see `map-planning` "What a chosen route point does").

#### Scenario: Route point at a café
- **WHEN** the visitor clicks a spot 300 m off the network and chooses to add it
- **THEN** the route goes to that spot along paths from the nearest course, as the apps plan it

### Requirement: Undo in the planner
Undo SHALL take back the last edit of the route, and each further Undo the edit before, for at least the last 50 edits, by the same rules as in the apps (see `map-planning` "Undo route edits"). Undo SHALL be shown only when there is an edit to take back. Redo SHALL bring back the edits Undo took back, latest first, and SHALL be shown only when there is one to bring back. A new edit or a switch of network SHALL drop what Redo could bring back.

#### Scenario: Undo a removed stop
- **WHEN** the visitor removes the stop 83 from 02 → 83 → 73 and chooses Undo
- **THEN** the route is 02 → 83 → 73 again

#### Scenario: Undo a cleared route
- **WHEN** the visitor clears the route 02 → 83 → 73
- **THEN** the panel shows Undo next to the hint for an empty route, and Undo brings back 02 → 83 → 73

#### Scenario: Redo an undone edit
- **WHEN** the visitor removes the stop 83 from 02 → 83 → 73, chooses Undo and then Redo
- **THEN** the route is 02 → 73, and Redo is no longer shown

#### Scenario: New edit drops redo
- **WHEN** the visitor chooses Undo and then clicks a knot that is added to the route
- **THEN** Redo is not shown

### Requirement: Route kept in the browser
The route of each network with its undo history, and the network shown last, SHALL be kept in the visitor's browser and restored when the planner is opened again in that browser, with the map showing the whole route. A change of the route in another tab of the same browser SHALL be taken over, so that no tab overwrites a newer route with an older one. Nothing of the route SHALL be sent to knoopbyknoop.com.

#### Scenario: Reload
- **WHEN** the visitor plans 02 → 83 → 73 and reloads the page
- **THEN** the route is 02 → 83 → 73 again

#### Scenario: Browser storage unavailable
- **WHEN** the browser blocks site storage
- **THEN** the planner works, and the route is only lost on reload

#### Scenario: Kept route in view
- **WHEN** the planner opens with a kept route whose courses bend away from its knots
- **THEN** the map shows the whole route with its courses, unless the visitor has moved the map meanwhile

#### Scenario: Route changed in another tab
- **WHEN** the visitor has the planner open in two tabs with 02 → 83, adds 73 in one tab and goes back to the other
- **THEN** the other tab shows 02 → 83 → 73, and Undo there takes back 73

### Requirement: Place search in the planner
The planner SHALL offer a search button on the map that opens a search field over the map, listing matching places, stations, addresses and businesses while the visitor types, in the page's language, within the area the networks cover, as the apps' search does (see `place-search` "Search while typing"). Choosing a hit SHALL move the map there and close the search.

#### Scenario: Station found in the planner
- **WHEN** the visitor types "Utrecht Centraal" and chooses the hit
- **THEN** the map moves to the station Utrecht Centraal

#### Scenario: Search unavailable in the planner
- **WHEN** the search service does not answer
- **THEN** the field says that search is not available right now, and planning works as before

### Requirement: Places in the planner
The map SHALL show the places useful on a ride as the apps do (see `map-planning` "Places useful on a ride"), from the same zoom level, without a switch to hide them. Clicking a place SHALL open a card at the place on the map with its name, its kind and, as far as known, its opening hours, website and phone number, and the choice to add it to the route as a route point named after it.

#### Scenario: Café on the card
- **WHEN** the visitor clicks a café with tagged opening hours
- **THEN** a card shows at the café its name, that it is a café, and its opening hours

#### Scenario: Place added to the route
- **WHEN** the visitor chooses to add the café "Eiscafé Riviera" to the route
- **THEN** the route goes to a route point at the café, named "Eiscafé Riviera"

### Requirement: Ferries in the planner
The panel SHALL list the ferries on the route with where they are on it, the knots on both sides, and, where the operating times allow, whether the ferry is open now and when that changes, in the ferry's local time, as the apps do (see `map-planning` "Ferries on the route" and "Ferry open now").

#### Scenario: Ferry on the route
- **WHEN** the route crosses a river by a ferry with tagged operating times, at a time it runs
- **THEN** the panel lists the ferry between its two knots and says it is open now, and until when

#### Scenario: Ferry listed without operating times
- **WHEN** the route uses a ferry without tagged operating times
- **THEN** the panel lists it as having no known operating times

### Requirement: Route link from the planner
For a complete route, the planner SHALL offer to copy the route's link (see `route-sharing` "Route link") and to show it as a QR code that a phone camera can read from the screen, both in Save/Share.

#### Scenario: Scan to the phone
- **WHEN** the visitor plans 02 → 83 → 73, chooses QR code and scans it with a phone that has the app
- **THEN** the app opens with the route 02 → 83 → 73

#### Scenario: Copy the link
- **WHEN** the visitor copies the link of the route 02 → 83 → 73
- **THEN** the clipboard holds a link starting with `https://knoopbyknoop.com/route/#` that opens the same route

### Requirement: Downloads from the planner
For a complete route, the planner SHALL offer in Save/Share to download it as a `.knoop` file and as GPX, with the same names and contents the apps write for the same route (see `route-sharing` "Share the route" and `map-planning` "Export the route as GPX").

#### Scenario: Same file as the app
- **WHEN** the visitor downloads the cycling route 12 → 40 → 34 as a route file
- **THEN** the file is named `knoop-by-knoop-cycling-12-34.knoop` and reads as the app writes this route

#### Scenario: GPX
- **WHEN** the visitor downloads the same route as GPX
- **THEN** the GPX file holds the route's line as one track and its knots as waypoints, as the apps export it

### Requirement: Open a route in the planner
The planner SHALL open a `.knoop` file chosen by the visitor or dropped on the map, and a route link opened in the browser, reading it as the apps do (see `route-sharing` "Reading a route file"), loading its route in place of the one being planned and showing it whole. Opening a route SHALL be an edit Undo can take back.

#### Scenario: Dropped file
- **WHEN** the visitor drops a `.knoop` file of the hiking route 12 → 45 on the map while planning a cycling route
- **THEN** the planner switches to hiking and shows the route 12 → 45 whole

#### Scenario: Link without the app
- **WHEN** a route link is opened on a computer
- **THEN** the planner opens with the link's route, in the browser's language where it is one of the four, else in English

#### Scenario: Not a route
- **WHEN** the visitor opens a file in which no two waypoints can be found
- **THEN** the route stays as it was, and the planner says the file holds no route it can open

### Requirement: Light and dark planner
The planner SHALL follow the browser's light or dark setting: the base map, the panel and the controls SHALL all be light or all be dark, with the dark base map as in the apps.

#### Scenario: Dark setting
- **WHEN** the visitor's system is set to dark
- **THEN** the planner shows the dark base map and a dark panel

### Requirement: No position in the planner
The planner SHALL NOT ask for the visitor's location, and SHALL send other sites only what the apps send them for the same use: the shown map area to the base map service and the typed text with the map's centre to the place search.

#### Scenario: Opening the planner
- **WHEN** a visitor opens the planner
- **THEN** the browser does not ask for permission to use the location

### Requirement: Planner start time
On a broadband connection, the planner SHALL show the base map at once and the network's knots within five seconds of opening it.

#### Scenario: First visit
- **WHEN** a visitor opens the planner for the first time on a 50 Mbit/s connection
- **THEN** the knots show within five seconds

### Requirement: Changing what a clicked knot became
After a clicked knot, or a spot or place added with "Add to route", was added to an existing route, the planner SHALL show the note the apps show (see `map-planning` "Changing what a tapped knot became"): one line saying what it became, and three buttons in the fixed order start, stop and end, each previewing that role with badges, the role it got selected and inactive. A choice SHALL change the route as the apps' buttons do, as one edit that Undo takes back, and SHALL keep the note open with the chosen role selected. The note SHALL go away 6 seconds after it appeared or after the last choice, with the next click on the map, with Undo, or when the route is cleared, but not by itself while the pointer is over it or the keyboard focus is in it. Its line SHALL be announced to screen readers.

#### Scenario: Note after a click
- **WHEN** the route is 02 → 83 and the visitor clicks 29, which becomes a stop
- **THEN** the note says "29 added as a stop" and offers the start (29 before 02), the stop (02, 29 and 83, selected) and the end (83 before 29)

#### Scenario: Stop made the end
- **WHEN** 29 was added as a stop to 02 → 83 and the visitor chooses the end in the note
- **THEN** the waypoints are 02, 83 as a stop, and 29; the note shows the end selected, and Undo brings back 02 → 29 → 83

#### Scenario: Note for an added spot
- **WHEN** the route is 02 → 83 and the visitor adds a spot beyond 83 with "Add to route", and it becomes the end
- **THEN** the note says "Added as the end", and its buttons preview the spot with the flag

#### Scenario: Note stays while used
- **WHEN** the note is shown and the keyboard focus is on its end button for more than 6 seconds
- **THEN** the note stays while the focus is in it, and goes away 6 seconds after the focus left it

#### Scenario: Note replaced by the next click
- **WHEN** the note for 29 is shown and the visitor clicks another knot that is added to the route
- **THEN** the note shows what that knot became, and the note for 29 is gone

### Requirement: Keyboard shortcuts in the planner
The planner SHALL act on these keys, taking Cmd and Ctrl alike and leaving all other keys to the browser:
- Cmd/Ctrl+F opens the place search with the focus in its field; left to the browser when the focus is already there.
- Cmd/Ctrl+Z is Undo; Cmd/Ctrl+Shift+Z and Ctrl+Y are Redo; in a text field all three are left to the browser.
- Cmd/Ctrl+S opens Save/Share over the map for a complete route; left to the browser without one.
- Cmd/Ctrl+O opens the choice of a route file.

#### Scenario: Find goes to the search
- **WHEN** the visitor presses Ctrl+F while the focus is on the map
- **THEN** the search opens with the focus in its field, and the browser's find does not open

#### Scenario: Second find for the browser
- **WHEN** the visitor presses Ctrl+F while the focus is in the place search
- **THEN** the planner leaves the key to the browser

#### Scenario: Undo by key
- **WHEN** the visitor removes the stop 83 from 02 → 83 → 73 and presses Cmd+Z
- **THEN** the route is 02 → 83 → 73 again, and Cmd+Shift+Z makes it 02 → 73

#### Scenario: Undo key while typing
- **WHEN** the visitor presses Ctrl+Z while the focus is in the place search
- **THEN** the route stays as it is, and the key is left to the browser

#### Scenario: Save the route by key
- **WHEN** the visitor presses Ctrl+S with the cycling route 12 → 40 → 34
- **THEN** Save/Share opens over the map, and the browser does not save the page

#### Scenario: Save key without a route
- **WHEN** the visitor presses Ctrl+S with no complete route
- **THEN** nothing opens, and the key is left to the browser

### Requirement: Escape closes the top layer
Escape SHALL close one open layer per press, the one on top first: Save/Share, then the note after a click, then a place card, then the search.

#### Scenario: Escape closes the note
- **WHEN** the note after a click and a place card are both open and the visitor presses Escape
- **THEN** the note is closed and the place card stays open

#### Scenario: Escape closes search hits
- **WHEN** only the search with its hits is open and the visitor presses Escape
- **THEN** the search is closed, and the typed text is there again when it is opened next

#### Scenario: Escape closes Save/Share
- **WHEN** Save/Share is open over the map and a place card is open, and the visitor presses Escape
- **THEN** Save/Share is closed and the place card stays open

### Requirement: List of keyboard shortcuts
Pressing ? outside a text field SHALL show a list of the planner's keyboard shortcuts in the page's language, with ⌘ on Apple devices and Ctrl elsewhere. The list SHALL close with Escape or its close button.

#### Scenario: Shortcut list opens
- **WHEN** the visitor presses ? on a page in German on a Mac
- **THEN** a list of the shortcuts opens in German, naming ⌘Z for Undo

#### Scenario: Question mark while typing
- **WHEN** the visitor types ? in the place search
- **THEN** the ? is typed into the field and no list opens

### Requirement: Shortcut hints in the planner
The planner SHALL show each key as a key cap, with ⌘ on Apple devices and Ctrl elsewhere, next to the label of every button with a shortcut, and SHALL name the keys of the search and shortcut list buttons in their tooltips. Each control with a shortcut SHALL also name its key to assistive technology. On a device without a keyboard, such as a phone or tablet with touch only, no key hints SHALL be shown.

#### Scenario: Hint on the search field
- **WHEN** the planner opens in English on a Windows computer
- **THEN** the search button's tooltip says "Search a place (Ctrl+F)"

#### Scenario: Hint on the Undo button
- **WHEN** the visitor has made an edit on a Mac
- **THEN** the Undo button shows ⌘Z next to "Undo"

#### Scenario: Hints on the file buttons
- **WHEN** the visitor has a route on a Mac
- **THEN** Save/Share shows ⌘S and "Open a route file" shows ⌘O, each next to its label

#### Scenario: No key hints on touch
- **WHEN** the planner opens on a phone
- **THEN** neither the buttons nor their tooltips show key hints

### Requirement: Note for a clicked waypoint
Clicking a knot, spot or place that is a waypoint of a route SHALL open the planner's note for it as the apps do (see `map-planning` "Note for a tapped waypoint"), without changing the route: the role it has selected, the other roles, and "Remove from route". Each choice SHALL be one edit that Undo takes back; Remove SHALL close the note. The note SHALL go away as the note after a click does.

#### Scenario: Note for a clicked stop
- **WHEN** the route is 02 → 83 → 73 and the visitor clicks 83
- **THEN** the route stays the same, and the note says "83 is a stop" and offers the start, the end and "Remove from route"

#### Scenario: Remove in the planner's note
- **WHEN** the route is 02 → 83 → 73, the visitor clicks 83 and chooses "Remove from route"
- **THEN** the waypoints are 02 and 73, the note is gone, and Undo brings back 02 → 83 → 73

### Requirement: The panel holds the plan
The panel beside the map SHALL hold the plan and what is done with it: the route's distance and time with Undo and Redo, the route list, returning to the start, clearing the route, Save/Share, opening a route file, and the ferries on the route. The network switch, the place search, the list of shortcuts and the card of a clicked place SHALL be on the map instead.

#### Scenario: Controls on the map
- **WHEN** a visitor opens the planner on a computer
- **THEN** the network switch, a search button and a button for the shortcuts show over the map, and the panel shows no search field and no switch

### Requirement: Save/Share in the planner
For a complete route, the panel SHALL offer one Save/Share button that opens a menu of Copy link, Route file (.knoop), GPX and QR code. Cmd/Ctrl+S SHALL show the same choices as a dialog in the middle of the map. Choosing one SHALL act as its own button did, and close the menu or the dialog.

#### Scenario: Save by key
- **WHEN** the visitor presses Ctrl+S with the cycling route 12 → 40 → 34 and chooses Route file (.knoop)
- **THEN** the planner downloads `knoop-by-knoop-cycling-12-34.knoop`, and the dialog closes

#### Scenario: Save/Share without a route
- **WHEN** no route is complete
- **THEN** there is no Save/Share button, and Ctrl+S is left to the browser
