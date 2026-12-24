# Tasks

## 1. Find out what reaches the wrist

- [ ] 1.1 Pair a Wear OS emulator (or a real watch) with an Android emulator or phone with Google Play, and post test notifications from a throwaway build: silent default importance, silent high importance, and plain update against cancel and post, each with the phone locked and unlocked. Verify by writing down in design.md which ones show and vibrate on the watch
- [ ] 1.2 Check in the same setup that `NodeClient.connectedNodes` lists the watch without our app on it, and record the result in design.md
- [ ] 1.3 Settle the channel's settings (decision 3) and how a notice is replaced (decision 4) in design.md. If nothing taps the wrist while the phone stays silent, stop here and ask the maintainer

## 2. The rule in the core

- [ ] 2.1 Add `WatchNotice.text(notices, visible, watchConnected)` next to `ScreenWake`. Verify with tests named "Reminder on a Wear OS watch", "Off route on a Wear OS watch", "Several notices at once on a Wear OS watch", "Notice on the watch in German", "Only the distance changes with a watch connected", "App on screen with a watch connected" and "No watch connected", passing in `./gradlew :modules:core:jvmTest`

## 3. Android

- [ ] 3.1 Add `play-services-wearable` to the version catalog and the app, and a class that keeps whether a watch is connected, `false` on any failure. Verify that `./gradlew :apps:android:assembleRelease` builds, and note the change in size
- [ ] 3.2 Add the channel `navigation-watch` in `createChannel()` with its name and description in English, German, Dutch and French. Verify in the system's settings on the emulator that it follows the app's language
- [ ] 3.3 Post the notice in `act` on its own ID with the timeout and the bridge tag, also in the `AFTER_SPEECH` branch, and refresh the connected state afterwards. Verify with a mocked ride that a notice shows with a watch connected and none without
- [ ] 3.4 Cancel the notice when the rider stops, but not when navigation ends after arriving. Verify both on the emulator
- [ ] 3.5 Add a CHANGELOG entry under Unreleased in CHANGELOG.md, .de, .nl and .fr, and verify that the changelog check passes

## 4. Checks

- [ ] 4.1 Add to `openspec/checked-by-hand.md` under `knot-navigation`, each with how it is checked: "Next notice on the watch", "Old notice on the watch", "Stopping with a notice on the watch" and "Arriving with a watch connected", and that the reminder and off-route notices tap the wrist while the phone stays silent
- [ ] 4.2 Check them on a mocked ride with the paired emulators, and on a ride with a real watch if there is one. Record the results in those lines
- [ ] 4.3 Check on a phone without a watch that the notifications are unchanged
- [ ] 4.4 Run `./gradlew check` and `./gradlew checkScenarios -Pchange=notices-on-wear-os-watches`
