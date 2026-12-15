# Proposal

## Why

The exploration run of 2026-12-15 (`exploration/runs/2026-12-15-ride-fixes`, observations O7–O9) found that "Skipping ahead on the next leg" (`skip-ahead-on-the-next-leg`, applied, not archived) can skip a knot the rider is still heading to:
- **A drift beside a parallel next leg:** at knot 02 in the Netherlands (43558009, near 51.692, 5.950), the route 51 → 02 → 07 rides west on one road, turns back to 02 at the end of a spur, and rides west again on a road about 39 m away. About 50 m of positions 32 m off the first road skipped 02 with "Next 07". The rider then rode on as planned and got "Wrong direction" and "Back on route" twice, with no guidance to 02. The scan of the published cycling network found such parallel stretches of 50 m or more at 104 of 20,545 knots (about 0.5%).
- **A jump along the next leg:** where the next leg's course passes itself, the nearest place on it can jump by hundreds of meters between two positions. The watch counted such a jump as riding along it and skipped 80 near Bonn at once, 38 m from the knot, without the 50 m ridden that the requirement asks for.

From the positions alone, a sustained drift onto a parallel road can't be told from riding that road. A margin by the reported accuracy was considered and dropped: phones often report a better accuracy than they have. The rider knows whether they meant to skip, so the app asks them, and assumes yes if they don't answer.

## What Changes

- **Asking before skipping:** when the rider has ridden 50 m along the next leg's course as now, the app asks instead of skipping right away, e.g. "Skip 80?", with "Skip" and "Keep 80" on the navigation screen and the question spoken.
- **Yes after 10 s:** without an answer, the app skips 10 s after asking, with the usual notice, e.g. "Next 79, then 01", or "Stop 80 skipped. Next 79, then 01" for a stop. "Skip" skips at once.
- **Keep:** "Keep 80" keeps 80 as the next knot, and the app doesn't ask about 80 again until it is passed.
- **The question goes away:** if the rider comes back to the current leg's course, or passes 80 or a later knot before the answer, the question goes away without skipping.
- **Only meters ridden count:** a jump of the nearest place on the next leg much longer than the rider moved starts the 50 m anew from there, as the wrong-way watch already does.

Out of scope:
- **Answering on the lock screen:** no actions in the Android notification or the iOS Live Activity. With the phone locked, the 10 s decide.
- **Answering by voice.**
- **The accuracy margin:** the distances of the skip stay as they are (within 30 m of the next leg, further than 30 m from the current one).
- **"Skipping ahead" at a later knot:** passing a later knot still skips without asking, as the rider is clearly past the skipped knots then.
- **Other off-route, passing and wrong-way distances.**

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`:
  - "Skipping ahead on the next leg", added by `skip-ahead-on-the-next-leg`, now asks before skipping and counts only meters ridden;
  - a new requirement, "Question before skipping".
  This change has to be archived after `skip-ahead-on-the-next-leg`.

## Impact

- **Core:**
  - `Navigation`: a pending question in `RideState` (the knot, when it was asked), resolved by fix time, by the rider's answer, or by coming back or passing; the jump guard in `watchingNextLeg`; a "keep" per knot;
  - `NavigationSession`: an answer entry point for the apps;
  - a new notice kind for the question, and its texts in four languages.
- **Apps:** a banner with "Skip" and "Keep" while navigating, on Android in `Navigating.kt` and on iOS in the navigator view, each native to its platform.
- **Tests:**
  - the scenario tests of `skip-ahead-on-the-next-leg` get the 10 s added;
  - the navigation replays `detour` and `repeated-and-gaps` change again (the question, then the skip 10 s later);
  - new scenario tests, and real rides at NL 02 and 80 on new cut-outs.
