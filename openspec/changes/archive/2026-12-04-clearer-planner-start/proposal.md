# Proposal

## Why

A first-time visitor of the web planner sees "Open a route file" as the first and most prominent control in the sidebar. That is an action for people who already have a route. The instruction for planning, "Click a knot on the map to start your route", is grey text below it, and most of the sidebar is empty. Over the map, a note says "Zoom in or search a place to see the knots", but clicking it does nothing, and the search button is a small icon at the far edge of the map. The planner UX exploration of 2026-12-01 found both (`exploration/runs/2026-12-01-planner-ux/sessions/S1-first-use.md`, O1 and O2).

## What Changes

- **Empty panel leads with planning:** without waypoints, the panel opens with "Plan a ride", the instruction to click a knot, and a "Search a place" button that opens the search over the map, as the apps' panel before a route does (`map-planning` "Panel before a route").
- **Opening a route file becomes secondary:** without waypoints, "Open a route file" and the drop note move below the planning part, as a quiet button. With a route, the panel keeps its current order.
- **The zoom note acts:** the note over the map, shown while the knots are too small to draw, offers two actions: "Zoom in", which zooms in on the map's centre until the knots show, and "Search a place", which opens the search.

## Out of scope

- How places and knots look on the map, and where a search lands (done in knots-stand-out-from-places; a hit already shows at zoom 14).
- The "Or drop a .knoop file on the map" note once a route exists, the German wrap of "Routendatei öffnen" and the panel's order on phones (planned as tidier-hand-off-row).
- The apps' panel, which already has "Plan a ride".
- A "Nearest knots" button: the planner does not ask for the visitor's position (`web-planner` "No position in the planner").

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `web-planner`: "First view" makes the note over the map actionable; a new requirement "Panel before a route in the planner" gives the empty panel its order.

## Impact

- `web`: `PlannerPage.kt` (the panel's parts without waypoints, the note over the map), `MapView.kt` (zooming in on the centre), the planner's stylesheet.
- `website`: new texts in `content/{en,de,nl,fr}/planner.properties`.
