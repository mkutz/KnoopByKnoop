# Design

## Context

`skip-ahead-on-the-next-leg` (02efe8d) added the watch on the next leg in `Navigation`:
- `onNextLegOnly(fix)`: within 30 m of the next leg's course and not within 30 m of the current leg's course or its signpost courses;
- `watchingNextLeg(fix)`: keeps `nextLegPlace`, the meters along the next leg's course where the rider came onto it, restarts it where they fall behind, and marks the skip once the nearest place is 50 m beyond it;
- `update`: a marked skip calls `passKnot(nextIndex, fix, skipped, onNextLeg = true)`; `followCourse` doesn't end being off route while `onNextLegOnly` holds.

The core has no clock: time comes from the fixes (`Fix.timeMillis`), and the session's `onFix` gets `nowMillis` too. The apps drive navigation only through `NavigationSession` (`onFix`, `onWay`, `withCourses`, `inLanguage`) and render its `NavigationState` and notices. The wrong-way watch guards against jumps of the place with `PLACE_JUMP_RATIO` (3) and `PLACE_JUMP_METERS` (50).

There is no question during the ride yet; the ferry questions (`FerryDetour`) come on Navigate, before the ride.

The findings and their evidence are in `exploration/runs/2026-12-15-ride-fixes` (O7–O9, `evidence/e7b-nl02-drift.out`, `evidence/e8-80-south.out`).

## Goals / Non-Goals

**Goals:**
- A false skip (drift, jump) can be refused by the rider, and short drifts end the question by themselves.
- A real skip still happens without the rider doing anything, about 10 s later than now.
- The question is a core state, so both apps show the same thing and the tests can drive it.

**Non-Goals:**
- Lock screen actions, voice answers.
- Telling a drift from a real skip automatically.

## Decisions

### 1. A pending question in the ride state

`RideState` gets `skipQuestion: SkipQuestion?` with the knot's index and the time it was asked (`askedAtMillis`, from the fix), and `keptIndex: Int?`, the knot the rider chose to keep.

In `update`, where the marked skip now calls `passKnot`:
- **no question yet:** set `skipQuestion` and give the question notice (decision 3) instead of passing;
- **a question open:** while `onNextLegOnly` holds, pass with `passKnot(…, onNextLeg = true)` once `fix.timeMillis - askedAtMillis >= 10_000`; otherwise keep waiting;
- **ended:** coming back within 30 m of the current leg's course (`onCurrentCourse`) clears the question; passing a knot (any `passKnot`) clears it and `keptIndex`.

`watchingNextLeg` doesn't mark a skip for `keptIndex`.

**Why the fix time:** the core gets no other time, and with the screen off the fixes still come (the navigation service keeps location running). A question asked just before positions stop resolves at the next fix after 10 s.

**While asking:** the rider is still heading to 80. The header, the number to follow and off route stay as they are; while off route the guided way keeps leading to 80. Only the question is added.

### 2. The answer through the session

`NavigationSession.onSkipAnswer(skip: Boolean, nowMillis: Long): SessionStep`, backed by `Navigation.answerSkip(skip, …)`:
- **skip:** pass with `onNextLeg = true` at the last fix, giving the usual notice;
- **keep:** clear the question, set `keptIndex`. No notice, as the screen tap is its own confirmation.

An answer to a question that already ended (the 10 s passed between the tap and the call) does nothing.

### 3. The question notice and its words

A new `NoticeKind.SKIP_QUESTION`. The apps speak it like any notice, and show the banner while `NavigationState` has a question (`navigation.skipQuestion`), not from the notice, so a missed notice doesn't lose the banner.

The texts come from `Texts`, using the `Spot` of the knot (a route point gets its role, e.g. "Skip the stop?"):
- **screen:** "Skip 80?", buttons "Skip" and "Keep 80";
- **spoken:** "Skip 80? Going on to 79 in 10 seconds." This says what happens without an answer;
- **German:** "80 auslassen?", "Auslassen", "80 behalten", spoken "80 auslassen? In 10 Sekunden weiter zu 79.";
- **Dutch:** "80 overslaan?", "Overslaan", "80 houden", spoken "80 overslaan? Over 10 seconden verder naar 79.";
- **French:** "Sauter le 80 ?", "Sauter", "Garder le 80", spoken "Sauter le 80 ? Suite vers le 79 dans 10 secondes."

The final notice on skipping stays as `skip-ahead-on-the-next-leg` made it ("Next 79, then 01", with "Stop 80 skipped." first for a stop).

### 4. The jump guard

`watchingNextLeg` keeps the previous fix's place along the next leg's course next to where the rider came onto it. Where the nearest place changes by more than `moved * PLACE_JUMP_RATIO + PLACE_JUMP_METERS` from the previous fix's, the watch starts anew at the new place, as `watchingDirection` does. At 80 (O9) the place jumped from 36 m to 326 m between fixes about 3 m apart, so the watch restarts at 326 m.

### 5. The banner in the apps

Each app follows its own platform (native per platform):
- **Android** (`Navigating.kt`): a card below the header row with the question and two buttons, "Keep 80" as a text button and "Skip" as the filled one, with a thin progress line for the 10 s.
- **iOS** (navigator view): a banner in the same place, using the system's button styles, with the same progress.

Neither covers the number to follow. The banner goes away when the state has no question.

**Why "Skip" is the filled button:** it is what happens anyway; "Keep" is the deliberate exception.

### 6. Tests

- **Core scenario tests** in `NavigationTest` on the test network with the bent course of 45 → 12 from `skip-ahead-on-the-next-leg`, for the scenarios of both requirements. The existing skip tests get 10 s of fixes after the question.
- **Real rides** on new cut-outs from the published data of 2026-12-13 (still in the scratchpad; else ask before downloading again):
  - `nl-02` (51.675, 5.92 to 51.71, 5.99): the drift. Without an answer it still skips 10 s later, which the recording shows. The "Keep 02" scenario is a unit test on the cut-out, answering through the session.
  - `bonn-81` (50.728, 7.095 to 50.75, 7.145): the jump (E8) and the 2026-12-11 case (E5), where the question comes on the bridge and the skip 10 s later.
- **The banner:** the UI scenario goes into `openspec/checked-by-hand.md`, checked on the Android emulator with a mocked ride, and on iOS in the simulator or by the maintainer on the iPhone.

## Risks / Trade-offs

- **Later real skips:** about 10 s, 50 m at 18 km/h, later than now. In the 2026-12-11 case the question comes about 50 m along the bridge, and the skip about 100 m along it, around where the bridge passes over 80. That's no better than riding over 80 on the ride, but the question tells the rider at once that the app noticed.
- **A drift longer than 10 s still skips if the rider doesn't answer:** the question at least tells them, and "Keep" undoes it beforehand. A skip can't be undone afterwards (out of scope).
- **A spoken question with nothing to answer by voice:** the speech says what happens without an answer, so a rider who can't tap isn't left wondering.
- **Recordings:** `detour` and `repeated-and-gaps` change again (question, then the skip 10 s later). The real rides shouldn't change, as none joins a next leg without passing the knot.
