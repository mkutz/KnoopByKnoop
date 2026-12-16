# Proposal

## Why

Hikers carry the phone in a pocket and cyclists don't always mount it, so looking at the wrist would be quicker than taking the phone out at each knot.
Since watchOS 11, the iPhone's Live Activities show up in the Apple Watch's Smart Stack on their own.
Our navigation Live Activity has no watch layout yet, so the watch builds one from the compact Dynamic Island's two halves.
A layout made for the watch would make it a real wrist view of the next knot, and it needs no watch app.

## What Changes

- The navigation Live Activity gets its own small layout (`supplementalActivityFamilies([.small])`), which the Apple Watch Smart Stack shows (and CarPlay, which uses the same family):
  - close to a knot: the number to follow on its plate with the turn's arrow, the distance, and the next knot;
  - far from a knot: the next knot, the distance and, smaller, the number to follow;
  - off route, on the way to the route and riding the wrong way: the tile with the arrow or the U-turn, as in the Dynamic Island, and the distance.
- Like the lock screen and the Dynamic Island, it has no words, looks the same in every app language and is renewed when the Live Activity is.
- It has no Stop button: the room is small, and a stray tap on the wrist while riding would end the navigation. Stop stays on the iPhone.
- On iOS 17, where the small family doesn't exist, nothing changes.

## Out of scope

- A watch app, and a watch that navigates on its own (needs the network on the watch; memory and battery).
- Alerts at knots (`AlertConfiguration`): on the watch they show a title and a body in words, which the Live Activity avoids, and the iPhone already speaks the notices. Taps on the wrist at knots are left for a companion app.
- The skip question's Skip and Keep on the watch or the lock screen.
- Wear OS. Whether Android's ongoing notification already shows up on a Wear watch is a separate question.
- More location fixes or more frequent updates for the watch.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `knot-navigation`: a new requirement "Live Activity on the Apple Watch", next to "Navigation with the screen off", which stays unchanged.

## Impact

- `apps/ios/KnoopByKnoopWidgets/NavigationLiveActivity.swift`: the small layout and the supplemental family, only from iOS 18.
- `apps/ios/Shared/NavigationActivity.swift`: no new fields expected. The row already carries the kind, knots, distance, turn and arrow.
- No change in the core, on Android, in the update frequency or in battery use.
- `openspec/checked-by-hand.md`: the new scenarios, checked in a paired watch simulator and on a real watch, if the maintainer has one.
