# Proposal

## Why

Hikers carry the phone in a pocket and cyclists don't always mount it or wear earbuds, so a spoken notice is easily missed.
A tap on the wrist with the number to follow would reach them, but on Android our notices may not get to a Wear OS watch: they are part of the ongoing navigation notification, and Android passes ongoing notifications on to a watch only as Live Updates, from Wear OS 7, and only if the watch's maker allows it.

## What Changes

- While navigating with a Wear OS watch connected and the app not on screen, Android posts each spoken notice also as a short-lived notification of its own, which the system passes on to the watch: e.g. "45 ahead, then 12".
- The watch taps the wrist with it. The phone makes no extra sound or vibration.
- A new notice replaces the one before, a notice goes away after a minute, and stopping the navigation removes it.
- Without a connected watch nothing changes, so nobody gets a second notification on the phone for no reason. There is no new setting.
- The ongoing notification and Live Update stay as they are.

This is the counterpart of `live-activity-on-the-watch`, which gives the Apple Watch a view of the next knot without a watch app. It stays useful once there is a Wear OS app, for riders who don't install it.

## Out of scope

- Watch apps for Wear OS and Apple Watch, with their own tap patterns (e.g. left and right), Stop and ferries. They follow as a separate change.
- A lasting view of the next knot on Wear OS. From Wear OS 7 the Live Update may give one; older watches need the watch app.
- Buttons on the watch, such as Stop or the skip question's Skip and Keep.
- Watches that don't run Wear OS (e.g. Garmin, Fitbit). They mirror notifications through their own phone apps, and we can't tell whether one is connected.
- iOS.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `knot-navigation`: new requirements "Notices on a Wear OS watch" and "Notices on the watch don't pile up", next to "Waking the screen for notices", which stays unchanged.

## Impact

- `modules/core`: the rule for when a notice goes to the watch, next to `ScreenWake`.
- `apps/android`: `NavigationService.kt` (a third notification channel, posting and removing the notice), a small class that knows whether a watch is connected, and the channel's name and description in four languages.
- New dependency: `play-services-wearable`, from the same family as the `play-services-location` already in use.
- No more location fixes, and no network use.
- `openspec/checked-by-hand.md`: the scenarios that need a watch or a Wear OS emulator.
