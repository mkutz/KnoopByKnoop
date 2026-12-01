## Why

On a loop whose way back runs close to its way out, "where it fits" makes every knot of the way back a stop on the way out. On the maintainer's Rhine loop of 29 November, 13, 14, 30 and 29 each ended up as stops on the way out. Measured on the published data, each was cheaper as a stop than as the new end: 13 cost +1.7 km against +4.0 km, 30 +1.2 km against +6.2 km, 29 +1.0 km against +3.6 km. No distance rule can tell that the rider is planning the way back. The note can fix one knot at a time. Someone planning a long way back in riding order needs to say once: "from now on, at the end". The maintainer chose a lock in the note, for the end only, in both apps and the web planner.

## What Changes

- The note after a tap gets a lock button next to End: "Keep adding at the end". Turning it on makes the tapped knot the end, if it isn't already, and keeps the lock on.
- While the lock is on, every tapped knot, and every spot or place added with "Add to route", becomes the new end, and the old end becomes a stop. The note still appears after each tap, with End selected and the lock on, so a single knot can still be made a stop or the start.
- While the lock is on, the panel shows a line "Adding at the end" with a button to unlock. The note goes away after its 6 seconds as now, so this line is what shows the lock is on.
- The lock ends when the user unlocks it (in the note or the panel), clears the route, opens a route file or link, makes the route a round trip with Back to start, switches between cycling and hiking, or chooses Navigate. It isn't kept when the app is closed or the planner page is reloaded. The lock isn't offered for a round trip, which stays one.
- The same in the Android app, the iOS app and the web planner.

## Out of scope

- A lock for the start, or for stops, which is the normal behaviour anyway.
- A mode switch outside the note, like the "Add knots: Between | At end" switch removed in 0.16.0.
- Changing "where it fits" itself (e.g. a neighbour of the end becoming the end). It might come later, judged after riding with the lock.
- The note for a tapped waypoint from `note-for-route-knots`: the lock isn't offered there, and a tapped waypoint isn't moved to the end by the lock. Whichever change is applied second checks this.
- Undo taking the lock back: Undo takes back route edits, and turning the lock on or off isn't one, except for making the tapped knot the end.

## Capabilities

### New Capabilities

### Modified Capabilities
- `map-planning`: a new requirement "Keep adding at the end" in the apps.
- `web-planner`: a new requirement "Keep adding at the end in the planner". It needs the planner's note from the change `add-planner-tap-note`, and the capability is still in the change `add-web-planner`.

## Impact

- `modules/core`: no new routing. The locked tap uses `PlanningSession.endAt` (for a spot or place, the route point as the end), and `TapOptions.of` builds the note with End as the current role.
- `apps/android` (`AppViewModel`, `PlannerScreen.TapNoteCard`, the panel), `apps/ios` (`AppModel`, `PlannerView`), `web` (`Planner`, `PlannerPage`).
- Texts in the apps' four languages and in `planner.properties`.
- Tests in the core (`TapOptions`, the locked tap), `web` `PlannerTest`, and hand checks on the devices.
- Depends on `add-planner-tap-note` for the planner part; that change and `add-web-planner` are archived first.
