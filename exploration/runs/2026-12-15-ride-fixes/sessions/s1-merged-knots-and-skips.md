# Charter

Explore how the two ride fixes pushed on 2026-12-15, `ride-on-from-other-node` (9f06ad6) and `skip-ahead-on-the-next-leg` (02efe8d), work together on real network data, especially at merged knots (79 and 80 near Bonn, 02 Siegburg, 43 Veluwe), to discover where wrong-way, skip, back-on-route and passing notices clash or go missing.

- Run start: 2026-12-15 10:44 (local), deadline 11:44 (default one hour).
- Authority: read and run the code; temporary scratch harness tests and scratchpad cut-outs, removed afterwards; no production-code fixes.
- Interface: `NavigationSession` driven fix by fix on cut-outs of the published cycling data (as `RealRideTest` does), with the path router answering way searches. Fidelity gap: no app UI, no real GPS noise unless added; the emulator replays the same core.

# Session log

## Setup (10:50)

Temporary harness `modules/core/src/jvmTest/kotlin/com/knoopbyknoop/core/ScratchExploreTest.kt`: it replays each `*.ride` in the scratchpad folder `explore/` through `NavigationSession` with the path router, and writes `<name>.out` with the route's courses, knots and, per fix, the next knot, off route, wrong way, notices and header. A `# stops <positions>` line sets stops. Helper `scratchpad/geo.py` measures the courses. The cut-outs come from the published data of 2026-12-13, downloaded to `scratchpad/netdata2` earlier today.

### Experiment E1: baseline 80 → 79 → 01 along the courses (bonn-79)

Question: what the courses around 79 look like as navigation uses them.

### Observation O1

- The course 80 → 79 (1351 m) starts at 80, runs 180 m east and back (the "In 100 m, turn back" at fix 7), then west to (50.73771, 7.10581) at 889 m, loops north to 79's northern node B (50.73857, 7.10672) at about 1083 m, then runs straight 268 m to 79's position A (50.73623, 7.10752).
- The course 79 → 01 (833 m) starts at A and heads west-south-west, with a point at 184 m at (50.73573, 7.10504).
- Notices: Next 79 → reminder → "Next 01" at B (fix 103) → reminder 01 → arrived. There is no wrong way, as recorded in `real-rides/79-from-80.txt`.
- 80 is now a merged knot as well, with a second node about 100 m south (50.73790, 7.11339).

### Experiment E2: cutting the loop at 79, missing both of 79's nodes (79 a stop)

Question: when the rider leaves the course 80 → 79 at 889 m and rides straight south about 225 m onto the course 79 → 01 at 184 m, never within 30 m of A or B, does the skip come ("Stop 79 skipped. Next 01")? Does a wrong-way or off-route notice clash with it, and what does `passedAt` do with a pass fix that isn't on the previous course?

### Observation O2 (from E2)

- Runtime: fix 113 gives "NEXT Stop 79 skipped. Next 01", about 50 m along 79 → 01 after coming within 30 m of it (fix ~102). There is no OFF_ROUTE, WRONG_WAY or BACK_ON_ROUTE anywhere, and the ride ends with the reminder and arrival as usual.
- The 225 m straight cut (fixes 88–101, one second and about 10 m apart) never counted as off route. Hypothesis: off route needs longer away than 14 s. This is a fidelity limit of fast `line` fixes, not a finding.
- Potential problem P1: during the cut the header froze at "At 79 follow 01 to the right, 435 m" (fixes 88–101). Then it jumped to 39 m and showed "0 m" at fixes 107–112, while the rider was 120–170 m from 79. Interpretation: the place along the route snaps to the start of the next leg (= 79) once the rider is near its course. Source: `distanceToCourse` includes the neighbor legs. Before the skip-ahead change this "0 m" stayed until 79 was passed. Now it lasts until the skip, about 50 m (5 s here, about 10 s at 18 km/h). Pre-existing, and shortened by the change.

### Experiment E3: turning back after the skip

