# Proposal

## Why

On iOS, Navigate can freeze the app while it asks the phone's speech system whether there is a voice for the app's language. `Navigator.begin()` reads `AppLanguage.speech`, which creates an `AVSpeechSynthesisVoice(language:)` on the main thread, and every spoken notice reads `AppLanguage.voice`, which does so again.

Found on 2026-12-17 in the Store screenshots workflow (run 50002258354): on the runner's fresh iPhone 17 Pro Max simulator with iOS 27.2, after "Start on the route nearby" the app showed the question for about 95 s more, and a spindump taken then has the main thread waiting on a semaphore inside `AVSpeechSynthesisVoice.init(language:)`, called from `startNearby` → `checkFerries` → `navigate` → `Navigator.start` → `begin` → `AppLanguage.speech`. The screenshot test then timed out on its next UI query, so the store screenshots can't be taken.

How long the lookup takes on a phone is not measured. The speech system answering from another process at the moment of Navigate is a wait the rider should never get, however short it is usually.

## What Changes

- The spoken language and its voice are looked up off the main thread: when the app starts, when the app's language changes, and when the app comes back to the foreground, where a voice may have been added in the system settings meanwhile. The result is kept.
- Navigate and each spoken notice only read the kept result; they no longer ask the speech system on the main thread.
- A new `app-languages` requirement "Voice looked up ahead" says so, with a scenario for a speech system that is slow to answer.

Out of scope:
- Android: `TextToSpeech` is set up asynchronously already, and its language is checked once it is ready.
- Which language the notices are spoken in, and the fallback to English: unchanged, as in "Spoken notices in the language".
- Other main-thread work when navigation starts, such as the audio session, which runs on its own queue already.
- The screenshot test's handling of the notification alert: once Navigate no longer freezes, the alert comes within the 5 s the test waits for it; changed only if the workflow run shows otherwise.

## Capabilities

### New Capabilities

### Modified Capabilities
- `app-languages`: new "Voice looked up ahead" (the voice for the spoken notices is looked up before Navigate and off the main thread, so starting navigation never waits on the speech system).

## Impact

- `apps/ios/KnoopByKnoop/AppLanguage.swift`: `speech` and `voice` read a kept result; a new lookup that runs on a background queue.
- `apps/ios/KnoopByKnoop/KnoopByKnoopApp.swift`: the lookup started at launch, on a language change and when the app becomes active.
- `apps/ios/KnoopByKnoop/Navigator.swift`: `begin()` and `speak(_:)` read the kept result.
- No change to the core, Android, or the stored settings.
