# Design

## Context

- **Turn-backs:** `zoom-for-tricky-turns` adds `turnBacks(course)` (turns of 150° or more, more than 20 m from the leg's knots) and places them along the route for the map focus. This change uses the same list.
- **Turn texts:** turn notices with `TurnDirection.BACK` already exist for the guided way, in all four languages (`Texts.kt`): "In $distance, turn back", "Turn back now".
- **On the route:** only knots are announced; turns between knots are not.
- **Bridges:** `NetworkGeometry.isOnBridge(from, to)` tells whether a segment of a course lies on a bridge.

## Goals / Non-Goals

**Goals:**
- Say a turn-back on the route once, about 100 m before it, naming a bridge right before it.

**Non-Goals:**
- **Other turns between knots:** no notices for them.
- **Zoom:** none (`zoom-for-tricky-turns`).
- **Header:** no change.

## Decisions

### 1. The notice reuses the guided way's turn texts

**Approach:**
- **When:** `Navigation` gives a `NoticeKind.TURN` with `TurnDirection.BACK` once per turn-back, when the rider on the route comes within 100 m of it.
- **Texts:**
  - Without a bridge, it is the existing "In 100 m, turn back".
  - With a bridge, the new text is "After the bridge, turn back". A bridge counts when a segment of the course within 50 m before the turn-back is on a bridge: at 83 the bridge ends 45 m before the turn-back, on the embankment that follows it, so the first guess of 30 m missed it.
  - In German, Dutch and French: "Nach der Brücke umkehren", "Na de brug omkeren" and "Après le pont, faites demi-tour".
- **Start of a leg:** when the leg starts less than 100 m before the turn-back, "Turn back now" follows the knot's notice.
- **Off route:** no notice; the way back has its own guidance.
- **State:** which turn-backs were said is kept in `RideState`, so a GPS jump back doesn't repeat it.

**Alternative:** add the turn-back to the knot's reminder ("83 ahead, turn back after the bridge"). Rejected: the reminder comes about 200 m ahead, and a separate notice at 100 m is closer to the moment it matters.

## Risks / Trade-offs

- **False turn-backs from data glitches** would also be spoken. The 150° threshold and the turn-back count in `zoom-for-tricky-turns` (task 1.4) limit that.
- **Two notices close together:** at 83 the reminder (about 200 m before 83) and the turn-back notice (about 177 m before 83) come about 3 s apart. They are queued and both spoken. Merging them is left to the turn-notice change.
