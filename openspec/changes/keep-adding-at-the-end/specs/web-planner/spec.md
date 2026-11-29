## ADDED Requirements

### Requirement: Keep adding at the end in the planner
The planner's note (see "Changing what a clicked knot became") SHALL offer "Keep adding at the end" as the apps do (see `map-planning` "Keep adding at the end"), with the same effect on clicked knots and on spots and places added with "Add to route", the same line in the panel, and the same ways of ending it, where switching the network is the planner's switch between cycling and hiking. The lock SHALL NOT be kept when the page is reloaded, and the lock button SHALL be reachable and announced with the keyboard and screen readers.

#### Scenario: Locked in the planner
- **WHEN** the visitor turns on "Keep adding at the end" in the note for 29 on the route 02 → 29 → 83, and then clicks 27 and 73
- **THEN** the waypoints are 02, 83, 29 and 27 as stops, and 73 as the end, and the panel shows "Adding at the end"

#### Scenario: Lock gone after a reload
- **WHEN** the lock is on and the visitor reloads the planner
- **THEN** the route is kept, the lock is off, and the panel doesn't show "Adding at the end"
