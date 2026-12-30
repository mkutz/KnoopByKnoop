# Design

## Context

`build.yml` (Build), `release.yml` (Release, calling `release-ios.yml`) and `screenshots.yml` (Store screenshots) run their iOS jobs on `runs-on: xcode-27`. When GitHub has no machine, the job ends after 15 minutes as cancelled with zero steps and the annotation "The job was not acquired by Runner of type hosted even after multiple attempts" on its check run. `gh run rerun <id> --failed` reruns only failed jobs; on 30 December 2026 attempts 2 and 3 of Release 1.7.0 kept the Android job of attempt 1 (same start time, no second upload). `check-workflow-secrets.sh` forbids `workflow_run` and secrets only in `release*.yml`; other workflows may use `GITHUB_TOKEN`.

## Goals / Non-Goals

Goals: a run that failed only for lack of runners is retried without the maintainer; real failures are never retried; nothing is uploaded twice.

Non-goals: other images, other kinds of flakiness, other workflows.

## Decisions

**1. A separate workflow on `workflow_run`.** `on: workflow_run: { workflows: [Build, Release, Store screenshots], types: [completed] }`, job condition `github.event.workflow_run.conclusion == 'failure'`, `permissions: actions: write, checks: read`. It runs from `main` with `GITHUB_TOKEN` (`GH_TOKEN: ${{ github.token }}`, not a repository secret). Release workflows stay as they are, since they may not use `workflow_run` themselves. Alternative: a retry loop inside each workflow; a job that gets no runner cannot retry itself, so it has to come from outside.

**2. The decision in a script, the GitHub calls in the workflow.** The workflow writes one line per failed job of the run's latest attempt (`gh api .../runs/{id}/attempts/{n}/jobs`, conclusion `failure` or `cancelled`), each with the messages of its check run's annotations (`gh api .../check-runs/{job id}/annotations`). `runner-outage-retry.sh <attempt> <file>` prints `retry` when the attempt is below 3, the file has at least one job, and every job's messages contain "not acquired by Runner"; otherwise `no`, with the reason on stderr. Then `gh run rerun <id> --failed` when it says `retry`. The script is plain `sh` like the other release scripts and gets its test in the "Workflows and release scripts" job.

**3. Every failed job must be an outage.** A run with a failing test and an iOS outage is not retried: the test failure needs the maintainer anyway, and retrying a Release with a genuinely failed upload could hide it. Cancelled runs (by the maintainer or a newer push) have conclusion `cancelled`, not `failure`, so they never trigger.

**4. Three attempts.** Two retries cover today's pattern (the third attempt got a machine) and cost at most 30 more minutes of waiting; more would hide a longer outage.

## Risks / Trade-offs

- **Reruns started with `GITHUB_TOKEN` may not trigger `workflow_run` again.** GitHub starts no new runs from events caused by `GITHUB_TOKEN`; whether the completion of a rerun it requested counts is not documented clearly. Then there is one automatic retry instead of two. The first outage after this change shows which; if only one, that is still most of the benefit, and a scheduled sweep could be added later.
- **Fork pull requests:** `workflow_run` runs with the default branch's code and a write token, but it only reruns the same run; it checks out nothing and runs nothing from the pull request.
- **A Release retried while `main` moved on:** a rerun reuses the run's commit, and "Green main and release notes" passed in attempt 1 and is kept, so nothing changes about what is released.
