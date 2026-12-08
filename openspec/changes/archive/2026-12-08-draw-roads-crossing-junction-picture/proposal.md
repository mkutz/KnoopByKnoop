# Proposal

## Why

A junction picture leaves out a road whose mapped points are all farther from the junction than the picture reaches, even when the road passes right by it. A motorway or main road crossed on a long straight stretch between two far points is the common case. The core already picks such a road for the picture, but then draws nothing for it. The rider sees a junction without the road they are about to cross, although "Junction picture" says main roads are drawn as wide lines. Mutation testing found this on 2026-12-08: no test covered such a road, and the core's own comment names this case as one the picture should show.

## What Changes

- A road that passes through the picture between two points outside it is drawn: the part of the straight line between those points that lies within the picture. Main roads are drawn across the picture; streets and cycle paths are drawn as short exits, as they are now.
- Roads that pass farther from the junction than the picture's reach stay out, as now.

## Out of scope

- Changing what the picture shows otherwise, how far it reaches, or how it looks in the apps.
- Bends a road has between two mapped points: the line between them stays straight, as the data has it.
- The other suspicious finding from the same mutation-testing session, a way search failing after a failed search to a course stretch, which needs its own investigation.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`: "Junction picture" gets a scenario for a road crossed between far points.

## Impact

- `modules/core`: `PictureFrame.lines` in `JunctionPicture.kt` draws the part of a straight piece that crosses the picture's circle when both of its ends lie outside.
- `JunctionPictureTest`: tests for a road crossed between far points, and for one passing too far away.
- The apps draw the picture from the core's lines, so they need no change.
