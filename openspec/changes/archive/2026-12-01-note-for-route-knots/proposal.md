## Why

Today, tapping a knot that already is a waypoint does nothing. That is on purpose: an accidental double tap shouldn't create a round trip or turn the start into a stop. But it is also a dead end. To make a stop the end, or to drop it, the user has to find the knot in the waypoint list.

The note after a tap already offers start, stop and end with badge previews, so a tap on a waypoint can open that note without changing anything. The maintainer asked for this in both apps and the web planner, with "Remove from route" added.

## What Changes

- **Opening the note:** tapping (in the planner: clicking) a knot, spot or place that is a waypoint of a route still doesn't change the route. It opens the note for that knot instead.
  - The line says what the knot is ("30 is a stop").
  - The button of its role is selected and inactive, as in the note after a tap.
  - The other roles can be chosen.
- **Remove from route:** a new trash button in this note, which acts as removing the waypoint in the list.
- **Reverse from the end:** in the end's note, the start button turns the route around. (Added after the Pixel check: making the end the start where it fits turned a stop into the end.)
- **Round trip from the start:** in the start's note, the end button makes the route return to the start, e.g. back home. (Added after the maintainer tried it on the iPhone.)
- **Undo:** each choice is one route edit that Undo takes back.
- **Closing:**
  - A role choice keeps the note open, as now.
  - Remove closes it.
  - The note goes away as the note after a tap does: after 6 seconds, with the next tap, or on Navigate.
- **Only start and end:** there is no stop button, and Remove leaves the other knot as the only waypoint, the start, as after the first tap.
- **Round trip:**
  - A stop's note offers only Remove beside its selected stop button, so the round trip stays one.
  - Tapping the knot that is both start and end opens a note with the round trip selected and "start only", which ends the route at the waypoint before. (Added after the iPhone check.)
- **Knots the route only passes:** tapping one still adds it as a stop, as today.
- **Where:** in the Android app, the iOS app and the web planner.

## Out of scope

- A knot that is a waypoint twice, other than the start and end of a round trip: the note is about its first place in the list.
- The lock of `keep-adding-at-the-end`. Whichever of the two changes comes second makes sure the lock isn't offered in this note, and that a tapped waypoint isn't moved to the end by the lock.

## Capabilities

### New Capabilities

### Modified Capabilities
- `map-planning`:
  - "Plan by tapping knots": a tapped waypoint opens the note instead of nothing.
  - New: "Note for a tapped waypoint", "Waypoint note on short routes and round trips", and "Round trip from the start's note".
- `web-planner`:
  - "Plan by clicking knots": a double click on a waypoint opens the note.
  - New: "Note for a clicked waypoint".

## Impact

- `modules/core`:
  - `TapOptions` gets a way to build the note for a waypoint, with the roles computed from the route without that waypoint.
  - It also gets a `remove` session, set only in this note.
  - `PlanningSession.tap` stays as it is: the route doesn't change.
- `apps/android` (`AppViewModel`, `PlannerScreen`'s note), `apps/ios` (`AppModel`, `PlannerView`), `web` (`Planner`, `PlannerPage`):
  - open the note on a tapped waypoint
  - the Remove button
  - the new line texts
- Texts in the apps' four languages and in `planner.properties`:
  - "%s is the start / a stop / the end"
  - "Remove from route"
- Tests in the core (`TapOptionsTest`), `web` `PlannerTest`, and hand checks on the devices.
