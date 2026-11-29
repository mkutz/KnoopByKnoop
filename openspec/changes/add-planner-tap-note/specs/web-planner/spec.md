## ADDED Requirements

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
