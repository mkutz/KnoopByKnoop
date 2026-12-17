# Tasks

## 1. Keep the view only on another width

- [x] 1.1 In `NetworkMap`'s `addOnLayoutChangeListener`, call `holder.keepView(width, height)` only when the width changed and the old size was known; update the comment and `keepView`'s doc ("another width")
- [x] 1.2 Check that `cameraStopped` still takes the kept part after a height-only change (its `keptSize` check compares width and height): a height-only change must not stop the kept part from following the user's moves; it did, as `keptSize` then never matched again: the check compares the width only

## 2. Check on the emulator

- [x] 2.1 Reproduce first with the current build: German app language (`cmd locale set-app-locales com.knoopbyknoop --locales de-DE`), data cleared, portrait, eight screenshots in a row after the networks are in; the knots and the hint switch back and forth
- [x] 2.2 With the fix, the same steps: the eight screenshots show the same knots and hint ("Hint on two lines at the knot zoom"); add the scenario to `openspec/checked-by-hand.md` with these steps and the result
- [x] 2.3 Rotating and folding still keep the view: rotate with a route planned and back; `wm size 1840x2208`, then `wm size reset` ("Rotating with a route", "Folding with a route"); with the keyboard open in the search in portrait, the map does not jump. Found and fixed: without any fit on height changes, the panel settling after a rotation was no longer fitted, so height changes still fit while a width change settles (`heightSettles`). On the slow emulator, rotating zooms out once with the fix and is uneven without it; the search round trip moves the map in both builds (2026-12-16)
- [x] 2.4 iOS: in German at the knot zoom with no waypoints, the knots and the hint stay steady on the iPhone simulator; note it with the scenario's entry. Checked in the code instead: the panel is a system sheet over the map, which ignores the safe areas, so the map keeps its size; noted with the entry

## 3. Checks

- [x] 3.1 `./gradlew check` and `npx @fission-ai/openspec validate keep-knots-steady-at-the-knot-zoom --strict`
- [x] 3.2 `./gradlew checkScenarios -Pchange=keep-knots-steady-at-the-knot-zoom`
