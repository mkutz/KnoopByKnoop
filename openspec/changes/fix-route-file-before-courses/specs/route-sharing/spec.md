## MODIFIED Requirements

### Requirement: Reading a route file
When reading, the first knot SHALL be found by its node id, or where the id is missing or not in the network, by its number and its text matching the town of a knot. Every further knot, indented or not, SHALL be found among the knots connected directly to the knot before it, else as the nearest knot with its number within 5 km of the knot before. A knot after a route point SHALL be the nearest with its number within 5 km. A knot that cannot be found SHALL be left out and the next one found from the knot before it. The route SHALL be planned between the waypoints as on a restart; the knots passed SHALL only be used to find the knots after them. Blank lines and lines that are no list item SHALL be skipped. The user SHALL be told that the route differs from the file's list only when the app has found a complete route; a route that is not complete, e.g. because a route point cannot be joined to the network yet, SHALL NOT be compared.

#### Scenario: Knot found as a neighbour
- **WHEN** the file lists `- 02 <node id> Siegburg`, then `  - 28`, and a knot 28 is connected to Siegburg 02 while another 28 lies closer elsewhere
- **THEN** the route goes through the 28 connected to Siegburg 02

#### Scenario: Round trip back to the start
- **WHEN** the file ends with `- 02 Siegburg` after `  - 25`, and 25 is connected to Siegburg 02 while Bonn has a 02 of its own
- **THEN** the route ends at Siegburg 02

#### Scenario: Hand-written file without an id
- **WHEN** a file reads `# Along the Sieg`, `- 02 Siegburg`, `- 28`
- **THEN** it is read as a cycling route from Siegburg 02 to the 28 connected to it

#### Scenario: Knot skipped in a hand-written list
- **WHEN** the file lists 02 then 29, and 29 is not connected to 02 but lies 3 km from it
- **THEN** the route goes from 02 to that 29

#### Scenario: Knot not found
- **WHEN** the file lists `- 45` after 30, and no 45 is connected to 30 or lies within 5 km of it
- **THEN** the route is opened without 45, the knot after 45 is found from 30, and the user is told that 45 was left out

#### Scenario: Route different from the list
- **WHEN** the knots passed in the file between 02 and 83 differ from the route the app finds between them
- **THEN** the route found by the app is shown, and the user is told that it differs from the file's list

#### Scenario: Other lines skipped
- **WHEN** a file has a paragraph of notes below the title and a line `Date: 2027-05-01`
- **THEN** those lines are skipped and the knots are read

#### Scenario: Incomplete route not compared
- **WHEN** a file runs from a flag at home through 02 and 28 back to home, and the flags cannot be joined to the network yet
- **THEN** the user is not told that the route differs from the file's list

### Requirement: Open a route file
Opening a `.knoop` file from another app (Files, mail, a messenger, AirDrop, a downloads list) SHALL open the app and load the file's route in place of the one being planned, switching to the file's network where it differs, and show the whole route on the map. A route point SHALL connect to the network and find its way as a newly chosen one does. A file in which fewer than two waypoints can be found SHALL leave the route as it is, and the user SHALL be told the file holds no route the app can open. While navigating, the app SHALL say to stop navigating first and leave the route and the navigation as they are. When the network's courses are installed but still loading, the route SHALL open once they have loaded, so its route points join the network at once; when none are installed, it SHALL open without them.

#### Scenario: Open a shared route
- **WHEN** the user taps a `.knoop` file of the route 02 → 83 → 73 in a messenger while the app has another route planned
- **THEN** the app opens with the route 02 → 83 → 73, shown whole on the map

#### Scenario: Opened on the other network
- **WHEN** the app shows the cycling network and the user opens a file with `Network: hiking`
- **THEN** the app switches to hiking and shows the file's route

#### Scenario: Route point opened
- **WHEN** the file's last item is a position followed by "Eiscafé Riviera"
- **THEN** the route ends at a route point at that position named "Eiscafé Riviera", joined to the nearest course

#### Scenario: Not a route file
- **WHEN** the user opens a `.knoop` file in which no two waypoints can be found
- **THEN** the route being planned stays, and the user is told the file holds no route the app can open

#### Scenario: Opened while navigating
- **WHEN** the rider is navigating and opens a route file
- **THEN** the app says to stop navigating to open it, and navigation goes on with its route

#### Scenario: Undo an opened route
- **WHEN** the route 12 → 45 is planned, the user opens a file with the route 02 → 28 on the same network and chooses Undo
- **THEN** the route is 12 → 45 again

#### Scenario: Opened before the courses
- **WHEN** the app is closed, and the user opens a file whose route runs from a flag at home through 02, 28 and 29 back to home, on a network whose courses are installed
- **THEN** the app opens with the whole route, its flags joined to the network, and the user is not told that it differs from the file's list
