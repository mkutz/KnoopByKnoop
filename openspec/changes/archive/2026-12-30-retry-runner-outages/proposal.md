# Proposal

## Why

The iOS jobs of Build, Release and Store screenshots run on GitHub's hosted `xcode-27` image, the only one with the iOS 27 SDK the app needs (`#available(iOS 27.2, *)` in `NetworkMapView.swift`, App Store Connect's requirement from April 2027). Since 16 December 2026 that image often has no machine free: the job waits 15 minutes and fails with "The job was not acquired by Runner of type hosted even after multiple attempts". All 8 failed Builds since then are such outages, and on 30 December 2026 the TestFlight upload of 1.7.0 needed three manual restarts. A rerun usually gets a machine. There is nothing to configure: the runner is GitHub's, and a personal account has no runner settings.

## What Changes

- A new workflow `retry-runner-outages.yml` runs when a Build, Release or Store screenshots run fails. If every failed job of that run failed for lack of a runner, it reruns the failed jobs; jobs that passed are kept, so a release that already uploaded Android uploads nothing twice.
- A job that failed on its own steps is never retried, and neither is a run where any job failed that way.
- At most three attempts per run; after that the run stays failed for the maintainer to look at.
- The decision lives in a tested script, `.github/scripts/runner-outage-retry.sh`, with its test in the "Workflows and release scripts" job.

## Out of scope

- Moving the iOS jobs to another image or a self-hosted Mac.
- Retrying failures other than runner outages (flaky tests, network errors in steps).
- Retrying other workflows (Specs, Website, network data), which run on `ubuntu-latest` and have not had outages.
- Notifying the maintainer about retries beyond what GitHub shows on the run.

## Capabilities

### New Capabilities

### Modified Capabilities
- `release-delivery`: a new requirement "Retry after runner outages".

## Impact

- New `.github/workflows/retry-runner-outages.yml` with `actions: write`, using only `GITHUB_TOKEN`; the secrets check (`check-workflow-secrets.sh`) already allows that outside the release workflows, and `workflow_run` is allowed there.
- New `.github/scripts/runner-outage-retry.sh` and `-test.sh`, the test added to `build.yml`.
- `CONTRIBUTING.md` "Releasing": a sentence on the automatic retry.
- No app code, no changelog entry (nothing for riders).
