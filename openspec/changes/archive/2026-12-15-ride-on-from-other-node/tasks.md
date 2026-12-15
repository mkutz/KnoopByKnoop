# Tasks

## 1. Core

- [x] 1.1 `passKnot` keeps `passedPlace` and the pass fix in `NavigationState` (design 1): the nearest place on the passed leg's course to the passing fix, or the course's end within 30 m of it.
- [x] 1.2 `watchingBack` starts the previous-course `DirectionWatch` from `passedPlace` and the pass fix, instead of the course's end and the knot's main position (design 2).
- [x] 1.3 Tests in `NavigationTest`, on the merged-knot network of `passing a merged knot at its other node`, with 45 also tagged 300 m north, about as far apart as at 79 (the course from 24 passing that node and running on to 45's position):
  - `Riding on from a merged knot's other node`: riding along the whole course to 45's position and on towards 12 gives "Next 12, then 31" at the other node and no `WRONG_WAY` notice;
  - `Riding back from a merged knot's other node`: from the other node, 150 m back along the course from 24 gives "Wrong direction, turn around, next 12" once.
- [x] 1.4 `./gradlew :modules:core:jvmTest` passes with the navigation-replay and real-ride recordings unchanged, which shows knots passed at the end of their course behave as before.

## 2. Real ride through 79

- [x] 2.1 Ask the maintainer before downloading the published cycling data. Then cut `bonn-79` (about 50.728, 7.095 to 50.742, 7.12) with `pipeline cut`, and add the box and its data date to `real-areas/NOTICE`. Check that the cut-out has 79 with its other node.
- [x] 2.2 `every area reads as the apps read it` checks each area's data date against the one in `NOTICE`; it passes for the old areas (2026-11-08) and `bonn-79`.
- [x] 2.3 `real-rides/79-from-80.ride` along the drawn courses 80 → 79 → 01, with a `RealRideTest` test `Merged knot 79 from 80`. Record the text and check it: "Next 01" near B, then no "Wrong direction" and no "Back on route" before 01. Before the fix in 1.2, the same ride gives the false warning, so check that once by recording with 1.2 reverted.

## 3. Checks

- [x] 3.1 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`: riding on after a knot that has two signposts some way apart no longer says "Wrong direction" (e.g. 79 near Bonn, coming from 80).
- [x] 3.2 `./gradlew check` and `./gradlew checkScenarios -Pchange=ride-on-from-other-node`

## Workflow follow-up

- The maintainer's ride Siegburg → Bonn through 79 with a build that has the fix: "Next 01" near B, no wrong-way warning.
- Archive the change.
