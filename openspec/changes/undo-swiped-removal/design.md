## Context

The waypoint rows in the Android panel (`PlannerScreen.kt`, `items(order, key = { "${waypoints.hashCode()}-$it" })`) each wrap a `SwipeToDismissBox` whose state comes from `rememberSwipeToDismissBoxState()`. The key includes the list's hash so that after a removal a row doesn't take over the swipe state of the row that was at its index, which crashed `SwipeToDismissBox` before.

`rememberSwipeToDismissBoxState` is saveable: its `Saver` keeps the current value. `LazyColumn` keeps the saved state of an item whose key left the list. Undo restores the list from before the swipe, which has the same hash, so the swiped row comes back under the key it had, and its state comes back as dismissed. `onDismiss` then removes the waypoint again. Seen on the emulator: Undo pops the history entry and the second removal pushes it again, so `route-history.json` keeps the same entries.

The cause is inferred from the code, the library's saver and the history file. The first task confirms it before the fix.

## Goals / Non-Goals

**Goals:**
- A swipe-removed waypoint comes back with Undo and stays, as with ✕.
- Rows still never take over another row's swipe state (the crash the key guards against).

**Non-Goals:**
- Changing the row keys, the drag to reorder, or the history in the core.

## Decisions

**The swipe state isn't saved.** Each row creates its `SwipeToDismissBoxState` with `remember` instead of `rememberSwipeToDismissBoxState`, starting settled, with the same thresholds as now. A row that comes back after Undo then starts settled, whatever its key. A swipe in progress isn't worth keeping across a configuration change or a scroll: the row is either removed, which ends it, or springs back.
- *Alternative: a fresh key per edit* (e.g. a counter in the key instead of the list's hash). This also stops a restored row from matching a dismissed one, but every edit then recreates every row, which loses `animateItem` and could disturb a drag. Rejected.
- *Alternative: reset the state in `onDismiss`.* The row is removed in the same moment, so the reset races the removal and the saved value can still be the dismissed one. Rejected.
- *Alternative: forget the item's saved state on removal* (`SaveableStateHolder.removeState`). `LazyColumn` doesn't offer this for its items. Rejected.

**iOS is checked, not changed.** `PlannerView` deletes through `.onDelete` and keys rows by `WaypointRow.id`. The list is always in edit mode, so a row is removed with its minus control and Delete rather than a swipe, and SwiftUI keeps no state that could fire a delete again. The same steps are tried in the simulator; if Undo fails there too, the cause is looked for there and fixed in this change.

## Risks / Trade-offs

- [The crash the key guards against comes back] → The key stays as it is; only where the state is kept changes. The check removes rows one after another by swiping, and the first, a middle and the last row, without a crash.
- [The cause is something else] → Task 1.1 confirms it with a temporary log of `onDismiss` calls before the fix. If `onDismiss` doesn't fire twice, the design is revisited before going on.
