## 1. Watch layout

- [x] 1.1 Declare `supplementalActivityFamilies([.small])` on `NavigationLiveActivity`, only from iOS 18, and check that the app and the widget extension still build for iOS 17 (fallback: two variants in the `WidgetBundle` behind `if #available`)
- [x] 1.2 In the content closure, switch on `activityFamily`: `.small` → `WatchView`, otherwise `LockScreenCard`
- [x] 1.3 Write `WatchView` from the existing building blocks: close (plate with turn's arrow, distance, next knot), far (badge, distance, › number to follow, end's corner symbol), off route / wrong way (`WarningTile`, distance, next knot), on the way to the route (plain arrow, distance); no words, no Stop, text scaled down instead of cut off
- [x] 1.4 Run `xcodegen --spec apps/ios/project.yml` and build the app for the iOS simulator

## 2. Checks

- [x] 2.1 Add to `openspec/checked-by-hand.md` under `knot-navigation`: "Close to a knot on the watch", "Far from the next knot on the watch", "Off route on the watch", "Riding the wrong way on the watch", "Watch in German" — in a paired iPhone and Apple Watch simulator with a throwaway UI test riding a route, and on a real watch on a ride if the maintainer has one
- [x] 2.2 Check them in the paired simulators: close, far, off route, wrong way, app in German; record the result in the checked-by-hand lines
- [x] 2.3 Check that the lock screen and the Dynamic Island look unchanged (done on iOS 27.3, 2026-12-24: compact and expanded island side by side with the build before the change, far from and close to a knot; no older iOS runtime was installed)
- [x] 2.4 Add a CHANGELOG entry under Unreleased in CHANGELOG.md, .de, .nl and .fr
- [x] 2.5 Run `./gradlew check` and `./gradlew checkScenarios -Pchange=live-activity-on-the-watch`
