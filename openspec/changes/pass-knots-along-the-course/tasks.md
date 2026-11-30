# Tasks

## 1. Reproduce and measure

- [x] 1.1 Find the bridge at 83 in the data: the leg towards 83 on the way out (27 → 83) and the course's way to 83. If `rhine-luelsdorf` doesn't hold it, cut a new area with `pipeline cut` and add it to `real-areas/NOTICE`. Real ride `bridge-at-83.ride`: along the course over the bridge to 83 and on to 15. Record where 83 is passed today. Verify: the recorded text has "Next 15" while the fix is on the bridge stretch. If not, stop and report what the course does there.
- [x] 1.2 Count the knots in the published cycling data whose leg courses end more than 30 m from all of their nodes, with a throwaway pipeline query. Write the number into design.md's risk. Verify: number recorded.

## 2. Core

- [x] 2.1 `Navigation`: keep the followed course place (`coursePlace`) of the current leg with the jump guard, reset at each knot. Passing the next knot while on route with courses requires it within 30 m of the course end at the node reached, or a signpost course's end. Tests in `NavigationTest`:
  - `On the bridge above the knot - …` (synthetic bridge over the knot, course down a ramp)
  - `Passing on the course - …`
  - `Passing off route - …`
  - The existing passing tests (double knot, merged knot at its other node, round trip) still pass.

  Verify: `./gradlew :modules:core:jvmTest --tests 'com.knoopbyknoop.core.NavigationTest'`.
- [x] 2.2 `RealRideTest` `Bridge at 83` on the ride of 1.1, marked `// Scenario: On the bridge above the knot`. Recorded again: "Next 15" only after the ramp. Other real rides and `NavigationReplayTest` texts are recorded again where they change, and reviewed. Verify: `./gradlew :modules:core:jvmTest`.

## 3. Hand checks, release notes and checks

- [x] 3.1 `openspec/checked-by-hand.md` under `knot-navigation`: on the next Rhine ride, 83 from the bridge is announced only at the knot, on both phones. Verify: listed there. Not listed after all: `checkScenarios` refuses a scenario that has a test (`NavigationTest`, `RealRideTest` `Bridge at 83`); the ride check is kept with the maintainer's pending ride checks instead.
- [x] 3.2 A line under "## Unreleased" in `CHANGELOG.md` (create the section if missing): a knot under or beside a bridge is no longer counted as passed while riding over the bridge. Verify: `grep -n "Unreleased" -A6 CHANGELOG.md`.
- [x] 3.3 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 3.4 Run `./gradlew checkScenarios -Pchange=pass-knots-along-the-course`. Verify: it passes.
