## Context

Both apps load a network in two steps: the graph first, so planning can start, then the courses (`addCourses` on both platforms). A route file or link is kept as a pending route (`pendingRouteFile`) and opened by `openPendingRouteFile`. Today that is called right after the graph step, and the route is reattached only `if hasGeometry`. Without courses, `reattached` can't join a route point, as joining needs `nearestOnCourses`. So the route is incomplete, and `RouteFile.differsFrom` returns `true` for any route that isn't `Complete`. `addCourses` reattaches the session later and fixes the route, but the message has already been set.

Checked on 29 November: the maintainer's file (home → 02 → … → 02 → home, 19 knots, made in the web planner) resolved against the published data of 23 November with the courses gives a complete route, `leftOut` empty, `differsFrom` false.

## Goals / Non-Goals

**Goals:**
- No false "differs" message and no "No route" panel for a file opened while its network's courses load.

**Non-Goals:**
- Changing the two-step loading, or how a stored route is restored on a start.

## Decisions

**Open the pending file after the courses, when they are installed.** `openPendingRouteFile` returns early while the loaded network has no courses but the network has courses installed. `addCourses` calls it once the courses are in, after its own reattach, on both platforms. With no courses installed (`status.hasGeometry` false on both platforms), it opens after the graph as now, so a fresh install still opens files.
- *Alternative: open at once, and defer only the message until the courses arrive.* That keeps the "No route" panel for the moment in between, and needs a second pending state for the message. Rejected.
- *Alternative: only fix `differsFrom`.* That removes the message but not the "No route" panel. It is still worth doing, see below.

**`differsFrom` compares only complete routes.** For a route that isn't `Complete` it returns `false`: an incomplete route already shows "No route" in the panel, and saying it also differs from the list adds nothing. This is the safety net for the no-courses case and for a course download that fails. It lives in the core, so both apps get it, with a common test.

**If the courses fail to load.** When reading the courses fails, `addCourses` returns without setting them on both platforms. Then the pending file must still open: the failure path calls `openPendingRouteFile` with the graph-only network, which opens it as today, minus the false message.

## Risks / Trade-offs

- [A file waits for courses that never come, e.g. a damaged file] → the failure path in `addCourses` opens it without courses, as described above.
- [Switching networks again while the file waits] → unchanged: `openPendingRouteFile` already checks that the file's network is the one shown and keeps the file pending otherwise.
- [About 0.7 s more until the route shows on a cold start from a file] → the route then appears complete and once, instead of incomplete first.
