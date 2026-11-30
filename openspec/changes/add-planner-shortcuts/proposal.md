## Why

The web planner is for planning on a big screen, usually with a keyboard at hand, but every action needs the mouse. The maintainer wants the shortcuts people expect from desktop tools, first of all Cmd/Ctrl+F for the place search and Cmd/Ctrl+Z for Undo. Today, Cmd/Ctrl+F opens the browser's find, and Cmd/Ctrl+Z does nothing outside a text field.

## What Changes

- **Cmd/Ctrl+F** puts the keyboard focus in the place search and selects its text. Pressed again while the focus is in the search field, the browser's find opens as usual.
- **Cmd/Ctrl+Z** takes back the last route edit, as the Undo button does.
- **Redo**, new in the planner:
  - **Cmd/Ctrl+Shift+Z** and **Ctrl+Y** bring back the edit that Undo took back.
  - A Redo button appears next to Undo while there is something to bring back.
  - A new edit or a switch of network drops what Redo could bring back.
- In a text field, Cmd/Ctrl+Z and the redo keys stay the browser's text undo and redo.
- **Escape** closes what is open, one thing per press: first the note after a click, then a place card, then the search hits.
- **Files:**
  - **Cmd/Ctrl+S** downloads the route as a `.knoop` file, as the download button does. Without a complete route it does what the browser does.
  - **Cmd/Ctrl+O** opens the file picker of "Open a route".
- **?** (outside a text field) shows a list of the shortcuts, which closes with Escape or its close button.
- **Hints where the keys are used:**
  - The empty search field names its key ("Search a place (⌘F)").
  - Undo and Redo show their key next to the label.
  - The panel points to ? for the full list.
  - Tooltips and assistive technology name the key too.
  - On touch-only devices no key hints are shown.
- The shortcuts show ⌘ on Apple devices and Ctrl elsewhere. They act on both Cmd and Ctrl, so a PC keyboard on a Mac works too.
- The list's texts are in the planner's four languages.

## Out of scope

- Redo in the apps. They have Undo only, and touch screens have no keys for it.
- Shortcuts for the map: MapLibre's own keys (arrows, +, −) for a map with the focus stay as they are.
- Shortcuts for adding, removing or moving waypoints, switching the network, or copying the route link.
- Keys that users choose themselves.
- Keeping what Redo can bring back across a reload. The undo history stays kept in the browser as now; the redo list is not.

## Capabilities

### New Capabilities

### Modified Capabilities
- `web-planner`:
  - "Undo in the planner" gains Redo.
  - New requirements: "Keyboard shortcuts in the planner" (the keys), "Escape closes the top layer", "List of keyboard shortcuts" and "Shortcut hints in the planner".

## Impact

- **`web` module:**
  - `Planner` gets a redo list kept beside the core's `RouteHistory`, with `redo()` and `canRedo`. There is no core change, and the apps are untouched.
  - A small `Shortcuts` mapping from a key press to a planner action, testable without the page.
  - `PlannerPage` gets:
    - one `keydown` listener on the document
    - the Redo button
    - tooltips and `aria-keyshortcuts` on the buttons
    - the list of shortcuts as a `<dialog>`
- `website/content/<lang>/planner.properties`: Redo and the shortcut list in English, German, Dutch and French.
- `website/static/style.css`: the shortcut list's style.
- Tests in `web/src/jsTest`, and hand checks in `openspec/checked-by-hand.md` for what only a browser shows: the browser's find on the second Cmd/Ctrl+F, the file picker, and tooltips.
