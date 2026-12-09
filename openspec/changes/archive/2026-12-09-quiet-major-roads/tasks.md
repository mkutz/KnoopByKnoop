# Tasks

## 1. Core

- [x] 1.1 The quiet road table: layer ids (`road_`, `bridge_`, `tunnel_` × `motorway`, `motorway_link`, `trunk_primary`, `secondary_tertiary`, fill and casing) with light and dark colours
- [x] 1.2 Test that every layer in the table exists in `map-styles/liberty-dark.json`

## 2. Apps

- [x] 2.1 iOS `NetworkMapView.swift`: repaint the layers when the style has loaded, before the bridge copies, for light and dark
- [x] 2.2 Android `NetworkMap.kt`: the same

## 3. Checks

- [x] 3.1 Screenshots in the simulator and on the emulator, light and dark, of a route along the A1 and a Bundesstraße; tune the colours with the maintainer
- [x] 3.2 Stored base map offline, a bridge over the route, switching the appearance
  2026-12-09, the B 56 bridging the Siegburg route (01, 02, 28) near 28: the copy over the route light grey on the light map and grey on the dark one, never yellow, on the emulator and in the simulator. Offline on the emulator (airplane mode, base map stored), the B 56 quiet in dark, after switching to light and on a light start; the viewed-tile cache may have served tiles too. Switching: the simulator's map follows in under 3 s both ways; the emulator's dark map arrived 15 to 30 s after the switch, the known slow style reload on the slow emulator, quiet when it came. Offline in the simulator not checked (it shares the Mac's network).
- [x] 3.3 `openspec/checked-by-hand.md`: the scenarios a test cannot check, with how each is checked
- [x] 3.4 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [x] 3.5 `./gradlew check` and `./gradlew checkScenarios -Pchange=quiet-major-roads`
