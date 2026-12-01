## ADDED Requirements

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

## MODIFIED Requirements

### Requirement: Networks on the map
The planner SHALL show the knots of the cycling or the hiking network with their numbers, and the courses between them, over a base map, as the apps draw them, with a switch between the two networks on the map. Switching SHALL keep the map where it is.

#### Scenario: Cycling network around Siegburg
- **WHEN** a visitor opens the planner and moves the map to Siegburg
- **THEN** the cycling knots, among them 02, show with their numbers, joined by their courses

#### Scenario: Switch to hiking
- **WHEN** the visitor plans a cycling route in Zutphen and switches to hiking
- **THEN** the hiking knots and courses show instead, the map stays on Zutphen, and the route is the hiking route planned before, or empty

### Requirement: Panel keeps the focus
When the route changes, the panel SHALL keep the keyboard focus on the control that was used, or on the same control of the next waypoint where its own went away, and SHALL keep its scroll position and opened lists.

#### Scenario: Moving a stop with the keyboard
- **WHEN** a keyboard user moves the stop 83 down with the arrow key on its handle
- **THEN** the focus stays on the handle of 83 in its new place, so the next key press goes on from there

### Requirement: Edit the waypoints
The panel SHALL list the waypoints in riding order with their badges drawn as on the map, their numbers and towns. The visitor SHALL be able to remove a waypoint, move it to another place in the list by dragging its handle or with the arrow keys on it, return to the start for a round trip, and clear the route. While a waypoint is dragged, the others SHALL slide aside to show where it lands.

#### Scenario: Reorder by dragging
- **WHEN** the route is 02 → 83 → 73 and the visitor drags 73 above 83
- **THEN** the route becomes 02 → 73 → 83

#### Scenario: Reorder by keys
- **WHEN** the route is 02 → 83 → 73 and the visitor presses the up arrow on the handle of 73
- **THEN** the route becomes 02 → 73 → 83

#### Scenario: Round trip in the planner
- **WHEN** the visitor chooses to return to the start on the route 02 → 83
- **THEN** the route becomes the round trip 02 → 83 → 02

### Requirement: Route summary in the planner
The panel SHALL show the route's total distance as soon as the route is complete, and in the route list each waypoint's distance from the start. Between two waypoints, the list SHALL show the leg's length and the knots it passes, in riding order, folded into one line that opens to a row for each with its distance from the start.

#### Scenario: Distance and knots
- **WHEN** the route 02 → 83 is complete
- **THEN** the panel shows its distance in kilometres, and between 02 and 83 the leg's length and the knots it passes in riding order

#### Scenario: Distance to a waypoint
- **WHEN** the route 02 → 83 → 73 is complete
- **THEN** 83 shows the length of the leg 02 → 83 as its distance from the start, and 73 the whole route's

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
