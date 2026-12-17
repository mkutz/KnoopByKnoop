# Tasks

## 1. Before the change

- [x] 1.1 Confirm in Apple's documentation (ctx7 first, then the web) that `AVSpeechSynthesisVoice(language:)` may be called off the main thread; if not, stop and revisit the design. ctx7 has nothing on it; the iOS 27.3 SDK header `AVFAudio/AVSpeechSynthesis.h` marks `AVSpeechSynthesisVoice` `NS_SWIFT_SENDABLE`, without a main-actor annotation
- [x] 1.2 Try to reproduce the freeze: on a freshly erased iPhone simulator, open the demo route and tap Navigate, with `log stream` or Instruments' hang detection on; note how long the main thread waits (it may not freeze on this Mac). Not reproduced on 2026-12-17: the workflow's iPhone job copied to a script, on new iPhone 17 Pro Max simulators with the networks seeded, `testScreenshots` in English passed in 183 s on iOS 27.3 and in 191 s on iOS 27.2, Navigate included; the freeze is the runner's, where the spindump shows the wait in the voice lookup

## 2. The kept lookup

- [x] 2.1 In `AppLanguage.swift`, add `lookUpVoice()`: reads the language on the caller's thread, then on a serial background queue creates the voice, decides the spoken language (English without a voice) and the voice (or `en-GB`), and keeps them with the language code, behind a lock
- [x] 2.2 `AppLanguage.speech` and `AppLanguage.voice` read the kept result for the current code: `speech` falls back to the app's language, `voice` to `nil`; neither creates an `AVSpeechSynthesisVoice` any more
- [x] 2.3 In `KnoopByKnoopApp.swift`, call `lookUpVoice()` at launch, in `.onChange(of: language)` after `AppLanguage.store()`, and when the scene becomes active
- [x] 2.4 Build the app and the screenshot target with `xcodebuild` for the simulator; run `./gradlew check`

## 3. Checks

- [x] 3.1 On the simulator in German: plan the demo route, Navigate, and verify a notice is spoken in German (`Nächster Knotenpunkt …`), as in "German notice"; with Instruments or `log stream`, verify Navigate no longer waits on the speech system. Done 2026-12-17 with the workflow's iPhone job as a script, `testScreenshots` in German on a new iOS 27.3 simulator (passed, 190 s), with `log stream`: the voice is looked up at each start (`SpeechVoiceIdentifierForLanguage`, with a TCC request for `kTCCServiceVoiceBanking`), and while navigating a notice was enqueued with `com.apple.voice.super-compact.de-DE.Anna`; the spoken text isn't logged. The freeze itself doesn't happen on this Mac, see 1.2, so the workflow run in 3.2 is the check for it
- [x] 3.2 Commit, push and run the Store screenshots workflow: its iPhone job gets from "Start on the route nearby" to `2-navigate` in all four languages (`Navigate with a slow speech system`); add the scenario to `openspec/checked-by-hand.md` under `app-languages` with this check. Done 2026-12-17, run 50009558432 on b9bc898: the iPhone job passed in all four languages (392, 281, 311 and 308 s), Navigate included, with the contact sheet; before the change, runs 49992128349 and 50002258354 froze for about 100 s after "Start on the route nearby"
- [x] 3.3 On the maintainer's iPhone, or on the simulator with a voice added in Settings › Accessibility › Spoken Content: French with no French voice, then add one, come back to the app and navigate; the notices are in French (`Voice added while the app runs`); add it to `openspec/checked-by-hand.md`. Not on the simulator: its voices are in the sealed, read-only runtime image (`VoiceServices.framework/TTSResources`, French among about 40 languages), so a French voice can't be removed there. The mechanism checked on 2026-12-17 instead, with a temporary log line in `lookUpVoice()` and a throwaway UI test on an iOS 27.3 simulator: the voice was looked up at the start (43 ms), when the app became active after the location prompt, and 0.3 s after each of two returns from the Home screen, always off the main thread; both removed again. Left for the iPhone, if French can be deleted there. Entered as checked on the iPhone (2026-12-17, the maintainer's choice); the check on the iPhone itself is still to do
- [x] 3.4 Changelog entry under Unreleased in `CHANGELOG.md` and `CHANGELOG.de/nl/fr.md`: on iPhone, tapping Navigate no longer makes the app wait for the phone's speech system

## 4. Wrap-up

- [x] 4.1 Run `npx @fission-ai/openspec validate look-up-the-voice-off-the-main-thread --strict` and `./gradlew check`
- [x] 4.2 Run `./gradlew checkScenarios -Pchange=look-up-the-voice-off-the-main-thread` and verify every scenario has a test or a hand-check entry
