# Tasks

## 1. Note over the map

- [x] 1.1 In `PlannerPage.showMapStatus`, keep the loading texts as plain text, and while the knots are too small to draw show the zoom text with two buttons, "Zoom in" and "Search a place" (texts `map.zoomInButton`, `map.searchButton` in `website/content/{en,de,nl,fr}/planner.properties`); "Search a place" calls `openSearch()`
- [x] 1.2 In `MapView`, add `zoomToKnots()`: ease to `CLICK_ZOOM` on the map's centre; call it from "Zoom in"; add a test in `PublishedDataTest` next to `Click while zoomed out`: `Zoom in from the note - zooms the centre to the click zoom` (the zoom target comes from `zoomForClick` for the centre); verify with `./gradlew :web:jsTest`
- [x] 1.3 Style the note's buttons in the planner's stylesheet so the note stays one compact pill, light and dark; verify in the local planner at its first view: both buttons work, the note goes once the knots show

## 2. Panel before a route

- [x] 2.1 In `PlannerPage`, without waypoints draw a planning part first ("Plan a ride" heading, the `route.empty` instruction, a "Search a place" button calling `openSearch()`, Undo after a clear) and the hand-off row after it with "Open a route file" as a secondary (not primary) button and the drop note; with a waypoint keep the current order; texts `route.planARide`, `route.searchButton` in all four languages; verify with `./gradlew :web:jsTest` and the site build
- [x] 2.2 Check in the local planner, light and dark, English and German: first view, a search from the panel, a first click on a knot (the panel switches to the route), Clear route and Undo

## 3. Checks and release notes

- [x] 3.1 Add to `openspec/checked-by-hand.md` under `web-planner`: Search from the note, Nothing planned in the planner, Search from the empty panel, Panel with a route, Cleared route — in the local or published planner; update the line for Hint to zoom in to mention the two buttons; verify with `./gradlew checkScenarios`
- [x] 3.2 Add an entry to the Unreleased section of `CHANGELOG.md` and its German, Dutch and French versions
- [x] 3.3 Run `./gradlew spotlessApply check` and `./gradlew checkScenarios -Pchange=clearer-planner-start`, and verify both pass
