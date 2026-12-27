# Design

## Context

- `Navigator.swift` runs the core's `NavigationSession` on the iPhone. `act(_:)` speaks each step's notices, posts a silent notification (`wake`) and updates the Live Activity from the core's header row (`rowState`).
- The core isn't built for watchOS. The widget extension doesn't link it either: it gets plain values and draws them with `SignKnot`, `SignPlateView` and `WarningTile` from `apps/ios/Shared`.
- What Apple documents (checked 2026-12-25, watchOS SDK of Xcode 27.3):
  - A watch app is suspended soon after the wrist goes down, unless it runs a workout, audio or **location session** ([background execution](https://developer.apple.com/documentation/watchkit/background-execution)). The session has to be started with the app on the watch's screen.
  - The haptics `navigationLeftTurn`, `navigationRightTurn` and `navigationGenericManeuver` need "a continuous background location session" ([navigationLeftTurn](https://developer.apple.com/documentation/watchkit/wkhaptictype/navigationleftturn)).
  - The page of `WKInterfaceDevice.play` says that in the background only apps with a workout session can play haptics ([play](https://developer.apple.com/documentation/watchkit/wkinterfacedevice/play(_:))). **The two pages contradict each other.**
  - `WCSession.sendMessage` from the iPhone doesn't wake the watch app. The watch app is reachable on screen or "with a high priority in the background (for example, during a workout session)" ([isReachable](https://developer.apple.com/documentation/watchconnectivity/wcsession/isreachable)). Whether a location session counts isn't said. From the watch, `sendMessage` does wake the iPhone app.
  - An iPhone app's local notification goes to the watch when the iPhone is locked and the watch is worn and unlocked, and then not to the iPhone ([forwarding](https://developer.apple.com/documentation/watchos-apps/taking-advantage-of-notification-forwarding)).
  - Tapping the Live Activity opens the watch app if it declares `WKSupportsLiveActivityLaunchAttributeTypes` ([launching](https://developer.apple.com/documentation/activitykit/launching-your-app-from-a-live-activity)).
- None of the open points can be settled in the simulator, which has no wrist and no real suspension.

## Trial results

On an iPhone 18 Pro (iOS 27.3.1) and an Apple Watch (`Watch8,1`, watchOS 27.3.1), 2026-12-27, with the location session on. Wrist down means the app is `inactive` and the display dimmed.

- **`sendMessage` doesn't work with the wrist down, in either direction.** `isReachable` turns false about half a second after the display dims, although the location session runs.
- **`updateApplicationContext` does work.** All 45 states arrived within 0.2 s, most of them with the wrist down and the iPhone locked.
- **The watch app keeps running** with the wrist down, checked for 4.5 minutes without a break and with the coarsest accuracy too: its timer was on time every 10 s.
- **The haptics can be felt with the wrist down** (the maintainer's report), without a workout. So the page on the navigation haptics is right, and the one on `play` isn't for a location session.
- Still open: how quickly the watch's confirmation reaches the iPhone with the wrist down, whether left, right and straight on can be told apart, longer times, raising the wrist after 30 minutes, the silent notifications, where the location question appears, and the battery.

Decisions 4, 5 and 9 were changed accordingly. Before, they sent notices with `sendMessage` and went by `isReachable`.

## Goals / Non-Goals

**Goals:**
- The iPhone stays the only place that navigates. The watch shows and taps.
- Losing the watch app at any moment leaves the rider with what they have today.

**Non-Goals:**
- Building the core for watchOS.
- Supporting watchOS 10, whose iPhones have no Live Activity on the watch either.

## Decisions

1. **A location session keeps the watch app running, not a workout.** Navigation is what Apple's location mode is meant for, it unlocks the left and right haptics, and it needs no access to Health. A workout session is documented better and could even be started from the iPhone (`startWatchApp`), but it would record a workout nobody asked for, and starting it ends one the rider records in another app. Many cyclists do record, so this is ruled out as a silent fallback.
2. **The watch's own positions are thrown away.** The session asks for the coarsest accuracy and a large distance filter, to save the battery. The watch app never stores, shows or sends a position. It asks for "when in use". If the rider refuses, the app works while it is on the screen, and otherwise the notifications go on.
3. **The first task group is a trial on a real watch, before anything is built.** It answers with a throwaway app: does a location session keep `isReachable` true with the wrist down, do the haptics play then, does the app come back when the wrist is raised, and what does an hour cost? **If the taps don't work with the wrist down, stop and take it back to the maintainer.** The likely answers then are the notifications for tapping with the app for looking, or a workout the rider turns on.
4. **One message type, sent whole.** `WatchState` (Codable, JSON) carries a sequence number, the time, the header row, the bar with the rider's place and marks, the arrival, the open skip question with its words, the language, and the last notice with its ID, tap and text. Nothing is sent as a difference, so any message can be lost. Every change goes out with `updateApplicationContext` only, which also reaches the watch with the wrist down and keeps the latest for an app that isn't running. `sendMessage` from the iPhone isn't used. The watch ignores older sequence numbers. New fields are optional, as the two apps can be of different versions for a while.
5. **The watch confirms a notice, else the notification comes.** A notice travels in the state. The watch plays the tap and confirms the notice's ID with `transferUserInfo`, which is queued and doesn't need `isReachable`. Without a confirmation within 2 s the iPhone posts the notification as today. If the confirmation was only late, the rider is tapped twice, which is better than not at all. The watch doesn't play a notice older than 10 s. So that riders without a running watch app don't wait 2 s for every notification, the watch app says when it starts and stops running, and a missing confirmation counts as stopped until the iPhone hears from it again. While it counts as stopped, notifications are posted at once.
6. **The tap is chosen in the core.** `Notice` gets `turn: TurnDirection?`, filled where the turn's sentence is built, and for the reminder from the turn at the knot. `WristTap.of(notices)` returns the most urgent of the step's notices, so one step taps once:

   | Tap | Notices | Haptic |
   |---|---|---|
   | WRONG | off route, wrong way, turn back | `failure` |
   | LOOK | skip question, ferry, guidance | `notification` |
   | LEFT / RIGHT | reminder or turn to that side | `navigationLeftTurn` / `navigationRightTurn` |
   | STRAIGHT | reminder or turn without a side | `navigationGenericManeuver` |
   | GOOD | next knot, back on route, arrived | `success` |

   The order in the table is the order of urgency. The haptics are a first guess, to be judged on the wrist in the trial.
7. **The header row's types leave `NavigationActivityAttributes`.** `HeaderKnotState`, `HeaderRowState` and `BarMark` become types of their own in `Shared/HeaderRow.swift`, without ActivityKit. Their coding stays the same. `Badges.swift` uses a `UIColor` with traits, which watchOS lacks; that color moves to the iPhone app. `RouteBar` and `WarningTile` move from the widget to `Shared`.
8. **The target.** `KnoopByKnoopWatch`, `platform: watchOS`, watchOS 11, embedded in the iPhone app, a companion that doesn't run on its own (`WKRunsIndependentlyOfCompanionApp` false), background mode `location`, `WKSupportsLiveActivityLaunchAttributeTypes` with `NavigationActivityAttributes`. The version numbers come from the command line, as for the other targets.
9. **Losing the iPhone.** `isReachable` is false whenever the wrist is down, so the watch goes by the age of the last state. The iPhone sends the state again when nothing has changed for 10 s, as a rider who stands still causes no changes, and only while the watch app runs. A state may get lost or come late, so the view changes after 30 s without one. After 10 minutes the session ends, to save the battery; opening the app starts it again.
10. **Stop needs a confirmation** and goes to the iPhone with `sendMessage`, as do the answers to "Skip?". Both are tapped with the app on the watch's screen, where that works and wakes the iPhone app. The watch shows the end only when the iPhone confirms it.
11. **Texts.** The skip question and the notices come from the iPhone in the app's language. The few words of the watch app's own are in its string catalog in the four languages, and it uses the language last received from the iPhone, else the watch's.

## Risks / Trade-offs

- [The haptics or the connection don't work with the wrist down over a whole ride] → They do for some minutes; the rest of task group 1 checks an hour, with a clear stop.
- [The rider has to open the watch app once per ride] → One tap on the Live Activity does it. Until then the notifications and the Smart Stack work as before. Only a workout could be started from the iPhone.
- [Apple's review questions a location session whose positions aren't used] → The app does give directions in real time, which Apple names as a reason for it. The review notes explain it. If Apple rejects it, the app falls back to decision 3's alternatives.
- [The location session drains the watch] → Measured in task group 1 and on a whole ride. Being near the iPhone, the watch may use the iPhone's position, but Apple's pages don't say so.
- [The iPhone's battery] → States only go out when the Live Activity would change, a notice comes or 10 s have passed, and only with the watch app running. No more fixes than today. Measured against the 5 % per hour.
- [A locked iPhone no longer lights up for a notice the watch took] → By Apple's rules the notification already goes to a worn watch instead of a locked iPhone. Task group 1 confirms it.
- [The rider doesn't know what a tap means] → Left and right are Apple's own patterns from Maps; the help page describes the others.

## Migration Plan

- The watch app ships inside the iPhone app. Watches with automatic installation get it on their own.
- The first build with a watch target needs the new bundle ID, which automatic signing makes with the API key. Try it with a TestFlight build before planning a release.
- An App Store version with the watch app can't be submitted without Apple Watch screenshots, so they come before the release.
- To roll back, leave the watch target out of the iPhone app's dependencies. The iPhone then finds no watch app installed and behaves as before.
