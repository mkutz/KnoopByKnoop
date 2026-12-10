# Tasks

## 1. Core: tricky spots

- [x] 1.1 `TrickyStretches.kt`: `turnBacks(course)` with `TURN_BACK_DEGREES = 150.0`, none within 20 m of either end; turn-backs as one-turn stretches (design 1)
- [x] 1.2 `routeTricky`: add turning knots (`turnAt` left, right, sharp, back) and turn-backs, sorted along the route
- [x] 1.3 Tests:
  - `Over the bridge and back down to the knot` on the `bridge-at-83` cut-out;
  - `Out-and-back knot`;
  - `Sharp bend`;
  - `A turn-back alone`;
  - `Turning at a knot`;
  - `Slight bend at a knot`;
  - `One sharp turn`;
  - existing `Zigzag`, `Gentle bends` and `Without courses` still pass.
- [x] 1.4 Count the turn-backs and turning knots on the published cycling and hiking data with a throwaway pipeline run: how many per 100 km, and a sample of ten turn-backs away from bridges. Look at the sample with the maintainer, and raise the threshold to 160° if most are data glitches.
  2026-12-09, published data: cycling 551 turn-backs on 77,630 km (0.71 per 100 km), 134 within 100 m of a bridge on the course; hiking 410 on 66,609 km (0.62 per 100 km), 113 at bridges. Turning knots: 59 % of the ways through a knot turn, about 24 per 100 km cycling and 65 hiking. Of ten cycling turn-backs away from bridges, five look real (a ferry ramp, up to a castle and down another path, a sharp junction, a ramp by the A4, round a roundabout), four are short spurs where the course runs to a point and back on itself (171–180°), one is unclear. 160° would drop real ones (151–158°) and keep every spur, so the maintainer kept 150°: on a spur the course really turns back too.

## 2. Core: focus

- [x] 2.1 `MapFocus`/`Navigation.mapFocus`:
  - remove `KNOT` and `AFTER_KNOT` with their constants;
  - `TRICKY_CLOSEST_METERS = 150.0`;
  - spots within 100 m continue one focus with the first spot's key (design 3, 4).
- [x] 2.2 `OFF_ROUTE` focus: `farthestMeters = 1_500.0`; points are the end of the way plus the guided way's next turn (design 5)
- [x] 2.3 Tests in `MapFocusTest`/`NavigationTest`:
  - `Riding between knots`;
  - `Straight on at a knot`;
  - `Passing a knot`;
  - `Tricky spot at a knot`;
  - `Off route`;
  - `Approaching a zigzag`;
  - `Coming closer` (the focus's across shrinks with the rider's place, to 150 m);
  - `At the hairpin under the bridge`;
  - `Past the spot`;
  - `Two spots close together`;
  - `Doubtful junction off route`;
  - `Far from the route`;
  - `Coming closer to the route`.
- [x] 2.4 Remove or rewrite the tests of the removed requirements (`Approaching a knot`, `Next knot 800 m ahead` and the like) so none is left without a scenario.

## 3. Apps

- [x] 3.1 Android `NetworkMap.kt`:
  - while one focus lasts, ease one zoom step closer when the fitted zoom is at least a step closer, never out;
  - drop the `AFTER_KNOT` branch;
  - off route use `zoomFor(focus)` instead of `fitWayBack`'s own bounds, and cap `fitWayBack` at 1.5 km for the panel-rest move (design 2, 5).
- [x] 3.2 iOS `NetworkMapView.swift`: the same.
- [x] 3.3 `openspec/checked-by-hand.md`: `Recentering near a knot`, `Next knot above a high panel`, `Zooming in at a knot` and `Labels while zoomed in` checked on the devices with the new wording, replacing their old entries; remove entries of the removed scenarios.
  2026-12-10: the four entries rewritten after mocked bridge-at-83 rides on the emulator and in the simulator (drag, Recenter, panel raised); "Zooming in at a knot" kept from 2026-12-07; no entries of the removed scenarios were listed. On the emulator, Navigate used a stale cached position unless fresh fixes and My position came first (test setup, not the app's guidance).

## 4. Checks

- [x] 4.1 Focus trace over the 14 real rides (scratch test as in the exploration, deleted afterwards):
  - no `KNOT` or `AFTER_KNOT`;
  - straight-on knots (02 in Siegburg) stay `BASE`;
  - turning knots and the 83 hairpin end at about 150 m;
  - Dreesch to 06 at most 1.5 km off route.
  Compare with `explore/2026-12-07-zoom/focus-trace.txt`.
- [x] 4.2 Replays on the emulator and in the simulator, with screenshots every few seconds:
  - `bridge-at-83` (the hairpin and 83, then straight on after it);
  - Siegburg through 02 (no zoom at 02);
  - Dreesch to 06 (capped, junction zooms).
  The maintainer judges the 150 m view on the hairpin shots.
  Done 2026-12-07 on both platforms; open: the maintainer's judgement.
  Again 2026-12-08: the hairpin stopped half a step short of the closest view (zoom 16.56 on Android), as the apps only stepped closer by half a level or more. `MapFocus.isClosest` now lets both apps take the last bit; the hairpin ends at 16.92 on Android and 16.62 on iOS, and every junction on Dreesch to 06 at the closest view. Siegburg stays at the usual zoom through 02 and Dreesch is capped at 1.5 km off route on both platforms.
  2026-12-09: the maintainer judged the hairpin good on a video of the bridge-at-83 replay in the simulator (zoom 15, in to 16.62 before 83, back to 15 after it).
- [x] 4.3 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [x] 4.4 `./gradlew check` and `./gradlew checkScenarios -Pchange=zoom-for-tricky-turns` (plain `checkScenarios` lists the six scenarios of the two removed requirements until the change is archived)
