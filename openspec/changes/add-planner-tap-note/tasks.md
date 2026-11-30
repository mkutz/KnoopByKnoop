# Tasks

## 1. Note state in the planner

- [x] 1.1 `Planner`: a `note: TapOptions?`, set from `TapOptions.of(before, after, knot)` when a click on a knot or `add(offer)` changes an existing route, and `null` after `undo`, `clear`, opening a route, switching networks and a click that adds nothing. A `choose(choice)` makes `choice.session` one edit and sets `note.chosen(choice)`. Tests in `PlannerTest`: `Note after a click - …` (02 → 83, click 29: role STOP and the three previews), `Stop made the end - …` (then the waypoints 02, 83, 29, the end selected, and Undo gives 02 → 29 → 83), `Note for an added spot - …` (a spot beyond 83 becomes the end, the note has no knot number) and `Note replaced by the next click - …`. Verify: `./gradlew :web:jsTest`.

## 2. The note on the page

- [x] 2.1 `PlannerPage`: render the note on the map as a MapLibre popup at the added knot, spot or place (moved there from the panel's first section on 2026-11-30, at the maintainer's request). It shows the line, and the three buttons with badge previews from `Badges.kt` (the route point's flag for a spot). The selected button is inactive, and the line goes into the `aria-live` region. A choice keeps the focus on the chosen button. Verify: `./gradlew :web:jsBrowserProductionWebpack`, then in Chrome on a local build served by a local range server as in `add-web-planner`: click 02, 83, 29 on the Siegburg data and choose End.
- [x] 2.2 Timer: 6 s after a note or a choice; while the note has `:hover` or `:focus-within` it waits and starts 6 s again after `mouseleave`/`focusout`. Closed at once by a click on the map; a click inside the note doesn't reach the map. Verify: in Chrome as in 2.1, the note stays while hovered and goes 6 s after the pointer leaves.
- [x] 2.3 Texts in `website/content/{en,de,nl,fr}/planner.properties`: the note's lines for a knot and for a spot or place in each role, and the buttons Start, Stop and End, worded like the apps' `tap_note_*` strings. Verify: `./gradlew :website:test` (missing keys fail).
- [x] 2.4 Add "Note stays while used" to `openspec/checked-by-hand.md` under `web-planner`: in Chrome, the focus kept on the end button with the keyboard for more than 6 s, then Tab away. Verify: `./gradlew checkScenarios -Pchange=add-planner-tap-note` lists no missing scenario.

## 3. Release notes and checks

- [x] 3.1 A line under "## Unreleased" in `CHANGELOG.md` (create the section if missing): the web planner shows the note after a click, to make a knot the start, a stop or the end in one click, as in the apps. Verify: `grep -n "Unreleased" -A5 CHANGELOG.md` shows it.
- [x] 3.2 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 3.3 Run `./gradlew checkScenarios -Pchange=add-planner-tap-note`. Verify: it passes.

## Workflow follow-up

- Archive `add-project-website`, then `add-web-planner`, before archiving this change, since its `web-planner` delta adds to a capability that exists only after that archive.
- The planner is published by the Website workflow on the push to main; the hand check runs on https://knoopbyknoop.com/plan/ afterwards too.
