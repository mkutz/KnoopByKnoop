# Design

## Context

`Route` is defined by its waypoints, joined by shortest paths (`ShortestPathRouter`). Saved routes, route files and links hold waypoints only. `PlanningSession` holds the waypoints and the route graph with its route points. The apps record edits with `RouteHistory.record(before, after)`.

A throwaway experiment (2 December 2026, published data of 29 November) tried the search below on 25 starts in dense and 25 in sparse areas per network, knots only. "Good" means within 10% of the length with at most 10% ridden twice. Starts with at least one good loop, of 25:

| Network | Area | Shortest length | Second | Third | Longest |
|---|---|---|---|---|---|
| Cycling (20, 30, 40, 60 km) | dense | 25 | 25 | 25 | 25 |
| Cycling | sparse | 15 | 23 | 25 | 25 |
| Hiking (5, 10, 15, 20 km) | dense | 15 | 25 | 25 | 25 |
| Hiking | sparse | 9 | 17 | 23 | 23 |

On the Mac's JVM, a start took 1 to 6 ms in the median and at most 30 ms. In a second run with 60 random starts, good loops needed 2 to 3 stops in the median and at most 7 to be reproduced by shortest paths, and 20% to 29% passed a knot twice.

## Goals / Non-Goals

**Goals:**
- One search in the core with the same result on both platforms.
- A suggestion that is nothing but waypoints once taken.

**Non-Goals:**
- The best possible loop. Several decent ones are enough.

## Decisions

**Circles through the start.** For each of 8 headings, lay a circle through the start with its centre in that heading. Take the knots nearest to its three quarter points as turning knots, and join start, turning knots and start. Scale the radius by wanted / found length and try again, up to 6 times. Only turning knots reachable without a ferry count. Turning knots farther than 0.75 × the wanted length by path are left out. Every different loop of all tries is kept for the ranking, not only the best per heading.
- *Alternative: enumerate cycles in the graph.* Far too many at 60 km.
- *Alternative: random walks.* Not repeatable, so harder to test.

**Own path search with a penalty.** Connections already used in the loop cost 4 times their length, and ferries are left out. Out-and-back spurs (X, Y, X) are cut afterwards. This is a small Dijkstra in the new file using `MinHeap`, so `ShortestPathRouter` stays as it is for all other routes.

**Fewest stops, checked against the real router.** Penalised paths aren't shortest paths, so the loop is turned into waypoints: from each waypoint, go on as long as the normal router gives the same knots, then set a stop. The final `Route` is compared with the loop, and a loop it doesn't reproduce is dropped. That happens where a connection is longer than the way around it, or where a ferry is a shortcut. The normal router may use ferries, so this check also keeps them out.

**Ranking.** Loops that pass no knot twice come first. Within each group, the sum of length error and repeated share decides. Going down the list, a loop that shares half or more of the shorter one's length with one already chosen is skipped. The search stops at three.

**Suggestions are not in the session.** The front ends hold them as UI state (`roundTrips`) beside the session with only the start. Taking one replaces the session through the normal edit path, so Undo, storage and courses work as for any edit. Closing drops the state. A network switch, Clear, opening a route and Undo also drop it.

**Off the main thread.** The search runs on a background dispatcher, as the apps do for a tap's note, and a newer choice discards an older result.

**Looks.** Mockups for both platforms, with real loops around Siegburg: https://claude.ai/artifact/W6UHQKugEkNKMxjckxzrtj. The maintainer tested the iOS build on the iPhone and the Mac and wants it released (3 December 2026). The lengths stay visible above a suggestion, so another one is one tap away. Android uses filter chips for the lengths, iOS a segmented control or buttons in the sheet, as suits each platform. The suggestion uses the route's own line on the map, and the panel its normal distance, time and knots.

## Risks / Trade-offs

- [Where the network is coarse, the closest loop can be far off, e.g. 87 km for 60 km at 89 in Herne] → offered as the closest; judge with testers.
- [Two connections can share a stretch of road near a knot, so a loop may ride more twice than counted] → accepted for now. Judge it on real rides. Detecting it needs the courses.
- [Phones are slower than the Mac] → measure on the Pixel and the iPhone (task 4.2). If it is over a second, try fewer headings or iterations.
- [Short lengths often miss, mostly hiking 5 km] → the closest loop is offered and named as such.
- [A loop of the right length can be a dull ride] → three to choose from, and it stays editable.
- [A data update changes the shortest paths, so a saved suggestion changes a little] → as for every saved route.
- [Route points as start were not part of the experiment] → covered by core tests.
