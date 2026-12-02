# Proposal

## Why

Many rides start with "about 40 km from here", but today the rider has to build such a loop knot by knot. A tester on camperforum.nl (2 December 2026) found round trips "not obvious" and asked for a loop from a start and a distance. An experiment on the published data found good loops for nearly every start, in milliseconds, without any service (see design.md).

## What Changes

- **Round trips from a start and a length:** with only a start set, whether a knot, a place or a spot, the panel offers "Round trip". The user picks a length: 20, 30, 40 or 60 km cycling, 5, 10, 15 or 20 km hiking.
- **Up to three suggestions:** the app shows them one at a time on the map and in the panel with their real distance and time. The user moves between them and takes one or closes them.
- **An ordinary route:** a taken suggestion is a round trip with a few stops. It can be edited, shared, exported and navigated like any other, and one Undo brings back the start alone.
- **Honest about misses:** where nothing fits the length, the closest loop is offered and named as such, or the app says there is none.

## Out of scope

- The web planner. The search for round trips is in the core, so a later change can add it there, after `clearer-planner-start`.
- A wished direction, as the suggestions already go different ways, and preferences such as scenery, surface or places on the way.
- Ferries in suggestions. The user can still add one by editing.
- Free lengths beyond the four offered, and remembering the last one.
- Dragging knots or the route's line on the map, the tester's other wish.
- Starting at the rider's position with one button. A tapped spot can be the start, as now.
- Suggestions for a route that already has an end.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `route-planning`: new requirements for which round trips are suggested for a start and a length.
- `map-planning`: new requirements for choosing a length and a suggestion; "Panel before a route" gets the "Round trip" button.

## Impact

- `modules/core`: a new search for round trips on the route graph, and a `PlanningSession` made from a suggestion. No change to the network data or to file formats.
- `apps/android` (`AppViewModel`, `PlannerScreen`) and `apps/ios` (`AppModel`, `PlannerView`), texts in four languages.
- Changelogs in four languages and `openspec/checked-by-hand.md`.
