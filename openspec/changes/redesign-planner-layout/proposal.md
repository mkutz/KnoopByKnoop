## Why

The web planner puts everything into the sidebar: the network switch, the search field, the "Show places on the map" checkbox, the place card with "Add to route", the route, sharing and the file buttons. The maintainer finds this far from where people look, which is the map, and unlike the apps:
- Search pushes the route down whenever it is used.
- The place card opens in the sidebar, away from the place clicked.
- The waypoint list's badges are plain green circles, unlike the region plates with their white ring on the map.
- The passed knots sit in a separate "12 knots on the route" line of numbers.
- Nothing tells how far it is to each waypoint, so it is hard to see what cutting the route short would give.
- Dragging a waypoint uses the browser's plain drag and drop, without the apps' sliding rows.
- The planner has a checkbox to hide places, which the apps don't have.

Mockups the maintainer approved: https://claude.ai/artifact/SkS9Y8eZFytSXoh2XCdosz

## What Changes

- **The sidebar holds only the plan:**
  - the route's distance and time, with Undo and Redo
  - the route list
  - Back to start and Clear route
  - a "Save/Share" drop-down button
  - "Open a route file"
- **On the map:**
  - the Cycling/Hiking switch, at the top left
  - a round search button at the top right; it, or ⌘F, opens a search field with its hits over the map
  - a "?" button for the list of shortcuts
  - the card of a clicked place or spot, with "Add to route", as a popup at its flag
- **Places** show whenever the map is zoomed in far enough, as in the apps. The checkbox goes.
- **The route list:**
  - Badges drawn as on the map: the region's plate with its ring and the role symbol.
  - Each waypoint shows its total distance from the start.
  - Between two waypoints, a small line gives the leg's length and the knots it passes, e.g. "▸ 2.4 km · passes 01". It opens to one small row per passed knot with its own total, without remove or move controls.
  - The "N knots on the route" line goes.
  - A drag handle on each waypoint. While dragging, the dragged row lifts and the others slide aside. On the handle, the arrow keys move the waypoint. It replaces the ↑ and ↓ buttons. After a drop, the totals that changed light up briefly.
- **Save/Share:**
  - The QR code and the old buttons (Copy link, Route file (.knoop), GPX) become the items of one drop-down button: Copy link, Route file (.knoop), GPX, QR code.
  - **BREAKING:** ⌘S/Ctrl+S no longer downloads the `.knoop` file at once. It opens the same items as a dialog in the middle of the map, where the file picker of ⌘O appears.
- **Key hints:**
  - Every key hint is a key cap like Undo's: ⌘S on Save/Share, ⌘O on "Open a route file".
  - The search button names ⌘F in its tooltip.
  - The ? shows on its button.
  - This replaces the proposal `key-hints-like-undo`, which is dropped.

## Out of scope

- The apps. They already have the map controls; their lists are not changed here.
- New sharing formats, or other content in the route file or GPX.
- Distances in the apps' waypoint lists. They could follow later.
- The ferries list, the help texts and the network data notices. They keep their places in the sidebar, below the plan, as now.

## Capabilities

### New Capabilities

### Modified Capabilities
- `web-planner`:
  - "Networks on the map", "Panel keeps the focus" and "Edit the waypoints"
  - "Route summary in the planner", "Place search in the planner" and "Places in the planner"
  - "Route link from the planner" and "Downloads from the planner"
  - "Keyboard shortcuts in the planner" and "Escape closes the top layer"
  - "Shortcut hints in the planner"
  - New: "The panel holds the plan" and "Save/Share in the planner".

## Impact

- `web`:
  - `PlannerPage`: the panel's layout; the map controls; the search popup; the place card as a map popup (`MapView.showNote`-like); the route list with legs; the Save/Share menu and dialog; drag with pointer events and animation; reordering by keyboard; the key caps.
  - `Planner`: the list rows with distances.
  - `Shortcuts`: ⌘S opens Save/Share; Escape closes the dialog, the menu and the search.
  - `MapView`: places without the switch.
- `modules/core`: the route list with leg lengths, passed knots and totals, from `MapFeatures.ridden` and the graph's connections, shared so the apps can use it later.
- `website`: `style.css`; `planner.properties` in four languages (Save/Share and its items, "passes", the search button, removed texts).
- Tests in `web` (`PlannerTest`, `ShortcutsTest`, `PlacesAndFerriesTest`) and the core, and hand checks of the look and animation.
