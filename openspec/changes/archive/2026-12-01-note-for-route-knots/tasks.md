# Tasks

## 1. Core

- [x] 1.1 `TapOptions`:
  - `forWaypoint(session, knot)`
  - `remove: PlanningSession?`
  - `fromWaypoint: Boolean`, kept by `chosen`
  - Start and end previews take the other knot's role from their session (`45▶ 12■` with two waypoints).
  - No stop choice with two waypoints. Only the selected stop on a round trip. `null` without a route and for a round trip's shared start and end.

  Tests in `TapOptionsTest`, named after the scenarios:
  - `Note for a tapped stop`
  - `Stop made the end`
  - `Start made a stop`
  - `Remove a stop from the note`
  - `Remove from a route of two knots`
  - `Stop of a round trip`
  - `Start and end of a round trip`
  - `Tapping the start of a route again` (the route stays, a waypoint note for 12)
  - `Remove from a route of two knots` also checks the start preview `45▶ 12■`

  Verify: `./gradlew :modules:core:jvmTest`.
- [x] 1.4 After the Pixel check: for the end, Start is `PlanningSession.reversed()`. Test `End made the start`.
- [x] 1.3 After the iPhone check: the round trip's shared start and end opens a note (`roundTrip`), with "start only"; the line "… is the start and end" in the three UIs and four languages. Test `Start and end of a round trip`.
- [x] 1.2 After the iPhone check: for the start, End is `returnToStart()` with a round-trip preview. Tests `Start made the end` and `Spot made a round trip`.

## 2. Apps

- [x] 2.1 Android:
  - In `AppViewModel`'s tap handling, a tapped waypoint sets the note from `TapOptions.forWaypoint` with its timer, and records no edit.
  - `PlannerScreen`'s note:
    - the line "… is the start / a stop / the end" when `fromWaypoint`
    - a "Remove from route" button when `remove` is set, which makes one edit and closes the note
  - Texts in English, German, Dutch and French.
  - After the iPhone check: a tapped route point (`MapTap.OnRoutePoint`) opens the note too, Remove is a trash icon only, and an unnamed spot reads "This is the start / a stop / the end".

  Verify: `./gradlew :apps:android:assembleDebug`, and the emulator with 12 → 30 → 45:
  - tap 30, then choose End
  - Undo
  - tap 30, then Remove
- [x] 2.2 iOS: the same in `AppModel` and `PlannerView`, with the texts in the four languages. The badge previews leave out "…" where a button is too narrow, instead of a single dot. Verify: `xcodegen` and `xcodebuild build` for the simulator, and the same steps in the simulator.

## 3. Web planner

- [x] 3.1 `Planner`:
  - A clicked waypoint sets `note` from `TapOptions.forWaypoint` without an edit.
  - `removeFromNote()` makes one edit and clears the note.

  `PlannerPage`: the line and the Remove button (trash icon only). A clicked route point opens the note too. `planner.properties`: the texts in the four languages.

  Tests in `PlannerTest`:
  - `Note for a clicked stop`
  - `Remove in the planner's note`
  - `Double click on a waypoint` (the route stays, the note opens)

  Verify: `./gradlew :web:jsTest`, then the local planner (range server) in Chrome.

## 4. Hand checks and wrap-up

- [x] 4.1 Add to `openspec/checked-by-hand.md` the scenarios without a test: the note's look on both phones and in the planner, light and dark. Remove the hand-check lines of modified scenarios that now have a test, if any. Use only scenarios of the main specs or of this change, as `checkScenarios` requires.
- [x] 4.2 Add a line under "## Unreleased" in `CHANGELOG.md` and its translations in `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md`: tapping a knot already on the route shows the note to make it the start, a stop or the end, or to remove it. Verify: `sh .github/scripts/changelog-languages-check.sh`.
- [x] 4.3 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 4.4 Run `./gradlew checkScenarios -Pchange=note-for-route-knots`. Verify: it passes.
