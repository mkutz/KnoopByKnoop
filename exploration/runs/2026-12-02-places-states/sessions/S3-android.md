# Charter

Explore the places' three states, the dots at zoom 14, tap matching and the corner symbols in the Android app on the emulator (Medium_Phone_API_37.0, `emulator-5554`), with the local debug build of knots-stand-out-from-places; especially whether MapLibre Native Android evaluates the `distance` filter and accepts the close layers' `false` filter. Part of run 2026-12-02-places-states, see S1-web.md.

# Session log

### Experiment E1 (08:45)
Question: does the emulator start, so the build can be installed? Boot Medium_Phone_API_37.0 normally (no wipe, no snapshot save).

### Observation O1 (08:47)
The emulator stopped at start: `FATAL | Your device does not have enough disk space to run avd: Medium_Phone_API_37.0.` `df -h`: the data volume is 100% full, 1.9 GiB free. The session is blocked: freeing disk space or wiping the emulator is the maintainer's decision. No Android behaviour was observed.
Hypothesis for later (source only): Android builds the close layers' filter with `Expression.raw("false")`; whether MapLibre Android accepts a bare `false` where iOS throws (S2 B2) is unknown.

## Findings summary
Blocked before any experiment on the app (08:45–08:47): not enough disk space for the emulator. Next: free disk space (or use the maintainer's phone), then install the debug build and check start-up first, given the iOS crash.

### Experiment E2 (09:08)
After the maintainer freed disk space (29 GiB free): boot Medium_Phone_API_37.0 again, normally, no wipe.

### Observation O2 (09:13)
The emulator loads its `default_boot` snapshot and shows up in `adb devices`, but Android does not finish booting: `sys.boot_completed` stays empty for over four minutes, `pm` answers "Can't find service: package", and the screen stays black. This matches the broken state known from before; disk space was not the only cause. Still blocked; a cold boot or wipe is the maintainer's decision. Emulator stopped again.

### Experiment E3 (09:22)
The maintainer asked for a cold boot: `-no-snapshot-load`.

### Observation O3 (09:37)
Full start-up ran (Google boot screen with progress), but after 10 minutes `sys.boot_completed` was still empty; zygote64 aborts every 5 s with `Check failed: !location.empty() BOOTCLASSPATH and DEX2OATBOOTCLASSPATH must not be empty`. The emulator's system or data partition looks damaged (likely while the disk was full). Only a wipe would help; that needs the maintainer's OK. Emulator stopped. Android stays unexplored.
