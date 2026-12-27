# Proposal

## Why

Riders with the phone in a pocket or bag hear a notice, but have to take the phone out to see the number to follow.
`live-activity-on-the-watch` puts that number into the Apple Watch's Smart Stack, but the watch decides when to show it, and our updates don't tap the wrist.
An app on the watch can keep the next knot on the wrist for the whole ride and tap differently for "left", "right" and "wrong way", so the rider often doesn't have to look at all.

## What Changes

- A new Apple Watch app comes with the iPhone app. While the iPhone navigates, it shows what the iPhone's header shows: the next knot, the distance, the number to follow on its sign plate, and the arrows off route and when riding the wrong way.
- The watch taps the wrist with every notice, with a pattern of its own for left, right, straight on, "all is well", "something is wrong" and "please look".
- "Skip 80?" can be answered on the wrist. Navigation can be stopped there, after confirming.
- Tapping the Live Activity on the watch opens the watch app instead of offering to open the iPhone.
- A notice the watch app has taken over isn't also sent as a notification, so the wrist is tapped once.
- Without the watch app, or while it isn't running, everything stays as it is: the Live Activity in the Smart Stack and the notifications.
- The App Store listing gets Apple Watch screenshots, which Apple requires for an app with a watch app.

## Out of scope

- Navigating on the watch without the iPhone. That needs the network, the paths and the core on the watch, with its small memory and battery.
- Starting navigation from the watch. iOS lets the iPhone app begin using the location only while it is on the iPhone's screen.
- Planning, the map, and the list of coming knots on the watch.
- Recording a workout, heart rate, and anything else from Apple Health.
- Speaking on the watch. The iPhone keeps speaking.
- A complication or a widget of our own; the Live Activity already covers the Smart Stack.
- Wear OS (`notices-on-wear-os-watches`, and later its own app).
- A setting for the taps. The watch's own haptic settings apply.

## Capabilities

### New Capabilities

- `apple-watch-app`: what the Apple Watch app shows, how it taps the wrist, what can be answered on it, and how it behaves without the iPhone.

### Modified Capabilities

- `knot-navigation`: "Waking the screen for notices" gets an exception for notices the watch app has taken over.
- `store-listing`: "The iOS app is for iPhone" allows the Apple Watch app beside the iPhone app; new requirement for Apple Watch screenshots.

## Impact

- `apps/ios/project.yml`: a watchOS app target, embedded in the iPhone app; new bundle ID `com.knoopbyknoop.watchkitapp`.
- `apps/ios/KnoopByKnoopWatch/` (new): the watch app in SwiftUI. It does not link the core.
- `apps/ios/Shared/`: the header row's types move out of `NavigationActivityAttributes`, as ActivityKit doesn't exist on watchOS.
- `apps/ios/KnoopByKnoop/Navigator.swift`: sends the state and the notices to the watch, and takes answers and Stop from it.
- `modules/core`: `Notice` says which way a turn goes; a new rule picks the tap for a step's notices. No change to when notices are given.
- `.github/`: the device family check, the store listing check, and the runner needs the watchOS platform for building and archiving.
- Website: the help page and the privacy policy, as the watch app asks for the location (see the design).
- Android and Google Play: unchanged.
