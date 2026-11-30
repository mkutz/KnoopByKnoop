# Tasks

## 1. Core

- [x] 1.1 `Navigation`: a direction watch on the previous leg's course after passing a knot, as in design.md. It acts only more than 30 m from the current course, gives the existing wrong-way and back-on-route notices, and ends on the current course, the next knot or off route. Tests in `NavigationTest` on a synthetic network:
  - `Turning back after the last knot - …`
  - `Turning around again after the last knot - …`
  - `Leaving the previous course - …`
  - `Just past a knot and back - …`
  - The existing `On the way back of an out-and-back route - …` still passes.

  Verify: `./gradlew :modules:core:jvmTest --tests 'com.knoopbyknoop.core.NavigationTest'`.
- [x] 1.2 Real ride `rhine-ferry-closed.ride` on `rhine-luelsdorf`: route 19 → 20 → 21 → 12 with `clock 2026-11-29 15:00`, along the course to 20, then 600 m back along 19 → 20, part of it with coarse fixes and the screen off. Test `Rhine at Luelsdorf turning back at the closed ferry` in `RealRideTest`, marked `// Scenario: Turning back after the last knot`. Record it and check it warns within the first 200 m back. Verify: `./gradlew :modules:core:jvmTest --tests 'com.knoopbyknoop.core.RealRideTest'`.
- [x] 1.3 Record the other real rides again where they change, and review each difference. `NavigationReplayTest` texts likewise. Verify: `./gradlew :modules:core:jvmTest`. Done: only `back-past-a-knot` changed, now "Back on route, next 12" 80 m after turning again at 700 instead of the warning staying until 45. The stray `.along(0.0, 300.0)` in `RoutePointNavigationTest` "turning round at a detour", which jumped the rider 1 km back, was removed.

## 2. Hand checks, release notes and checks

- [x] 2.1 `openspec/checked-by-hand.md` under `knot-navigation`: on a ride, pass a knot, turn around and ride 200 m back along the way you came. Both phones warn once and say "Back on route" after turning again. Verify: listed there. All its scenarios have tests, so no line in `checked-by-hand.md`, which lists only scenarios without one; the ride check goes on the next ride's list instead.
- [x] 2.2 A line under "## Unreleased" in `CHANGELOG.md` (create the section if missing): riding back past the knot just passed now warns of the wrong direction, e.g. after turning back at a closed ferry. Verify: `grep -n "Unreleased" -A6 CHANGELOG.md`.
- [x] 2.3 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 2.4 Run `./gradlew checkScenarios -Pchange=wrong-way-past-the-last-knot`. Verify: it passes.
