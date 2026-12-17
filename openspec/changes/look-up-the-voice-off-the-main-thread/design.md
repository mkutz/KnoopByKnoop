# Design

## Context

- `AppLanguage.speech` (`AppLanguage.swift`) is a computed property: `AVSpeechSynthesisVoice(language: voiceCode(current)) == nil ? .en : current`. `AppLanguage.voice` creates a voice for `speech`, or for `en-GB`. Both are computed on every read.
- `Navigator.begin()` passes `AppLanguage.speech` to the core's `NavigationSession` as `speechLanguage`, on the main thread. The session keeps it for the whole ride: the core builds the spoken texts in it (`GuidedWay.update`, `FerryWatch`).
- `Navigator.speak(_:)` takes the audio on `audioQueue`, then creates the utterance on the main actor with `utterance.voice = AppLanguage.voice`, so every notice looks the voice up twice on the main thread (`voice` reads `speech`).
- `AVSpeechSynthesisVoice(language:)` asks the speech system in another process. In run 50002258354 that took about 100 s on the runner's fresh simulator, the main thread waiting on a semaphore all along (spindump in the result bundle).
- The language changes through the info sheet (`.onChange(of: language)` in `KnoopByKnoopApp`, which calls `AppLanguage.store()` and `model.languageChanged()`), or through the system's per-app language, which restarts the app. A voice can be added in the system settings while the app runs; the app then comes back to the foreground.
- There's no iOS unit test target; the iOS app is checked on the simulator, the devices and by the screenshot workflow.

## Goals / Non-Goals

**Goals:**
- Navigate and each spoken notice never ask the speech system on the main thread.
- The spoken language stays as specified in "Spoken notices in the language", including the English fallback.

**Non-Goals:**
- Android, see the proposal.
- Making the speech system itself faster, or speaking before the voice is known in some other way.

## Decisions

### A kept lookup, renewed at three moments
`AppLanguage` gets a `lookUpVoice()` that reads the app's language on the caller's thread (it reads `UserDefaults`), then on a serial background queue creates the voice for it, decides the spoken language as today (no voice: English) and the voice to use (that voice, or `en-GB`), and keeps the three together with the language code they are for. The kept value is behind a lock, as it's written on the queue and read on the main thread.

`lookUpVoice()` is called when the app starts, in the language's `.onChange` after `AppLanguage.store()`, and when the scene becomes active. The serial queue keeps the lookups in order, so the last one wins.

- Alternative: look up lazily on the first Navigate, off the main thread, and start navigation when it's done. Rejected: navigation would still wait for the speech system, only without freezing the screen.
- Alternative: a `Task` per lookup. Rejected: lookups could finish out of order after a quick change of language; a serial queue keeps them in order.

### `speech` and `voice` read only what is kept
`AppLanguage.speech` returns the kept spoken language when it was found for the current language code, else the app's language itself: navigation starts anyway, as the requirement says. `AppLanguage.voice` returns the kept voice for the current code, else `nil`, which leaves the utterance to the system's default voice.

`Navigator.speak(_:)` reads `voice` as before, now without a lookup.

### Checking it
The freeze can't be checked by a unit test. Before the change, a freshly erased simulator is tried for the freeze on Navigate, with `log stream` or Instruments' hang detection; it may not freeze on this Mac, as the runner's simulator is fresher. After the change, the Store screenshots workflow is the check that counts: its iPhone job must get from "Start on the route nearby" to the navigation screenshot in all four languages. "Voice added while the app runs" is checked by hand.

## Risks / Trade-offs

- **[Navigate before the lookup is done]** → Rare: the lookup starts at launch, and Navigate needs a planned route first. Then the notices are in the app's language; if the phone has no voice for it, the system's default voice reads them, which may be another language's voice, the case "Spoken notices in the language" avoids. Accepted for that rare start; the next navigation uses the kept answer.
- **[`AVSpeechSynthesisVoice` off the main thread]** → Apple doesn't restrict the class to the main thread, and the synthesizer itself already runs with audio work on another queue. To be confirmed in the documentation before implementing.
- **[A voice removed while the app runs]** → The kept voice stays until the app comes back to the foreground, as removing a voice happens in the system settings.
