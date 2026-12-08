# Tasks

## 1. Test first

- [x] 1.1 `JunctionPictureTest`: a test named "Road crossed between far points", from the one kept aside on 2026-12-08. A main road from 1 km west to 1 km east, passing 30 m north of the junction, is drawn as one wide line, entirely ahead of the rider. A road passing 300 m north is left out. Run it and see it fail for the near road.

## 2. Core

- [x] 2.1 `PictureFrame.lines` in `JunctionPicture.kt`: where two neighbouring points both lie outside the circle, but the straight line between them passes through it, add the piece between the two places where the line crosses the circle as a line of its own. Keep the existing cut where one point is inside and the other outside.
- [x] 2.2 Check that the existing `JunctionPictureTest` tests still pass unchanged, in particular "streets and cycle paths only close by": streets and cycle paths keep their 50 m exit radius.

## 3. Checks

- [x] 3.1 `./gradlew :modules:core:mutationTest -PmutateClasses='com.knoopbyknoop.core.PathRouter*,com.knoopbyknoop.core.PictureFrame*'`: the `crossesNear` survivors in `PathRouter` are killed, and the new code in `PictureFrame.lines` has no new survivors that change what is drawn. (Checked 2026-12-08: the mutants that drop a crossed road are killed; those left only let more roads past `crossesNear`, which then get no line unless they cross the picture, so the check now only saves work. A road at an angle was added to kill the arithmetic of the crossing; only `<`/`<=` at the circle's edge survive.)
- [x] 3.2 `openspec/checked-by-hand.md`: nothing to add, as the scenario has a test and the apps draw the core's lines unchanged.
- [x] 3.3 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`: junction pictures show a main road crossed on a long straight stretch.
- [x] 3.4 `./gradlew check` and `./gradlew checkScenarios -Pchange=draw-roads-crossing-junction-picture`. (Checked 2026-12-08: the change's scenarios pass; `check` passes except for `checkScenarios` on six `knot-navigation` zoom scenarios of the uncommitted `zoom-for-tricky-turns` work.)
