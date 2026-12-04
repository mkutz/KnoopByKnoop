# Proposal

## Why

The navigation header reads from left to right as "83, 1.2 km, › 30": the distance belongs to the knot before it, and as it counts down from "12.4 km" to "950 m" it pushes everything after it sideways. Far from a knot, the small knot after next adds a number the rider cannot act on yet. The maintainer wants the header to show only what matters for what the rider does right now, with the next knot always in the same place (mockups: https://claude.ai/artifact/MNhCDTneCZKJevycaaD9FE, board C, chosen 2026-12-04).

## What Changes

- **The next knot in the centre:** the next knot's badge stays at the horizontal centre of the header, at the same size far and close.
- **Distance on its left:** the distance to the next knot stands left of the badge, aligned to it, so it reads "1.2 km, 83".
- **A time estimate below the distance:** far from the knot, the time to it at the rider's pace, smaller and marked "≈", because it is an estimate, not a measurement. Close to the knot, it goes.
- **Nothing on the right while far:** the knot after next is no longer shown in the header far from a knot. Close to the knot, the arrow and the number to follow on its sign plate appear on the right, as now.
- **The end:** the end's badge in the centre, with distance and time on its left.
- **Screen readers** hear the new order with the time.
- **Navigate and Stop over the map on iOS:** both move from the panel to one round button on the panel's edge over the map, green Navigate while planning and red Stop while navigating, as on Android, so the header has the whole width.
- **The tap note below its knot:** the note after tapping a knot shows below that knot on the map, left of the map's buttons, in both apps, instead of right above the panel.

## Out of scope

- The progress strip, which keeps the position on the route, the coming stops and the arrival at the end.
- Off route, the wrong way, the way to the route and guided ways: their headers stay as they are.
- Outside the app (Android notification, iOS Live Activity and Dynamic Island): they keep today's rows, including the knot after next.
- The spoken notices, including the reminder "83 ahead, then 30".
- The web planner, which has no navigation.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `map-planning`: "Clear actions in the planner panel" puts Navigate and Stop over the map on iOS too; "Changing what a tapped knot became" puts its note below the knot.
- `knot-navigation`: "Number to follow" gets the centred layout, the time estimate and no knot after next while far; "Number to follow at large text sizes" follows the new layout.

## Impact

- Core: `HeaderRow.Far` and `HeaderRow.End` get the time to the next knot, from the pace of "Ferry arrival estimate", and new screen-reader texts in all four languages (`Texts.kt`).
- Android: `HeaderRowView.kt`. iOS: `HeaderRowView.swift`.
- Not touched: `NavigationService.kt` (notification) and the Live Activity, which read the same rows.
- Changelogs in all four languages.
