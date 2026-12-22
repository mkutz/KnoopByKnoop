# Spec Delta

## ADDED Requirements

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

## MODIFIED Requirements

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
