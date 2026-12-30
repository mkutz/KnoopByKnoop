# Proposal

## Why

On camperforum.nl, NAWM reported on 29 December 2026 after their first ride: the voice comes through their Bluetooth hearing aids, but some notices lose their first words, so "Over 200 meter rechtsaf" arrives as "rechtsaf" or even just "rechts". Bluetooth hearing aids, earbuds and car systems save power by sleeping while silent and need a moment to wake when sound starts; the first syllables are spoken into that moment. NAWM also quoted the Dutch wrong-way warning, "Verkeerde richting, keer om, …", as a bark from the minister of defence. The German warning already says "bitte wenden"; the Dutch and English ones are bare commands, and "turn around" without "when possible" can read as "now, on the spot".

## What Changes

- Every spoken notice in both apps starts after about 300 ms of silence, so a Bluetooth link that is waking up cuts off silence instead of words. On the phone speaker the pause is barely noticeable.
- The wrong-way warning asks rather than orders: Dutch "Verkeerde richting, keer om waar mogelijk, volgend knooppunt 28", English "Wrong direction, turn around when possible, next 28", and the same for the variants naming a route point or the end. German ("bitte wenden") and French ("faites demi-tour", polite form) stay as they are.

## Out of scope

- Other notices' wording; the turn-back notices on the route ("Over 100 meter omkeren") stay, as they announce a planned turn rather than a mistake.
- Whether NAWM's wrong-way warning was warranted; their post doesn't say, and nothing points to a wrong detection.
- A setting for the length of the pause, or a different pause for the phone speaker and Bluetooth.
- The visible texts in the header and notifications, which carry no "turn around".

## Capabilities

### New Capabilities

### Modified Capabilities
- `knot-navigation`: "Spoken notices" starts each notice after a short silence; "Riding the wrong way" asks to turn around when possible, with a Dutch scenario.

## Impact

- Core: `Texts.kt` English and Dutch `wrongWay` and `wrongWayPoint`; their tests in `NavigationTest.kt`, `LanguageTest.kt`; recorded rides in `modules/core/src/jvmTest/resources/navigation-rides` and `real-rides` that contain the warning are recorded again.
- Android: `Speaker.kt` plays a silent utterance before each notice.
- iOS: `Navigator.speak` sets `preUtteranceDelay` on each utterance.
- Release notes in the four changelogs.
