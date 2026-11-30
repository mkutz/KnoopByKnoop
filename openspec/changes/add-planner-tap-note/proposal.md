## Why

On 29 November the maintainer planned a loop along both banks of the Rhine in the web planner (home → 02 → 28 → 27 → 15 → 19 → 20 → 21 → 12 → 13 → 14 → 30 → 29 → 28 → 02 → home). Every knot clicked on the way back became a stop on the way out. A replay on the published data shows why: each of them really is closer to the way out than to the end. For example, 13 adds 1.7 km as a stop between 27 and 15, against 4.0 km as the new end. The apps have a short note after each tap to put this right in one tap (`map-planning` "Changing what a tapped knot became"). The planner only says a click works "as tapping does in the apps", and it never got that note. So each wrong guess had to be fixed by dragging in the waypoint list.

## What Changes

- After a clicked knot, or a spot or place added with "Add to route", is added to an existing route, the planner shows the apps' note. It has one line saying what the knot became and three buttons in the fixed order start, stop and end, each previewing that role with badges. The role it got is selected and inactive.
- A choice changes the route as the apps' buttons do. It is one edit for Undo, the note stays open with the new role selected, and its time starts again.
- The note goes away 6 seconds after the last choice, with the next click on the map, with Undo, or when the route is cleared. It doesn't go away by itself while the pointer is over it or the keyboard focus is in it. A browser can't tell that a screen reader is on, so this rule stands in for the apps' screen-reader rule.
- The note's line is announced to screen readers, and it is in the planner's four languages.

## Out of scope

- Changing where a tapped knot goes ("Plan by tapping knots"), in the planner or the apps. The loop above shows that a distance rule can't tell the way back from a stop. A way to keep adding at the end (a lock from the note, or a mode) is explored separately and becomes its own change.
- The note when there's no route yet: the first two clicks make the start and the end, as in the apps.
- Changing the apps' note.

## Capabilities

### New Capabilities

### Modified Capabilities
- `web-planner`: a new requirement "Changing what a clicked knot became" with its scenarios. This capability is still in the change `add-web-planner`, which has to be archived before this change.

## Impact

- `web` module: `Planner` keeps the note's state, built with the core's `TapOptions` and `TapChoice` (no core change). `PlannerPage` renders the note on the map beside the added knot, as a MapLibre popup, with the badges from `Badges.kt`.
- `website/content/<lang>/planner.properties`: the note's texts in English, German, Dutch and French.
- Tests in `web/src/jsTest` (`PlannerTest`), and a hand check in `openspec/checked-by-hand.md`.
