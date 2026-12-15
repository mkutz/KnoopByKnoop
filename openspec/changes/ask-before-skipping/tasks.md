# Tasks

## 1. Core

- [x] 1.1 `Navigation`: `skipQuestion` (index, `askedAtMillis`) and `keptIndex` in `RideState`; in `update`, a marked skip asks first, passes 10 s after asking by fix time, and the question ends on coming back within 30 m of the current leg's course or on passing a knot (design 1). No marked skip for `keptIndex`.
- [x] 1.2 `Navigation.answerSkip` and `NavigationSession.onSkipAnswer`: skip passes at once with the usual notice; keep clears the question and sets `keptIndex`; an answer after the question ended does nothing (design 2).
- [x] 1.3 `NoticeKind.SKIP_QUESTION` and the `Texts` for the question on screen, the two choices and the spoken question in English, German, Dutch and French, by the knot's `Spot` (design 3).
- [x] 1.4 `watchingNextLeg`: the jump guard with `PLACE_JUMP_RATIO`/`PLACE_JUMP_METERS` (design 4).
- [x] 1.5 Tests in `NavigationTest`, named after the scenarios:
  - update the tests of `skip-ahead-on-the-next-leg` ("Joining the next leg", "Joining the next leg from off route", "Skipping a stop", "Skipping a stop at a route point", "Skipped stop in the app's language") for the question and the 10 s;
  - `Shortly on the next leg` and `Not before the start`: also no question;
  - `Skipping without an answer`, `Choosing to skip`, `Choosing to keep the knot`, `Back on the current leg before the answer`, `Question in the app's language`.
- [x] 1.6 `./gradlew :modules:core:jvmTest`: investigate the replays that change (`detour`, `repeated-and-gaps` expected: question, then the skip 10 s later) before re-recording; real rides unchanged.

## 2. Real rides

- [x] 2.1 Cut `nl-02` (51.675, 5.92 to 51.71, 5.99) and `bonn-81` (50.728, 7.095 to 50.75, 7.145) from the published cycling data of 2026-12-13 into `real-areas/`, with their data date in `real-areas/NOTICE`. Use the copy in the scratchpad if it is still there; else ask the maintainer before downloading the published data again.
- [x] 2.2 The drift at NL 02 (`exploration/runs/2026-12-15-ride-fixes/evidence/e7b.ride`): `real-rides/nl-02-drift.ride` with the `RealRideTest` test `` `Drifting beside a parallel next leg without an answer at 02` `` (question, then the skip 10 s later in the recording), and a unit test `` `Drifting beside a parallel next leg` `` on the cut-out that answers "Keep 02" through the session and checks that 02 stays next and no WRONG_WAY comes.
- [x] 2.3 `real-rides/80-south-of-the-bridge.ride` (`evidence/e8.ride`) with the test `` `Jumping along the next leg at 80` ``: no question at the jump, 38 m from 80.
- [x] 2.4 `real-rides/80-missed-from-81.ride` (`evidence/e5b.ride`) with the test `` `Missed 80 from 81 onto the bridge` ``: the question on the bridge, the skip 10 s later.
- [x] 2.5 Check 1.4 once reverted, to see that 2.3 catches it.

## 3. Apps

- [x] 3.1 Android `Navigating.kt`: the banner below the header row while `navigation.skipQuestion` is set, "Keep 80" and "Skip" calling `onSkipAnswer`, a progress line for the 10 s (design 5).
- [x] 3.2 iOS navigator view: the same banner in the iOS style, calling `onSkipAnswer`.
- [ ] 3.3 `openspec/checked-by-hand.md`: "Question on the screen", checked with a mocked ride on the Android emulator (the skip ride 80 → 79 → 01 of `skip-ahead-on-the-next-leg` 3.1) and on iOS in the simulator or on the maintainer's iPhone. Check it on the emulator: the question spoken, the banner, "Keep" and "Skip", and the timeout with the screen off.

## 4. Checks

- [x] 4.1 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`, merged with the entry of `skip-ahead-on-the-next-leg` while both are unreleased: the app asks before skipping a missed knot and skips after 10 s without an answer.
- [x] 4.2 `./gradlew check`, the Android debug build, the iOS build (`xcodegen` and `xcodebuild` for the simulator), and `./gradlew checkScenarios -Pchange=ask-before-skipping`

## Workflow follow-up

- Archive `skip-ahead-on-the-next-leg` first; this change's delta modifies its requirement and can only be archived after it.
