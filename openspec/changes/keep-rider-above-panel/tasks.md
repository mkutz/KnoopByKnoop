# Tasks

## 1. iOS

- [x] 1.1 `NetworkMapView.swift`: while navigating and following, put the camera's centre so the rider is in the middle between the top controls and `bottomInset`
- [x] 1.2 Change of `bottomInset` while following: re-centre on the rider in one even move
- [x] 1.3 Fits (zoom at a knot, way back to the route, doubtful junction): bottom padding from the panel instead of the fixed 260 pt
- [x] 1.4 Off route, refit the rider and the way back as soon as the panel rests, not with the next position, which takes seconds indoors (the maintainer on the iPhone)

## 2. Android

- [x] 2.1 `NetworkMap.kt`: the same centre shift from the top controls and the sheet's resting top while following
- [x] 2.2 `PlannerScreen.kt`: pass the sheet's settled top (after the drag and settle animation), not the live one, for the padding
- [x] 2.3 The fits use the same padding
- [x] 2.4 The same refit off route

## 3. Checks

- [x] 3.1 Replay a ride in the simulator and on the emulator: drag the panel to half while following, down again, close to a knot, off route; after looking around (scenarios of the delta)
- [x] 3.2 Compass and attribution still where they were (the centre shift leaves them alone)
- [x] 3.3 `openspec/checked-by-hand.md`: the five scenarios, with how each is checked
- [x] 3.4 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [x] 3.5 `./gradlew check` and `./gradlew checkScenarios -Pchange=keep-rider-above-panel`
