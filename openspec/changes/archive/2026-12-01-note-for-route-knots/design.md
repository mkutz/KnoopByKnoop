## Context

- `PlanningSession.tap(knot)` returns the same session for a knot that is already a waypoint.
- `TapOptions.of(before, after, knot)` builds the note after a tap:
  - The roles come from `before`, the route without the knot: `startAt`, `stopAt`, `endAt`.
  - The current role's session is `after`.
  - It returns `null` when `before` has no route or nothing changed. That is why a tapped waypoint opens no note today.
- `PlanningSession.removeWaypoint(position)` removes any waypoint. Removing one of the last two leaves the other as the start (`canRemoveWaypoints`).
- The apps and the planner call `TapOptions.of` after a tap. Each holds the note as state with its 6 s timer, and turns each choice into one edit, so Undo takes it back.

## Goals / Non-Goals

**Goals:**
- One core function that builds the waypoint note, so the apps and the planner offer the same roles and previews.
- No change to what a tap does to the route.

**Non-Goals:**
- The keep-adding lock.

## Decisions

**Build the note from the route without the waypoint.**
- `TapOptions.forWaypoint(session, knot): TapOptions?` works like this:
  - It finds the knot's first position among the waypoints.
  - It sets `before = session.removeWaypoint(position)` and builds the same choices as `of(before, session, knot)`, with the current role from `session.roleOf(position)`.
- So "make it the end" gives the same route as a fresh tap made the end. It also gives the same previews.
- It returns `null` without a route (a single waypoint); then nothing happens, as before.
- For the shared start and end of a round trip, it returns a note with `roundTrip = true`: the end choice is the round trip as it is (selected), the start choice is `removeWaypoint(lastIndex)`, the route ending at the waypoint before. No `remove`: removing the knot that is both would be unclear. The line reads "12 is the start and end".
- *Alternative: build the choices from the session as it is* (e.g. `endAt` on a route that already has the knot). That would leave the knot in the list twice. Rejected.

**Short routes and round trips.**
- With two waypoints, `before` has a single waypoint and no route. A stop needs a start and an end, so the stop choice is left out. Start and end come from `startAt` / `endAt` on the single waypoint, which turns the route around.
- On a round trip, a stop's start and end choices would end the round trip. They are left out, and the note offers the stop, selected, plus Remove.

**Start and end previews follow the route.**
- Today the start preview always shows the old start as a stop (`45▶ 12⚑`), and the end preview the old end as a stop.
- With two waypoints, the other knot doesn't become a stop. It takes the opposite role: making 45 the start of 12 → 45 gives 45 → 12, so the preview is `45▶ 12■`.
- The previews take the other knot's role from the session they preview, so they stay right in every case.
- The note after a tap never has a single-waypoint `before`, so it doesn't change.

**The start's end makes a round trip.**
- For the start of a route that is no round trip, the end choice is `session.returnToStart()` instead of `endAt` on the route without it, with the preview `<last but one> <start>↻` (`KnotRole.ROUND_TRIP`).
- The maintainer tried to make a round trip from home by tapping home again; moving the start to the end is rarely wanted and stays possible in the waypoint list.

**The end's start turns the route around.**
- For the end of a route that is no round trip, the start choice is `session.reversed()` instead of `startAt` on the route without it, which made the old start a stop and the last stop the end. Preview `<end>▶ <next>`.

**Spots and places.**
- `tapAt` already reports a tapped route point as `MapTap.OnRoutePoint`, which did nothing. It now opens the same note through `forWaypoint`, as the route point is a waypoint knot.
- A spot without a name gets the line "This is the start / a stop / the end".

**Remove as part of `TapOptions`.**
- A new `remove: PlanningSession?` is `session.removeWaypoint(position)` in the waypoint note and `null` in the note after a tap.
- So the note after a tap doesn't change.
- The UIs show the Remove button, a trash can named "Remove from route" for screen readers, when `remove` is set. Choosing it makes one edit and closes the note.
- *Alternative: a separate note type.* That would mean a second note in three UIs. Rejected.

**The line text.**
- A new `fromWaypoint: Boolean` on `TapOptions` picks the line: "30 is a stop" instead of "30 added as a stop".
- `chosen(choice)` keeps it, so after a choice the line reads "30 is the end".
- The texts are in the apps' four languages and in `planner.properties`.

**Opening the note.**
- In each UI's tap handler: when `tap(knot)` returns the same session and the knot is a waypoint, set the note to `TapOptions.forWaypoint(session, knot)` and start its timer.
- The handler records no edit, so Undo history and the route stay as they were.
- The tap-to-select tolerance stays as it is.

## Risks / Trade-offs

- A double tap now opens a note, where it used to do nothing. → The note changes nothing by itself and goes away after 6 seconds.
- Remove sits in the note next to the role buttons, where it could be hit by mistake. → It is one edit that Undo takes back, like the role buttons.
- With `keep-adding-at-the-end` coming later, its lock button must not show in this note. → That is noted in both changes' out of scope. Whichever is applied second checks it.
