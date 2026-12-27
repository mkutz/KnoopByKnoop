# Tasks

## 1. Trial on a real watch, before anything is built

- [x] 1.1 Write a throwaway watch app outside the repository with a location session at the coarsest accuracy, and an iPhone side that sends a message every 30 s; verify that both run on the maintainer's iPhone and Apple Watch
- [ ] 1.2 With the wrist down and the iPhone locked for at least 20 minutes: check whether states sent with `updateApplicationContext` arrive and are confirmed within 2 s; record the result in the design
- [ ] 1.3 In the same state, play the haptics of decision 6; record which can be felt and told apart, and correct the table
- [ ] 1.4 Check whether raising the wrist shows the app after a minute and after 30 minutes, with the watch's "Return to Clock" at its default; record it in the design
- [ ] 1.5 Check that a silent notification of the locked iPhone goes to the watch and not to the iPhone, and whether it taps; record it in the design
- [ ] 1.6 Check where the location question appears (watch or iPhone) and measure the watch's battery over an hour; record both and the watch's model in the design
- [ ] 1.7 **Decision with the maintainer:** go on if 1.2 and 1.3 work and 1.6 is at most 10 % per hour. Otherwise stop and settle the alternatives of decision 3 first, and update the design and specs

## 2. Core: which way and which tap

- [ ] 2.1 Give `Notice` an optional `turn: TurnDirection`, filled in for turn notices (`Navigation`, `GuidedWay`, `WayGuide`) and for the reminder from the turn at the knot; verify with core tests for a left, a right, a straight and an unknown turn, and that the recorded rides' texts don't change
- [ ] 2.2 Add `WristTap.of(notices)` with the order of decision 6; verify with core tests for "Reminder before a right turn", "Reminder before going straight on", "Turn on the guided way", "Leaving the route", "Passing a knot with the watch", "Two notices at once" and "Riding on without a notice"

## 3. Shared types and views

- [ ] 3.1 Move the header row's types to `Shared/HeaderRow.swift` without ActivityKit and with unchanged coding, `RouteBar` and `WarningTile` to `Shared`, and the color with `UIColor` traits to the iPhone app; verify that the iPhone app builds and that the lock screen and the Dynamic Island look as before in the simulator
- [ ] 3.2 Add `WatchState` and the answers (skip, keep, stop) as Codable types to `Shared`, with optional fields for later versions; verify that a message with an unknown and a missing field still decodes, in a small test target or a script run by CI

## 4. Watch app target and builds

- [ ] 4.1 Add the target `KnoopByKnoopWatch` to `project.yml` (decision 8), with the app icon and a string catalog in four languages, embedded in the iPhone app; verify that `xcodegen` and a simulator build succeed
- [ ] 4.2 Let `ios-device-family.sh` accept "4" for a watchOS target only; verify with its test, marked `# Scenario: iPhone only`, including a watch target with "1,4" and an iPhone target with "4" failing
- [ ] 4.3 Make sure the `xcode-27` runner has the watchOS platform for `build.yml` and `release-ios.yml`; verify with a green build of `main`
- [ ] 4.4 Check that the archive holds the watch app with the release's version and build number and that automatic signing makes its bundle ID; verify with a TestFlight build, started by the maintainer

## 5. Connection

- [ ] 5.1 iPhone: a `WatchLink` that activates `WCSession`, handles switching watches, and sends each new state (decision 4) only with the watch app installed, and again after 10 s without a change while the watch app runs (decision 9); verify in the paired simulators that the state arrives with the app open and after opening it later
- [ ] 5.2 iPhone: send notices with their tap in the state, post the notification when no confirmation comes within 2 s, and at once while the watch app isn't running (decision 5); verify "Watch app not running" and "No answer from the watch" in the simulators with the log
- [ ] 5.3 iPhone: take skip, keep and stop from the watch through `answerSkip` and `stop()`; verify "Answer too late" with a core test of `onSkipAnswer` and the rest in the simulators
- [ ] 5.4 Watch: a `NavigationLink` that keeps the newest state by sequence number, confirms notices, drops those older than 10 s and knows how long the iPhone has been out of reach; verify "Late notice", "Phone back in reach" and "Standing still" in the simulators

## 6. Watch app

- [ ] 6.1 The row for close, far, end, wrong way, to the route and guided way, with the bar and the arrival; verify each state on the smallest and the largest watch simulator with a recorded ride, also with the largest text size and in German
- [ ] 6.2 VoiceOver texts from the iPhone's header text; verify with the Accessibility Inspector
- [ ] 6.3 The location session: started with the first navigation seen on the screen, ended with the navigation or after 10 minutes without the iPhone; verify on the watch that the location indicator goes away
- [ ] 6.4 Playing the taps, and the text of notices the row can't show; verify on the watch
- [ ] 6.5 The skip question, and Stop with its confirmation on a page of its own; verify in the paired simulators, with the iPhone app stopped for "Stopping without the iPhone"
- [ ] 6.6 The view without a navigation, the view out of reach, and the dimmed view of the always-on display; verify in the simulator and on the watch
- [ ] 6.7 The language from the iPhone, also changed while navigating; verify in the simulators with a German app on an English watch
- [ ] 6.8 Open the app from the Live Activity; verify on the watch

## 7. Store and website

- [ ] 7.1 Take the three watch screenshots per language in the watch simulator with a script in `.github/scripts`, all at 416 × 496 unless Apple's list has changed; verify by looking at them
- [ ] 7.2 Extend `store-listing-check.sh` and the listing workflow for the watch screenshots; verify with the check's tests for "Missing watch screenshot" and "Watch screenshots of different sizes"
- [ ] 7.3 Mention the Apple Watch in the App Store's promotional text only, as the description is the same as Google Play's; verify with `store-listing-check.sh`
- [ ] 7.4 Describe the watch app and its taps on the help page, and the watch's location in the privacy policy, in four languages; verify with the website's build and checks
- [ ] 7.5 Add a CHANGELOG entry in the four languages; verify with the changelog check
- [ ] 7.6 Write App Review notes on why the watch app uses the location in the background, for the maintainer to paste; verify with the maintainer

## 8. Checks across everything

- [ ] 8.1 Add every scenario without an automatic test to `openspec/checked-by-hand.md` under `apple-watch-app`, `knot-navigation` and `store-listing`, with how it is checked
- [ ] 8.2 Ride with the watch for at least an hour with the iPhone locked in the pocket: taps, raising the wrist, a wrong turn on purpose, the battery of both; record the results in the checked-by-hand lines
- [ ] 8.3 Ride or walk once with the watch app not opened; verify that the Smart Stack and the notifications work as before
- [ ] 8.4 Run `./gradlew check` and `./gradlew checkScenarios -Pchange=add-apple-watch-app`

## Workflow follow-up

- Archive `live-activity-on-the-watch` before this change.
- Submit the App Store version only after the watch screenshots are uploaded.
