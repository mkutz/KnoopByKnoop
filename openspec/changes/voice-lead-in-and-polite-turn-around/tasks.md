# Tasks

## 1. Wording in the core

- [x] 1.1 In `Texts.kt`, English `wrongWay` → "Wrong direction, turn around when possible, next $next" and `wrongWayPoint` → "Wrong direction, turn around when possible, ${onTo(role)}"; Dutch `wrongWay` → "Verkeerde richting, keer om waar mogelijk, volgend knooppunt $next" and `wrongWayPoint` → "Verkeerde richting, keer om waar mogelijk, verder naar ${point(role)}"; update the KDoc examples
- [x] 1.2 Update the expected English and Dutch warnings in `NavigationTest.kt` (the shared `wrongWayText` and the tests that spell the warning out, such as `Turning back after the last knot`) and `LanguageTest.kt`
- [x] 1.3 Test `Wrong direction in Dutch` in `NavigationTest.kt`, next to the German test of `In the app's language`: the Dutch warning names 45
- [x] 1.4 Record the rides again that contain the warning: delete `navigation-rides/wrong-way.txt`, `navigation-rides/back-past-a-knot.txt`, `real-rides/nl-02-drift.txt`, `real-rides/rhine-ferry-closed.txt`, run `jvmTest` twice and check that only the wording changed

## 2. Silence before each notice

- [x] 2.1 Android `Speaker.speakNow`: after requesting focus, `speech.playSilentUtterance(300, TextToSpeech.QUEUE_ADD, silenceId)` with the id added to `speaking`, then the notice
- [x] 2.2 iOS `Navigator.speak`: `utterance.preUtteranceDelay = 0.3`
- [x] 2.3 Check on the emulator and on the iPhone that notices are still spoken and music comes back after them (emulator done 2026-12-30: two notices spoken, audio focus given back after both; iPhone confirmed by the maintainer the same day)

## 3. Specs checked by hand and release notes

- [x] 3.1 Add `Over Bluetooth hearing aids` to `openspec/checked-by-hand.md` under knot-navigation: on the iPhone and the Pixel with Bluetooth earbuds that were silent for a minute, a notice is heard from its first word
- [x] 3.2 Changelog entry under Unreleased in `CHANGELOG.md`, `.de`, `.nl`, `.fr`: a short pause before each notice so Bluetooth hearing aids and earbuds don't cut off the first words; the wrong-way warning asks to turn around when possible
- [x] 3.3 `./gradlew spotlessApply` and `./gradlew check`
- [x] 3.4 Run `./gradlew checkScenarios -Pchange=voice-lead-in-and-polite-turn-around`
