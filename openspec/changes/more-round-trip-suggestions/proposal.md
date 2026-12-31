# Proposal

## Why

"Round trip" often gives a single suggestion, because only loops within 10% of the wanted length are shown next to each other. A tester on camperforum.nl (30 December 2026) asked whether that is deliberate, and would rather choose from more round trips even if they are not that close to the wanted length.

## What Changes

- **Filled up to three:** where fewer than three round trips are within 10% of the wanted length, the next closest ones follow, up to 30% shorter or longer.
- **Best first, as now:** round trips that fit come before those that don't, and those that don't are ordered by how close they are.
- **Honest about the length:** each suggestion shows its real distance, as now. One that doesn't fit says that it is shorter or longer than wanted.
- **Same quality:** the limits on stretches ridden twice and on what two suggestions share stay, as does leaving out ferries. So there can still be fewer than three.
- **Nothing within 30%:** the closest round trip alone is suggested and named as such, as now.

## Out of scope

- More than three suggestions, or a way to ask for more.
- Loosening the limits on repeated or shared stretches.
- Searching in more directions or with other shapes of loops to find more candidates.
- A wished direction, free lengths, and a setting for how far off a length may be.
- The web planner, which has no suggested round trips yet.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `route-planning`: "Suggested round trips" and "Closest round trip" allow suggestions outside the 10%, and "Different suggestions" orders within those that fit and those that don't.
- `map-planning`: "No fitting round trip" says for each suggestion that doesn't fit how it differs.

These requirements come from `suggest-round-trips`, which is not archived yet. That change has to be archived before this one.

## Impact

- `modules/core`: the choice among the loops found in `RoundTrips.kt`. No change to the search, the network data or file formats.
- `apps/android` and `apps/ios`: the note in `RoundTripPanel`, with two new texts in four languages.
- Changelogs in four languages and `openspec/checked-by-hand.md`.
