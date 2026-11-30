## Context

The planner (`web` module, Kotlin/JS) has no key handling of its own:
- MapLibre handles its keys while the map has the focus.
- `Planner` holds the route, the core's `RouteHistory` for Undo, and the note after a click (`note`).
- `PlannerPage` owns the DOM and the page-only state: the search query and its hits (`searchResult`), the place card (`card`), the file input of "Open a route", and the download buttons.
- Undo calls `Planner.undo()`, which restores the last snapshot of `RouteHistory`.

The history is kept in the browser per network. The apps use the same `RouteHistory` and have Undo only.

## Goals / Non-Goals

**Goals:**
- The keys of the proposal, decided in one place that tests can reach without a page.
- Redo in the planner without touching the core or the apps.

**Non-Goals:**
- Changing MapLibre's map keys.
- Shortcuts that users set themselves.
- Redo in the apps.

## Decisions

**Decide keys in a pure `Shortcuts` object, act on them in the page.**
- `Shortcuts.action(press, context)` maps a key press to an action, or to `null`, which means "leave it to the browser".
  - The press holds `key`, `ctrlKey`, `metaKey`, `shiftKey` and `altKey`.
  - The context holds whether the focus is in a text field, whether it is in the place search, and whether a complete route exists.
  - The actions are `FocusSearch`, `Undo`, `Redo`, `Save`, `Open`, `CloseTop` and `ShowShortcuts`.
- `PlannerPage` adds one `keydown` listener on `document`. It builds the press and the context, and calls `preventDefault()` only when an action comes back. So everything the planner doesn't take stays the browser's: the second Cmd/Ctrl+F, text undo in fields, and Cmd/Ctrl+S without a route.
- Cmd and Ctrl are both accepted on every device. Only what is shown depends on the device:
  - ⌘ where `navigator.userAgentData?.platform` or `navigator.platform` says macOS or iOS.
  - Ctrl elsewhere.
- The key is matched on `event.key`, lower-cased, so Shift+Z gives "z". With Shift on a German keyboard, ? is still `key == "?"`.
- Key presses with Alt are left alone, since Alt+letters type characters on Mac layouts.
- *Alternative: a key-binding library.* That would be a dependency for seven keys. Rejected.

**Redo lives in `Planner`, beside `RouteHistory`.**
- `Planner` keeps `redoSnapshots: List<RouteSnapshot>`.
  - `undo()` pushes the current route's snapshot (`RouteSnapshot.of(current)`) before restoring.
  - `redo()` records the current route into the history as an edit, without clearing the redo list, then restores the last redo snapshot.
  - Any other edit (`edit(...)`), a network switch, or a route changed in another tab empties the list.
- `canRedo` drives the Redo button, which sits next to Undo in both places Undo is shown.
- The redo list isn't kept in the browser, so after a reload Redo is gone. That is fine for a short slip.
- *Alternative: `after` snapshots in the core's `RouteHistory`.* That would change a type the apps store and call, and the apps would gain state they never show. Rejected for now; it can move to the core if the apps get Redo.

**Escape closes the top layer, in a fixed order.**
- The order is: the note (`planner.closeNote()`), then the card (`closeCard()`), then the search hits (the result is cleared and the query is kept).
- `Shortcuts.topLayer(noteOpen, cardOpen, hitsOpen)` returns which layer to close, so the order is tested without the page.
- With nothing open, Escape is left to the browser.
- While the shortcut list is open, Escape closes it. A modal `<dialog>` does that by itself.

**Cmd/Ctrl+F focuses and selects the search field.**
- It calls `focus()` and `select()` on the search input.
- When the focus is already there, `Shortcuts` returns `null`, so the browser's find opens.

**Save and Open use the existing controls.**
- Save calls the same `download(...)` as the `.knoop` button, with the planner's `RouteFile` for the complete route.
- Open calls `click()` on the existing hidden file input. A `keydown` is a user gesture, so browsers allow the picker.

**The shortcut list is a `<dialog>` opened with `showModal()`.**
- It has a heading, a two-column table of key and action, and a close button, all from `planner.properties`.
- `Shortcuts.list(apple)` gives the rows: the label key and the shown key, such as "⌘Z" or "Ctrl+Z". So the shown keys are tested.
- The list opens with ? when the focus is not in a text field.

**Visible hints from the same rows.**
- `Shortcuts.hint(action, apple)` gives the shown key, such as "⌘Z" or "Ctrl+F", from the same table as the list, so a hint and the list can't disagree.
- **The search field:** its placeholder is `search.placeholder` plus " (⌘F)". The placeholder goes when the visitor types, so the hint doesn't get in the way.
- **Undo and Redo:** they show the key in a `<kbd class="key-hint">` after the label. It is muted, smaller, and `aria-hidden`, since `aria-keyshortcuts` already tells assistive technology.
- **The pointer to the list:** a small line at the panel's foot, "Keyboard shortcuts: ?", is a button that opens the list too.
- **Tooltips and assistive technology:**
  - Undo, Redo, the `.knoop` download and Open get `title="<label> (⌘Z)"`.
  - The same controls and the search field get `aria-keyshortcuts="Meta+Z"` / `"Control+Z"`.
- **Touch-only devices:** when `matchMedia("(hover: none) and (pointer: coarse)")` matches, the visible hints and the foot line are not rendered. The keys still work if a keyboard is attached.
- *Alternative: hints only in tooltips.* Nobody hovers to find out, and touch devices have no tooltips. Rejected, as the maintainer asked for visible hints.

**Text fields.** A text field is an `input` of type text/search, a `textarea`, or `contenteditable`. Buttons and the map are not text fields.

## Risks / Trade-offs

- Taking over Cmd/Ctrl+S and Cmd/Ctrl+O hides the browser's "save page" and "open file". → Only Cmd/Ctrl+S with a complete route is taken; nobody plans to save the planner page itself. Cmd/Ctrl+O always opens the route file picker, which is the only file the planner opens.
- Some browser extensions use the same keys. → The planner only takes keys it acts on, and leaves the rest alone.
- The browser's find opens only on the second Cmd/Ctrl+F. That is a hand check, as the test can't see the browser's find.
- `navigator.platform` is deprecated. → It is only used for the ⌘/Ctrl label, after `userAgentData`. A wrong guess shows the wrong symbol; both keys still work.
