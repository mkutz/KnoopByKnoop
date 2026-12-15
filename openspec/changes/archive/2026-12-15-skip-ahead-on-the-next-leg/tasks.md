# Tasks

## 1. Skipping on the next leg

- [x] 1.1 `Navigation`: `nextLegPlace` in `NavigationState` and the watch on the next leg's course (design 1). Skip with `passKnot(nextIndex, fix)` after 50 m in the route's direction, within 30 m of the next leg's course and more than 30 m from the current leg's course and its signpost branches. Not on the way to the start, not on the last leg.
- [x] 1.2 `followCourse`: off route, coming within 30 m of the next leg's course only doesn't end being off route; the skip does (design 2).
- [x] 1.3 Tests in `NavigationTest` on the test network, named after the scenarios:
  - `Joining the next leg`: "Next 79, then 01" after 50 m on the next leg's course;
  - `Joining the next leg from off route`: the same notice, and no `BACK_ON_ROUTE`;
  - `Shortly on the next leg`: crossing it, and 30 m along it and off again, keep 80 next;
  - `On the next leg the other way`: on the out-and-back route 02, 01, 02, riding towards 01 keeps 01 next until passed;
  - `Not before the start`: 50 m along the first leg's course keeps the start next.
- [x] 1.4 `./gradlew :modules:core:jvmTest` passes with the navigation-replay and real-ride recordings unchanged. Investigate any recording that changes before re-recording it.

## 2. Skipped stops

- [x] 2.1 `passKnot`: when a skipped knot or route point is a stop, the notice's text and speech start with the skipped stop (design 3). New `Texts`/`Speech` entries: "Stop 80 skipped." / "Stop skipped.", "Zwischenstopp 80 ausgelassen." / "Zwischenstopp ausgelassen.", "Tussenstop 80 overgeslagen." / "Tussenstop overgeslagen.", "Étape 80 sautée." / "Étape sautée.".
- [x] 2.2 Tests named after the scenarios:
  - `Skipping a stop`: by the next leg ("Stop 80 skipped. Next 79, then 01") and by passing 79 ("Stop 80 skipped. Next 01");
  - `Skipping a stop at a route point`: "Stop skipped. Next 79, then 01";
  - `Skipped stop in the app's language`: the three languages.

## 3. Checks

- [x] 3.1 Replay on the emulator a ride that leaves the route before a knot and joins the next leg (scratch `.ride` on a real cut-out, or adb geo fixes), and hear the notice in logcat. Scratch files deleted afterwards.
- [x] 3.2 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`: when you miss a knot and join the route after it, navigation now moves on to the next knot within about 50 m, and a skipped stop is told.
- [x] 3.3 `./gradlew check` and `./gradlew checkScenarios -Pchange=skip-ahead-on-the-next-leg`

## Workflow follow-up

- A ride on which a knot is missed, joining the route after it.
- Archive the change.
