# Design

## Context

- `NavigationService` keeps one notification (`NOTIFICATION_ID`) and posts it on one of two channels: the quiet `navigation` and, with a spoken notice, `navigation-alerts` with high importance, which lights up the screen. Both are silent and don't vibrate. The notification is always built with `setOngoing(true)`, and its title and text are numbers and arrows, not the notice's words.
- Android's documentation (checked 2026-12-24):
  - Ongoing notifications aren't bridged to a watch, "except for Live Updates", which the system "might still bridge … depending on the Wear OS version and device manufacturer" ([bridging](https://developer.android.com/training/wearables/notifications/bridger)).
  - Bridged Live Updates exist from Wear OS 7 and are "not guaranteed" ([Live Updates on Wear OS](https://developer.android.com/training/wearables/notifications/live-updates)).
  - The pages say nothing about whether the watch's vibration follows the phone channel's settings, or whether bridging depends on the phone being locked. Task group 1 finds out.
- `ScreenWake.alertText(notices, visible)` in the core already gives the text to show, or `null` when nothing alerts.
- On arriving, `act` takes the `SessionEnd.AFTER_SPEECH` branch, which doesn't update the notification and ends in `stop()`.

## Goals / Non-Goals

**Goals:**
- Reach watches of every Wear OS version the phone can bridge to, with the platform's own bridging.
- Leave the phone as it is for everybody without a watch.

**Non-Goals:**
- Choosing the vibration pattern. That needs code on the watch.
- Avoiding the Live Update on Wear OS 7. It shows the state, the notice taps the wrist, so both together are fine.

## Decisions

1. **A second, clearable notification** with its own ID, holding the notice's text. Alternative: make the navigation notification itself non-ongoing. Rejected: it belongs to the foreground service, could be swiped away, and would lose the Live Update.
2. **Only with a watch connected**, asked from Google Play services (`NodeClient.connectedNodes`) when navigation starts and again after each notice, so the answer is ready for the next one and no notice waits for it. A watch connected during a ride therefore counts from the second notice on. If the call fails or Play services are missing, it counts as no watch. Alternatives: always post (a second notification on every phone); a setting (one more thing to find, and `Waking the screen for notices` has none either).
3. **Its own channel, `navigation-watch`**, so riders can turn it off in the system's settings. It starts as default importance, without sound or vibration on the phone. If task group 1 shows the watch stays still with that, the settings found there are used instead, as long as the phone stays silent.
4. **Replace by cancel and post.** A plain update of a bridged notification may not alert again. If the check shows that it does, a plain update is enough.
5. **`setTimeoutAfter(60_000)`** removes the notice without a timer of ours, also after the service has ended, which is what the arrival needs. The rider's Stop cancels it explicitly; the end after arriving doesn't.
6. **The rule lives in the core** next to `ScreenWake`, as `WatchNotice.text(notices, visible, watchConnected)`, so it can be tested without a device.
7. **A bridge tag** on the notification (`notice`). A later Wear OS app can then turn off bridging for the notices it shows itself. Without a watch app the tag has no effect.

## Risks / Trade-offs

- [A notification that is silent on the phone might not tap the wrist, which is the point of this change] → Task group 1 checks it before anything is built. If no channel setting gives a tap with a silent phone, stop and take the question back to the maintainer.
- [An emulator doesn't show what a wrist feels] → The Wear OS emulator's log shows vibrations; the final check is on a real watch, if there is one.
- [Makers change bridging, e.g. Samsung's own settings per app] → The rider can turn the app's notifications on or off in the watch's phone app. We can't influence that.
- [The phone shows the notice in its list too] → For at most a minute, and only with a watch connected.
- [Another dependency from Play services] → Same family as the location one; check the size of the release build.