Question: after "Stop 79 skipped. Next 01", the rider turns around 100 m further on and rides back along 79 → 01 to A and on north along the straight course end B → A. Is the wrong way told once, with no second skip, no "Back on route" and nothing passing 79 again? What does the watch on the previous course do with a `passedAt` from a fix that was never on it?

### Observation O3 (from E3)

Runtime: after the skip (fix 112) and 100 m on, riding back gives a single "WRONG_WAY Wrong direction, turn around, next 01" at fix 137, about 150 m back. Wrong way stays up past A and north along the straight course end to B (fix 180). There is no second skip, no pass of 79 and no BACK_ON_ROUTE. The header holds at about 890 m past A (it counts from 79's position). As intended.

### Experiment E4: baselines at 02 (siegburg-zange) and 43 (veluwe-43)

### Observation O4

- 02: main node A (50.78838, 7.20065), other node B (50.78967, 7.19877). The course 01 → 02 ends at A. The course 02 → 28 starts at A and passes within about 15 m of B between 134 m and 243 m. A rider who misses A and joins the next leg passes 02 at B, so the next-leg watch hardly comes into play there.
- 43: four nodes. The course 42 → 43 ends at the western node D (52.17094, 5.90765), and the course 43 → 06 starts there too, about 170 m from 43's position. The baseline passes at D with "Next 06".
- Lower risk for the interplay. Not pursued further.

### Experiment E5: the ride of 2026-12-11, 81 → 80 → 79, 80 missed (new cut-out `scratchpad/areas/bonn-81`, 50.728, 7.095 to 50.75, 7.145)

- Courses: 81 → 80 (537 m) ends at 80's position. 80 → 79 (1072 m, ends at B when 79 is the end) runs 180 m east from 80 up to (50.73913, 7.11562), back west on the same road (within about 8 m of the way out) to 250 m, and then west across the Kennedybrücke, passing within about 10 m of 80's position at about 290 m.
- Baseline (along the courses): Next 80 → "Next 79" at 80 → "In 100 m, turn back" → reminder → arrived at B, 291 m before 79's position (the end at the other node).
- Question: when the rider goes straight on from 81 to the east end of that stretch and rides west on the bridge (the 2026-12-11 case), does the skip come before the rider rides over 80? The next leg's nearest place is ambiguous on the doubled stretch.

### Observation O5 (from E5)

Runtime (`explore/e5b-ramp.out`): the rider is off route on the way south with the guided way ("In 90 m, take the cycle path on the right"), and "REMINDER 80 ahead, then 79" comes at fix 31 while off route. Then "NEXT Stop 80 skipped. Next 79" comes at fix 44, about 50 m west along the bridge course from the east end, about 100 m before the bridge passes over 80 and without "Back on route". After that: reminder 79, no wrong way. The motivating case works on the real data, assuming the rider came onto the course where E5 puts them. The exact place on 2026-12-11 is only known from the video.

### Experiment E6: E5 with GPS noise (5, 10 and 15 m)

Question: on the doubled stretch (way out and way back within about 8 m), does noise flip the nearest place and cause a false WRONG_WAY, a late skip, or a skip followed by a pass that tells 80 again?

### Observation O6 (from E6)

Runtime: with noise of 5, 10 and 15 m (fixed seed), the notices are identical: OFF_ROUTE at fix 10, reminder 80 while off route, "Stop 80 skipped. Next 79" at fix 44, reminder 79, arrived at B. There is no WRONG_WAY and no second notice for 80 when the bridge passes over it. Limit: one seed only, so the noise pattern scales but doesn't vary.

### Experiment E7: scan of the published cycling network for next legs running alongside the leg before them

Question: how often does a leg K → Y run in the same direction 30–60 m beside the leg X → K for 50 m or more, away from K? There, a rider on a parallel road, or a sustained GPS drift of 30 m or more, would make the next-leg watch skip K while the rider is still heading to it. Method: a scratch test over `scratchpad/netdata2` (all knots, every pair of connections in and out). It samples K → Y every 10 m beyond 60 m from K's nodes, and counts runs of 50 m or more where the distance to X → K is 30–60 m and the directions differ by less than 45°.

### Observation O7 (from E7)

- Scan (`scratchpad/scan.out`, harness `ScratchScanTest.kt`): 140,836 pairs of legs in and out, 126 hits at 104 of 20,545 knots (0.5%). Run lengths: 39 × 50 m, 16 × 60 m, … up to 580 m. The longest are 40 (2416334576, 42 → 40 → 37, 580 m), 49/16/57 near 51.252, 6.450 (430–460 m), and 02 (43558009, NL near 51.692, 5.950) in both directions (400–440 m). None at 79, 80, 81, 01 or 83.
- 02 (43558009) is a spur: the route 51 → 02 → 07 rides west on a northern road to 5.9499, turns back ("In 100 m, turn back"), rides north-east to 02, comes back south and rides west again on a southern road about 39 m from the northern one (course 02 → 07, 563–1038 m).

### Experiment E7b: a 32 m GPS drift on the northern road at NL 02 (cut-out `scratchpad/areas/nl-02`)

Route 51 → 02 → 07, along the course, but for about 210 m (lon 5.9560 to 5.9530) the fixes lie 32 m south of the northern road, at ±5 m accuracy. Then back on the course: the turn back, 02, and on to 07. (The first attempt put the first drift point only 6 m off and changed nothing. It was corrected.)

### Observation O8

- Runtime (`explore/e7b-nl02-drift.out`): distances at fixes 124–140 are 32 m to the current course and 3–7 m to the next one. At fix 127, "NEXT Next 07" skips 02. Then, riding the planned route: "WRONG_WAY Wrong direction, turn around, next 07" (156) → "BACK_ON_ROUTE" (161) → "WRONG_WAY" (205) → "BACK_ON_ROUTE" (210) → reminder 07 → arrived. 02 is never reminded or told again, and the turn back to 02 isn't guided.
- Judgement: this is what "Skipping ahead on the next leg" specifies (more than 30 m from the current course, within 30 m of the next one, 50 m along). It is a risk in the rule, not a spec violation. It needs a drift of more than 30 m for about 50 m, reported as precise (the app takes up to 50 m accuracy as precise, `PRECISE_ACCURACY_METERS`), next to one of about 100 such knots. As a potential problem it is P2. Idea for the maintainer, not tested: count the skip only when the fix is further from the current course than 30 m plus its accuracy.
- Untested: the same drift at reported accuracies of 20–30 m. `RideScript` has no accuracy per segment.

### Experiment E8: passing 80 at its southern node (bonn-81)

Question: route 81 → 80 → 79. The rider leaves the course 81 → 80 at 400 m, rides to 80's southern node (50.73790, 7.11339) staying more than 30 m from 80's position, then west onto the bridge course 80 → 79 west of 80. Is 80 passed at the southern node? Does `passedAt` (no course reaches that node) or the next-leg watch cause a wrong way or a second notice?

### Observation O9 (from E8)

- Runtime (`explore/e8-80-south.out`): 80 is "passed" at fix 52 with "NEXT Next 79", 38 m from 80's position and 99 m from its southern node. So the experiment didn't reach the southern node as planned.
- Distances (computed from the logged fixes against the dumped courses): fixes 48–51 are 29–35 m from the current course and 2–29 m from the next one, at 32–36 m along it. At fix 52 the nearest place on the next leg jumps to 326 m, the bridge part that passes close to 80 and the start of the ramp. 326 − 32 ≥ 50, so the watch skipped at once, without the rider riding 50 m along the leg.
- Potential problem P3: `watchingNextLeg` takes a jump of the nearest place, where a course passes itself, as progress along it. `watchingDirection` has a guard against this (`PLACE_JUMP_RATIO`/`PLACE_JUMP_METERS`). Impact here: none that matters, since the rider is practically at 80. Elsewhere it could skip a knot the rider is about to reach, wherever the next leg's course doubles back past its own start. Source evidence: `watchingNextLeg` compares `meters - from` only.
- The question about passing at the southern node is still untested.

### Experiment E9: the intended skip at NL 02: the rider skips the spur on the southern road

Route 51 → 02 → 07: along the course to 1190 m, then south onto the southern road (course 02 → 07 at 563 m), and on along it to 07. The contrast with E7b: what does a real skip sound like there?

### Observation O10 (from E9)

Runtime (`evidence/e9-nl02-spur.out`): "NEXT Next 07" at fix 125, about 50 m along the southern road, then the reminder for 07 and arrived. There is no OFF_ROUTE, BACK_ON_ROUTE or WRONG_WAY. At the moment of the skip this is the same as E7b (O8); only what the rider does afterwards differs.

# Findings summary

Stopped at 10:53, about 10 minutes into the one-hour box: the charter's question is answered to a useful confidence, and the remaining leads are follow-ups. Evidence (ride scripts and outputs) is in `../evidence/`. The `.ride` files there name cut-outs in `scratchpad/areas/` (bonn-81: 50.728, 7.095, 50.75, 7.145; nl-02: 51.675, 5.92, 51.71, 5.99), which have to be cut again from the published data to replay.

Explored: the two fixes together at 79 and 80 near Bonn (loop cut, turning back after a skip, the 2026-12-11 bridge case with and without noise, passing near 80), baselines at 02 Siegburg and 43 Veluwe, a scan of the whole published cycling network for next legs running alongside the leg before them, and a drift and a real skip at one such knot (NL 02).

Confirmed (runtime):
- The skip and the merged-knot fix work together without clashes in every merged-knot ride at 79 and 80: one notice per knot, "Stop … skipped" where 79 or 80 is a stop, no false WRONG_WAY, no BACK_ON_ROUTE before a skip (O2, O3, O5, O6, O9).
- The case from 2026-12-11 (straight on after 81 onto the Kennedybrücke) now gets "Stop 80 skipped. Next 79" about 50 m along the bridge, about 100 m before the bridge passes over 80, which is where guidance came back on the ride (O5). Noise of up to 15 m doesn't change it (O6, one seed).
- Turning back after a skip gives one wrong-way warning and no second skip or pass (O3).

Potential problems:
- P2 (O7, O8), most relevant: the skip rule can't tell a rider who really skips a knot from a GPS drift of more than 30 m beside a next leg that runs alongside the current one in the same direction. At NL 02 (43558009), about 50 m of 32 m drift skipped 02. The rider, riding on as planned, then got "Wrong direction" and "Back on route" twice and no guidance to 02. About 100 knots (0.5%) of the published network have such stretches of 50 m or more (up to 580 m). This follows the spec. Whether to require more than 30 m plus the fix's accuracy is a product decision.
- P3 (O9), low: the next-leg watch takes a jump of the nearest place on a course that passes itself as progress, and can skip at once (80, 38 m from it, harmless there). The wrong-way watch guards against such jumps; this watch doesn't.
- P1 (O2), pre-existing, now shorter: while near the next leg but before the skip, the header says "At 79 follow 01 to the right, 0 m" up to 170 m from 79.

Rejected or not supported: a false wrong way or a second notice for 80 on the doubled bridge stretch (O5, O6); a clash between `passedAt` and a skip from a fix that isn't on the previous course (O2, O3).

Untested, and useful next experiments:
- P2 at reported accuracies of 20–30 m, and with real drift traces.
- Passing a merged knot at a node no course reaches (E8 missed the southern node of 80).
- Noise with several seeds.
- Hiking network.
- The longest scan hits (40 at 51.155, 5.897; 49/16/57 at 51.252, 6.450), to see whether they are dual carriageways where drifts are likelier.
- A real ride with a missed knot.

Temporary artifacts: `ScratchExploreTest.kt` and `ScratchScanTest.kt` are deleted. The working tree has no changes besides this run folder. The scratchpad keeps `netdata2` (published data of 2026-12-13, about 100 MB) and `areas/` until it is cleared.
