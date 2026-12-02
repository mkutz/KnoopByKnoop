## Why

On Android, a waypoint removed by swiping its row away can't be brought back with Undo. Undo stays enabled but nothing changes, for a knot as for a place. Removing with the row's ✕ undoes fine. Found on the emulator on 2 December 2026 while checking the Compose update. The build before that update (d4c2144) behaves the same, so the bug is older. `map-planning` "Undo route edits" already says a removal is an edit Undo takes back; the swipe is the one way of removing that breaks it.

What happens: Undo takes the entry off the history and restores the route, but the restored row removes its waypoint again at once, which records the same edit again. The stored history keeps the entry, so every further Undo does the same.

## What Changes

- On Android, Undo after a swipe-removal brings the waypoint back, at its place in the list, and it stays. A further Undo takes back the edit before.
- A new scenario "Undo a swiped-away waypoint" under "Undo route edits", so the swipe is covered next to the ✕.
- On iOS, the list is always in edit mode, so a row is removed with its minus control and Delete, not by swiping. That path is checked too; it keeps no swipe state and works already (checked in the simulator on 2 December 2026).

## Out of scope

- Whether swiping a row should remove a waypoint at all. "Edit the waypoint list" asks for a visible remove button so removal doesn't depend on a hidden gesture; the swipe stays as an extra way.
- Redo, a snackbar with Undo after a removal, or any other change to Undo.
- The web planner, which has no swipe on its rows.
- Other uses of saved swipe state in the app; there are none besides the waypoint rows.

## Capabilities

### New Capabilities

### Modified Capabilities
- `map-planning`: "Undo route edits" gets the scenario "Undo a swiped-away waypoint". The requirement text doesn't change.

## Impact

- `apps/android`: `PlannerScreen.kt`, the waypoint rows' `SwipeToDismissBox` and its state.
- `apps/ios`: none expected; a check in the simulator.
- `openspec/checked-by-hand.md`: the new scenario, as the app has no UI tests for the panel.
- `CHANGELOG.md` and its German, Dutch and French versions: one line under "Unreleased".
