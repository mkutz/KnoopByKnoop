# Tasks

## 1. Legs know their ends

- [x] 1.1 Give `RouteListItem.Leg` the knots of the waypoints at its ends and fill them in `MapFeatures.routeList`; extend the route list test in core to check the ends of each leg; verify with `./gradlew :modules:core:jvmTest`

## 2. Opened legs by their ends

- [x] 2.1 Keep the planner page's opened legs in a small `OpenLegs` class keyed by the two end knots, and use it in `PlannerPage.legRow`; add `Opened leg after a reorder - ...` to `PlannerTest` (route 02 → 83 → 73, open 02 → 83, move 73 up: nothing open; move it back: 02 → 83 open again); verify with `./gradlew :web:jsTest`
- [x] 2.2 Check in the local planner: open a leg, reorder by dragging and by keys, Undo; only the opened leg's ends keep it open
- [x] 2.3 Run `./gradlew spotlessApply check` and `./gradlew checkScenarios -Pchange=fix-open-legs-after-reorder`, and verify both pass
