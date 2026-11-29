## Why

A route file or route link that starts at a flag at home, opened while the app was closed, shows "No route for the start → 02, 29 → the end" and "The route differs from the file's list of knots." The maintainer saw this on 29 November with a file planned in the web planner. The route itself is fine: the core opens the same file as a complete route that matches its list. The app reads the file before the network's courses have loaded, and a route point can only join the network along a course. When the courses arrive a moment later, the route is joined and redrawn, but the false warning has already been shown. Android and iOS both do this.

## What Changes

- A route file or link opened while the courses of its network are still loading waits until they have loaded, then opens. This happens on a cold start from the file and after switching to the file's network. The route then opens complete, and its route points are joined at once.
- When the network has no courses installed (e.g. a fresh install whose courses are still downloading), the file opens at once, as now. The user is told the route differs from the file's list only when the app has found a complete route. A route whose route points can't be joined yet isn't compared.
- Nothing changes when the courses are already loaded, which covers opening a file while the app is running on the same network.

## Out of scope

- The "No route" panel shown for a stored route with route points while its courses load after a start. That is the same cause, but shown without a message and only for about a second. It is a change of its own if it bothers anyone.
- A spinner or text while the file waits for the courses. The wait is about as long as the courses take to load (about 0.7 s measured on the iPhone), and the panel already shows that the network is loading.
- How route points are joined, and how files are read or compared otherwise.
- The web planner, which loads its courses before it opens a file or link.

## Capabilities

### New Capabilities

### Modified Capabilities
- `route-sharing`: "Open a route file" waits for the network's courses before it opens the route, and "Reading a route file" compares the route with the file's list only when the route is complete.

## Impact

- `modules/core`: `RouteFile.differsFrom` no longer reports a difference for a route that isn't complete.
- `apps/android` `AppViewModel` and `apps/ios` `AppModel`: the pending route file opens once the courses are loaded, unless the network has none installed.
- Tests in `RouteFileTest`; device checks in `openspec/checked-by-hand.md`.
