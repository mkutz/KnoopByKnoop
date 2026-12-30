# Design

## Context

Android speaks through `TextToSpeech` in `Speaker.kt`: each notice requests transient audio focus (ducking others) and is queued with `QUEUE_ADD`; focus is given back when the queue is empty. iOS speaks through `AVSpeechSynthesizer` in `Navigator.speak`: the audio session is activated (`.playback`, `.voicePrompt`, `.duckOthers`) on a serial queue, then the utterance is spoken. Neither leaves time for a Bluetooth output to wake, so the first syllables can be lost on devices that sleep while silent. The wrong-way texts live in the core's `Texts.kt`, one implementation per language.

## Goals / Non-Goals

Goals: no clipped first words over Bluetooth; a wrong-way warning that asks to turn around when possible, in Dutch and English.

Non-goals: detecting Bluetooth outputs, a configurable pause, rewording other notices.

## Decisions

**1. A fixed 300 ms silence before each notice, on every output.** On Android, `speech.playSilentUtterance(300, QUEUE_ADD, id)` right before `speech.speak(text, QUEUE_ADD, …)`, after audio focus is requested; the silent utterance gets its own id in `speaking`, so focus is still given back only when both are done. On iOS, `utterance.preUtteranceDelay = 0.3`. Same pause on the speaker: detecting the route (A2DP, hearing-aid profile, CarPlay) is fragile and 300 ms is hardly noticed; at 20 km/h it moves a notice by under 2 m. Alternative: pad the text with a pause token; engines handle those differently and some read them out.

**2. Only Dutch and English get new wording.** German "bitte wenden" and French "faites demi-tour" (vous) are already polite. "Keer om waar mogelijk" mirrors the "indien mogelijk" of Dutch car navigation and keeps the comma rhythm of the other parts; English "turn around when possible" likewise. The route-point variants (`wrongWayPoint`) change the same way, so "…, on to the end" reads "Wrong direction, turn around when possible, on to the end".

## Risks / Trade-offs

- A notice that needed to be early is 300 ms later: negligible against the distances notices are given at.
- Recorded rides change text only; rerecording them shows that nothing else moved.
- Whether 300 ms is enough for NAWM's hearing aids is only known from them; the reply on the forum can ask.
