## ADDED Requirements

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
