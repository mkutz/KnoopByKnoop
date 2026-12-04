# Tasks

## 1. iOS

- [ ] 1.1 `NetworkMapView.swift`: while navigating and following in portrait, set `contentInset` from the top controls and `bottomInset`; clear it, without moving the camera, when following stops or navigation ends
- [ ] 1.2 Change of `bottomInset` while following: re-centre on the rider in one even move
- [ ] 1.3 Fits (zoom at a knot, way back to the route, doubtful junction): bottom padding from the panel instead of the fixed 260 pt

## 2. Android

- [ ] 2.1 `NetworkMap.kt`: camera padding from the top controls and the sheet's resting top while following in portrait; cleared when following stops
- [ ] 2.2 `PlannerScreen.kt`: pass the sheet's settled top (after the drag and settle animation), not the live one, for the padding
- [ ] 2.3 The fits use the same padding

## 3. Checks

- [ ] 3.1 Replay a ride in the simulator and on the emulator: drag the panel to half while following, down again, close to a knot, off route; after looking around (scenarios of the delta)
- [ ] 3.2 Compass and attribution still where they were
- [ ] 3.3 `openspec/checked-by-hand.md`: the five scenarios, with how each is checked
- [ ] 3.4 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [ ] 3.5 `./gradlew check` and `./gradlew checkScenarios -Pchange=keep-rider-above-panel`
