# Tasks

## 1. Core

- [x] 1.1 With a throwaway script outside the repository, count the suggestions per start before and after filling up at 20%, 30% and 40%, on the published data, for random dense and sparse starts of both networks at all offered lengths. Verify: the numbers are in design.md, and 30% is confirmed or the change of value is agreed with the maintainer and in the spec delta.
- [x] 1.2 `RoundTrips.kt`: fill up to three with loops within 30%, and fall back to the closest alone beyond that. Update the comments of `fits` and `suggestRoundTrips`. Tests in `RoundTripsTest` on small synthetic networks: "Filled up with other lengths", "Enough that fit", "Too far off to fill up", and "Network too coarse" with a ring of 27 km. Verify: `./gradlew :modules:core:jvmTest :modules:core:iosSimulatorArm64Test`.
- [x] 1.3 `RealRoundTripsTest`: "Round trips around a knot" allows lengths within 30% for suggestions that don't fit and checks that those that fit come first. Verify: `./gradlew :modules:core:jvmTest`.

## 2. Apps

- [x] 2.1 Android `RoundTripPanel`: "Longer than %s." or "Shorter than %s." for a suggestion that doesn't fit among several, "The closest to" for one alone, announced by TalkBack. Strings in `values`, `values-de`, `values-nl`, `values-fr`. Verify: `./gradlew :apps:android:assembleDebug`, and on the emulator step to a suggestion that doesn't fit, in all four languages.
- [x] 2.2 iOS `RoundTripPanel`: the same, also in the VoiceOver announcement (`spoken`), with texts in `Localizable.xcstrings`. Verify: a simulator build and the same steps in the simulator.
- [x] 2.3 `openspec/checked-by-hand.md` under `map-planning`: "Longer round trip shown", "Shorter round trip shown" and "Length note with a screen reader", each with a real start. Check that 12 in Jülich (27 km for 20 km) still shows "Closest round trip shown". Verify: `./gradlew checkScenarios -Pchange=more-round-trip-suggestions` lists nothing missing.
- [x] 2.4 An entry under "Unreleased" in `CHANGELOG.md`, `CHANGELOG.de.md`, `CHANGELOG.nl.md` and `CHANGELOG.fr.md` (create the section if missing). Verify: `./gradlew check`.

## 3. Final checks

- [x] 3.1 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [x] 3.2 Run `./gradlew checkScenarios -Pchange=more-round-trip-suggestions`. Verify: it passes.

## Workflow follow-up

- Archive `suggest-round-trips` before this change, as this one modifies its requirements.
- Once released in both stores, tell Peter (beatrix18) in the camperforum thread.
