# Proposal

## Why

In the web planner's route list, a leg the visitor opened to see the knots it passes stays open by its place in the list, not by the leg. After a reorder, a leg the visitor never opened shows open and the one they opened closes (exploration 2026-12-01, `exploration/runs/2026-12-01-planner-ux/sessions/S1-first-use.md`, O9).

## What Changes

- An opened leg is remembered by the two waypoints at its ends. It stays open as long as those two waypoints follow each other; a leg that no longer exists drops out, and Undo brings it back open.
- No leg opens without the visitor opening it.

## Out of scope

- Remembering opened legs across reloads.
- The apps, which have no foldable legs.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `web-planner`: "Route summary in the planner" says what happens to an opened leg when the waypoints change.

## Impact

- `modules/core`: `RouteListItem.Leg` names the waypoints at its ends.
- `web`: `PlannerPage.kt` keeps the opened legs by their ends, in a small class the tests can reach.
