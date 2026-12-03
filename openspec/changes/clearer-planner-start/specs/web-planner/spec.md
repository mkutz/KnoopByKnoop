# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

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
