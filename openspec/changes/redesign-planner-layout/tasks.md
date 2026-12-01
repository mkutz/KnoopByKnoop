# Tasks

## 1. Core

- [ ] 1.1 `MapFeatures.routeList(session)`:
  - `Waypoint` and `Leg` items, with `metersFromStart`, the leg's meters and the passed knots with their totals
  - waypoints only, without distances, while the route is incomplete

  Tests in `PlanningTest`, named after the scenarios:
  - `Distance and knots` (02 → 83 analogue on the test network)
  - `Distance to a waypoint`

  The totals sum to the route's length. Verify: `./gradlew :modules:core:jvmTest`.

## 2. Panel

- [ ] 2.1 `PlannerPage`:
  - The panel holds the plan only: summary with Undo/Redo, the route list, Back to start, Clear route, Save/Share, Open a route file, ferries.
  - Remove the switch, the search field, the places checkbox, the "N knots" line and the "Take it along" section from the panel.

  Test in `PlannerTest`: `Controls on the map` (the panel has no search field and no switch).
- [ ] 2.2 The route list from `routeList`:
  - badges from `mapImage`
  - totals
  - folded legs, kept open across redraws

  `style.css` for the rows. Texts "passes" and the handle's name in `planner.properties` (en, de, nl, fr).
- [ ] 2.3 Reordering:
  - pointer-event drag on the handle, with the sliding rows and the lifted row, honouring reduced motion
  - ↑/↓ on the handle, keeping the focus
  - changed totals light up

  Tests in `PlannerTest`: `Reorder by dragging` (unchanged behaviour), `Reorder by keys`, `Moving a stop with the keyboard`.

## 3. Map controls

- [ ] 3.1 The network switch, the search button with its popover, the "?" button, in the map's corners. `Switch to hiking` stays green.
- [ ] 3.2 The place card as a map popup (`MapView.showCard`), places always shown, the checkbox's stored setting removed.

  Tests in `PlacesAndFerriesTest` and `PlannerTest`: `Café on the card`, `Place added to the route`, `Station found in the planner`, `Search unavailable in the planner` stay green.

## 4. Save/Share and keys

- [ ] 4.1 The Save/Share items, as a menu from the panel's button and as a dialog over the map. QR code in the dialog.

  Tests in `PlannerTest`: `Save by key`, `Save/Share without a route`, `Scan to the phone` (the QR item shows the route link's code), `Copy the link`.
- [ ] 4.2 `Shortcuts`:
  - SAVE opens Save/Share
  - FOCUS_SEARCH opens the search
  - `Layer.SHARE` on top

  Tests in `ShortcutsTest`: `Save the route by key`, `Save key without a route`, `Find goes to the search`, `Escape closes Save/Share`, `Escape closes search hits`, `Escape closes the note`.
- [ ] 4.3 Key caps on every shortcut button, the keys in the icon buttons' tooltips. Tests in `ShortcutsTest`: `Hint on the search field`, `Hints on the file buttons`, `Hint on the Undo button`.

## 5. Hand checks and wrap-up

- [ ] 5.1 `openspec/checked-by-hand.md`:
  - the look in light and dark, against the mockups
  - the drag animation and reduced motion
  - the popups at a narrow window
  - "No key hints on touch" in Chrome's device toolbar
- [ ] 5.2 Changelog under "## Unreleased" in all four languages: the planner's new layout, distances in the list, Save/Share, and that ⌘S now opens Save/Share. Verify: `sh .github/scripts/changelog-languages-check.sh`.
- [ ] 5.3 Drop the change `key-hints-like-undo`, which this one replaces.
- [ ] 5.4 `./gradlew check`, `npx @fission-ai/openspec validate --all` and `./gradlew checkScenarios -Pchange=redesign-planner-layout` pass.
