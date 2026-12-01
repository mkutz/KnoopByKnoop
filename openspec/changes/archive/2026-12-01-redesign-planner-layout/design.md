## Context

- `PlannerPage` builds the whole panel on every `render()`. The panel holds, in order: the network switch, the search field (`searchBox`, built once so typing survives redraws), the route summary with its folded "N knots on the route" line, the waypoint list with ↑/↓/✕ per row and native HTML5 drag, Back to start and Clear route, Undo/Redo, ferries, "Take it along" (Copy link, Route file, GPX, a QR code), Open a route file, the places checkbox (`places-switch`) and the shortcuts line.
- The place card (`Card`) is drawn in the panel; `MapView` marks the offered spot with `showOffer`. The tap note is already a MapLibre popup (`MapView.showNote`), which this change reuses for the card.
- The badges in the list are CSS circles (`.waypoints .badge`). The map draws its badges as canvases from the same code as the apps (`mapImage("route-<role>-<plate>-<ref>-<place>")`), already used for the note's previews.
- `Shortcuts` decides keys and layers: `Layer` lists what Escape closes; `ShortcutAction.SAVE` downloads the `.knoop` file.
- The core has the leg lengths (`Path.lengthMeters`), the knots of each leg (`MapFeatures.ridden`, kept by `note-for-route-knots`) and each step's length (`NetworkGraph.connectionBetween`).

## Goals / Non-Goals

**Goals:**
- The panel as the home of the plan, the map's controls on the map, as in the mockups.
- One code path per action: the Save/Share menu and dialog share their items; the card popup shares the note's popup.
- Distances and passed knots worked out in the core, testable on the JVM.

**Non-Goals:**
- The apps' lists.
- A framework for the page. It stays plain DOM built by `PlannerPage`.

## Decisions

**The route list comes from the core.**
- A new `MapFeatures.routeList(session): List<RouteListItem>` returns, in riding order:
  - `Waypoint(knot, role, position, metersFromStart)`
  - `Leg(meters, passed: List<Passed(knot, metersFromStart)>)` between two waypoints
- The totals add up `connectionBetween` along each leg's knots. A route point's connection is in the session's `routeGraph`.
- Without a complete route: the waypoints only, without distances, as `waypointKnots` does now.
- *Alternative: compute it in `PlannerPage`.* That would leave it untested on the JVM and out of the apps' reach. Rejected.

**Badges from the map's images.** The list draws each badge with `mapImage`, as the note's previews do. Waypoints are drawn at the list's size, passed knots smaller. So the plate colour, white ring and role symbol match the map by construction.

**Legs fold.** Each leg is one `<button aria-expanded>` with its length and the passed knots' small badges. Opened, it lists a row per passed knot. Opened legs are kept by their index across redraws, like other opened lists ("Panel keeps the focus").

**Dragging with pointer events.**
- The handle takes `pointerdown`. The row then follows the pointer with `transform`, and the other rows move by one row height with a 200 ms `transform` transition, as in the mockup.
- On release, `Planner.move(from, to)` makes one edit.
- `prefers-reduced-motion` turns the transitions off.
- The handle is a `<button>` named "Move 83". ↑/↓ on it move the waypoint by one and keep the focus on it. That replaces the ↑/↓ buttons.
- *Alternative: keep HTML5 drag and drop.* The browser draws its own ghost image and cannot animate the other rows. Rejected.

**Changed totals light up.** After an edit, rows whose `metersFromStart` changed get a class for 1.5 s. Not with reduced motion.

**Map controls are DOM over the map.**
- The network switch, the search button, the "?" button and MapLibre's zoom control sit in the map's corners as absolutely placed elements, styled like the tap note.
- The search button opens a popover holding the existing `searchBox`, so the typed text and hits survive. ⌘F opens it and focuses the field.
- Escape or a chosen hit closes it. The text stays for the next opening.

**The place card is a map popup.**
- `MapView.showNote` gets a sibling, `showCard(content, at)`: a second popup, anchored at the place or spot, closed by its Close button, by Escape, or by a click elsewhere on the map.
- The note and the card can both be open, as now. The note stays on top.

**Places without the switch.** The places layers are always added. `PlaceKind.MIN_ZOOM` and `NAME_ZOOM` stay as the apps use them. The setting kept in the browser for the checkbox is ignored and removed.

**Save/Share.**
- One list of items (Copy link, Route file, GPX, QR code), each an action already in `PlannerPage`.
- The panel's button opens it as a menu (`role="menu"`, ↑/↓, ↵, Escape).
- `ShortcutAction.SAVE` opens it as a `<dialog>` in the middle of the map area instead (`showModal`, over the map only, not the panel). Copy link is focused first.
- QR code shows the code in the dialog. From the menu it opens the same dialog on the QR code.
- `Layer` gets `SHARE` on top. The order Escape closes: Save/Share, the note, the card, the search.

**Key caps.** `shortcutButton` shows the key cap for every action, Save/Share included. The search and "?" buttons are icon buttons; their keys are in `title` and `aria-keyshortcuts`, and `title` drops the key on touch.

## Risks / Trade-offs

- A narrow window leaves little map for the popups. → The card and search popover cap their width at the map's width minus 32 px. At phone width the panel already stacks under the map; the controls stay over the map.
- Pointer-event dragging must also work with touch on tablets. → `touch-action: none` on the handle only, so the list still scrolls.
- ⌘S no longer saves at once (BREAKING for those used to it). → Route file is one ↓ and ↵ away in the dialog; the changelog says so.
- A long route gives many legs. → Folded by default, one line each.
