# Proposal

## Why

On camperforum.nl, NAWM asked on 29 December 2026 whether a round trip they found could be ridden the other way. The app can't do that today: the only way to turn a route around is the start button in the end's note ("Reverse from the end's note"), it works only for routes that are no round trip, and few find it. The workaround, dragging the stops into reverse order, works but nobody would guess it. Turning a route around is a common wish: a loop with the wind, the climb or the ferry at the other end, or the same ride home.

## What Changes

- A new icon button "Reverse" in the planner panel's action row, beside Back to start, Share, Clear and Undo, in the Android app, the iOS app and the web planner. It turns the route around: the waypoints in reverse order, and each leg planned again for its new riding direction, so routes whose ways differ by direction take the right course.
- A round trip stays a round trip from the same start, with its stops in reverse order: 14 → 61 → 62 → 14 becomes 14 → 62 → 61 → 14. Any other route gets its end as the new start.
- Shown for every route with a start and an end, not while navigating. Reversing is an edit that one Undo takes back.
- The start button in the end's note keeps working as before.

## Out of scope

- Reversing while navigating, or a "ride it the other way" choice when Navigate is pressed.
- A wished direction for suggested round trips (TestCase's hint), which stays an idea of its own.
- Reversing a single leg, or a reverse action in the waypoint notes of round trips.
- Any change to how routes are planned, shared or stored; route files and links hold the reversed waypoints like any other.

## Capabilities

### New Capabilities

### Modified Capabilities
- `map-planning`: "Clear actions in the planner panel" lists Reverse among the row's icon buttons; a new requirement "Reverse the route" says what it does; "Undo route edits" counts Reverse as an edit.
- `web-planner`: "Edit the waypoints" lets the visitor reverse the route.

## Impact

- `modules/core`: `PlanningSession.reversed()` exists already; a check for when Reverse is offered, and tests for round trips and route points.
- `apps/android`: `PlannerScreen.kt` action row, `AppViewModel.kt` (an edit like Back to start), a new icon and the string in English, German, Dutch and French.
- `apps/ios`: `PlannerView.swift` action row, `AppModel.swift`, an SF Symbol, the four strings.
- `web`: `PlannerPage.kt` actions, `Planner.kt`, the four texts.
- The panel row has to keep fitting on phones 360 dp wide.
- `CHANGELOG*.md` in all four languages.
