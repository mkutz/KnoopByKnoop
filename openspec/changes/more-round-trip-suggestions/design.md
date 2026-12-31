# Design

## Context

`RoundTripSearch.suggestions()` in `RoundTrips.kt` already keeps every loop of all its tries, including those off the wanted length. It chooses up to three within 10% (`MAX_LENGTH_ERROR`), skipping those that share half or more with one chosen before. Only if none is left does it fall back to the single closest loop with `fits = false`. Both apps show "The closest to 20 km from here." for any suggestion with `fits == false`.

A throwaway measurement (31 December 2026, published data of 28 December) ran the search with the second pass from 100 starts in dense and 100 in sparse areas per network. Starts with exactly one / with three suggestions, of 100:

| Network | Area | Length | Before | Up to 20% | Up to 30% | Up to 40% |
|---|---|---|---|---|---|---|
| Cycling | dense | 20 km | 11 / 72 | 5 / 91 | 1 / 93 | 1 / 97 |
| Cycling | dense | 40 km | 3 / 93 | 3 / 96 | 3 / 96 | 2 / 96 |
| Cycling | sparse | 20 km | 70 / 12 | 38 / 36 | 31 / 52 | 24 / 59 |
| Cycling | sparse | 40 km | 26 / 58 | 14 / 76 | 6 / 83 | 5 / 86 |
| Hiking | dense | 5 km | 62 / 18 | 42 / 38 | 30 / 47 | 14 / 55 |
| Hiking | dense | 10 km | 15 / 63 | 5 / 79 | 3 / 87 | 3 / 92 |
| Hiking | sparse | 5 km | 89 / 2 | 78 / 6 | 71 / 10 | 61 / 17 |
| Hiking | sparse | 10 km | 53 / 20 | 35 / 43 | 25 / 50 | 17 / 52 |
| All 16 combinations | | | 27% / 57% | 17% / 71% | 12% / 76% | 9% / 80% |

The time stayed the same, at most 7 ms in the median on the Mac's JVM.

## Goals / Non-Goals

**Goals:**
- More to choose from without a longer search.
- No change where three loops already fit.

**Non-Goals:**
- Always reaching three.

## Decisions

**A second pass over the loops already found.** After the fitting loops, go through the others within 30%, sorted by length error, with the same check against those already chosen, until there are three. The search stays as it is, so the extra time is only the check of a few more loops against the real router.
- *Alternative: allow 30% for all and rank by cost.* A 26 km loop could then come before one of 20 km.
- *Alternative: search with more headings.* Slower, and a separate question from which loops to show.

**30% as the limit.** For 20 km that is 14 to 26 km, for 40 km 28 to 52 km. Without a limit, 20 km could offer a loop of 40 km. The measurement confirms it: 20% leaves noticeably more starts with one suggestion, and 40% adds little for loops that are much further off.

**Order among those that don't fit: length only.** The rider asked for a length, so the closest comes first. Loops that pass a knot twice still come after those that don't, but only within each group, so a fitting figure of eight stays ahead of a loop of another length. "Different suggestions" is changed to say so.

**The closest alone stays.** Beyond 30%, one far-off loop is a useful hint that the network is coarse, but three would be noise.

**The note tells the direction, not the difference.** The real distance is shown in large type right above, so "Longer than 20 km." is enough. "The closest to 20 km from here." stays for a suggestion that is alone, where it is still true. The apps tell the two apart by the number of suggestions, and longer from shorter by `lengthMeters`, so `RoundTrip` needs no new property.

## Risks / Trade-offs

- [A third suggestion that is not the wanted length may feel wrong] → it comes last, and its note says so.
- [In sparse hiking areas, 5 km still mostly gives one suggestion] → the network has no other loop there; the closest one is named as such.
- [Existing tests expect a single suggestion where another loop is within 30%] → review each one. "Network too coarse" needs a larger ring.
