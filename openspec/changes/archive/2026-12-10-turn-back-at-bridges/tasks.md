# Tasks

Apply after `zoom-for-tricky-turns`, which adds the turn-backs.

## 1. Core: notice

- [x] 1.1 `Navigation`: a `TURN` notice with `TurnDirection.BACK`:
  - once per turn-back, when the rider on the route comes within 100 m;
  - "Turn back now" after the knot's notice when the leg starts closer than that;
  - none off route;
  - the turn-backs already said kept in `RideState`.
- [x] 1.2 `Texts`: "After the bridge, turn back", "Nach der Brücke umkehren", "Na de brug omkeren", "Après le pont, faites demi-tour"; the bridge check over the 50 m of course before the turn-back with `NetworkGeometry.isOnBridge`
- [x] 1.3 Tests:
  - `Turn-back after a bridge`;
  - `Turn-back without a bridge`;
  - `Turn-back right after a knot`;
  - `Off route before a turn-back`;
  - a test that the four languages have the new text.
- [x] 1.4 Record `RealRideTest` `bridge-at-83` again: the notice is told once, about 100 m before the end of the bridge. Record the navigation replays whose recordings change, and check that only the new notice differs.
  - Done: `bridge-at-83` says "After the bridge, turn back" once, 212 m before 83, about 90 m before the turn-back and 45 m before the end of the bridge (the window widened to 50 m for this, see design). `rhine-83-twice` also changed: "Turn back now" on passing 83 towards 27, whose course goes up the ramp and turns back onto the bridge 77 m after 83. No navigation replay changed.
  - Not told on legs to or from a route point off the network: their guided way tells its own turns.

## 2. Checks

- [x] 2.1 Replay `bridge-at-83` on the emulator and in the simulator: the notice is spoken once (logcat on Android), in English and in German
  - Done 2026-12-10, mocked from fix 30 on the emulator (logcat) and from the start in the simulator (log): "After the bridge, turn back" / "Nach der Brücke umkehren" once, after the reminder for 83 and about 15 s before passing it, spoken in the app's language on Android
- [x] 2.2 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [x] 2.3 `./gradlew check` and `./gradlew checkScenarios -Pchange=turn-back-at-bridges`
