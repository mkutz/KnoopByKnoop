# Tasks

## 1. Redo

- [ ] 1.1 `Planner`: `redoSnapshots`, `canRedo`, `redo()`. `undo()` keeps the current route for Redo; `redo()` records the current route in the history and restores the last redo snapshot. Every other edit, a network switch, and a route changed in another tab empty the list. Tests in `PlannerTest`: `Redo an undone edit` and `New edit drops redo`. Verify: `./gradlew :web:jsTest`.
- [ ] 1.2 `PlannerPage`: a Redo button next to each Undo, shown while `canRedo`. Add `redo` to `planner.properties` in English, German, Dutch and French (Redo, Wiederholen, Opnieuw, Rétablir). Verify: `./gradlew :website:site`, and the button shows after Undo in the local planner.

## 2. Shortcuts

- [ ] 2.1 `web/src/jsMain/.../Shortcuts.kt`:
  - `KeyPress` and `ShortcutContext`.
  - `Shortcuts.action(press, context)` returns `FocusSearch`, `Undo`, `Redo`, `Save`, `Open`, `CloseTop`, `ShowShortcuts`, or `null` to leave the key to the browser.
  - `Shortcuts.topLayer(noteOpen, cardOpen, hitsOpen)`.
  - `Shortcuts.list(apple)` returns the label key and the shown key for each shortcut.

  Tests in a new `ShortcutsTest`:
  - `Find goes to the search`
  - `Second find for the browser`
  - `Undo key while typing`
  - `Save key without a route` (with a route, Ctrl+S is `Save`)
  - `Escape closes the note`
  - `Escape closes search hits`
  - `Question mark while typing`
  - `Shortcut list opens` (the Apple list names ⌘Z for Undo, the other list Ctrl+Z)
  - Alt presses and unknown keys give `null`

  Verify: `./gradlew :web:jsTest`.
- [ ] 2.2 `PlannerPage`: one `keydown` listener on `document`. It builds the press and the context, calls `preventDefault()` only when there is an action, and runs it:
  - The search field is focused and selected.
  - `planner.undo()` / `planner.redo()`.
  - The `.knoop` download of the complete route.
  - `click()` on the route file input.
  - Escape closes the top layer: the note, then the card, then the search hits, keeping the query.
  - ? opens the list.

  Test in `PlannerTest`: `Undo by key`. Cmd+Z and then Cmd+Shift+Z, through `Shortcuts.action` and the planner, give 02 → 83 → 73, then 02 → 73.

  Test in `PlacesAndFerriesTest` or `PlannerTest`: `Save the route by key`. With 12 → 40 → 34, Ctrl+S gives `Save`, and the planner's route file is named `knoop-by-knoop-cycling-12-34.knoop`.

  Verify: `./gradlew :web:jsTest`.
- [ ] 2.3 The shortcut list:
  - A `<dialog>` opened with `showModal()`, with a heading, rows from `Shortcuts.list(apple)`, and a close button.
  - Its texts go into `planner.properties` in the four languages.
  - Its style goes into `website/static/style.css`, in light and dark.
  - `apple` comes from `navigator.userAgentData?.platform`, else `navigator.platform`.

  Verify: `./gradlew :website:site`, then the list in the local planner in German and in English.
- [ ] 2.4 Hints, using `Shortcuts.hint(action, apple)` from the same table as the list:
  - The search placeholder with its key, such as "Search a place (⌘F)".
  - A muted `<kbd class="key-hint" aria-hidden>` after Undo and Redo.
  - A foot line in the panel, "Keyboard shortcuts: ?", as a button that opens the list, with its text in the four languages.
  - `title` with the shown key on Undo, Redo, the `.knoop` download and Open.
  - `aria-keyshortcuts` on those controls and on the search field.
  - No visible hints and no foot line when `(hover: none) and (pointer: coarse)` matches.

  Tests in `ShortcutsTest`:
  - `Hint on the search field`: the non-Apple hint for `FocusSearch` is "Ctrl+F", and the placeholder text is built as "Search a place (Ctrl+F)".
  - `Hint on the Undo button`: the Apple hint for `Undo` is "⌘Z".

  Verify: `./gradlew :web:jsTest`, then the hints in the local planner, light and dark.

## 3. Hand checks and wrap-up

- [ ] 3.1 Add hand checks to `openspec/checked-by-hand.md` under `web-planner`:
  - The browser's find opens on a second Cmd/Ctrl+F in the search field.
  - Cmd/Ctrl+O opens the file picker.
  - Cmd/Ctrl+S downloads the file in Chrome and Safari without the browser's save dialog.
  - The tooltips.
  - `No key hints on touch`: the planner in Chrome's phone emulation shows no key hints.

  Use only scenarios without a test, or the check refuses them. Check them in Chrome on the Mac, through the local planner (range server).
- [ ] 3.2 Add a line under "## Unreleased" in `CHANGELOG.md` and its translations in `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md`: the web planner has keyboard shortcuts and Redo (press ? for the list). Verify: `sh .github/scripts/changelog-languages-check.sh`.
- [ ] 3.3 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [ ] 3.4 Run `./gradlew checkScenarios -Pchange=add-planner-shortcuts`. Verify: it passes.
