## Context

The note is built in the core: `TapOptions.of(before, after, knot)` gives what the tapped knot became and the three choices. Each choice's session comes from `PlanningSession.startAt`, `stopAt` or `endAt`. The apps keep the note in their view models (`AppViewModel.tapNote`, `AppModel.tapNote`). The web planner gets its note from `add-planner-tap-note`. A tap goes through `PlanningSession.tap(knot)`, a spot or place through `placed(point)`, both "where it fits".

## Goals / Non-Goals

**Goals:**
- One shared rule in the core for a tap while locked, so the three front ends can't drift apart.

**Non-Goals:**
- Storing the lock: it lives as long as the planning screen or page and is never saved.

## Decisions

**The core decides where a locked tap goes; the front ends hold the flag.** A `PlanningSession.tap(knot, atEnd: Boolean)` (and `placed(point, atEnd)`) uses `endAt` when `atEnd` is true and the route is not a round trip, and otherwise behaves as now. A tap on a knot that already is a waypoint still changes nothing. The flag itself is UI state (`addingAtEnd`) in `AppViewModel`, `AppModel` and `Planner`, because it ends with UI events (Navigate, network switch, Clear, open). Those are already handled in those three places, as for the note.
- *Alternative: the flag in `PlanningSession`.* It would be saved with the route, and Undo would restore it, which the proposal rules out. Rejected.

**Turning the lock on is the end choice plus the flag.** The lock button runs the note's end choice when the current role isn't END, so the route change is one edit that Undo takes back, and then sets the flag. Turning it off only clears the flag. `TapOptions` gets `canLock` (false for a round trip). The note's lock state comes from the front end's flag.

**Ending the lock where the note already closes.** Each front end clears `addingAtEnd` in the same places it handles Clear, opening a route, `returnToStart`, the network switch and Navigate ("Planning tools close on Navigate"). A route that becomes a round trip by other means, e.g. a stop moved to the end in the list, also ends it, checked after every edit as `session.canReturnToStart == false`.

**Looks.**
- Android: an `IconToggleButton` with a lock icon right of End in `TapNoteCard`.
- iOS: a `Toggle` styled as a button with `lock` / `lock.open` SF Symbols, in the note's glass.
- Web: a `button` with `aria-pressed`.

The panel line "Adding at the end" with an ✕ (the label is "Stop adding at the end") sits above the route's knots on all three.

## Risks / Trade-offs

- [The user forgets the lock is on, and a café tapped as a stop becomes the end] → the panel line is always shown while locked, and the note after that tap offers the stop button.
- [Rider plans part of the way back, unlocks, then taps a knot near the way out again] → "where it fits" is back, by choice. Accepted.
- [Three front ends] → the rule is in the core with its tests. Each front end has a hand check, and the planner has `PlannerTest`.
