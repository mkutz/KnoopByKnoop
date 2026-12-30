# Design

## Context

The core already turns a route around: `PlanningSession.reversed()` plans `waypoints.reversed()` through `planned`, which builds a new route graph only when the route points change and routes every leg again with `ShortestPathRouter`. The start button in the end's note uses it through `TapOptions`. Legs are planned per direction, so a route whose ways differ by direction (`forward`/`backward` members, see `network-data` "Course in each riding direction") gets the course of its new direction without anything extra.

The three panels build their action rows by hand:
- Android: `PlannerScreen.kt`, the row composable with `FirstThatFits` (Back to start with label, else icon only), `IconAction` buttons, the download symbols at the end; edits go through `AppViewModel.edit`, which records the history and ignores edits while navigating.
- iOS: `PlannerView.actionRow(backToStartLabel:undo:)` in a `ViewThatFits`, `IconAction`, edits through `AppModel.change(edit: true)`.
- Web: `PlannerPage.kt` appends text buttons to `div.actions` (Back to start, Clear); edits through `Planner.edit`.

## Goals / Non-Goals

**Goals:**
- One Reverse button in all three panels, behaving the same, as one Undo step.
- The panel row still fits on a phone 360 dp wide.
- Ready for a release on 30 December 2026.

**Non-Goals:**
- Any change to routing, route files, links or the history format.
- Reversing during navigation.

## Decisions

**1. Use `PlanningSession.reversed()` as it is.** Reversing the waypoint list already gives both behaviors the spec asks for: a round trip `[14, 61, 62, 14]` becomes `[14, 62, 61, 14]`, same start, and any other route starts at its old end. Route points are waypoints like knots, so they move with the list and keep their names. A small core property `canReverse` (a route exists, and its reversed waypoints differ from it, so there and back 12 → 30 → 12 shows no button that would do nothing) keeps the "when is it shown" rule in one place for the three panels, like `canReturnToStart`. Alternative: a separate round-trip rule rotating the list; not needed, since the reversed list of a loop already starts and ends at the start.

**2. Place: after Back to start, before Share.** Back to start and Reverse both change the route's shape; Share, Clear and Undo act on the route as a whole or on the history. On a round trip Back to start is gone, so Reverse leads the row there.

**3. Icons and names.** Android: a Material Symbols "swap_vert" vector drawable `ic_action_reverse`, 20 dp like the others. iOS: SF Symbol `arrow.up.arrow.down`, matching the vertical waypoint list. Web: a text button like its neighbours. Names: "Reverse", "Umkehren", "Omdraaien", "Inverser".

**4. Width on narrow phones.** At 360 dp, a non-round route after an edit would show Back to start (icon), Reverse, Share, Clear, Undo and two download symbols: five 48 dp buttons with 8 dp gaps (272 dp) and the symbols (about 44 dp) in about 328 dp. That is tight. It is checked on the 360 dp emulator and with the largest font. If it does not fit, the row gets a third choice after the label and icon-only ones, with 4 dp gaps instead of 8. (Measured 29 December 2026: needed for a non-round route after an edit with both symbols; the round trip fits with 8 dp.) Alternative: a "More" menu; the spec forbids it.

**5. Web planner in the same change.** The maintainer asked for all three at once. The web change is one button calling `planner.reverse()` through `edit`, so Undo and Redo work as for the other edits.

## Risks / Trade-offs

- [The row overflows at 360 dp or with large fonts] → measured on the emulator before release; fallbacks in decision 4.
- [A reversed route is longer or shorter than the original because some legs differ by direction] → expected and correct; the scenario for taken suggestions says "same length when every leg has the same course in both directions".
- [Release tomorrow leaves little time for a ride check] → the logic is the existing, tested `reversed()`; the new parts are buttons. The ride check of a reversed loop goes into `checked-by-hand.md` and can follow the release.
