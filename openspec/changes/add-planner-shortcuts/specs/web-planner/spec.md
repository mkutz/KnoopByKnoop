## MODIFIED Requirements

### Requirement: Undo in the planner
Undo SHALL take back the last edit of the route, and each further Undo the edit before, for at least the last 50 edits, by the same rules as in the apps (see `map-planning` "Undo route edits"). Undo SHALL be shown only when there is an edit to take back. Redo SHALL bring back the edits Undo took back, latest first, and SHALL be shown only when there is one to bring back. A new edit or a switch of network SHALL drop what Redo could bring back.

#### Scenario: Undo a removed stop
- **WHEN** the visitor removes the stop 83 from 02 → 83 → 73 and chooses Undo
- **THEN** the route is 02 → 83 → 73 again

#### Scenario: Undo a cleared route
- **WHEN** the visitor clears the route 02 → 83 → 73
- **THEN** the panel shows Undo next to the hint for an empty route, and Undo brings back 02 → 83 → 73

#### Scenario: Redo an undone edit
- **WHEN** the visitor removes the stop 83 from 02 → 83 → 73, chooses Undo and then Redo
- **THEN** the route is 02 → 73, and Redo is no longer shown

#### Scenario: New edit drops redo
- **WHEN** the visitor chooses Undo and then clicks a knot that is added to the route
- **THEN** Redo is not shown

## ADDED Requirements

### Requirement: Keyboard shortcuts in the planner
The planner SHALL act on these keys, taking Cmd and Ctrl alike and leaving all other keys to the browser:
- Cmd/Ctrl+F focuses the place search; left to the browser when the focus is already there.
- Cmd/Ctrl+Z is Undo; Cmd/Ctrl+Shift+Z and Ctrl+Y are Redo; in a text field all three are left to the browser.
- Cmd/Ctrl+S downloads the complete route as a `.knoop` file; left to the browser without one.
- Cmd/Ctrl+O opens the choice of a route file.

#### Scenario: Find goes to the search
- **WHEN** the visitor presses Ctrl+F while the focus is on the map
- **THEN** the focus is in the place search, and the browser's find does not open

#### Scenario: Second find for the browser
- **WHEN** the visitor presses Ctrl+F while the focus is in the place search
- **THEN** the planner leaves the key to the browser

#### Scenario: Undo by key
- **WHEN** the visitor removes the stop 83 from 02 → 83 → 73 and presses Cmd+Z
- **THEN** the route is 02 → 83 → 73 again, and Cmd+Shift+Z makes it 02 → 73

#### Scenario: Undo key while typing
- **WHEN** the visitor presses Ctrl+Z while the focus is in the place search
- **THEN** the route stays as it is, and the key is left to the browser

#### Scenario: Save the route by key
- **WHEN** the visitor presses Ctrl+S with the cycling route 12 → 40 → 34
- **THEN** the planner downloads `knoop-by-knoop-cycling-12-34.knoop`, and the browser does not save the page

#### Scenario: Save key without a route
- **WHEN** the visitor presses Ctrl+S with no complete route
- **THEN** nothing is downloaded, and the key is left to the browser

### Requirement: Escape closes the top layer
Escape SHALL close one open layer per press, the one on top first: the note after a click, then a place card, then the search hits.

#### Scenario: Escape closes the note
- **WHEN** the note after a click and a place card are both open and the visitor presses Escape
- **THEN** the note is closed and the place card stays open

#### Scenario: Escape closes search hits
- **WHEN** only the search hits are open and the visitor presses Escape
- **THEN** the hits are closed and the typed text stays in the field

### Requirement: List of keyboard shortcuts
Pressing ? outside a text field SHALL show a list of the planner's keyboard shortcuts in the page's language, with ⌘ on Apple devices and Ctrl elsewhere. The list SHALL close with Escape or its close button.

#### Scenario: Shortcut list opens
- **WHEN** the visitor presses ? on a page in German on a Mac
- **THEN** a list of the shortcuts opens in German, naming ⌘Z for Undo

#### Scenario: Question mark while typing
- **WHEN** the visitor types ? in the place search
- **THEN** the ? is typed into the field and no list opens

### Requirement: Shortcut hints in the planner
The planner SHALL show the keys where they are used, with ⌘ on Apple devices and Ctrl elsewhere:
- The empty search field names its key, such as "Search a place (⌘F)".
- The Undo and Redo buttons show their key next to their label.
- The panel names ? for the list of shortcuts.

Every control with a shortcut SHALL also name it in its tooltip and to assistive technology. On a device without a keyboard, such as a phone or tablet with touch only, no key hints SHALL be shown.

#### Scenario: Hint on the search field
- **WHEN** the planner opens in English on a Windows computer
- **THEN** the empty search field says "Search a place (Ctrl+F)"

#### Scenario: Hint on the Undo button
- **WHEN** the visitor has made an edit on a Mac
- **THEN** the Undo button shows ⌘Z next to "Undo"

#### Scenario: No key hints on touch
- **WHEN** the planner opens on a phone
- **THEN** neither the search field nor the buttons show key hints
